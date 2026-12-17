package com.example.ui.train

import androidx.compose.foundation.BorderStroke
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
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.LazyRow
import androidx.compose.foundation.lazy.items
import androidx.compose.foundation.lazy.itemsIndexed
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.Add
import androidx.compose.material.icons.filled.Close
import androidx.compose.material.icons.filled.Delete
import androidx.compose.material.icons.filled.Edit
import androidx.compose.material.icons.filled.FitnessCenter
import androidx.compose.material.icons.filled.PlayArrow
import androidx.compose.material.icons.filled.Search
import androidx.compose.material.icons.filled.Tune
import androidx.compose.material3.AlertDialog
import androidx.compose.material3.Button
import androidx.compose.material3.ButtonDefaults
import androidx.compose.material3.ExperimentalMaterial3Api
import androidx.compose.material3.FilterChip
import androidx.compose.material3.Icon
import androidx.compose.material3.IconButton
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.ModalBottomSheet
import androidx.compose.material3.OutlinedButton
import androidx.compose.material3.OutlinedTextField
import androidx.compose.material3.Surface
import androidx.compose.material3.Text
import androidx.compose.material3.TextButton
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
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.unit.dp
import com.example.data.catalog.ExerciseCatalog
import com.example.data.model.EquipmentType
import com.example.data.model.ExerciseDefinition
import com.example.data.model.MovementPattern
import com.example.data.model.MuscleGroup
import com.example.data.model.WorkoutTemplate
import com.example.ui.components.AxenAssets
import com.example.ui.components.AxenEmptyStateCard
import com.example.ui.components.AxenPhoto
import com.example.ui.components.AxenSectionHeader
import com.example.ui.components.AxenTagPill
import com.example.ui.components.VoltArrowCircleBadge
import com.example.ui.components.VoltStartWorkoutSplitButton
import com.example.ui.theme.AxenObsidian
import com.example.ui.theme.AxenOnVolt
import com.example.ui.theme.AxenVolt

@OptIn(ExperimentalMaterial3Api::class, ExperimentalLayoutApi::class)
@Composable
fun LatihanScreen(
    templates: List<WorkoutTemplate>,
    exercises: List<ExerciseDefinition>,
    onCreateTemplate: () -> Unit,
    onEditTemplate: (WorkoutTemplate) -> Unit,
    onDeleteTemplate: (String) -> Unit,
    onStartTemplate: (WorkoutTemplate) -> Unit,
    onAdoptStarterPreset: (ExerciseCatalog.StarterTemplatePreset) -> Unit,
    onAddCustomExercise: (
        name: String,
        primaryMuscle: String,
        equipment: String,
        movementPattern: String,
        description: String
    ) -> Unit
) {
    var selectedSegment by remember { mutableIntStateOf(0) }
    var searchQuery by remember { mutableStateOf("") }
    var selectedMuscle by remember { mutableStateOf<MuscleGroup?>(null) }
    var selectedEquipment by remember { mutableStateOf<EquipmentType?>(null) }
    var previewTemplate by remember { mutableStateOf<WorkoutTemplate?>(null) }
    var inspectedExercise by remember { mutableStateOf<ExerciseDefinition?>(null) }
    var showAddCustomDialog by remember { mutableStateOf(false) }

    val filteredExercises = remember(exercises, searchQuery, selectedMuscle, selectedEquipment) {
        val q = searchQuery.trim().lowercase()
        exercises.filter { ex ->
            val matchesQuery = q.isEmpty() ||
                ex.name.lowercase().contains(q) ||
                ex.aliases.any { it.lowercase().contains(q) } ||
                ex.muscleEnum.labelId.lowercase().contains(q)
            val matchesMuscle = selectedMuscle == null || ex.muscleEnum == selectedMuscle
            val matchesEquip = selectedEquipment == null || ex.equipmentEnum == selectedEquipment
            matchesQuery && matchesMuscle && matchesEquip
        }
    }

    Column(
        modifier = Modifier
            .fillMaxSize()
            .background(MaterialTheme.colorScheme.background)
    ) {
        // Header + Reference 2 Volt-Lime Pill Segmented Toggle
        Column(
            modifier = Modifier
                .fillMaxWidth()
                .padding(horizontal = 20.dp, vertical = 14.dp),
            verticalArrangement = Arrangement.spacedBy(12.dp)
        ) {
            Row(
                modifier = Modifier.fillMaxWidth(),
                horizontalArrangement = Arrangement.SpaceBetween,
                verticalAlignment = Alignment.CenterVertically
            ) {
                Column(verticalArrangement = Arrangement.spacedBy(2.dp)) {
                    Text(
                        text = "RENCANA & GERAKAN",
                        style = MaterialTheme.typography.labelSmall,
                        color = MaterialTheme.colorScheme.primary
                    )
                    Text(
                        text = if (selectedSegment == 0) "Program Latihan" else "Pustaka Gerakan",
                        style = MaterialTheme.typography.headlineSmall,
                        fontWeight = FontWeight.ExtraBold,
                        color = MaterialTheme.colorScheme.onBackground
                    )
                }

                Button(
                    onClick = {
                        if (selectedSegment == 0) onCreateTemplate() else showAddCustomDialog = true
                    },
                    shape = RoundedCornerShape(999.dp),
                    colors = ButtonDefaults.buttonColors(
                        containerColor = AxenVolt,
                        contentColor = AxenOnVolt
                    ),
                    contentPadding = PaddingValues(horizontal = 16.dp, vertical = 10.dp),
                    modifier = Modifier.testTag(
                        if (selectedSegment == 0) "latihan_create_template_button" else "latihan_add_exercise_button"
                    )
                ) {
                    Icon(Icons.Filled.Add, contentDescription = null, modifier = Modifier.size(18.dp))
                    Spacer(modifier = Modifier.width(4.dp))
                    Text(
                        text = if (selectedSegment == 0) "Buat" else "Baru",
                        fontWeight = FontWeight.Bold
                    )
                }
            }

            // Reference 2 Volt-Lime Dual Pill Switch
            Surface(
                color = MaterialTheme.colorScheme.surfaceVariant,
                shape = RoundedCornerShape(999.dp),
                modifier = Modifier.fillMaxWidth()
            ) {
                Row(
                    modifier = Modifier
                        .fillMaxWidth()
                        .padding(4.dp),
                    horizontalArrangement = Arrangement.spacedBy(4.dp)
                ) {
                    listOf("Program (${templates.size})", "Gerakan (${exercises.size})").forEachIndexed { idx, label ->
                        val active = selectedSegment == idx
                        Surface(
                            color = if (active) AxenVolt else Color.Transparent,
                            shape = RoundedCornerShape(999.dp),
                            modifier = Modifier
                                .weight(1f)
                                .height(42.dp)
                                .clip(RoundedCornerShape(999.dp))
                                .clickable { selectedSegment = idx }
                                .testTag("latihan_segment_$idx")
                        ) {
                            Box(contentAlignment = Alignment.Center) {
                                Text(
                                    text = label,
                                    style = MaterialTheme.typography.labelLarge,
                                    fontWeight = if (active) FontWeight.Bold else FontWeight.Medium,
                                    color = if (active) AxenOnVolt else MaterialTheme.colorScheme.onSurfaceVariant
                                )
                            }
                        }
                    }
                }
            }
        }

        if (selectedSegment == 0) {
            LazyColumn(
                modifier = Modifier.fillMaxSize(),
                contentPadding = PaddingValues(bottom = 108.dp),
                verticalArrangement = Arrangement.spacedBy(16.dp)
            ) {
                // Visual Muscle Group Explorer using all 7 muscle category assets
                item {
                    Column(verticalArrangement = Arrangement.spacedBy(10.dp)) {
                        AxenSectionHeader(
                            title = "Fokus kelompok otot",
                            modifier = Modifier.padding(horizontal = 20.dp)
                        )
                        LazyRow(
                            contentPadding = PaddingValues(horizontal = 20.dp),
                            horizontalArrangement = Arrangement.spacedBy(10.dp)
                        ) {
                            items(MuscleGroup.entries) { muscle ->
                                val count = exercises.count { it.muscleEnum == muscle }
                                Box(
                                    modifier = Modifier
                                        .width(132.dp)
                                        .height(92.dp)
                                        .clip(RoundedCornerShape(18.dp))
                                        .clickable {
                                            selectedMuscle = muscle
                                            selectedEquipment = null
                                            selectedSegment = 1
                                        }
                                        .testTag("muscle_card_${muscle.name.lowercase()}")
                                ) {
                                    AxenPhoto(
                                        resId = AxenAssets.muscleGroupImage(muscle),
                                        contentDescription = muscle.labelId,
                                        modifier = Modifier.fillMaxSize()
                                    )
                                    Box(
                                        modifier = Modifier
                                            .fillMaxSize()
                                            .background(
                                                Brush.verticalGradient(
                                                    listOf(
                                                        Color.Transparent,
                                                        AxenObsidian.copy(alpha = 0.85f)
                                                    )
                                                )
                                            )
                                    )
                                    Column(
                                        modifier = Modifier
                                            .align(Alignment.BottomStart)
                                            .padding(10.dp)
                                    ) {
                                        Text(
                                            text = muscle.labelId,
                                            style = MaterialTheme.typography.titleSmall,
                                            fontWeight = FontWeight.Bold,
                                            color = Color.White
                                        )
                                        Text(
                                            text = "$count gerakan",
                                            style = MaterialTheme.typography.labelSmall,
                                            color = AxenVolt
                                        )
                                    }
                                }
                            }
                        }
                    }
                }

                // Saved User Templates — Reference 2 Wide Photographic Plan Cards with Volt-Lime ↗ Circle
                item {
                    AxenSectionHeader(
                        title = "Rencana latihan saya",
                        modifier = Modifier.padding(horizontal = 20.dp)
                    )
                }

                if (templates.isEmpty()) {
                    item {
                        AxenEmptyStateCard(
                            icon = Icons.Filled.FitnessCenter,
                            title = "Belum ada rencana tersimpan",
                            description = "Buat rencana latihan pribadi atau pilih salah satu template siap pakai di bawah ini.",
                            primaryActionLabel = "Buat Rencana",
                            onPrimaryAction = onCreateTemplate,
                            modifier = Modifier.padding(horizontal = 20.dp)
                        )
                    }
                } else {
                    itemsIndexed(templates, key = { _, it -> it.id }) { index, tpl ->
                        PhotographicPlanCard(
                            coverRes = AxenAssets.programCover(tpl.name, index),
                            title = tpl.name,
                            subtitle = tpl.description.ifBlank {
                                "${tpl.exercises.size} gerakan • ${tpl.exercises.sumOf { it.targetSets }} set target"
                            },
                            badges = listOf("${tpl.exercises.size} gerakan") +
                                tpl.scheduledDays.take(3),
                            onClick = { previewTemplate = tpl },
                            modifier = Modifier
                                .padding(horizontal = 20.dp)
                                .testTag("template_card_${tpl.id}")
                        )
                    }
                }

                // Starter Presets Section (also styled as wide photographic cards)
                item {
                    AxenSectionHeader(
                        title = "Template siap pakai",
                        modifier = Modifier.padding(horizontal = 20.dp)
                    )
                }

                itemsIndexed(ExerciseCatalog.starterPresets) { idx, preset ->
                    PhotographicPlanCard(
                        coverRes = AxenAssets.programCover(preset.name, idx + 3),
                        title = preset.name,
                        subtitle = preset.description,
                        badges = listOf("Tambah ke Rencana", "${preset.exercises.size} gerakan"),
                        onClick = { onAdoptStarterPreset(preset) },
                        modifier = Modifier
                            .padding(horizontal = 20.dp)
                            .testTag("starter_preset_card_$idx")
                    )
                }
            }
        } else {
            // Exercise Library Tab (Reference 2 Filter Row + Reference 1 Square Studio Exercise Thumbnails)
            LazyColumn(
                modifier = Modifier.fillMaxSize(),
                contentPadding = PaddingValues(horizontal = 20.dp, vertical = 4.dp),
                verticalArrangement = Arrangement.spacedBy(12.dp)
            ) {
                item {
                    OutlinedTextField(
                        value = searchQuery,
                        onValueChange = { searchQuery = it },
                        placeholder = { Text("Cari gerakan (mis. Bench Press, Squat, Row)...") },
                        leadingIcon = { Icon(Icons.Filled.Search, contentDescription = null) },
                        trailingIcon = if (searchQuery.isNotEmpty()) {
                            {
                                IconButton(onClick = { searchQuery = "" }) {
                                    Icon(Icons.Filled.Close, contentDescription = "Hapus pencarian")
                                }
                            }
                        } else null,
                        singleLine = true,
                        shape = RoundedCornerShape(999.dp),
                        modifier = Modifier
                            .fillMaxWidth()
                            .testTag("exercise_search_input")
                    )
                }

                // Reference 2 Volt-Lime Filter Icon Circle + Filter Pills
                item {
                    Row(
                        modifier = Modifier
                            .fillMaxWidth()
                            .horizontalScroll(rememberScrollState()),
                        verticalAlignment = Alignment.CenterVertically,
                        horizontalArrangement = Arrangement.spacedBy(8.dp)
                    ) {
                        Surface(
                            color = AxenVolt,
                            shape = CircleShape,
                            modifier = Modifier
                                .size(40.dp)
                                .clip(CircleShape)
                                .clickable {
                                    selectedMuscle = null
                                    selectedEquipment = null
                                }
                        ) {
                            Box(contentAlignment = Alignment.Center) {
                                Icon(
                                    imageVector = Icons.Filled.Tune,
                                    contentDescription = "Reset filter",
                                    tint = AxenOnVolt,
                                    modifier = Modifier.size(20.dp)
                                )
                            }
                        }

                        FilterChip(
                            selected = selectedMuscle == null,
                            onClick = { selectedMuscle = null },
                            label = { Text("Semua Otot") },
                            shape = RoundedCornerShape(999.dp)
                        )
                        MuscleGroup.entries.forEach { muscle ->
                            FilterChip(
                                selected = selectedMuscle == muscle,
                                onClick = {
                                    selectedMuscle = if (selectedMuscle == muscle) null else muscle
                                },
                                label = { Text(muscle.labelId) },
                                shape = RoundedCornerShape(999.dp)
                            )
                        }
                    }
                }

                item {
                    Row(
                        modifier = Modifier
                            .fillMaxWidth()
                            .horizontalScroll(rememberScrollState()),
                        horizontalArrangement = Arrangement.spacedBy(8.dp)
                    ) {
                        EquipmentType.entries.forEach { eq ->
                            FilterChip(
                                selected = selectedEquipment == eq,
                                onClick = {
                                    selectedEquipment = if (selectedEquipment == eq) null else eq
                                },
                                label = { Text(eq.labelId) },
                                shape = RoundedCornerShape(999.dp)
                            )
                        }
                    }
                }

                items(filteredExercises, key = { it.id }) { exercise ->
                    ExercisePhotoRowCard(
                        exercise = exercise,
                        onClick = { inspectedExercise = exercise }
                    )
                }

                item {
                    Spacer(modifier = Modifier.height(96.dp))
                }
            }
        }
    }

    // Reference 1 Full-Bleed Workout Preview Bottom Sheet (with Split Volt Start CTA + Round 1 Exercise Photos!)
    previewTemplate?.let { tpl ->
        ModalBottomSheet(
            onDismissRequest = { previewTemplate = null },
            containerColor = MaterialTheme.colorScheme.background
        ) {
            WorkoutPreviewSheetContent(
                template = tpl,
                onStart = {
                    previewTemplate = null
                    onStartTemplate(tpl)
                },
                onEdit = {
                    previewTemplate = null
                    onEditTemplate(tpl)
                },
                onDelete = {
                    previewTemplate = null
                    onDeleteTemplate(tpl.id)
                }
            )
        }
    }

    // Full Studio Exercise Detail Dialog
    inspectedExercise?.let { ex ->
        AlertDialog(
            onDismissRequest = { inspectedExercise = null },
            title = { Text(ex.name, fontWeight = FontWeight.Bold) },
            text = {
                Column(verticalArrangement = Arrangement.spacedBy(12.dp)) {
                    AxenPhoto(
                        resId = AxenAssets.exerciseImage(ex.id, ex.primaryMuscle),
                        contentDescription = ex.name,
                        modifier = Modifier
                            .fillMaxWidth()
                            .height(220.dp)
                            .clip(RoundedCornerShape(18.dp))
                    )
                    FlowRow(
                        horizontalArrangement = Arrangement.spacedBy(6.dp),
                        verticalArrangement = Arrangement.spacedBy(6.dp)
                    ) {
                        AxenTagPill(
                            text = ex.muscleEnum.labelId,
                            containerColor = AxenVolt,
                            contentColor = AxenOnVolt
                        )
                        AxenTagPill(text = ex.equipmentEnum.labelId)
                        AxenTagPill(text = ex.patternEnum.labelId)
                    }
                    Text(
                        text = ex.description.ifBlank { "Gerakan kustom pribadi." },
                        style = MaterialTheme.typography.bodyMedium,
                        color = MaterialTheme.colorScheme.onSurfaceVariant
                    )
                }
            },
            confirmButton = {
                TextButton(onClick = { inspectedExercise = null }) {
                    Text("Tutup")
                }
            }
        )
    }

    if (showAddCustomDialog) {
        AddCustomExerciseDialog(
            onDismiss = { showAddCustomDialog = false },
            onConfirm = { name, muscle, equip, pattern, desc ->
                onAddCustomExercise(name, muscle, equip, pattern, desc)
                showAddCustomDialog = false
            }
        )
    }
}

/**
 * Reference 2 Plan Overview wide photographic card with bottom dark gradient scrim,
 * title/subtitle on left, and floating circular Volt-Lime ↗ badge on right.
 */
@Composable
private fun PhotographicPlanCard(
    coverRes: Int,
    title: String,
    subtitle: String,
    badges: List<String>,
    onClick: () -> Unit,
    modifier: Modifier = Modifier
) {
    Box(
        modifier = modifier
            .fillMaxWidth()
            .height(168.dp)
            .clip(RoundedCornerShape(24.dp))
            .clickable(onClick = onClick)
    ) {
        AxenPhoto(
            resId = coverRes,
            contentDescription = title,
            modifier = Modifier.fillMaxSize()
        )
        Box(
            modifier = Modifier
                .fillMaxSize()
                .background(
                    Brush.verticalGradient(
                        0.0f to Color.Transparent,
                        0.45f to AxenObsidian.copy(alpha = 0.35f),
                        1.0f to AxenObsidian.copy(alpha = 0.92f)
                    )
                )
        )

        // Top-left frosted chips
        Row(
            modifier = Modifier
                .align(Alignment.TopStart)
                .padding(14.dp),
            horizontalArrangement = Arrangement.spacedBy(6.dp)
        ) {
            badges.forEach { badge ->
                Surface(
                    color = AxenObsidian.copy(alpha = 0.72f),
                    shape = RoundedCornerShape(999.dp)
                ) {
                    Text(
                        text = badge,
                        style = MaterialTheme.typography.labelSmall,
                        color = Color.White,
                        modifier = Modifier.padding(horizontal = 10.dp, vertical = 5.dp)
                    )
                }
            }
        }

        // Bottom info + Reference 2 Volt-Lime circular ↗ arrow
        Row(
            modifier = Modifier
                .align(Alignment.BottomStart)
                .fillMaxWidth()
                .padding(16.dp),
            verticalAlignment = Alignment.Bottom,
            horizontalArrangement = Arrangement.SpaceBetween
        ) {
            Column(
                modifier = Modifier
                    .weight(1f)
                    .padding(end = 12.dp),
                verticalArrangement = Arrangement.spacedBy(2.dp)
            ) {
                Text(
                    text = title,
                    style = MaterialTheme.typography.titleLarge,
                    fontWeight = FontWeight.Bold,
                    color = Color.White,
                    maxLines = 1,
                    overflow = TextOverflow.Ellipsis
                )
                Text(
                    text = subtitle,
                    style = MaterialTheme.typography.bodySmall,
                    color = Color.White.copy(alpha = 0.80f),
                    maxLines = 1,
                    overflow = TextOverflow.Ellipsis
                )
            }
            VoltArrowCircleBadge(
                contentDescription = "Buka $title",
                size = 40.dp
            )
        }
    }
}

/**
 * Reference 1 Full-Bleed Workout Preview Sheet with:
 * - Studio photographic hero header & translucent metadata pills
 * - Signature Volt-Lime Split "Mulai Latihan" CTA button
 * - Dark rounded "Ronde 1" card with square studio exercise thumbnails & play badges
 */
@Composable
private fun WorkoutPreviewSheetContent(
    template: WorkoutTemplate,
    onStart: () -> Unit,
    onEdit: () -> Unit,
    onDelete: () -> Unit
) {
    val totalSets = template.exercises.sumOf { it.targetSets }.toInt()
    val estMinutes = (totalSets * 2.5).toInt().coerceIn(15, 90)

    LazyColumn(
        modifier = Modifier.fillMaxWidth(),
        contentPadding = PaddingValues(start = 20.dp, end = 20.dp, bottom = 32.dp),
        verticalArrangement = Arrangement.spacedBy(16.dp)
    ) {
        item {
            Box(
                modifier = Modifier
                    .fillMaxWidth()
                    .height(220.dp)
                    .clip(RoundedCornerShape(26.dp))
            ) {
                AxenPhoto(
                    resId = AxenAssets.programCover(template.name),
                    contentDescription = template.name,
                    modifier = Modifier.fillMaxSize()
                )
                Box(
                    modifier = Modifier
                        .fillMaxSize()
                        .background(
                            Brush.verticalGradient(
                                0.0f to Color.Transparent,
                                0.5f to AxenObsidian.copy(alpha = 0.4f),
                                1.0f to AxenObsidian.copy(alpha = 0.94f)
                            )
                        )
                )
                Column(
                    modifier = Modifier
                        .align(Alignment.BottomStart)
                        .padding(18.dp),
                    verticalArrangement = Arrangement.spacedBy(8.dp)
                ) {
                    Text(
                        text = template.name,
                        style = MaterialTheme.typography.headlineSmall,
                        fontWeight = FontWeight.ExtraBold,
                        color = Color.White
                    )
                    Row(horizontalArrangement = Arrangement.spacedBy(8.dp)) {
                        Surface(
                            color = Color.White.copy(alpha = 0.18f),
                            shape = RoundedCornerShape(999.dp)
                        ) {
                            Text(
                                text = "${template.exercises.size} Gerakan • $totalSets Set",
                                style = MaterialTheme.typography.labelMedium,
                                color = Color.White,
                                modifier = Modifier.padding(horizontal = 12.dp, vertical = 6.dp)
                            )
                        }
                        Surface(
                            color = Color.White.copy(alpha = 0.18f),
                            shape = RoundedCornerShape(999.dp)
                        ) {
                            Text(
                                text = "~$estMinutes mnt",
                                style = MaterialTheme.typography.labelMedium,
                                color = Color.White,
                                modifier = Modifier.padding(horizontal = 12.dp, vertical = 6.dp)
                            )
                        }
                    }
                }
            }
        }

        // Reference 1 Signature Split Volt-Lime Start Workout Button
        item {
            VoltStartWorkoutSplitButton(
                label = "Mulai Latihan",
                onClick = onStart,
                modifier = Modifier.testTag("preview_start_workout_button")
            )
        }

        // Round 1 Dark Exercise List Container (Reference 1!)
        item {
            Surface(
                color = MaterialTheme.colorScheme.surface,
                shape = RoundedCornerShape(24.dp),
                border = BorderStroke(1.dp, MaterialTheme.colorScheme.outline.copy(alpha = 0.55f)),
                modifier = Modifier.fillMaxWidth()
            ) {
                Column(
                    modifier = Modifier.padding(16.dp),
                    verticalArrangement = Arrangement.spacedBy(12.dp)
                ) {
                    Text(
                        text = "Rangkaian Gerakan",
                        style = MaterialTheme.typography.titleMedium,
                        fontWeight = FontWeight.Bold,
                        color = MaterialTheme.colorScheme.onSurface
                    )

                    template.exercises.forEach { ex ->
                        Row(
                            modifier = Modifier.fillMaxWidth(),
                            verticalAlignment = Alignment.CenterVertically,
                            horizontalArrangement = Arrangement.spacedBy(12.dp)
                        ) {
                            AxenPhoto(
                                resId = AxenAssets.exerciseImage(ex.exerciseId, ex.muscleGroup),
                                contentDescription = ex.exerciseName,
                                modifier = Modifier
                                    .size(56.dp)
                                    .clip(RoundedCornerShape(14.dp))
                            )
                            Column(
                                modifier = Modifier.weight(1f),
                                verticalArrangement = Arrangement.spacedBy(2.dp)
                            ) {
                                Text(
                                    text = ex.exerciseName,
                                    style = MaterialTheme.typography.titleSmall,
                                    fontWeight = FontWeight.SemiBold,
                                    color = MaterialTheme.colorScheme.onSurface,
                                    maxLines = 1,
                                    overflow = TextOverflow.Ellipsis
                                )
                                Text(
                                    text = "${ex.targetSets} set x ${ex.targetRepMin}-${ex.targetRepMax} rep  •  Istirahat ${ex.restSeconds} dtk",
                                    style = MaterialTheme.typography.bodySmall,
                                    color = MaterialTheme.colorScheme.onSurfaceVariant
                                )
                            }
                            Surface(
                                color = Color.Transparent,
                                shape = CircleShape,
                                border = BorderStroke(1.dp, MaterialTheme.colorScheme.outline),
                                modifier = Modifier.size(34.dp)
                            ) {
                                Box(contentAlignment = Alignment.Center) {
                                    Icon(
                                        imageVector = Icons.Filled.PlayArrow,
                                        contentDescription = null,
                                        tint = MaterialTheme.colorScheme.secondary,
                                        modifier = Modifier.size(16.dp)
                                    )
                                }
                            }
                        }
                    }
                }
            }
        }

        // Secondary Edit / Delete Row
        item {
            Row(
                modifier = Modifier.fillMaxWidth(),
                horizontalArrangement = Arrangement.spacedBy(10.dp)
            ) {
                OutlinedButton(
                    onClick = onEdit,
                    shape = RoundedCornerShape(999.dp),
                    modifier = Modifier
                        .weight(1f)
                        .height(48.dp)
                ) {
                    Icon(Icons.Filled.Edit, contentDescription = null, modifier = Modifier.size(16.dp))
                    Spacer(modifier = Modifier.width(6.dp))
                    Text("Ubah Rencana")
                }
                OutlinedButton(
                    onClick = onDelete,
                    shape = RoundedCornerShape(999.dp),
                    border = BorderStroke(1.dp, MaterialTheme.colorScheme.error.copy(alpha = 0.6f)),
                    colors = ButtonDefaults.outlinedButtonColors(contentColor = MaterialTheme.colorScheme.error),
                    modifier = Modifier.height(48.dp)
                ) {
                    Icon(Icons.Filled.Delete, contentDescription = "Hapus rencana", modifier = Modifier.size(18.dp))
                }
            }
        }
    }
}

@Composable
private fun ExercisePhotoRowCard(
    exercise: ExerciseDefinition,
    onClick: () -> Unit
) {
    Surface(
        color = MaterialTheme.colorScheme.surface,
        shape = RoundedCornerShape(20.dp),
        border = BorderStroke(1.dp, MaterialTheme.colorScheme.outline.copy(alpha = 0.55f)),
        modifier = Modifier
            .fillMaxWidth()
            .clip(RoundedCornerShape(20.dp))
            .clickable(onClick = onClick)
    ) {
        Row(
            modifier = Modifier
                .fillMaxWidth()
                .padding(10.dp),
            verticalAlignment = Alignment.CenterVertically,
            horizontalArrangement = Arrangement.spacedBy(12.dp)
        ) {
            AxenPhoto(
                resId = AxenAssets.exerciseImage(exercise.id, exercise.primaryMuscle),
                contentDescription = exercise.name,
                modifier = Modifier
                    .size(66.dp)
                    .clip(RoundedCornerShape(15.dp))
            )
            Column(
                modifier = Modifier.weight(1f),
                verticalArrangement = Arrangement.spacedBy(5.dp)
            ) {
                Text(
                    text = exercise.name,
                    style = MaterialTheme.typography.titleMedium,
                    fontWeight = FontWeight.SemiBold,
                    color = MaterialTheme.colorScheme.onSurface,
                    maxLines = 1,
                    overflow = TextOverflow.Ellipsis
                )
                Row(horizontalArrangement = Arrangement.spacedBy(6.dp)) {
                    AxenTagPill(
                        text = exercise.muscleEnum.labelId,
                        containerColor = MaterialTheme.colorScheme.primaryContainer,
                        contentColor = MaterialTheme.colorScheme.onPrimaryContainer
                    )
                    AxenTagPill(text = exercise.equipmentEnum.labelId)
                }
            }
            VoltArrowCircleBadge(
                contentDescription = "Detail ${exercise.name}",
                size = 34.dp,
                containerColor = MaterialTheme.colorScheme.surfaceVariant,
                contentColor = MaterialTheme.colorScheme.onSurface
            )
        }
    }
}

@OptIn(ExperimentalLayoutApi::class)
@Composable
private fun AddCustomExerciseDialog(
    onDismiss: () -> Unit,
    onConfirm: (String, String, String, String, String) -> Unit
) {
    var name by remember { mutableStateOf("") }
    var muscle by remember { mutableStateOf(MuscleGroup.CHEST) }
    var equipment by remember { mutableStateOf(EquipmentType.DUMBBELL) }
    var pattern by remember { mutableStateOf(MovementPattern.PUSH) }
    var description by remember { mutableStateOf("") }

    AlertDialog(
        onDismissRequest = onDismiss,
        title = { Text("Tambah Gerakan Kustom") },
        text = {
            Column(verticalArrangement = Arrangement.spacedBy(10.dp)) {
                OutlinedTextField(
                    value = name,
                    onValueChange = { name = it.take(80) },
                    label = { Text("Nama gerakan") },
                    singleLine = true,
                    modifier = Modifier.fillMaxWidth()
                )
                Text("Kelompok Otot", style = MaterialTheme.typography.labelMedium)
                FlowRow(
                    horizontalArrangement = Arrangement.spacedBy(6.dp),
                    verticalArrangement = Arrangement.spacedBy(4.dp)
                ) {
                    MuscleGroup.entries.forEach { m ->
                        FilterChip(
                            selected = muscle == m,
                            onClick = { muscle = m },
                            label = { Text(m.labelId) }
                        )
                    }
                }
                Text("Peralatan", style = MaterialTheme.typography.labelMedium)
                FlowRow(
                    horizontalArrangement = Arrangement.spacedBy(6.dp),
                    verticalArrangement = Arrangement.spacedBy(4.dp)
                ) {
                    EquipmentType.entries.forEach { eq ->
                        FilterChip(
                            selected = equipment == eq,
                            onClick = { equipment = eq },
                            label = { Text(eq.labelId) }
                        )
                    }
                }
                OutlinedTextField(
                    value = description,
                    onValueChange = { description = it.take(250) },
                    label = { Text("Catatan teknik (opsional)") },
                    minLines = 2,
                    modifier = Modifier.fillMaxWidth()
                )
            }
        },
        confirmButton = {
            Button(
                onClick = {
                    if (name.isNotBlank()) {
                        onConfirm(name.trim(), muscle.name, equipment.name, pattern.name, description.trim())
                    }
                },
                enabled = name.isNotBlank()
            ) {
                Text("Simpan")
            }
        },
        dismissButton = {
            TextButton(onClick = onDismiss) {
                Text("Batal")
            }
        }
    )
}
