package com.example.viewmodel

import android.util.Log
import androidx.lifecycle.ViewModel
import androidx.lifecycle.ViewModelProvider
import androidx.lifecycle.ViewModelProvider.AndroidViewModelFactory.Companion.APPLICATION_KEY
import androidx.lifecycle.viewModelScope
import androidx.lifecycle.viewmodel.initializer
import androidx.lifecycle.viewmodel.viewModelFactory
import com.example.R
import com.example.core.unwrapFirestoreError
import com.example.data.catalog.ExerciseCatalog
import com.example.data.model.CustomExerciseDoc
import com.example.data.model.ExerciseDefinition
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
import com.example.data.model.WorkoutSetLog
import com.example.data.model.WorkoutTemplate
import com.example.data.repository.AxenRepository
import com.google.firebase.firestore.FirebaseFirestore
import kotlinx.coroutines.CancellationException
import kotlinx.coroutines.Job
import kotlinx.coroutines.delay
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.SharingStarted
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.asStateFlow
import kotlinx.coroutines.flow.catch
import kotlinx.coroutines.flow.combine
import kotlinx.coroutines.flow.map
import kotlinx.coroutines.flow.stateIn
import kotlinx.coroutines.flow.update
import kotlinx.coroutines.launch

sealed interface DataUiState<out T> {
    data object Loading : DataUiState<Nothing>
    data class Success<T>(val data: T) : DataUiState<T>
    data class Error(val message: String) : DataUiState<Nothing>
}

data class ActiveWorkoutDraft(
    val sessionId: String = "",
    val title: String = "Sesi Latihan",
    val sourceTemplateId: String = "",
    val status: SessionStatus = SessionStatus.ACTIVE,
    val elapsedSeconds: Long = 0L,
    val notes: String = "",
    val exercises: List<SessionExerciseLog> = emptyList(),
    val saveState: SaveStatus = SaveStatus.Idle
)

sealed interface SaveStatus {
    data object Idle : SaveStatus
    data object Saving : SaveStatus
    data object Saved : SaveStatus
    data class Failed(val message: String) : SaveStatus
}

data class RestTimerState(
    val remainingSeconds: Int = 0,
    val totalSeconds: Int = 90,
    val running: Boolean = false
)

data class FinishedSessionSummary(
    val sessionTitle: String,
    val durationSeconds: Long,
    val completedSetsCount: Long,
    val totalVolumeKg: Double,
    val brokenRecordNames: List<String>
)

class AxenMainViewModel(
    private val repository: AxenRepository,
    val currentUserId: String
) : ViewModel() {

    val profileState: StateFlow<DataUiState<UserProfile?>> = repository.observeProfile(currentUserId)
        .map<UserProfile?, DataUiState<UserProfile?>> { DataUiState.Success(it) }
        .catch { error ->
            val fsError = unwrapFirestoreError(error)
            if (fsError == null && error is CancellationException) throw error
            val root = fsError ?: error
            Log.w(TAG, "Error observing profile", root)
            emit(DataUiState.Error(root.localizedMessage ?: "Gagal memuat profil pengguna."))
        }
        .stateIn(viewModelScope, SharingStarted.WhileSubscribed(5000L), DataUiState.Loading)

    val templatesState: StateFlow<DataUiState<List<WorkoutTemplate>>> = repository.observeTemplates(currentUserId)
        .map<List<WorkoutTemplate>, DataUiState<List<WorkoutTemplate>>> { DataUiState.Success(it) }
        .catch { error ->
            val fsError = unwrapFirestoreError(error)
            if (fsError == null && error is CancellationException) throw error
            val root = fsError ?: error
            Log.w(TAG, "Error observing templates", root)
            emit(DataUiState.Error(root.localizedMessage ?: "Gagal memuat rencana latihan."))
        }
        .stateIn(viewModelScope, SharingStarted.WhileSubscribed(5000L), DataUiState.Loading)

    val sessionsState: StateFlow<DataUiState<List<WorkoutSession>>> = repository.observeSessions(currentUserId)
        .map<List<WorkoutSession>, DataUiState<List<WorkoutSession>>> { DataUiState.Success(it) }
        .catch { error ->
            val fsError = unwrapFirestoreError(error)
            if (fsError == null && error is CancellationException) throw error
            val root = fsError ?: error
            Log.w(TAG, "Error observing sessions", root)
            emit(DataUiState.Error(root.localizedMessage ?: "Gagal memuat riwayat sesi."))
        }
        .stateIn(viewModelScope, SharingStarted.WhileSubscribed(5000L), DataUiState.Loading)

    val personalRecordsState: StateFlow<DataUiState<List<PersonalRecord>>> = repository.observePersonalRecords(currentUserId)
        .map<List<PersonalRecord>, DataUiState<List<PersonalRecord>>> { DataUiState.Success(it) }
        .catch { error ->
            val fsError = unwrapFirestoreError(error)
            if (fsError == null && error is CancellationException) throw error
            val root = fsError ?: error
            Log.w(TAG, "Error observing PRs", root)
            emit(DataUiState.Error(root.localizedMessage ?: "Gagal memuat rekor pribadi."))
        }
        .stateIn(viewModelScope, SharingStarted.WhileSubscribed(5000L), DataUiState.Loading)

    val customExercisesState: StateFlow<List<CustomExerciseDoc>> = repository.observeCustomExercises(currentUserId)
        .catch { error ->
            val fsError = unwrapFirestoreError(error)
            if (fsError == null && error is CancellationException) throw error
            Log.w(TAG, "Error observing custom exercises", fsError ?: error)
            emit(emptyList())
        }
        .stateIn(viewModelScope, SharingStarted.WhileSubscribed(5000L), emptyList())

    val allExercises: StateFlow<List<ExerciseDefinition>> = customExercisesState
        .map { customDocs ->
            customDocs.map { it.toDefinition() } + ExerciseCatalog.builtInExercises
        }
        .stateIn(viewModelScope, SharingStarted.WhileSubscribed(5000L), ExerciseCatalog.builtInExercises)

    // In-progress live workout state
    private val _activeWorkout = MutableStateFlow<ActiveWorkoutDraft?>(null)
    val activeWorkout: StateFlow<ActiveWorkoutDraft?> = _activeWorkout.asStateFlow()

    private val _restTimer = MutableStateFlow(RestTimerState())
    val restTimer: StateFlow<RestTimerState> = _restTimer.asStateFlow()

    private val _finishedSummary = MutableStateFlow<FinishedSessionSummary?>(null)
    val finishedSummary: StateFlow<FinishedSessionSummary?> = _finishedSummary.asStateFlow()

    private val _snackbarMessage = MutableStateFlow<String?>(null)
    val snackbarMessage: StateFlow<String?> = _snackbarMessage.asStateFlow()

    private val _isBusy = MutableStateFlow(false)
    val isBusy: StateFlow<Boolean> = _isBusy.asStateFlow()

    private var elapsedTickerJob: Job? = null
    private var restTickerJob: Job? = null
    private var autoSaveJob: Job? = null

    init {
        // Auto-restore an in-progress (ACTIVE/PAUSED) session from Firestore on cold start
        viewModelScope.launch {
            sessionsState.collect { state ->
                if (state is DataUiState.Success && _activeWorkout.value == null) {
                    val unfinished = state.data.firstOrNull {
                        it.statusEnum == SessionStatus.ACTIVE || it.statusEnum == SessionStatus.PAUSED
                    }
                    if (unfinished != null) {
                        _activeWorkout.value = ActiveWorkoutDraft(
                            sessionId = unfinished.id,
                            title = unfinished.title,
                            sourceTemplateId = unfinished.sourceTemplateId,
                            status = unfinished.statusEnum,
                            elapsedSeconds = unfinished.durationSeconds,
                            notes = unfinished.notes,
                            exercises = unfinished.exercises,
                            saveState = SaveStatus.Saved
                        )
                        if (unfinished.statusEnum == SessionStatus.ACTIVE) {
                            startElapsedTicker()
                        }
                    }
                }
            }
        }
    }

    fun clearSnackbar() {
        _snackbarMessage.value = null
    }

    fun showMessage(message: String) {
        _snackbarMessage.value = message
    }

    fun dismissFinishedSummary() {
        _finishedSummary.value = null
    }

    // --- Profile & Onboarding ---

    fun saveProfile(
        displayName: String,
        experienceLevel: ExperienceLevel,
        trainingGoal: TrainingGoal,
        customGoal: String?,
        preferredUnit: WeightUnit,
        weeklyTargetDays: Int,
        bodyWeightKg: Double?,
        heightCm: Double?,
        darkThemeEnabled: Boolean,
        onboardingDone: Boolean = true,
        onComplete: () -> Unit = {}
    ) {
        viewModelScope.launch {
            _isBusy.value = true
            val isExisting = (profileState.value as? DataUiState.Success)?.data != null
            val result = repository.saveProfile(
                displayName = displayName,
                experienceLevel = experienceLevel,
                trainingGoal = trainingGoal,
                customGoal = customGoal,
                preferredUnit = preferredUnit,
                weeklyTargetDays = weeklyTargetDays,
                bodyWeightKg = bodyWeightKg,
                heightCm = heightCm,
                darkThemeEnabled = darkThemeEnabled,
                onboardingDone = onboardingDone,
                isExisting = isExisting
            )
            _isBusy.value = false
            result.onSuccess {
                _snackbarMessage.value = "Profil tersimpan."
                onComplete()
            }.onFailure {
                _snackbarMessage.value = "Profil belum tersimpan. Coba lagi."
            }
        }
    }

    fun toggleDarkTheme(enabled: Boolean) {
        viewModelScope.launch {
            val existing = (profileState.value as? DataUiState.Success)?.data
            if (existing != null) {
                repository.updateThemePreference(enabled).onFailure {
                    _snackbarMessage.value = "Gagal memperbarui tema."
                }
            }
        }
    }

    // --- Templates ---

    fun saveTemplate(
        existingId: String?,
        name: String,
        description: String,
        scheduledDays: List<String>,
        exercises: List<TemplateExercise>,
        onSaved: () -> Unit = {}
    ) {
        viewModelScope.launch {
            _isBusy.value = true
            val result = repository.saveTemplate(existingId, name, description, scheduledDays, exercises)
            _isBusy.value = false
            result.onSuccess {
                _snackbarMessage.value = "Rencana latihan tersimpan."
                onSaved()
            }.onFailure {
                _snackbarMessage.value = it.localizedMessage ?: "Rencana belum tersimpan. Coba lagi."
            }
        }
    }

    fun adoptStarterPreset(preset: ExerciseCatalog.StarterTemplatePreset) {
        saveTemplate(
            existingId = null,
            name = preset.name,
            description = preset.description,
            scheduledDays = preset.scheduledDays,
            exercises = preset.exercises
        )
    }

    fun deleteTemplate(templateId: String) {
        viewModelScope.launch {
            repository.deleteTemplate(templateId).onSuccess {
                _snackbarMessage.value = "Rencana latihan dihapus."
            }.onFailure {
                _snackbarMessage.value = "Gagal menghapus rencana latihan."
            }
        }
    }

    fun addCustomExercise(
        name: String,
        primaryMuscle: String,
        equipment: String,
        movementPattern: String,
        description: String,
        onAdded: () -> Unit = {}
    ) {
        viewModelScope.launch {
            _isBusy.value = true
            val result = repository.addCustomExercise(
                name = name,
                primaryMuscle = primaryMuscle,
                equipment = equipment,
                movementPattern = movementPattern,
                description = description
            )
            _isBusy.value = false
            result.onSuccess {
                _snackbarMessage.value = "Gerakan kustom ditambahkan."
                onAdded()
            }.onFailure {
                _snackbarMessage.value = "Gagal menambahkan gerakan kustom."
            }
        }
    }

    // --- Live Workout Session Flow ---

    fun startWorkoutFromTemplate(template: WorkoutTemplate, onStarted: () -> Unit = {}) {
        if (_activeWorkout.value != null) {
            onStarted()
            return
        }
        val previousSessions = (sessionsState.value as? DataUiState.Success)?.data
            ?.filter { it.statusEnum == SessionStatus.COMPLETED }
            .orEmpty()

        val initialExercises = template.exercises.map { tplEx ->
            val lastSets = findPreviousSetsForExercise(tplEx.exerciseId, previousSessions)
            val setCount = tplEx.targetSets.toInt().coerceIn(1, 10)
            val sets = (1..setCount).map { idx ->
                val prevSet = lastSets.getOrNull(idx - 1) ?: lastSets.lastOrNull()
                WorkoutSetLog(
                    setNumber = idx.toLong(),
                    weightKg = prevSet?.weightKg ?: 0.0,
                    reps = prevSet?.reps ?: tplEx.targetRepMin,
                    completed = false,
                    note = ""
                )
            }
            SessionExerciseLog(
                exerciseId = tplEx.exerciseId,
                exerciseName = tplEx.exerciseName,
                muscleGroup = tplEx.muscleGroup,
                equipment = tplEx.equipment,
                restSeconds = tplEx.restSeconds,
                notes = tplEx.notes,
                sets = sets
            )
        }
        createAndActivateSession(
            title = template.name,
            sourceTemplateId = template.id,
            exercises = initialExercises,
            onStarted = onStarted
        )
    }

    fun startEmptyWorkout(title: String = "Latihan Bebas", onStarted: () -> Unit = {}) {
        if (_activeWorkout.value != null) {
            onStarted()
            return
        }
        createAndActivateSession(
            title = title,
            sourceTemplateId = "",
            exercises = emptyList(),
            onStarted = onStarted
        )
    }

    private fun createAndActivateSession(
        title: String,
        sourceTemplateId: String,
        exercises: List<SessionExerciseLog>,
        onStarted: () -> Unit
    ) {
        viewModelScope.launch {
            _isBusy.value = true
            val result = repository.createWorkoutSession(title, sourceTemplateId, exercises)
            _isBusy.value = false
            result.onSuccess { sessionId ->
                _activeWorkout.value = ActiveWorkoutDraft(
                    sessionId = sessionId,
                    title = title,
                    sourceTemplateId = sourceTemplateId,
                    status = SessionStatus.ACTIVE,
                    elapsedSeconds = 0L,
                    notes = "",
                    exercises = exercises,
                    saveState = SaveStatus.Saved
                )
                startElapsedTicker()
                onStarted()
            }.onFailure {
                _snackbarMessage.value = "Sesi latihan belum bisa dimulai. Coba lagi."
            }
        }
    }

    private fun findPreviousSetsForExercise(
        exerciseId: String,
        completedSessions: List<WorkoutSession>
    ): List<WorkoutSetLog> {
        for (session in completedSessions) {
            val match = session.exercises.firstOrNull { it.exerciseId == exerciseId }
            if (match != null) {
                val done = match.sets.filter { it.completed }
                if (done.isNotEmpty()) return done
            }
        }
        return emptyList()
    }

    fun getPreviousRecordHint(exerciseId: String): String? {
        val completed = (sessionsState.value as? DataUiState.Success)?.data
            ?.filter { it.statusEnum == SessionStatus.COMPLETED }
            .orEmpty()
        val lastSets = findPreviousSetsForExercise(exerciseId, completed)
        if (lastSets.isEmpty()) return null
        val unit = (profileState.value as? DataUiState.Success)?.data?.unitEnum ?: WeightUnit.KG
        val best = lastSets.maxByOrNull { it.weightKg * it.reps } ?: lastSets.first()
        return "Sesi lalu: ${StrengthMath.formatWeight(best.weightKg, unit)} x ${best.reps} rep (${lastSets.size} set)"
    }

    fun addExerciseToActiveSession(exercise: ExerciseDefinition) {
        val current = _activeWorkout.value ?: return
        val completed = (sessionsState.value as? DataUiState.Success)?.data
            ?.filter { it.statusEnum == SessionStatus.COMPLETED }
            .orEmpty()
        val prevSets = findPreviousSetsForExercise(exercise.id, completed)
        val firstSet = WorkoutSetLog(
            setNumber = 1L,
            weightKg = prevSets.firstOrNull()?.weightKg ?: 0.0,
            reps = prevSets.firstOrNull()?.reps ?: 8L,
            completed = false
        )
        val newEx = SessionExerciseLog(
            exerciseId = exercise.id,
            exerciseName = exercise.name,
            muscleGroup = exercise.primaryMuscle,
            equipment = exercise.equipment,
            restSeconds = 90L,
            notes = "",
            sets = listOf(firstSet)
        )
        mutateActiveWorkout { it.copy(exercises = it.exercises + newEx) }
    }

    fun removeExerciseFromActiveSession(exerciseIndex: Int) {
        mutateActiveWorkout { draft ->
            if (exerciseIndex !in draft.exercises.indices) draft
            else draft.copy(exercises = draft.exercises.filterIndexed { idx, _ -> idx != exerciseIndex })
        }
    }

    fun addSetToExercise(exerciseIndex: Int) {
        mutateActiveWorkout { draft ->
            val updated = draft.exercises.mapIndexed { idx, ex ->
                if (idx != exerciseIndex) ex
                else {
                    val last = ex.sets.lastOrNull()
                    val nextSet = WorkoutSetLog(
                        setNumber = (ex.sets.size + 1).toLong(),
                        weightKg = last?.weightKg ?: 0.0,
                        reps = last?.reps ?: 8L,
                        completed = false,
                        note = ""
                    )
                    ex.copy(sets = ex.sets + nextSet)
                }
            }
            draft.copy(exercises = updated)
        }
    }

    fun removeSetFromExercise(exerciseIndex: Int, setIndex: Int) {
        mutateActiveWorkout { draft ->
            val updated = draft.exercises.mapIndexed { idx, ex ->
                if (idx != exerciseIndex || setIndex !in ex.sets.indices) ex
                else {
                    val remaining = ex.sets
                        .filterIndexed { sIdx, _ -> sIdx != setIndex }
                        .mapIndexed { newIdx, s -> s.copy(setNumber = (newIdx + 1).toLong()) }
                    ex.copy(sets = remaining)
                }
            }
            draft.copy(exercises = updated)
        }
    }

    fun updateSetValues(
        exerciseIndex: Int,
        setIndex: Int,
        weightKg: Double,
        reps: Long,
        note: String? = null
    ) {
        mutateActiveWorkout { draft ->
            val updated = draft.exercises.mapIndexed { idx, ex ->
                if (idx != exerciseIndex || setIndex !in ex.sets.indices) ex
                else {
                    val sets = ex.sets.mapIndexed { sIdx, s ->
                        if (sIdx != setIndex) s
                        else s.copy(
                            weightKg = weightKg.coerceIn(0.0, 2000.0),
                            reps = reps.coerceIn(0L, 500L),
                            note = (note ?: s.note).take(120)
                        )
                    }
                    ex.copy(sets = sets)
                }
            }
            draft.copy(exercises = updated)
        }
    }

    fun toggleSetCompleted(exerciseIndex: Int, setIndex: Int) {
        val draft = _activeWorkout.value ?: return
        val ex = draft.exercises.getOrNull(exerciseIndex) ?: return
        val targetSet = ex.sets.getOrNull(setIndex) ?: return
        val nextCompleted = !targetSet.completed

        mutateActiveWorkout { current ->
            val updated = current.exercises.mapIndexed { idx, item ->
                if (idx != exerciseIndex) item
                else {
                    val sets = item.sets.mapIndexed { sIdx, s ->
                        if (sIdx != setIndex) s else s.copy(completed = nextCompleted)
                    }
                    item.copy(sets = sets)
                }
            }
            current.copy(exercises = updated)
        }

        if (nextCompleted) {
            startRestTimer(ex.restSeconds.toInt().coerceIn(15, 300))
        }
    }

    fun updateSessionTitle(title: String) {
        mutateActiveWorkout { it.copy(title = title.take(100)) }
    }

    fun updateSessionNotes(notes: String) {
        mutateActiveWorkout { it.copy(notes = notes.take(500)) }
    }

    fun togglePauseResumeSession() {
        val current = _activeWorkout.value ?: return
        val nextStatus = if (current.status == SessionStatus.ACTIVE) {
            elapsedTickerJob?.cancel()
            SessionStatus.PAUSED
        } else {
            startElapsedTicker()
            SessionStatus.ACTIVE
        }
        mutateActiveWorkout(immediate = true) { it.copy(status = nextStatus) }
    }

    fun retrySaveActiveSession() {
        persistActiveDraftNow()
    }

    fun finishActiveSession(onFinished: () -> Unit = {}) {
        val current = _activeWorkout.value ?: return
        if (_isBusy.value) return
        viewModelScope.launch {
            _isBusy.value = true
            elapsedTickerJob?.cancel()
            restTickerJob?.cancel()
            autoSaveJob?.cancel()
            _activeWorkout.update { it?.copy(saveState = SaveStatus.Saving) }

            val existingPrMap = (personalRecordsState.value as? DataUiState.Success)
                ?.data
                ?.associateBy { it.exerciseId }
                .orEmpty()

            val result = repository.finishWorkoutSession(
                sessionId = current.sessionId,
                title = current.title,
                durationSeconds = current.elapsedSeconds,
                notes = current.notes,
                exercises = current.exercises,
                existingRecords = existingPrMap
            )
            _isBusy.value = false
            result.onSuccess { brokenRecords ->
                _finishedSummary.value = FinishedSessionSummary(
                    sessionTitle = current.title,
                    durationSeconds = current.elapsedSeconds,
                    completedSetsCount = StrengthMath.computeCompletedSetsCount(current.exercises),
                    totalVolumeKg = StrengthMath.computeTotalVolumeKg(current.exercises),
                    brokenRecordNames = brokenRecords
                )
                _activeWorkout.value = null
                _restTimer.value = RestTimerState()
                _snackbarMessage.value = "Latihan tersimpan."
                onFinished()
            }.onFailure {
                _activeWorkout.update {
                    it?.copy(saveState = SaveStatus.Failed("Catatan belum tersimpan. Coba lagi."))
                }
                _snackbarMessage.value = "Catatan belum tersimpan. Coba lagi."
                if (current.status == SessionStatus.ACTIVE) {
                    startElapsedTicker()
                }
            }
        }
    }

    fun discardActiveSession(onDiscarded: () -> Unit = {}) {
        val current = _activeWorkout.value ?: return
        viewModelScope.launch {
            _isBusy.value = true
            elapsedTickerJob?.cancel()
            restTickerJob?.cancel()
            autoSaveJob?.cancel()
            val result = repository.deleteSession(current.sessionId)
            _isBusy.value = false
            result.onSuccess {
                _activeWorkout.value = null
                _restTimer.value = RestTimerState()
                _snackbarMessage.value = "Sesi dibatalkan."
                onDiscarded()
            }.onFailure {
                _snackbarMessage.value = "Gagal membatalkan sesi. Coba lagi."
            }
        }
    }

    fun deleteHistorySession(sessionId: String) {
        viewModelScope.launch {
            repository.deleteSession(sessionId).onSuccess {
                _snackbarMessage.value = "Riwayat sesi dihapus."
            }.onFailure {
                _snackbarMessage.value = "Gagal menghapus sesi."
            }
        }
    }

    fun deleteAllData(onDeleted: () -> Unit) {
        viewModelScope.launch {
            _isBusy.value = true
            elapsedTickerJob?.cancel()
            restTickerJob?.cancel()
            autoSaveJob?.cancel()
            _activeWorkout.value = null
            val res = repository.deleteAllUserData()
            _isBusy.value = false
            res.onSuccess {
                _snackbarMessage.value = "Seluruh data latihan Anda telah dihapus."
                onDeleted()
            }.onFailure {
                _snackbarMessage.value = "Gagal menghapus data. Coba lagi."
            }
        }
    }

    // --- Rest Timer Controls ---

    fun startRestTimer(seconds: Int) {
        val safe = seconds.coerceIn(10, 600)
        restTickerJob?.cancel()
        _restTimer.value = RestTimerState(remainingSeconds = safe, totalSeconds = safe, running = true)
        launchRestTicker()
    }

    fun toggleRestTimerPause() {
        val current = _restTimer.value
        if (current.remainingSeconds <= 0) return
        if (current.running) {
            restTickerJob?.cancel()
            _restTimer.value = current.copy(running = false)
        } else {
            _restTimer.value = current.copy(running = true)
            launchRestTicker()
        }
    }

    fun adjustRestTimer(deltaSeconds: Int) {
        val current = _restTimer.value
        val next = (current.remainingSeconds + deltaSeconds).coerceIn(0, 600)
        if (next == 0) {
            skipRestTimer()
        } else {
            _restTimer.value = current.copy(
                remainingSeconds = next,
                totalSeconds = maxOf(current.totalSeconds, next)
            )
            if (!current.running) {
                _restTimer.value = _restTimer.value.copy(running = true)
                launchRestTicker()
            }
        }
    }

    fun skipRestTimer() {
        restTickerJob?.cancel()
        _restTimer.value = RestTimerState(remainingSeconds = 0, totalSeconds = 90, running = false)
    }

    private fun launchRestTicker() {
        restTickerJob?.cancel()
        restTickerJob = viewModelScope.launch {
            while (_restTimer.value.running && _restTimer.value.remainingSeconds > 0) {
                delay(1000L)
                val next = (_restTimer.value.remainingSeconds - 1).coerceAtLeast(0)
                _restTimer.update { it.copy(remainingSeconds = next, running = next > 0) }
            }
        }
    }

    private fun startElapsedTicker() {
        elapsedTickerJob?.cancel()
        elapsedTickerJob = viewModelScope.launch {
            while (true) {
                delay(1000L)
                val current = _activeWorkout.value ?: break
                if (current.status != SessionStatus.ACTIVE) break
                _activeWorkout.update { it?.copy(elapsedSeconds = it.elapsedSeconds + 1L) }
            }
        }
    }

    private fun mutateActiveWorkout(
        immediate: Boolean = false,
        transform: (ActiveWorkoutDraft) -> ActiveWorkoutDraft
    ) {
        _activeWorkout.update { draft ->
            draft?.let { transform(it).copy(saveState = SaveStatus.Saving) }
        }
        autoSaveJob?.cancel()
        autoSaveJob = viewModelScope.launch {
            if (!immediate) delay(450L)
            persistActiveDraftNow()
        }
    }

    private fun persistActiveDraftNow() {
        val current = _activeWorkout.value ?: return
        if (current.sessionId.isBlank()) return
        viewModelScope.launch {
            val result = repository.updateLiveSession(
                sessionId = current.sessionId,
                title = current.title,
                status = current.status,
                durationSeconds = current.elapsedSeconds,
                notes = current.notes,
                exercises = current.exercises
            )
            result.onSuccess {
                _activeWorkout.update { draft ->
                    if (draft?.sessionId == current.sessionId) draft.copy(saveState = SaveStatus.Saved)
                    else draft
                }
            }.onFailure {
                _activeWorkout.update { draft ->
                    if (draft?.sessionId == current.sessionId) {
                        draft.copy(saveState = SaveStatus.Failed("Catatan belum tersimpan. Coba lagi."))
                    } else draft
                }
            }
        }
    }

    override fun onCleared() {
        super.onCleared()
        elapsedTickerJob?.cancel()
        restTickerJob?.cancel()
        autoSaveJob?.cancel()
    }

    companion object {
        private const val TAG = "AxenMainViewModel"

        fun provideFactory(currentUserId: String): ViewModelProvider.Factory = viewModelFactory {
            initializer {
                val app = checkNotNull(this[APPLICATION_KEY]) {
                    "APPLICATION_KEY missing from CreationExtras"
                }
                val databaseId = app.getString(R.string.firestore_database_id)
                val db = FirebaseFirestore.getInstance(databaseId)
                AxenMainViewModel(AxenRepository(db), currentUserId)
            }
        }
    }
}
