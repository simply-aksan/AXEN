package com.example.data.ai

import android.graphics.Bitmap
import android.util.Log
import com.example.data.catalog.ExerciseCatalog
import com.example.data.model.EquipmentType
import com.example.data.model.MuscleGroup
import com.example.data.model.TemplateExercise
import com.google.firebase.Firebase
import com.google.firebase.ai.GenerativeModel
import com.google.firebase.ai.ai
import com.google.firebase.ai.type.AspectRatio
import com.google.firebase.ai.type.Content
import com.google.firebase.ai.type.ImageConfig
import com.google.firebase.ai.type.ImagePart
import com.google.firebase.ai.type.ImageSize
import com.google.firebase.ai.type.QuotaExceededException
import com.google.firebase.ai.type.RequestTimeoutException
import com.google.firebase.ai.type.ResponseModality
import com.google.firebase.ai.type.Schema
import com.google.firebase.ai.type.ServerException
import com.google.firebase.ai.type.ThinkingLevel
import com.google.firebase.ai.type.Tool
import com.google.firebase.ai.type.content
import com.google.firebase.ai.type.generationConfig
import com.google.firebase.ai.type.thinkingConfig
import kotlinx.coroutines.CancellationException
import kotlinx.coroutines.TimeoutCancellationException
import kotlinx.coroutines.currentCoroutineContext
import kotlinx.coroutines.ensureActive
import kotlinx.coroutines.withTimeout
import org.json.JSONObject

private const val TAG = "AxenAiService"
private const val PRIMARY_TIMEOUT_MS = 25_000L
private const val FALLBACK_TIMEOUT_MS = 35_000L
private const val IMAGE_GEN_TIMEOUT_MS = 60_000L

private val TRANSIENT_HTTP_STATUS_REGEX = Regex("\\b(?:429|503|504)\\b")
private val NON_TRANSIENT_HTTP_STATUS_REGEX = Regex("\\b(?:400|401|403)\\b")
private val TRANSIENT_SERVER_ERROR_PHRASES = listOf(
    "unavailable",
    "overloaded",
    "high demand",
    "resource exhausted",
    "resource_exhausted",
    "quota",
    "rate limit",
    "too many requests",
    "deadline exceeded"
)

enum class AiImageResolution(val label: String, val sdkSize: ImageSize) {
    RES_1K("1K", ImageSize.SIZE_1K),
    RES_2K("2K", ImageSize.SIZE_2K),
    RES_4K("4K", ImageSize.SIZE_4K)
}

data class GroundingSource(
    val title: String,
    val uri: String
)

data class GroundedAiResponse(
    val text: String,
    val sources: List<GroundingSource> = emptyList()
)

data class GeneratedPlanDraft(
    val name: String,
    val description: String,
    val scheduledDays: List<String>,
    val exercises: List<TemplateExercise>,
    val rationale: String
)

class AxenAiService {

    private val coachSystemInstruction = content {
        text(
            """
            Anda adalah Asisten Latihan AXEN untuk platform latihan kekuatan dan kebugaran berbasis data.
            Gaya bahasa: Bahasa Indonesia yang alami, tenang, objektif, dan disiplin tanpa slogan berlebihan atau merendahkan pengguna.
            Aturan ketat:
            1. Jangan pernah mengarang catatan latihan pengguna atau mengklaim hasil fisik tertentu.
            2. Jangan mendiagnosis kondisi medis, cedera, atau meresepkan perawatan medis; arahkan ke tenaga medis atau fisioterapis bila ada nyeri tajam atau cedera.
            3. Jelaskan rekomendasi sebagai saran draf yang perlu ditinjau pengguna.
            4. Berikan panduan latihan kekuatan yang terstruktur, praktis, dan jelas.
            """.trimIndent()
        )
    }

    private fun createGeneralModel(
        modelName: String,
        level: ThinkingLevel,
        enableSearch: Boolean = false
    ): GenerativeModel = Firebase.ai.generativeModel(
        modelName = modelName,
        generationConfig = generationConfig {
            thinkingConfig = thinkingConfig {
                thinkingLevel = level
            }
        },
        systemInstruction = coachSystemInstruction,
        tools = if (enableSearch) listOf(Tool.googleSearch()) else null
    )

    private val primaryChatModel by lazy {
        createGeneralModel("gemini-4-hydrogen", ThinkingLevel.LOW, enableSearch = false)
    }

    private val groundedSearchModel by lazy {
        createGeneralModel("gemini-4-hydrogen", ThinkingLevel.LOW, enableSearch = true)
    }

    private val fallbackFastModel by lazy {
        createGeneralModel("gemini-3.5-flash-lite", ThinkingLevel.MINIMAL, enableSearch = false)
    }

    private val multimodalNeonModel by lazy {
        createGeneralModel("gemini-4-neon", ThinkingLevel.LOW, enableSearch = false)
    }

    private val planSchema = Schema.obj(
        properties = mapOf(
            "name" to Schema.string(description = "Nama singkat rencana latihan (maks 60 karakter)"),
            "description" to Schema.string(description = "Deskripsi fokus latihan dalam Bahasa Indonesia"),
            "scheduledDays" to Schema.array(
                items = Schema.enumeration(listOf("SEN", "SEL", "RAB", "KAM", "JUM", "SAB", "MIN")),
                description = "Hari latihan yang disarankan"
            ),
            "rationale" to Schema.string(description = "Penjelasan singkat mengapa susunan ini cocok dan hal yang perlu diperhatikan pengguna"),
            "exercises" to Schema.array(
                items = Schema.obj(
                    properties = mapOf(
                        "exerciseName" to Schema.string(description = "Nama gerakan latihan kekuatan"),
                        "muscleGroup" to Schema.enumeration(
                            listOf("CHEST", "BACK", "SHOULDERS", "ARMS", "LEGS", "CORE", "FULL_BODY")
                        ),
                        "equipment" to Schema.enumeration(
                            listOf("BARBELL", "DUMBBELL", "MACHINE", "CABLE", "BODYWEIGHT", "KETTLEBELL", "OTHER")
                        ),
                        "targetSets" to Schema.integer(description = "Jumlah set target (1-6)"),
                        "targetRepMin" to Schema.integer(description = "Repetisi minimal (3-20)"),
                        "targetRepMax" to Schema.integer(description = "Repetisi maksimal (5-25)"),
                        "restSeconds" to Schema.integer(description = "Durasi istirahat dalam detik (45-180)"),
                        "notes" to Schema.string(description = "Catatan teknis singkat")
                    )
                ),
                description = "Daftar 4 sampai 7 gerakan latihan"
            )
        )
    )

    private fun planConfig(level: ThinkingLevel) = generationConfig {
        responseMimeType = "application/json"
        responseSchema = planSchema
        maxOutputTokens = 4096
        thinkingConfig = thinkingConfig {
            thinkingLevel = level
        }
    }

    private val primaryPlanModel by lazy {
        Firebase.ai.generativeModel(
            modelName = "gemini-4-hydrogen",
            generationConfig = planConfig(ThinkingLevel.LOW),
            systemInstruction = coachSystemInstruction
        )
    }

    private val fallbackPlanModel by lazy {
        Firebase.ai.generativeModel(
            modelName = "gemini-3.5-flash-lite",
            generationConfig = planConfig(ThinkingLevel.MINIMAL),
            systemInstruction = coachSystemInstruction
        )
    }

    private fun isTransientAiFailure(e: Exception): Boolean {
        if (e is RequestTimeoutException || e is QuotaExceededException) {
            return true
        }
        if (e is ServerException) {
            val message = e.message.orEmpty().lowercase()
            if ("app check" in message || NON_TRANSIENT_HTTP_STATUS_REGEX.containsMatchIn(message)) {
                return false
            }
            return TRANSIENT_HTTP_STATUS_REGEX.containsMatchIn(message) ||
                TRANSIENT_SERVER_ERROR_PHRASES.any { phrase -> phrase in message }
        }
        return false
    }

    private suspend fun <T> runWithFallback(
        primary: GenerativeModel,
        fallback: GenerativeModel,
        block: suspend (GenerativeModel) -> T
    ): T {
        try {
            return withTimeout(PRIMARY_TIMEOUT_MS) { block(primary) }
        } catch (e: TimeoutCancellationException) {
            currentCoroutineContext().ensureActive()
            Log.w(TAG, "Primary model timed out after ${PRIMARY_TIMEOUT_MS}ms; falling back", e)
        } catch (e: CancellationException) {
            throw e
        } catch (e: Exception) {
            if (!isTransientAiFailure(e)) {
                throw e
            }
            Log.w(TAG, "Primary model hit transient error; falling back", e)
        }
        return withTimeout(FALLBACK_TIMEOUT_MS) { block(fallback) }
    }

    suspend fun sendChatMessageStream(
        history: List<Content>,
        userMessage: String,
        useGoogleSearch: Boolean,
        onDelta: (String) -> Unit
    ): GroundedAiResponse {
        val primary = if (useGoogleSearch) groundedSearchModel else primaryChatModel
        return runWithFallback(primary = primary, fallback = fallbackFastModel) { model ->
            val chat = model.startChat(history = history)
            val accumulated = StringBuilder()
            val sources = linkedMapOf<String, GroundingSource>()

            chat.sendMessageStream(userMessage).collect { chunk ->
                val delta = chunk.text
                if (!delta.isNullOrEmpty()) {
                    accumulated.append(delta)
                    onDelta(accumulated.toString())
                }
                val groundingChunks = chunk.candidates.firstOrNull()
                    ?.groundingMetadata
                    ?.groundingChunks
                    .orEmpty()
                for (gc in groundingChunks) {
                    val web = gc.web
                    val uri = web?.uri
                    val title = web?.title
                    if (!uri.isNullOrBlank()) {
                        sources[uri] = GroundingSource(
                            title = title?.takeIf { it.isNotBlank() } ?: uri,
                            uri = uri
                        )
                    }
                }
            }
            GroundedAiResponse(
                text = accumulated.toString(),
                sources = sources.values.toList()
            )
        }
    }

    suspend fun searchGroundedStrengthQuery(
        query: String,
        onDelta: (String) -> Unit
    ): GroundedAiResponse {
        val prompt = """
            Jawab pertanyaan latihan kekuatan dan ilmu olahraga berikut secara akurat menggunakan sumber web terkini.
            Berikan ringkasan praktis dalam Bahasa Indonesia dan cantumkan batasan jika relevan.
            Pertanyaan: $query
        """.trimIndent()

        return runWithFallback(primary = groundedSearchModel, fallback = fallbackFastModel) { model ->
            val accumulated = StringBuilder()
            val sources = linkedMapOf<String, GroundingSource>()
            model.generateContentStream(prompt).collect { chunk ->
                val delta = chunk.text
                if (!delta.isNullOrEmpty()) {
                    accumulated.append(delta)
                    onDelta(accumulated.toString())
                }
                val groundingChunks = chunk.candidates.firstOrNull()
                    ?.groundingMetadata
                    ?.groundingChunks
                    .orEmpty()
                for (gc in groundingChunks) {
                    val web = gc.web
                    val uri = web?.uri
                    val title = web?.title
                    if (!uri.isNullOrBlank()) {
                        sources[uri] = GroundingSource(
                            title = title?.takeIf { it.isNotBlank() } ?: uri,
                            uri = uri
                        )
                    }
                }
            }
            GroundedAiResponse(
                text = accumulated.toString(),
                sources = sources.values.toList()
            )
        }
    }

    suspend fun summarizeTrainingHistory(
        contextSummary: String,
        onDelta: (String) -> Unit
    ): String {
        val prompt = """
            Ringkas catatan latihan pengguna di bawah ini secara singkat, objektif, dan mendukung dalam Bahasa Indonesia.
            Soroti: konsistensi sesi, tren beban/volume dari data nyata yang tersedia, dan 2 saran praktis konservatif untuk sesi berikutnya.
            Jangan mengarang angka atau sesi di luar data yang diberikan.

            Data latihan nyata pengguna:
            $contextSummary
        """.trimIndent()

        return runWithFallback(primary = primaryChatModel, fallback = fallbackFastModel) { model ->
            val accumulated = StringBuilder()
            model.generateContentStream(prompt).collect { chunk ->
                val delta = chunk.text
                if (!delta.isNullOrEmpty()) {
                    accumulated.append(delta)
                    onDelta(accumulated.toString())
                }
            }
            accumulated.toString()
        }
    }

    suspend fun generateDraftWorkoutPlan(
        goalLabel: String,
        experienceLabel: String,
        daysPerWeek: Int,
        focusPrompt: String
    ): GeneratedPlanDraft {
        val knownNames = ExerciseCatalog.builtInExercises.take(24).joinToString(", ") { it.name }
        val prompt = """
            Susun satu draf rencana latihan kekuatan dalam format JSON sesuai skema.
            Profil pengguna:
            - Tujuan: $goalLabel
            - Pengalaman: $experienceLabel
            - Target hari per minggu: $daysPerWeek hari
            - Fokus permintaan pengguna: $focusPrompt
            Prioritaskan nama gerakan umum seperti: $knownNames.
            Pastikan setiap gerakan memiliki jumlah set (2-5), rentang repetisi realistis, dan durasi istirahat (60-150 detik).
        """.trimIndent()

        val jsonString = runWithFallback(
            primary = primaryPlanModel,
            fallback = fallbackPlanModel
        ) { model ->
            val buffer = StringBuilder()
            model.generateContentStream(prompt).collect { chunk ->
                buffer.append(chunk.text.orEmpty())
            }
            buffer.toString()
        }

        if (jsonString.isBlank()) {
            throw IllegalStateException("Model mengembalikan respons kosong.")
        }

        val json = JSONObject(jsonString)
        val name = json.optString("name", "Rencana Latihan Draf").take(80)
        val description = json.optString("description", "").take(300)
        val rationale = json.optString("rationale", "")
        val daysArr = json.optJSONArray("scheduledDays")
        val scheduledDays = if (daysArr != null) {
            (0 until daysArr.length()).mapNotNull { idx -> daysArr.optString(idx).takeIf { it.isNotBlank() } }
        } else emptyList()

        val exArr = json.optJSONArray("exercises")
        val exercises = mutableListOf<TemplateExercise>()
        if (exArr != null) {
            for (i in 0 until exArr.length()) {
                val obj = exArr.optJSONObject(i) ?: continue
                val exName = obj.optString("exerciseName", "").trim()
                if (exName.isEmpty()) continue
                val matched = ExerciseCatalog.builtInExercises.firstOrNull {
                    it.name.equals(exName, ignoreCase = true) ||
                        it.aliases.any { alias -> alias.equals(exName, ignoreCase = true) }
                }
                val exId = matched?.id ?: exName.lowercase()
                    .replace(Regex("[^a-z0-9]+"), "_")
                    .trim('_')
                    .take(64)
                    .ifEmpty { "custom_ex_$i" }
                val muscle = matched?.primaryMuscle
                    ?: MuscleGroup.fromRaw(obj.optString("muscleGroup")).name
                val equip = matched?.equipment
                    ?: EquipmentType.fromRaw(obj.optString("equipment")).name
                val sets = obj.optInt("targetSets", 3).coerceIn(1, 8).toLong()
                val repMin = obj.optInt("targetRepMin", 8).coerceIn(1, 30).toLong()
                val repMax = obj.optInt("targetRepMax", 10).coerceIn(repMin.toInt(), 40).toLong()
                val rest = obj.optInt("restSeconds", 90).coerceIn(30, 300).toLong()
                val notes = obj.optString("notes", "").take(160)

                exercises.add(
                    TemplateExercise(
                        exerciseId = exId,
                        exerciseName = matched?.name ?: exName,
                        muscleGroup = muscle,
                        equipment = equip,
                        targetSets = sets,
                        targetRepMin = repMin,
                        targetRepMax = repMax,
                        restSeconds = rest,
                        notes = notes
                    )
                )
            }
        }

        return GeneratedPlanDraft(
            name = name,
            description = description,
            scheduledDays = scheduledDays.distinct().take(7),
            exercises = exercises,
            rationale = rationale
        )
    }

    suspend fun analyzeWorkoutImage(
        bitmap: Bitmap,
        userQuestion: String,
        onDelta: (String) -> Unit
    ): String {
        val question = userQuestion.trim().ifBlank {
            "Identifikasi alat gym, catatan latihan, atau posisi gerakan pada gambar ini, lalu berikan penjelasan teknis singkat dan panduan penggunaan yang aman dalam Bahasa Indonesia."
        }
        val prompt = content {
            image(bitmap)
            text(
                """
                $question
                Catatan penting: Jawab dalam Bahasa Indonesia yang jelas dan terstruktur. Jangan memberikan diagnosis medis.
                """.trimIndent()
            )
        }

        return runWithFallback(
            primary = multimodalNeonModel,
            fallback = primaryChatModel
        ) { model ->
            val accumulated = StringBuilder()
            model.generateContentStream(prompt).collect { chunk ->
                val delta = chunk.text
                if (!delta.isNullOrEmpty()) {
                    accumulated.append(delta)
                    onDelta(accumulated.toString())
                }
            }
            accumulated.toString()
        }
    }

    suspend fun analyzeWorkoutVideo(
        videoBytes: ByteArray,
        mimeType: String,
        userQuestion: String,
        onDelta: (String) -> Unit
    ): String {
        require(videoBytes.size <= 20 * 1024 * 1024) {
            "Ukuran video melebihi batas 20 MB. Pilih klip singkat (5-20 detik)."
        }
        val question = userQuestion.trim().ifBlank {
            "Analisis video latihan ini: identifikasi gerakan, tempo, stabilitas tubuh, lintasan beban, hal yang sudah baik, dan 2-3 saran perbaikan teknik yang aman dalam Bahasa Indonesia."
        }
        val prompt = content {
            inlineData(videoBytes, mimeType)
            text(
                """
                $question
                Berikan observasi objektif berdasarkan video. Sertakan pengingat bahwa ini adalah evaluasi edukatif, bukan nasihat medis.
                """.trimIndent()
            )
        }

        return runWithFallback(
            primary = multimodalNeonModel,
            fallback = primaryChatModel
        ) { model ->
            val accumulated = StringBuilder()
            model.generateContentStream(prompt).collect { chunk ->
                val delta = chunk.text
                if (!delta.isNullOrEmpty()) {
                    accumulated.append(delta)
                    onDelta(accumulated.toString())
                }
            }
            accumulated.toString()
        }
    }

    suspend fun generateTrainingVisual(
        promptText: String,
        resolution: AiImageResolution
    ): Bitmap {
        val config = generationConfig {
            responseModalities = listOf(ResponseModality.IMAGE)
            imageConfig = ImageConfig.builder()
                .setAspectRatio(AspectRatio.SQUARE_1x1)
                .setImageSize(resolution.sdkSize)
                .build()
        }

        val imageModel = Firebase.ai.generativeModel(
            modelName = "gemini-nano-banana-3",
            generationConfig = config
        )

        val enrichedPrompt = """
            Clean technical strength-training visual illustration for AXEN fitness platform: $promptText.
            Style: crisp dark slate studio background, precise anatomical or gym equipment clarity, high contrast electric cyan accent highlights, modern minimalist technical diagram aesthetic, no watermarks.
        """.trimIndent()

        val response = withTimeout(IMAGE_GEN_TIMEOUT_MS) {
            imageModel.generateContent(enrichedPrompt)
        }

        val imagePart = response.candidates.firstOrNull()
            ?.content?.parts?.filterIsInstance<ImagePart>()
            ?.firstOrNull()

        return imagePart?.image
            ?: throw IllegalStateException("Model tidak mengembalikan gambar.")
    }
}
