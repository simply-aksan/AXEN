package com.example.ui.profile

import androidx.compose.foundation.BorderStroke
import androidx.compose.foundation.background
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
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.foundation.text.KeyboardOptions
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.automirrored.filled.Logout
import androidx.compose.material.icons.filled.Check
import androidx.compose.material.icons.filled.DarkMode
import androidx.compose.material.icons.filled.DeleteForever
import androidx.compose.material.icons.filled.LightMode
import androidx.compose.material.icons.filled.Lock
import androidx.compose.material.icons.filled.Save
import androidx.compose.material3.AlertDialog
import androidx.compose.material3.Button
import androidx.compose.material3.ButtonDefaults
import androidx.compose.material3.CircularProgressIndicator
import androidx.compose.material3.FilterChip
import androidx.compose.material3.FilterChipDefaults
import androidx.compose.material3.HorizontalDivider
import androidx.compose.material3.Icon
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.OutlinedButton
import androidx.compose.material3.OutlinedTextField
import androidx.compose.material3.Surface
import androidx.compose.material3.Switch
import androidx.compose.material3.SwitchDefaults
import androidx.compose.material3.Text
import androidx.compose.material3.TextButton
import androidx.compose.material3.VerticalDivider
import androidx.compose.runtime.Composable
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableIntStateOf
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.input.KeyboardType
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.unit.dp
import com.example.data.model.ExperienceLevel
import com.example.data.model.TrainingGoal
import com.example.data.model.UserProfile
import com.example.data.model.WeightUnit
import com.example.ui.components.AxenAssets
import com.example.ui.components.AxenPhoto
import com.example.ui.components.AxenTagPill
import com.example.ui.theme.AxenObsidian
import com.example.ui.theme.AxenOnVolt
import com.example.ui.theme.AxenVolt
import com.example.ui.theme.JetBrainsMonoFamily
import java.util.Locale

@OptIn(ExperimentalLayoutApi::class)
@Composable
fun ProfilScreen(
    profile: UserProfile?,
    userEmail: String?,
    totalSessionsCount: Int,
    totalTemplatesCount: Int,
    isBusy: Boolean,
    onSaveProfile: (
        displayName: String,
        experienceLevel: ExperienceLevel,
        trainingGoal: TrainingGoal,
        customGoal: String?,
        preferredUnit: WeightUnit,
        weeklyTargetDays: Int,
        bodyWeightKg: Double?,
        heightCm: Double?,
        darkThemeEnabled: Boolean
    ) -> Unit,
    onToggleDarkTheme: (Boolean) -> Unit,
    onSignOut: () -> Unit,
    onDeleteAllData: () -> Unit
) {
    var displayName by remember { mutableStateOf(profile?.displayName.orEmpty()) }
    var experience by remember { mutableStateOf(profile?.experienceEnum ?: ExperienceLevel.BEGINNER) }
    var goal by remember { mutableStateOf(profile?.goalEnum ?: TrainingGoal.STRENGTH) }
    var customGoal by remember { mutableStateOf(profile?.customGoal.orEmpty()) }
    var unit by remember { mutableStateOf(profile?.unitEnum ?: WeightUnit.KG) }
    var weeklyDays by remember { mutableIntStateOf((profile?.weeklyTargetDays ?: 3L).toInt().coerceIn(1, 7)) }
    var bodyWeightText by remember { mutableStateOf(profile?.bodyWeightKg?.toString().orEmpty()) }
    var heightText by remember { mutableStateOf(profile?.heightCm?.toString().orEmpty()) }
    var darkThemeEnabled by remember { mutableStateOf(profile?.darkThemeEnabled ?: true) }

    var showSignOutDialog by remember { mutableStateOf(false) }
    var showDeleteAllDialog by remember { mutableStateOf(false) }

    LaunchedEffect(profile) {
        if (profile != null) {
            displayName = profile.displayName
            experience = profile.experienceEnum
            goal = profile.goalEnum
            customGoal = profile.customGoal.orEmpty()
            unit = profile.unitEnum
            weeklyDays = profile.weeklyTargetDays.toInt().coerceIn(1, 7)
            bodyWeightText = profile.bodyWeightKg?.toString().orEmpty()
            heightText = profile.heightCm?.toString().orEmpty()
            darkThemeEnabled = profile.darkThemeEnabled
        }
    }

    val chipColors = FilterChipDefaults.filterChipColors(
        selectedContainerColor = AxenVolt,
        selectedLabelColor = AxenOnVolt,
        selectedLeadingIconColor = AxenOnVolt
    )

    val formattedWeight = remember(bodyWeightText) {
        val w = bodyWeightText.toDoubleOrNull()
        if (w == null) "--" else if (w % 1.0 == 0.0) "${w.toInt()} kg" else String.format(Locale.US, "%.1f kg", w)
    }
    val formattedHeight = remember(heightText) {
        val h = heightText.toDoubleOrNull()
        if (h == null) "--" else "${h.toInt()} cm"
    }

    LazyColumn(
        modifier = Modifier
            .fillMaxSize()
            .background(MaterialTheme.colorScheme.background),
        contentPadding = PaddingValues(horizontal = 20.dp, vertical = 18.dp),
        verticalArrangement = Arrangement.spacedBy(16.dp)
    ) {
        // Reference 2 Centered Profile Header with Glowing Volt-Lime Avatar Ring
        item {
            Column(
                modifier = Modifier.fillMaxWidth(),
                horizontalAlignment = Alignment.CenterHorizontally,
                verticalArrangement = Arrangement.spacedBy(10.dp)
            ) {
                Text(
                    text = "PROFIL",
                    style = MaterialTheme.typography.labelSmall,
                    color = MaterialTheme.colorScheme.onSurfaceVariant
                )

                // Avatar wrapped in dual Volt-Lime ring border
                Box(
                    contentAlignment = Alignment.Center,
                    modifier = Modifier
                        .size(116.dp)
                        .clip(CircleShape)
                        .background(AxenVolt.copy(alpha = 0.22f))
                        .padding(5.dp)
                ) {
                    Surface(
                        shape = CircleShape,
                        border = BorderStroke(3.5.dp, AxenVolt),
                        modifier = Modifier.fillMaxSize()
                    ) {
                        AxenPhoto(
                            resId = AxenAssets.profileAvatar,
                            contentDescription = "Foto profil atlet AXEN",
                            modifier = Modifier.fillMaxSize()
                        )
                    }
                }

                Column(
                    horizontalAlignment = Alignment.CenterHorizontally,
                    verticalArrangement = Arrangement.spacedBy(3.dp)
                ) {
                    Text(
                        text = displayName.ifBlank { "Atlet AXEN" },
                        style = MaterialTheme.typography.headlineSmall,
                        fontWeight = FontWeight.Bold,
                        color = MaterialTheme.colorScheme.onBackground,
                        textAlign = TextAlign.Center
                    )
                    Text(
                        text = userEmail?.ifBlank { goal.labelId } ?: goal.labelId,
                        style = MaterialTheme.typography.bodySmall,
                        color = MaterialTheme.colorScheme.onSurfaceVariant,
                        textAlign = TextAlign.Center
                    )
                }

                Row(horizontalArrangement = Arrangement.spacedBy(8.dp)) {
                    AxenTagPill(
                        text = "$totalSessionsCount sesi selesai",
                        containerColor = AxenVolt,
                        contentColor = AxenOnVolt
                    )
                    AxenTagPill(text = "$totalTemplatesCount rencana")
                }
            }
        }

        // Reference 2 3-Column Metric Bar (Weight | Height | Target/Mgg)
        item {
            Surface(
                color = MaterialTheme.colorScheme.surface,
                shape = RoundedCornerShape(24.dp),
                border = BorderStroke(1.dp, MaterialTheme.colorScheme.outline.copy(alpha = 0.55f)),
                modifier = Modifier.fillMaxWidth()
            ) {
                Row(
                    modifier = Modifier
                        .fillMaxWidth()
                        .padding(vertical = 18.dp, horizontal = 12.dp),
                    verticalAlignment = Alignment.CenterVertically
                ) {
                    ProfileStatColumn(
                        value = formattedWeight,
                        label = "Berat",
                        modifier = Modifier.weight(1f)
                    )
                    VerticalDivider(
                        modifier = Modifier.height(34.dp),
                        color = MaterialTheme.colorScheme.outline.copy(alpha = 0.45f)
                    )
                    ProfileStatColumn(
                        value = formattedHeight,
                        label = "Tinggi",
                        modifier = Modifier.weight(1f)
                    )
                    VerticalDivider(
                        modifier = Modifier.height(34.dp),
                        color = MaterialTheme.colorScheme.outline.copy(alpha = 0.45f)
                    )
                    ProfileStatColumn(
                        value = "${weeklyDays}x",
                        label = "Target / Mgg",
                        modifier = Modifier.weight(1f)
                    )
                }
            }
        }

        // Dark / Light Editorial Mode Toggle Card
        item {
            Surface(
                color = MaterialTheme.colorScheme.surface,
                shape = RoundedCornerShape(24.dp),
                border = BorderStroke(1.dp, MaterialTheme.colorScheme.outline.copy(alpha = 0.55f)),
                modifier = Modifier.fillMaxWidth()
            ) {
                Row(
                    modifier = Modifier
                        .fillMaxWidth()
                        .padding(horizontal = 18.dp, vertical = 14.dp),
                    verticalAlignment = Alignment.CenterVertically,
                    horizontalArrangement = Arrangement.SpaceBetween
                ) {
                    Row(
                        verticalAlignment = Alignment.CenterVertically,
                        horizontalArrangement = Arrangement.spacedBy(12.dp),
                        modifier = Modifier.weight(1f)
                    ) {
                        Surface(
                            color = AxenVolt,
                            shape = CircleShape,
                            modifier = Modifier.size(40.dp)
                        ) {
                            Box(contentAlignment = Alignment.Center) {
                                Icon(
                                    imageVector = if (darkThemeEnabled) Icons.Filled.DarkMode else Icons.Filled.LightMode,
                                    contentDescription = "Mode tampilan",
                                    tint = AxenOnVolt,
                                    modifier = Modifier.size(20.dp)
                                )
                            }
                        }
                        Column(verticalArrangement = Arrangement.spacedBy(2.dp)) {
                            Text(
                                text = if (darkThemeEnabled) "Mode Gelap Obsidian" else "Mode Terang Alabaster",
                                style = MaterialTheme.typography.titleSmall,
                                fontWeight = FontWeight.Bold,
                                color = MaterialTheme.colorScheme.onSurface
                            )
                            Text(
                                text = "Ganti tampilan gelap atau terang kapan saja",
                                style = MaterialTheme.typography.bodySmall,
                                color = MaterialTheme.colorScheme.onSurfaceVariant
                            )
                        }
                    }
                    Switch(
                        checked = darkThemeEnabled,
                        onCheckedChange = { enabled ->
                            darkThemeEnabled = enabled
                            onToggleDarkTheme(enabled)
                        },
                        colors = SwitchDefaults.colors(
                            checkedThumbColor = AxenObsidian,
                            checkedTrackColor = AxenVolt
                        ),
                        modifier = Modifier.testTag("profile_theme_switch")
                    )
                }
            }
        }

        // Training Preferences Form
        item {
            Surface(
                color = MaterialTheme.colorScheme.surface,
                shape = RoundedCornerShape(26.dp),
                border = BorderStroke(1.dp, MaterialTheme.colorScheme.outline.copy(alpha = 0.55f)),
                modifier = Modifier.fillMaxWidth()
            ) {
                Column(
                    modifier = Modifier.padding(18.dp),
                    verticalArrangement = Arrangement.spacedBy(16.dp)
                ) {
                    Text(
                        text = "DATA LATIHAN PRIBADI",
                        style = MaterialTheme.typography.labelSmall,
                        fontWeight = FontWeight.Bold,
                        color = MaterialTheme.colorScheme.onSurfaceVariant
                    )

                    OutlinedTextField(
                        value = displayName,
                        onValueChange = { displayName = it.take(60) },
                        label = { Text("Nama tampilan") },
                        singleLine = true,
                        shape = RoundedCornerShape(16.dp),
                        modifier = Modifier
                            .fillMaxWidth()
                            .testTag("profile_name_input")
                    )

                    Column(verticalArrangement = Arrangement.spacedBy(8.dp)) {
                        Text(
                            text = "Satuan Beban",
                            style = MaterialTheme.typography.titleSmall,
                            fontWeight = FontWeight.SemiBold,
                            color = MaterialTheme.colorScheme.onSurface
                        )
                        Row(horizontalArrangement = Arrangement.spacedBy(10.dp)) {
                            WeightUnit.entries.forEach { option ->
                                FilterChip(
                                    selected = unit == option,
                                    onClick = { unit = option },
                                    colors = chipColors,
                                    shape = RoundedCornerShape(999.dp),
                                    label = { Text(option.labelId) },
                                    leadingIcon = if (unit == option) {
                                        { Icon(Icons.Filled.Check, contentDescription = null, modifier = Modifier.size(16.dp)) }
                                    } else null,
                                    modifier = Modifier.testTag("profile_unit_${option.name.lowercase()}")
                                )
                            }
                        }
                    }

                    Column(verticalArrangement = Arrangement.spacedBy(8.dp)) {
                        Text(
                            text = "Pengalaman Latihan",
                            style = MaterialTheme.typography.titleSmall,
                            fontWeight = FontWeight.SemiBold,
                            color = MaterialTheme.colorScheme.onSurface
                        )
                        FlowRow(
                            horizontalArrangement = Arrangement.spacedBy(8.dp),
                            verticalArrangement = Arrangement.spacedBy(6.dp)
                        ) {
                            ExperienceLevel.entries.forEach { level ->
                                FilterChip(
                                    selected = experience == level,
                                    onClick = { experience = level },
                                    colors = chipColors,
                                    shape = RoundedCornerShape(999.dp),
                                    label = { Text(level.labelId) }
                                )
                            }
                        }
                    }

                    Column(verticalArrangement = Arrangement.spacedBy(8.dp)) {
                        Text(
                            text = "Fokus Tujuan",
                            style = MaterialTheme.typography.titleSmall,
                            fontWeight = FontWeight.SemiBold,
                            color = MaterialTheme.colorScheme.onSurface
                        )
                        FlowRow(
                            horizontalArrangement = Arrangement.spacedBy(8.dp),
                            verticalArrangement = Arrangement.spacedBy(6.dp)
                        ) {
                            TrainingGoal.entries.forEach { option ->
                                FilterChip(
                                    selected = goal == option,
                                    onClick = { goal = option },
                                    colors = chipColors,
                                    shape = RoundedCornerShape(999.dp),
                                    label = { Text(option.labelId) }
                                )
                            }
                        }
                        if (goal == TrainingGoal.CUSTOM) {
                            OutlinedTextField(
                                value = customGoal,
                                onValueChange = { customGoal = it.take(120) },
                                label = { Text("Tulis tujuan pribadi") },
                                singleLine = true,
                                shape = RoundedCornerShape(16.dp),
                                modifier = Modifier.fillMaxWidth()
                            )
                        }
                    }

                    Column(verticalArrangement = Arrangement.spacedBy(8.dp)) {
                        Text(
                            text = "Target Hari Latihan per Minggu",
                            style = MaterialTheme.typography.titleSmall,
                            fontWeight = FontWeight.SemiBold,
                            color = MaterialTheme.colorScheme.onSurface
                        )
                        FlowRow(
                            horizontalArrangement = Arrangement.spacedBy(8.dp),
                            verticalArrangement = Arrangement.spacedBy(6.dp)
                        ) {
                            (1..7).forEach { dayCount ->
                                FilterChip(
                                    selected = weeklyDays == dayCount,
                                    onClick = { weeklyDays = dayCount },
                                    colors = chipColors,
                                    shape = RoundedCornerShape(999.dp),
                                    label = { Text("$dayCount hari") }
                                )
                            }
                        }
                    }

                    Row(
                        modifier = Modifier.fillMaxWidth(),
                        horizontalArrangement = Arrangement.spacedBy(12.dp)
                    ) {
                        OutlinedTextField(
                            value = bodyWeightText,
                            onValueChange = { input ->
                                if (input.isEmpty() || input.matches(Regex("^\\d{0,3}(\\.\\d{0,1})?$"))) {
                                    bodyWeightText = input
                                }
                            },
                            label = { Text("Berat (kg)") },
                            singleLine = true,
                            shape = RoundedCornerShape(16.dp),
                            keyboardOptions = KeyboardOptions(keyboardType = KeyboardType.Decimal),
                            modifier = Modifier.weight(1f)
                        )
                        OutlinedTextField(
                            value = heightText,
                            onValueChange = { input ->
                                if (input.isEmpty() || input.matches(Regex("^\\d{0,3}(\\.\\d{0,1})?$"))) {
                                    heightText = input
                                }
                            },
                            label = { Text("Tinggi (cm)") },
                            singleLine = true,
                            shape = RoundedCornerShape(16.dp),
                            keyboardOptions = KeyboardOptions(keyboardType = KeyboardType.Decimal),
                            modifier = Modifier.weight(1f)
                        )
                    }

                    Button(
                        onClick = {
                            onSaveProfile(
                                displayName.trim().ifBlank { "Atlet AXEN" },
                                experience,
                                goal,
                                customGoal.trim().takeIf { goal == TrainingGoal.CUSTOM && it.isNotEmpty() },
                                unit,
                                weeklyDays,
                                bodyWeightText.toDoubleOrNull()?.takeIf { it in 20.0..300.0 },
                                heightText.toDoubleOrNull()?.takeIf { it in 80.0..260.0 },
                                darkThemeEnabled
                            )
                        },
                        enabled = !isBusy,
                        shape = RoundedCornerShape(999.dp),
                        colors = ButtonDefaults.buttonColors(
                            containerColor = AxenVolt,
                            contentColor = AxenOnVolt
                        ),
                        modifier = Modifier
                            .fillMaxWidth()
                            .height(54.dp)
                            .testTag("profile_save_button")
                    ) {
                        if (isBusy) {
                            CircularProgressIndicator(
                                modifier = Modifier.size(18.dp),
                                strokeWidth = 2.dp,
                                color = AxenOnVolt
                            )
                            Spacer(modifier = Modifier.width(8.dp))
                        } else {
                            Icon(Icons.Filled.Save, contentDescription = null, modifier = Modifier.size(18.dp))
                            Spacer(modifier = Modifier.width(8.dp))
                        }
                        Text("Simpan Perubahan", fontWeight = FontWeight.Bold)
                    }
                }
            }
        }

        // Privacy & Data Ownership Card
        item {
            Surface(
                color = MaterialTheme.colorScheme.surface,
                shape = RoundedCornerShape(24.dp),
                border = BorderStroke(1.dp, MaterialTheme.colorScheme.outline.copy(alpha = 0.55f)),
                modifier = Modifier.fillMaxWidth()
            ) {
                Column(
                    modifier = Modifier.padding(18.dp),
                    verticalArrangement = Arrangement.spacedBy(12.dp)
                ) {
                    Row(
                        verticalAlignment = Alignment.CenterVertically,
                        horizontalArrangement = Arrangement.spacedBy(8.dp)
                    ) {
                        Icon(
                            imageVector = Icons.Filled.Lock,
                            contentDescription = "Privasi data",
                            tint = MaterialTheme.colorScheme.primary,
                            modifier = Modifier.size(18.dp)
                        )
                        Text(
                            text = "PRIVASI & KENDALI DATA",
                            style = MaterialTheme.typography.labelSmall,
                            fontWeight = FontWeight.Bold,
                            color = MaterialTheme.colorScheme.onSurfaceVariant
                        )
                    }
                    Text(
                        text = "Semua catatan latihan, template, dan rekor pribadi Anda tersimpan secara privat di akun Firebase Anda. AXEN tidak membagikan data latihan Anda ke umpan publik atau pihak lain. Fitur AI bersifat opsional dan bukan pengganti tenaga medis.",
                        style = MaterialTheme.typography.bodySmall,
                        color = MaterialTheme.colorScheme.onSurfaceVariant
                    )

                    HorizontalDivider(color = MaterialTheme.colorScheme.outline.copy(alpha = 0.45f))

                    OutlinedButton(
                        onClick = { showSignOutDialog = true },
                        enabled = !isBusy,
                        shape = RoundedCornerShape(999.dp),
                        modifier = Modifier
                            .fillMaxWidth()
                            .height(50.dp)
                            .testTag("profile_sign_out_button")
                    ) {
                        Icon(
                            imageVector = Icons.AutoMirrored.Filled.Logout,
                            contentDescription = null,
                            modifier = Modifier.size(18.dp)
                        )
                        Spacer(modifier = Modifier.width(8.dp))
                        Text("Keluar dari Akun", fontWeight = FontWeight.SemiBold)
                    }

                    OutlinedButton(
                        onClick = { showDeleteAllDialog = true },
                        enabled = !isBusy,
                        shape = RoundedCornerShape(999.dp),
                        border = BorderStroke(1.dp, MaterialTheme.colorScheme.error.copy(alpha = 0.65f)),
                        colors = ButtonDefaults.outlinedButtonColors(
                            contentColor = MaterialTheme.colorScheme.error
                        ),
                        modifier = Modifier
                            .fillMaxWidth()
                            .height(50.dp)
                            .testTag("profile_delete_all_button")
                    ) {
                        Icon(
                            imageVector = Icons.Filled.DeleteForever,
                            contentDescription = null,
                            modifier = Modifier.size(18.dp)
                        )
                        Spacer(modifier = Modifier.width(8.dp))
                        Text("Hapus Seluruh Data Latihan", fontWeight = FontWeight.SemiBold)
                    }
                }
            }
        }

        item {
            Spacer(modifier = Modifier.height(12.dp))
        }
    }

    if (showSignOutDialog) {
        AlertDialog(
            onDismissRequest = { showSignOutDialog = false },
            shape = RoundedCornerShape(26.dp),
            title = { Text("Keluar dari AXEN?", fontWeight = FontWeight.Bold) },
            text = {
                Text("Data latihan yang sudah tersimpan akan tetap aman di akun Google Anda saat Anda masuk kembali.")
            },
            confirmButton = {
                Button(
                    onClick = {
                        showSignOutDialog = false
                        onSignOut()
                    },
                    shape = RoundedCornerShape(999.dp),
                    colors = ButtonDefaults.buttonColors(
                        containerColor = AxenVolt,
                        contentColor = AxenOnVolt
                    ),
                    modifier = Modifier.testTag("confirm_sign_out_button")
                ) {
                    Text("Keluar", fontWeight = FontWeight.Bold)
                }
            },
            dismissButton = {
                TextButton(onClick = { showSignOutDialog = false }) {
                    Text("Batal")
                }
            }
        )
    }

    if (showDeleteAllDialog) {
        AlertDialog(
            onDismissRequest = { showDeleteAllDialog = false },
            shape = RoundedCornerShape(26.dp),
            title = { Text("Hapus seluruh data latihan?", fontWeight = FontWeight.Bold) },
            text = {
                Text("Tindakan ini akan menghapus semua rencana latihan, riwayat sesi, rekor pribadi, dan gerakan kustom Anda secara permanen. Tindakan ini tidak dapat dibatalkan.")
            },
            confirmButton = {
                Button(
                    onClick = {
                        showDeleteAllDialog = false
                        onDeleteAllData()
                    },
                    shape = RoundedCornerShape(999.dp),
                    colors = ButtonDefaults.buttonColors(
                        containerColor = MaterialTheme.colorScheme.error,
                        contentColor = MaterialTheme.colorScheme.onError
                    ),
                    modifier = Modifier.testTag("confirm_delete_all_button")
                ) {
                    Text("Hapus Permanen", fontWeight = FontWeight.Bold)
                }
            },
            dismissButton = {
                TextButton(onClick = { showDeleteAllDialog = false }) {
                    Text("Batal")
                }
            }
        )
    }
}

@Composable
private fun ProfileStatColumn(
    value: String,
    label: String,
    modifier: Modifier = Modifier
) {
    Column(
        modifier = modifier,
        horizontalAlignment = Alignment.CenterHorizontally,
        verticalArrangement = Arrangement.spacedBy(2.dp)
    ) {
        Text(
            text = value,
            style = MaterialTheme.typography.titleMedium.copy(
                fontFamily = JetBrainsMonoFamily,
                fontWeight = FontWeight.Bold
            ),
            color = MaterialTheme.colorScheme.onSurface
        )
        Text(
            text = label,
            style = MaterialTheme.typography.labelSmall,
            color = MaterialTheme.colorScheme.onSurfaceVariant
        )
    }
}
