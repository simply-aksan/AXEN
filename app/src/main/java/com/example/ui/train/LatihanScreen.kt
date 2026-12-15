package com.example.ui.train

import androidx.compose.foundation.BorderStroke
import androidx.compose.foundation.background
import androidx.compose.foundation.clickable
import androidx.compose.foundation.horizontalScroll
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
import androidx.compose.foundation.lazy.items
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.Add
import androidx.compose.material.icons.filled.Delete
import androidx.compose.material.icons.filled.Edit
import androidx.compose.material.icons.filled.FitnessCenter
import androidx.compose.material.icons.filled.Info
import androidx.compose.material.icons.filled.PlayArrow
import androidx.compose.material.icons.filled.Search
import androidx.compose.material3.AlertDialog
import androidx.compose.material3.Button
import androidx.compose.material3.ExperimentalMaterial3Api
import androidx.compose.material3.FilterChip
import androidx.compose.material3.Icon
import androidx.compose.material3.IconButton
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.ModalBottomSheet
import androidx.compose.material3.OutlinedButton
import androidx.compose.material3.OutlinedTextField
import androidx.compose.material3.SegmentedButton
import androidx.compose.material3.SegmentedButtonDefaults
import androidx.compose.material3.SingleChoiceSegmentedButtonRow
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
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import com.example.data.catalog.ExerciseCatalog
import com.example.data.model.DayCode
import com.example.data.model.EquipmentType
import com.example.data.model.ExerciseDefinition
import com.example.data.model.MovementPattern
import com.example.data.model.MuscleGroup
import com.example.data.model.WorkoutTemplate
import com.example.ui.components.AxenEmptyStateCard
import com.example.ui.components.AxenSectionHeader
import com.example.ui.components.AxenTagPill

@OptIn(ExperimentalMaterial3Api::class)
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
    var inspectedExercise by remember { mutableStateOf<ExerciseDefinition?>(null) }
    var showCreateCustomExercise by remember { mutableStateOf(false) }
    var templateToDelete by remember { mutableStateOf<WorkoutTemplate?>(null) }

    val filteredExercises = remember(exercises, searchQuery, selectedMuscle, selectedEquipment) {
        val q = searchQuery.trim().lowercase()
        exercises.filter { ex ->
            val matchesQuery = q.isEmpty() ||
                ex.name.lowercase().contains(q) ||
                ex.aliases.any { it.lowercase().contains(q) } ||
                ex.muscleEnum.labelId.lowercase().contains(q)
            val matchesMuscle = selectedMuscle == null || ex.primaryMuscle == selectedMuscle!!.name
            val matchesEquip = selectedEquipment == null || ex.equipment == selectedEquipment!!.name
            matchesQuery && matchesMuscle && matchesEquip
        }
    }

    Column(
        modifier = Modifier
            .fillMaxSize()
            .background(MaterialTheme.colorScheme.background)
    ) {
        Column(
            modifier = Modifier
                .fillMaxWidth()
                .padding(horizontal = 20.dp, vertical = 14.dp),
            verticalArrangement = Arrangement.spacedBy(12.dp)
        ) {
            Text(
                text = "AXEN // LATIHAN",
                style = MaterialTheme.typography.labelSmall,
                color = MaterialTheme.colorScheme.primary
            )
            SingleChoiceSegmentedButtonRow(modifier = Modifier.fillMaxWidth()) {
                SegmentedButton(
                    selected = selectedSegment == 0,
                    onClick = { selectedSegment = 0 },
                    shape = SegmentedButtonDefaults.itemShape(index = 0, count = 2),
                    modifier = Modifier.testTag("latihan_tab_templates")
                ) {
                    Text("Rencana & Jadwal")
                }
                SegmentedButton(
                    selected = selectedSegment == 1,
                    onClick = { selectedSegment = 1 },
                    shape = SegmentedButtonDefaults.itemShape(index = 1, count = 2),
                    modifier = Modifier.testTag("latihan_tab_library")
                ) {
                    Text("Pustaka Gerakan")
                }
            }
        }

        if (selectedSegment == 0) {
            LazyColumn(
                modifier = Modifier.fillMaxSize(),
                contentPadding = PaddingValues(start = 20.dp, end = 20.dp, bottom = 24.dp),
                verticalArrangement = Arrangement.spacedBy(16.dp)
            ) {
                // Weekly schedule overview
                item {
                    WeeklyScheduleStrip(templates = templates)
                }

                item {
                    AxenSectionHeader(
                        label = "Rencana Tersimpan",
                        title = "Template Latihan Anda",
                        actionText = "Buat Baru",
                        onActionClick = onCreateTemplate
                    )
                }

                if (templates.isEmpty()) {
                    item {
                        AxenEmptyStateCard(
                            icon = Icons.Filled.FitnessCenter,
                            title = "Belum ada rencana latihan",
                            description = "Buat rencana Anda sendiri atau adopsi salah satu contoh dasar di bawah. Anda bebas mengubah urutan dan target set kapan saja.",
                            primaryActionLabel = "Buat Rencana Pertama",
                            onPrimaryAction = onCreateTemplate
                        )
                    }
                } else {
                    items(templates, key = { it.id }) { tpl ->
                        TemplateCard(
                            template = tpl,
                            onStart = { onStartTemplate(tpl) },
                            onEdit = { onEditTemplate(tpl) },
                            onDelete = { templateToDelete = tpl }
                        )
                    }
                }

                item {
                    Surface(
                        color = MaterialTheme.colorScheme.surfaceVariant.copy(alpha = 0.55f),
                        shape = RoundedCornerShape(12.dp),
                        modifier = Modifier.fillMaxWidth()
                    ) {
                        Row(
                            modifier = Modifier.padding(12.dp),
                            horizontalArrangement = Arrangement.spacedBy(10.dp),
                            verticalAlignment = Alignment.CenterVertically
                        ) {
                            Icon(
                                imageVector = Icons.Filled.Info,
                                contentDescription = null,
                                tint = MaterialTheme.colorScheme.primary,
                                modifier = Modifier.size(18.dp)
                            )
                            Text(
                                text = "Template adalah panduan latihan. Mengubah template tidak akan mengubah riwayat sesi yang sudah selesai.",
                                style = MaterialTheme.typography.bodySmall,
                                color = MaterialTheme.colorScheme.onSurfaceVariant
                            )
                        }
                    }
                }

                item {
                    AxenSectionHeader(
                        label = "Contoh Siap Pakai",
                        title = "Adopsi Rencana Dasar"
                    )
                }

                items(ExerciseCatalog.starterPresets, key = { it.name }) { preset ->
                    Surface(
                        color = MaterialTheme.colorScheme.surface,
                        shape = RoundedCornerShape(16.dp),
                        border = BorderStroke(1.dp, MaterialTheme.colorScheme.outline.copy(alpha = 0.6f)),
                        modifier = Modifier.fillMaxWidth()
                    ) {
                        Column(
                            modifier = Modifier.padding(16.dp),
                            verticalArrangement = Arrangement.spacedBy(8.dp)
                        ) {
                            Row(
                                modifier = Modifier.fillMaxWidth(),
                                horizontalArrangement = Arrangement.SpaceBetween,
                                verticalAlignment = Alignment.CenterVertically
                            ) {
                                Column(modifier = Modifier.weight(1f)) {
                                    Text(preset.name, style = MaterialTheme.typography.titleMedium)
                                    Text(
                                        preset.description,
                                        style = MaterialTheme.typography.bodySmall,
                                        color = MaterialTheme.colorScheme.onSurfaceVariant
                                    )
                                }
                                OutlinedButton(
                                    onClick = { onAdoptStarterPreset(preset) },
                                    shape = RoundedCornerShape(12.dp)
                                ) {
                                    Icon(Icons.Filled.Add, contentDescription = null, modifier = Modifier.size(16.dp))
                                    Spacer(modifier = Modifier.width(4.dp))
                                    Text("Simpan")
                                }
                            }
                            Text(
                                text = preset.exercises.joinToString(" • ") { it.exerciseName },
                                style = MaterialTheme.typography.bodySmall,
                                color = MaterialTheme.colorScheme.onSurfaceVariant
                            )
                        }
                    }
                }
            }
        } else {
            // Exercise Library Tab
            Column(
                modifier = Modifier
                    .fillMaxSize()
                    .padding(horizontal = 20.dp),
                verticalArrangement = Arrangement.spacedBy(10.dp)
            ) {
                Row(
                    modifier = Modifier.fillMaxWidth(),
                    horizontalArrangement = Arrangement.spacedBy(8.dp),
                    verticalAlignment = Alignment.CenterVertically
                ) {
                    OutlinedTextField(
                        value = searchQuery,
                        onValueChange = { searchQuery = it },
                        placeholder = { Text("Cari gerakan, alias, otot...") },
                        leadingIcon = { Icon(Icons.Filled.Search, contentDescription = null) },
                        singleLine = true,
                        modifier = Modifier
                            .weight(1f)
                            .testTag("exercise_search_input")
                    )
                    OutlinedButton(
                        onClick = { showCreateCustomExercise = true },
                        shape = RoundedCornerShape(14.dp),
                        modifier = Modifier
                            .height(54.dp)
                            .testTag("add_custom_exercise_button")
                    ) {
                        Icon(Icons.Filled.Add, contentDescription = "Tambah gerakan kustom")
                    }
                }

                // Muscle filter row
                Row(
                    modifier = Modifier
                        .fillMaxWidth()
                        .horizontalScroll(rememberScrollState()),
                    horizontalArrangement = Arrangement.spacedBy(8.dp)
                ) {
                    FilterChip(
                        selected = selectedMuscle == null,
                        onClick = { selectedMuscle = null },
                        label = { Text("Semua Otot") }
                    )
                    MuscleGroup.entries.forEach { muscle ->
                        FilterChip(
                            selected = selectedMuscle == muscle,
                            onClick = {
                                selectedMuscle = if (selectedMuscle == muscle) null else muscle
                            },
                            label = { Text(muscle.labelId) }
                        )
                    }
                }

                // Equipment filter row
                Row(
                    modifier = Modifier
                        .fillMaxWidth()
                        .horizontalScroll(rememberScrollState()),
                    horizontalArrangement = Arrangement.spacedBy(8.dp)
                ) {
                    FilterChip(
                        selected = selectedEquipment == null,
                        onClick = { selectedEquipment = null },
                        label = { Text("Semua Alat") }
                    )
                    EquipmentType.entries.forEach { eq ->
                        FilterChip(
                            selected = selectedEquipment == eq,
                            onClick = {
                                selectedEquipment = if (selectedEquipment == eq) null else eq
                            },
                            label = { Text(eq.labelId) }
                        )
                    }
                }

                Text(
                    text = "${filteredExercises.size} gerakan ditemukan",
                    style = MaterialTheme.typography.labelMedium,
                    color = MaterialTheme.colorScheme.onSurfaceVariant
                )

                LazyColumn(
                    modifier = Modifier.weight(1f),
                    contentPadding = PaddingValues(bottom = 24.dp),
                    verticalArrangement = Arrangement.spacedBy(10.dp)
                ) {
                    items(filteredExercises, key = { it.id }) { ex ->
                        Surface(
                            color = MaterialTheme.colorScheme.surface,
                            shape = RoundedCornerShape(15.dp),
                            border = BorderStroke(1.dp, MaterialTheme.colorScheme.outline.copy(alpha = 0.6f)),
                            modifier = Modifier
                                .fillMaxWidth()
                                .clickable { inspectedExercise = ex }
                        ) {
                            Column(
                                modifier = Modifier.padding(14.dp),
                                verticalArrangement = Arrangement.spacedBy(6.dp)
                            ) {
                                Row(
                                    modifier = Modifier.fillMaxWidth(),
                                    horizontalArrangement = Arrangement.SpaceBetween,
                                    verticalAlignment = Alignment.CenterVertically
                                ) {
                                    Text(
                                        text = ex.name,
                                        style = MaterialTheme.typography.titleMedium,
                                        modifier = Modifier.weight(1f)
                                    )
                                    if (ex.customCreated) {
                                        AxenTagPill(
                                            text = "KUSTOM",
                                            containerColor = MaterialTheme.colorScheme.primaryContainer,
                                            contentColor = MaterialTheme.colorScheme.primary
                                        )
                                    }
                                }
                                Row(horizontalArrangement = Arrangement.spacedBy(6.dp)) {
                                    AxenTagPill(
                                        text = ex.muscleEnum.labelId,
                                        containerColor = MaterialTheme.colorScheme.primaryContainer,
                                        contentColor = MaterialTheme.colorScheme.primary
                                    )
                                    AxenTagPill(text = ex.equipmentEnum.labelId)
                                    AxenTagPill(text = ex.patternEnum.labelId)
                                }
                            }
                        }
                    }
                }
            }
        }
    }

    // Exercise detail bottom sheet
    inspectedExercise?.let { ex ->
        ModalBottomSheet(onDismissRequest = { inspectedExercise = null }) {
            Column(
                modifier = Modifier
                    .fillMaxWidth()
                    .padding(horizontal = 24.dp, vertical = 12.dp),
                verticalArrangement = Arrangement.spacedBy(12.dp)
            ) {
                Text(ex.name, style = MaterialTheme.typography.headlineSmall)
                if (ex.aliases.isNotEmpty()) {
                    Text(
                        text = "Alias: ${ex.aliases.joinToString(", ")}",
                        style = MaterialTheme.typography.bodySmall,
                        color = MaterialTheme.colorScheme.onSurfaceVariant
                    )
                }
                Row(horizontalArrangement = Arrangement.spacedBy(8.dp)) {
                    AxenTagPill(
                        text = "Otot utama: ${ex.muscleEnum.labelId}",
                        containerColor = MaterialTheme.colorScheme.primaryContainer,
                        contentColor = MaterialTheme.colorScheme.primary
                    )
                    AxenTagPill(text = "Alat: ${ex.equipmentEnum.labelId}")
                    AxenTagPill(text = "Pola: ${ex.patternEnum.labelId}")
                }
                Text(
                    text = "Panduan Gerakan",
                    style = MaterialTheme.typography.titleMedium
                )
                Text(
                    text = ex.description.ifBlank { "Belum ada deskripsi teknik untuk gerakan ini." },
                    style = MaterialTheme.typography.bodyMedium,
                    color = MaterialTheme.colorScheme.onSurface
                )
                Text(
                    text = "Informasi ini bersifat edukatif umum dan bukan pengganti nasihat medis atau evaluasi fisioterapis.",
                    style = MaterialTheme.typography.bodySmall,
                    color = MaterialTheme.colorScheme.onSurfaceVariant
                )
                Spacer(modifier = Modifier.height(16.dp))
            }
        }
    }

    // Custom Exercise Dialog
    if (showCreateCustomExercise) {
        CreateCustomExerciseDialog(
            onDismiss = { showCreateCustomExercise = false },
            onConfirm = { name, muscle, equip, pattern, desc ->
                onAddCustomExercise(name, muscle.name, equip.name, pattern.name, desc)
                showCreateCustomExercise = false
            }
        )
    }

    // Delete template confirmation
    templateToDelete?.let { tpl ->
        AlertDialog(
            onDismissRequest = { templateToDelete = null },
            title = { Text("Hapus rencana latihan?") },
            text = {
                Text("Template \"${tpl.name}\" akan dihapus. Riwayat sesi latihan yang sudah selesai tidak akan terhapus.")
            },
            confirmButton = {
                Button(
                    onClick = {
                        onDeleteTemplate(tpl.id)
                        templateToDelete = null
                    }
                ) {
                    Text("Hapus")
                }
            },
            dismissButton = {
                TextButton(onClick = { templateToDelete = null }) {
                    Text("Batal")
                }
            }
        )
    }
}

@Composable
private fun WeeklyScheduleStrip(templates: List<WorkoutTemplate>) {
    Surface(
        color = MaterialTheme.colorScheme.surface,
        shape = RoundedCornerShape(16.dp),
        border = BorderStroke(1.dp, MaterialTheme.colorScheme.outline.copy(alpha = 0.65f)),
        modifier = Modifier.fillMaxWidth()
    ) {
        Column(
            modifier = Modifier.padding(14.dp),
            verticalArrangement = Arrangement.spacedBy(10.dp)
        ) {
            Text(
                text = "JADWAL MINGGUAN",
                style = MaterialTheme.typography.labelSmall,
                color = MaterialTheme.colorScheme.primary
            )
            Row(
                modifier = Modifier.fillMaxWidth(),
                horizontalArrangement = Arrangement.SpaceBetween
            ) {
                DayCode.entries.forEach { day ->
                    val hasPlan = templates.any { day.code in it.scheduledDays }
                    Column(
                        horizontalAlignment = Alignment.CenterHorizontally,
                        verticalArrangement = Arrangement.spacedBy(4.dp)
                    ) {
                        Surface(
                            color = if (hasPlan) MaterialTheme.colorScheme.primaryContainer else MaterialTheme.colorScheme.surfaceVariant,
                            shape = RoundedCornerShape(10.dp),
                            border = if (hasPlan) BorderStroke(1.dp, MaterialTheme.colorScheme.primary) else null
                        ) {
                            Text(
                                text = day.shortLabel,
                                style = MaterialTheme.typography.labelMedium.copy(fontWeight = FontWeight.SemiBold),
                                color = if (hasPlan) MaterialTheme.colorScheme.primary else MaterialTheme.colorScheme.onSurfaceVariant,
                                modifier = Modifier.padding(horizontal = 9.dp, vertical = 7.dp)
                            )
                        }
                    }
                }
            }
        }
    }
}

@Composable
private fun TemplateCard(
    template: WorkoutTemplate,
    onStart: () -> Unit,
    onEdit: () -> Unit,
    onDelete: () -> Unit
) {
    Surface(
        color = MaterialTheme.colorScheme.surface,
        shape = RoundedCornerShape(18.dp),
        border = BorderStroke(1.dp, MaterialTheme.colorScheme.outline.copy(alpha = 0.65f)),
        modifier = Modifier.fillMaxWidth()
    ) {
        Column(
            modifier = Modifier.padding(16.dp),
            verticalArrangement = Arrangement.spacedBy(10.dp)
        ) {
            Row(
                modifier = Modifier.fillMaxWidth(),
                horizontalArrangement = Arrangement.SpaceBetween,
                verticalAlignment = Alignment.Top
            ) {
                Column(modifier = Modifier.weight(1f)) {
                    Text(template.name, style = MaterialTheme.typography.titleLarge)
                    if (template.description.isNotBlank()) {
                        Text(
                            text = template.description,
                            style = MaterialTheme.typography.bodySmall,
                            color = MaterialTheme.colorScheme.onSurfaceVariant
                        )
                    }
                }
                Row {
                    IconButton(onClick = onEdit) {
                        Icon(Icons.Filled.Edit, contentDescription = "Ubah rencana")
                    }
                    IconButton(onClick = onDelete) {
                        Icon(
                            Icons.Filled.Delete,
                            contentDescription = "Hapus rencana",
                            tint = MaterialTheme.colorScheme.error
                        )
                    }
                }
            }

            if (template.scheduledDays.isNotEmpty()) {
                Row(horizontalArrangement = Arrangement.spacedBy(6.dp)) {
                    template.scheduledDays.forEach { code ->
                        AxenTagPill(
                            text = DayCode.fromRaw(code)?.shortLabel ?: code,
                            containerColor = MaterialTheme.colorScheme.primaryContainer,
                            contentColor = MaterialTheme.colorScheme.primary
                        )
                    }
                }
            }

            if (template.exercises.isNotEmpty()) {
                Column(verticalArrangement = Arrangement.spacedBy(4.dp)) {
                    template.exercises.take(4).forEach { ex ->
                        Text(
                            text = "${ex.exerciseName} — ${ex.targetSets} set × ${ex.targetRepMin}-${ex.targetRepMax} rep",
                            style = MaterialTheme.typography.bodySmall,
                            color = MaterialTheme.colorScheme.onSurfaceVariant
                        )
                    }
                    if (template.exercises.size > 4) {
                        Text(
                            text = "+${template.exercises.size - 4} gerakan lainnya",
                            style = MaterialTheme.typography.labelSmall,
                            color = MaterialTheme.colorScheme.primary
                        )
                    }
                }
            }

            Button(
                onClick = onStart,
                shape = RoundedCornerShape(14.dp),
                modifier = Modifier
                    .fillMaxWidth()
                    .height(48.dp)
            ) {
                Icon(Icons.Filled.PlayArrow, contentDescription = null, modifier = Modifier.size(18.dp))
                Spacer(modifier = Modifier.width(6.dp))
                Text("Mulai Sesi dari Rencana Ini")
            }
        }
    }
}

@Composable
private fun CreateCustomExerciseDialog(
    onDismiss: () -> Unit,
    onConfirm: (String, MuscleGroup, EquipmentType, MovementPattern, String) -> Unit
) {
    var name by remember { mutableStateOf("") }
    var muscle by remember { mutableStateOf(MuscleGroup.CHEST) }
    var equipment by remember { mutableStateOf(EquipmentType.DUMBBELL) }
    var pattern by remember { mutableStateOf(MovementPattern.PUSH) }
    var desc by remember { mutableStateOf("") }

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
                Text("Otot utama", style = MaterialTheme.typography.labelMedium)
                Row(
                    modifier = Modifier.horizontalScroll(rememberScrollState()),
                    horizontalArrangement = Arrangement.spacedBy(6.dp)
                ) {
                    MuscleGroup.entries.forEach { item ->
                        FilterChip(
                            selected = muscle == item,
                            onClick = { muscle = item },
                            label = { Text(item.labelId) }
                        )
                    }
                }
                Text("Peralatan", style = MaterialTheme.typography.labelMedium)
                Row(
                    modifier = Modifier.horizontalScroll(rememberScrollState()),
                    horizontalArrangement = Arrangement.spacedBy(6.dp)
                ) {
                    EquipmentType.entries.forEach { item ->
                        FilterChip(
                            selected = equipment == item,
                            onClick = { equipment = item },
                            label = { Text(item.labelId) }
                        )
                    }
                }
                OutlinedTextField(
                    value = desc,
                    onValueChange = { desc = it.take(400) },
                    label = { Text("Catatan teknik (opsional)") },
                    minLines = 2,
                    maxLines = 3,
                    modifier = Modifier.fillMaxWidth()
                )
            }
        },
        confirmButton = {
            Button(
                onClick = { onConfirm(name, muscle, equipment, pattern, desc) },
                enabled = name.trim().isNotEmpty()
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
