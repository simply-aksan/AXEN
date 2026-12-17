package com.example.ui.home

import androidx.compose.foundation.BorderStroke
import androidx.compose.foundation.Canvas
import androidx.compose.foundation.background
import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.PaddingValues
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxHeight
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.LazyRow
import androidx.compose.foundation.lazy.itemsIndexed
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.AutoAwesome
import androidx.compose.material.icons.filled.FitnessCenter
import androidx.compose.material.icons.filled.PlayArrow
import androidx.compose.material.icons.filled.Schedule
import androidx.compose.material3.Icon
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Surface
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.graphics.Brush
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.StrokeCap
import androidx.compose.ui.graphics.drawscope.Stroke
import androidx.compose.ui.layout.ContentScale
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.unit.dp
import com.example.data.catalog.ExerciseCatalog
import com.example.data.model.DayCode
import com.example.data.model.MuscleGroup
import com.example.data.model.SessionStatus
import com.example.data.model.StrengthMath
import com.example.data.model.UserProfile
import com.example.data.model.WeightUnit
import com.example.data.model.WorkoutSession
import com.example.data.model.WorkoutTemplate
import com.example.ui.components.AxenAssets
import com.example.ui.components.AxenEmptyStateCard
import com.example.ui.components.AxenPhoto
import com.example.ui.components.AxenSectionHeader
import com.example.ui.components.AxenTagPill
import com.example.ui.components.CoralProgressBar
import com.example.ui.components.VoltArrowCircleBadge
import com.example.ui.components.WeeklyCalendarStrip
import com.example.ui.theme.AxenObsidian
import com.example.ui.theme.AxenOnVolt
import com.example.ui.theme.AxenVolt
import com.example.ui.theme.AxenVoltCream
import com.example.ui.theme.JetBrainsMonoFamily
import com.example.viewmodel.ActiveWorkoutDraft
import java.text.SimpleDateFormat
import java.util.Calendar
import java.util.Date
import java.util.Locale

@Composable
fun BerandaScreen(
    profile: UserProfile?,
    templates: List<WorkoutTemplate>,
    sessions: List<WorkoutSession>,
    activeWorkout: ActiveWorkoutDraft?,
    onStartFromTemplate: (WorkoutTemplate) -> Unit,
    onStartEmptyWorkout: () -> Unit,
    onResumeActiveWorkout: () -> Unit,
    onOpenTemplatesTab: () -> Unit,
    onOpenAiLab: () -> Unit,
    onInspectSession: (WorkoutSession) -> Unit
) {
    val unit = profile?.unitEnum ?: WeightUnit.KG
    val completedSessions = remember(sessions) {
        sessions.filter { it.statusEnum == SessionStatus.COMPLETED }
    }

    val todayDayCode = remember {
        when (Calendar.getInstance().get(Calendar.DAY_OF_WEEK)) {
            Calendar.MONDAY -> DayCode.SEN
            Calendar.TUESDAY -> DayCode.SEL
            Calendar.WEDNESDAY -> DayCode.RAB
            Calendar.THURSDAY -> DayCode.KAM
            Calendar.FRIDAY -> DayCode.JUM
            Calendar.SATURDAY -> DayCode.SAB
            else -> DayCode.MIN
        }
    }
    var selectedDay by remember { mutableStateOf(todayDayCode) }

    val scheduledDayCodes = remember(templates) {
        templates.flatMap { it.scheduledDays }.toSet()
    }

    val dayTemplates = remember(templates, selectedDay) {
        val matching = templates.filter { selectedDay.code in it.scheduledDays }
        if (matching.isNotEmpty()) matching else templates.take(2)
    }

    val sessionsThisWeek = remember(completedSessions) {
        val sevenDaysAgo = System.currentTimeMillis() - 7L * 24L * 3600L * 1000L
        completedSessions.count { s ->
            val time = (s.finishedAt ?: s.startedAt ?: s.createdAt)?.toDate()?.time ?: 0L
            time >= sevenDaysAgo
        }
    }
    val weeklyTarget = (profile?.weeklyTargetDays ?: 3L).toInt().coerceIn(1, 7)
    val weeklyRatio = (sessionsThisWeek.toFloat() / weeklyTarget.toFloat()).coerceIn(0f, 1f)

    LazyColumn(
        modifier = Modifier
            .fillMaxSize()
            .background(MaterialTheme.colorScheme.background),
        contentPadding = PaddingValues(top = 14.dp, bottom = 104.dp),
        verticalArrangement = Arrangement.spacedBy(18.dp)
    ) {
        // Top Header: TRAINING + Weekly Ring + Avatar (Reference 1 & 2 fusion)
        item {
            Row(
                modifier = Modifier
                    .fillMaxWidth()
                    .padding(horizontal = 20.dp),
                verticalAlignment = Alignment.CenterVertically,
                horizontalArrangement = Arrangement.SpaceBetween
            ) {
                Column(verticalArrangement = Arrangement.spacedBy(2.dp)) {
                    Text(
                        text = "TRAINING",
                        style = MaterialTheme.typography.headlineMedium,
                        fontWeight = FontWeight.ExtraBold,
                        color = MaterialTheme.colorScheme.onBackground
                    )
                    Text(
                        text = "Halo, ${profile?.displayName?.ifBlank { "Atlet AXEN" } ?: "Atlet AXEN"}  •  $sessionsThisWeek/$weeklyTarget sesi minggu ini",
                        style = MaterialTheme.typography.bodySmall,
                        color = MaterialTheme.colorScheme.onSurfaceVariant
                    )
                }

                Row(
                    verticalAlignment = Alignment.CenterVertically,
                    horizontalArrangement = Arrangement.spacedBy(10.dp)
                ) {
                    // Weekly Progress Ring Badge (Reference 1 top-right ring)
                    Box(
                        modifier = Modifier.size(42.dp),
                        contentAlignment = Alignment.Center
                    ) {
                        val trackColor = MaterialTheme.colorScheme.outline.copy(alpha = 0.45f)
                        Canvas(modifier = Modifier.size(40.dp)) {
                            drawArc(
                                color = trackColor,
                                startAngle = 0f,
                                sweepAngle = 360f,
                                useCenter = false,
                                style = Stroke(width = 3.5.dp.toPx(), cap = StrokeCap.Round)
                            )
                            drawArc(
                                color = AxenVolt,
                                startAngle = -90f,
                                sweepAngle = 360f * weeklyRatio.coerceAtLeast(0.08f),
                                useCenter = false,
                                style = Stroke(width = 3.5.dp.toPx(), cap = StrokeCap.Round)
                            )
                        }
                        Text(
                            text = "${(weeklyRatio * 100).toInt()}%",
                            style = MaterialTheme.typography.labelSmall.copy(fontFamily = JetBrainsMonoFamily),
                            color = MaterialTheme.colorScheme.onBackground
                        )
                    }

                    // Editorial Avatar with Volt Ring (Reference 2 top-right avatar)
                    Box(
                        modifier = Modifier
                            .size(42.dp)
                            .clip(CircleShape)
                            .background(AxenVolt)
                            .padding(2.dp)
                            .clip(CircleShape)
                    ) {
                        AxenPhoto(
                            resId = AxenAssets.profileAvatar,
                            contentDescription = "Foto profil",
                            modifier = Modifier.fillMaxSize()
                        )
                    }
                }
            }
        }

        // Interactive 7-Day Calendar Strip (Reference 1 signature)
        item {
            WeeklyCalendarStrip(
                selectedDayCode = selectedDay,
                scheduledDayCodes = scheduledDayCodes,
                onSelectDay = { selectedDay = it },
                modifier = Modifier.padding(horizontal = 16.dp)
            )
        }

        // Section: Continue Training (Reference 1 dark card with square studio thumbnail, capsule CTA, coral progress bar)
        item {
            Column(
                modifier = Modifier.padding(horizontal = 20.dp),
                verticalArrangement = Arrangement.spacedBy(12.dp)
            ) {
                AxenSectionHeader(
                    title = if (activeWorkout != null) "Lanjutkan latihan" else "Sesi ${selectedDay.fullLabel}",
                    actionLabel = "Semua rencana",
                    onAction = onOpenTemplatesTab
                )

                if (activeWorkout != null) {
                    val totalSets = activeWorkout.exercises.sumOf { it.sets.size }.coerceAtLeast(1)
                    val completedSets = activeWorkout.exercises.sumOf { ex -> ex.sets.count { it.completed } }
                    val progress = completedSets.toFloat() / totalSets.toFloat()
                    val firstEx = activeWorkout.exercises.firstOrNull()
                    val thumbRes = firstEx?.let { AxenAssets.exerciseImage(it.exerciseId, it.muscleGroup) }
                        ?: AxenAssets.progFree

                    ContinueTrainingCard(
                        thumbnailRes = thumbRes,
                        title = activeWorkout.title,
                        categoryTag = firstEx?.let { MuscleGroup.fromRaw(it.muscleGroup).labelId } ?: "Sesi Aktif",
                        ctaLabel = "Lanjutkan sekarang",
                        progress = progress,
                        percentLabel = "${(progress * 100).toInt()}%",
                        onClick = onResumeActiveWorkout,
                        modifier = Modifier.testTag("home_resume_workout_button")
                    )
                }

                if (dayTemplates.isNotEmpty()) {
                    dayTemplates.forEachIndexed { idx, template ->
                        val firstEx = template.exercises.firstOrNull()
                        val thumbRes = firstEx?.let { AxenAssets.exerciseImage(it.exerciseId, it.muscleGroup) }
                            ?: AxenAssets.programCover(template.name, idx)
                        val primaryMuscle = firstEx?.let { MuscleGroup.fromRaw(it.muscleGroup).labelId }
                            ?: "Kekuatan"
                        val totalTargetSets = template.exercises.sumOf { it.targetSets }.toInt()

                        ContinueTrainingCard(
                            thumbnailRes = thumbRes,
                            title = template.name,
                            categoryTag = primaryMuscle,
                            ctaLabel = "Mulai sesi",
                            progress = 0.0f,
                            percentLabel = "${template.exercises.size} grk • $totalTargetSets set",
                            onClick = { onStartFromTemplate(template) },
                            modifier = Modifier.testTag("home_start_today_button_$idx")
                        )
                    }
                } else if (activeWorkout == null) {
                    // Quick Free Workout Card matching Reference 1 style
                    ContinueTrainingCard(
                        thumbnailRes = AxenAssets.exerciseImage("barbell_back_squat"),
                        title = "Latihan Bebas Hari Ini",
                        categoryTag = "Catat Cepat",
                        ctaLabel = "Mulai sekarang",
                        progress = 0f,
                        percentLabel = "0%",
                        onClick = onStartEmptyWorkout,
                        modifier = Modifier.testTag("home_start_empty_button")
                    )
                }
            }
        }

        // Section: Upcoming Training / Program Pilihan — Pastel Lime-Cream Editorial Carousel (Reference 1!)
        item {
            Column(verticalArrangement = Arrangement.spacedBy(12.dp)) {
                AxenSectionHeader(
                    title = "Program pilihan",
                    actionLabel = "Lihat semua",
                    onAction = onOpenTemplatesTab,
                    modifier = Modifier.padding(horizontal = 20.dp)
                )

                val presets = ExerciseCatalog.starterPresets
                LazyRow(
                    contentPadding = PaddingValues(horizontal = 20.dp),
                    horizontalArrangement = Arrangement.spacedBy(14.dp)
                ) {
                    itemsIndexed(presets) { index, preset ->
                        val matchingTemplate = templates.firstOrNull { it.name.equals(preset.name, ignoreCase = true) }
                        val estimatedMinutes = (preset.exercises.sumOf { it.targetSets } * 2.5).toInt().coerceIn(20, 65)

                        PastelEditorialProgramCard(
                            imageRes = AxenAssets.featuredCardImage(index),
                            title = preset.name,
                            subtitle = preset.description,
                            exerciseCountLabel = "${preset.exercises.size} Gerakan",
                            durationLabel = "$estimatedMinutes mnt",
                            daysLabel = preset.scheduledDays.joinToString(" • "),
                            onClick = {
                                if (matchingTemplate != null) {
                                    onStartFromTemplate(matchingTemplate)
                                } else {
                                    onOpenTemplatesTab()
                                }
                            },
                            modifier = Modifier.testTag("home_featured_preset_$index")
                        )
                    }
                }
            }
        }

        // Photographic AXEN AI Lab Entry Card (Reference 2 wide photo card with floating Volt-Lime ↗ badge)
        item {
            Box(
                modifier = Modifier
                    .fillMaxWidth()
                    .padding(horizontal = 20.dp)
                    .height(152.dp)
                    .clip(RoundedCornerShape(24.dp))
                    .clickable(onClick = onOpenAiLab)
                    .testTag("home_ai_lab_card")
            ) {
                AxenPhoto(
                    resId = AxenAssets.aiLabBanner,
                    contentDescription = "AXEN AI Lab",
                    modifier = Modifier.fillMaxSize()
                )
                Box(
                    modifier = Modifier
                        .fillMaxSize()
                        .background(
                            Brush.horizontalGradient(
                                colors = listOf(
                                    AxenObsidian.copy(alpha = 0.90f),
                                    AxenObsidian.copy(alpha = 0.55f),
                                    Color.Transparent
                                )
                            )
                        )
                )
                Column(
                    modifier = Modifier
                        .align(Alignment.CenterStart)
                        .fillMaxWidth(0.76f)
                        .padding(18.dp),
                    verticalArrangement = Arrangement.spacedBy(6.dp)
                ) {
                    Row(
                        verticalAlignment = Alignment.CenterVertically,
                        horizontalArrangement = Arrangement.spacedBy(6.dp)
                    ) {
                        Icon(
                            imageVector = Icons.Filled.AutoAwesome,
                            contentDescription = null,
                            tint = AxenVolt,
                            modifier = Modifier.size(14.dp)
                        )
                        Text(
                            text = "AXEN AI LAB  •  OPSIONAL",
                            style = MaterialTheme.typography.labelSmall,
                            color = AxenVolt
                        )
                    }
                    Text(
                        text = "Asisten Teknik & Draf Program",
                        style = MaterialTheme.typography.titleLarge,
                        fontWeight = FontWeight.Bold,
                        color = Color.White
                    )
                    Text(
                        text = "Chat riset, evaluasi foto/video alat, hingga visual latihan 4K.",
                        style = MaterialTheme.typography.bodySmall,
                        color = Color.White.copy(alpha = 0.80f),
                        maxLines = 2
                    )
                }
                VoltArrowCircleBadge(
                    contentDescription = "Buka AXEN AI Lab",
                    modifier = Modifier
                        .align(Alignment.BottomEnd)
                        .padding(14.dp)
                )
            }
        }

        // Recent Completed Sessions
        item {
            AxenSectionHeader(
                title = "Aktivitas terakhir",
                modifier = Modifier.padding(horizontal = 20.dp)
            )
        }

        if (completedSessions.isEmpty()) {
            item {
                AxenEmptyStateCard(
                    icon = Icons.Filled.FitnessCenter,
                    title = "Belum ada catatan sesi",
                    description = "Mulai sesi latihan pertama Anda hari ini untuk melihat volume, durasi, dan perkembangan beban.",
                    primaryActionLabel = "Mulai Latihan Bebas",
                    onPrimaryAction = onStartEmptyWorkout,
                    modifier = Modifier.padding(horizontal = 20.dp)
                )
            }
        } else {
            itemsIndexed(completedSessions.take(4)) { _, session ->
                RecentSessionCard(
                    session = session,
                    unit = unit,
                    onClick = { onInspectSession(session) },
                    modifier = Modifier.padding(horizontal = 20.dp)
                )
            }
        }
    }
}

/**
 * Reference 1 signature dark "Continue training" card:
 * Square studio exercise photo on left, top capsule button + Volt-Lime play circle,
 * bottom category pill + thin coral progress bar + tabular percentage.
 */
@Composable
private fun ContinueTrainingCard(
    thumbnailRes: Int,
    title: String,
    categoryTag: String,
    ctaLabel: String,
    progress: Float,
    percentLabel: String,
    onClick: () -> Unit,
    modifier: Modifier = Modifier
) {
    Surface(
        color = MaterialTheme.colorScheme.surface,
        shape = RoundedCornerShape(24.dp),
        border = BorderStroke(1.dp, MaterialTheme.colorScheme.outline.copy(alpha = 0.55f)),
        modifier = modifier
            .fillMaxWidth()
            .clip(RoundedCornerShape(24.dp))
            .clickable(onClick = onClick)
    ) {
        Row(
            modifier = Modifier
                .fillMaxWidth()
                .padding(12.dp),
            verticalAlignment = Alignment.CenterVertically,
            horizontalArrangement = Arrangement.spacedBy(14.dp)
        ) {
            AxenPhoto(
                resId = thumbnailRes,
                contentDescription = title,
                modifier = Modifier
                    .size(86.dp)
                    .clip(RoundedCornerShape(18.dp))
            )

            Column(
                modifier = Modifier.weight(1f),
                verticalArrangement = Arrangement.spacedBy(8.dp)
            ) {
                Row(
                    modifier = Modifier.fillMaxWidth(),
                    verticalAlignment = Alignment.CenterVertically,
                    horizontalArrangement = Arrangement.spacedBy(8.dp)
                ) {
                    Surface(
                        color = MaterialTheme.colorScheme.surfaceVariant,
                        shape = RoundedCornerShape(999.dp),
                        modifier = Modifier.weight(1f)
                    ) {
                        Text(
                            text = ctaLabel,
                            style = MaterialTheme.typography.labelMedium,
                            color = MaterialTheme.colorScheme.onSurface,
                            maxLines = 1,
                            overflow = TextOverflow.Ellipsis,
                            modifier = Modifier.padding(horizontal = 12.dp, vertical = 7.dp)
                        )
                    }
                    Surface(
                        color = AxenVolt,
                        shape = CircleShape,
                        modifier = Modifier.size(32.dp)
                    ) {
                        Box(contentAlignment = Alignment.Center) {
                            Icon(
                                imageVector = Icons.Filled.PlayArrow,
                                contentDescription = ctaLabel,
                                tint = AxenOnVolt,
                                modifier = Modifier.size(18.dp)
                            )
                        }
                    }
                }

                Text(
                    text = title,
                    style = MaterialTheme.typography.titleMedium,
                    fontWeight = FontWeight.SemiBold,
                    color = MaterialTheme.colorScheme.onSurface,
                    maxLines = 1,
                    overflow = TextOverflow.Ellipsis
                )

                Row(
                    modifier = Modifier.fillMaxWidth(),
                    verticalAlignment = Alignment.CenterVertically,
                    horizontalArrangement = Arrangement.SpaceBetween
                ) {
                    AxenTagPill(text = categoryTag)
                    Text(
                        text = percentLabel,
                        style = MaterialTheme.typography.titleSmall.copy(
                            fontFamily = JetBrainsMonoFamily,
                            fontWeight = FontWeight.Bold
                        ),
                        color = MaterialTheme.colorScheme.onSurface
                    )
                }

                CoralProgressBar(progress = progress.coerceAtLeast(0.06f))
            }
        }
    }
}

/**
 * Reference 1 signature pastel lime-cream "Upcoming training" card with dark top stat chips,
 * bold dark title on left, and clean studio athlete photography on right.
 */
@Composable
private fun PastelEditorialProgramCard(
    imageRes: Int,
    title: String,
    subtitle: String,
    exerciseCountLabel: String,
    durationLabel: String,
    daysLabel: String,
    onClick: () -> Unit,
    modifier: Modifier = Modifier
) {
    Surface(
        color = AxenVoltCream,
        shape = RoundedCornerShape(26.dp),
        modifier = modifier
            .width(276.dp)
            .height(206.dp)
            .clip(RoundedCornerShape(26.dp))
            .clickable(onClick = onClick)
    ) {
        Box(modifier = Modifier.fillMaxSize()) {
            // Athlete photography framed cleanly on right against matching pastel cream studio backdrop
            AxenPhoto(
                resId = imageRes,
                contentDescription = title,
                contentScale = ContentScale.Crop,
                alignment = Alignment.TopEnd,
                modifier = Modifier.fillMaxSize()
            )

            // Soft left pastel gradient so dark editorial copy stays razor-sharp
            Box(
                modifier = Modifier
                    .fillMaxSize()
                    .background(
                        Brush.horizontalGradient(
                            0.0f to AxenVoltCream,
                            0.48f to AxenVoltCream.copy(alpha = 0.88f),
                            0.72f to Color.Transparent
                        )
                    )
            )

            Column(
                modifier = Modifier
                    .fillMaxHeight()
                    .fillMaxWidth(0.68f)
                    .padding(16.dp),
                verticalArrangement = Arrangement.SpaceBetween
            ) {
                Row(horizontalArrangement = Arrangement.spacedBy(6.dp)) {
                    Surface(
                        color = AxenObsidian,
                        shape = RoundedCornerShape(999.dp)
                    ) {
                        Text(
                            text = exerciseCountLabel,
                            style = MaterialTheme.typography.labelSmall,
                            color = Color.White,
                            modifier = Modifier.padding(horizontal = 9.dp, vertical = 5.dp)
                        )
                    }
                    Surface(
                        color = AxenObsidian,
                        shape = RoundedCornerShape(999.dp)
                    ) {
                        Row(
                            modifier = Modifier.padding(horizontal = 9.dp, vertical = 5.dp),
                            verticalAlignment = Alignment.CenterVertically,
                            horizontalArrangement = Arrangement.spacedBy(3.dp)
                        ) {
                            Icon(
                                imageVector = Icons.Filled.Schedule,
                                contentDescription = null,
                                tint = AxenVolt,
                                modifier = Modifier.size(11.dp)
                            )
                            Text(
                                text = durationLabel,
                                style = MaterialTheme.typography.labelSmall,
                                color = Color.White
                            )
                        }
                    }
                }

                Column(verticalArrangement = Arrangement.spacedBy(4.dp)) {
                    Text(
                        text = daysLabel,
                        style = MaterialTheme.typography.labelSmall,
                        color = AxenOnVolt.copy(alpha = 0.65f)
                    )
                    Text(
                        text = title,
                        style = MaterialTheme.typography.titleLarge,
                        fontWeight = FontWeight.ExtraBold,
                        color = AxenOnVolt,
                        maxLines = 2,
                        overflow = TextOverflow.Ellipsis
                    )
                    Text(
                        text = subtitle,
                        style = MaterialTheme.typography.bodySmall,
                        color = AxenOnVolt.copy(alpha = 0.78f),
                        maxLines = 2,
                        overflow = TextOverflow.Ellipsis
                    )
                }
            }
        }
    }
}

@Composable
fun RecentSessionCard(
    session: WorkoutSession,
    unit: WeightUnit,
    onClick: () -> Unit,
    modifier: Modifier = Modifier
) {
    val dateFormat = remember { SimpleDateFormat("dd MMM yyyy, HH:mm", Locale("id", "ID")) }
    val dateLabel = remember(session.finishedAt, session.startedAt) {
        val date = (session.finishedAt ?: session.startedAt ?: session.createdAt)?.toDate() ?: Date()
        dateFormat.format(date)
    }
    val thumbRes = remember(session.exercises) {
        val first = session.exercises.firstOrNull()
        if (first != null) AxenAssets.exerciseImage(first.exerciseId, first.muscleGroup)
        else AxenAssets.progFree
    }

    Surface(
        color = MaterialTheme.colorScheme.surface,
        shape = RoundedCornerShape(22.dp),
        border = BorderStroke(1.dp, MaterialTheme.colorScheme.outline.copy(alpha = 0.55f)),
        modifier = modifier
            .fillMaxWidth()
            .clip(RoundedCornerShape(22.dp))
            .clickable(onClick = onClick)
    ) {
        Row(
            modifier = Modifier
                .fillMaxWidth()
                .padding(12.dp),
            verticalAlignment = Alignment.CenterVertically,
            horizontalArrangement = Arrangement.spacedBy(12.dp)
        ) {
            AxenPhoto(
                resId = thumbRes,
                contentDescription = session.title,
                modifier = Modifier
                    .size(60.dp)
                    .clip(RoundedCornerShape(14.dp))
            )
            Column(
                modifier = Modifier.weight(1f),
                verticalArrangement = Arrangement.spacedBy(4.dp)
            ) {
                Text(
                    text = session.title,
                    style = MaterialTheme.typography.titleMedium,
                    color = MaterialTheme.colorScheme.onSurface,
                    maxLines = 1,
                    overflow = TextOverflow.Ellipsis
                )
                Text(
                    text = "$dateLabel  •  ${StrengthMath.formatDuration(session.durationSeconds)}",
                    style = MaterialTheme.typography.bodySmall,
                    color = MaterialTheme.colorScheme.onSurfaceVariant
                )
                Row(horizontalArrangement = Arrangement.spacedBy(8.dp)) {
                    AxenTagPill(text = "${session.completedSetsCount} set")
                    AxenTagPill(
                        text = StrengthMath.formatVolume(session.totalVolumeKg, unit),
                        containerColor = MaterialTheme.colorScheme.primaryContainer,
                        contentColor = MaterialTheme.colorScheme.onPrimaryContainer
                    )
                }
            }
            VoltArrowCircleBadge(
                contentDescription = "Lihat detail sesi",
                size = 34.dp
            )
        }
    }
}
