package com.example.ui

import androidx.activity.compose.BackHandler
import androidx.compose.animation.animateColorAsState
import androidx.compose.foundation.BorderStroke
import androidx.compose.foundation.background
import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.BoxWithConstraints
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.WindowInsets
import androidx.compose.foundation.layout.fillMaxHeight
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.navigationBarsPadding
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.safeDrawing
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.layout.widthIn
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.FitnessCenter
import androidx.compose.material.icons.filled.Home
import androidx.compose.material.icons.filled.Person
import androidx.compose.material.icons.filled.PlayArrow
import androidx.compose.material.icons.filled.ShowChart
import androidx.compose.material.icons.outlined.FitnessCenter
import androidx.compose.material.icons.outlined.Home
import androidx.compose.material.icons.outlined.Person
import androidx.compose.material.icons.outlined.PlayArrow
import androidx.compose.material.icons.outlined.ShowChart
import androidx.compose.material3.AlertDialog
import androidx.compose.material3.Badge
import androidx.compose.material3.BadgedBox
import androidx.compose.material3.CircularProgressIndicator
import androidx.compose.material3.HorizontalDivider
import androidx.compose.material3.Icon
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.NavigationRail
import androidx.compose.material3.NavigationRailItem
import androidx.compose.material3.NavigationRailItemDefaults
import androidx.compose.material3.Scaffold
import androidx.compose.material3.SnackbarHost
import androidx.compose.material3.SnackbarHostState
import androidx.compose.material3.Surface
import androidx.compose.material3.Text
import androidx.compose.material3.TextButton
import androidx.compose.material3.minimumInteractiveComponentSize
import androidx.compose.runtime.Composable
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.rememberCoroutineScope
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.luminance
import androidx.compose.ui.graphics.vector.ImageVector
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.unit.dp
import androidx.credentials.CredentialManager
import androidx.lifecycle.compose.collectAsStateWithLifecycle
import androidx.lifecycle.viewmodel.compose.viewModel
import com.example.core.signOutUser
import com.example.data.model.StrengthMath
import com.example.data.model.WeightUnit
import com.example.data.model.WorkoutSession
import com.example.data.model.WorkoutTemplate
import com.example.ui.ai.AiLabScreen
import com.example.ui.components.AxenAssets
import com.example.ui.components.AxenErrorBanner
import com.example.ui.components.AxenPhoto
import com.example.ui.home.BerandaScreen
import com.example.ui.onboarding.OnboardingScreen
import com.example.ui.profile.ProfilScreen
import com.example.ui.progress.ProgresScreen
import com.example.ui.theme.AxenCoralProgress
import com.example.ui.theme.AxenGraphite
import com.example.ui.theme.AxenInkWhite
import com.example.ui.theme.AxenObsidian
import com.example.ui.theme.AxenOnVolt
import com.example.ui.theme.AxenVolt
import com.example.ui.train.LatihanScreen
import com.example.ui.train.TemplateEditorScreen
import com.example.ui.workout.MulaiWorkoutTabScreen
import com.example.viewmodel.AxenAiViewModel
import com.example.viewmodel.AxenMainViewModel
import com.example.viewmodel.DataUiState

enum class AxenTab(
    val route: String,
    val label: String,
    val selectedIcon: ImageVector,
    val unselectedIcon: ImageVector
) {
    BERANDA("beranda", "Beranda", Icons.Filled.Home, Icons.Outlined.Home),
    LATIHAN("latihan", "Latihan", Icons.Filled.FitnessCenter, Icons.Outlined.FitnessCenter),
    MULAI("mulai", "Mulai", Icons.Filled.PlayArrow, Icons.Outlined.PlayArrow),
    PROGRES("progres", "Progres", Icons.Filled.ShowChart, Icons.Outlined.ShowChart),
    PROFIL("profil", "Profil", Icons.Filled.Person, Icons.Outlined.Person)
}

@Composable
fun AuthenticatedAxenApp(
    currentUserId: String,
    initialDisplayName: String,
    userEmail: String?,
    onDarkThemeChanged: (Boolean) -> Unit
) {
    val mainViewModel: AxenMainViewModel = viewModel(
        key = "main_$currentUserId",
        factory = AxenMainViewModel.provideFactory(currentUserId)
    )
    val aiViewModel: AxenAiViewModel = viewModel(
        key = "ai_$currentUserId",
        factory = AxenAiViewModel.provideFactory()
    )

    val profileState by mainViewModel.profileState.collectAsStateWithLifecycle()
    val templatesState by mainViewModel.templatesState.collectAsStateWithLifecycle()
    val sessionsState by mainViewModel.sessionsState.collectAsStateWithLifecycle()
    val recordsState by mainViewModel.personalRecordsState.collectAsStateWithLifecycle()
    val allExercises by mainViewModel.allExercises.collectAsStateWithLifecycle()
    val activeWorkout by mainViewModel.activeWorkout.collectAsStateWithLifecycle()
    val restTimer by mainViewModel.restTimer.collectAsStateWithLifecycle()
    val finishedSummary by mainViewModel.finishedSummary.collectAsStateWithLifecycle()
    val snackbarMessage by mainViewModel.snackbarMessage.collectAsStateWithLifecycle()
    val isBusy by mainViewModel.isBusy.collectAsStateWithLifecycle()

    val chatMessages by aiViewModel.chatMessages.collectAsStateWithLifecycle()
    val chatLoading by aiViewModel.chatLoading.collectAsStateWithLifecycle()
    val chatError by aiViewModel.chatError.collectAsStateWithLifecycle()
    val searchGroundingEnabled by aiViewModel.searchGroundingEnabled.collectAsStateWithLifecycle()
    val planDraftState by aiViewModel.planDraftState.collectAsStateWithLifecycle()
    val historySummaryState by aiViewModel.historySummaryState.collectAsStateWithLifecycle()
    val imageAnalysisState by aiViewModel.imageAnalysisState.collectAsStateWithLifecycle()
    val videoAnalysisState by aiViewModel.videoAnalysisState.collectAsStateWithLifecycle()
    val selectedResolution by aiViewModel.selectedResolution.collectAsStateWithLifecycle()
    val imageGenState by aiViewModel.imageGenState.collectAsStateWithLifecycle()

    val snackbarHostState = remember { SnackbarHostState() }
    val context = LocalContext.current
    val scope = rememberCoroutineScope()
    val credentialManager = remember(context) { CredentialManager.create(context) }

    var currentTab by remember { mutableStateOf(AxenTab.BERANDA) }
    var editingTemplate by remember { mutableStateOf<WorkoutTemplate?>(null) }
    var showTemplateEditor by remember { mutableStateOf(false) }
    var showAiLab by remember { mutableStateOf(false) }
    var inspectedHomeSession by remember { mutableStateOf<WorkoutSession?>(null) }

    LaunchedEffect(snackbarMessage) {
        val msg = snackbarMessage
        if (!msg.isNullOrBlank()) {
            snackbarHostState.showSnackbar(msg)
            mainViewModel.clearSnackbar()
        }
    }

    val profile = (profileState as? DataUiState.Success)?.data
    LaunchedEffect(profile?.darkThemeEnabled) {
        profile?.darkThemeEnabled?.let(onDarkThemeChanged)
    }

    when (val pState = profileState) {
        DataUiState.Loading -> {
            Box(
                modifier = Modifier
                    .fillMaxSize()
                    .background(MaterialTheme.colorScheme.background),
                contentAlignment = Alignment.Center
            ) {
                Column(
                    horizontalAlignment = Alignment.CenterHorizontally,
                    verticalArrangement = Arrangement.spacedBy(12.dp)
                ) {
                    CircularProgressIndicator(color = AxenVolt)
                    Text(
                        text = "Memuat data latihan AXEN...",
                        style = MaterialTheme.typography.bodyMedium,
                        color = MaterialTheme.colorScheme.onSurfaceVariant
                    )
                }
            }
            return
        }

        is DataUiState.Error -> {
            Box(
                modifier = Modifier
                    .fillMaxSize()
                    .background(MaterialTheme.colorScheme.background)
                    .padding(24.dp),
                contentAlignment = Alignment.Center
            ) {
                AxenErrorBanner(
                    message = pState.message,
                    actionLabel = "Keluar",
                    onAction = { signOutUser(credentialManager, scope) }
                )
            }
            return
        }

        is DataUiState.Success -> {
            if (pState.data == null || !pState.data.onboardingDone) {
                OnboardingScreen(
                    initialDisplayName = pState.data?.displayName?.ifBlank { initialDisplayName }
                        ?: initialDisplayName,
                    isSaving = isBusy,
                    onComplete = { displayName, exp, goal, customGoal, unit, weeklyDays, weightKg, heightCm ->
                        mainViewModel.saveProfile(
                            displayName = displayName,
                            experienceLevel = exp,
                            trainingGoal = goal,
                            customGoal = customGoal,
                            preferredUnit = unit,
                            weeklyTargetDays = weeklyDays,
                            bodyWeightKg = weightKg,
                            heightCm = heightCm,
                            darkThemeEnabled = true,
                            onboardingDone = true
                        )
                    }
                )
                return
            }
        }
    }

    val templates = (templatesState as? DataUiState.Success)?.data.orEmpty()
    val sessions = (sessionsState as? DataUiState.Success)?.data.orEmpty()
    val records = (recordsState as? DataUiState.Success)?.data.orEmpty()
    val unit = profile?.unitEnum ?: WeightUnit.KG

    // Full-screen secondary overlays
    if (showTemplateEditor) {
        TemplateEditorScreen(
            existingTemplate = editingTemplate,
            allExercises = allExercises,
            isSaving = isBusy,
            onNavigateBack = {
                showTemplateEditor = false
                editingTemplate = null
            },
            onSave = { existingId, name, desc, days, exercises ->
                mainViewModel.saveTemplate(
                    existingId = existingId,
                    name = name,
                    description = desc,
                    scheduledDays = days,
                    exercises = exercises,
                    onSaved = {
                        showTemplateEditor = false
                        editingTemplate = null
                    }
                )
            }
        )
        return
    }

    if (showAiLab) {
        AiLabScreen(
            profile = profile,
            chatMessages = chatMessages,
            chatLoading = chatLoading,
            chatError = chatError,
            searchGroundingEnabled = searchGroundingEnabled,
            planDraftState = planDraftState,
            imageAnalysisState = imageAnalysisState,
            videoAnalysisState = videoAnalysisState,
            selectedResolution = selectedResolution,
            imageGenState = imageGenState,
            onNavigateBack = { showAiLab = false },
            onToggleSearchGrounding = aiViewModel::toggleSearchGrounding,
            onSendChatMessage = aiViewModel::sendChatMessage,
            onClearChat = aiViewModel::clearChatHistory,
            onGeneratePlanDraft = aiViewModel::generatePlanDraft,
            onSavePlanDraftAsTemplate = { draft ->
                mainViewModel.saveTemplate(
                    existingId = null,
                    name = draft.name,
                    description = draft.description,
                    scheduledDays = draft.scheduledDays,
                    exercises = draft.exercises,
                    onSaved = {
                        showAiLab = false
                        currentTab = AxenTab.LATIHAN
                    }
                )
            },
            onAnalyzeImage = aiViewModel::analyzeImage,
            onAnalyzeVideo = aiViewModel::analyzeVideo,
            onSelectResolution = aiViewModel::selectImageResolution,
            onGenerateVisual = aiViewModel::generateVisual
        )
        return
    }

    if (currentTab != AxenTab.BERANDA) {
        BackHandler {
            currentTab = AxenTab.BERANDA
        }
    }

    BoxWithConstraints(modifier = Modifier.fillMaxSize()) {
        val useRail = maxWidth >= 600.dp

        Scaffold(
            containerColor = MaterialTheme.colorScheme.background,
            contentWindowInsets = WindowInsets.safeDrawing,
            snackbarHost = { SnackbarHost(hostState = snackbarHostState) },
            bottomBar = {
                if (!useRail) {
                    FloatingPillBottomBar(
                        currentTab = currentTab,
                        hasActiveWorkout = activeWorkout != null,
                        onSelectTab = { currentTab = it }
                    )
                }
            }
        ) { innerPadding ->
            Row(
                modifier = Modifier
                    .fillMaxSize()
                    .padding(innerPadding)
            ) {
                if (useRail) {
                    NavigationRail(
                        containerColor = MaterialTheme.colorScheme.surface,
                        modifier = Modifier.fillMaxHeight()
                    ) {
                        Spacer(modifier = Modifier.height(14.dp))
                        AxenTab.entries.forEach { tab ->
                            val selected = currentTab == tab
                            NavigationRailItem(
                                selected = selected,
                                onClick = { currentTab = tab },
                                colors = NavigationRailItemDefaults.colors(
                                    selectedIconColor = AxenOnVolt,
                                    selectedTextColor = MaterialTheme.colorScheme.onBackground,
                                    indicatorColor = AxenVolt,
                                    unselectedIconColor = MaterialTheme.colorScheme.onSurfaceVariant,
                                    unselectedTextColor = MaterialTheme.colorScheme.onSurfaceVariant
                                ),
                                icon = {
                                    TabIconWithActiveBadge(
                                        tab = tab,
                                        selected = selected,
                                        hasActiveWorkout = activeWorkout != null,
                                        tint = if (selected) AxenOnVolt else MaterialTheme.colorScheme.onSurfaceVariant
                                    )
                                },
                                label = { Text(tab.label, style = MaterialTheme.typography.labelSmall) },
                                modifier = Modifier.testTag("nav_rail_${tab.route}")
                            )
                        }
                    }
                }

                Box(
                    modifier = Modifier
                        .weight(1f)
                        .fillMaxHeight(),
                    contentAlignment = Alignment.TopCenter
                ) {
                    Box(
                        modifier = Modifier
                            .fillMaxHeight()
                            .fillMaxWidth()
                            .widthIn(max = 840.dp)
                    ) {
                        when (currentTab) {
                            AxenTab.BERANDA -> BerandaScreen(
                                profile = profile,
                                templates = templates,
                                sessions = sessions,
                                activeWorkout = activeWorkout,
                                onStartFromTemplate = { tpl ->
                                    mainViewModel.startWorkoutFromTemplate(tpl) {
                                        currentTab = AxenTab.MULAI
                                    }
                                },
                                onStartEmptyWorkout = {
                                    mainViewModel.startEmptyWorkout {
                                        currentTab = AxenTab.MULAI
                                    }
                                },
                                onResumeActiveWorkout = { currentTab = AxenTab.MULAI },
                                onOpenTemplatesTab = { currentTab = AxenTab.LATIHAN },
                                onOpenAiLab = { showAiLab = true },
                                onInspectSession = { inspectedHomeSession = it }
                            )

                            AxenTab.LATIHAN -> LatihanScreen(
                                templates = templates,
                                exercises = allExercises,
                                onCreateTemplate = {
                                    editingTemplate = null
                                    showTemplateEditor = true
                                },
                                onEditTemplate = { tpl ->
                                    editingTemplate = tpl
                                    showTemplateEditor = true
                                },
                                onDeleteTemplate = mainViewModel::deleteTemplate,
                                onStartTemplate = { tpl ->
                                    mainViewModel.startWorkoutFromTemplate(tpl) {
                                        currentTab = AxenTab.MULAI
                                    }
                                },
                                onAdoptStarterPreset = mainViewModel::adoptStarterPreset,
                                onAddCustomExercise = { name, muscle, equip, pattern, desc ->
                                    mainViewModel.addCustomExercise(name, muscle, equip, pattern, desc)
                                }
                            )

                            AxenTab.MULAI -> MulaiWorkoutTabScreen(
                                activeWorkout = activeWorkout,
                                templates = templates,
                                allExercises = allExercises,
                                restTimer = restTimer,
                                unit = unit,
                                isBusy = isBusy,
                                finishedSummary = finishedSummary,
                                getPreviousHint = mainViewModel::getPreviousRecordHint,
                                onStartFromTemplate = { tpl -> mainViewModel.startWorkoutFromTemplate(tpl) },
                                onStartEmptyWorkout = { mainViewModel.startEmptyWorkout() },
                                onUpdateTitle = mainViewModel::updateSessionTitle,
                                onUpdateNotes = mainViewModel::updateSessionNotes,
                                onTogglePauseResume = mainViewModel::togglePauseResumeSession,
                                onAddExercise = mainViewModel::addExerciseToActiveSession,
                                onRemoveExercise = mainViewModel::removeExerciseFromActiveSession,
                                onAddSet = mainViewModel::addSetToExercise,
                                onRemoveSet = mainViewModel::removeSetFromExercise,
                                onUpdateSet = { exIdx, setIdx, wKg, reps ->
                                    mainViewModel.updateSetValues(exIdx, setIdx, wKg, reps)
                                },
                                onToggleSetComplete = mainViewModel::toggleSetCompleted,
                                onStartRestTimer = mainViewModel::startRestTimer,
                                onToggleRestPause = mainViewModel::toggleRestTimerPause,
                                onAdjustRestTimer = mainViewModel::adjustRestTimer,
                                onSkipRestTimer = mainViewModel::skipRestTimer,
                                onRetrySave = mainViewModel::retrySaveActiveSession,
                                onFinishSession = { mainViewModel.finishActiveSession() },
                                onDiscardSession = { mainViewModel.discardActiveSession() },
                                onDismissSummary = {
                                    mainViewModel.dismissFinishedSummary()
                                    currentTab = AxenTab.PROGRES
                                }
                            )

                            AxenTab.PROGRES -> ProgresScreen(
                                sessions = sessions,
                                personalRecords = records,
                                unit = unit,
                                historySummaryState = historySummaryState,
                                onRequestAiSummary = aiViewModel::summarizeHistory,
                                onDeleteSession = mainViewModel::deleteHistorySession
                            )

                            AxenTab.PROFIL -> ProfilScreen(
                                profile = profile,
                                userEmail = userEmail,
                                totalSessionsCount = sessions.size,
                                totalTemplatesCount = templates.size,
                                isBusy = isBusy,
                                onSaveProfile = { name, exp, goal, customGoal, prefUnit, days, weight, height, dark ->
                                    mainViewModel.saveProfile(
                                        displayName = name,
                                        experienceLevel = exp,
                                        trainingGoal = goal,
                                        customGoal = customGoal,
                                        preferredUnit = prefUnit,
                                        weeklyTargetDays = days,
                                        bodyWeightKg = weight,
                                        heightCm = height,
                                        darkThemeEnabled = dark,
                                        onboardingDone = true
                                    )
                                },
                                onToggleDarkTheme = { enabled ->
                                    onDarkThemeChanged(enabled)
                                    mainViewModel.toggleDarkTheme(enabled)
                                },
                                onSignOut = {
                                    signOutUser(credentialManager, scope)
                                },
                                onDeleteAllData = {
                                    mainViewModel.deleteAllData {
                                        currentTab = AxenTab.BERANDA
                                    }
                                }
                            )
                        }
                    }
                }
            }
        }
    }

    inspectedHomeSession?.let { session ->
        AlertDialog(
            onDismissRequest = { inspectedHomeSession = null },
            shape = RoundedCornerShape(26.dp),
            title = {
                Text(
                    text = session.title,
                    style = MaterialTheme.typography.titleLarge,
                    fontWeight = FontWeight.Bold
                )
            },
            text = {
                Column(verticalArrangement = Arrangement.spacedBy(10.dp)) {
                    Text(
                        text = "${session.completedSetsCount} set selesai  •  Volume ${StrengthMath.formatVolume(session.totalVolumeKg, unit)}  •  Durasi ${StrengthMath.formatDuration(session.durationSeconds)}",
                        style = MaterialTheme.typography.labelMedium,
                        color = MaterialTheme.colorScheme.primary
                    )
                    HorizontalDivider()
                    session.exercises.take(5).forEach { ex ->
                        val done = ex.sets.filter { it.completed }
                        Row(
                            verticalAlignment = Alignment.CenterVertically,
                            horizontalArrangement = Arrangement.spacedBy(10.dp)
                        ) {
                            AxenPhoto(
                                resId = AxenAssets.exerciseImage(ex.exerciseId, ex.muscleGroup),
                                contentDescription = ex.exerciseName,
                                modifier = Modifier
                                    .size(38.dp)
                                    .clip(RoundedCornerShape(10.dp))
                            )
                            Column(modifier = Modifier.weight(1f)) {
                                Text(
                                    text = ex.exerciseName,
                                    style = MaterialTheme.typography.bodyMedium,
                                    fontWeight = FontWeight.Medium,
                                    color = MaterialTheme.colorScheme.onSurface,
                                    maxLines = 1,
                                    overflow = TextOverflow.Ellipsis
                                )
                                Text(
                                    text = "${done.size} set selesai",
                                    style = MaterialTheme.typography.labelSmall,
                                    color = MaterialTheme.colorScheme.onSurfaceVariant
                                )
                            }
                        }
                    }
                    if (session.notes.isNotBlank()) {
                        Surface(
                            color = MaterialTheme.colorScheme.surfaceVariant,
                            shape = RoundedCornerShape(14.dp),
                            border = BorderStroke(1.dp, MaterialTheme.colorScheme.outline.copy(alpha = 0.4f))
                        ) {
                            Text(
                                text = session.notes,
                                style = MaterialTheme.typography.bodySmall,
                                modifier = Modifier.padding(12.dp)
                            )
                        }
                    }
                }
            },
            confirmButton = {
                TextButton(
                    onClick = {
                        inspectedHomeSession = null
                        currentTab = AxenTab.PROGRES
                    }
                ) {
                    Text("Lihat di Progres", fontWeight = FontWeight.Bold)
                }
            },
            dismissButton = {
                TextButton(onClick = { inspectedHomeSession = null }) {
                    Text("Tutup")
                }
            }
        )
    }
}

/**
 * Floating rounded pill bottom navigation dock inspired by Reference 1 (Dark capsule with crisp
 * active pill) and Reference 2 (Clean white pill with Volt-Lime active pill).
 */
@Composable
private fun FloatingPillBottomBar(
    currentTab: AxenTab,
    hasActiveWorkout: Boolean,
    onSelectTab: (AxenTab) -> Unit
) {
    val isDark = MaterialTheme.colorScheme.background.luminance() < 0.5f
    val dockContainer = if (isDark) AxenGraphite else Color.White
    val dockBorder = if (isDark) Color.White.copy(alpha = 0.08f) else MaterialTheme.colorScheme.outline.copy(alpha = 0.6f)

    Box(
        modifier = Modifier
            .fillMaxWidth()
            .background(MaterialTheme.colorScheme.background.copy(alpha = 0.92f))
            .navigationBarsPadding()
            .padding(horizontal = 14.dp, vertical = 10.dp),
        contentAlignment = Alignment.Center
    ) {
        Surface(
            color = dockContainer,
            shape = RoundedCornerShape(999.dp),
            shadowElevation = if (isDark) 8.dp else 10.dp,
            border = BorderStroke(1.dp, dockBorder),
            modifier = Modifier
                .fillMaxWidth()
                .widthIn(max = 520.dp)
        ) {
            Row(
                modifier = Modifier
                    .fillMaxWidth()
                    .padding(horizontal = 6.dp, vertical = 6.dp),
                horizontalArrangement = Arrangement.SpaceBetween,
                verticalAlignment = Alignment.CenterVertically
            ) {
                AxenTab.entries.forEach { tab ->
                    val selected = currentTab == tab
                    val pillBg by animateColorAsState(
                        targetValue = when {
                            selected && isDark -> AxenInkWhite
                            selected && !isDark -> AxenVolt
                            else -> Color.Transparent
                        },
                        label = "nav_pill_bg_${tab.route}"
                    )
                    val contentTint by animateColorAsState(
                        targetValue = when {
                            selected -> AxenObsidian
                            isDark -> AxenInkWhite.copy(alpha = 0.65f)
                            else -> AxenObsidian.copy(alpha = 0.6f)
                        },
                        label = "nav_pill_tint_${tab.route}"
                    )

                    Surface(
                        color = pillBg,
                        shape = RoundedCornerShape(999.dp),
                        modifier = Modifier
                            .minimumInteractiveComponentSize()
                            .height(48.dp)
                            .clip(RoundedCornerShape(999.dp))
                            .clickable { onSelectTab(tab) }
                            .testTag("nav_tab_${tab.route}")
                    ) {
                        Row(
                            modifier = Modifier.padding(
                                horizontal = if (selected) 14.dp else 12.dp,
                                vertical = 8.dp
                            ),
                            verticalAlignment = Alignment.CenterVertically,
                            horizontalArrangement = Arrangement.Center
                        ) {
                            TabIconWithActiveBadge(
                                tab = tab,
                                selected = selected,
                                hasActiveWorkout = hasActiveWorkout,
                                tint = contentTint
                            )
                            if (selected) {
                                Spacer(modifier = Modifier.width(6.dp))
                                Text(
                                    text = tab.label,
                                    style = MaterialTheme.typography.labelMedium,
                                    fontWeight = FontWeight.Bold,
                                    color = contentTint,
                                    maxLines = 1,
                                    overflow = TextOverflow.Ellipsis
                                )
                            }
                        }
                    }
                }
            }
        }
    }
}

@Composable
private fun TabIconWithActiveBadge(
    tab: AxenTab,
    selected: Boolean,
    hasActiveWorkout: Boolean,
    tint: Color
) {
    val icon = if (selected) tab.selectedIcon else tab.unselectedIcon
    if (tab == AxenTab.MULAI && hasActiveWorkout) {
        BadgedBox(
            badge = {
                Badge(
                    containerColor = AxenCoralProgress,
                    modifier = Modifier.size(8.dp)
                )
            }
        ) {
            Icon(
                imageVector = icon,
                contentDescription = tab.label,
                tint = tint,
                modifier = Modifier.size(22.dp)
            )
        }
    } else {
        Icon(
            imageVector = icon,
            contentDescription = tab.label,
            tint = tint,
            modifier = Modifier.size(22.dp)
        )
    }
}
