package com.example.ui.workout

import androidx.activity.compose.BackHandler
import androidx.compose.animation.AnimatedVisibility
import androidx.compose.foundation.BorderStroke
import androidx.compose.foundation.background
import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.PaddingValues
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.itemsIndexed
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.foundation.text.KeyboardOptions
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.Add
import androidx.compose.material.icons.filled.Check
import androidx.compose.material.icons.filled.CloudDone
import androidx.compose.material.icons.filled.CloudSync
import androidx.compose.material.icons.filled.Delete
import androidx.compose.material.icons.filled.FitnessCenter
import androidx.compose.material.icons.filled.Pause
import androidx.compose.material.icons.filled.PlayArrow
import androidx.compose.material.icons.filled.SkipNext
import androidx.compose.material.icons.filled.Timer
import androidx.compose.material3.AlertDialog
import androidx.compose.material3.Button
import androidx.compose.material3.ButtonDefaults
import androidx.compose.material3.Icon
import androidx.compose.material3.IconButton
import androidx.compose.material3.LinearProgressIndicator
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.OutlinedButton
import androidx.compose.material3.OutlinedTextField
import androidx.compose.material3.Surface
import androidx.compose.material3.Text
import androidx.compose.material3.TextButton
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.input.KeyboardType
import androidx.compose.ui.unit.dp
import com.example.data.model.ExerciseDefinition
import com.example.data.model.SessionExerciseLog
import com.example.data.model.SessionStatus
import com.example.data.model.StrengthMath
import com.example.data.model.WeightUnit
import com.example.data.model.WorkoutSetLog
import com.example.data.model.WorkoutTemplate
import com.example.ui.components.AxenEmptyStateCard
import com.example.ui.components.AxenErrorBanner
import com.example.ui.components.AxenTagPill
import com.example.ui.theme.JetBrainsMonoFamily
import com.example.ui.train.ExercisePickerDialog
import com.example.viewmodel.ActiveWorkoutDraft
import com.example.viewmodel.FinishedSessionSummary
import com.example.viewmodel.RestTimerState
import com.example.viewmodel.SaveStatus
import java.util.Locale

@Composable
fun MulaiWorkoutTabScreen(
    activeWorkout: ActiveWorkoutDraft?,
    templates: List<WorkoutTemplate>,
    allExercises: List<ExerciseDefinition>,
    restTimer: RestTimerState,
    unit: WeightUnit,
    isBusy: Boolean,
    finishedSummary: FinishedSessionSummary?,
    getPreviousHint: (String) -> String?,
    onStartFromTemplate: (WorkoutTemplate) -> Unit,
    onStartEmptyWorkout: () -> Unit,
    onUpdateTitle: (String) -> Unit,
    onUpdateNotes: (String) -> Unit,
    onTogglePauseResume: () -> Unit,
    onAddExercise: (ExerciseDefinition) -> Unit,
    onRemoveExercise: (Int) -> Unit,
    onAddSet: (Int) -> Unit,
    onRemoveSet: (Int, Int) -> Unit,
    onUpdateSet: (Int, Int, Double, Long) -> Unit,
    onToggleSetComplete: (Int, Int) -> Unit,
    onStartRestTimer: (Int) -> Unit,
    onToggleRestPause: () -> Unit,
    onAdjustRestTimer: (Int) -> Unit,
    onSkipRestTimer: () -> Unit,
    onRetrySave: () -> Unit,
    onFinishSession: () -> Unit,
    onDiscardSession: () -> Unit,
    onDismissSummary: () -> Unit
) {
    if (activeWorkout == null) {
        WorkoutLauncherView(
            templates = templates,
            isBusy = isBusy,
            onStartFromTemplate = onStartFromTemplate,
            onStartEmptyWorkout = onStartEmptyWorkout
        )
    } else {
        ActiveWorkoutLoggerView(
            draft = activeWorkout,
            allExercises = allExercises,
            restTimer = restTimer,
            unit = unit,
            isBusy = isBusy,
            getPreviousHint = getPreviousHint,
            onUpdateTitle = onUpdateTitle,
            onUpdateNotes = onUpdateNotes,
            onTogglePauseResume = onTogglePauseResume,
            onAddExercise = onAddExercise,
            onRemoveExercise = onRemoveExercise,
            onAddSet = onAddSet,
            onRemoveSet = onRemoveSet,
            onUpdateSet = onUpdateSet,
            onToggleSetComplete = onToggleSetComplete,
            onStartRestTimer = onStartRestTimer,
            onToggleRestPause = onToggleRestPause,
            onAdjustRestTimer = onAdjustRestTimer,
            onSkipRestTimer = onSkipRestTimer,
            onRetrySave = onRetrySave,
            onFinishSession = onFinishSession,
            onDiscardSession = onDiscardSession
        )
    }

    finishedSummary?.let { summary ->
        AlertDialog(
            onDismissRequest = onDismissSummary,
            title = { Text("Latihan Tersimpan") },
            text = {
                Column(verticalArrangement = Arrangement.spacedBy(10.dp)) {
                    Text(
                        text = summary.sessionTitle,
                        style = MaterialTheme.typography.titleMedium
                    )
                    Row(horizontalArrangement = Arrangement.spacedBy(8.dp)) {
                        AxenTagPill(text = "Durasi: ${StrengthMath.formatDuration(summary.durationSeconds)}")
                        AxenTagPill(text = "${summary.completedSetsCount} set selesai")
                    }
                    Text(
                        text = "Total Volume: ${StrengthMath.formatVolume(summary.totalVolumeKg, unit)}",
                        style = MaterialTheme.typography.titleSmall.copy(fontFamily = JetBrainsMonoFamily),
                        color = MaterialTheme.colorScheme.primary
                    )
                    if (summary.brokenRecordNames.isNotEmpty()) {
                        Surface(
                            color = MaterialTheme.colorScheme.secondaryContainer,
                            shape = RoundedCornerShape(12.dp),
                            modifier = Modifier.fillMaxWidth()
                        ) {
                            Column(modifier = Modifier.padding(12.dp)) {
                                Text(
                                    text = "REKOR PRIBADI BARU",
                                    style = MaterialTheme.typography.labelSmall,
                                    color = MaterialTheme.colorScheme.onSecondaryContainer
                                )
                                Text(
                                    text = summary.brokenRecordNames.joinToString(", "),
                                    style = MaterialTheme.typography.bodySmall,
                                    color = MaterialTheme.colorScheme.onSecondaryContainer
                                )
                            }
                        }
                    }
                }
            },
            confirmButton = {
                Button(onClick = onDismissSummary) {
                    Text("Tutup")
                }
            }
        )
    }
}

@Composable
private fun WorkoutLauncherView(
    templates: List<WorkoutTemplate>,
    isBusy: Boolean,
    onStartFromTemplate: (WorkoutTemplate) -> Unit,
    onStartEmptyWorkout: () -> Unit
) {
    LazyColumn(
        modifier = Modifier
            .fillMaxSize()
            .background(MaterialTheme.colorScheme.background),
        contentPadding = PaddingValues(horizontal = 20.dp, vertical = 16.dp),
        verticalArrangement = Arrangement.spacedBy(14.dp)
    ) {
        item {
            Column(verticalArrangement = Arrangement.spacedBy(4.dp)) {
                Text(
                    text = "AXEN // MULAI LATIHAN",
                    style = MaterialTheme.typography.labelSmall,
                    color = MaterialTheme.colorScheme.primary
                )
                Text(
                    text = "Pilih cara memulai sesi",
                    style = MaterialTheme.typography.headlineMedium
                )
            }
        }

        item {
            Surface(
                color = MaterialTheme.colorScheme.primaryContainer.copy(alpha = 0.45f),
                shape = RoundedCornerShape(18.dp),
                border = BorderStroke(1.dp, MaterialTheme.colorScheme.primary.copy(alpha = 0.5f)),
                modifier = Modifier.fillMaxWidth()
            ) {
                Column(
                    modifier = Modifier.padding(18.dp),
                    verticalArrangement = Arrangement.spacedBy(10.dp)
                ) {
                    Text("Latihan Bebas (Tanpa Template)", style = MaterialTheme.typography.titleLarge)
                    Text(
                        text = "Langsung mulai mencatat gerakan dan set sesuai situasi di gym hari ini.",
                        style = MaterialTheme.typography.bodySmall,
                        color = MaterialTheme.colorScheme.onSurfaceVariant
                    )
                    Button(
                        onClick = onStartEmptyWorkout,
                        enabled = !isBusy,
                        shape = RoundedCornerShape(14.dp),
                        modifier = Modifier
                            .fillMaxWidth()
                            .height(50.dp)
                            .testTag("start_empty_session_button")
                    ) {
                        Icon(Icons.Filled.PlayArrow, contentDescription = null)
                        Spacer(modifier = Modifier.width(8.dp))
                        Text("Mulai Sesi Bebas")
                    }
                }
            }
        }

        item {
            Text(
                text = "Atau mulai dari rencana tersimpan",
                style = MaterialTheme.typography.titleMedium,
                modifier = Modifier.padding(top = 6.dp)
            )
        }

        if (templates.isEmpty()) {
            item {
                AxenEmptyStateCard(
                    icon = Icons.Filled.FitnessCenter,
                    title = "Belum ada rencana tersimpan",
                    description = "Anda bisa langsung mulai sesi bebas di atas, atau buat rencana latihan di tab Latihan."
                )
            }
        } else {
            itemsIndexed(templates, key = { _, t -> t.id }) { _, tpl ->
                Surface(
                    color = MaterialTheme.colorScheme.surface,
                    shape = RoundedCornerShape(16.dp),
                    border = BorderStroke(1.dp, MaterialTheme.colorScheme.outline.copy(alpha = 0.65f)),
                    modifier = Modifier
                        .fillMaxWidth()
                        .clickable(enabled = !isBusy) { onStartFromTemplate(tpl) }
                ) {
                    Row(
                        modifier = Modifier.padding(16.dp),
                        verticalAlignment = Alignment.CenterVertically,
                        horizontalArrangement = Arrangement.SpaceBetween
                    ) {
                        Column(modifier = Modifier.weight(1f)) {
                            Text(tpl.name, style = MaterialTheme.typography.titleMedium)
                            Text(
                                text = "${tpl.exercises.size} gerakan • ${tpl.exercises.sumOf { it.targetSets }} target set",
                                style = MaterialTheme.typography.bodySmall,
                                color = MaterialTheme.colorScheme.onSurfaceVariant
                            )
                        }
                        Button(
                            onClick = { onStartFromTemplate(tpl) },
                            enabled = !isBusy,
                            shape = RoundedCornerShape(12.dp)
                        ) {
                            Text("Mulai")
                        }
                    }
                }
            }
        }
    }
}

@Composable
private fun ActiveWorkoutLoggerView(
    draft: ActiveWorkoutDraft,
    allExercises: List<ExerciseDefinition>,
    restTimer: RestTimerState,
    unit: WeightUnit,
    isBusy: Boolean,
    getPreviousHint: (String) -> String?,
    onUpdateTitle: (String) -> Unit,
    onUpdateNotes: (String) -> Unit,
    onTogglePauseResume: () -> Unit,
    onAddExercise: (ExerciseDefinition) -> Unit,
    onRemoveExercise: (Int) -> Unit,
    onAddSet: (Int) -> Unit,
    onRemoveSet: (Int, Int) -> Unit,
    onUpdateSet: (Int, Int, Double, Long) -> Unit,
    onToggleSetComplete: (Int, Int) -> Unit,
    onStartRestTimer: (Int) -> Unit,
    onToggleRestPause: () -> Unit,
    onAdjustRestTimer: (Int) -> Unit,
    onSkipRestTimer: () -> Unit,
    onRetrySave: () -> Unit,
    onFinishSession: () -> Unit,
    onDiscardSession: () -> Unit
) {
    var showExercisePicker by remember { mutableStateOf(false) }
    var showFinishDialog by remember { mutableStateOf(false) }
    var showDiscardDialog by remember { mutableStateOf(false) }

    Column(
        modifier = Modifier
            .fillMaxSize()
            .background(MaterialTheme.colorScheme.background)
    ) {
        // Persistent Telemetry Top Bar
        Surface(
            color = MaterialTheme.colorScheme.surface,
            tonalElevation = 2.dp,
            modifier = Modifier.fillMaxWidth()
        ) {
            Column(
                modifier = Modifier
                    .fillMaxWidth()
                    .padding(horizontal = 16.dp, vertical = 12.dp),
                verticalArrangement = Arrangement.spacedBy(8.dp)
            ) {
                Row(
                    modifier = Modifier.fillMaxWidth(),
                    verticalAlignment = Alignment.CenterVertically,
                    horizontalArrangement = Arrangement.SpaceBetween
                ) {
                    Column(modifier = Modifier.weight(1f)) {
                        Text(
                            text = draft.title,
                            style = MaterialTheme.typography.titleLarge,
                            color = MaterialTheme.colorScheme.onSurface
                        )
                        Row(
                            verticalAlignment = Alignment.CenterVertically,
                            horizontalArrangement = Arrangement.spacedBy(10.dp)
                        ) {
                            Text(
                                text = StrengthMath.formatDuration(draft.elapsedSeconds),
                                style = MaterialTheme.typography.titleMedium.copy(
                                    fontFamily = JetBrainsMonoFamily,
                                    fontWeight = FontWeight.Bold
                                ),
                                color = if (draft.status == SessionStatus.PAUSED) {
                                    MaterialTheme.colorScheme.tertiary
                                } else {
                                    MaterialTheme.colorScheme.primary
                                }
                            )
                            SaveIndicatorChip(saveStatus = draft.saveState)
                        }
                    }

                    Row(horizontalArrangement = Arrangement.spacedBy(8.dp)) {
                        OutlinedButton(
                            onClick = onTogglePauseResume,
                            shape = RoundedCornerShape(12.dp),
                            contentPadding = PaddingValues(horizontal = 12.dp, vertical = 8.dp),
                            modifier = Modifier.testTag("workout_pause_resume_button")
                        ) {
                            Icon(
                                imageVector = if (draft.status == SessionStatus.PAUSED) Icons.Filled.PlayArrow else Icons.Filled.Pause,
                                contentDescription = if (draft.status == SessionStatus.PAUSED) "Lanjut" else "Jeda",
                                modifier = Modifier.size(18.dp)
                            )
                        }
                        Button(
                            onClick = { showFinishDialog = true },
                            enabled = !isBusy,
                            shape = RoundedCornerShape(12.dp),
                            colors = ButtonDefaults.buttonColors(
                                containerColor = MaterialTheme.colorScheme.secondary,
                                contentColor = MaterialTheme.colorScheme.onSecondary
                            ),
                            modifier = Modifier.testTag("workout_finish_button")
                        ) {
                            Text("Selesai")
                        }
                    }
                }

                // Error banner if persistence failed
                if (draft.saveState is SaveStatus.Failed) {
                    AxenErrorBanner(
                        message = draft.saveState.message,
                        actionLabel = "Coba Lagi",
                        onAction = onRetrySave
                    )
                }

                // Rest Timer Banner
                AnimatedVisibility(visible = restTimer.remainingSeconds > 0) {
                    RestTimerStrip(
                        state = restTimer,
                        onTogglePause = onToggleRestPause,
                        onAdjust = onAdjustRestTimer,
                        onSkip = onSkipRestTimer
                    )
                }
            }
        }

        // Scrollable Exercise & Sets List
        LazyColumn(
            modifier = Modifier.weight(1f),
            contentPadding = PaddingValues(horizontal = 16.dp, vertical = 14.dp),
            verticalArrangement = Arrangement.spacedBy(14.dp)
        ) {
            // Quick Rest Timer Presets when idle
            if (restTimer.remainingSeconds == 0) {
                item {
                    Row(
                        modifier = Modifier.fillMaxWidth(),
                        verticalAlignment = Alignment.CenterVertically,
                        horizontalArrangement = Arrangement.spacedBy(8.dp)
                    ) {
                        Icon(
                            imageVector = Icons.Filled.Timer,
                            contentDescription = "Timer istirahat",
                            tint = MaterialTheme.colorScheme.onSurfaceVariant,
                            modifier = Modifier.size(18.dp)
                        )
                        Text(
                            text = "Istirahat:",
                            style = MaterialTheme.typography.labelMedium,
                            color = MaterialTheme.colorScheme.onSurfaceVariant
                        )
                        listOf(60, 90, 120, 180).forEach { sec ->
                            Surface(
                                color = MaterialTheme.colorScheme.surface,
                                shape = RoundedCornerShape(10.dp),
                                border = BorderStroke(1.dp, MaterialTheme.colorScheme.outline.copy(alpha = 0.6f)),
                                modifier = Modifier.clickable { onStartRestTimer(sec) }
                            ) {
                                Text(
                                    text = "${sec}d",
                                    style = MaterialTheme.typography.labelMedium.copy(fontFamily = JetBrainsMonoFamily),
                                    modifier = Modifier.padding(horizontal = 10.dp, vertical = 6.dp)
                                )
                            }
                        }
                    }
                }
            }

            if (draft.exercises.isEmpty()) {
                item {
                    AxenEmptyStateCard(
                        icon = Icons.Filled.FitnessCenter,
                        title = "Tambahkan gerakan pertama",
                        description = "Ketuk tombol di bawah untuk memilih gerakan dari pustaka dan mulai mencatat set Anda.",
                        primaryActionLabel = "Tambah Gerakan",
                        onPrimaryAction = { showExercisePicker = true }
                    )
                }
            } else {
                itemsIndexed(draft.exercises, key = { idx, ex -> "${ex.exerciseId}_$idx" }) { exIndex, ex ->
                    ExerciseLoggingCard(
                        exercise = ex,
                        unit = unit,
                        previousHint = getPreviousHint(ex.exerciseId),
                        onAddSet = { onAddSet(exIndex) },
                        onRemoveSet = { setIdx -> onRemoveSet(exIndex, setIdx) },
                        onUpdateSet = { setIdx, weightKg, reps ->
                            onUpdateSet(exIndex, setIdx, weightKg, reps)
                        },
                        onToggleComplete = { setIdx -> onToggleSetComplete(exIndex, setIdx) },
                        onRemoveExercise = { onRemoveExercise(exIndex) }
                    )
                }
            }

            item {
                OutlinedButton(
                    onClick = { showExercisePicker = true },
                    shape = RoundedCornerShape(14.dp),
                    modifier = Modifier
                        .fillMaxWidth()
                        .height(50.dp)
                        .testTag("workout_add_exercise_button")
                ) {
                    Icon(Icons.Filled.Add, contentDescription = null)
                    Spacer(modifier = Modifier.width(8.dp))
                    Text("Tambah Gerakan ke Sesi")
                }
            }

            item {
                OutlinedTextField(
                    value = draft.notes,
                    onValueChange = onUpdateNotes,
                    label = { Text("Catatan sesi (opsional)") },
                    placeholder = { Text("Contoh: Bahu terasa segar, naikkan 2.5 kg minggu depan") },
                    minLines = 2,
                    maxLines = 4,
                    modifier = Modifier.fillMaxWidth()
                )
            }

            item {
                Row(
                    modifier = Modifier.fillMaxWidth(),
                    horizontalArrangement = Arrangement.spacedBy(10.dp)
                ) {
                    OutlinedButton(
                        onClick = { showDiscardDialog = true },
                        shape = RoundedCornerShape(14.dp),
                        colors = ButtonDefaults.outlinedButtonColors(contentColor = MaterialTheme.colorScheme.error),
                        border = BorderStroke(1.dp, MaterialTheme.colorScheme.error.copy(alpha = 0.5f)),
                        modifier = Modifier
                            .weight(1f)
                            .height(48.dp)
                    ) {
                        Text("Batalkan Sesi")
                    }
                    Button(
                        onClick = { showFinishDialog = true },
                        enabled = !isBusy,
                        shape = RoundedCornerShape(14.dp),
                        modifier = Modifier
                            .weight(1.2f)
                            .height(48.dp)
                    ) {
                        Text("Selesaikan Latihan")
                    }
                }
            }
        }
    }

    if (showExercisePicker) {
        ExercisePickerDialog(
            exercises = allExercises,
            onDismiss = { showExercisePicker = false },
            onSelect = { ex ->
                onAddExercise(ex)
                showExercisePicker = false
            }
        )
    }

    if (showFinishDialog) {
        val completedCount = StrengthMath.computeCompletedSetsCount(draft.exercises)
        val totalVol = StrengthMath.computeTotalVolumeKg(draft.exercises)
        AlertDialog(
            onDismissRequest = { showFinishDialog = false },
            title = { Text("Selesaikan sesi latihan?") },
            text = {
                Text(
                    "Sesi \"${draft.title}\" akan disimpan ke riwayat Anda ($completedCount set selesai, total volume ${StrengthMath.formatVolume(totalVol, unit)}). Rekor pribadi baru akan otomatis diperbarui."
                )
            },
            confirmButton = {
                Button(
                    onClick = {
                        showFinishDialog = false
                        onFinishSession()
                    }
                ) {
                    Text("Simpan Sesi")
                }
            },
            dismissButton = {
                TextButton(onClick = { showFinishDialog = false }) {
                    Text("Kembali")
                }
            }
        )
    }

    if (showDiscardDialog) {
        AlertDialog(
            onDismissRequest = { showDiscardDialog = false },
            title = { Text("Batalkan sesi ini?") },
            text = { Text("Semua set yang tercatat dalam sesi berjalan ini akan dihapus.") },
            confirmButton = {
                Button(
                    onClick = {
                        showDiscardDialog = false
                        onDiscardSession()
                    },
                    colors = ButtonDefaults.buttonColors(containerColor = MaterialTheme.colorScheme.error)
                ) {
                    Text("Ya, Batalkan")
                }
            },
            dismissButton = {
                TextButton(onClick = { showDiscardDialog = false }) {
                    Text("Lanjutkan Latihan")
                }
            }
        )
    }
}

@Composable
private fun SaveIndicatorChip(saveStatus: SaveStatus) {
    val (label, icon, tint) = when (saveStatus) {
        SaveStatus.Saving -> Triple("Menyimpan...", Icons.Filled.CloudSync, MaterialTheme.colorScheme.tertiary)
        SaveStatus.Saved -> Triple("Tersimpan", Icons.Filled.CloudDone, MaterialTheme.colorScheme.secondary)
        is SaveStatus.Failed -> Triple("Belum tersimpan", Icons.Filled.CloudSync, MaterialTheme.colorScheme.error)
        SaveStatus.Idle -> Triple("Siap", Icons.Filled.CloudDone, MaterialTheme.colorScheme.onSurfaceVariant)
    }
    Row(
        verticalAlignment = Alignment.CenterVertically,
        horizontalArrangement = Arrangement.spacedBy(4.dp)
    ) {
        Icon(icon, contentDescription = null, tint = tint, modifier = Modifier.size(14.dp))
        Text(label, style = MaterialTheme.typography.labelSmall, color = tint)
    }
}

@Composable
private fun RestTimerStrip(
    state: RestTimerState,
    onTogglePause: () -> Unit,
    onAdjust: (Int) -> Unit,
    onSkip: () -> Unit
) {
    val progress = if (state.totalSeconds > 0) {
        state.remainingSeconds.toFloat() / state.totalSeconds.toFloat()
    } else 0f

    Surface(
        color = MaterialTheme.colorScheme.primaryContainer,
        shape = RoundedCornerShape(14.dp),
        modifier = Modifier.fillMaxWidth()
    ) {
        Column(
            modifier = Modifier.padding(12.dp),
            verticalArrangement = Arrangement.spacedBy(8.dp)
        ) {
            Row(
                modifier = Modifier.fillMaxWidth(),
                verticalAlignment = Alignment.CenterVertically,
                horizontalArrangement = Arrangement.SpaceBetween
            ) {
                Row(
                    verticalAlignment = Alignment.CenterVertically,
                    horizontalArrangement = Arrangement.spacedBy(8.dp)
                ) {
                    Icon(
                        imageVector = Icons.Filled.Timer,
                        contentDescription = null,
                        tint = MaterialTheme.colorScheme.primary
                    )
                    Text(
                        text = "Istirahat ${StrengthMath.formatDuration(state.remainingSeconds.toLong())}",
                        style = MaterialTheme.typography.titleMedium.copy(
                            fontFamily = JetBrainsMonoFamily,
                            fontWeight = FontWeight.Bold
                        ),
                        color = MaterialTheme.colorScheme.onPrimaryContainer
                    )
                }
                Row(horizontalArrangement = Arrangement.spacedBy(4.dp)) {
                    TextButton(onClick = { onAdjust(-15) }) { Text("-15d") }
                    TextButton(onClick = { onAdjust(15) }) { Text("+15d") }
                    IconButton(onClick = onTogglePause) {
                        Icon(
                            imageVector = if (state.running) Icons.Filled.Pause else Icons.Filled.PlayArrow,
                            contentDescription = if (state.running) "Jeda istirahat" else "Lanjut istirahat"
                        )
                    }
                    IconButton(onClick = onSkip) {
                        Icon(Icons.Filled.SkipNext, contentDescription = "Lewati istirahat")
                    }
                }
            }
            LinearProgressIndicator(
                progress = { progress.coerceIn(0f, 1f) },
                modifier = Modifier.fillMaxWidth()
            )
        }
    }
}

@Composable
private fun ExerciseLoggingCard(
    exercise: SessionExerciseLog,
    unit: WeightUnit,
    previousHint: String?,
    onAddSet: () -> Unit,
    onRemoveSet: (Int) -> Unit,
    onUpdateSet: (Int, Double, Long) -> Unit,
    onToggleComplete: (Int) -> Unit,
    onRemoveExercise: () -> Unit
) {
    Surface(
        color = MaterialTheme.colorScheme.surface,
        shape = RoundedCornerShape(18.dp),
        border = BorderStroke(1.dp, MaterialTheme.colorScheme.outline.copy(alpha = 0.65f)),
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
                Column(modifier = Modifier.weight(1f)) {
                    Text(exercise.exerciseName, style = MaterialTheme.typography.titleMedium)
                    if (previousHint != null) {
                        Text(
                            text = previousHint,
                            style = MaterialTheme.typography.labelMedium,
                            color = MaterialTheme.colorScheme.primary
                        )
                    }
                }
                IconButton(onClick = onRemoveExercise) {
                    Icon(
                        Icons.Filled.Delete,
                        contentDescription = "Hapus gerakan dari sesi",
                        tint = MaterialTheme.colorScheme.onSurfaceVariant
                    )
                }
            }

            // Column headers
            Row(
                modifier = Modifier
                    .fillMaxWidth()
                    .padding(horizontal = 4.dp),
                verticalAlignment = Alignment.CenterVertically,
                horizontalArrangement = Arrangement.spacedBy(8.dp)
            ) {
                Text("SET", style = MaterialTheme.typography.labelSmall, modifier = Modifier.width(34.dp))
                Text(
                    "BEBAN (${unit.symbol.uppercase()})",
                    style = MaterialTheme.typography.labelSmall,
                    modifier = Modifier.weight(1f)
                )
                Text("REP", style = MaterialTheme.typography.labelSmall, modifier = Modifier.weight(0.8f))
                Text("STATUS", style = MaterialTheme.typography.labelSmall, modifier = Modifier.width(56.dp))
            }

            exercise.sets.forEachIndexed { setIndex, setLog ->
                SetLoggingRow(
                    setLog = setLog,
                    unit = unit,
                    onUpdate = { weightKg, reps -> onUpdateSet(setIndex, weightKg, reps) },
                    onToggleComplete = { onToggleComplete(setIndex) },
                    onRemove = { onRemoveSet(setIndex) }
                )
            }

            OutlinedButton(
                onClick = onAddSet,
                shape = RoundedCornerShape(12.dp),
                modifier = Modifier
                    .fillMaxWidth()
                    .height(44.dp)
            ) {
                Icon(Icons.Filled.Add, contentDescription = null, modifier = Modifier.size(16.dp))
                Spacer(modifier = Modifier.width(6.dp))
                Text("Tambah Set")
            }
        }
    }
}

@Composable
private fun SetLoggingRow(
    setLog: WorkoutSetLog,
    unit: WeightUnit,
    onUpdate: (Double, Long) -> Unit,
    onToggleComplete: () -> Unit,
    onRemove: () -> Unit
) {
    val displayWeight = StrengthMath.toDisplayWeight(setLog.weightKg, unit)
    val initialWeightText = if (displayWeight == 0.0) "" else if (displayWeight % 1.0 == 0.0) {
        displayWeight.toInt().toString()
    } else {
        String.format(Locale.US, "%.1f", displayWeight)
    }

    var weightText by remember(setLog.setNumber, unit) { mutableStateOf(initialWeightText) }
    var repsText by remember(setLog.setNumber) {
        mutableStateOf(if (setLog.reps == 0L) "" else setLog.reps.toString())
    }

    val rowBg = if (setLog.completed) {
        MaterialTheme.colorScheme.secondaryContainer.copy(alpha = 0.45f)
    } else {
        MaterialTheme.colorScheme.surfaceVariant.copy(alpha = 0.35f)
    }

    Surface(
        color = rowBg,
        shape = RoundedCornerShape(12.dp),
        modifier = Modifier.fillMaxWidth()
    ) {
        Row(
            modifier = Modifier
                .fillMaxWidth()
                .padding(horizontal = 8.dp, vertical = 6.dp),
            verticalAlignment = Alignment.CenterVertically,
            horizontalArrangement = Arrangement.spacedBy(8.dp)
        ) {
            Text(
                text = "${setLog.setNumber}",
                style = MaterialTheme.typography.titleMedium.copy(fontFamily = JetBrainsMonoFamily),
                color = if (setLog.completed) MaterialTheme.colorScheme.secondary else MaterialTheme.colorScheme.onSurface,
                modifier = Modifier
                    .width(26.dp)
                    .clickable(onClick = onRemove)
            )

            OutlinedTextField(
                value = weightText,
                onValueChange = { raw ->
                    val cleaned = raw.filter { it.isDigit() || it == '.' }.take(6)
                    weightText = cleaned
                    val parsed = cleaned.toDoubleOrNull() ?: 0.0
                    onUpdate(StrengthMath.toStorageKg(parsed, unit), repsText.toLongOrNull() ?: 0L)
                },
                placeholder = { Text("0") },
                singleLine = true,
                textStyle = MaterialTheme.typography.bodyMedium.copy(fontFamily = JetBrainsMonoFamily),
                keyboardOptions = KeyboardOptions(keyboardType = KeyboardType.Decimal),
                modifier = Modifier.weight(1f)
            )

            OutlinedTextField(
                value = repsText,
                onValueChange = { raw ->
                    val cleaned = raw.filter { it.isDigit() }.take(3)
                    repsText = cleaned
                    val parsedReps = cleaned.toLongOrNull() ?: 0L
                    val parsedW = weightText.toDoubleOrNull() ?: 0.0
                    onUpdate(StrengthMath.toStorageKg(parsedW, unit), parsedReps)
                },
                placeholder = { Text("0") },
                singleLine = true,
                textStyle = MaterialTheme.typography.bodyMedium.copy(fontFamily = JetBrainsMonoFamily),
                keyboardOptions = KeyboardOptions(keyboardType = KeyboardType.Number),
                modifier = Modifier.weight(0.8f)
            )

            Surface(
                color = if (setLog.completed) MaterialTheme.colorScheme.secondary else MaterialTheme.colorScheme.surface,
                shape = RoundedCornerShape(12.dp),
                border = if (!setLog.completed) BorderStroke(1.dp, MaterialTheme.colorScheme.outline) else null,
                modifier = Modifier
                    .size(48.dp)
                    .clickable(onClick = onToggleComplete)
                    .testTag("set_complete_toggle_${setLog.setNumber}")
            ) {
                Row(
                    verticalAlignment = Alignment.CenterVertically,
                    horizontalArrangement = Arrangement.Center
                ) {
                    Icon(
                        imageVector = Icons.Filled.Check,
                        contentDescription = if (setLog.completed) "Set selesai" else "Tandai set selesai",
                        tint = if (setLog.completed) MaterialTheme.colorScheme.onSecondary else MaterialTheme.colorScheme.onSurfaceVariant
                    )
                }
            }
        }
    }
}
