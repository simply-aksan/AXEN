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
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.automirrored.filled.KeyboardArrowRight
import androidx.compose.material.icons.filled.AutoAwesome
import androidx.compose.material.icons.filled.Delete
import androidx.compose.material.icons.filled.EmojiEvents
import androidx.compose.material.icons.filled.History
import androidx.compose.material.icons.filled.Info
import androidx.compose.material.icons.filled.ShowChart
import androidx.compose.material3.Button
import androidx.compose.material3.ButtonDefaults
import androidx.compose.material3.CircularProgressIndicator
import androidx.compose.material3.ExperimentalMaterial3Api
import androidx.compose.material3.FilterChip
import androidx.compose.material3.FilterChipDefaults
import androidx.compose.material3.HorizontalDivider
import androidx.compose.material3.Icon
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.ModalBottomSheet
import androidx.compose.material3.OutlinedButton
import androidx.compose.material3.Surface
import androidx.compose.material3.Text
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
import androidx.compose.ui.geometry.CornerRadius
import androidx.compose.ui.geometry.Offset
import androidx.compose.ui.geometry.RoundRect
import androidx.compose.ui.geometry.Size
import androidx.compose.ui.graphics.Brush
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.Path
import androidx.compose.ui.graphics.StrokeCap
import androidx.compose.ui.graphics.drawscope.Stroke
import androidx.compose.ui.graphics.drawscope.clipPath
import androidx.compose.ui.graphics.luminance
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.unit.dp
import com.example.data.model.DayCode
import com.example.data.model.PersonalRecord
import com.example.data.model.SessionStatus
import com.example.data.model.StrengthMath
import com.example.data.model.WeightUnit
import com.example.data.model.WorkoutSession
import com.example.ui.components.AxenAssets
import com.example.ui.components.AxenEmptyStateCard
import com.example.ui.components.AxenErrorBanner
import com.example.ui.components.AxenPhoto
import com.example.ui.components.AxenTagPill
import com.example.ui.components.VoltArrowCircleBadge
import com.example.ui.home.RecentSessionCard
import com.example.ui.theme.AxenCoralProgress
import com.example.ui.theme.AxenInkWhite
import com.example.ui.theme.AxenObsidian
import com.example.ui.theme.AxenOnVolt
import com.example.ui.theme.AxenVolt
import com.example.ui.theme.AxenVoltBright
import com.example.ui.theme.AxenVoltCream
import com.example.ui.theme.JetBrainsMonoFamily
import com.example.viewmodel.AiTextUiState
import java.text.SimpleDateFormat
import java.util.Calendar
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

private data class WeeklyBarStat(
    val dayLabel: String,
    val volumeKg: Double,
    val sets: Int,
    val isToday: Boolean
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
        // Reference 2 Clean Editorial Header + Volt-Lime Pill Switcher
        Column(
            modifier = Modifier
                .fillMaxWidth()
                .padding(horizontal = 20.dp, vertical = 14.dp),
            verticalArrangement = Arrangement.spacedBy(14.dp)
        ) {
            Row(
                modifier = Modifier.fillMaxWidth(),
                verticalAlignment = Alignment.CenterVertically,
                horizontalArrangement = Arrangement.SpaceBetween
            ) {
                Column {
                    Text(
                        text = "STATISTIK",
                        style = MaterialTheme.typography.labelSmall,
                        color = MaterialTheme.colorScheme.onSurfaceVariant
                    )
                    Text(
                        text = "Progres Anda",
                        style = MaterialTheme.typography.headlineMedium,
                        fontWeight = FontWeight.Bold,
                        color = MaterialTheme.colorScheme.onBackground
                    )
                }
                Surface(
                    shape = CircleShape,
                    border = BorderStroke(2.dp, AxenVolt),
                    modifier = Modifier.size(44.dp)
                ) {
                    AxenPhoto(
                        resId = AxenAssets.profileAvatar,
                        contentDescription = "Foto profil atlet",
                        modifier = Modifier.fillMaxSize()
                    )
                }
            }

            // Reference 2 Rounded Pill Segmented Switcher
            Surface(
                color = MaterialTheme.colorScheme.surface,
                shape = RoundedCornerShape(999.dp),
                border = BorderStroke(1.dp, MaterialTheme.colorScheme.outline.copy(alpha = 0.55f)),
                modifier = Modifier.fillMaxWidth()
            ) {
                Row(
                    modifier = Modifier
                        .fillMaxWidth()
                        .padding(4.dp),
                    horizontalArrangement = Arrangement.spacedBy(4.dp)
                ) {
                    val tabs = listOf(
                        Triple(0, "Ringkasan", "progres_tab_history"),
                        Triple(1, "Rekor", "progres_tab_records"),
                        Triple(2, "Grafik", "progres_tab_chart")
                    )
                    tabs.forEach { (idx, label, tag) ->
                        val active = selectedSegment == idx
                        Surface(
                            color = if (active) AxenVolt else Color.Transparent,
                            shape = RoundedCornerShape(999.dp),
                            modifier = Modifier
                                .weight(1f)
                                .height(48.dp)
                                .clip(RoundedCornerShape(999.dp))
                                .clickable { selectedSegment = idx }
                                .testTag(tag)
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

        when (selectedSegment) {
            0 -> HistorySegment(
                completedSessions = completedSessions,
                unit = unit,
                historySummaryState = historySummaryState,
                onRequestAiSummary = onRequestAiSummary,
                onInspectSession = { inspectedSession = it },
                onOpenChartTab = { selectedSegment = 2 }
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
    onInspectSession: (WorkoutSession) -> Unit,
    onOpenChartTab: () -> Unit
) {
    val weeklyStats = remember(completedSessions) { buildCurrentWeekStats(completedSessions) }
    val weeklyVolumeKg = remember(weeklyStats) { weeklyStats.sumOf { it.volumeKg } }
    val weeklySetsCount = remember(weeklyStats) { weeklyStats.sumOf { it.sets } }
    val totalAllVolumeKg = remember(completedSessions) { completedSessions.sumOf { it.totalVolumeKg } }
    val totalDurationSec = remember(completedSessions) { completedSessions.sumOf { it.durationSeconds } }

    LazyColumn(
        modifier = Modifier.fillMaxSize(),
        contentPadding = PaddingValues(start = 20.dp, end = 20.dp, bottom = 28.dp),
        verticalArrangement = Arrangement.spacedBy(16.dp)
    ) {
        // Reference 2 Signature Giant Volt-Lime Weekly Statistics Card with Hatched Bars & Pitch-Black Peak Bar
        item {
            VoltWeeklyStatisticsCard(
                weeklyStats = weeklyStats,
                weeklyVolumeText = StrengthMath.formatVolume(weeklyVolumeKg, unit),
                weeklySetsCount = weeklySetsCount,
                onOpenChartTab = onOpenChartTab
            )
        }

        // Reference 2 Two-Column Metric Tiles with Circular Dark Arrow Badges
        item {
            Row(
                modifier = Modifier.fillMaxWidth(),
                horizontalArrangement = Arrangement.spacedBy(12.dp)
            ) {
                EditorialStatCard(
                    title = "Total Sesi",
                    value = "${completedSessions.size}",
                    subtitle = StrengthMath.formatDuration(totalDurationSec) + " total",
                    tinted = true,
                    onClick = onOpenChartTab,
                    modifier = Modifier.weight(1f)
                )
                EditorialStatCard(
                    title = "Akumulasi Volume",
                    value = StrengthMath.formatVolume(totalAllVolumeKg, unit),
                    subtitle = "${completedSessions.sumOf { it.completedSetsCount }} set selesai",
                    tinted = false,
                    onClick = onOpenChartTab,
                    modifier = Modifier.weight(1f)
                )
            }
        }

        // Photographic AI Summary Card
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

        item {
            Text(
                text = "Riwayat Sesi",
                style = MaterialTheme.typography.titleMedium,
                fontWeight = FontWeight.SemiBold,
                color = MaterialTheme.colorScheme.onBackground
            )
        }

        if (completedSessions.isEmpty()) {
            item {
                AxenEmptyStateCard(
                    icon = Icons.Filled.History,
                    title = "Belum ada riwayat latihan",
                    description = "Selesaikan sesi latihan pertama Anda di tab Mulai untuk melihat statistik mingguan dan tren volume di sini."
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

private fun buildCurrentWeekStats(sessions: List<WorkoutSession>): List<WeeklyBarStat> {
    val todayCal = Calendar.getInstance()
    val todayDayOfYear = todayCal.get(Calendar.DAY_OF_YEAR)
    val todayYear = todayCal.get(Calendar.YEAR)

    val mondayCal = (todayCal.clone() as Calendar).apply {
        firstDayOfWeek = Calendar.MONDAY
        set(Calendar.HOUR_OF_DAY, 0)
        set(Calendar.MINUTE, 0)
        set(Calendar.SECOND, 0)
        set(Calendar.MILLISECOND, 0)
        val dow = get(Calendar.DAY_OF_WEEK)
        val deltaToMonday = if (dow == Calendar.SUNDAY) -6 else Calendar.MONDAY - dow
        add(Calendar.DAY_OF_MONTH, deltaToMonday)
    }

    return DayCode.entries.mapIndexed { offset, dayCode ->
        val dayStart = (mondayCal.clone() as Calendar).apply { add(Calendar.DAY_OF_MONTH, offset) }
        val dayEnd = (dayStart.clone() as Calendar).apply { add(Calendar.DAY_OF_MONTH, 1) }
        val startMs = dayStart.timeInMillis
        val endMs = dayEnd.timeInMillis

        val matching = sessions.filter { s ->
            val ts = (s.finishedAt ?: s.startedAt ?: s.createdAt)?.toDate()?.time ?: 0L
            ts in startMs until endMs
        }
        WeeklyBarStat(
            dayLabel = dayCode.shortLabel,
            volumeKg = matching.sumOf { it.totalVolumeKg },
            sets = matching.sumOf { it.completedSetsCount }.toInt(),
            isToday = dayStart.get(Calendar.DAY_OF_YEAR) == todayDayOfYear &&
                dayStart.get(Calendar.YEAR) == todayYear
        )
    }
}

/**
 * Reference 2 Signature Giant Volt-Lime Bar Chart Card:
 * Diagonal-hatched translucent bars for regular days and a solid Pitch-Black pill bar
 * highlighting the peak/today bar, plus a solid dark circular '>' chevron button.
 */
@Composable
private fun VoltWeeklyStatisticsCard(
    weeklyStats: List<WeeklyBarStat>,
    weeklyVolumeText: String,
    weeklySetsCount: Int,
    onOpenChartTab: () -> Unit
) {
    val maxVolume = weeklyStats.maxOfOrNull { it.volumeKg } ?: 0.0
    val peakIndex = remember(weeklyStats) {
        if (maxVolume > 0.0) {
            weeklyStats.indices.maxByOrNull { weeklyStats[it].volumeKg } ?: 0
        } else {
            weeklyStats.indexOfFirst { it.isToday }.coerceAtLeast(0)
        }
    }

    Surface(
        color = AxenVoltBright,
        shape = RoundedCornerShape(28.dp),
        modifier = Modifier.fillMaxWidth()
    ) {
        Column(
            modifier = Modifier.padding(20.dp),
            verticalArrangement = Arrangement.spacedBy(16.dp)
        ) {
            Row(
                modifier = Modifier.fillMaxWidth(),
                verticalAlignment = Alignment.Top,
                horizontalArrangement = Arrangement.SpaceBetween
            ) {
                Column(verticalArrangement = Arrangement.spacedBy(2.dp)) {
                    Text(
                        text = "Volume Minggu Ini",
                        style = MaterialTheme.typography.labelLarge,
                        fontWeight = FontWeight.Medium,
                        color = AxenOnVolt.copy(alpha = 0.78f)
                    )
                    Text(
                        text = weeklyVolumeText,
                        style = MaterialTheme.typography.headlineMedium.copy(
                            fontFamily = JetBrainsMonoFamily,
                            fontWeight = FontWeight.Bold
                        ),
                        color = AxenOnVolt
                    )
                    Text(
                        text = if (weeklySetsCount > 0) "$weeklySetsCount set tercatat minggu ini"
                        else "Belum ada sesi tercatat minggu ini",
                        style = MaterialTheme.typography.labelSmall,
                        color = AxenOnVolt.copy(alpha = 0.68f)
                    )
                }

                // Reference 2 Dark Circular '>' Trigger
                Surface(
                    color = AxenObsidian,
                    shape = CircleShape,
                    modifier = Modifier
                        .minimumInteractiveComponentSize()
                        .size(44.dp)
                        .clip(CircleShape)
                        .clickable(onClick = onOpenChartTab)
                ) {
                    Box(contentAlignment = Alignment.Center) {
                        Icon(
                            imageVector = Icons.AutoMirrored.Filled.KeyboardArrowRight,
                            contentDescription = "Buka grafik tren",
                            tint = AxenInkWhite,
                            modifier = Modifier.size(22.dp)
                        )
                    }
                }
            }

            // 7-Day Hatched Capsule Bar Chart
            Box(
                modifier = Modifier
                    .fillMaxWidth()
                    .height(140.dp)
            ) {
                Canvas(modifier = Modifier.fillMaxSize()) {
                    val count = weeklyStats.size.coerceAtLeast(1)
                    val gap = 10.dp.toPx()
                    val barW = ((size.width - gap * (count - 1)) / count).coerceAtLeast(12f)
                    val corner = CornerRadius(barW / 2f, barW / 2f)

                    weeklyStats.forEachIndexed { idx, stat ->
                        val ratio = if (maxVolume > 0.0) {
                            (stat.volumeKg / maxVolume).toFloat().coerceIn(0.18f, 1f)
                        } else {
                            // Subtle balanced visual baseline bars when zero data exists yet
                            if (idx == peakIndex) 0.34f else 0.22f
                        }
                        val barH = (size.height * ratio).coerceAtLeast(barW)
                        val left = idx * (barW + gap)
                        val top = size.height - barH

                        if (idx == peakIndex && (maxVolume > 0.0 || stat.isToday)) {
                            drawRoundRect(
                                color = AxenObsidian,
                                topLeft = Offset(left, top),
                                size = Size(barW, barH),
                                cornerRadius = corner
                            )
                        } else {
                            // Translucent fill + crisp diagonal white hatching lines (Reference 2 look)
                            drawRoundRect(
                                color = Color.White.copy(alpha = 0.26f),
                                topLeft = Offset(left, top),
                                size = Size(barW, barH),
                                cornerRadius = corner
                            )
                            val clipP = Path().apply {
                                addRoundRect(
                                    RoundRect(
                                        left = left,
                                        top = top,
                                        right = left + barW,
                                        bottom = top + barH,
                                        cornerRadius = corner
                                    )
                                )
                            }
                            clipPath(clipP) {
                                val step = 7.dp.toPx()
                                var y = top - barW
                                while (y < top + barH + barW) {
                                    drawLine(
                                        color = Color.White.copy(alpha = 0.55f),
                                        start = Offset(left - 4f, y),
                                        end = Offset(left + barW + 4f, y + barW),
                                        strokeWidth = 1.6.dp.toPx()
                                    )
                                    y += step
                                }
                            }
                        }
                    }
                }
            }

            // Day labels row
            Row(
                modifier = Modifier.fillMaxWidth(),
                horizontalArrangement = Arrangement.SpaceBetween
            ) {
                weeklyStats.forEachIndexed { idx, stat ->
                    val highlighted = idx == peakIndex
                    Text(
                        text = stat.dayLabel,
                        style = MaterialTheme.typography.labelSmall,
                        fontWeight = if (highlighted) FontWeight.Bold else FontWeight.Medium,
                        color = if (highlighted) AxenOnVolt else AxenOnVolt.copy(alpha = 0.65f)
                    )
                }
            }
        }
    }
}

@Composable
private fun EditorialStatCard(
    title: String,
    value: String,
    subtitle: String,
    tinted: Boolean,
    onClick: () -> Unit,
    modifier: Modifier = Modifier
) {
    val bgColor = if (tinted) AxenVoltCream else MaterialTheme.colorScheme.surface
    val titleColor = if (tinted) AxenOnVolt.copy(alpha = 0.72f) else MaterialTheme.colorScheme.onSurfaceVariant
    val valueColor = if (tinted) AxenOnVolt else MaterialTheme.colorScheme.onSurface
    val badgeBg = if (tinted) AxenObsidian else AxenVolt
    val badgeFg = if (tinted) AxenVolt else AxenOnVolt

    Surface(
        color = bgColor,
        shape = RoundedCornerShape(24.dp),
        border = if (!tinted) BorderStroke(1.dp, MaterialTheme.colorScheme.outline.copy(alpha = 0.55f)) else null,
        modifier = modifier
            .clip(RoundedCornerShape(24.dp))
            .clickable(onClick = onClick)
    ) {
        Column(
            modifier = Modifier.padding(16.dp),
            verticalArrangement = Arrangement.spacedBy(10.dp)
        ) {
            Row(
                modifier = Modifier.fillMaxWidth(),
                verticalAlignment = Alignment.CenterVertically,
                horizontalArrangement = Arrangement.SpaceBetween
            ) {
                Text(
                    text = title,
                    style = MaterialTheme.typography.labelMedium,
                    fontWeight = FontWeight.SemiBold,
                    color = titleColor,
                    maxLines = 1,
                    overflow = TextOverflow.Ellipsis,
                    modifier = Modifier.weight(1f)
                )
                VoltArrowCircleBadge(
                    contentDescription = title,
                    size = 34.dp,
                    containerColor = badgeBg,
                    contentColor = badgeFg
                )
            }
            Text(
                text = value,
                style = MaterialTheme.typography.titleLarge.copy(
                    fontFamily = JetBrainsMonoFamily,
                    fontWeight = FontWeight.Bold
                ),
                color = valueColor,
                maxLines = 1,
                overflow = TextOverflow.Ellipsis
            )
            Text(
                text = subtitle,
                style = MaterialTheme.typography.labelSmall,
                color = titleColor,
                maxLines = 1,
                overflow = TextOverflow.Ellipsis
            )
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
        shape = RoundedCornerShape(24.dp),
        border = BorderStroke(1.dp, MaterialTheme.colorScheme.outline.copy(alpha = 0.55f)),
        modifier = Modifier.fillMaxWidth()
    ) {
        Column(verticalArrangement = Arrangement.spacedBy(0.dp)) {
            Box(
                modifier = Modifier
                    .fillMaxWidth()
                    .height(92.dp)
            ) {
                AxenPhoto(
                    resId = AxenAssets.progressBanner,
                    contentDescription = "Ringkasan Progres AI",
                    modifier = Modifier.fillMaxSize()
                )
                Box(
                    modifier = Modifier
                        .fillMaxSize()
                        .background(
                            Brush.horizontalGradient(
                                colors = listOf(
                                    AxenObsidian.copy(alpha = 0.90f),
                                    AxenObsidian.copy(alpha = 0.45f)
                                )
                            )
                        )
                )
                Row(
                    modifier = Modifier
                        .fillMaxSize()
                        .padding(horizontal = 16.dp),
                    horizontalArrangement = Arrangement.SpaceBetween,
                    verticalAlignment = Alignment.CenterVertically
                ) {
                    Row(
                        verticalAlignment = Alignment.CenterVertically,
                        horizontalArrangement = Arrangement.spacedBy(8.dp),
                        modifier = Modifier.weight(1f)
                    ) {
                        Surface(
                            color = AxenVolt,
                            shape = CircleShape,
                            modifier = Modifier.size(34.dp)
                        ) {
                            Box(contentAlignment = Alignment.Center) {
                                Icon(
                                    imageVector = Icons.Filled.AutoAwesome,
                                    contentDescription = null,
                                    tint = AxenOnVolt,
                                    modifier = Modifier.size(18.dp)
                                )
                            }
                        }
                        Column {
                            Text(
                                text = "Ringkasan Progres AI",
                                style = MaterialTheme.typography.titleSmall,
                                fontWeight = FontWeight.Bold,
                                color = AxenInkWhite
                            )
                            Text(
                                text = "Evaluasi ${sessions.take(8).size} sesi terakhir",
                                style = MaterialTheme.typography.labelSmall,
                                color = AxenInkWhite.copy(alpha = 0.78f)
                            )
                        }
                    }
                    Button(
                        onClick = onGenerate,
                        enabled = state !is AiTextUiState.Loading && state !is AiTextUiState.Streaming,
                        shape = RoundedCornerShape(999.dp),
                        colors = ButtonDefaults.buttonColors(
                            containerColor = AxenVolt,
                            contentColor = AxenOnVolt
                        ),
                        contentPadding = PaddingValues(horizontal = 16.dp, vertical = 6.dp),
                        modifier = Modifier.testTag("ai_summarize_history_button")
                    ) {
                        Text(
                            text = if (state is AiTextUiState.Success) "Perbarui" else "Ringkas",
                            fontWeight = FontWeight.Bold
                        )
                    }
                }
            }

            Column(
                modifier = Modifier.padding(16.dp),
                verticalArrangement = Arrangement.spacedBy(8.dp)
            ) {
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
                            CircularProgressIndicator(
                                modifier = Modifier.size(18.dp),
                                strokeWidth = 2.dp,
                                color = AxenVolt
                            )
                            Text(
                                text = "Menyusun ringkasan dari riwayat nyata Anda...",
                                style = MaterialTheme.typography.bodySmall
                            )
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
}

@Composable
private fun PersonalRecordsSegment(
    records: List<PersonalRecord>,
    unit: WeightUnit
) {
    LazyColumn(
        modifier = Modifier.fillMaxSize(),
        contentPadding = PaddingValues(start = 20.dp, end = 20.dp, bottom = 28.dp),
        verticalArrangement = Arrangement.spacedBy(12.dp)
    ) {
        item {
            Surface(
                color = MaterialTheme.colorScheme.surface,
                shape = RoundedCornerShape(18.dp),
                border = BorderStroke(1.dp, MaterialTheme.colorScheme.outline.copy(alpha = 0.55f)),
                modifier = Modifier.fillMaxWidth()
            ) {
                Row(
                    modifier = Modifier.padding(14.dp),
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
                    shape = RoundedCornerShape(24.dp),
                    border = BorderStroke(1.dp, MaterialTheme.colorScheme.outline.copy(alpha = 0.55f)),
                    modifier = Modifier.fillMaxWidth()
                ) {
                    Column(
                        modifier = Modifier.padding(16.dp),
                        verticalArrangement = Arrangement.spacedBy(12.dp)
                    ) {
                        Row(
                            verticalAlignment = Alignment.CenterVertically,
                            horizontalArrangement = Arrangement.spacedBy(12.dp)
                        ) {
                            AxenPhoto(
                                resId = AxenAssets.exerciseImage(pr.exerciseId, null),
                                contentDescription = pr.exerciseName,
                                modifier = Modifier
                                    .size(54.dp)
                                    .clip(RoundedCornerShape(14.dp))
                            )
                            Text(
                                text = pr.exerciseName,
                                style = MaterialTheme.typography.titleMedium,
                                fontWeight = FontWeight.Bold,
                                color = MaterialTheme.colorScheme.onSurface,
                                modifier = Modifier.weight(1f)
                            )
                        }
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
        color = if (highlight) AxenVolt else MaterialTheme.colorScheme.surfaceVariant.copy(alpha = 0.65f),
        shape = RoundedCornerShape(16.dp),
        modifier = modifier
    ) {
        Column(
            modifier = Modifier.padding(10.dp),
            verticalArrangement = Arrangement.spacedBy(2.dp)
        ) {
            Text(
                text = title,
                style = MaterialTheme.typography.labelSmall,
                color = if (highlight) AxenOnVolt.copy(alpha = 0.72f) else MaterialTheme.colorScheme.onSurfaceVariant,
                maxLines = 1,
                overflow = TextOverflow.Ellipsis
            )
            Text(
                text = value,
                style = MaterialTheme.typography.titleSmall.copy(
                    fontFamily = JetBrainsMonoFamily,
                    fontWeight = FontWeight.Bold
                ),
                color = if (highlight) AxenOnVolt else MaterialTheme.colorScheme.onSurface
            )
            Text(
                text = detail,
                style = MaterialTheme.typography.labelSmall,
                color = if (highlight) AxenOnVolt.copy(alpha = 0.78f) else MaterialTheme.colorScheme.onSurfaceVariant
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

    val chipColors = FilterChipDefaults.filterChipColors(
        selectedContainerColor = AxenVolt,
        selectedLabelColor = AxenOnVolt
    )

    val isDark = MaterialTheme.colorScheme.background.luminance() < 0.5f

    LazyColumn(
        modifier = Modifier.fillMaxSize(),
        contentPadding = PaddingValues(start = 20.dp, end = 20.dp, bottom = 28.dp),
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
                Column(verticalArrangement = Arrangement.spacedBy(10.dp)) {
                    Text(
                        text = "Pilih gerakan",
                        style = MaterialTheme.typography.labelMedium,
                        color = MaterialTheme.colorScheme.onSurfaceVariant
                    )
                    Row(
                        modifier = Modifier.horizontalScroll(rememberScrollState()),
                        horizontalArrangement = Arrangement.spacedBy(8.dp)
                    ) {
                        exerciseOptions.forEach { (id, name) ->
                            FilterChip(
                                selected = selectedExerciseId == id,
                                onClick = { selectedExerciseId = id },
                                colors = chipColors,
                                shape = RoundedCornerShape(999.dp),
                                leadingIcon = {
                                    AxenPhoto(
                                        resId = AxenAssets.exerciseImage(id, null),
                                        contentDescription = null,
                                        modifier = Modifier
                                            .size(22.dp)
                                            .clip(CircleShape)
                                    )
                                },
                                label = { Text(name) }
                            )
                        }
                    }
                    Row(horizontalArrangement = Arrangement.spacedBy(8.dp)) {
                        ChartRange.entries.forEach { range ->
                            FilterChip(
                                selected = selectedRange == range,
                                onClick = { selectedRange = range },
                                colors = chipColors,
                                shape = RoundedCornerShape(999.dp),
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
                    val primaryLineColor = if (isDark) AxenVolt else AxenObsidian
                    val secondaryLineColor = AxenCoralProgress
                    val gridColor = MaterialTheme.colorScheme.outline.copy(alpha = 0.4f)

                    Surface(
                        color = MaterialTheme.colorScheme.surface,
                        shape = RoundedCornerShape(26.dp),
                        border = BorderStroke(1.dp, MaterialTheme.colorScheme.outline.copy(alpha = 0.55f)),
                        modifier = Modifier.fillMaxWidth()
                    ) {
                        Column(
                            modifier = Modifier.padding(18.dp),
                            verticalArrangement = Arrangement.spacedBy(12.dp)
                        ) {
                            Row(
                                modifier = Modifier.fillMaxWidth(),
                                horizontalArrangement = Arrangement.SpaceBetween,
                                verticalAlignment = Alignment.CenterVertically
                            ) {
                                Text(
                                    text = "Tren Beban & Estimasi 1RM",
                                    style = MaterialTheme.typography.titleMedium,
                                    fontWeight = FontWeight.Bold
                                )
                                AxenTagPill(
                                    text = unit.symbol.uppercase(),
                                    containerColor = AxenVolt,
                                    contentColor = AxenOnVolt
                                )
                            }

                            Row(horizontalArrangement = Arrangement.spacedBy(14.dp)) {
                                LegendDot(color = primaryLineColor, label = "Beban Terberat")
                                LegendDot(color = secondaryLineColor, label = "Estimasi 1RM (Epley)")
                            }

                            Box(
                                modifier = Modifier
                                    .fillMaxWidth()
                                    .height(210.dp)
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

                                    val estPath = Path()
                                    points.forEachIndexed { idx, pt ->
                                        val x = padH + stepX * idx
                                        val y = mapY(pt.estimated1RmKg)
                                        if (idx == 0) estPath.moveTo(x, y) else estPath.lineTo(x, y)
                                    }
                                    drawPath(
                                        path = estPath,
                                        color = secondaryLineColor,
                                        style = Stroke(width = 4.5f, cap = StrokeCap.Round)
                                    )

                                    val weightPath = Path()
                                    points.forEachIndexed { idx, pt ->
                                        val x = padH + stepX * idx
                                        val y = mapY(pt.bestWeightKg)
                                        if (idx == 0) weightPath.moveTo(x, y) else weightPath.lineTo(x, y)
                                    }
                                    drawPath(
                                        path = weightPath,
                                        color = primaryLineColor,
                                        style = Stroke(width = 5.5f, cap = StrokeCap.Round)
                                    )

                                    points.forEachIndexed { idx, pt ->
                                        val x = padH + stepX * idx
                                        drawCircle(
                                            color = secondaryLineColor,
                                            radius = 6f,
                                            center = Offset(x, mapY(pt.estimated1RmKg))
                                        )
                                        drawCircle(
                                            color = primaryLineColor,
                                            radius = 7.5f,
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

                items(points.reversed()) { pt ->
                    Surface(
                        color = MaterialTheme.colorScheme.surface,
                        shape = RoundedCornerShape(16.dp),
                        border = BorderStroke(1.dp, MaterialTheme.colorScheme.outline.copy(alpha = 0.45f)),
                        modifier = Modifier.fillMaxWidth()
                    ) {
                        Row(
                            modifier = Modifier
                                .fillMaxWidth()
                                .padding(horizontal = 16.dp, vertical = 12.dp),
                            horizontalArrangement = Arrangement.SpaceBetween,
                            verticalAlignment = Alignment.CenterVertically
                        ) {
                            Text(pt.label, style = MaterialTheme.typography.labelMedium, fontWeight = FontWeight.SemiBold)
                            Text(
                                text = "Beban: ${StrengthMath.formatWeight(pt.bestWeightKg, unit)}",
                                style = MaterialTheme.typography.bodySmall.copy(fontFamily = JetBrainsMonoFamily),
                                fontWeight = FontWeight.Bold,
                                color = MaterialTheme.colorScheme.onSurface
                            )
                            Text(
                                text = "Est. 1RM: ${StrengthMath.formatWeight(pt.estimated1RmKg, unit)}",
                                style = MaterialTheme.typography.bodySmall.copy(fontFamily = JetBrainsMonoFamily),
                                fontWeight = FontWeight.SemiBold,
                                color = AxenCoralProgress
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
            shape = CircleShape,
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
            Text(
                text = session.title,
                style = MaterialTheme.typography.headlineSmall,
                fontWeight = FontWeight.Bold
            )
            Text(
                text = dateLabel,
                style = MaterialTheme.typography.bodySmall,
                color = MaterialTheme.colorScheme.onSurfaceVariant
            )
            Spacer(modifier = Modifier.height(10.dp))
            Row(horizontalArrangement = Arrangement.spacedBy(8.dp)) {
                AxenTagPill(text = "Durasi: ${StrengthMath.formatDuration(session.durationSeconds)}")
                AxenTagPill(text = "${session.completedSetsCount} set")
                AxenTagPill(
                    text = StrengthMath.formatVolume(session.totalVolumeKg, unit),
                    containerColor = AxenVolt,
                    contentColor = AxenOnVolt
                )
            }
        }

        if (session.notes.isNotBlank()) {
            item {
                Surface(
                    color = MaterialTheme.colorScheme.surfaceVariant,
                    shape = RoundedCornerShape(16.dp),
                    modifier = Modifier.fillMaxWidth()
                ) {
                    Text(
                        text = "Catatan: ${session.notes}",
                        style = MaterialTheme.typography.bodySmall,
                        modifier = Modifier.padding(14.dp)
                    )
                }
            }
        }

        items(session.exercises) { ex ->
            Column(verticalArrangement = Arrangement.spacedBy(6.dp)) {
                Row(
                    verticalAlignment = Alignment.CenterVertically,
                    horizontalArrangement = Arrangement.spacedBy(10.dp)
                ) {
                    AxenPhoto(
                        resId = AxenAssets.exerciseImage(ex.exerciseId, ex.muscleGroup),
                        contentDescription = ex.exerciseName,
                        modifier = Modifier
                            .size(44.dp)
                            .clip(RoundedCornerShape(12.dp))
                    )
                    Text(
                        text = ex.exerciseName,
                        style = MaterialTheme.typography.titleMedium,
                        fontWeight = FontWeight.SemiBold
                    )
                }
                ex.sets.forEach { set ->
                    val statusTag = if (set.completed) "Selesai" else "Belum"
                    Text(
                        text = "Set ${set.setNumber}: ${StrengthMath.formatWeight(set.weightKg, unit)} × ${set.reps} rep ($statusTag)",
                        style = MaterialTheme.typography.bodySmall.copy(fontFamily = JetBrainsMonoFamily),
                        color = if (set.completed) MaterialTheme.colorScheme.onSurface else MaterialTheme.colorScheme.onSurfaceVariant
                    )
                }
                HorizontalDivider(modifier = Modifier.padding(top = 6.dp))
            }
        }

        item {
            OutlinedButton(
                onClick = onDelete,
                shape = RoundedCornerShape(999.dp),
                border = BorderStroke(1.dp, MaterialTheme.colorScheme.error.copy(alpha = 0.6f)),
                modifier = Modifier
                    .fillMaxWidth()
                    .height(50.dp)
            ) {
                Icon(Icons.Filled.Delete, contentDescription = null, tint = MaterialTheme.colorScheme.error)
                Spacer(modifier = Modifier.width(8.dp))
                Text("Hapus Riwayat Sesi", color = MaterialTheme.colorScheme.error, fontWeight = FontWeight.SemiBold)
            }
        }
    }
}
