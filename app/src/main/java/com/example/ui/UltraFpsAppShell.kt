package com.example.ui

import androidx.compose.foundation.layout.BoxWithConstraints
import androidx.compose.foundation.layout.PaddingValues
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.fillMaxHeight
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.padding
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.outlined.Bolt
import androidx.compose.material.icons.outlined.Dashboard
import androidx.compose.material.icons.outlined.Speed
import androidx.compose.material.icons.outlined.SportsEsports
import androidx.compose.material.icons.outlined.Widgets
import androidx.compose.material.icons.rounded.Bolt
import androidx.compose.material.icons.rounded.Dashboard
import androidx.compose.material.icons.rounded.Speed
import androidx.compose.material.icons.rounded.SportsEsports
import androidx.compose.material.icons.rounded.Widgets
import androidx.compose.material3.Icon
import androidx.compose.material3.NavigationBar
import androidx.compose.material3.NavigationBarItem
import androidx.compose.material3.NavigationBarItemDefaults
import androidx.compose.material3.NavigationRail
import androidx.compose.material3.NavigationRailItem
import androidx.compose.material3.NavigationRailItemDefaults
import androidx.compose.material3.Scaffold
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.DisposableEffect
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.saveable.rememberSaveable
import androidx.compose.runtime.setValue
import androidx.compose.ui.Modifier
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.vector.ImageVector
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.unit.dp
import androidx.lifecycle.Lifecycle
import androidx.lifecycle.LifecycleEventObserver
import androidx.lifecycle.compose.LocalLifecycleOwner
import androidx.lifecycle.compose.collectAsStateWithLifecycle
import androidx.navigation.NavGraph.Companion.findStartDestination
import androidx.navigation.compose.NavHost
import androidx.navigation.compose.composable
import androidx.navigation.compose.currentBackStackEntryAsState
import androidx.navigation.compose.rememberNavController
import com.example.model.AppRoutes
import com.example.ui.components.CyberBackground
import com.example.ui.screens.AssistantScreen
import com.example.ui.screens.BoostScreen
import com.example.ui.screens.DashboardScreen
import com.example.ui.screens.DeveloperScreen
import com.example.ui.screens.GamesScreen
import com.example.ui.screens.MonitorScreen
import com.example.ui.screens.PermissionsScreen
import com.example.ui.screens.PrivacyScreen
import com.example.ui.screens.SettingsScreen
import com.example.ui.screens.SplashScreen
import com.example.ui.screens.UpdatesScreen
import com.example.ui.theme.ElectricCyan
import com.example.ui.theme.HudCardElevated
import com.example.ui.theme.ObsidianSurface
import com.example.ui.theme.TextSecondary
import com.example.ui.theme.VoidBlack

private data class NavTabItem(
    val route: String,
    val label: String,
    val selectedIcon: ImageVector,
    val unselectedIcon: ImageVector
)

private val primaryTabs = listOf(
    NavTabItem(AppRoutes.DASHBOARD, "Home", Icons.Rounded.Dashboard, Icons.Outlined.Dashboard),
    NavTabItem(AppRoutes.GAMES, "Games", Icons.Rounded.SportsEsports, Icons.Outlined.SportsEsports),
    NavTabItem(AppRoutes.BOOST, "Boost", Icons.Rounded.Bolt, Icons.Outlined.Bolt),
    NavTabItem(AppRoutes.MONITOR, "Monitor", Icons.Rounded.Speed, Icons.Outlined.Speed),
    NavTabItem(AppRoutes.ASSISTANT, "HUD", Icons.Rounded.Widgets, Icons.Outlined.Widgets)
)

@Composable
fun UltraFpsAppShell(
    viewModel: MainViewModel,
    ownerAnalyticsViewModel: com.example.ui.auth.OwnerAnalyticsViewModel,
    signedInEmail: String,
    onSignOut: () -> Unit
) {
    val context = LocalContext.current
    val navController = rememberNavController()
    val backStackEntry by navController.currentBackStackEntryAsState()
    val currentRoute = backStackEntry?.destination?.route ?: AppRoutes.SPLASH

    val settings by viewModel.settings.collectAsStateWithLifecycle()
    val profile by viewModel.deviceProfile.collectAsStateWithLifecycle()
    val adaptivePlan by viewModel.adaptivePlan.collectAsStateWithLifecycle()
    val telemetry by viewModel.telemetry.collectAsStateWithLifecycle()
    val boostState by viewModel.boostState.collectAsStateWithLifecycle()
    val sensiState by viewModel.sensiState.collectAsStateWithLifecycle()
    val refreshDiagnostic by viewModel.refreshDiagnostic.collectAsStateWithLifecycle()
    val fpsHistory by viewModel.fpsHistory.collectAsStateWithLifecycle()
    val ramHistory by viewModel.ramHistory.collectAsStateWithLifecycle()
    val tempHistory by viewModel.tempHistory.collectAsStateWithLifecycle()
    val games by viewModel.games.collectAsStateWithLifecycle()
    val isScanningGames by viewModel.isScanningGames.collectAsStateWithLifecycle()
    val permissions by viewModel.permissions.collectAsStateWithLifecycle()
    val isBoosting by viewModel.isBoosting.collectAsStateWithLifecycle()
    val isBoosted by viewModel.isBoosted.collectAsStateWithLifecycle()
    val boostSteps by viewModel.boostSteps.collectAsStateWithLifecycle()
    val latestReport by viewModel.latestReport.collectAsStateWithLifecycle()
    val boostHistory by viewModel.boostHistory.collectAsStateWithLifecycle()
    val updateState by viewModel.updateState.collectAsStateWithLifecycle()
    val showUpdateDialog by viewModel.showUpdateDialog.collectAsStateWithLifecycle()
    val lockedUpdateManifest by viewModel.lockedUpdateManifest.collectAsStateWithLifecycle()
    val isProbingPing by viewModel.isProbingPing.collectAsStateWithLifecycle()
    val stability by viewModel.stability.collectAsStateWithLifecycle()
    val compatibilityMatrix by viewModel.compatibilityMatrix.collectAsStateWithLifecycle()
    val adminState by viewModel.adminState.collectAsStateWithLifecycle()
    val assistantRunning by viewModel.assistantRunning.collectAsStateWithLifecycle()
    val assistantMinimized by viewModel.assistantMinimized.collectAsStateWithLifecycle()
    val myControlState by ownerAnalyticsViewModel.myControlState.collectAsStateWithLifecycle()

    // Pause ambient music automatically when app leaves foreground
    val lifecycleOwner = LocalLifecycleOwner.current
    DisposableEffect(lifecycleOwner) {
        val observer = LifecycleEventObserver { _, event ->
            when (event) {
                Lifecycle.Event.ON_RESUME -> {
                    viewModel.sound.setAppForeground(true)
                    viewModel.sound.setGameActive(false)
                    viewModel.refreshPermissions(context)
                    viewModel.checkForUpdatesOnResume()
                }
                Lifecycle.Event.ON_PAUSE -> {
                    viewModel.sound.setAppForeground(false)
                }
                else -> {}
            }
        }
        lifecycleOwner.lifecycle.addObserver(observer)
        onDispose { lifecycleOwner.lifecycle.removeObserver(observer) }
    }

    val showChrome = currentRoute in primaryTabs.map { it.route }

    val navigateToTab: (String) -> Unit = { route ->
        viewModel.sound.playClick()
        navController.navigate(route) {
            popUpTo(navController.graph.findStartDestination().id) { saveState = true }
            launchSingleTop = true
            restoreState = true
        }
    }

    val navigateToScreen: (String) -> Unit = { route ->
        viewModel.sound.playClick()
        if (route in primaryTabs.map { it.route }) {
            navigateToTab(route)
        } else {
            navController.navigate(route) { launchSingleTop = true }
        }
    }

    CyberBackground {
        if (!ownerAnalyticsViewModel.isVerifiedOwner && myControlState.isBlocked) {
            com.example.ui.screens.AccessRestrictedScreen(
                languageMode = settings.languageMode,
                signedInEmail = signedInEmail,
                reason = myControlState.blockReason,
                onSignOut = onSignOut
            )
            return@CyberBackground
        }
        BoxWithConstraints(modifier = Modifier.fillMaxSize()) {
            val useRail = maxWidth >= 600.dp && showChrome

            if (useRail) {
                Row(modifier = Modifier.fillMaxSize()) {
                    NavigationRail(
                        containerColor = ObsidianSurface,
                        modifier = Modifier.fillMaxHeight()
                    ) {
                        primaryTabs.forEach { tab ->
                            val selected = currentRoute == tab.route
                            NavigationRailItem(
                                selected = selected,
                                onClick = { navigateToTab(tab.route) },
                                icon = {
                                    Icon(
                                        imageVector = if (selected) tab.selectedIcon else tab.unselectedIcon,
                                        contentDescription = tab.label
                                    )
                                },
                                label = { Text(tab.label) },
                                colors = NavigationRailItemDefaults.colors(
                                    selectedIconColor = VoidBlack,
                                    selectedTextColor = ElectricCyan,
                                    indicatorColor = ElectricCyan,
                                    unselectedIconColor = TextSecondary,
                                    unselectedTextColor = TextSecondary
                                )
                            )
                        }
                    }
                    Scaffold(
                        containerColor = Color.Transparent,
                        modifier = Modifier.weight(1f)
                    ) { innerPadding ->
                        UltraFpsNavHost(
                            navController = navController,
                            viewModel = viewModel,
                            ownerAnalyticsViewModel = ownerAnalyticsViewModel,
                            signedInEmail = signedInEmail,
                            onSignOut = onSignOut,
                            settings = settings,
                            profile = profile,
                            adaptivePlan = adaptivePlan,
                            telemetry = telemetry,
                            boostState = boostState,
                            sensiState = sensiState,
                            refreshDiagnostic = refreshDiagnostic,
                            fpsHistory = fpsHistory,
                            ramHistory = ramHistory,
                            tempHistory = tempHistory,
                            games = games,
                            isScanningGames = isScanningGames,
                            permissions = permissions,
                            isBoosting = isBoosting,
                            isBoosted = isBoosted,
                            boostSteps = boostSteps,
                            latestReport = latestReport,
                            boostHistory = boostHistory,
                            updateState = updateState,
                            isProbingPing = isProbingPing,
                            stability = stability,
                            compatibilityMatrix = compatibilityMatrix,
                            adminState = adminState,
                            assistantRunning = assistantRunning,
                            assistantMinimized = assistantMinimized,
                            onNavigate = navigateToScreen,
                            contentPadding = innerPadding
                        )
                    }
                }
            } else {
                Scaffold(
                    containerColor = Color.Transparent,
                    bottomBar = {
                        if (showChrome) {
                            androidx.compose.foundation.layout.Column {
                                androidx.compose.material3.HorizontalDivider(
                                    thickness = 0.8.dp,
                                    color = com.example.ui.theme.SpecularRim
                                )
                                NavigationBar(containerColor = ObsidianSurface.copy(alpha = 0.98f)) {
                                    primaryTabs.forEach { tab ->
                                        val selected = currentRoute == tab.route
                                        NavigationBarItem(
                                            selected = selected,
                                            onClick = { navigateToTab(tab.route) },
                                            icon = {
                                                Icon(
                                                    imageVector = if (selected) tab.selectedIcon else tab.unselectedIcon,
                                                    contentDescription = tab.label
                                                )
                                            },
                                            label = { Text(tab.label) },
                                            colors = NavigationBarItemDefaults.colors(
                                                selectedIconColor = VoidBlack,
                                                selectedTextColor = ElectricCyan,
                                                indicatorColor = ElectricCyan,
                                                unselectedIconColor = TextSecondary,
                                                unselectedTextColor = TextSecondary
                                            )
                                        )
                                    }
                                }
                            }
                        }
                    }
                ) { innerPadding ->
                    UltraFpsNavHost(
                        navController = navController,
                        viewModel = viewModel,
                        ownerAnalyticsViewModel = ownerAnalyticsViewModel,
                        signedInEmail = signedInEmail,
                        onSignOut = onSignOut,
                        settings = settings,
                        profile = profile,
                        adaptivePlan = adaptivePlan,
                        telemetry = telemetry,
                        boostState = boostState,
                        sensiState = sensiState,
                        refreshDiagnostic = refreshDiagnostic,
                        fpsHistory = fpsHistory,
                        ramHistory = ramHistory,
                        tempHistory = tempHistory,
                        games = games,
                        isScanningGames = isScanningGames,
                        permissions = permissions,
                        isBoosting = isBoosting,
                        isBoosted = isBoosted,
                        boostSteps = boostSteps,
                        latestReport = latestReport,
                        boostHistory = boostHistory,
                        updateState = updateState,
                        isProbingPing = isProbingPing,
                        stability = stability,
                        compatibilityMatrix = compatibilityMatrix,
                        adminState = adminState,
                        assistantRunning = assistantRunning,
                        assistantMinimized = assistantMinimized,
                        onNavigate = navigateToScreen,
                        contentPadding = innerPadding
                    )
                }
            }

            val forcedManifest = lockedUpdateManifest
            if (forcedManifest != null) {
                com.example.ui.screens.ForceUpdateLockScreen(
                    updateState = updateState,
                    lockedManifest = forcedManifest,
                    onDownloadUpdate = { manifest -> viewModel.downloadUpdate(manifest) },
                    onInstallUpdate = { path -> viewModel.installDownloadedUpdate(context, path) },
                    onRetryCheck = { viewModel.checkForUpdates() }
                )
            } else if (currentRoute != AppRoutes.SPLASH && currentRoute != AppRoutes.PERMISSIONS && currentRoute != AppRoutes.GUIDE) {
                var shizukuPopupDismissed by rememberSaveable { mutableStateOf(false) }
                var wizardDismissedThisSession by rememberSaveable { mutableStateOf(false) }
                val shizukuNotReady = sensiState.shizukuStatus != com.example.model.ShizukuStatus.READY
                val coreMissing = permissions.any {
                    it.isSupportedOnDevice && !it.isGranted && (
                        it.key == com.example.model.PermissionKey.OVERLAY ||
                            it.key == com.example.model.PermissionKey.USAGE_ACCESS ||
                            it.key == com.example.model.PermissionKey.NOTIFICATIONS
                        )
                }
                if (shizukuNotReady && !shizukuPopupDismissed) {
                    com.example.ui.components.ShizukuRequiredDialog(
                        languageMode = settings.languageMode,
                        shizukuStatus = sensiState.shizukuStatus,
                        onRefresh = { viewModel.refreshShizukuStatus() },
                        onOpenPlayStore = { viewModel.openShizukuPlayStore() },
                        onOpenGitHub = { viewModel.openShizukuGitHub() },
                        onConnectOrAllow = { viewModel.requestOrConnectShizuku() },
                        onOpenGuide = {
                            shizukuPopupDismissed = true
                            navigateToScreen(AppRoutes.GUIDE)
                        },
                        onContinueLimited = { shizukuPopupDismissed = true }
                    )
                } else if (coreMissing && !wizardDismissedThisSession) {
                    com.example.ui.components.AutoPermissionWizardDialog(
                        languageMode = settings.languageMode,
                        permissions = permissions,
                        onOpenPermission = { key -> viewModel.openPermission(context, key) },
                        onRefreshPermissions = { viewModel.refreshPermissions(context) },
                        onOpenGuide = { navigateToScreen(AppRoutes.GUIDE) },
                        onDismiss = {
                            wizardDismissedThisSession = true
                            viewModel.markOnboardingDone()
                        }
                    )
                } else {
                    val remotePreset = myControlState.remotePreset
                    if (remotePreset != null && remotePreset.presetId != settings.lastHandledRemotePresetId) {
                        com.example.ui.components.RemotePresetDialog(
                            languageMode = settings.languageMode,
                            preset = remotePreset,
                            onApply = { viewModel.applyRemotePreset(context, remotePreset) },
                            onDismiss = { viewModel.dismissRemotePreset(remotePreset.presetId) }
                        )
                    }
                }
            }
        }
    }
}

@Composable
private fun UltraFpsNavHost(
    navController: androidx.navigation.NavHostController,
    viewModel: MainViewModel,
    ownerAnalyticsViewModel: com.example.ui.auth.OwnerAnalyticsViewModel,
    signedInEmail: String,
    onSignOut: () -> Unit,
    settings: com.example.data.preferences.UserSettings,
    profile: com.example.model.DeviceProfile,
    adaptivePlan: com.example.model.AdaptiveTuningPlan,
    telemetry: com.example.model.LiveTelemetry,
    boostState: com.example.model.BoostSessionState,
    sensiState: com.example.model.SensiRuntimeState,
    refreshDiagnostic: com.example.model.RefreshRateDiagnostic,
    fpsHistory: List<Float>,
    ramHistory: List<Float>,
    tempHistory: List<Float>,
    games: List<com.example.model.DetectedGame>,
    isScanningGames: Boolean,
    permissions: List<com.example.model.PermissionItem>,
    isBoosting: Boolean,
    isBoosted: Boolean,
    boostSteps: List<com.example.model.OptimizationStep>,
    latestReport: com.example.model.BoostReport?,
    boostHistory: List<com.example.data.local.BoostSessionEntity>,
    updateState: com.example.model.UpdateCheckState,
    isProbingPing: Boolean,
    stability: com.example.model.StabilityAssessment,
    compatibilityMatrix: List<com.example.model.CompatibilityItem>,
    adminState: com.example.model.AdminDashboardState,
    assistantRunning: Boolean,
    assistantMinimized: Boolean,
    onNavigate: (String) -> Unit,
    contentPadding: PaddingValues
) {
    val context = LocalContext.current
    val mode = settings.languageMode

    NavHost(navController = navController, startDestination = AppRoutes.SPLASH) {
        composable(AppRoutes.SPLASH) {
            SplashScreen(
                onFinish = {
                    navController.navigate(AppRoutes.DASHBOARD) {
                        popUpTo(AppRoutes.SPLASH) { inclusive = true }
                    }
                }
            )
        }

        composable(AppRoutes.DASHBOARD) {
            DashboardScreen(
                languageMode = mode,
                profile = profile,
                telemetry = telemetry,
                boostState = boostState,
                refreshDiagnostic = refreshDiagnostic,
                games = games,
                permissions = permissions,
                isBoosting = isBoosting,
                isBoosted = isBoosted,
                assistantRunning = assistantRunning,
                latestReport = latestReport,
                stability = stability,
                onToggleBoost = { viewModel.toggleBoost(context) },
                onUltraBoostClick = { viewModel.runUltraBoost() },
                onRestoreHud = { viewModel.restoreFloatingHud(context) },
                onOpenBubble = { viewModel.minimizeFloatingHud(context) },
                onLaunchGame = { game -> viewModel.launchGame(context, game) },
                selectedWeapon = settings.weaponClass,
                selectedFeel = settings.headshotFeel,
                manualDpiBoostPct = if (settings.sensiPreset == com.example.model.SensiPreset.OFF) 0 else settings.customSensiBoostPct,
                onSelectWeapon = { viewModel.setWeaponClass(it) },
                onSelectFeel = { viewModel.setHeadshotFeel(it) },
                onActivateHeadshotMode = { viewModel.activateHeadshotProMode(context, it) },
                onNavigate = onNavigate,
                contentPadding = contentPadding
            )
        }

        composable(AppRoutes.BOOST) {
            val aiViewModel: com.example.ui.ai.AiDeviceAdvisorViewModel =
                androidx.lifecycle.viewmodel.compose.viewModel()
            val aiAdvisorState by aiViewModel.advisorState.collectAsStateWithLifecycle()
            val aiCoachState by aiViewModel.coachState.collectAsStateWithLifecycle()
            BoostScreen(
                languageMode = mode,
                deviceProfile = profile,
                adaptivePlan = adaptivePlan,
                boostState = boostState,
                refreshDiagnostic = refreshDiagnostic,
                isBoosting = isBoosting,
                isBoosted = isBoosted,
                steps = boostSteps,
                latestReport = latestReport,
                settings = settings,
                sensiState = sensiState,
                onToggleBoost = { viewModel.toggleBoost(context) },
                onRunBoost = { viewModel.runUltraBoost() },
                onSelectSensiPreset = { viewModel.selectSensiPreset(it, applyNow = boostState.isBoostActive) },
                onChangeSensiBoostPct = { viewModel.setCustomSensiBoostPct(it) },
                onToggleAutoApplySensi = { viewModel.setAutoApplySensiOnGame(it) },
                onApplySensiNow = { viewModel.applyCurrentSensiNow() },
                onResetSensiDpi = { viewModel.emergencyResetSystemDpi() },
                onConnectShizuku = { viewModel.requestOrConnectShizuku() },
                onSelectWeapon = { viewModel.setWeaponClass(it) },
                onSelectFeel = { viewModel.setHeadshotFeel(it) },
                onActivateHeadshotMode = { viewModel.activateHeadshotProMode(context, it) },
                aiAdvisorState = aiAdvisorState,
                aiCoachState = aiCoachState,
                onAnalyzeWithAi = {
                    aiViewModel.analyzeMyDevice(
                        profile = profile,
                        tier = adaptivePlan.tier,
                        telemetry = telemetry,
                        currentSmallestWidthDp = sensiState.currentSmallestWidthDp,
                        manualDpiActivePct = if (settings.sensiPreset == com.example.model.SensiPreset.OFF) 0 else settings.customSensiBoostPct,
                        languageMode = mode
                    )
                },
                onRunLocalCalibrator = {
                    aiViewModel.useLocalHardwareCalibrator(
                        profile = profile,
                        tier = adaptivePlan.tier,
                        telemetry = telemetry,
                        currentSmallestWidthDp = sensiState.currentSmallestWidthDp,
                        languageMode = mode
                    )
                },
                onApplyAiRecommendation = { rec ->
                    viewModel.applyAiRecommendation(context, rec)
                },
                onAskAiCoach = { question ->
                    aiViewModel.askAiCoach(
                        question = question,
                        profile = profile,
                        tier = adaptivePlan.tier,
                        telemetry = telemetry,
                        languageMode = mode
                    )
                },
                onOpenSetupGuide = { onNavigate(AppRoutes.GUIDE) },
                onOpenDeveloper = { onNavigate(AppRoutes.DEVELOPER) },
                onBack = { navController.popBackStack() },
                contentPadding = contentPadding
            )
        }

        composable(AppRoutes.GAMES) {
            GamesScreen(
                languageMode = mode,
                games = games,
                isScanning = isScanningGames,
                gameProfiles = settings.gameProfiles,
                maxRefreshHz = profile.maxSupportedRefreshRateHz,
                onRescan = { viewModel.scanGames() },
                onLaunchGame = { game -> viewModel.launchGame(context, game) },
                onSaveGameProfile = { gameProfile -> viewModel.saveGameProfile(gameProfile) },
                onDeleteGameProfile = { pkg -> viewModel.deleteGameProfile(pkg) },
                onOpenDeveloper = { onNavigate(AppRoutes.DEVELOPER) },
                contentPadding = contentPadding
            )
        }

        composable(AppRoutes.MONITOR) {
            MonitorScreen(
                languageMode = mode,
                profile = profile,
                telemetry = telemetry,
                refreshDiagnostic = refreshDiagnostic,
                fpsHistory = fpsHistory,
                ramHistory = ramHistory,
                tempHistory = tempHistory,
                isProbingPing = isProbingPing,
                boostHistory = boostHistory,
                compatibilityMatrix = compatibilityMatrix,
                onProbePing = { viewModel.probeNetworkPing() },
                onClearHistory = { viewModel.clearBoostHistory() },
                onOpenDeveloper = { onNavigate(AppRoutes.DEVELOPER) },
                contentPadding = contentPadding
            )
        }

        composable(AppRoutes.ASSISTANT) {
            AssistantScreen(
                languageMode = mode,
                settings = settings,
                telemetry = telemetry,
                boostState = boostState,
                sensiState = sensiState,
                assistantRunning = assistantRunning,
                assistantMinimized = assistantMinimized,
                onToggleBoost = { viewModel.toggleBoost(context) },
                onExpandHud = { viewModel.startAssistantOverlay(context, com.example.model.FloatingPanelMode.EXPANDED) },
                onMinimizeBubble = { viewModel.minimizeFloatingHud(context) },
                onHidePanel = { viewModel.hideFloatingHud(context) },
                onRestoreHud = { viewModel.restoreFloatingHud(context) },
                onResetPosition = { viewModel.resetHudPosition(context) },
                onStopOverlay = { viewModel.stopAssistantOverlay(context) },
                onToggleAutoStart = { viewModel.setAutoStartAssistant(it) },
                onToggleAutoFreeFire = { viewModel.setAutoDetectFreeFire(it) },
                onToggleMaxRefresh = { viewModel.setRequestMaxRefreshRate(it) },
                onToggleAutoDnd = { viewModel.setAutoDndOnBoost(it) },
                onSelectSensiPreset = { viewModel.selectSensiPreset(it, applyNow = boostState.isBoostActive) },
                onChangeSensiBoostPct = { viewModel.setCustomSensiBoostPct(it) },
                onToggleAutoApplySensi = { viewModel.setAutoApplySensiOnGame(it) },
                onApplySensiNow = { viewModel.applyCurrentSensiNow() },
                onResetSensiDpi = { viewModel.emergencyResetSystemDpi() },
                onConnectShizuku = { viewModel.requestOrConnectShizuku() },
                onToggleCrosshair = { viewModel.setCrosshairEnabled(it) },
                onToggleHeadMarker = { viewModel.setHeadMarkerEnabled(it) },
                onToggleDragGuide = { viewModel.setDragGuideEnabled(it) },
                onChangeDragGuideHeight = { viewModel.setDragGuideHeightDp(it) },
                onToggleFireButtonGuide = { viewModel.setFireButtonGuideEnabled(it) },
                onToggleFireGuideLocked = { viewModel.setFireGuideLocked(it) },
                onChangeFireGuideScale = { viewModel.setFireGuideScalePct(it) },
                onResetFireGuidePosition = { viewModel.resetFireGuidePosition() },
                onSelectCrosshairStyle = { viewModel.setCrosshairStyle(it) },
                onSelectCrosshairColor = { viewModel.setCrosshairColor(it) },
                onChangeCrosshairScale = { viewModel.setCrosshairScale(it) },
                onChangeCrosshairAlpha = { viewModel.setCrosshairAlpha(it) },
                onChangeCrosshairOffsetY = { viewModel.setCrosshairOffsetYDp(it) },
                onOpenPermissions = { onNavigate(AppRoutes.PERMISSIONS) },
                onOpenSetupGuide = { onNavigate(AppRoutes.GUIDE) },
                onOpenDeveloper = { onNavigate(AppRoutes.DEVELOPER) },
                onBack = { navController.popBackStack() },
                contentPadding = contentPadding
            )
        }

        composable(AppRoutes.PERMISSIONS) {
            PermissionsScreen(
                languageMode = mode,
                permissions = permissions,
                onRefresh = { viewModel.refreshPermissions(context) },
                onOpenSettings = { key -> viewModel.openPermission(context, key) },
                onOpenGuide = { onNavigate(AppRoutes.GUIDE) },
                onContinueToDashboard = {
                    viewModel.markOnboardingDone()
                    navController.navigate(AppRoutes.DASHBOARD) {
                        popUpTo(AppRoutes.PERMISSIONS) { inclusive = true }
                    }
                },
                onBack = if (navController.previousBackStackEntry != null) {
                    { navController.popBackStack() }
                } else {
                    null
                },
                contentPadding = contentPadding
            )
        }

        composable(AppRoutes.GUIDE) {
            com.example.ui.screens.SetupGuideScreen(
                languageMode = mode,
                sensiState = sensiState,
                onRefreshAll = {
                    viewModel.refreshPermissions(context)
                    viewModel.refreshShizukuStatus()
                },
                onConnectOrAllowShizuku = { viewModel.requestOrConnectShizuku() },
                onOpenShizukuPlayStore = { viewModel.openShizukuPlayStore() },
                onOpenShizukuGitHub = { viewModel.openShizukuGitHub() },
                onOpenPermission = { key -> viewModel.openPermission(context, key) },
                onTestSensi = { viewModel.applyCurrentSensiNow() },
                onResetDpi = { viewModel.emergencyResetSystemDpi() },
                onBack = { navController.popBackStack() },
                contentPadding = contentPadding
            )
        }

        composable(AppRoutes.UPDATES) {
            UpdatesScreen(
                languageMode = mode,
                savedManifestUrl = settings.updateManifestUrl,
                updateState = updateState,
                onSaveAndCheck = { url -> viewModel.saveAndCheckUpdates(url) },
                onDownloadUpdate = { manifest -> viewModel.downloadUpdate(manifest) },
                onInstallUpdate = { path -> viewModel.installDownloadedUpdate(context, path) },
                onBack = { navController.popBackStack() },
                contentPadding = contentPadding,
                reminderCadence = settings.updateReminderCadence,
                gameQuietEnabled = settings.updateReminderGameQuiet,
                pendingVersionName = settings.pendingUpdateVersionName,
                pendingReminderCount = settings.pendingUpdateReminderStep,
                onSelectReminderCadence = { viewModel.setUpdateReminderCadence(it) },
                onToggleGameQuiet = { viewModel.setUpdateReminderGameQuiet(it) },
                onSendTestReminder = {
                    viewModel.sound.playAlertChime()
                    viewModel.sendTestUpdateReminder()
                }
            )
        }

        composable(AppRoutes.ADMIN) {
            val analyticsState by ownerAnalyticsViewModel.ownerAnalyticsState.collectAsStateWithLifecycle()
            val ownerActionMsg by ownerAnalyticsViewModel.ownerActionMessage.collectAsStateWithLifecycle()
            val aiViewModel: com.example.ui.ai.AiDeviceAdvisorViewModel =
                androidx.lifecycle.viewmodel.compose.viewModel()
            val devAiSuggestState by aiViewModel.developerSuggestState.collectAsStateWithLifecycle()
            com.example.ui.screens.AdminDashboardScreen(
                languageMode = mode,
                state = adminState,
                isVerifiedOwnerEmail = ownerAnalyticsViewModel.isVerifiedOwner,
                signedInEmail = signedInEmail,
                analyticsState = analyticsState,
                ownerActionMessage = ownerActionMsg,
                developerAiSuggestState = devAiSuggestState,
                onAiSuggestForCustomer = { user -> aiViewModel.suggestForCustomer(user) },
                onLocalDraftForCustomer = { user -> aiViewModel.useLocalDeveloperDraft(user) },
                onResetDeveloperAiSuggest = { aiViewModel.resetDeveloperSuggestion() },
                onClearOwnerActionMessage = { ownerAnalyticsViewModel.clearOwnerActionMessage() },
                onSetUserBlocked = { targetUid, blocked, reason ->
                    ownerAnalyticsViewModel.setUserBlocked(targetUid, blocked, reason)
                },
                onPushRemotePreset = { targetUid, weapon, feel, dpiPct, firePct, note ->
                    ownerAnalyticsViewModel.pushRemotePreset(targetUid, weapon, feel, dpiPct, firePct, note)
                },
                onSignOut = onSignOut,
                onRefreshStatus = { viewModel.refreshAdminStatus() },
                onVerifyOwnerToken = { token -> viewModel.verifyOwnerToken(token) },
                onLockOwnerSession = { viewModel.lockOwnerSession() },
                onDispatchReleaseBuild = { notes, mandatory -> viewModel.dispatchReleaseBuild(notes, mandatory) },
                onBack = { navController.popBackStack() },
                contentPadding = contentPadding
            )
        }

        composable(AppRoutes.DEVELOPER) {
            DeveloperScreen(
                languageMode = mode,
                onOpenOwnerConsole = { onNavigate(AppRoutes.ADMIN) },
                onBack = { navController.popBackStack() },
                contentPadding = contentPadding
            )
        }

        composable(AppRoutes.SETTINGS) {
            val currentDeviceNetwork by ownerAnalyticsViewModel.currentDeviceNetwork.collectAsStateWithLifecycle()
            SettingsScreen(
                settings = settings,
                signedInEmail = signedInEmail,
                isVerifiedOwner = ownerAnalyticsViewModel.isVerifiedOwner,
                deviceProfile = profile,
                deviceNetworkInfo = currentDeviceNetwork,
                onRefreshDeviceNetwork = { ownerAnalyticsViewModel.refreshDeviceNetwork(true) },
                onSignOut = onSignOut,
                onSetLanguage = { viewModel.setLanguageMode(it) },
                onSetUiSounds = { viewModel.setUiSounds(it) },
                onSetBgMusic = { viewModel.setBgMusic(it) },
                onSetAutoAssistant = { viewModel.setAutoStartAssistant(it) },
                onSetEdgeHandle = { viewModel.setShowEdgeHandle(it) },
                onSetThermalGuard = { viewModel.setThermalGuard(it) },
                onSetRequestMaxRefreshRate = { viewModel.setRequestMaxRefreshRate(it) },
                onSetAutoDetectFreeFire = { viewModel.setAutoDetectFreeFire(it) },
                onRestoreFloatingHud = { viewModel.restoreFloatingHud(context) },
                onNavigate = onNavigate,
                onBack = { navController.popBackStack() },
                contentPadding = contentPadding
            )
        }

        composable(AppRoutes.PRIVACY) {
            PrivacyScreen(
                languageMode = mode,
                onBack = { navController.popBackStack() },
                contentPadding = contentPadding
            )
        }
    }
}
