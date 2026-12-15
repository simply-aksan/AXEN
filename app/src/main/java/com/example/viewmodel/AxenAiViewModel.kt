package com.example.viewmodel

import android.graphics.Bitmap
import android.util.Log
import androidx.lifecycle.ViewModel
import androidx.lifecycle.ViewModelProvider
import androidx.lifecycle.viewModelScope
import androidx.lifecycle.viewmodel.initializer
import androidx.lifecycle.viewmodel.viewModelFactory
import com.example.data.ai.AiImageResolution
import com.example.data.ai.AxenAiService
import com.example.data.ai.GeneratedPlanDraft
import com.example.data.ai.GroundingSource
import com.google.firebase.ai.type.Content
import com.google.firebase.ai.type.QuotaExceededException
import com.google.firebase.ai.type.content
import kotlinx.coroutines.CancellationException
import kotlinx.coroutines.TimeoutCancellationException
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.asStateFlow
import kotlinx.coroutines.flow.update
import kotlinx.coroutines.launch

data class ChatMessageItem(
    val id: Long,
    val fromUser: Boolean,
    val text: String,
    val sources: List<GroundingSource> = emptyList(),
    val streaming: Boolean = false
)

sealed interface AiTextUiState {
    data object Idle : AiTextUiState
    data object Loading : AiTextUiState
    data class Streaming(val text: String) : AiTextUiState
    data class Success(val text: String, val sources: List<GroundingSource> = emptyList()) : AiTextUiState
    data class Error(val message: String) : AiTextUiState
}

sealed interface PlanDraftUiState {
    data object Idle : PlanDraftUiState
    data object Loading : PlanDraftUiState
    data class Success(val draft: GeneratedPlanDraft) : PlanDraftUiState
    data class Error(val message: String) : PlanDraftUiState
}

sealed interface ImageGenUiState {
    data object Idle : ImageGenUiState
    data object Loading : ImageGenUiState
    data class Success(val bitmap: Bitmap, val resolution: AiImageResolution) : ImageGenUiState
    data class Error(val message: String) : ImageGenUiState
}

class AxenAiViewModel(
    private val aiService: AxenAiService = AxenAiService()
) : ViewModel() {

    // 1. Multi-turn Chat + Search Grounding
    private val chatHistory = mutableListOf<Content>()
    private var nextMessageId = 1L

    private val _chatMessages = MutableStateFlow<List<ChatMessageItem>>(
        listOf(
            ChatMessageItem(
                id = 0L,
                fromUser = false,
                text = "Halo, saya Asisten AXEN. Tanyakan teknik latihan, struktur set & repetisi, atau aktifkan Pencarian Google untuk referensi ilmu latihan terkini. Semua saran bersifat edukatif dan tidak menggantikan tenaga medis."
            )
        )
    )
    val chatMessages: StateFlow<List<ChatMessageItem>> = _chatMessages.asStateFlow()

    private val _chatLoading = MutableStateFlow(false)
    val chatLoading: StateFlow<Boolean> = _chatLoading.asStateFlow()

    private val _chatError = MutableStateFlow<String?>(null)
    val chatError: StateFlow<String?> = _chatError.asStateFlow()

    private val _searchGroundingEnabled = MutableStateFlow(true)
    val searchGroundingEnabled: StateFlow<Boolean> = _searchGroundingEnabled.asStateFlow()

    // 2. Smart Workout Plan Draft + History Summary
    private val _planDraftState = MutableStateFlow<PlanDraftUiState>(PlanDraftUiState.Idle)
    val planDraftState: StateFlow<PlanDraftUiState> = _planDraftState.asStateFlow()

    private val _historySummaryState = MutableStateFlow<AiTextUiState>(AiTextUiState.Idle)
    val historySummaryState: StateFlow<AiTextUiState> = _historySummaryState.asStateFlow()

    // 3. Multimodal Image & Video Analysis (Gemini 4 Neon)
    private val _imageAnalysisState = MutableStateFlow<AiTextUiState>(AiTextUiState.Idle)
    val imageAnalysisState: StateFlow<AiTextUiState> = _imageAnalysisState.asStateFlow()

    private val _videoAnalysisState = MutableStateFlow<AiTextUiState>(AiTextUiState.Idle)
    val videoAnalysisState: StateFlow<AiTextUiState> = _videoAnalysisState.asStateFlow()

    // 4. Visual Generator (Nano Banana 3 with 1K, 2K, 4K)
    private val _selectedResolution = MutableStateFlow(AiImageResolution.RES_1K)
    val selectedResolution: StateFlow<AiImageResolution> = _selectedResolution.asStateFlow()

    private val _imageGenState = MutableStateFlow<ImageGenUiState>(ImageGenUiState.Idle)
    val imageGenState: StateFlow<ImageGenUiState> = _imageGenState.asStateFlow()

    fun toggleSearchGrounding(enabled: Boolean) {
        _searchGroundingEnabled.value = enabled
    }

    fun selectImageResolution(resolution: AiImageResolution) {
        _selectedResolution.value = resolution
    }

    fun clearChatHistory() {
        chatHistory.clear()
        _chatError.value = null
        _chatMessages.value = listOf(
            ChatMessageItem(
                id = nextMessageId++,
                fromUser = false,
                text = "Percakapan direset. Silakan ajukan pertanyaan baru seputar latihan kekuatan Anda."
            )
        )
    }

    fun sendChatMessage(input: String) {
        val text = input.trim()
        if (text.isEmpty() || _chatLoading.value) return
        _chatError.value = null
        _chatLoading.value = true

        val userMsgId = nextMessageId++
        val modelMsgId = nextMessageId++
        _chatMessages.update {
            it + ChatMessageItem(id = userMsgId, fromUser = true, text = text) +
                ChatMessageItem(id = modelMsgId, fromUser = false, text = "", streaming = true)
        }

        val snapshotHistory = chatHistory.toList()
        val useSearch = _searchGroundingEnabled.value

        viewModelScope.launch {
            try {
                val result = aiService.sendChatMessageStream(
                    history = snapshotHistory,
                    userMessage = text,
                    useGoogleSearch = useSearch
                ) { partial ->
                    _chatMessages.update { list ->
                        list.map { item ->
                            if (item.id == modelMsgId) item.copy(text = partial, streaming = true)
                            else item
                        }
                    }
                }
                if (result.text.isNotBlank()) {
                    chatHistory.add(content("user") { text(text) })
                    chatHistory.add(content("model") { text(result.text) })
                    _chatMessages.update { list ->
                        list.map { item ->
                            if (item.id == modelMsgId) {
                                item.copy(text = result.text, sources = result.sources, streaming = false)
                            } else item
                        }
                    }
                } else {
                    removeMessage(modelMsgId)
                    _chatError.value = "Model mengembalikan jawaban kosong. Coba lagi."
                }
            } catch (e: TimeoutCancellationException) {
                Log.e(TAG, "Chat timed out", e)
                removeMessage(modelMsgId)
                _chatError.value = "Waktu respons habis. Coba kirim ulang pertanyaan Anda."
            } catch (e: CancellationException) {
                throw e
            } catch (e: Exception) {
                Log.e(TAG, "Chat failed", e)
                removeMessage(modelMsgId)
                _chatError.value = e.localizedMessage ?: "Gagal memproses pesan AI."
            } finally {
                _chatLoading.value = false
            }
        }
    }

    private fun removeMessage(id: Long) {
        _chatMessages.update { list -> list.filterNot { it.id == id } }
    }

    fun generatePlanDraft(
        goalLabel: String,
        experienceLabel: String,
        daysPerWeek: Int,
        focusPrompt: String
    ) {
        viewModelScope.launch {
            _planDraftState.value = PlanDraftUiState.Loading
            try {
                val draft = aiService.generateDraftWorkoutPlan(
                    goalLabel = goalLabel,
                    experienceLabel = experienceLabel,
                    daysPerWeek = daysPerWeek,
                    focusPrompt = focusPrompt.ifBlank { "Latihan kekuatan seimbang seluruh tubuh" }
                )
                _planDraftState.value = PlanDraftUiState.Success(draft)
            } catch (e: TimeoutCancellationException) {
                Log.e(TAG, "Plan draft generation timed out", e)
                _planDraftState.value = PlanDraftUiState.Error("Pembuatan draf melebihi batas waktu. Coba lagi.")
            } catch (e: CancellationException) {
                throw e
            } catch (e: Exception) {
                Log.e(TAG, "Plan draft failed", e)
                _planDraftState.value = PlanDraftUiState.Error(
                    e.localizedMessage ?: "Gagal membuat draf rencana latihan."
                )
            }
        }
    }

    fun summarizeHistory(historyContext: String) {
        viewModelScope.launch {
            _historySummaryState.value = AiTextUiState.Loading
            try {
                val text = aiService.summarizeTrainingHistory(historyContext) { partial ->
                    _historySummaryState.value = AiTextUiState.Streaming(partial)
                }
                if (text.isNotBlank()) {
                    _historySummaryState.value = AiTextUiState.Success(text)
                } else {
                    _historySummaryState.value = AiTextUiState.Error("Ringkasan kosong.")
                }
            } catch (e: TimeoutCancellationException) {
                Log.e(TAG, "History summary timed out", e)
                _historySummaryState.value = AiTextUiState.Error("Waktu ringkasan habis. Coba lagi.")
            } catch (e: CancellationException) {
                throw e
            } catch (e: Exception) {
                Log.e(TAG, "History summary failed", e)
                _historySummaryState.value = AiTextUiState.Error(
                    e.localizedMessage ?: "Gagal meringkas progres latihan."
                )
            }
        }
    }

    fun analyzeImage(bitmap: Bitmap, question: String) {
        viewModelScope.launch {
            _imageAnalysisState.value = AiTextUiState.Loading
            try {
                val text = aiService.analyzeWorkoutImage(bitmap, question) { partial ->
                    _imageAnalysisState.value = AiTextUiState.Streaming(partial)
                }
                if (text.isNotBlank()) {
                    _imageAnalysisState.value = AiTextUiState.Success(text)
                } else {
                    _imageAnalysisState.value = AiTextUiState.Error("Model tidak mengembalikan analisis.")
                }
            } catch (e: TimeoutCancellationException) {
                Log.e(TAG, "Image analysis timed out", e)
                _imageAnalysisState.value = AiTextUiState.Error("Analisis gambar melebihi batas waktu. Coba lagi.")
            } catch (e: CancellationException) {
                throw e
            } catch (e: Exception) {
                Log.e(TAG, "Image analysis failed", e)
                _imageAnalysisState.value = AiTextUiState.Error(
                    e.localizedMessage ?: "Gagal menganalisis gambar."
                )
            }
        }
    }

    fun analyzeVideo(videoBytes: ByteArray, mimeType: String, question: String) {
        viewModelScope.launch {
            _videoAnalysisState.value = AiTextUiState.Loading
            try {
                val text = aiService.analyzeWorkoutVideo(videoBytes, mimeType, question) { partial ->
                    _videoAnalysisState.value = AiTextUiState.Streaming(partial)
                }
                if (text.isNotBlank()) {
                    _videoAnalysisState.value = AiTextUiState.Success(text)
                } else {
                    _videoAnalysisState.value = AiTextUiState.Error("Model tidak mengembalikan analisis video.")
                }
            } catch (e: TimeoutCancellationException) {
                Log.e(TAG, "Video analysis timed out", e)
                _videoAnalysisState.value = AiTextUiState.Error("Analisis video melebihi batas waktu. Coba klip lebih singkat.")
            } catch (e: CancellationException) {
                throw e
            } catch (e: Exception) {
                Log.e(TAG, "Video analysis failed", e)
                _videoAnalysisState.value = AiTextUiState.Error(
                    e.localizedMessage ?: "Gagal menganalisis video."
                )
            }
        }
    }

    fun generateVisual(prompt: String) {
        val clean = prompt.trim()
        if (clean.isEmpty()) {
            _imageGenState.value = ImageGenUiState.Error("Masukkan deskripsi visual latihan terlebih dahulu.")
            return
        }
        val resolution = _selectedResolution.value
        viewModelScope.launch {
            _imageGenState.value = ImageGenUiState.Loading
            try {
                val bitmap = aiService.generateTrainingVisual(clean, resolution)
                _imageGenState.value = ImageGenUiState.Success(bitmap, resolution)
            } catch (e: TimeoutCancellationException) {
                Log.e(TAG, "Image generation timed out", e)
                _imageGenState.value = ImageGenUiState.Error("Pembuatan gambar melebihi batas 60 detik. Coba lagi.")
            } catch (e: QuotaExceededException) {
                Log.e(TAG, "Image generation quota exceeded", e)
                _imageGenState.value = ImageGenUiState.Error("Kuota pembuatan gambar tercapai. Pastikan paket Firebase Blaze aktif atau coba lagi nanti.")
            } catch (e: CancellationException) {
                throw e
            } catch (e: Exception) {
                Log.e(TAG, "Image generation failed", e)
                _imageGenState.value = ImageGenUiState.Error(
                    e.localizedMessage ?: "Gagal membuat visual latihan."
                )
            }
        }
    }

    companion object {
        private const val TAG = "AxenAiViewModel"

        fun provideFactory(): ViewModelProvider.Factory = viewModelFactory {
            initializer { AxenAiViewModel(AxenAiService()) }
        }
    }
}
