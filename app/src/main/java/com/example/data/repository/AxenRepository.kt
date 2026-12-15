package com.example.data.repository

import android.content.Context
import com.example.R
import com.example.core.OperationType
import com.example.core.handleFirestoreError
import com.example.core.unwrapFirestoreError
import com.example.data.model.CustomExerciseDoc
import com.example.data.model.ExperienceLevel
import com.example.data.model.PersonalRecord
import com.example.data.model.SessionExerciseLog
import com.example.data.model.SessionStatus
import com.example.data.model.StrengthMath
import com.example.data.model.TemplateExercise
import com.example.data.model.TrainingGoal
import com.example.data.model.UserProfile
import com.example.data.model.WeightUnit
import com.example.data.model.WorkoutSession
import com.example.data.model.WorkoutTemplate
import com.google.firebase.Firebase
import com.google.firebase.Timestamp
import com.google.firebase.auth.FirebaseAuth
import com.google.firebase.auth.auth
import com.google.firebase.firestore.DocumentSnapshot
import com.google.firebase.firestore.FieldValue
import com.google.firebase.firestore.FirebaseFirestore
import com.google.firebase.firestore.snapshots
import kotlinx.coroutines.CancellationException
import kotlinx.coroutines.flow.Flow
import kotlinx.coroutines.flow.catch
import kotlinx.coroutines.flow.emitAll
import kotlinx.coroutines.flow.flow
import kotlinx.coroutines.flow.map
import kotlinx.coroutines.tasks.await

class AxenRepository(
    private val db: FirebaseFirestore,
    private val auth: FirebaseAuth = Firebase.auth
) {
    constructor(context: Context) : this(
        FirebaseFirestore.getInstance(
            context.applicationContext.getString(R.string.firestore_database_id)
        )
    )

    private fun requireUserId(): String =
        auth.currentUser?.uid
            ?: throw IllegalStateException("Pengguna harus masuk dengan Google terlebih dahulu.")

    private fun userDoc(uid: String) = db.collection("users").document(uid)

    // --- Real-time Observers ---

    fun observeProfile(userId: String): Flow<UserProfile?> = flow {
        require(userId.isNotBlank()) { "userId tidak boleh kosong" }
        val path = "users/$userId"
        emitAll(
            userDoc(userId)
                .snapshots()
                .map { snapshot ->
                    if (snapshot.exists()) {
                        snapshot.toObject(
                            UserProfile::class.java,
                            DocumentSnapshot.ServerTimestampBehavior.ESTIMATE
                        )
                    } else null
                }
                .catch { error ->
                    val fsError = unwrapFirestoreError(error)
                    if (fsError == null && error is CancellationException) throw error
                    val toLog = fsError ?: (error as? Exception)
                    if (toLog != null && auth.currentUser?.uid == userId) {
                        handleFirestoreError(toLog, OperationType.GET, path)
                    }
                    throw error
                }
        )
    }

    fun observeTemplates(userId: String): Flow<List<WorkoutTemplate>> = flow {
        require(userId.isNotBlank()) { "userId tidak boleh kosong" }
        val path = "users/$userId/templates"
        emitAll(
            userDoc(userId).collection("templates")
                .snapshots()
                .map { snapshot ->
                    snapshot.toObjects(
                        WorkoutTemplate::class.java,
                        DocumentSnapshot.ServerTimestampBehavior.ESTIMATE
                    ).sortedByDescending { it.updatedAt ?: it.createdAt ?: Timestamp(0, 0) }
                }
                .catch { error ->
                    val fsError = unwrapFirestoreError(error)
                    if (fsError == null && error is CancellationException) throw error
                    val toLog = fsError ?: (error as? Exception)
                    if (toLog != null && auth.currentUser?.uid == userId) {
                        handleFirestoreError(toLog, OperationType.LIST, path)
                    }
                    throw error
                }
        )
    }

    fun observeSessions(userId: String): Flow<List<WorkoutSession>> = flow {
        require(userId.isNotBlank()) { "userId tidak boleh kosong" }
        val path = "users/$userId/sessions"
        emitAll(
            userDoc(userId).collection("sessions")
                .snapshots()
                .map { snapshot ->
                    snapshot.toObjects(
                        WorkoutSession::class.java,
                        DocumentSnapshot.ServerTimestampBehavior.ESTIMATE
                    ).sortedByDescending { it.startedAt ?: it.createdAt ?: Timestamp(0, 0) }
                }
                .catch { error ->
                    val fsError = unwrapFirestoreError(error)
                    if (fsError == null && error is CancellationException) throw error
                    val toLog = fsError ?: (error as? Exception)
                    if (toLog != null && auth.currentUser?.uid == userId) {
                        handleFirestoreError(toLog, OperationType.LIST, path)
                    }
                    throw error
                }
        )
    }

    fun observePersonalRecords(userId: String): Flow<List<PersonalRecord>> = flow {
        require(userId.isNotBlank()) { "userId tidak boleh kosong" }
        val path = "users/$userId/personalRecords"
        emitAll(
            userDoc(userId).collection("personalRecords")
                .snapshots()
                .map { snapshot ->
                    snapshot.toObjects(
                        PersonalRecord::class.java,
                        DocumentSnapshot.ServerTimestampBehavior.ESTIMATE
                    ).sortedByDescending { it.achievedAt ?: it.updatedAt ?: Timestamp(0, 0) }
                }
                .catch { error ->
                    val fsError = unwrapFirestoreError(error)
                    if (fsError == null && error is CancellationException) throw error
                    val toLog = fsError ?: (error as? Exception)
                    if (toLog != null && auth.currentUser?.uid == userId) {
                        handleFirestoreError(toLog, OperationType.LIST, path)
                    }
                    throw error
                }
        )
    }

    fun observeCustomExercises(userId: String): Flow<List<CustomExerciseDoc>> = flow {
        require(userId.isNotBlank()) { "userId tidak boleh kosong" }
        val path = "users/$userId/customExercises"
        emitAll(
            userDoc(userId).collection("customExercises")
                .snapshots()
                .map { snapshot ->
                    snapshot.toObjects(
                        CustomExerciseDoc::class.java,
                        DocumentSnapshot.ServerTimestampBehavior.ESTIMATE
                    ).sortedBy { it.name.lowercase() }
                }
                .catch { error ->
                    val fsError = unwrapFirestoreError(error)
                    if (fsError == null && error is CancellationException) throw error
                    val toLog = fsError ?: (error as? Exception)
                    if (toLog != null && auth.currentUser?.uid == userId) {
                        handleFirestoreError(toLog, OperationType.LIST, path)
                    }
                    throw error
                }
        )
    }

    // --- Profile Mutations ---

    suspend fun saveProfile(
        displayName: String,
        experienceLevel: ExperienceLevel,
        trainingGoal: TrainingGoal,
        customGoal: String?,
        preferredUnit: WeightUnit,
        weeklyTargetDays: Int,
        bodyWeightKg: Double?,
        heightCm: Double?,
        darkThemeEnabled: Boolean,
        onboardingDone: Boolean,
        isExisting: Boolean
    ): Result<Unit> {
        var docPath = "users/${auth.currentUser?.uid ?: "unauthenticated"}"
        return try {
            val uid = requireUserId()
            val cleanName = displayName.trim().take(80).ifBlank { "Atlet Axen" }
            val cleanCustomGoal = customGoal?.trim()?.take(120)?.takeIf { it.isNotEmpty() }
            val safeDays = weeklyTargetDays.coerceIn(1, 7).toLong()
            val safeWeight = bodyWeightKg?.takeIf { it in 20.0..400.0 }
            val safeHeight = heightCm?.takeIf { it in 80.0..280.0 }

            val ref = userDoc(uid)
            docPath = ref.path

            val baseFields = mutableMapOf<String, Any?>(
                "displayName" to cleanName,
                "experienceLevel" to experienceLevel.name,
                "trainingGoal" to trainingGoal.name,
                "customGoal" to cleanCustomGoal,
                "preferredUnit" to preferredUnit.name,
                "weeklyTargetDays" to safeDays,
                "bodyWeightKg" to safeWeight,
                "heightCm" to safeHeight,
                "darkThemeEnabled" to darkThemeEnabled,
                "onboardingDone" to onboardingDone,
                "updatedAt" to FieldValue.serverTimestamp()
            )

            if (isExisting) {
                val updatePayload = baseFields.filterValues { it != null }
                    .mapValues { it.value!! }
                ref.update(updatePayload).await()
            } else {
                baseFields["userId"] = uid
                baseFields["createdAt"] = FieldValue.serverTimestamp()
                val createPayload = baseFields.filterValues { it != null }
                    .mapValues { it.value!! }
                ref.set(createPayload).await()
            }
            Result.success(Unit)
        } catch (e: CancellationException) {
            throw e
        } catch (e: Exception) {
            handleFirestoreError(
                e,
                if (isExisting) OperationType.UPDATE else OperationType.CREATE,
                docPath
            )
            Result.failure(e)
        }
    }

    suspend fun updateThemePreference(darkThemeEnabled: Boolean): Result<Unit> {
        var docPath = "users/${auth.currentUser?.uid ?: "unauthenticated"}"
        return try {
            val uid = requireUserId()
            val ref = userDoc(uid)
            docPath = ref.path
            ref.update(
                mapOf(
                    "darkThemeEnabled" to darkThemeEnabled,
                    "updatedAt" to FieldValue.serverTimestamp()
                )
            ).await()
            Result.success(Unit)
        } catch (e: CancellationException) {
            throw e
        } catch (e: Exception) {
            handleFirestoreError(e, OperationType.UPDATE, docPath)
            Result.failure(e)
        }
    }

    // --- Workout Template Mutations ---

    suspend fun saveTemplate(
        existingId: String?,
        name: String,
        description: String,
        scheduledDays: List<String>,
        exercises: List<TemplateExercise>
    ): Result<String> {
        var docPath = "users/${auth.currentUser?.uid ?: "unauthenticated"}/templates"
        return try {
            val uid = requireUserId()
            val cleanName = name.trim().take(80)
            require(cleanName.isNotEmpty()) { "Nama rencana latihan wajib diisi." }
            val cleanDesc = description.trim().take(300)
            val cleanDays = scheduledDays.distinct().take(7)
            val cleanExercises = exercises.take(30).map { it.toMap() }

            val col = userDoc(uid).collection("templates")
            if (existingId.isNullOrBlank()) {
                val docRef = col.document()
                docPath = docRef.path
                val payload = mapOf(
                    "userId" to uid,
                    "name" to cleanName,
                    "description" to cleanDesc,
                    "scheduledDays" to cleanDays,
                    "exercises" to cleanExercises,
                    "createdAt" to FieldValue.serverTimestamp(),
                    "updatedAt" to FieldValue.serverTimestamp()
                )
                docRef.set(payload).await()
                Result.success(docRef.id)
            } else {
                val docRef = col.document(existingId)
                docPath = docRef.path
                val payload = mapOf(
                    "name" to cleanName,
                    "description" to cleanDesc,
                    "scheduledDays" to cleanDays,
                    "exercises" to cleanExercises,
                    "updatedAt" to FieldValue.serverTimestamp()
                )
                docRef.update(payload).await()
                Result.success(existingId)
            }
        } catch (e: CancellationException) {
            throw e
        } catch (e: Exception) {
            handleFirestoreError(
                e,
                if (existingId.isNullOrBlank()) OperationType.CREATE else OperationType.UPDATE,
                docPath
            )
            Result.failure(e)
        }
    }

    suspend fun deleteTemplate(templateId: String): Result<Unit> {
        var docPath = "users/${auth.currentUser?.uid ?: "unauthenticated"}/templates/$templateId"
        return try {
            val uid = requireUserId()
            require(templateId.isNotBlank()) { "ID rencana tidak valid." }
            val docRef = userDoc(uid).collection("templates").document(templateId)
            docPath = docRef.path
            docRef.delete().await()
            Result.success(Unit)
        } catch (e: CancellationException) {
            throw e
        } catch (e: Exception) {
            handleFirestoreError(e, OperationType.DELETE, docPath)
            Result.failure(e)
        }
    }

    // --- Live Workout Session Mutations ---

    suspend fun createWorkoutSession(
        title: String,
        sourceTemplateId: String,
        exercises: List<SessionExerciseLog>
    ): Result<String> {
        var docPath = "users/${auth.currentUser?.uid ?: "unauthenticated"}/sessions"
        return try {
            val uid = requireUserId()
            val cleanTitle = title.trim().take(100).ifBlank { "Sesi Latihan" }
            val docRef = userDoc(uid).collection("sessions").document()
            docPath = docRef.path
            val trimmedExercises = exercises.take(30)
            val payload = mapOf(
                "userId" to uid,
                "title" to cleanTitle,
                "sourceTemplateId" to sourceTemplateId.take(128),
                "status" to SessionStatus.ACTIVE.name,
                "durationSeconds" to 0L,
                "totalVolumeKg" to StrengthMath.computeTotalVolumeKg(trimmedExercises),
                "completedSetsCount" to StrengthMath.computeCompletedSetsCount(trimmedExercises),
                "notes" to "",
                "exercises" to trimmedExercises.map { it.toMap() },
                "startedAt" to FieldValue.serverTimestamp(),
                "createdAt" to FieldValue.serverTimestamp(),
                "updatedAt" to FieldValue.serverTimestamp()
            )
            docRef.set(payload).await()
            Result.success(docRef.id)
        } catch (e: CancellationException) {
            throw e
        } catch (e: Exception) {
            handleFirestoreError(e, OperationType.CREATE, docPath)
            Result.failure(e)
        }
    }

    suspend fun updateLiveSession(
        sessionId: String,
        title: String,
        status: SessionStatus,
        durationSeconds: Long,
        notes: String,
        exercises: List<SessionExerciseLog>
    ): Result<Unit> {
        var docPath = "users/${auth.currentUser?.uid ?: "unauthenticated"}/sessions/$sessionId"
        return try {
            val uid = requireUserId()
            require(sessionId.isNotBlank()) { "ID sesi tidak valid." }
            require(status != SessionStatus.COMPLETED) { "Gunakan finishWorkoutSession untuk menyelesaikan sesi." }

            val docRef = userDoc(uid).collection("sessions").document(sessionId)
            docPath = docRef.path
            val trimmedExercises = exercises.take(30)
            val payload = mapOf(
                "title" to title.trim().take(100).ifBlank { "Sesi Latihan" },
                "status" to status.name,
                "durationSeconds" to durationSeconds.coerceIn(0L, 86400L),
                "totalVolumeKg" to StrengthMath.computeTotalVolumeKg(trimmedExercises).coerceIn(0.0, 1000000.0),
                "completedSetsCount" to StrengthMath.computeCompletedSetsCount(trimmedExercises).coerceIn(0L, 500L),
                "notes" to notes.trim().take(500),
                "exercises" to trimmedExercises.map { it.toMap() },
                "updatedAt" to FieldValue.serverTimestamp()
            )
            docRef.update(payload).await()
            Result.success(Unit)
        } catch (e: CancellationException) {
            throw e
        } catch (e: Exception) {
            handleFirestoreError(e, OperationType.UPDATE, docPath)
            Result.failure(e)
        }
    }

    suspend fun finishWorkoutSession(
        sessionId: String,
        title: String,
        durationSeconds: Long,
        notes: String,
        exercises: List<SessionExerciseLog>,
        existingRecords: Map<String, PersonalRecord>
    ): Result<List<String>> {
        var docPath = "users/${auth.currentUser?.uid ?: "unauthenticated"}/sessions/$sessionId"
        return try {
            val uid = requireUserId()
            require(sessionId.isNotBlank()) { "ID sesi tidak valid." }
            val docRef = userDoc(uid).collection("sessions").document(sessionId)
            docPath = docRef.path
            val trimmedExercises = exercises.take(30)

            val payload = mapOf(
                "title" to title.trim().take(100).ifBlank { "Sesi Latihan" },
                "status" to SessionStatus.COMPLETED.name,
                "durationSeconds" to durationSeconds.coerceIn(0L, 86400L),
                "totalVolumeKg" to StrengthMath.computeTotalVolumeKg(trimmedExercises).coerceIn(0.0, 1000000.0),
                "completedSetsCount" to StrengthMath.computeCompletedSetsCount(trimmedExercises).coerceIn(0L, 500L),
                "notes" to notes.trim().take(500),
                "exercises" to trimmedExercises.map { it.toMap() },
                "finishedAt" to FieldValue.serverTimestamp(),
                "updatedAt" to FieldValue.serverTimestamp()
            )
            docRef.update(payload).await()

            // Evaluate & persist Personal Records per exercise
            val brokenRecordNames = mutableListOf<String>()
            for (ex in trimmedExercises) {
                val validSets = ex.sets.filter { it.completed && it.reps > 0L && it.weightKg >= 0.0 }
                if (validSets.isEmpty()) continue
                val cleanExId = ex.exerciseId.replace(Regex("[^a-zA-Z0-9_\\-]"), "_").take(80)
                if (cleanExId.isEmpty()) continue

                val prev = existingRecords[cleanExId]
                var heaviestWeight = prev?.heaviestWeightKg ?: 0.0
                var heaviestReps = prev?.heaviestReps ?: 1L
                var mostRepsWeight = prev?.mostRepsWeightKg ?: 0.0
                var mostRepsCount = prev?.mostRepsCount ?: 1L
                var best1Rm = prev?.estimatedOneRmKg ?: 0.0
                var improved = prev == null

                for (s in validSets) {
                    if (s.weightKg > heaviestWeight || (s.weightKg == heaviestWeight && s.reps > heaviestReps)) {
                        heaviestWeight = s.weightKg
                        heaviestReps = s.reps
                        improved = true
                    }
                    if (s.reps > mostRepsCount || (s.reps == mostRepsCount && s.weightKg > mostRepsWeight)) {
                        mostRepsCount = s.reps
                        mostRepsWeight = s.weightKg
                        improved = true
                    }
                    val est = StrengthMath.estimateOneRmKg(s.weightKg, s.reps)
                    if (est > best1Rm) {
                        best1Rm = est
                        improved = true
                    }
                }

                if (improved) {
                    val prRef = userDoc(uid).collection("personalRecords").document(cleanExId)
                    docPath = prRef.path
                    val prAlreadyExists = prev != null || prRef.get().await().exists()
                    if (!prAlreadyExists) {
                        prRef.set(
                            mapOf(
                                "userId" to uid,
                                "exerciseId" to cleanExId,
                                "exerciseName" to ex.exerciseName.take(100),
                                "heaviestWeightKg" to heaviestWeight.coerceIn(0.0, 2000.0),
                                "heaviestReps" to heaviestReps.coerceIn(1L, 500L),
                                "mostRepsWeightKg" to mostRepsWeight.coerceIn(0.0, 2000.0),
                                "mostRepsCount" to mostRepsCount.coerceIn(1L, 500L),
                                "estimatedOneRmKg" to best1Rm.coerceIn(0.0, 3000.0),
                                "sessionId" to sessionId,
                                "achievedAt" to FieldValue.serverTimestamp(),
                                "createdAt" to FieldValue.serverTimestamp(),
                                "updatedAt" to FieldValue.serverTimestamp()
                            )
                        ).await()
                    } else {
                        prRef.update(
                            mapOf(
                                "exerciseName" to ex.exerciseName.take(100),
                                "heaviestWeightKg" to heaviestWeight.coerceIn(0.0, 2000.0),
                                "heaviestReps" to heaviestReps.coerceIn(1L, 500L),
                                "mostRepsWeightKg" to mostRepsWeight.coerceIn(0.0, 2000.0),
                                "mostRepsCount" to mostRepsCount.coerceIn(1L, 500L),
                                "estimatedOneRmKg" to best1Rm.coerceIn(0.0, 3000.0),
                                "sessionId" to sessionId,
                                "achievedAt" to FieldValue.serverTimestamp(),
                                "updatedAt" to FieldValue.serverTimestamp()
                            )
                        ).await()
                    }
                    brokenRecordNames.add(ex.exerciseName)
                }
            }

            Result.success(brokenRecordNames)
        } catch (e: CancellationException) {
            throw e
        } catch (e: Exception) {
            handleFirestoreError(e, OperationType.UPDATE, docPath)
            Result.failure(e)
        }
    }

    suspend fun deleteSession(sessionId: String): Result<Unit> {
        var docPath = "users/${auth.currentUser?.uid ?: "unauthenticated"}/sessions/$sessionId"
        return try {
            val uid = requireUserId()
            require(sessionId.isNotBlank()) { "ID sesi tidak valid." }
            val docRef = userDoc(uid).collection("sessions").document(sessionId)
            docPath = docRef.path
            docRef.delete().await()
            Result.success(Unit)
        } catch (e: CancellationException) {
            throw e
        } catch (e: Exception) {
            handleFirestoreError(e, OperationType.DELETE, docPath)
            Result.failure(e)
        }
    }

    // --- Custom Exercises ---

    suspend fun addCustomExercise(
        name: String,
        primaryMuscle: String,
        equipment: String,
        movementPattern: String,
        description: String
    ): Result<String> {
        var docPath = "users/${auth.currentUser?.uid ?: "unauthenticated"}/customExercises"
        return try {
            val uid = requireUserId()
            val cleanName = name.trim().take(80)
            require(cleanName.isNotEmpty()) { "Nama gerakan wajib diisi." }
            val docRef = userDoc(uid).collection("customExercises").document()
            docPath = docRef.path
            docRef.set(
                mapOf(
                    "userId" to uid,
                    "name" to cleanName,
                    "aliases" to emptyList<String>(),
                    "primaryMuscle" to primaryMuscle,
                    "equipment" to equipment,
                    "movementPattern" to movementPattern,
                    "description" to description.trim().take(400),
                    "createdAt" to FieldValue.serverTimestamp(),
                    "updatedAt" to FieldValue.serverTimestamp()
                )
            ).await()
            Result.success(docRef.id)
        } catch (e: CancellationException) {
            throw e
        } catch (e: Exception) {
            handleFirestoreError(e, OperationType.CREATE, docPath)
            Result.failure(e)
        }
    }

    suspend fun deleteAllUserData(): Result<Unit> {
        var docPath = "users/${auth.currentUser?.uid ?: "unauthenticated"}"
        return try {
            val uid = requireUserId()
            val subCollections = listOf("templates", "sessions", "personalRecords", "customExercises")
            for (sub in subCollections) {
                val snap = userDoc(uid).collection(sub).get().await()
                for (doc in snap.documents) {
                    docPath = doc.reference.path
                    doc.reference.delete().await()
                }
            }
            docPath = userDoc(uid).path
            userDoc(uid).delete().await()
            Result.success(Unit)
        } catch (e: CancellationException) {
            throw e
        } catch (e: Exception) {
            handleFirestoreError(e, OperationType.DELETE, docPath)
            Result.failure(e)
        }
    }
}
