package com.example.ui.ai

import android.content.Intent
import android.graphics.Bitmap
import android.graphics.BitmapFactory
import android.net.Uri
import android.provider.OpenableColumns
import androidx.activity.compose.BackHandler
import androidx.activity.compose.rememberLauncherForActivityResult
import androidx.activity.result.PickVisualMediaRequest
import androidx.activity.result.contract.ActivityResultContracts
import androidx.compose.foundation.BorderStroke
import androidx.compose.foundation.Image
import androidx.compose.foundation.background
import androidx.compose.foundation.clickable
import androidx.compose.foundation.horizontalScroll
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.ExperimentalLayoutApi
import androidx.compose.foundation.layout.FlowRow
import androidx.compose.foundation.layout.PaddingValues
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.aspectRatio
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.navigationBarsPadding
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.statusBarsPadding
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.items
import androidx.compose.foundation.lazy.rememberLazyListState
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.automirrored.filled.ArrowBack
import androidx.compose.material.icons.automirrored.filled.OpenInNew
import androidx.compose.material.icons.automirrored.filled.Send
import androidx.compose.material.icons.filled.AutoAwesome
import androidx.compose.material.icons.filled.BookmarkAdd
import androidx.compose.material.icons.filled.DeleteSweep
import androidx.compose.material.icons.filled.Image
import androidx.compose.material.icons.filled.Info
import androidx.compose.material.icons.filled.Public
import androidx.compose.material.icons.filled.SmartDisplay
import androidx.compose.material.icons.filled.Videocam
import androidx.compose.material3.Button
import androidx.compose.material3.CircularProgressIndicator
import androidx.compose.material3.ExperimentalMaterial3Api
import androidx.compose.material3.FilterChip
import androidx.compose.material3.HorizontalDivider
import androidx.compose.material3.Icon
import androidx.compose.material3.IconButton
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.OutlinedButton
import androidx.compose.material3.OutlinedTextField
import androidx.compose.material3.ScrollableTabRow
import androidx.compose.material3.Surface
import androidx.compose.material3.Switch
import androidx.compose.material3.Tab
import androidx.compose.material3.Text
import androidx.compose.material3.TopAppBar
import androidx.compose.material3.TopAppBarDefaults
import androidx.compose.runtime.Composable
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableIntStateOf
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.rememberCoroutineScope
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.graphics.asImageBitmap
import androidx.compose.ui.layout.ContentScale
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import com.example.data.ai.AiImageResolution
import com.example.data.ai.GeneratedPlanDraft
import com.example.data.ai.GroundingSource
import com.example.data.model.UserProfile
import com.example.ui.components.AxenErrorBanner
import com.example.ui.components.AxenTagPill
import com.example.viewmodel.AiTextUiState
import com.example.viewmodel.ChatMessageItem
import com.example.viewmodel.ImageGenUiState
import com.example.viewmodel.PlanDraftUiState
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.launch
import kotlinx.coroutines.withContext

private const val MAX_VIDEO_BYTES = 20 * 1024 * 1024L

@OptIn(ExperimentalMaterial3Api::class)
@Composable
fun AiLabScreen(
    profile: UserProfile?,
    chatMessages: List<ChatMessageItem>,
    chatLoading: Boolean,
    chatError: String?,
    searchGroundingEnabled: Boolean,
    planDraftState: PlanDraftUiState,
    imageAnalysisState: AiTextUiState,
    videoAnalysisState: AiTextUiState,
    selectedResolution: AiImageResolution,
    imageGenState: ImageGenUiState,
    onNavigateBack: () -> Unit,
    onToggleSearchGrounding: (Boolean) -> Unit,
    onSendChatMessage: (String) -> Unit,
    onClearChat: () -> Unit,
    onGeneratePlanDraft: (goalLabel: String, experienceLabel: String, daysPerWeek: Int, focusPrompt: String) -> Unit,
    onSavePlanDraftAsTemplate: (GeneratedPlanDraft) -> Unit,
    onAnalyzeImage: (Bitmap, String) -> Unit,
    onAnalyzeVideo: (ByteArray, String, String) -> Unit,
    onSelectResolution: (AiImageResolution) -> Unit,
    onGenerateVisual: (String) -> Unit
) {
    BackHandler(onBack = onNavigateBack)

    var selectedTab by remember { mutableIntStateOf(0) }
    val tabs = listOf("Chat & Search", "Draf Rencana", "Foto & Video", "Visual 1K-4K")

    Column(
        modifier = Modifier
            .fillMaxSize()
            .background(MaterialTheme.colorScheme.background)
            .statusBarsPadding()
            .navigationBarsPadding()
    ) {
        TopAppBar(
            title = {
                Column {
                    Text(
                        text = "AXEN AI Lab",
                        style = MaterialTheme.typography.titleLarge
                    )
                    Text(
                        text = "Asisten opsional berbasis Gemini",
                        style = MaterialTheme.typography.labelSmall,
                        color = MaterialTheme.colorScheme.onSurfaceVariant
                    )
                }
            },
            navigationIcon = {
                IconButton(
                    onClick = onNavigateBack,
                    modifier = Modifier.testTag("ai_lab_back_button")
                ) {
                    Icon(
                        imageVector = Icons.AutoMirrored.Filled.ArrowBack,
                        contentDescription = "Kembali"
                    )
                }
            },
            colors = TopAppBarDefaults.topAppBarColors(
                containerColor = MaterialTheme.colorScheme.background
            )
        )

        // Educational Disclaimer Banner
        Surface(
            color = MaterialTheme.colorScheme.surfaceVariant.copy(alpha = 0.65f),
            shape = RoundedCornerShape(12.dp),
            modifier = Modifier
                .fillMaxWidth()
                .padding(horizontal = 16.dp, vertical = 4.dp)
        ) {
            Row(
                modifier = Modifier.padding(horizontal = 12.dp, vertical = 8.dp),
                verticalAlignment = Alignment.CenterVertically,
                horizontalArrangement = Arrangement.spacedBy(8.dp)
            ) {
                Icon(
                    imageVector = Icons.Filled.Info,
                    contentDescription = null,
                    tint = MaterialTheme.colorScheme.primary,
                    modifier = Modifier.size(16.dp)
                )
                Text(
                    text = "Saran AI bersifat edukatif sebagai draf peninjauan dan tidak menggantikan tenaga medis atau fisioterapis.",
                    style = MaterialTheme.typography.labelSmall,
                    color = MaterialTheme.colorScheme.onSurfaceVariant
                )
            }
        }

        ScrollableTabRow(
            selectedTabIndex = selectedTab,
            containerColor = MaterialTheme.colorScheme.background,
            edgePadding = 16.dp
        ) {
            tabs.forEachIndexed { index, title ->
                Tab(
                    selected = selectedTab == index,
                    onClick = { selectedTab = index },
                    text = { Text(title, style = MaterialTheme.typography.labelLarge) },
                    modifier = Modifier.testTag("ai_lab_tab_$index")
                )
            }
        }

        HorizontalDivider(color = MaterialTheme.colorScheme.outline.copy(alpha = 0.5f))

        Box(modifier = Modifier.weight(1f)) {
            when (selectedTab) {
                0 -> AiChatSearchTab(
                    messages = chatMessages,
                    isLoading = chatLoading,
                    errorMessage = chatError,
                    searchEnabled = searchGroundingEnabled,
                    onToggleSearch = onToggleSearchGrounding,
                    onSendMessage = onSendChatMessage,
                    onClearChat = onClearChat
                )

                1 -> AiPlanDraftTab(
                    profile = profile,
                    planDraftState = planDraftState,
                    onGenerate = onGeneratePlanDraft,
                    onSaveAsTemplate = onSavePlanDraftAsTemplate
                )

                2 -> AiMultimodalTab(
                    imageAnalysisState = imageAnalysisState,
                    videoAnalysisState = videoAnalysisState,
                    onAnalyzeImage = onAnalyzeImage,
                    onAnalyzeVideo = onAnalyzeVideo
                )

                3 -> AiVisualGeneratorTab(
                    selectedResolution = selectedResolution,
                    imageGenState = imageGenState,
                    onSelectResolution = onSelectResolution,
                    onGenerateVisual = onGenerateVisual
                )
            }
        }
    }
}

@Composable
private fun AiChatSearchTab(
    messages: List<ChatMessageItem>,
    isLoading: Boolean,
    errorMessage: String?,
    searchEnabled: Boolean,
    onToggleSearch: (Boolean) -> Unit,
    onSendMessage: (String) -> Unit,
    onClearChat: () -> Unit
) {
    var inputText by remember { mutableStateOf("") }
    val listState = rememberLazyListState()
    val context = LocalContext.current

    val quickPrompts = remember {
        listOf(
            "Berapa lama istirahat ideal untuk latihan kekuatan?",
            "Perbedaan RDL dan Conventional Deadlift",
            "Cara menerapkan progressive overload aman untuk pemula"
        )
    }

    LaunchedEffect(messages.size) {
        if (messages.isNotEmpty()) {
            listState.animateScrollToItem(messages.lastIndex)
        }
    }

    Column(modifier = Modifier.fillMaxSize()) {
        // Search Grounding Toggle + Clear Row
        Row(
            modifier = Modifier
                .fillMaxWidth()
                .padding(horizontal = 16.dp, vertical = 10.dp),
            verticalAlignment = Alignment.CenterVertically,
            horizontalArrangement = Arrangement.SpaceBetween
        ) {
            Row(
                verticalAlignment = Alignment.CenterVertically,
                horizontalArrangement = Arrangement.spacedBy(8.dp)
            ) {
                Icon(
                    imageVector = Icons.Filled.Public,
                    contentDescription = "Pencarian Google",
                    tint = if (searchEnabled) MaterialTheme.colorScheme.primary else MaterialTheme.colorScheme.onSurfaceVariant,
                    modifier = Modifier.size(18.dp)
                )
                Column {
                    Text(
                        text = "Pencarian Google",
                        style = MaterialTheme.typography.labelLarge,
                        color = MaterialTheme.colorScheme.onBackground
                    )
                    Text(
                        text = "Referensi web ilmu olahraga terkini",
                        style = MaterialTheme.typography.labelSmall,
                        color = MaterialTheme.colorScheme.onSurfaceVariant
                    )
                }
            }
            Row(verticalAlignment = Alignment.CenterVertically) {
                Switch(
                    checked = searchEnabled,
                    onCheckedChange = onToggleSearch,
                    modifier = Modifier.testTag("ai_search_grounding_switch")
                )
                IconButton(
                    onClick = onClearChat,
                    modifier = Modifier.testTag("ai_chat_clear_button")
                ) {
                    Icon(
                        imageVector = Icons.Filled.DeleteSweep,
                        contentDescription = "Reset percakapan"
                    )
                }
            }
        }

        // Quick prompt chips
        Row(
            modifier = Modifier
                .fillMaxWidth()
                .horizontalScroll(rememberScrollState())
                .padding(horizontal = 16.dp),
            horizontalArrangement = Arrangement.spacedBy(8.dp)
        ) {
            quickPrompts.forEach { prompt ->
                FilterChip(
                    selected = false,
                    onClick = { onSendMessage(prompt) },
                    label = { Text(prompt, style = MaterialTheme.typography.labelSmall) }
                )
            }
        }

        if (!errorMessage.isNullOrBlank()) {
            AxenErrorBanner(
                message = errorMessage,
                modifier = Modifier.padding(horizontal = 16.dp, vertical = 6.dp)
            )
        }

        LazyColumn(
            state = listState,
            modifier = Modifier.weight(1f),
            contentPadding = PaddingValues(horizontal = 16.dp, vertical = 12.dp),
            verticalArrangement = Arrangement.spacedBy(10.dp)
        ) {
            items(messages, key = { it.id }) { msg ->
                ChatBubble(
                    message = msg,
                    onOpenSource = { source ->
                        runCatching {
                            context.startActivity(Intent(Intent.ACTION_VIEW, Uri.parse(source.uri)))
                        }
                    }
                )
            }
        }

        Surface(
            color = MaterialTheme.colorScheme.surface,
            border = BorderStroke(1.dp, MaterialTheme.colorScheme.outline.copy(alpha = 0.5f)),
            modifier = Modifier.fillMaxWidth()
        ) {
            Row(
                modifier = Modifier
                    .fillMaxWidth()
                    .padding(horizontal = 12.dp, vertical = 10.dp),
                verticalAlignment = Alignment.CenterVertically,
                horizontalArrangement = Arrangement.spacedBy(8.dp)
            ) {
                OutlinedTextField(
                    value = inputText,
                    onValueChange = { inputText = it },
                    placeholder = { Text("Tanya teknik, beban, atau program latihan...") },
                    maxLines = 3,
                    modifier = Modifier
                        .weight(1f)
                        .testTag("ai_chat_input")
                )
                Button(
                    onClick = {
                        val toSend = inputText.trim()
                        if (toSend.isNotEmpty()) {
                            onSendMessage(toSend)
                            inputText = ""
                        }
                    },
                    enabled = !isLoading && inputText.isNotBlank(),
                    shape = RoundedCornerShape(14.dp),
                    contentPadding = PaddingValues(0.dp),
                    modifier = Modifier
                        .size(50.dp)
                        .testTag("ai_chat_send_button")
                ) {
                    if (isLoading) {
                        CircularProgressIndicator(
                            modifier = Modifier.size(18.dp),
                            strokeWidth = 2.dp,
                            color = MaterialTheme.colorScheme.onPrimary
                        )
                    } else {
                        Icon(Icons.AutoMirrored.Filled.Send, contentDescription = "Kirim pesan")
                    }
                }
            }
        }
    }
}

@OptIn(ExperimentalLayoutApi::class)
@Composable
private fun ChatBubble(
    message: ChatMessageItem,
    onOpenSource: (GroundingSource) -> Unit
) {
    val alignment = if (message.fromUser) Alignment.End else Alignment.Start
    val bgColor = if (message.fromUser) {
        MaterialTheme.colorScheme.primaryContainer
    } else {
        MaterialTheme.colorScheme.surface
    }
    val textColor = if (message.fromUser) {
        MaterialTheme.colorScheme.onSurface
    } else {
        MaterialTheme.colorScheme.onSurface
    }

    Column(
        modifier = Modifier.fillMaxWidth(),
        horizontalAlignment = alignment
    ) {
        Surface(
            color = bgColor,
            shape = RoundedCornerShape(
                topStart = 16.dp,
                topEnd = 16.dp,
                bottomStart = if (message.fromUser) 16.dp else 4.dp,
                bottomEnd = if (message.fromUser) 4.dp else 16.dp
            ),
            border = BorderStroke(
                1.dp,
                if (message.fromUser) MaterialTheme.colorScheme.primary.copy(alpha = 0.4f)
                else MaterialTheme.colorScheme.outline.copy(alpha = 0.6f)
            ),
            modifier = Modifier.fillMaxWidth(0.9f)
        ) {
            Column(
                modifier = Modifier.padding(14.dp),
                verticalArrangement = Arrangement.spacedBy(8.dp)
            ) {
                Text(
                    text = if (message.fromUser) "ANDA" else "ASISTEN AXEN",
                    style = MaterialTheme.typography.labelSmall,
                    color = MaterialTheme.colorScheme.primary
                )
                Text(
                    text = if (message.text.isEmpty() && message.streaming) "Menyusun jawaban..." else message.text,
                    style = MaterialTheme.typography.bodyMedium,
                    color = textColor
                )
                if (message.sources.isNotEmpty()) {
                    HorizontalDivider(color = MaterialTheme.colorScheme.outline.copy(alpha = 0.4f))
                    Text(
                        text = "SUMBER WEB",
                        style = MaterialTheme.typography.labelSmall,
                        color = MaterialTheme.colorScheme.onSurfaceVariant
                    )
                    FlowRow(
                        horizontalArrangement = Arrangement.spacedBy(6.dp),
                        verticalArrangement = Arrangement.spacedBy(6.dp)
                    ) {
                        message.sources.take(5).forEach { source ->
                            Surface(
                                color = MaterialTheme.colorScheme.surfaceVariant,
                                shape = RoundedCornerShape(8.dp),
                                modifier = Modifier.clickable { onOpenSource(source) }
                            ) {
                                Row(
                                    modifier = Modifier.padding(horizontal = 8.dp, vertical = 5.dp),
                                    verticalAlignment = Alignment.CenterVertically,
                                    horizontalArrangement = Arrangement.spacedBy(4.dp)
                                ) {
                                    Text(
                                        text = source.title.take(36),
                                        style = MaterialTheme.typography.labelSmall,
                                        color = MaterialTheme.colorScheme.primary
                                    )
                                    Icon(
                                        imageVector = Icons.AutoMirrored.Filled.OpenInNew,
                                        contentDescription = "Buka tautan",
                                        tint = MaterialTheme.colorScheme.primary,
                                        modifier = Modifier.size(12.dp)
                                    )
                                }
                            }
                        }
                    }
                }
            }
        }
    }
}

@Composable
private fun AiPlanDraftTab(
    profile: UserProfile?,
    planDraftState: PlanDraftUiState,
    onGenerate: (String, String, Int, String) -> Unit,
    onSaveAsTemplate: (GeneratedPlanDraft) -> Unit
) {
    var focusPrompt by remember { mutableStateOf("") }
    val goalLabel = profile?.customGoal?.takeIf { it.isNotBlank() }
        ?: profile?.goalEnum?.labelId
        ?: "Kekuatan Umum"
    val expLabel = profile?.experienceEnum?.labelId ?: "Pemula"
    val targetDays = (profile?.weeklyTargetDays ?: 3L).toInt().coerceIn(1, 7)

    LazyColumn(
        modifier = Modifier.fillMaxSize(),
        contentPadding = PaddingValues(16.dp),
        verticalArrangement = Arrangement.spacedBy(14.dp)
    ) {
        item {
            Surface(
                color = MaterialTheme.colorScheme.surface,
                shape = RoundedCornerShape(18.dp),
                border = BorderStroke(1.dp, MaterialTheme.colorScheme.outline.copy(alpha = 0.65f)),
                modifier = Modifier.fillMaxWidth()
            ) {
                Column(
                    modifier = Modifier.padding(16.dp),
                    verticalArrangement = Arrangement.spacedBy(12.dp)
                ) {
                    Text(
                        text = "GENERATOR DRAF RENCANA (JSON TERSTRUKTUR)",
                        style = MaterialTheme.typography.labelSmall,
                        color = MaterialTheme.colorScheme.primary
                    )
                    Text(
                        text = "Susun satu sesi latihan terstruktur berdasarkan profil Anda ($goalLabel, $expLabel, $targetDays hari/minggu). Anda dapat meninjau lalu menyimpannya sebagai rencana latihan pribadi.",
                        style = MaterialTheme.typography.bodySmall,
                        color = MaterialTheme.colorScheme.onSurfaceVariant
                    )
                    OutlinedTextField(
                        value = focusPrompt,
                        onValueChange = { focusPrompt = it.take(180) },
                        label = { Text("Fokus sesi yang diinginkan") },
                        placeholder = { Text("Contoh: Fokus punggung dan kaki dengan dumbel dan mesin") },
                        minLines = 2,
                        modifier = Modifier
                            .fillMaxWidth()
                            .testTag("ai_plan_focus_input")
                    )
                    Button(
                        onClick = { onGenerate(goalLabel, expLabel, targetDays, focusPrompt) },
                        enabled = planDraftState !is PlanDraftUiState.Loading,
                        shape = RoundedCornerShape(14.dp),
                        modifier = Modifier
                            .fillMaxWidth()
                            .height(48.dp)
                            .testTag("ai_plan_generate_button")
                    ) {
                        if (planDraftState is PlanDraftUiState.Loading) {
                            CircularProgressIndicator(
                                modifier = Modifier.size(18.dp),
                                strokeWidth = 2.dp,
                                color = MaterialTheme.colorScheme.onPrimary
                            )
                            Spacer(modifier = Modifier.width(8.dp))
                            Text("Menyusun draf rencana...")
                        } else {
                            Icon(Icons.Filled.AutoAwesome, contentDescription = null, modifier = Modifier.size(18.dp))
                            Spacer(modifier = Modifier.width(8.dp))
                            Text("Buat Draf Rencana")
                        }
                    }
                }
            }
        }

        when (planDraftState) {
            is PlanDraftUiState.Error -> {
                item {
                    AxenErrorBanner(message = planDraftState.message)
                }
            }

            is PlanDraftUiState.Success -> {
                val draft = planDraftState.draft
                item {
                    Surface(
                        color = MaterialTheme.colorScheme.surface,
                        shape = RoundedCornerShape(18.dp),
                        border = BorderStroke(1.dp, MaterialTheme.colorScheme.primary.copy(alpha = 0.55f)),
                        modifier = Modifier.fillMaxWidth()
                    ) {
                        Column(
                            modifier = Modifier.padding(16.dp),
                            verticalArrangement = Arrangement.spacedBy(12.dp)
                        ) {
                            Row(
                                modifier = Modifier.fillMaxWidth(),
                                horizontalArrangement = Arrangement.SpaceBetween,
                                verticalAlignment = Alignment.CenterVertically
                            ) {
                                Text(
                                    text = draft.name,
                                    style = MaterialTheme.typography.titleLarge,
                                    color = MaterialTheme.colorScheme.onSurface,
                                    modifier = Modifier.weight(1f)
                                )
                                AxenTagPill(
                                    text = "DRAF AI",
                                    containerColor = MaterialTheme.colorScheme.primaryContainer,
                                    contentColor = MaterialTheme.colorScheme.primary
                                )
                            }
                            if (draft.description.isNotBlank()) {
                                Text(
                                    text = draft.description,
                                    style = MaterialTheme.typography.bodyMedium,
                                    color = MaterialTheme.colorScheme.onSurfaceVariant
                                )
                            }
                            if (draft.scheduledDays.isNotEmpty()) {
                                Row(horizontalArrangement = Arrangement.spacedBy(6.dp)) {
                                    draft.scheduledDays.forEach { day ->
                                        AxenTagPill(text = day)
                                    }
                                }
                            }
                            if (draft.rationale.isNotBlank()) {
                                Surface(
                                    color = MaterialTheme.colorScheme.surfaceVariant.copy(alpha = 0.6f),
                                    shape = RoundedCornerShape(12.dp),
                                    modifier = Modifier.fillMaxWidth()
                                ) {
                                    Text(
                                        text = draft.rationale,
                                        style = MaterialTheme.typography.bodySmall,
                                        color = MaterialTheme.colorScheme.onSurfaceVariant,
                                        modifier = Modifier.padding(12.dp)
                                    )
                                }
                            }

                            HorizontalDivider(color = MaterialTheme.colorScheme.outline.copy(alpha = 0.5f))

                            draft.exercises.forEach { ex ->
                                Column(verticalArrangement = Arrangement.spacedBy(2.dp)) {
                                    Text(
                                        text = ex.exerciseName,
                                        style = MaterialTheme.typography.titleSmall,
                                        color = MaterialTheme.colorScheme.onSurface
                                    )
                                    Text(
                                        text = "${ex.targetSets} set x ${ex.targetRepMin}-${ex.targetRepMax} rep  •  Istirahat ${ex.restSeconds} dtk",
                                        style = MaterialTheme.typography.bodySmall,
                                        color = MaterialTheme.colorScheme.primary
                                    )
                                    if (ex.notes.isNotBlank()) {
                                        Text(
                                            text = ex.notes,
                                            style = MaterialTheme.typography.bodySmall,
                                            color = MaterialTheme.colorScheme.onSurfaceVariant
                                        )
                                    }
                                }
                            }

                            Button(
                                onClick = { onSaveAsTemplate(draft) },
                                shape = RoundedCornerShape(14.dp),
                                modifier = Modifier
                                    .fillMaxWidth()
                                    .height(48.dp)
                                    .testTag("ai_plan_save_template_button")
                            ) {
                                Icon(Icons.Filled.BookmarkAdd, contentDescription = null, modifier = Modifier.size(18.dp))
                                Spacer(modifier = Modifier.width(8.dp))
                                Text("Simpan sebagai Rencana Latihan")
                            }
                        }
                    }
                }
            }

            else -> Unit
        }
    }
}

@Composable
private fun AiMultimodalTab(
    imageAnalysisState: AiTextUiState,
    videoAnalysisState: AiTextUiState,
    onAnalyzeImage: (Bitmap, String) -> Unit,
    onAnalyzeVideo: (ByteArray, String, String) -> Unit
) {
    val context = LocalContext.current
    val scope = rememberCoroutineScope()

    var selectedBitmap by remember { mutableStateOf<Bitmap?>(null) }
    var imageQuestion by remember { mutableStateOf("") }
    var imagePickerError by remember { mutableStateOf<String?>(null) }

    var selectedVideoBytes by remember { mutableStateOf<ByteArray?>(null) }
    var selectedVideoMime by remember { mutableStateOf("video/mp4") }
    var selectedVideoLabel by remember { mutableStateOf<String?>(null) }
    var videoQuestion by remember { mutableStateOf("") }
    var videoPickerError by remember { mutableStateOf<String?>(null) }

    // Zero-permission Android Photo Picker for images
    val imagePicker = rememberLauncherForActivityResult(
        contract = ActivityResultContracts.PickVisualMedia()
    ) { uri ->
        if (uri == null) return@rememberLauncherForActivityResult
        imagePickerError = null
        scope.launch {
            val decoded = withContext(Dispatchers.IO) {
                runCatching {
                    context.contentResolver.openInputStream(uri)?.use { stream ->
                        val options = BitmapFactory.Options().apply { inSampleSize = 2 }
                        BitmapFactory.decodeStream(stream, null, options)
                    }
                }.getOrNull()
            }
            if (decoded != null) {
                selectedBitmap = decoded
            } else {
                imagePickerError = "Gagal membaca gambar yang dipilih."
            }
        }
    }

    // Zero-permission Android Photo Picker for videos (capped at 20MB inline bytes)
    val videoPicker = rememberLauncherForActivityResult(
        contract = ActivityResultContracts.PickVisualMedia()
    ) { uri ->
        if (uri == null) return@rememberLauncherForActivityResult
        videoPickerError = null
        scope.launch {
            val result = withContext(Dispatchers.IO) {
                runCatching {
                    val mime = context.contentResolver.getType(uri) ?: "video/mp4"
                    var fileName = "Video latihan"
                    var declaredSize = -1L
                    context.contentResolver.query(
                        uri,
                        arrayOf(OpenableColumns.DISPLAY_NAME, OpenableColumns.SIZE),
                        null,
                        null,
                        null
                    )?.use { cursor ->
                        if (cursor.moveToFirst()) {
                            val nameIdx = cursor.getColumnIndex(OpenableColumns.DISPLAY_NAME)
                            val sizeIdx = cursor.getColumnIndex(OpenableColumns.SIZE)
                            if (nameIdx >= 0) fileName = cursor.getString(nameIdx) ?: fileName
                            if (sizeIdx >= 0) declaredSize = cursor.getLong(sizeIdx)
                        }
                    }
                    if (declaredSize > MAX_VIDEO_BYTES) {
                        error("Ukuran video melebihi 20 MB. Pilih klip singkat (5-20 detik).")
                    }
                    val bytes = context.contentResolver.openInputStream(uri)?.use { it.readBytes() }
                        ?: error("Tidak dapat membaca berkas video.")
                    if (bytes.size > MAX_VIDEO_BYTES) {
                        error("Ukuran video melebihi 20 MB. Pilih klip singkat (5-20 detik).")
                    }
                    Triple(bytes, mime, "$fileName (${bytes.size / (1024 * 1024).coerceAtLeast(1)} MB)")
                }
            }
            result.onSuccess { (bytes, mime, label) ->
                selectedVideoBytes = bytes
                selectedVideoMime = mime
                selectedVideoLabel = label
            }.onFailure { err ->
                selectedVideoBytes = null
                selectedVideoLabel = null
                videoPickerError = err.localizedMessage ?: "Gagal memuat video."
            }
        }
    }

    LazyColumn(
        modifier = Modifier.fillMaxSize(),
        contentPadding = PaddingValues(16.dp),
        verticalArrangement = Arrangement.spacedBy(16.dp)
    ) {
        // Image Analysis Card
        item {
            Surface(
                color = MaterialTheme.colorScheme.surface,
                shape = RoundedCornerShape(18.dp),
                border = BorderStroke(1.dp, MaterialTheme.colorScheme.outline.copy(alpha = 0.65f)),
                modifier = Modifier.fillMaxWidth()
            ) {
                Column(
                    modifier = Modifier.padding(16.dp),
                    verticalArrangement = Arrangement.spacedBy(12.dp)
                ) {
                    Text(
                        text = "ANALISIS FOTO ALAT & CATATAN (GEMINI 4 NEON)",
                        style = MaterialTheme.typography.labelSmall,
                        color = MaterialTheme.colorScheme.primary
                    )
                    Text(
                        text = "Pilih foto mesin gym, posisi setup, atau catatan latihan kertas untuk mendapatkan penjelasan teknis.",
                        style = MaterialTheme.typography.bodySmall,
                        color = MaterialTheme.colorScheme.onSurfaceVariant
                    )
                    OutlinedButton(
                        onClick = {
                            imagePicker.launch(
                                PickVisualMediaRequest(ActivityResultContracts.PickVisualMedia.ImageOnly)
                            )
                        },
                        shape = RoundedCornerShape(12.dp),
                        modifier = Modifier
                            .fillMaxWidth()
                            .height(48.dp)
                            .testTag("ai_pick_image_button")
                    ) {
                        Icon(Icons.Filled.Image, contentDescription = null, modifier = Modifier.size(18.dp))
                        Spacer(modifier = Modifier.width(8.dp))
                        Text(if (selectedBitmap == null) "Pilih Foto dari Galeri" else "Ganti Foto")
                    }

                    selectedBitmap?.let { bmp ->
                        Image(
                            bitmap = bmp.asImageBitmap(),
                            contentDescription = "Foto yang dipilih",
                            contentScale = ContentScale.Crop,
                            modifier = Modifier
                                .fillMaxWidth()
                                .height(190.dp)
                                .clip(RoundedCornerShape(12.dp))
                        )
                    }

                    if (!imagePickerError.isNullOrBlank()) {
                        AxenErrorBanner(message = imagePickerError!!)
                    }

                    OutlinedTextField(
                        value = imageQuestion,
                        onValueChange = { imageQuestion = it.take(180) },
                        label = { Text("Pertanyaan tentang foto (opsional)") },
                        placeholder = { Text("Contoh: Otot apa yang dilatih mesin ini?") },
                        singleLine = true,
                        modifier = Modifier.fillMaxWidth()
                    )

                    Button(
                        onClick = {
                            selectedBitmap?.let { onAnalyzeImage(it, imageQuestion) }
                        },
                        enabled = selectedBitmap != null && imageAnalysisState !is AiTextUiState.Loading,
                        shape = RoundedCornerShape(14.dp),
                        modifier = Modifier
                            .fillMaxWidth()
                            .height(48.dp)
                            .testTag("ai_analyze_image_button")
                    ) {
                        Text(
                            if (imageAnalysisState is AiTextUiState.Loading) "Menganalisis foto..."
                            else "Analisis Foto"
                        )
                    }

                    AiTextResultBox(state = imageAnalysisState)
                }
            }
        }

        // Video Analysis Card
        item {
            Surface(
                color = MaterialTheme.colorScheme.surface,
                shape = RoundedCornerShape(18.dp),
                border = BorderStroke(1.dp, MaterialTheme.colorScheme.outline.copy(alpha = 0.65f)),
                modifier = Modifier.fillMaxWidth()
            ) {
                Column(
                    modifier = Modifier.padding(16.dp),
                    verticalArrangement = Arrangement.spacedBy(12.dp)
                ) {
                    Text(
                        text = "EVALUASI VIDEO GERAKAN (GEMINI 4 NEON)",
                        style = MaterialTheme.typography.labelSmall,
                        color = MaterialTheme.colorScheme.primary
                    )
                    Text(
                        text = "Pilih klip video angkatan singkat (maksimal 20 MB) untuk observasi tempo, stabilitas, dan lintasan beban.",
                        style = MaterialTheme.typography.bodySmall,
                        color = MaterialTheme.colorScheme.onSurfaceVariant
                    )
                    OutlinedButton(
                        onClick = {
                            videoPicker.launch(
                                PickVisualMediaRequest(ActivityResultContracts.PickVisualMedia.VideoOnly)
                            )
                        },
                        shape = RoundedCornerShape(12.dp),
                        modifier = Modifier
                            .fillMaxWidth()
                            .height(48.dp)
                            .testTag("ai_pick_video_button")
                    ) {
                        Icon(Icons.Filled.Videocam, contentDescription = null, modifier = Modifier.size(18.dp))
                        Spacer(modifier = Modifier.width(8.dp))
                        Text(if (selectedVideoLabel == null) "Pilih Klip Video (<= 20 MB)" else "Ganti Klip Video")
                    }

                    selectedVideoLabel?.let { label ->
                        Row(
                            verticalAlignment = Alignment.CenterVertically,
                            horizontalArrangement = Arrangement.spacedBy(8.dp)
                        ) {
                            Icon(
                                imageVector = Icons.Filled.SmartDisplay,
                                contentDescription = null,
                                tint = MaterialTheme.colorScheme.primary,
                                modifier = Modifier.size(18.dp)
                            )
                            Text(
                                text = label,
                                style = MaterialTheme.typography.bodySmall,
                                color = MaterialTheme.colorScheme.onSurface
                            )
                        }
                    }

                    if (!videoPickerError.isNullOrBlank()) {
                        AxenErrorBanner(message = videoPickerError!!)
                    }

                    OutlinedTextField(
                        value = videoQuestion,
                        onValueChange = { videoQuestion = it.take(180) },
                        label = { Text("Fokus evaluasi video (opsional)") },
                        placeholder = { Text("Contoh: Cek kedalaman squat dan posisi punggung bawah") },
                        singleLine = true,
                        modifier = Modifier.fillMaxWidth()
                    )

                    Button(
                        onClick = {
                            selectedVideoBytes?.let { bytes ->
                                onAnalyzeVideo(bytes, selectedVideoMime, videoQuestion)
                            }
                        },
                        enabled = selectedVideoBytes != null && videoAnalysisState !is AiTextUiState.Loading,
                        shape = RoundedCornerShape(14.dp),
                        modifier = Modifier
                            .fillMaxWidth()
                            .height(48.dp)
                            .testTag("ai_analyze_video_button")
                    ) {
                        Text(
                            if (videoAnalysisState is AiTextUiState.Loading) "Menganalisis video..."
                            else "Analisis Video"
                        )
                    }

                    AiTextResultBox(state = videoAnalysisState)
                }
            }
        }
    }
}

@Composable
private fun AiTextResultBox(state: AiTextUiState) {
    when (state) {
        AiTextUiState.Idle -> Unit
        AiTextUiState.Loading -> {
            Row(
                verticalAlignment = Alignment.CenterVertically,
                horizontalArrangement = Arrangement.spacedBy(10.dp)
            ) {
                CircularProgressIndicator(modifier = Modifier.size(18.dp), strokeWidth = 2.dp)
                Text(
                    text = "Memproses dengan Gemini 4 Neon...",
                    style = MaterialTheme.typography.bodySmall,
                    color = MaterialTheme.colorScheme.onSurfaceVariant
                )
            }
        }

        is AiTextUiState.Streaming -> {
            Surface(
                color = MaterialTheme.colorScheme.surfaceVariant.copy(alpha = 0.6f),
                shape = RoundedCornerShape(12.dp),
                modifier = Modifier.fillMaxWidth()
            ) {
                Text(
                    text = state.text,
                    style = MaterialTheme.typography.bodyMedium,
                    color = MaterialTheme.colorScheme.onSurface,
                    modifier = Modifier.padding(12.dp)
                )
            }
        }

        is AiTextUiState.Success -> {
            Surface(
                color = MaterialTheme.colorScheme.surfaceVariant.copy(alpha = 0.6f),
                shape = RoundedCornerShape(12.dp),
                modifier = Modifier.fillMaxWidth()
            ) {
                Text(
                    text = state.text,
                    style = MaterialTheme.typography.bodyMedium,
                    color = MaterialTheme.colorScheme.onSurface,
                    modifier = Modifier.padding(12.dp)
                )
            }
        }

        is AiTextUiState.Error -> {
            AxenErrorBanner(message = state.message)
        }
    }
}

@Composable
private fun AiVisualGeneratorTab(
    selectedResolution: AiImageResolution,
    imageGenState: ImageGenUiState,
    onSelectResolution: (AiImageResolution) -> Unit,
    onGenerateVisual: (String) -> Unit
) {
    var promptText by remember { mutableStateOf("") }
    val presetPrompts = remember {
        listOf(
            "Diagram teknis posisi barbel Romanian Deadlift tampak samping",
            "Ilustrasi anatomi otot punggung atas saat Lat Pulldown",
            "Poster minimalis tata letak zona latihan kekuatan gym modern"
        )
    }

    LazyColumn(
        modifier = Modifier.fillMaxSize(),
        contentPadding = PaddingValues(16.dp),
        verticalArrangement = Arrangement.spacedBy(14.dp)
    ) {
        item {
            Surface(
                color = MaterialTheme.colorScheme.surface,
                shape = RoundedCornerShape(18.dp),
                border = BorderStroke(1.dp, MaterialTheme.colorScheme.outline.copy(alpha = 0.65f)),
                modifier = Modifier.fillMaxWidth()
            ) {
                Column(
                    modifier = Modifier.padding(16.dp),
                    verticalArrangement = Arrangement.spacedBy(12.dp)
                ) {
                    Text(
                        text = "GENERATOR VISUAL LATIHAN (NANO BANANA 3)",
                        style = MaterialTheme.typography.labelSmall,
                        color = MaterialTheme.colorScheme.primary
                    )
                    Text(
                        text = "Buat diagram referensi latihan, ilustrasi kelompok otot, atau visual program dengan pilihan resolusi 1K, 2K, atau 4K.",
                        style = MaterialTheme.typography.bodySmall,
                        color = MaterialTheme.colorScheme.onSurfaceVariant
                    )

                    Row(
                        modifier = Modifier
                            .fillMaxWidth()
                            .horizontalScroll(rememberScrollState()),
                        horizontalArrangement = Arrangement.spacedBy(8.dp)
                    ) {
                        presetPrompts.forEach { preset ->
                            FilterChip(
                                selected = promptText == preset,
                                onClick = { promptText = preset },
                                label = { Text(preset.take(36) + "...", style = MaterialTheme.typography.labelSmall) }
                            )
                        }
                    }

                    OutlinedTextField(
                        value = promptText,
                        onValueChange = { promptText = it.take(300) },
                        label = { Text("Deskripsi visual latihan") },
                        placeholder = { Text("Contoh: Diagram posisi kaki dan punggung untuk Barbell Back Squat") },
                        minLines = 2,
                        modifier = Modifier
                            .fillMaxWidth()
                            .testTag("ai_visual_prompt_input")
                    )

                    Column(verticalArrangement = Arrangement.spacedBy(6.dp)) {
                        Text(
                            text = "Resolusi Output",
                            style = MaterialTheme.typography.titleSmall,
                            color = MaterialTheme.colorScheme.onSurface
                        )
                        Row(horizontalArrangement = Arrangement.spacedBy(8.dp)) {
                            AiImageResolution.entries.forEach { res ->
                                FilterChip(
                                    selected = selectedResolution == res,
                                    onClick = { onSelectResolution(res) },
                                    label = { Text(res.label, fontWeight = FontWeight.SemiBold) },
                                    modifier = Modifier.testTag("ai_resolution_${res.label.lowercase()}")
                                )
                            }
                        }
                    }

                    Button(
                        onClick = { onGenerateVisual(promptText) },
                        enabled = imageGenState !is ImageGenUiState.Loading && promptText.isNotBlank(),
                        shape = RoundedCornerShape(14.dp),
                        modifier = Modifier
                            .fillMaxWidth()
                            .height(50.dp)
                            .testTag("ai_visual_generate_button")
                    ) {
                        if (imageGenState is ImageGenUiState.Loading) {
                            CircularProgressIndicator(
                                modifier = Modifier.size(18.dp),
                                strokeWidth = 2.dp,
                                color = MaterialTheme.colorScheme.onPrimary
                            )
                            Spacer(modifier = Modifier.width(8.dp))
                            Text("Membuat visual ${selectedResolution.label}...")
                        } else {
                            Icon(Icons.Filled.AutoAwesome, contentDescription = null, modifier = Modifier.size(18.dp))
                            Spacer(modifier = Modifier.width(8.dp))
                            Text("Buat Visual (${selectedResolution.label})")
                        }
                    }
                }
            }
        }

        when (imageGenState) {
            ImageGenUiState.Idle -> Unit
            ImageGenUiState.Loading -> {
                item {
                    Surface(
                        color = MaterialTheme.colorScheme.surface,
                        shape = RoundedCornerShape(18.dp),
                        border = BorderStroke(1.dp, MaterialTheme.colorScheme.outline.copy(alpha = 0.65f)),
                        modifier = Modifier.fillMaxWidth()
                    ) {
                        Column(
                            modifier = Modifier
                                .fillMaxWidth()
                                .padding(28.dp),
                            horizontalAlignment = Alignment.CenterHorizontally,
                            verticalArrangement = Arrangement.spacedBy(10.dp)
                        ) {
                            CircularProgressIndicator()
                            Text(
                                text = "Menghasilkan ilustrasi resolusi ${selectedResolution.label}...",
                                style = MaterialTheme.typography.bodyMedium,
                                color = MaterialTheme.colorScheme.onSurface
                            )
                            Text(
                                text = "Resolusi tinggi dapat membutuhkan waktu hingga 60 detik.",
                                style = MaterialTheme.typography.bodySmall,
                                color = MaterialTheme.colorScheme.onSurfaceVariant
                            )
                        }
                    }
                }
            }

            is ImageGenUiState.Error -> {
                item {
                    AxenErrorBanner(message = imageGenState.message)
                }
            }

            is ImageGenUiState.Success -> {
                item {
                    Surface(
                        color = MaterialTheme.colorScheme.surface,
                        shape = RoundedCornerShape(18.dp),
                        border = BorderStroke(1.dp, MaterialTheme.colorScheme.primary.copy(alpha = 0.55f)),
                        modifier = Modifier.fillMaxWidth()
                    ) {
                        Column(
                            modifier = Modifier.padding(14.dp),
                            verticalArrangement = Arrangement.spacedBy(10.dp)
                        ) {
                            Row(
                                modifier = Modifier.fillMaxWidth(),
                                horizontalArrangement = Arrangement.SpaceBetween,
                                verticalAlignment = Alignment.CenterVertically
                            ) {
                                Text(
                                    text = "HASIL VISUAL",
                                    style = MaterialTheme.typography.labelSmall,
                                    color = MaterialTheme.colorScheme.primary
                                )
                                AxenTagPill(
                                    text = "Resolusi ${imageGenState.resolution.label}",
                                    containerColor = MaterialTheme.colorScheme.primaryContainer,
                                    contentColor = MaterialTheme.colorScheme.primary
                                )
                            }
                            Image(
                                bitmap = imageGenState.bitmap.asImageBitmap(),
                                contentDescription = "Visual latihan yang dihasilkan AI",
                                contentScale = ContentScale.Crop,
                                modifier = Modifier
                                    .fillMaxWidth()
                                    .aspectRatio(1f)
                                    .clip(RoundedCornerShape(14.dp))
                            )
                        }
                    }
                }
            }
        }
    }
}
