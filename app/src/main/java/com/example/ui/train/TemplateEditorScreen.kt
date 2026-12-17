package com.example.ui.train

import androidx.activity.compose.BackHandler
import androidx.compose.foundation.BorderStroke
import androidx.compose.foundation.background
import androidx.compose.foundation.clickable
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
import androidx.compose.foundation.layout.navigationBarsPadding
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.statusBarsPadding
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.items
import androidx.compose.foundation.lazy.itemsIndexed
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.automirrored.filled.ArrowBack
import androidx.compose.material.icons.filled.Add
import androidx.compose.material.icons.filled.ArrowDownward
import androidx.compose.material.icons.filled.ArrowUpward
import androidx.compose.material.icons.filled.Delete
import androidx.compose.material.icons.filled.Search
import androidx.compose.material3.AlertDialog
import androidx.compose.material3.Button
import androidx.compose.material3.ButtonDefaults
import androidx.compose.material3.ExperimentalMaterial3Api
import androidx.compose.material3.FilterChip
import androidx.compose.material3.FilterChipDefaults
import androidx.compose.material3.Icon
import androidx.compose.material3.IconButton
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.OutlinedButton
import androidx.compose.material3.OutlinedTextField
import androidx.compose.material3.Surface
import androidx.compose.material3.Text
import androidx.compose.material3.TextButton
import androidx.compose.material3.TopAppBar
import androidx.compose.material3.TopAppBarDefaults
import androidx.compose.material3.minimumInteractiveComponentSize
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.unit.dp
import com.example.data.model.DayCode
import com.example.data.model.ExerciseDefinition
import com.example.data.model.TemplateExercise
import com.example.data.model.WorkoutTemplate
import com.example.ui.components.AxenAssets
import com.example.ui.components.AxenPhoto
import com.example.ui.components.AxenTagPill
import com.example.ui.theme.AxenOnVolt
import com.example.ui.theme.AxenVolt
import com.example.ui.theme.JetBrainsMonoFamily

@OptIn(ExperimentalMaterial3Api::class, ExperimentalLayoutApi::class)
@Composable
fun TemplateEditorScreen(
    existingTemplate: WorkoutTemplate?,
    allExercises: List<ExerciseDefinition>,
    isSaving: Boolean,
    onNavigateBack: () -> Unit,
    onSave: (
        existingId: String?,
        name: String,
        description: String,
        scheduledDays: List<String>,
        exercises: List<TemplateExercise>
    ) -> Unit
) {
    BackHandler(onBack = onNavigateBack)

    var name by remember(existingTemplate?.id) { mutableStateOf(existingTemplate?.name ?: "") }
    var description by remember(existingTemplate?.id) { mutableStateOf(existingTemplate?.description ?: "") }
    var scheduledDays by remember(existingTemplate?.id) {
        mutableStateOf(existingTemplate?.scheduledDays ?: emptyList())
    }
    var selectedExercises by remember(existingTemplate?.id) {
        mutableStateOf(existingTemplate?.exercises ?: emptyList())
    }
    var showExercisePicker by remember { mutableStateOf(false) }

    val chipColors = FilterChipDefaults.filterChipColors(
        selectedContainerColor = AxenVolt,
        selectedLabelColor = AxenOnVolt
    )

    Column(
        modifier = Modifier
            .fillMaxSize()
            .background(MaterialTheme.colorScheme.background)
            .statusBarsPadding()
            .navigationBarsPadding()
    ) {
        TopAppBar(
            title = {
                Text(
                    if (existingTemplate == null) "Buat Rencana Latihan" else "Ubah Rencana Latihan",
                    style = MaterialTheme.typography.titleLarge,
                    fontWeight = FontWeight.Bold
                )
            },
            navigationIcon = {
                IconButton(onClick = onNavigateBack) {
                    Icon(Icons.AutoMirrored.Filled.ArrowBack, contentDescription = "Kembali")
                }
            },
            actions = {
                Button(
                    onClick = {
                        onSave(
                            existingTemplate?.id,
                            name,
                            description,
                            scheduledDays,
                            selectedExercises
                        )
                    },
                    enabled = !isSaving && name.trim().isNotEmpty(),
                    shape = RoundedCornerShape(999.dp),
                    colors = ButtonDefaults.buttonColors(
                        containerColor = AxenVolt,
                        contentColor = AxenOnVolt
                    ),
                    contentPadding = PaddingValues(horizontal = 16.dp, vertical = 6.dp),
                    modifier = Modifier
                        .padding(end = 12.dp)
                        .testTag("save_template_button")
                ) {
                    Text("Simpan", fontWeight = FontWeight.Bold)
                }
            },
            colors = TopAppBarDefaults.topAppBarColors(
                containerColor = MaterialTheme.colorScheme.background
            )
        )

        LazyColumn(
            modifier = Modifier.weight(1f),
            contentPadding = PaddingValues(horizontal = 20.dp, vertical = 12.dp),
            verticalArrangement = Arrangement.spacedBy(14.dp)
        ) {
            item {
                OutlinedTextField(
                    value = name,
                    onValueChange = { name = it.take(80) },
                    label = { Text("Nama rencana") },
                    placeholder = { Text("Contoh: Upper Body A") },
                    singleLine = true,
                    shape = RoundedCornerShape(16.dp),
                    modifier = Modifier
                        .fillMaxWidth()
                        .testTag("template_name_input")
                )
            }

            item {
                OutlinedTextField(
                    value = description,
                    onValueChange = { description = it.take(300) },
                    label = { Text("Catatan fokus (opsional)") },
                    placeholder = { Text("Contoh: Fokus kekuatan tekan & tarik punggung") },
                    minLines = 2,
                    maxLines = 3,
                    shape = RoundedCornerShape(16.dp),
                    modifier = Modifier.fillMaxWidth()
                )
            }

            item {
                Column(verticalArrangement = Arrangement.spacedBy(8.dp)) {
                    Text(
                        text = "Jadwal hari (opsional)",
                        style = MaterialTheme.typography.titleMedium,
                        fontWeight = FontWeight.SemiBold
                    )
                    FlowRow(
                        horizontalArrangement = Arrangement.spacedBy(8.dp),
                        verticalArrangement = Arrangement.spacedBy(8.dp)
                    ) {
                        DayCode.entries.forEach { day ->
                            val active = day.code in scheduledDays
                            FilterChip(
                                selected = active,
                                onClick = {
                                    scheduledDays = if (active) {
                                        scheduledDays - day.code
                                    } else {
                                        scheduledDays + day.code
                                    }
                                },
                                colors = chipColors,
                                shape = RoundedCornerShape(999.dp),
                                label = { Text(day.shortLabel) }
                            )
                        }
                    }
                }
            }

            item {
                Row(
                    modifier = Modifier.fillMaxWidth(),
                    horizontalArrangement = Arrangement.SpaceBetween,
                    verticalAlignment = Alignment.CenterVertically
                ) {
                    Text(
                        text = "Daftar Gerakan (${selectedExercises.size})",
                        style = MaterialTheme.typography.titleMedium,
                        fontWeight = FontWeight.SemiBold
                    )
                    OutlinedButton(
                        onClick = { showExercisePicker = true },
                        shape = RoundedCornerShape(999.dp),
                        modifier = Modifier.testTag("template_add_exercise_button")
                    ) {
                        Icon(Icons.Filled.Add, contentDescription = null, modifier = Modifier.size(18.dp))
                        Spacer(modifier = Modifier.width(6.dp))
                        Text("Tambah Gerakan")
                    }
                }
            }

            itemsIndexed(selectedExercises, key = { idx, item -> "${item.exerciseId}_$idx" }) { index, ex ->
                Surface(
                    color = MaterialTheme.colorScheme.surface,
                    shape = RoundedCornerShape(22.dp),
                    border = BorderStroke(1.dp, MaterialTheme.colorScheme.outline.copy(alpha = 0.55f)),
                    modifier = Modifier.fillMaxWidth()
                ) {
                    Column(
                        modifier = Modifier.padding(14.dp),
                        verticalArrangement = Arrangement.spacedBy(12.dp)
                    ) {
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
                            Text(
                                text = ex.exerciseName,
                                style = MaterialTheme.typography.titleMedium,
                                fontWeight = FontWeight.SemiBold,
                                maxLines = 2,
                                overflow = TextOverflow.Ellipsis,
                                modifier = Modifier.weight(1f)
                            )
                            Row {
                                IconButton(
                                    onClick = {
                                        if (index > 0) {
                                            val mutable = selectedExercises.toMutableList()
                                            val moved = mutable.removeAt(index)
                                            mutable.add(index - 1, moved)
                                            selectedExercises = mutable
                                        }
                                    },
                                    enabled = index > 0
                                ) {
                                    Icon(Icons.Filled.ArrowUpward, contentDescription = "Naikkan urutan")
                                }
                                IconButton(
                                    onClick = {
                                        if (index < selectedExercises.lastIndex) {
                                            val mutable = selectedExercises.toMutableList()
                                            val moved = mutable.removeAt(index)
                                            mutable.add(index + 1, moved)
                                            selectedExercises = mutable
                                        }
                                    },
                                    enabled = index < selectedExercises.lastIndex
                                ) {
                                    Icon(Icons.Filled.ArrowDownward, contentDescription = "Turunkan urutan")
                                }
                                IconButton(
                                    onClick = {
                                        selectedExercises = selectedExercises.filterIndexed { i, _ -> i != index }
                                    }
                                ) {
                                    Icon(
                                        Icons.Filled.Delete,
                                        contentDescription = "Hapus gerakan",
                                        tint = MaterialTheme.colorScheme.error
                                    )
                                }
                            }
                        }

                        // Target sets, reps, rest controls
                        Row(
                            modifier = Modifier.fillMaxWidth(),
                            horizontalArrangement = Arrangement.spacedBy(8.dp)
                        ) {
                            CompactStepper(
                                label = "Set",
                                valueText = "${ex.targetSets}",
                                onMinus = {
                                    selectedExercises = selectedExercises.mapIndexed { i, item ->
                                        if (i == index) item.copy(targetSets = (item.targetSets - 1).coerceAtLeast(1L))
                                        else item
                                    }
                                },
                                onPlus = {
                                    selectedExercises = selectedExercises.mapIndexed { i, item ->
                                        if (i == index) item.copy(targetSets = (item.targetSets + 1).coerceAtMost(10L))
                                        else item
                                    }
                                },
                                modifier = Modifier.weight(1f)
                            )
                            CompactStepper(
                                label = "Rep Target",
                                valueText = "${ex.targetRepMin}-${ex.targetRepMax}",
                                onMinus = {
                                    selectedExercises = selectedExercises.mapIndexed { i, item ->
                                        if (i == index) {
                                            val newMin = (item.targetRepMin - 1).coerceAtLeast(1L)
                                            item.copy(targetRepMin = newMin, targetRepMax = (newMin + 2).coerceAtLeast(newMin))
                                        } else item
                                    }
                                },
                                onPlus = {
                                    selectedExercises = selectedExercises.mapIndexed { i, item ->
                                        if (i == index) {
                                            val newMin = (item.targetRepMin + 1).coerceAtMost(25L)
                                            item.copy(targetRepMin = newMin, targetRepMax = (newMin + 2).coerceAtMost(30L))
                                        } else item
                                    }
                                },
                                modifier = Modifier.weight(1.2f)
                            )
                            CompactStepper(
                                label = "Istirahat",
                                valueText = "${ex.restSeconds}d",
                                onMinus = {
                                    selectedExercises = selectedExercises.mapIndexed { i, item ->
                                        if (i == index) item.copy(restSeconds = (item.restSeconds - 15).coerceAtLeast(30L))
                                        else item
                                    }
                                },
                                onPlus = {
                                    selectedExercises = selectedExercises.mapIndexed { i, item ->
                                        if (i == index) item.copy(restSeconds = (item.restSeconds + 15).coerceAtMost(300L))
                                        else item
                                    }
                                },
                                modifier = Modifier.weight(1.1f)
                            )
                        }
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
                selectedExercises = selectedExercises + TemplateExercise(
                    exerciseId = ex.id,
                    exerciseName = ex.name,
                    muscleGroup = ex.primaryMuscle,
                    equipment = ex.equipment,
                    targetSets = 3L,
                    targetRepMin = 8L,
                    targetRepMax = 10L,
                    restSeconds = 90L,
                    notes = ""
                )
                showExercisePicker = false
            }
        )
    }
}

@Composable
private fun CompactStepper(
    label: String,
    valueText: String,
    onMinus: () -> Unit,
    onPlus: () -> Unit,
    modifier: Modifier = Modifier
) {
    Surface(
        color = MaterialTheme.colorScheme.surfaceVariant,
        shape = RoundedCornerShape(14.dp),
        modifier = modifier
    ) {
        Column(
            modifier = Modifier.padding(horizontal = 6.dp, vertical = 8.dp),
            horizontalAlignment = Alignment.CenterHorizontally,
            verticalArrangement = Arrangement.spacedBy(2.dp)
        ) {
            Text(
                text = label,
                style = MaterialTheme.typography.labelSmall,
                color = MaterialTheme.colorScheme.onSurfaceVariant
            )
            Row(
                verticalAlignment = Alignment.CenterVertically,
                horizontalArrangement = Arrangement.SpaceBetween,
                modifier = Modifier.fillMaxWidth()
            ) {
                Box(
                    contentAlignment = Alignment.Center,
                    modifier = Modifier
                        .minimumInteractiveComponentSize()
                        .clip(RoundedCornerShape(8.dp))
                        .clickable(onClick = onMinus)
                        .padding(horizontal = 6.dp, vertical = 4.dp)
                ) {
                    Text("-", style = MaterialTheme.typography.titleMedium, fontWeight = FontWeight.Bold)
                }
                Text(
                    text = valueText,
                    style = MaterialTheme.typography.labelMedium.copy(fontFamily = JetBrainsMonoFamily),
                    fontWeight = FontWeight.Bold
                )
                Box(
                    contentAlignment = Alignment.Center,
                    modifier = Modifier
                        .minimumInteractiveComponentSize()
                        .clip(RoundedCornerShape(8.dp))
                        .clickable(onClick = onPlus)
                        .padding(horizontal = 6.dp, vertical = 4.dp)
                ) {
                    Text("+", style = MaterialTheme.typography.titleMedium, fontWeight = FontWeight.Bold)
                }
            }
        }
    }
}

@Composable
fun ExercisePickerDialog(
    exercises: List<ExerciseDefinition>,
    onDismiss: () -> Unit,
    onSelect: (ExerciseDefinition) -> Unit
) {
    var query by remember { mutableStateOf("") }
    val filtered = remember(exercises, query) {
        val q = query.trim().lowercase()
        if (q.isEmpty()) exercises
        else exercises.filter { ex ->
            ex.name.lowercase().contains(q) ||
                ex.aliases.any { it.lowercase().contains(q) } ||
                ex.muscleEnum.labelId.lowercase().contains(q)
        }
    }

    AlertDialog(
        onDismissRequest = onDismiss,
        shape = RoundedCornerShape(26.dp),
        title = {
            Text(
                text = "Pilih Gerakan",
                style = MaterialTheme.typography.titleLarge,
                fontWeight = FontWeight.Bold
            )
        },
        text = {
            Column(
                modifier = Modifier
                    .fillMaxWidth()
                    .height(440.dp),
                verticalArrangement = Arrangement.spacedBy(10.dp)
            ) {
                OutlinedTextField(
                    value = query,
                    onValueChange = { query = it },
                    placeholder = { Text("Cari nama gerakan...") },
                    leadingIcon = { Icon(Icons.Filled.Search, contentDescription = null) },
                    singleLine = true,
                    shape = RoundedCornerShape(14.dp),
                    modifier = Modifier.fillMaxWidth()
                )
                LazyColumn(
                    verticalArrangement = Arrangement.spacedBy(8.dp),
                    modifier = Modifier.weight(1f)
                ) {
                    items(filtered, key = { it.id }) { ex ->
                        Surface(
                            color = MaterialTheme.colorScheme.surfaceVariant,
                            shape = RoundedCornerShape(16.dp),
                            modifier = Modifier
                                .fillMaxWidth()
                                .clip(RoundedCornerShape(16.dp))
                                .clickable { onSelect(ex) }
                        ) {
                            Row(
                                modifier = Modifier.padding(10.dp),
                                verticalAlignment = Alignment.CenterVertically,
                                horizontalArrangement = Arrangement.spacedBy(12.dp)
                            ) {
                                AxenPhoto(
                                    resId = AxenAssets.exerciseImage(ex.id, ex.primaryMuscle),
                                    contentDescription = ex.name,
                                    modifier = Modifier
                                        .size(52.dp)
                                        .clip(RoundedCornerShape(12.dp))
                                )
                                Column(
                                    modifier = Modifier.weight(1f),
                                    verticalArrangement = Arrangement.spacedBy(4.dp)
                                ) {
                                    Text(
                                        text = ex.name,
                                        style = MaterialTheme.typography.titleSmall,
                                        fontWeight = FontWeight.SemiBold,
                                        maxLines = 1,
                                        overflow = TextOverflow.Ellipsis
                                    )
                                    Row(horizontalArrangement = Arrangement.spacedBy(6.dp)) {
                                        AxenTagPill(text = ex.muscleEnum.labelId)
                                        AxenTagPill(text = ex.equipmentEnum.labelId)
                                    }
                                }
                            }
                        }
                    }
                }
            }
        },
        confirmButton = {},
        dismissButton = {
            TextButton(onClick = onDismiss) {
                Text("Tutup")
            }
        }
    )
}
