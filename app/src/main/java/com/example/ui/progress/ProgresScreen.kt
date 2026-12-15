package com.example.ui.progress

import androidx.compose.foundation.BorderStroke
import androidx.compose.foundation.Canvas
import androidx.compose.foundation.background
import androidx.compose.foundation.clickable
import androidx.compose.foundation.horizontalScroll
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
import androidx.compose.foundation.lazy.items
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.AutoAwesome
import androidx.compose.material.icons.filled.Delete
import androidx.compose.material.icons.filled.EmojiEvents
import androidx.compose.material.icons.filled.History
import androidx.compose.material.icons.filled.Info
import androidx.compose.material.icons.filled.ShowChart
import androidx.compose.material3.Button
import androidx.compose.material3.CircularProgressIndicator
import androidx.compose.material3.ExperimentalMaterial3Api
import androidx.compose.material3.FilterChip
import androidx.compose.material3.HorizontalDivider
import androidx.compose.material3.Icon
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.ModalBottomSheet
import androidx.compose.material3.OutlinedButton
import androidx.compose.material3.SegmentedButton
import androidx.compose.material3.SegmentedButtonDefaults
import androidx.compose.material3.SingleChoiceSegmentedButtonRow
import androidx.compose.material3.Surface
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableIntStateOf
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.geometry.Offset
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.Path
import androidx.compose.ui.graphics.StrokeCap
import androidx.compose.ui.graphics.drawscope.Stroke
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import com.example.data.model.PersonalRecord
import com.example.data.model.SessionStatus
import com.example.data.model.StrengthMath
import com.example.data.model.WeightUnit
import com.example.data.model.WorkoutSession
import com.example.ui.components.AxenEmptyStateCard
import com.example.ui.components.AxenErrorBanner
import com.example.ui.components.AxenTagPill
import com.example.ui.home.RecentSessionCard
import com.example.ui.theme.JetBrainsMonoFamily
import com.example.viewmodel.AiTextUiState
import java.text.SimpleDateFormat
import java.util.Date
import java.util.Locale

private enum class ChartRange(val label: String, val days: Long?) {
    DAYS_30("30 Hari", 30L),
    DAYS_90("90 Hari", 90L),
    ALL("Semua", null)
}

private data class LiftDataPoint(
    val timestampMs: Long,
    val label: String,
    val bestWeightKg: Double,
    val estimated1RmKg: Double
)

@OptIn(ExperimentalMaterial3Api::class)
@Composable
fun ProgresScreen(
    sessions: List<WorkoutSession>,
    personalRecords: List<PersonalRecord>,
    unit: WeightUnit,
    historySummaryState: AiTextUiState,
    onRequestAiSummary: (String) -> Unit,
    onDeleteSession: (String) -> Unit
) {
    var selectedSegment by remember { mutableIntStateOf(0) }
    var inspectedSession by remember { mutableStateOf<WorkoutSession?>(null) }

    val completedSessions = remember(sessions) {
        sessions.filter { it.statusEnum == SessionStatus.COMPLETED }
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
                text = "AXEN // PROGRES",
                style = MaterialTheme.typography.labelSmall,
                color = MaterialTheme.colorScheme.primary
            )
            SingleChoiceSegmentedButtonRow(modifier = Modifier.fillMaxWidth()) {
                SegmentedButton(
                    selected = selectedSegment == 0,
                    onClick = { selectedSegment = 0 },
                    shape = SegmentedButtonDefaults.itemShape(0, 3),
                    modifier = Modifier.testTag("progres_tab_history")
                ) {
                    Text("Riwayat")
                }
                SegmentedButton(
                    selected = selectedSegment == 1,
                    onClick = { selectedSegment = 1 },
                    shape = SegmentedButtonDefaults.itemShape(1, 3),
                    modifier = Modifier.testTag("progres_tab_records")
                ) {
                    Text("Rekor")
                }
                SegmentedButton(
                    selected = selectedSegment == 2,
                    onClick = { selectedSegment = 2 },
                    shape = SegmentedButtonDefaults.itemShape(2, 3),
                    modifier = Modifier.testTag("progres_tab_chart")
                ) {
                    Text("Grafik")
                }
            }
        }

        when (selectedSegment) {
            0 -> HistorySegment(
                completedSessions = completedSessions,
                unit = unit,
                historySummaryState = historySummaryState,
                onRequestAiSummary = onRequestAiSummary,
                onInspectSession = { inspectedSession = it }
            )
            1 -> PersonalRecordsSegment(
                records = personalRecords,
                unit = unit
            )
            else -> ExerciseChartSegment(
                completedSessions = completedSessions,
                unit = unit
            )
        }
    }

    inspectedSession?.let { session ->
        ModalBottomSheet(onDismissRequest = { inspectedSession = null }) {
            SessionDetailSheetContent(
                session = session,
                unit = unit,
                onDelete = {
                    onDeleteSession(session.id)
                    inspectedSession = null
                }
            )
        }
    }
}

@Composable
private fun HistorySegment(
    completedSessions: List<WorkoutSession>,
    unit: WeightUnit,
    historySummaryState: AiTextUiState,
    onRequestAiSummary: (String) -> Unit,
    onInspectSession: (WorkoutSession) -> Unit
) {
    LazyColumn(
        modifier = Modifier.fillMaxSize(),
        contentPadding = PaddingValues(start = 20.dp, end = 20.dp, bottom = 24.dp),
        verticalArrangement = Arrangement.spacedBy(12.dp)
    ) {
        if (completedSessions.isNotEmpty()) {
            item {
                AiHistorySummaryCard(
                    sessions = completedSessions,
                    unit = unit,
                    state = historySummaryState,
                    onGenerate = {
                        val contextStr = buildString {
                            completedSessions.take(8).forEachIndexed { idx, s ->
                                appendLine("Sesi ${idx + 1}: ${s.title}, durasi ${StrengthMath.formatDuration(s.durationSeconds)}, ${s.completedSetsCount} set, volume ${StrengthMath.formatVolume(s.totalVolumeKg, unit)}")
                                s.exercises.take(5).forEach { ex ->
                                    val done = ex.sets.filter { it.completed }
                                    if (done.isNotEmpty()) {
                                        val top = done.maxByOrNull { it.weightKg * it.reps }!!
                                        appendLine("  - ${ex.exerciseName}: ${done.size} set, terbaik ${StrengthMath.formatWeight(top.weightKg, unit)} x ${top.reps}")
                                    }
                                }
                            }
                        }
                        onRequestAiSummary(contextStr)
                    }
                )
            }
        }

        if (completedSessions.isEmpty()) {
            item {
                AxenEmptyStateCard(
                    icon = Icons.Filled.History,
                    title = "Belum ada riwayat latihan",
                    description = "Selesaikan sesi latihan pertama Anda di tab Mulai untuk melihat catatan lengkap dan tren volume di sini."
                )
            }
        } else {
            items(completedSessions, key = { it.id }) { session ->
                RecentSessionCard(
                    session = session,
                    unit = unit,
                    onClick = { onInspectSession(session) }
                )
            }
        }
    }
}

@Composable
private fun AiHistorySummaryCard(
    sessions: List<WorkoutSession>,
    unit: WeightUnit,
    state: AiTextUiState,
    onGenerate: () -> Unit
) {
    Surface(
        color = MaterialTheme.colorScheme.surface,
        shape = RoundedCornerShape(16.dp),
        border = BorderStroke(1.dp, MaterialTheme.colorScheme.primary.copy(alpha = 0.4f)),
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
                Row(
                    verticalAlignment = Alignment.CenterVertically,
                    horizontalArrangement = Arrangement.spacedBy(8.dp)
                ) {
                    Icon(
                        imageVector = Icons.Filled.AutoAwesome,
                        contentDescription = null,
                        tint = MaterialTheme.colorScheme.primary,
                        modifier = Modifier.size(18.dp)
                    )
                    Text("Ringkasan Progres AI", style = MaterialTheme.typography.titleSmall)
                }
                OutlinedButton(
                    onClick = onGenerate,
                    enabled = state !is AiTextUiState.Loading && state !is AiTextUiState.Streaming,
                    shape = RoundedCornerShape(10.dp),
                    modifier = Modifier.testTag("ai_summarize_history_button")
                ) {
                    Text(if (state is AiTextUiState.Success) "Perbarui" else "Ringkas")
                }
            }

            when (state) {
                AiTextUiState.Idle -> {
                    Text(
                        text = "Dapatkan ringkasan objektif dari ${sessions.take(8).size} sesi terakhir Anda menggunakan Gemini. Fitur ini opsional dan tidak mengubah catatan latihan Anda.",
                        style = MaterialTheme.typography.bodySmall,
                        color = MaterialTheme.colorScheme.onSurfaceVariant
                    )
                }
                AiTextUiState.Loading -> {
                    Row(
                        verticalAlignment = Alignment.CenterVertically,
                        horizontalArrangement = Arrangement.spacedBy(10.dp)
                    ) {
                        CircularProgressIndicator(modifier = Modifier.size(18.dp), strokeWidth = 2.dp)
                        Text("Menyusun ringkasan dari riwayat nyata Anda...", style = MaterialTheme.typography.bodySmall)
                    }
                }
                is AiTextUiState.Streaming -> {
                    Text(state.text, style = MaterialTheme.typography.bodySmall)
                }
                is AiTextUiState.Success -> {
                    Text(state.text, style = MaterialTheme.typography.bodySmall)
                }
                is AiTextUiState.Error -> {
                    AxenErrorBanner(message = state.message)
                }
            }
        }
    }
}

@Composable
private fun PersonalRecordsSegment(
    records: List<PersonalRecord>,
    unit: WeightUnit
) {
    LazyColumn(
        modifier = Modifier.fillMaxSize(),
        contentPadding = PaddingValues(start = 20.dp, end = 20.dp, bottom = 24.dp),
        verticalArrangement = Arrangement.spacedBy(12.dp)
    ) {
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
                        text = "AXEN memisahkan beban terberat, repetisi terbanyak, dan estimasi 1RM (rumus Epley). Estimasi 1RM bukan angkatan terukur dan hasil dapat berbeda antar rumus.",
                        style = MaterialTheme.typography.bodySmall,
                        color = MaterialTheme.colorScheme.onSurfaceVariant
                    )
                }
            }
        }

        if (records.isEmpty()) {
            item {
                AxenEmptyStateCard(
                    icon = Icons.Filled.EmojiEvents,
                    title = "Belum ada rekor pribadi",
                    description = "Rekor pribadi untuk setiap gerakan akan tercatat otomatis setelah Anda menyelesaikan sesi latihan."
                )
            }
        } else {
            items(records, key = { it.id.ifBlank { it.exerciseId } }) { pr ->
                Surface(
                    color = MaterialTheme.colorScheme.surface,
                    shape = RoundedCornerShape(16.dp),
                    border = BorderStroke(1.dp, MaterialTheme.colorScheme.outline.copy(alpha = 0.65f)),
                    modifier = Modifier.fillMaxWidth()
                ) {
                    Column(
                        modifier = Modifier.padding(16.dp),
                        verticalArrangement = Arrangement.spacedBy(10.dp)
                    ) {
                        Text(pr.exerciseName, style = MaterialTheme.typography.titleMedium)
                        Row(
                            modifier = Modifier.fillMaxWidth(),
                            horizontalArrangement = Arrangement.spacedBy(8.dp)
                        ) {
                            PrSubTile(
                                title = "Beban Terberat",
                                value = StrengthMath.formatWeight(pr.heaviestWeightKg, unit),
                                detail = "${pr.heaviestReps} rep",
                                modifier = Modifier.weight(1f)
                            )
                            PrSubTile(
                                title = "Rep Terbanyak",
                                value = "${pr.mostRepsCount} rep",
                                detail = StrengthMath.formatWeight(pr.mostRepsWeightKg, unit),
                                modifier = Modifier.weight(1f)
                            )
                            PrSubTile(
                                title = "Estimasi 1RM",
                                value = StrengthMath.formatWeight(pr.estimatedOneRmKg, unit),
                                detail = "Epley (est.)",
                                highlight = true,
                                modifier = Modifier.weight(1f)
                            )
                        }
                    }
                }
            }
        }
    }
}

@Composable
private fun PrSubTile(
    title: String,
    value: String,
    detail: String,
    modifier: Modifier = Modifier,
    highlight: Boolean = false
) {
    Surface(
        color = if (highlight) MaterialTheme.colorScheme.primaryContainer.copy(alpha = 0.6f)
        else MaterialTheme.colorScheme.surfaceVariant.copy(alpha = 0.5f),
        shape = RoundedCornerShape(12.dp),
        modifier = modifier
    ) {
        Column(
            modifier = Modifier.padding(10.dp),
            verticalArrangement = Arrangement.spacedBy(2.dp)
        ) {
            Text(
                text = title,
                style = MaterialTheme.typography.labelSmall,
                color = MaterialTheme.colorScheme.onSurfaceVariant
            )
            Text(
                text = value,
                style = MaterialTheme.typography.titleSmall.copy(
                    fontFamily = JetBrainsMonoFamily,
                    fontWeight = FontWeight.Bold
                ),
                color = if (highlight) MaterialTheme.colorScheme.primary else MaterialTheme.colorScheme.onSurface
            )
            Text(
                text = detail,
                style = MaterialTheme.typography.labelSmall,
                color = MaterialTheme.colorScheme.onSurfaceVariant
            )
        }
    }
}

@Composable
private fun ExerciseChartSegment(
    completedSessions: List<WorkoutSession>,
    unit: WeightUnit
) {
    val exerciseOptions = remember(completedSessions) {
        val map = linkedMapOf<String, String>()
        completedSessions.forEach { s ->
            s.exercises.forEach { ex ->
                if (ex.sets.any { it.completed }) {
                    map[ex.exerciseId] = ex.exerciseName
                }
            }
        }
        map.entries.toList()
    }

    var selectedExerciseId by remember(exerciseOptions) {
        mutableStateOf(exerciseOptions.firstOrNull()?.key)
    }
    var selectedRange by remember { mutableStateOf(ChartRange.DAYS_90) }
    val shortDateFmt = remember { SimpleDateFormat("dd/MM", Locale("id", "ID")) }

    val points = remember(completedSessions, selectedExerciseId, selectedRange) {
        val targetId = selectedExerciseId ?: return@remember emptyList<LiftDataPoint>()
        val cutoffMs = selectedRange.days?.let { System.currentTimeMillis() - it * 24L * 3600L * 1000L } ?: 0L

        completedSessions
            .mapNotNull { session ->
                val ts = (session.finishedAt ?: session.startedAt ?: session.createdAt)?.toDate()?.time ?: 0L
                if (ts < cutoffMs) return@mapNotNull null
                val ex = session.exercises.firstOrNull { it.exerciseId == targetId } ?: return@mapNotNull null
                val doneSets = ex.sets.filter { it.completed && it.reps > 0L }
                if (doneSets.isEmpty()) return@mapNotNull null
                val maxWeight = doneSets.maxOf { it.weightKg }
                val best1Rm = doneSets.maxOf { StrengthMath.estimateOneRmKg(it.weightKg, it.reps) }
                LiftDataPoint(
                    timestampMs = ts,
                    label = shortDateFmt.format(Date(ts)),
                    bestWeightKg = maxWeight,
                    estimated1RmKg = best1Rm
                )
            }
            .sortedBy { it.timestampMs }
    }

    LazyColumn(
        modifier = Modifier.fillMaxSize(),
        contentPadding = PaddingValues(start = 20.dp, end = 20.dp, bottom = 24.dp),
        verticalArrangement = Arrangement.spacedBy(14.dp)
    ) {
        if (exerciseOptions.isEmpty()) {
            item {
                AxenEmptyStateCard(
                    icon = Icons.Filled.ShowChart,
                    title = "Belum cukup data grafik",
                    description = "Catat minimal dua sesi pada gerakan yang sama untuk memantau tren beban terberat dan estimasi 1RM dari waktu ke waktu."
                )
            }
        } else {
            item {
                Column(verticalArrangement = Arrangement.spacedBy(8.dp)) {
                    Text("Pilih gerakan", style = MaterialTheme.typography.labelMedium, color = MaterialTheme.colorScheme.onSurfaceVariant)
                    Row(
                        modifier = Modifier.horizontalScroll(rememberScrollState()),
                        horizontalArrangement = Arrangement.spacedBy(8.dp)
                    ) {
                        exerciseOptions.forEach { (id, name) ->
                            FilterChip(
                                selected = selectedExerciseId == id,
                                onClick = { selectedExerciseId = id },
                                label = { Text(name) }
                            )
                        }
                    }
                    Row(horizontalArrangement = Arrangement.spacedBy(8.dp)) {
                        ChartRange.entries.forEach { range ->
                            FilterChip(
                                selected = selectedRange == range,
                                onClick = { selectedRange = range },
                                label = { Text(range.label) }
                            )
                        }
                    }
                }
            }

            if (points.size < 2) {
                item {
                    AxenEmptyStateCard(
                        icon = Icons.Filled.ShowChart,
                        title = "Butuh minimal 2 sesi untuk grafik tren",
                        description = "Saat ini baru ada ${points.size} catatan untuk gerakan ini pada rentang waktu dipilih. Selesaikan satu sesi lagi untuk melihat garis progres."
                    )
                }
            } else {
                item {
                    val primaryColor = MaterialTheme.colorScheme.primary
                    val secondaryColor = MaterialTheme.colorScheme.secondary
                    val gridColor = MaterialTheme.colorScheme.outline.copy(alpha = 0.4f)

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
                            Row(
                                modifier = Modifier.fillMaxWidth(),
                                horizontalArrangement = Arrangement.SpaceBetween,
                                verticalAlignment = Alignment.CenterVertically
                            ) {
                                Text("Tren Beban & Estimasi 1RM", style = MaterialTheme.typography.titleMedium)
                                AxenTagPill(text = unit.symbol.uppercase())
                            }

                            Row(horizontalArrangement = Arrangement.spacedBy(12.dp)) {
                                LegendDot(color = primaryColor, label = "Beban Terberat")
                                LegendDot(color = secondaryColor, label = "Estimasi 1RM (Epley)")
                            }

                            Box(
                                modifier = Modifier
                                    .fillMaxWidth()
                                    .height(200.dp)
                            ) {
                                Canvas(modifier = Modifier.fillMaxSize()) {
                                    val w = size.width
                                    val h = size.height
                                    val padH = 20f
                                    val padV = 18f
                                    val chartW = (w - padH * 2).coerceAtLeast(1f)
                                    val chartH = (h - padV * 2).coerceAtLeast(1f)

                                    val maxVal = points.maxOf { maxOf(it.bestWeightKg, it.estimated1RmKg) }.coerceAtLeast(1.0)
                                    val minVal = (points.minOf { minOf(it.bestWeightKg, it.estimated1RmKg) } * 0.85).coerceAtLeast(0.0)
                                    val span = (maxVal - minVal).coerceAtLeast(1.0)

                                    // Horizontal reference grid lines
                                    for (g in 0..3) {
                                        val y = padV + chartH * (g / 3f)
                                        drawLine(
                                            color = gridColor,
                                            start = Offset(padH, y),
                                            end = Offset(w - padH, y),
                                            strokeWidth = 1.5f
                                        )
                                    }

                                    fun mapY(v: Double): Float {
                                        val norm = ((v - minVal) / span).toFloat().coerceIn(0f, 1f)
                                        return padV + chartH * (1f - norm)
                                    }

                                    val stepX = if (points.size > 1) chartW / (points.size - 1) else 0f

                                    // Draw Estimated 1RM Path
                                    val estPath = Path()
                                    points.forEachIndexed { idx, pt ->
                                        val x = padH + stepX * idx
                                        val y = mapY(pt.estimated1RmKg)
                                        if (idx == 0) estPath.moveTo(x, y) else estPath.lineTo(x, y)
                                    }
                                    drawPath(
                                        path = estPath,
                                        color = secondaryColor,
                                        style = Stroke(width = 4f, cap = StrokeCap.Round)
                                    )

                                    // Draw Heaviest Weight Path
                                    val weightPath = Path()
                                    points.forEachIndexed { idx, pt ->
                                        val x = padH + stepX * idx
                                        val y = mapY(pt.bestWeightKg)
                                        if (idx == 0) weightPath.moveTo(x, y) else weightPath.lineTo(x, y)
                                    }
                                    drawPath(
                                        path = weightPath,
                                        color = primaryColor,
                                        style = Stroke(width = 5f, cap = StrokeCap.Round)
                                    )

                                    // Draw data points
                                    points.forEachIndexed { idx, pt ->
                                        val x = padH + stepX * idx
                                        drawCircle(
                                            color = secondaryColor,
                                            radius = 6f,
                                            center = Offset(x, mapY(pt.estimated1RmKg))
                                        )
                                        drawCircle(
                                            color = primaryColor,
                                            radius = 7f,
                                            center = Offset(x, mapY(pt.bestWeightKg))
                                        )
                                    }
                                }
                            }

                            Row(
                                modifier = Modifier.fillMaxWidth(),
                                horizontalArrangement = Arrangement.SpaceBetween
                            ) {
                                Text(points.first().label, style = MaterialTheme.typography.labelSmall, color = MaterialTheme.colorScheme.onSurfaceVariant)
                                Text(points.last().label, style = MaterialTheme.typography.labelSmall, color = MaterialTheme.colorScheme.onSurfaceVariant)
                            }
                        }
                    }
                }

                // Tabular breakdown below chart
                items(points.reversed()) { pt ->
                    Surface(
                        color = MaterialTheme.colorScheme.surface,
                        shape = RoundedCornerShape(12.dp),
                        modifier = Modifier.fillMaxWidth()
                    ) {
                        Row(
                            modifier = Modifier
                                .fillMaxWidth()
                                .padding(horizontal = 14.dp, vertical = 10.dp),
                            horizontalArrangement = Arrangement.SpaceBetween,
                            verticalAlignment = Alignment.CenterVertically
                        ) {
                            Text(pt.label, style = MaterialTheme.typography.labelMedium)
                            Text(
                                text = "Beban: ${StrengthMath.formatWeight(pt.bestWeightKg, unit)}",
                                style = MaterialTheme.typography.bodySmall.copy(fontFamily = JetBrainsMonoFamily),
                                color = MaterialTheme.colorScheme.primary
                            )
                            Text(
                                text = "Est. 1RM: ${StrengthMath.formatWeight(pt.estimated1RmKg, unit)}",
                                style = MaterialTheme.typography.bodySmall.copy(fontFamily = JetBrainsMonoFamily),
                                color = MaterialTheme.colorScheme.secondary
                            )
                        }
                    }
                }
            }
        }
    }
}

@Composable
private fun LegendDot(color: Color, label: String) {
    Row(
        verticalAlignment = Alignment.CenterVertically,
        horizontalArrangement = Arrangement.spacedBy(6.dp)
    ) {
        Surface(
            color = color,
            shape = RoundedCornerShape(50),
            modifier = Modifier.size(10.dp)
        ) {}
        Text(label, style = MaterialTheme.typography.labelSmall, color = MaterialTheme.colorScheme.onSurfaceVariant)
    }
}

@Composable
private fun SessionDetailSheetContent(
    session: WorkoutSession,
    unit: WeightUnit,
    onDelete: () -> Unit
) {
    val dateFmt = remember { SimpleDateFormat("EEEE, dd MMM yyyy • HH:mm", Locale("id", "ID")) }
    val dateLabel = remember(session) {
        val d = (session.finishedAt ?: session.startedAt ?: session.createdAt)?.toDate() ?: Date()
        dateFmt.format(d)
    }

    LazyColumn(
        modifier = Modifier
            .fillMaxWidth()
            .padding(horizontal = 24.dp),
        contentPadding = PaddingValues(bottom = 28.dp),
        verticalArrangement = Arrangement.spacedBy(12.dp)
    ) {
        item {
            Text(session.title, style = MaterialTheme.typography.headlineSmall)
            Text(dateLabel, style = MaterialTheme.typography.bodySmall, color = MaterialTheme.colorScheme.onSurfaceVariant)
            Spacer(modifier = Modifier.height(8.dp))
            Row(horizontalArrangement = Arrangement.spacedBy(8.dp)) {
                AxenTagPill(text = "Durasi: ${StrengthMath.formatDuration(session.durationSeconds)}")
                AxenTagPill(text = "${session.completedSetsCount} set")
                AxenTagPill(
                    text = StrengthMath.formatVolume(session.totalVolumeKg, unit),
                    containerColor = MaterialTheme.colorScheme.primaryContainer,
                    contentColor = MaterialTheme.colorScheme.primary
                )
            }
        }

        if (session.notes.isNotBlank()) {
            item {
                Surface(
                    color = MaterialTheme.colorScheme.surfaceVariant,
                    shape = RoundedCornerShape(12.dp),
                    modifier = Modifier.fillMaxWidth()
                ) {
                    Text(
                        text = "Catatan: ${session.notes}",
                        style = MaterialTheme.typography.bodySmall,
                        modifier = Modifier.padding(12.dp)
                    )
                }
            }
        }

        items(session.exercises) { ex ->
            Column(verticalArrangement = Arrangement.spacedBy(4.dp)) {
                Text(ex.exerciseName, style = MaterialTheme.typography.titleMedium)
                ex.sets.forEach { set ->
                    val statusTag = if (set.completed) "Selesai" else "Belum"
                    Text(
                        text = "Set ${set.setNumber}: ${StrengthMath.formatWeight(set.weightKg, unit)} × ${set.reps} rep ($statusTag)",
                        style = MaterialTheme.typography.bodySmall.copy(fontFamily = JetBrainsMonoFamily),
                        color = if (set.completed) MaterialTheme.colorScheme.onSurface else MaterialTheme.colorScheme.onSurfaceVariant
                    )
                }
                HorizontalDivider(modifier = Modifier.padding(top = 8.dp))
            }
        }

        item {
            OutlinedButton(
                onClick = onDelete,
                shape = RoundedCornerShape(12.dp),
                modifier = Modifier.fillMaxWidth()
            ) {
                Icon(Icons.Filled.Delete, contentDescription = null, tint = MaterialTheme.colorScheme.error)
                Spacer(modifier = Modifier.width(8.dp))
                Text("Hapus Riwayat Sesi", color = MaterialTheme.colorScheme.error)
            }
        }
    }
}
