package com.example.ui.home

import androidx.compose.foundation.BorderStroke
import androidx.compose.foundation.Image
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
import androidx.compose.foundation.lazy.items
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.automirrored.filled.ArrowForward
import androidx.compose.material.icons.filled.AutoAwesome
import androidx.compose.material.icons.filled.FitnessCenter
import androidx.compose.material.icons.filled.PlayArrow
import androidx.compose.material.icons.filled.Schedule
import androidx.compose.material3.Button
import androidx.compose.material3.ButtonDefaults
import androidx.compose.material3.Icon
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.OutlinedButton
import androidx.compose.material3.Surface
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.remember
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.graphics.Brush
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.layout.ContentScale
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.res.painterResource
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import com.example.R
import com.example.data.model.DayCode
import com.example.data.model.SessionStatus
import com.example.data.model.StrengthMath
import com.example.data.model.UserProfile
import com.example.data.model.WeightUnit
import com.example.data.model.WorkoutSession
import com.example.data.model.WorkoutTemplate
import com.example.ui.components.AxenEmptyStateCard
import com.example.ui.components.AxenMetricTile
import com.example.ui.components.AxenSectionHeader
import com.example.ui.components.AxenTagPill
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

    val todayCode = remember {
        when (Calendar.getInstance().get(Calendar.DAY_OF_WEEK)) {
            Calendar.MONDAY -> DayCode.SEN.code
            Calendar.TUESDAY -> DayCode.SEL.code
            Calendar.WEDNESDAY -> DayCode.RAB.code
            Calendar.THURSDAY -> DayCode.KAM.code
            Calendar.FRIDAY -> DayCode.JUM.code
            Calendar.SATURDAY -> DayCode.SAB.code
            else -> DayCode.MIN.code
        }
    }

    val todayTemplate = remember(templates, todayCode) {
        templates.firstOrNull { todayCode in it.scheduledDays } ?: templates.firstOrNull()
    }

    val sessionsThisWeek = remember(completedSessions) {
        val cal = Calendar.getInstance().apply {
            set(Calendar.DAY_OF_WEEK, Calendar.MONDAY)
            set(Calendar.HOUR_OF_DAY, 0)
            set(Calendar.MINUTE, 0)
            set(Calendar.SECOND, 0)
            set(Calendar.MILLISECOND, 0)
        }
        val weekStartMs = cal.timeInMillis
        completedSessions.count { s ->
            val ts = (s.finishedAt ?: s.startedAt ?: s.createdAt)?.toDate()?.time ?: 0L
            ts >= weekStartMs
        }
    }

    val weeklyVolumeKg = remember(completedSessions) {
        val sevenDaysAgo = System.currentTimeMillis() - 7L * 24 * 60 * 60 * 1000
        completedSessions
            .filter { ((it.finishedAt ?: it.startedAt)?.toDate()?.time ?: 0L) >= sevenDaysAgo }
            .sumOf { it.totalVolumeKg }
    }

    LazyColumn(
        modifier = Modifier
            .fillMaxSize()
            .background(MaterialTheme.colorScheme.background),
        contentPadding = PaddingValues(horizontal = 20.dp, vertical = 16.dp),
        verticalArrangement = Arrangement.spacedBy(18.dp)
    ) {
        // Header greeting
        item {
            Row(
                modifier = Modifier.fillMaxWidth(),
                horizontalArrangement = Arrangement.SpaceBetween,
                verticalAlignment = Alignment.CenterVertically
            ) {
                Column(modifier = Modifier.weight(1f)) {
                    Text(
                        text = "AXEN // BERANDA",
                        style = MaterialTheme.typography.labelSmall,
                        color = MaterialTheme.colorScheme.primary
                    )
                    Text(
                        text = "Halo, ${profile?.displayName?.ifBlank { "Atlet" } ?: "Atlet"}",
                        style = MaterialTheme.typography.headlineMedium,
                        color = MaterialTheme.colorScheme.onBackground
                    )
                }
                AxenTagPill(
                    text = unit.symbol.uppercase(),
                    containerColor = MaterialTheme.colorScheme.primaryContainer,
                    contentColor = MaterialTheme.colorScheme.primary
                )
            }
        }

        // Active / Today's Plan Hero Action Card
        item {
            Box(
                modifier = Modifier
                    .fillMaxWidth()
                    .clip(RoundedCornerShape(22.dp))
                    .background(MaterialTheme.colorScheme.surface)
            ) {
                Image(
                    painter = painterResource(id = R.drawable.img_axen_hero_1797309804881),
                    contentDescription = null,
                    contentScale = ContentScale.Crop,
                    modifier = Modifier.matchParentSize()
                )
                Box(
                    modifier = Modifier
                        .matchParentSize()
                        .background(
                            Brush.horizontalGradient(
                                colors = listOf(
                                    Color(0xF2070A12),
                                    Color(0xDA0B1220),
                                    Color(0x8A070A12)
                                )
                            )
                        )
                )
                Column(
                    modifier = Modifier
                        .fillMaxWidth()
                        .padding(20.dp),
                    verticalArrangement = Arrangement.spacedBy(12.dp)
                ) {
                    if (activeWorkout != null) {
                        AxenTagPill(
                            text = if (activeWorkout.status == SessionStatus.PAUSED) "SESI DIJEDA" else "SESI BERLANGSUNG",
                            containerColor = Color(0xFF093629),
                            contentColor = Color(0xFF10B981)
                        )
                        Text(
                            text = activeWorkout.title,
                            style = MaterialTheme.typography.headlineSmall,
                            color = Color(0xFFF0F4F8)
                        )
                        Text(
                            text = "${StrengthMath.formatDuration(activeWorkout.elapsedSeconds)} • ${StrengthMath.computeCompletedSetsCount(activeWorkout.exercises)} set selesai",
                            style = MaterialTheme.typography.labelMedium.copy(fontFamily = JetBrainsMonoFamily),
                            color = Color(0xFF94A3B8)
                        )
                        Button(
                            onClick = onResumeActiveWorkout,
                            shape = RoundedCornerShape(14.dp),
                            modifier = Modifier
                                .fillMaxWidth()
                                .height(50.dp)
                                .testTag("home_resume_session_button")
                        ) {
                            Icon(Icons.Filled.PlayArrow, contentDescription = null)
                            Spacer(modifier = Modifier.width(8.dp))
                            Text("Lanjutkan Latihan")
                        }
                    } else if (todayTemplate != null) {
                        val isScheduledToday = todayCode in todayTemplate.scheduledDays
                        AxenTagPill(
                            text = if (isScheduledToday) "RENCANA HARI INI" else "SIAP DILATIH",
                            containerColor = Color(0xFF07343C),
                            contentColor = Color(0xFF00D9E8)
                        )
                        Text(
                            text = todayTemplate.name,
                            style = MaterialTheme.typography.headlineSmall,
                            color = Color(0xFFF0F4F8)
                        )
                        Text(
                            text = "${todayTemplate.exercises.size} gerakan • ${todayTemplate.exercises.sumOf { it.targetSets }} target set",
                            style = MaterialTheme.typography.bodySmall,
                            color = Color(0xFFCBD5E1)
                        )
                        Row(horizontalArrangement = Arrangement.spacedBy(10.dp)) {
                            Button(
                                onClick = { onStartFromTemplate(todayTemplate) },
                                shape = RoundedCornerShape(14.dp),
                                modifier = Modifier
                                    .weight(1f)
                                    .height(48.dp)
                                    .testTag("home_start_today_button")
                            ) {
                                Icon(Icons.Filled.PlayArrow, contentDescription = null, modifier = Modifier.size(18.dp))
                                Spacer(modifier = Modifier.width(6.dp))
                                Text("Mulai Latihan")
                            }
                            OutlinedButton(
                                onClick = onStartEmptyWorkout,
                                shape = RoundedCornerShape(14.dp),
                                border = BorderStroke(1.dp, Color(0xFF334155)),
                                colors = ButtonDefaults.outlinedButtonColors(contentColor = Color(0xFFF0F4F8)),
                                modifier = Modifier
                                    .height(48.dp)
                                    .testTag("home_start_empty_button")
                            ) {
                                Text("Sesi Bebas")
                            }
                        }
                    } else {
                        AxenTagPill(
                            text = "MULAI CATAT",
                            containerColor = Color(0xFF07343C),
                            contentColor = Color(0xFF00D9E8)
                        )
                        Text(
                            text = "Siap untuk sesi pertama?",
                            style = MaterialTheme.typography.headlineSmall,
                            color = Color(0xFFF0F4F8)
                        )
                        Text(
                            text = "Mulai latihan bebas sekarang atau pilih rencana dasar di tab Latihan.",
                            style = MaterialTheme.typography.bodySmall,
                            color = Color(0xFFCBD5E1)
                        )
                        Row(horizontalArrangement = Arrangement.spacedBy(10.dp)) {
                            Button(
                                onClick = onStartEmptyWorkout,
                                shape = RoundedCornerShape(14.dp),
                                modifier = Modifier
                                    .weight(1f)
                                    .height(48.dp)
                                    .testTag("home_start_first_button")
                            ) {
                                Icon(Icons.Filled.PlayArrow, contentDescription = null, modifier = Modifier.size(18.dp))
                                Spacer(modifier = Modifier.width(6.dp))
                                Text("Mulai Latihan")
                            }
                            OutlinedButton(
                                onClick = onOpenTemplatesTab,
                                shape = RoundedCornerShape(14.dp),
                                border = BorderStroke(1.dp, Color(0xFF334155)),
                                colors = ButtonDefaults.outlinedButtonColors(contentColor = Color(0xFFF0F4F8)),
                                modifier = Modifier.height(48.dp)
                            ) {
                                Text("Pilih Rencana")
                            }
                        }
                    }
                }
            }
        }

        // Weekly Summary Tiles
        item {
            val targetDays = profile?.weeklyTargetDays?.toInt() ?: 3
            Row(
                modifier = Modifier.fillMaxWidth(),
                horizontalArrangement = Arrangement.spacedBy(12.dp)
            ) {
                AxenMetricTile(
                    label = "Minggu Ini",
                    value = "$sessionsThisWeek/$targetDays",
                    caption = "Target sesi mingguan",
                    modifier = Modifier.weight(1f)
                )
                AxenMetricTile(
                    label = "Volume 7 Hari",
                    value = StrengthMath.formatVolume(weeklyVolumeKg, unit),
                    caption = "${completedSessions.size} total sesi",
                    accentColor = MaterialTheme.colorScheme.secondary,
                    modifier = Modifier.weight(1f)
                )
            }
        }

        // Optional AI Lab Entry Card
        item {
            Surface(
                color = MaterialTheme.colorScheme.surface,
                shape = RoundedCornerShape(18.dp),
                border = BorderStroke(1.dp, MaterialTheme.colorScheme.primary.copy(alpha = 0.35f)),
                modifier = Modifier
                    .fillMaxWidth()
                    .clickable(onClick = onOpenAiLab)
                    .testTag("home_open_ai_lab_card")
            ) {
                Row(
                    modifier = Modifier.padding(16.dp),
                    verticalAlignment = Alignment.CenterVertically,
                    horizontalArrangement = Arrangement.spacedBy(14.dp)
                ) {
                    Surface(
                        color = MaterialTheme.colorScheme.primaryContainer,
                        shape = RoundedCornerShape(14.dp)
                    ) {
                        Icon(
                            imageVector = Icons.Filled.AutoAwesome,
                            contentDescription = "AXEN AI Lab",
                            tint = MaterialTheme.colorScheme.primary,
                            modifier = Modifier
                                .padding(12.dp)
                                .size(22.dp)
                        )
                    }
                    Column(modifier = Modifier.weight(1f)) {
                        Row(
                            verticalAlignment = Alignment.CenterVertically,
                            horizontalArrangement = Arrangement.spacedBy(8.dp)
                        ) {
                            Text(
                                text = "AXEN AI Lab",
                                style = MaterialTheme.typography.titleMedium,
                                color = MaterialTheme.colorScheme.onSurface
                            )
                            AxenTagPill(
                                text = "OPSIONAL",
                                containerColor = MaterialTheme.colorScheme.surfaceVariant,
                                contentColor = MaterialTheme.colorScheme.primary
                            )
                        }
                        Spacer(modifier = Modifier.height(2.dp))
                        Text(
                            text = "Asisten latihan, pencarian Google, draf rencana, analisis foto/video teknik, dan visualisasi latihan.",
                            style = MaterialTheme.typography.bodySmall,
                            color = MaterialTheme.colorScheme.onSurfaceVariant
                        )
                    }
                    Icon(
                        imageVector = Icons.AutoMirrored.Filled.ArrowForward,
                        contentDescription = "Buka AI Lab",
                        tint = MaterialTheme.colorScheme.primary
                    )
                }
            }
        }

        // Recent Activity
        item {
            AxenSectionHeader(
                label = "Aktivitas Terbaru",
                title = "Riwayat Sesi Terakhir"
            )
        }

        if (completedSessions.isEmpty()) {
            item {
                AxenEmptyStateCard(
                    icon = Icons.Filled.FitnessCenter,
                    title = "Belum ada riwayat latihan",
                    description = "Setelah Anda menyelesaikan sesi pertama, ringkasan set, volume, dan rekor pribadi akan muncul di sini.",
                    primaryActionLabel = "Mulai Sesi Pertama",
                    onPrimaryAction = onStartEmptyWorkout
                )
            }
        } else {
            items(completedSessions.take(4), key = { it.id }) { session ->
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
fun RecentSessionCard(
    session: WorkoutSession,
    unit: WeightUnit,
    onClick: () -> Unit
) {
    val dateFormat = remember { SimpleDateFormat("dd MMM yyyy, HH:mm", Locale("id", "ID")) }
    val dateLabel = remember(session.finishedAt, session.startedAt) {
        val date = (session.finishedAt ?: session.startedAt ?: session.createdAt)?.toDate() ?: Date()
        dateFormat.format(date)
    }

    Surface(
        color = MaterialTheme.colorScheme.surface,
        shape = RoundedCornerShape(16.dp),
        border = BorderStroke(1.dp, MaterialTheme.colorScheme.outline.copy(alpha = 0.65f)),
        modifier = Modifier
            .fillMaxWidth()
            .clickable(onClick = onClick)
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
                    Text(
                        text = session.title,
                        style = MaterialTheme.typography.titleMedium,
                        color = MaterialTheme.colorScheme.onSurface
                    )
                    Text(
                        text = dateLabel,
                        style = MaterialTheme.typography.bodySmall,
                        color = MaterialTheme.colorScheme.onSurfaceVariant
                    )
                }
                Row(
                    verticalAlignment = Alignment.CenterVertically,
                    horizontalArrangement = Arrangement.spacedBy(4.dp)
                ) {
                    Icon(
                        imageVector = Icons.Filled.Schedule,
                        contentDescription = null,
                        tint = MaterialTheme.colorScheme.onSurfaceVariant,
                        modifier = Modifier.size(14.dp)
                    )
                    Text(
                        text = StrengthMath.formatDuration(session.durationSeconds),
                        style = MaterialTheme.typography.labelMedium.copy(fontFamily = JetBrainsMonoFamily),
                        color = MaterialTheme.colorScheme.onSurfaceVariant
                    )
                }
            }

            Row(
                modifier = Modifier.fillMaxWidth(),
                horizontalArrangement = Arrangement.spacedBy(8.dp)
            ) {
                AxenTagPill(text = "${session.exercises.size} gerakan")
                AxenTagPill(text = "${session.completedSetsCount} set selesai")
                AxenTagPill(
                    text = StrengthMath.formatVolume(session.totalVolumeKg, unit),
                    containerColor = MaterialTheme.colorScheme.primaryContainer,
                    contentColor = MaterialTheme.colorScheme.primary
                )
            }
        }
    }
}
