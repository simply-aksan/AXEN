package com.example.ui.workout

import androidx.compose.animation.AnimatedVisibility
import androidx.compose.foundation.BorderStroke
import androidx.compose.foundation.background
import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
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
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.foundation.text.KeyboardOptions
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.automirrored.filled.KeyboardArrowRight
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
import androidx.compose.material3.minimumInteractiveComponentSize
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableIntStateOf
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.graphics.Brush
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.input.KeyboardType
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import com.example.data.model.ExerciseDefinition
import com.example.data.model.SessionExerciseLog
import com.example.data.model.SessionStatus
import com.example.data.model.StrengthMath
import com.example.data.model.WeightUnit
import com.example.data.model.WorkoutSetLog
import com.example.data.model.WorkoutTemplate
import com.example.ui.components.AxenAssets
import com.example.ui.components.AxenEmptyStateCard
import com.example.ui.components.AxenErrorBanner
import com.example.ui.components.AxenPhoto
import com.example.ui.components.AxenTagPill
import com.example.ui.components.CoralProgressBar
import com.example.ui.components.VoltArrowCircleBadge
import com.example.ui.components.VoltStartWorkoutSplitButton
import com.example.ui.theme.AxenCoralProgress
import com.example.ui.theme.AxenEmerald
import com.example.ui.theme.AxenInkWhite
import com.example.ui.theme.AxenObsidian
import com.example.ui.theme.AxenOnVolt
import com.example.ui.theme.AxenVolt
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
            shape = RoundedCornerShape(26.dp),
            title = {
                Text(
                    text = "Latihan Tersimpan",
                    style = MaterialTheme.typography.titleLarge,
                    fontWeight = FontWeight.Bold
                )
            },
            text = {
                Column(verticalArrangement = Arrangement.spacedBy(10.dp)) {
                    Text(
                        text = summary.sessionTitle,
                        style = MaterialTheme.typography.titleMedium,
                        fontWeight = FontWeight.SemiBold
                    )
                    Row(horizontalArrangement = Arrangement.spacedBy(8.dp)) {
                        AxenTagPill(text = "Durasi: ${StrengthMath.formatDuration(summary.durationSeconds)}")
                        AxenTagPill(text = "${summary.completedSetsCount} set selesai")
                    }
                    Text(
                        text = "Total Volume: ${StrengthMath.formatVolume(summary.totalVolumeKg, unit)}",
                        style = MaterialTheme.typography.titleSmall.copy(fontFamily = JetBrainsMonoFamily),
                        fontWeight = FontWeight.Bold,
                        color = MaterialTheme.colorScheme.primary
                    )
                    if (summary.brokenRecordNames.isNotEmpty()) {
                        Surface(
                            color = AxenVolt,
                            shape = RoundedCornerShape(16.dp),
                            modifier = Modifier.fillMaxWidth()
                        ) {
                            Column(
                                modifier = Modifier.padding(14.dp),
                                verticalArrangement = Arrangement.spacedBy(4.dp)
                            ) {
                                Text(
                                    text = "REKOR PRIBADI BARU",
                                    style = MaterialTheme.typography.labelSmall,
                                    fontWeight = FontWeight.Bold,
                                    color = AxenOnVolt
                                )
                                Text(
                                    text = summary.brokenRecordNames.joinToString(", "),
                                    style = MaterialTheme.typography.bodySmall,
                                    fontWeight = FontWeight.SemiBold,
                                    color = AxenOnVolt
                                )
                            }
                        }
                    }
                }
            },
            confirmButton = {
                Button(
                    onClick = onDismissSummary,
                    shape = RoundedCornerShape(999.dp),
                    colors = ButtonDefaults.buttonColors(
                        containerColor = AxenVolt,
                        contentColor = AxenOnVolt
                    )
                ) {
                    Text("Lihat Progres", fontWeight = FontWeight.Bold)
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
        verticalArrangement = Arrangement.spacedBy(16.dp)
    ) {
        item {
            Column(verticalArrangement = Arrangement.spacedBy(4.dp)) {
                Text(
                    text = "MULAI LATIHAN",
                    style = MaterialTheme.typography.labelSmall,
                    color = MaterialTheme.colorScheme.onSurfaceVariant
                )
                Text(
                    text = "Siap berlatih hari ini?",
                    style = MaterialTheme.typography.headlineMedium,
                    fontWeight = FontWeight.Bold,
                    color = MaterialTheme.colorScheme.onBackground
                )
            }
        }

        // Full-bleed photographic Free Session hero card (Reference 1 split Volt CTA)
        item {
            Box(
                modifier = Modifier
                    .fillMaxWidth()
                    .height(228.dp)
                    .clip(RoundedCornerShape(28.dp))
            ) {
                AxenPhoto(
                    resId = AxenAssets.progFree,
                    contentDescription = "Latihan Bebas AXEN",
                    modifier = Modifier.fillMaxSize()
                )
                Box(
                    modifier = Modifier
                        .fillMaxSize()
                        .background(
                            Brush.verticalGradient(
                                colors = listOf(
                                    AxenObsidian.copy(alpha = 0.15f),
                                    AxenObsidian.copy(alpha = 0.90f)
                                )
                            )
                        )
                )
                Column(
                    modifier = Modifier
                        .align(Alignment.BottomStart)
                        .fillMaxWidth()
                        .padding(18.dp),
                    verticalArrangement = Arrangement.spacedBy(10.dp)
                ) {
                    Surface(
                        color = Color.White.copy(alpha = 0.16f),
                        shape = RoundedCornerShape(999.dp)
                    ) {
                        Text(
                            text = "SESI FLEKSIBEL",
                            style = MaterialTheme.typography.labelSmall,
                            color = AxenInkWhite,
                            modifier = Modifier.padding(horizontal = 10.dp, vertical = 4.dp)
                        )
                    }
                    Column(verticalArrangement = Arrangement.spacedBy(2.dp)) {
                        Text(
                            text = "Latihan Bebas",
                            style = MaterialTheme.typography.headlineSmall,
                            fontWeight = FontWeight.Bold,
                            color = AxenInkWhite
                        )
                        Text(
                            text = "Catat gerakan dan set langsung sesuai kondisi gym hari ini.",
                            style = MaterialTheme.typography.bodySmall,
                            color = AxenInkWhite.copy(alpha = 0.8f)
                        )
                    }
                    VoltStartWorkoutSplitButton(
                        label = "Mulai Sesi Bebas",
                        enabled = !isBusy,
                        onClick = onStartEmptyWorkout,
                        modifier = Modifier.testTag("start_empty_session_button")
                    )
                }
            }
        }

        item {
            Text(
                text = "Rencana latihan tersimpan",
                style = MaterialTheme.typography.titleMedium,
                fontWeight = FontWeight.SemiBold,
                color = MaterialTheme.colorScheme.onBackground,
                modifier = Modifier.padding(top = 4.dp)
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
            itemsIndexed(templates, key = { _, t -> t.id }) { idx, tpl ->
                Box(
                    modifier = Modifier
                        .fillMaxWidth()
                        .height(144.dp)
                        .clip(RoundedCornerShape(24.dp))
                        .clickable(enabled = !isBusy) { onStartFromTemplate(tpl) }
                ) {
                    AxenPhoto(
                        resId = AxenAssets.programCover(tpl.name, idx),
                        contentDescription = tpl.name,
                        modifier = Modifier.fillMaxSize()
                    )
                    Box(
                        modifier = Modifier
                            .fillMaxSize()
                            .background(
                                Brush.horizontalGradient(
                                    colors = listOf(
                                        AxenObsidian.copy(alpha = 0.88f),
                                        AxenObsidian.copy(alpha = 0.42f)
                                    )
                                )
                            )
                    )
                    Row(
                        modifier = Modifier
                            .fillMaxSize()
                            .padding(18.dp),
                        verticalAlignment = Alignment.Bottom,
                        horizontalArrangement = Arrangement.SpaceBetween
                    ) {
                        Column(
                            modifier = Modifier.weight(1f),
                            verticalArrangement = Arrangement.spacedBy(6.dp)
                        ) {
                            Text(
                                text = tpl.name,
                                style = MaterialTheme.typography.titleLarge,
                                fontWeight = FontWeight.Bold,
                                color = AxenInkWhite,
                                maxLines = 1,
                                overflow = TextOverflow.Ellipsis
                            )
                            Text(
                                text = "${tpl.exercises.size} gerakan • ${tpl.exercises.sumOf { it.targetSets }} target set",
                                style = MaterialTheme.typography.bodySmall,
                                color = AxenInkWhite.copy(alpha = 0.82f)
                            )
                        }
                        Spacer(modifier = Modifier.width(12.dp))
                        VoltArrowCircleBadge(
                            contentDescription = "Mulai ${tpl.name}",
                            size = 44.dp,
                            onClick = { if (!isBusy) onStartFromTemplate(tpl) }
                        )
                    }
                }
            }
        }

        item { Spacer(modifier = Modifier.height(8.dp)) }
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
    var focusedIndex by remember { mutableIntStateOf(0) }

    val safeFocusedIndex = if (draft.exercises.isEmpty()) 0 else focusedIndex.coerceIn(0, draft.exercises.lastIndex)
    val focusedExercise = draft.exercises.getOrNull(safeFocusedIndex)
    val nextExercise = draft.exercises.getOrNull(safeFocusedIndex + 1)

    val totalSetsCount = remember(draft.exercises) {
        draft.exercises.sumOf { it.sets.size }.coerceAtLeast(1)
    }
    val completedSetsCount = remember(draft.exercises) {
        StrengthMath.computeCompletedSetsCount(draft.exercises)
    }
    val progressFraction = (completedSetsCount.toFloat() / totalSetsCount.toFloat()).coerceIn(0f, 1f)
    val progressPercent = (progressFraction * 100).toInt()

    Column(
        modifier = Modifier
            .fillMaxSize()
            .background(MaterialTheme.colorScheme.background)
    ) {
        // Compact Top Session Header Bar
        Row(
            modifier = Modifier
                .fillMaxWidth()
                .padding(horizontal = 20.dp, vertical = 10.dp),
            verticalAlignment = Alignment.CenterVertically,
            horizontalArrangement = Arrangement.SpaceBetween
        ) {
            Column(modifier = Modifier.weight(1f)) {
                Text(
                    text = draft.title,
                    style = MaterialTheme.typography.titleMedium,
                    fontWeight = FontWeight.Bold,
                    color = MaterialTheme.colorScheme.onBackground,
                    maxLines = 1,
                    overflow = TextOverflow.Ellipsis
                )
                SaveIndicatorChip(saveStatus = draft.saveState)
            }
            Spacer(modifier = Modifier.width(8.dp))
            Button(
                onClick = { showFinishDialog = true },
                enabled = !isBusy,
                shape = RoundedCornerShape(999.dp),
                colors = ButtonDefaults.buttonColors(
                    containerColor = AxenVolt,
                    contentColor = AxenOnVolt
                ),
                contentPadding = PaddingValues(horizontal = 18.dp, vertical = 8.dp),
                modifier = Modifier.testTag("workout_finish_button")
            ) {
                Text("Selesai", fontWeight = FontWeight.Bold)
            }
        }

        if (draft.saveState is SaveStatus.Failed) {
            Box(modifier = Modifier.padding(horizontal = 20.dp, vertical = 4.dp)) {
                AxenErrorBanner(
                    message = draft.saveState.message,
                    actionLabel = "Coba Lagi",
                    onAction = onRetrySave
                )
            }
        }

        LazyColumn(
            modifier = Modifier.weight(1f),
            contentPadding = PaddingValues(horizontal = 18.dp, vertical = 8.dp),
            verticalArrangement = Arrangement.spacedBy(16.dp)
        ) {
            // Reference 1 Signature Live Workout Stage (Studio Hero + Floating "Next exercise >" + Giant Timer + Prev/Pause/Next)
            item {
                Column(verticalArrangement = Arrangement.spacedBy(12.dp)) {
                    // Studio Exercise Hero Frame
                    Box(
                        modifier = Modifier
                            .fillMaxWidth()
                            .height(256.dp)
                            .clip(RoundedCornerShape(28.dp))
                            .background(MaterialTheme.colorScheme.surface)
                    ) {
                        AxenPhoto(
                            resId = if (focusedExercise != null) {
                                AxenAssets.exerciseImage(focusedExercise.exerciseId, focusedExercise.muscleGroup)
                            } else {
                                AxenAssets.progFree
                            },
                            contentDescription = focusedExercise?.exerciseName ?: draft.title,
                            modifier = Modifier.fillMaxSize()
                        )
                        Box(
                            modifier = Modifier
                                .fillMaxSize()
                                .background(
                                    Brush.verticalGradient(
                                        colors = listOf(
                                            Color.Transparent,
                                            Color.Transparent,
                                            AxenObsidian.copy(alpha = 0.86f)
                                        )
                                    )
                                )
                        )

                        // Reference 1 Floating "Berikutnya >" Mini Photo Card (Top-Right)
                        if (nextExercise != null) {
                            Column(
                                horizontalAlignment = Alignment.CenterHorizontally,
                                verticalArrangement = Arrangement.spacedBy(4.dp),
                                modifier = Modifier
                                    .align(Alignment.TopEnd)
                                    .padding(14.dp)
                                    .minimumInteractiveComponentSize()
                                    .clip(RoundedCornerShape(16.dp))
                                    .clickable { focusedIndex = (safeFocusedIndex + 1).coerceAtMost(draft.exercises.lastIndex) }
                            ) {
                                Surface(
                                    shape = RoundedCornerShape(16.dp),
                                    border = BorderStroke(1.5.dp, Color.White.copy(alpha = 0.75f)),
                                    shadowElevation = 6.dp
                                ) {
                                    AxenPhoto(
                                        resId = AxenAssets.exerciseImage(nextExercise.exerciseId, nextExercise.muscleGroup),
                                        contentDescription = "Berikutnya: ${nextExercise.exerciseName}",
                                        modifier = Modifier.size(56.dp)
                                    )
                                }
                                Surface(
                                    color = AxenObsidian.copy(alpha = 0.72f),
                                    shape = RoundedCornerShape(999.dp)
                                ) {
                                    Row(
                                        modifier = Modifier.padding(horizontal = 8.dp, vertical = 3.dp),
                                        verticalAlignment = Alignment.CenterVertically
                                    ) {
                                        Text(
                                            text = "Berikutnya",
                                            style = MaterialTheme.typography.labelSmall,
                                            color = AxenInkWhite
                                        )
                                        Icon(
                                            imageVector = Icons.AutoMirrored.Filled.KeyboardArrowRight,
                                            contentDescription = null,
                                            tint = AxenVolt,
                                            modifier = Modifier.size(14.dp)
                                        )
                                    }
                                }
                            }
                        }

                        // Exercise Title & Previous Record Hint overlay at Bottom-Left
                        Column(
                            modifier = Modifier
                                .align(Alignment.BottomStart)
                                .fillMaxWidth()
                                .padding(18.dp),
                            verticalArrangement = Arrangement.spacedBy(2.dp)
                        ) {
                            if (draft.exercises.isNotEmpty()) {
                                Text(
                                    text = "GERAKAN ${safeFocusedIndex + 1} DARI ${draft.exercises.size}",
                                    style = MaterialTheme.typography.labelSmall,
                                    color = AxenVolt
                                )
                            }
                            Text(
                                text = focusedExercise?.exerciseName ?: "Belum ada gerakan",
                                style = MaterialTheme.typography.titleLarge,
                                fontWeight = FontWeight.Bold,
                                color = AxenInkWhite,
                                maxLines = 1,
                                overflow = TextOverflow.Ellipsis
                            )
                            val prev = focusedExercise?.let { getPreviousHint(it.exerciseId) }
                            if (prev != null) {
                                Text(
                                    text = prev,
                                    style = MaterialTheme.typography.labelMedium,
                                    color = AxenInkWhite.copy(alpha = 0.8f)
                                )
                            }
                        }
                    }

                    // Reference 1 Giant Tabular Timer + Coral Progress Bar + Prev / [Volt Pause Square] / Next
                    Surface(
                        color = MaterialTheme.colorScheme.surface,
                        shape = RoundedCornerShape(26.dp),
                        border = BorderStroke(1.dp, MaterialTheme.colorScheme.outline.copy(alpha = 0.55f)),
                        modifier = Modifier.fillMaxWidth()
                    ) {
                        Column(
                            modifier = Modifier.padding(horizontal = 20.dp, vertical = 18.dp),
                            horizontalAlignment = Alignment.CenterHorizontally,
                            verticalArrangement = Arrangement.spacedBy(14.dp)
                        ) {
                            // Oversized Tabular Timer
                            Column(horizontalAlignment = Alignment.CenterHorizontally) {
                                Text(
                                    text = StrengthMath.formatDuration(draft.elapsedSeconds),
                                    style = MaterialTheme.typography.displayMedium.copy(
                                        fontFamily = JetBrainsMonoFamily,
                                        fontWeight = FontWeight.Bold,
                                        fontSize = 42.sp
                                    ),
                                    color = if (draft.status == SessionStatus.PAUSED) {
                                        AxenCoralProgress
                                    } else {
                                        MaterialTheme.colorScheme.onSurface
                                    }
                                )
                                if (draft.status == SessionStatus.PAUSED) {
                                    Text(
                                        text = "SESI DIJEDA",
                                        style = MaterialTheme.typography.labelSmall,
                                        color = AxenCoralProgress
                                    )
                                }
                            }

                            // Coral Progress Bar & Completion Readout
                            Column(
                                modifier = Modifier.fillMaxWidth(),
                                verticalArrangement = Arrangement.spacedBy(6.dp)
                            ) {
                                Row(
                                    modifier = Modifier.fillMaxWidth(),
                                    horizontalArrangement = Arrangement.SpaceBetween,
                                    verticalAlignment = Alignment.Bottom
                                ) {
                                    Column {
                                        Text(
                                            text = "$progressPercent%",
                                            style = MaterialTheme.typography.titleMedium.copy(
                                                fontFamily = JetBrainsMonoFamily,
                                                fontWeight = FontWeight.Bold
                                            ),
                                            color = MaterialTheme.colorScheme.onSurface
                                        )
                                        Text(
                                            text = "Selesai",
                                            style = MaterialTheme.typography.labelSmall,
                                            color = MaterialTheme.colorScheme.onSurfaceVariant
                                        )
                                    }
                                    Column(horizontalAlignment = Alignment.End) {
                                        Text(
                                            text = "$completedSetsCount / ${draft.exercises.sumOf { it.sets.size }}",
                                            style = MaterialTheme.typography.titleMedium.copy(
                                                fontFamily = JetBrainsMonoFamily,
                                                fontWeight = FontWeight.Bold
                                            ),
                                            color = MaterialTheme.colorScheme.onSurface
                                        )
                                        Text(
                                            text = "Target Set",
                                            style = MaterialTheme.typography.labelSmall,
                                            color = MaterialTheme.colorScheme.onSurfaceVariant
                                        )
                                    }
                                }
                                CoralProgressBar(progress = progressFraction)
                            }

                            // Prev — [Volt-Lime Rounded Square Pause/Play] — Next
                            Row(
                                modifier = Modifier.fillMaxWidth(),
                                verticalAlignment = Alignment.CenterVertically,
                                horizontalArrangement = Arrangement.SpaceEvenly
                            ) {
                                TextButton(
                                    onClick = {
                                        if (safeFocusedIndex > 0) focusedIndex = safeFocusedIndex - 1
                                    },
                                    enabled = safeFocusedIndex > 0,
                                    modifier = Modifier.minimumInteractiveComponentSize()
                                ) {
                                    Text(
                                        text = "Prev",
                                        style = MaterialTheme.typography.titleSmall,
                                        fontWeight = FontWeight.SemiBold
                                    )
                                }

                                Surface(
                                    color = AxenVolt,
                                    shape = RoundedCornerShape(20.dp),
                                    modifier = Modifier
                                        .size(64.dp)
                                        .clip(RoundedCornerShape(20.dp))
                                        .clickable(onClick = onTogglePauseResume)
                                        .testTag("workout_pause_resume_button")
                                ) {
                                    Box(contentAlignment = Alignment.Center) {
                                        Icon(
                                            imageVector = if (draft.status == SessionStatus.PAUSED) {
                                                Icons.Filled.PlayArrow
                                            } else {
                                                Icons.Filled.Pause
                                            },
                                            contentDescription = if (draft.status == SessionStatus.PAUSED) "Lanjut" else "Jeda",
                                            tint = AxenOnVolt,
                                            modifier = Modifier.size(30.dp)
                                        )
                                    }
                                }

                                TextButton(
                                    onClick = {
                                        if (safeFocusedIndex < draft.exercises.lastIndex) {
                                            focusedIndex = safeFocusedIndex + 1
                                        }
                                    },
                                    enabled = safeFocusedIndex < draft.exercises.lastIndex,
                                    modifier = Modifier.minimumInteractiveComponentSize()
                                ) {
                                    Text(
                                        text = "Next",
                                        style = MaterialTheme.typography.titleSmall,
                                        fontWeight = FontWeight.SemiBold
                                    )
                                }
                            }
                        }
                    }
                }
            }

            // Active Rest Timer Strip OR Quick Rest Timer Presets
            item {
                AnimatedVisibility(visible = restTimer.remainingSeconds > 0) {
                    RestTimerStrip(
                        state = restTimer,
                        onTogglePause = onToggleRestPause,
                        onAdjust = onAdjustRestTimer,
                        onSkip = onSkipRestTimer
                    )
                }
                if (restTimer.remainingSeconds == 0) {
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
                                shape = RoundedCornerShape(999.dp),
                                border = BorderStroke(1.dp, MaterialTheme.colorScheme.outline.copy(alpha = 0.6f)),
                                modifier = Modifier
                                    .minimumInteractiveComponentSize()
                                    .clip(RoundedCornerShape(999.dp))
                                    .clickable { onStartRestTimer(sec) }
                            ) {
                                Text(
                                    text = "${sec}d",
                                    style = MaterialTheme.typography.labelMedium.copy(fontFamily = JetBrainsMonoFamily),
                                    fontWeight = FontWeight.SemiBold,
                                    modifier = Modifier.padding(horizontal = 12.dp, vertical = 8.dp)
                                )
                            }
                        }
                    }
                }
            }

            // Exercise Logging Cards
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
                        isFocused = exIndex == safeFocusedIndex,
                        unit = unit,
                        previousHint = getPreviousHint(ex.exerciseId),
                        onFocus = { focusedIndex = exIndex },
                        onAddSet = { onAddSet(exIndex) },
                        onRemoveSet = { setIdx -> onRemoveSet(exIndex, setIdx) },
                        onUpdateSet = { setIdx, weightKg, reps ->
                            onUpdateSet(exIndex, setIdx, weightKg, reps)
                        },
                        onToggleComplete = { setIdx ->
                            focusedIndex = exIndex
                            onToggleSetComplete(exIndex, setIdx)
                        },
                        onRemoveExercise = { onRemoveExercise(exIndex) }
                    )
                }
            }

            item {
                OutlinedButton(
                    onClick = { showExercisePicker = true },
                    shape = RoundedCornerShape(999.dp),
                    modifier = Modifier
                        .fillMaxWidth()
                        .height(52.dp)
                        .testTag("workout_add_exercise_button")
                ) {
                    Icon(Icons.Filled.Add, contentDescription = null)
                    Spacer(modifier = Modifier.width(8.dp))
                    Text("Tambah Gerakan ke Sesi", fontWeight = FontWeight.SemiBold)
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
                    shape = RoundedCornerShape(18.dp),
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
                        shape = RoundedCornerShape(999.dp),
                        colors = ButtonDefaults.outlinedButtonColors(contentColor = MaterialTheme.colorScheme.error),
                        border = BorderStroke(1.dp, MaterialTheme.colorScheme.error.copy(alpha = 0.55f)),
                        modifier = Modifier
                            .weight(1f)
                            .height(52.dp)
                    ) {
                        Text("Batalkan Sesi", fontWeight = FontWeight.SemiBold)
                    }
                    Button(
                        onClick = { showFinishDialog = true },
                        enabled = !isBusy,
                        shape = RoundedCornerShape(999.dp),
                        colors = ButtonDefaults.buttonColors(
                            containerColor = AxenVolt,
                            contentColor = AxenOnVolt
                        ),
                        modifier = Modifier
                            .weight(1.25f)
                            .height(52.dp)
                    ) {
                        Text("Selesaikan Latihan", fontWeight = FontWeight.Bold)
                    }
                }
            }

            item { Spacer(modifier = Modifier.height(10.dp)) }
        }
    }

    if (showExercisePicker) {
        ExercisePickerDialog(
            exercises = allExercises,
            onDismiss = { showExercisePicker = false },
            onSelect = { ex ->
                onAddExercise(ex)
                focusedIndex = draft.exercises.size
                showExercisePicker = false
            }
        )
    }

    if (showFinishDialog) {
        val totalVol = StrengthMath.computeTotalVolumeKg(draft.exercises)
        AlertDialog(
            onDismissRequest = { showFinishDialog = false },
            shape = RoundedCornerShape(26.dp),
            title = { Text("Selesaikan sesi latihan?", fontWeight = FontWeight.Bold) },
            text = {
                Text(
                    "Sesi \"${draft.title}\" akan disimpan ke riwayat Anda ($completedSetsCount set selesai, total volume ${StrengthMath.formatVolume(totalVol, unit)}). Rekor pribadi baru akan otomatis diperbarui."
                )
            },
            confirmButton = {
                Button(
                    onClick = {
                        showFinishDialog = false
                        onFinishSession()
                    },
                    shape = RoundedCornerShape(999.dp),
                    colors = ButtonDefaults.buttonColors(
                        containerColor = AxenVolt,
                        contentColor = AxenOnVolt
                    )
                ) {
                    Text("Simpan Sesi", fontWeight = FontWeight.Bold)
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
            shape = RoundedCornerShape(26.dp),
            title = { Text("Batalkan sesi ini?", fontWeight = FontWeight.Bold) },
            text = { Text("Semua set yang tercatat dalam sesi berjalan ini akan dihapus.") },
            confirmButton = {
                Button(
                    onClick = {
                        showDiscardDialog = false
                        onDiscardSession()
                    },
                    shape = RoundedCornerShape(999.dp),
                    colors = ButtonDefaults.buttonColors(containerColor = MaterialTheme.colorScheme.error)
                ) {
                    Text("Ya, Batalkan", fontWeight = FontWeight.Bold)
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
        SaveStatus.Saving -> Triple("Menyimpan...", Icons.Filled.CloudSync, AxenCoralProgress)
        SaveStatus.Saved -> Triple("Tersimpan otomatis", Icons.Filled.CloudDone, AxenEmerald)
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
        color = AxenVolt,
        shape = RoundedCornerShape(22.dp),
        modifier = Modifier.fillMaxWidth()
    ) {
        Column(
            modifier = Modifier.padding(14.dp),
            verticalArrangement = Arrangement.spacedBy(10.dp)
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
                        tint = AxenOnVolt
                    )
                    Text(
                        text = "Istirahat ${StrengthMath.formatDuration(state.remainingSeconds.toLong())}",
                        style = MaterialTheme.typography.titleMedium.copy(
                            fontFamily = JetBrainsMonoFamily,
                            fontWeight = FontWeight.Bold
                        ),
                        color = AxenOnVolt
                    )
                }
                Row(horizontalArrangement = Arrangement.spacedBy(2.dp)) {
                    TextButton(onClick = { onAdjust(-15) }) {
                        Text("-15d", color = AxenOnVolt, fontWeight = FontWeight.Bold)
                    }
                    TextButton(onClick = { onAdjust(15) }) {
                        Text("+15d", color = AxenOnVolt, fontWeight = FontWeight.Bold)
                    }
                    IconButton(onClick = onTogglePause) {
                        Icon(
                            imageVector = if (state.running) Icons.Filled.Pause else Icons.Filled.PlayArrow,
                            contentDescription = if (state.running) "Jeda istirahat" else "Lanjut istirahat",
                            tint = AxenOnVolt
                        )
                    }
                    IconButton(onClick = onSkip) {
                        Icon(
                            Icons.Filled.SkipNext,
                            contentDescription = "Lewati istirahat",
                            tint = AxenOnVolt
                        )
                    }
                }
            }
            LinearProgressIndicator(
                progress = { progress.coerceIn(0f, 1f) },
                color = AxenOnVolt,
                trackColor = AxenOnVolt.copy(alpha = 0.2f),
                modifier = Modifier
                    .fillMaxWidth()
                    .height(6.dp)
                    .clip(RoundedCornerShape(999.dp))
            )
        }
    }
}

@Composable
private fun ExerciseLoggingCard(
    exercise: SessionExerciseLog,
    isFocused: Boolean,
    unit: WeightUnit,
    previousHint: String?,
    onFocus: () -> Unit,
    onAddSet: () -> Unit,
    onRemoveSet: (Int) -> Unit,
    onUpdateSet: (Int, Double, Long) -> Unit,
    onToggleComplete: (Int) -> Unit,
    onRemoveExercise: () -> Unit
) {
    Surface(
        color = MaterialTheme.colorScheme.surface,
        shape = RoundedCornerShape(24.dp),
        border = BorderStroke(
            width = if (isFocused) 1.5.dp else 1.dp,
            color = if (isFocused) AxenVolt else MaterialTheme.colorScheme.outline.copy(alpha = 0.55f)
        ),
        modifier = Modifier.fillMaxWidth()
    ) {
        Column(
            modifier = Modifier.padding(14.dp),
            verticalArrangement = Arrangement.spacedBy(10.dp)
        ) {
            Row(
                modifier = Modifier
                    .fillMaxWidth()
                    .clip(RoundedCornerShape(14.dp))
                    .clickable(onClick = onFocus),
                horizontalArrangement = Arrangement.spacedBy(12.dp),
                verticalAlignment = Alignment.CenterVertically
            ) {
                AxenPhoto(
                    resId = AxenAssets.exerciseImage(exercise.exerciseId, exercise.muscleGroup),
                    contentDescription = exercise.exerciseName,
                    modifier = Modifier
                        .size(54.dp)
                        .clip(RoundedCornerShape(14.dp))
                )
                Column(modifier = Modifier.weight(1f)) {
                    Text(
                        text = exercise.exerciseName,
                        style = MaterialTheme.typography.titleMedium,
                        fontWeight = FontWeight.Bold,
                        maxLines = 1,
                        overflow = TextOverflow.Ellipsis
                    )
                    if (previousHint != null) {
                        Text(
                            text = previousHint,
                            style = MaterialTheme.typography.labelMedium,
                            color = MaterialTheme.colorScheme.primary
                        )
                    } else {
                        Text(
                            text = "${exercise.sets.count { it.completed }}/${exercise.sets.size} set selesai",
                            style = MaterialTheme.typography.labelSmall,
                            color = MaterialTheme.colorScheme.onSurfaceVariant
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
                    .padding(horizontal = 6.dp),
                verticalAlignment = Alignment.CenterVertically,
                horizontalArrangement = Arrangement.spacedBy(8.dp)
            ) {
                Text("SET", style = MaterialTheme.typography.labelSmall, color = MaterialTheme.colorScheme.onSurfaceVariant, modifier = Modifier.width(34.dp))
                Text(
                    "BEBAN (${unit.symbol.uppercase()})",
                    style = MaterialTheme.typography.labelSmall,
                    color = MaterialTheme.colorScheme.onSurfaceVariant,
                    modifier = Modifier.weight(1f)
                )
                Text("REP", style = MaterialTheme.typography.labelSmall, color = MaterialTheme.colorScheme.onSurfaceVariant, modifier = Modifier.weight(0.8f))
                Text("OK", style = MaterialTheme.typography.labelSmall, color = MaterialTheme.colorScheme.onSurfaceVariant, modifier = Modifier.width(48.dp))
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
                shape = RoundedCornerShape(999.dp),
                modifier = Modifier
                    .fillMaxWidth()
                    .height(48.dp)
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
        MaterialTheme.colorScheme.primaryContainer.copy(alpha = 0.55f)
    } else {
        MaterialTheme.colorScheme.surfaceVariant.copy(alpha = 0.45f)
    }

    Surface(
        color = rowBg,
        shape = RoundedCornerShape(16.dp),
        modifier = Modifier.fillMaxWidth()
    ) {
        Row(
            modifier = Modifier
                .fillMaxWidth()
                .padding(horizontal = 8.dp, vertical = 6.dp),
            verticalAlignment = Alignment.CenterVertically,
            horizontalArrangement = Arrangement.spacedBy(8.dp)
        ) {
            Box(
                contentAlignment = Alignment.Center,
                modifier = Modifier
                    .minimumInteractiveComponentSize()
                    .width(28.dp)
                    .clip(CircleShape)
                    .clickable(onClick = onRemove)
            ) {
                Text(
                    text = "${setLog.setNumber}",
                    style = MaterialTheme.typography.titleSmall.copy(fontFamily = JetBrainsMonoFamily),
                    fontWeight = FontWeight.Bold,
                    color = if (setLog.completed) MaterialTheme.colorScheme.primary else MaterialTheme.colorScheme.onSurface
                )
            }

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
                shape = RoundedCornerShape(12.dp),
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
                shape = RoundedCornerShape(12.dp),
                textStyle = MaterialTheme.typography.bodyMedium.copy(fontFamily = JetBrainsMonoFamily),
                keyboardOptions = KeyboardOptions(keyboardType = KeyboardType.Number),
                modifier = Modifier.weight(0.8f)
            )

            Surface(
                color = if (setLog.completed) AxenVolt else MaterialTheme.colorScheme.surface,
                shape = RoundedCornerShape(14.dp),
                border = if (!setLog.completed) BorderStroke(1.dp, MaterialTheme.colorScheme.outline) else null,
                modifier = Modifier
                    .size(48.dp)
                    .clip(RoundedCornerShape(14.dp))
                    .clickable(onClick = onToggleComplete)
                    .testTag("set_complete_toggle_${setLog.setNumber}")
            ) {
                Box(contentAlignment = Alignment.Center) {
                    Icon(
                        imageVector = Icons.Filled.Check,
                        contentDescription = if (setLog.completed) "Set selesai" else "Tandai set selesai",
                        tint = if (setLog.completed) AxenOnVolt else MaterialTheme.colorScheme.onSurfaceVariant
                    )
                }
            }
        }
    }
}
