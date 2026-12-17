package com.example.ui.onboarding

import androidx.compose.foundation.BorderStroke
import androidx.compose.foundation.background
import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.ExperimentalLayoutApi
import androidx.compose.foundation.layout.FlowRow
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.navigationBarsPadding
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.statusBarsPadding
import androidx.compose.foundation.layout.widthIn
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.foundation.text.KeyboardOptions
import androidx.compose.foundation.verticalScroll
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.Check
import androidx.compose.material3.Button
import androidx.compose.material3.ButtonDefaults
import androidx.compose.material3.CircularProgressIndicator
import androidx.compose.material3.FilterChip
import androidx.compose.material3.FilterChipDefaults
import androidx.compose.material3.Icon
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.OutlinedTextField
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
import androidx.compose.ui.draw.clip
import androidx.compose.ui.graphics.Brush
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.input.KeyboardType
import androidx.compose.ui.unit.dp
import com.example.data.model.ExperienceLevel
import com.example.data.model.TrainingGoal
import com.example.data.model.WeightUnit
import com.example.ui.components.AxenAssets
import com.example.ui.components.AxenPhoto
import com.example.ui.theme.AxenInkWhite
import com.example.ui.theme.AxenObsidian
import com.example.ui.theme.AxenOnVolt
import com.example.ui.theme.AxenVolt

@OptIn(ExperimentalLayoutApi::class)
@Composable
fun OnboardingScreen(
    initialDisplayName: String,
    isSaving: Boolean,
    onComplete: (
        displayName: String,
        experienceLevel: ExperienceLevel,
        trainingGoal: TrainingGoal,
        customGoal: String?,
        preferredUnit: WeightUnit,
        weeklyTargetDays: Int,
        bodyWeightKg: Double?,
        heightCm: Double?
    ) -> Unit
) {
    var displayName by remember { mutableStateOf(initialDisplayName.ifBlank { "" }) }
    var experience by remember { mutableStateOf(ExperienceLevel.BEGINNER) }
    var goal by remember { mutableStateOf(TrainingGoal.STRENGTH) }
    var customGoal by remember { mutableStateOf("") }
    var unit by remember { mutableStateOf(WeightUnit.KG) }
    var weeklyDays by remember { mutableIntStateOf(3) }
    var bodyWeightText by remember { mutableStateOf("") }
    var heightText by remember { mutableStateOf("") }

    val chipColors = FilterChipDefaults.filterChipColors(
        selectedContainerColor = AxenVolt,
        selectedLabelColor = AxenOnVolt,
        selectedLeadingIconColor = AxenOnVolt
    )

    Column(
        modifier = Modifier
            .fillMaxSize()
            .background(MaterialTheme.colorScheme.background)
            .statusBarsPadding()
            .navigationBarsPadding()
            .verticalScroll(rememberScrollState())
            .padding(horizontal = 20.dp, vertical = 16.dp),
        horizontalAlignment = Alignment.CenterHorizontally
    ) {
        Column(
            modifier = Modifier
                .fillMaxWidth()
                .widthIn(max = 560.dp),
            verticalArrangement = Arrangement.spacedBy(18.dp)
        ) {
            // Editorial gym hero banner
            Box(
                modifier = Modifier
                    .fillMaxWidth()
                    .height(176.dp)
                    .clip(RoundedCornerShape(26.dp))
            ) {
                AxenPhoto(
                    resId = AxenAssets.onboardingHero,
                    contentDescription = "Ruang latihan AXEN",
                    modifier = Modifier.fillMaxSize()
                )
                Box(
                    modifier = Modifier
                        .fillMaxSize()
                        .background(
                            Brush.verticalGradient(
                                colors = listOf(
                                    AxenObsidian.copy(alpha = 0.15f),
                                    AxenObsidian.copy(alpha = 0.88f)
                                )
                            )
                        )
                )
                Column(
                    modifier = Modifier
                        .align(Alignment.BottomStart)
                        .padding(18.dp),
                    verticalArrangement = Arrangement.spacedBy(4.dp)
                ) {
                    Surface(
                        color = AxenVolt,
                        shape = RoundedCornerShape(999.dp)
                    ) {
                        Text(
                            text = "AXEN • PROFIL LATIHAN",
                            style = MaterialTheme.typography.labelSmall,
                            fontWeight = FontWeight.Bold,
                            color = AxenOnVolt,
                            modifier = Modifier.padding(horizontal = 10.dp, vertical = 4.dp)
                        )
                    }
                    Text(
                        text = "Atur preferensi awal Anda",
                        style = MaterialTheme.typography.headlineSmall,
                        fontWeight = FontWeight.Bold,
                        color = AxenInkWhite
                    )
                    Text(
                        text = "Satuan beban dan target mingguan siap dipakai. Semua bisa diubah kapan saja.",
                        style = MaterialTheme.typography.bodySmall,
                        color = AxenInkWhite.copy(alpha = 0.82f)
                    )
                }
            }

            OutlinedTextField(
                value = displayName,
                onValueChange = { displayName = it.take(80) },
                label = { Text("Nama panggilan") },
                placeholder = { Text("Contoh: Aksan") },
                singleLine = true,
                shape = RoundedCornerShape(16.dp),
                modifier = Modifier
                    .fillMaxWidth()
                    .testTag("onboarding_name_input")
            )

            // Experience Level
            Column(verticalArrangement = Arrangement.spacedBy(10.dp)) {
                Text(
                    text = "Pengalaman latihan kekuatan",
                    style = MaterialTheme.typography.titleMedium,
                    fontWeight = FontWeight.SemiBold
                )
                ExperienceLevel.entries.forEach { level ->
                    val selected = experience == level
                    Surface(
                        color = if (selected) MaterialTheme.colorScheme.surfaceVariant else MaterialTheme.colorScheme.surface,
                        shape = RoundedCornerShape(20.dp),
                        border = BorderStroke(
                            width = if (selected) 1.5.dp else 1.dp,
                            color = if (selected) AxenVolt else MaterialTheme.colorScheme.outline.copy(alpha = 0.6f)
                        ),
                        modifier = Modifier
                            .fillMaxWidth()
                            .clip(RoundedCornerShape(20.dp))
                            .clickable { experience = level }
                    ) {
                        Row(
                            modifier = Modifier.padding(horizontal = 16.dp, vertical = 14.dp),
                            verticalAlignment = Alignment.CenterVertically,
                            horizontalArrangement = Arrangement.SpaceBetween
                        ) {
                            Column(
                                modifier = Modifier.weight(1f),
                                verticalArrangement = Arrangement.spacedBy(2.dp)
                            ) {
                                Text(
                                    text = level.labelId,
                                    style = MaterialTheme.typography.titleMedium,
                                    fontWeight = FontWeight.SemiBold,
                                    color = MaterialTheme.colorScheme.onSurface
                                )
                                Text(
                                    text = level.subtitleId,
                                    style = MaterialTheme.typography.bodySmall,
                                    color = MaterialTheme.colorScheme.onSurfaceVariant
                                )
                            }
                            Surface(
                                color = if (selected) AxenVolt else Color.Transparent,
                                shape = CircleShape,
                                border = if (selected) null else BorderStroke(1.dp, MaterialTheme.colorScheme.outline),
                                modifier = Modifier.size(28.dp)
                            ) {
                                if (selected) {
                                    Box(contentAlignment = Alignment.Center) {
                                        Icon(
                                            imageVector = Icons.Filled.Check,
                                            contentDescription = "Dipilih",
                                            tint = AxenOnVolt,
                                            modifier = Modifier.size(16.dp)
                                        )
                                    }
                                }
                            }
                        }
                    }
                }
            }

            // Training Goal
            Column(verticalArrangement = Arrangement.spacedBy(8.dp)) {
                Text(
                    text = "Fokus latihan saat ini",
                    style = MaterialTheme.typography.titleMedium,
                    fontWeight = FontWeight.SemiBold
                )
                FlowRow(
                    horizontalArrangement = Arrangement.spacedBy(8.dp),
                    verticalArrangement = Arrangement.spacedBy(8.dp)
                ) {
                    TrainingGoal.entries.forEach { item ->
                        FilterChip(
                            selected = goal == item,
                            onClick = { goal = item },
                            colors = chipColors,
                            shape = RoundedCornerShape(999.dp),
                            label = { Text(item.labelId) }
                        )
                    }
                }
                if (goal == TrainingGoal.CUSTOM) {
                    OutlinedTextField(
                        value = customGoal,
                        onValueChange = { customGoal = it.take(120) },
                        label = { Text("Tulis tujuan pribadi Anda") },
                        singleLine = true,
                        shape = RoundedCornerShape(16.dp),
                        modifier = Modifier.fillMaxWidth()
                    )
                }
            }

            // Unit & Weekly Target
            Row(
                modifier = Modifier.fillMaxWidth(),
                horizontalArrangement = Arrangement.spacedBy(12.dp)
            ) {
                Column(modifier = Modifier.weight(1f), verticalArrangement = Arrangement.spacedBy(8.dp)) {
                    Text("Satuan beban", style = MaterialTheme.typography.titleMedium, fontWeight = FontWeight.SemiBold)
                    Row(horizontalArrangement = Arrangement.spacedBy(8.dp)) {
                        WeightUnit.entries.forEach { item ->
                            FilterChip(
                                selected = unit == item,
                                onClick = { unit = item },
                                colors = chipColors,
                                shape = RoundedCornerShape(999.dp),
                                label = { Text(item.symbol.uppercase()) }
                            )
                        }
                    }
                }
                Column(modifier = Modifier.weight(1.3f), verticalArrangement = Arrangement.spacedBy(8.dp)) {
                    Text("Target / minggu", style = MaterialTheme.typography.titleMedium, fontWeight = FontWeight.SemiBold)
                    FlowRow(
                        horizontalArrangement = Arrangement.spacedBy(6.dp),
                        verticalArrangement = Arrangement.spacedBy(6.dp)
                    ) {
                        listOf(2, 3, 4, 5, 6).forEach { count ->
                            FilterChip(
                                selected = weeklyDays == count,
                                onClick = { weeklyDays = count },
                                colors = chipColors,
                                shape = RoundedCornerShape(999.dp),
                                label = { Text("${count}x") }
                            )
                        }
                    }
                }
            }

            // Optional Body Metrics
            Surface(
                color = MaterialTheme.colorScheme.surface,
                shape = RoundedCornerShape(22.dp),
                border = BorderStroke(1.dp, MaterialTheme.colorScheme.outline.copy(alpha = 0.55f)),
                modifier = Modifier.fillMaxWidth()
            ) {
                Column(
                    modifier = Modifier.padding(16.dp),
                    verticalArrangement = Arrangement.spacedBy(10.dp)
                ) {
                    Text(
                        text = "Metrik tubuh (opsional)",
                        style = MaterialTheme.typography.titleMedium,
                        fontWeight = FontWeight.SemiBold
                    )
                    Text(
                        text = "Hanya digunakan sebagai catatan pribadi untuk konteks kekuatan relatif. Boleh dikosongkan.",
                        style = MaterialTheme.typography.bodySmall,
                        color = MaterialTheme.colorScheme.onSurfaceVariant
                    )
                    Row(horizontalArrangement = Arrangement.spacedBy(10.dp)) {
                        OutlinedTextField(
                            value = bodyWeightText,
                            onValueChange = { bodyWeightText = it.filter { ch -> ch.isDigit() || ch == '.' }.take(6) },
                            label = { Text("Berat (kg)") },
                            keyboardOptions = KeyboardOptions(keyboardType = KeyboardType.Decimal),
                            singleLine = true,
                            shape = RoundedCornerShape(14.dp),
                            modifier = Modifier.weight(1f)
                        )
                        OutlinedTextField(
                            value = heightText,
                            onValueChange = { heightText = it.filter { ch -> ch.isDigit() || ch == '.' }.take(6) },
                            label = { Text("Tinggi (cm)") },
                            keyboardOptions = KeyboardOptions(keyboardType = KeyboardType.Decimal),
                            singleLine = true,
                            shape = RoundedCornerShape(14.dp),
                            modifier = Modifier.weight(1f)
                        )
                    }
                }
            }

            Spacer(modifier = Modifier.height(6.dp))

            Button(
                onClick = {
                    onComplete(
                        displayName.ifBlank { "Atlet Axen" },
                        experience,
                        goal,
                        customGoal.takeIf { goal == TrainingGoal.CUSTOM && it.isNotBlank() },
                        unit,
                        weeklyDays,
                        bodyWeightText.toDoubleOrNull(),
                        heightText.toDoubleOrNull()
                    )
                },
                enabled = !isSaving,
                shape = RoundedCornerShape(999.dp),
                colors = ButtonDefaults.buttonColors(
                    containerColor = AxenVolt,
                    contentColor = AxenOnVolt
                ),
                modifier = Modifier
                    .fillMaxWidth()
                    .height(56.dp)
                    .testTag("onboarding_submit_button")
            ) {
                if (isSaving) {
                    CircularProgressIndicator(
                        modifier = Modifier.size(20.dp),
                        color = AxenOnVolt,
                        strokeWidth = 2.dp
                    )
                } else {
                    Text(
                        text = "Simpan dan Mulai",
                        style = MaterialTheme.typography.titleMedium,
                        fontWeight = FontWeight.Bold
                    )
                }
            }
        }
    }
}
