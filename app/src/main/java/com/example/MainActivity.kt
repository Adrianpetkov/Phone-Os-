package com.example

import android.Manifest
import android.content.pm.PackageManager
import android.os.Build
import android.os.Bundle
import androidx.activity.ComponentActivity
import androidx.activity.compose.BackHandler
import androidx.activity.compose.rememberLauncherForActivityResult
import androidx.activity.compose.setContent
import androidx.activity.enableEdgeToEdge
import androidx.activity.result.contract.ActivityResultContracts
import androidx.activity.viewModels
import androidx.compose.animation.AnimatedVisibility
import androidx.compose.animation.core.FastOutSlowInEasing
import androidx.compose.animation.core.RepeatMode
import androidx.compose.animation.core.animateDpAsState
import androidx.compose.animation.core.animateFloat
import androidx.compose.animation.core.animateFloatAsState
import androidx.compose.animation.core.infiniteRepeatable
import androidx.compose.animation.core.rememberInfiniteTransition
import androidx.compose.animation.core.spring
import androidx.compose.animation.core.tween
import androidx.compose.animation.fadeIn
import androidx.compose.animation.fadeOut
import androidx.compose.animation.scaleIn
import androidx.compose.animation.scaleOut
import androidx.compose.animation.slideInVertically
import androidx.compose.animation.slideOutVertically
import androidx.compose.ui.draw.blur
import androidx.compose.foundation.background
import androidx.compose.foundation.clickable
import androidx.compose.foundation.interaction.MutableInteractionSource
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.PowerSettingsNew
import androidx.compose.material3.Icon
import androidx.compose.material3.Scaffold
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.DisposableEffect
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.saveable.rememberSaveable
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.draw.drawWithContent
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.graphicsLayer
import androidx.compose.ui.text.font.FontFamily
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import androidx.core.content.ContextCompat
import androidx.lifecycle.Lifecycle
import androidx.lifecycle.LifecycleEventObserver
import androidx.lifecycle.compose.LocalLifecycleOwner
import androidx.lifecycle.compose.collectAsStateWithLifecycle
import com.example.model.OsAppId
import com.example.model.OsPowerState
import com.example.ui.apps.CameraApp
import com.example.ui.apps.FilesApp
import com.example.ui.apps.GalleryApp
import com.example.ui.apps.ImageEditorApp
import com.example.ui.apps.NotesApp
import com.example.ui.apps.SettingsApp
import com.example.ui.apps.TerminalApp
import com.example.ui.apps.VideoCallSettingsApp
import com.example.ui.boot.OsosBootScreen
import com.example.ui.boot.OsosUpdateInstallScreen
import com.example.ui.components.AppleLiquidIslandOverlay
import com.example.ui.components.FactorySetupWizard
import com.example.ui.components.AppSwitcherScreen
import com.example.ui.components.OsosLockScreen
import com.example.ui.components.OsosBottomNavigationBar
import com.example.ui.components.OsosTopBar
import com.example.ui.components.PowerMenuDialog
import com.example.ui.components.QuickSettingsDrawer
import com.example.ui.components.OsosAgentDialog
import com.example.ui.desktop.OsosDesktopScreen
import com.example.ui.theme.OsosCyan
import com.example.ui.theme.OsosTheme
import com.example.viewmodel.OsosViewModel

class MainActivity : ComponentActivity() {

    private val viewModel: OsosViewModel by viewModels()

    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        enableEdgeToEdge()

        setContent {
            OsosTheme {
                val powerState by viewModel.powerState.collectAsStateWithLifecycle()
                val bootProgress by viewModel.bootProgress.collectAsStateWithLifecycle()
                val bootLogs by viewModel.bootLogs.collectAsStateWithLifecycle()

                val currentApp by viewModel.currentApp.collectAsStateWithLifecycle()
                val openedApps by viewModel.openedApps.collectAsStateWithLifecycle()
                val isRecentsOpen by viewModel.isRecentsOpen.collectAsStateWithLifecycle()
                val isQuickSettingsOpen by viewModel.isQuickSettingsOpen.collectAsStateWithLifecycle()
                val isPowerMenuOpen by viewModel.isPowerMenuOpen.collectAsStateWithLifecycle()
                val systemNotification by viewModel.systemNotification.collectAsStateWithLifecycle()
                val kernelStats by viewModel.kernelStats.collectAsStateWithLifecycle()

                val wifiActive by viewModel.wifiActive.collectAsStateWithLifecycle()
                val bluetoothActive by viewModel.bluetoothActive.collectAsStateWithLifecycle()
                val flashlightActive by viewModel.flashlightActive.collectAsStateWithLifecycle()
                val flashlightMode by viewModel.flashlightMode.collectAsStateWithLifecycle()
                val brightness by viewModel.brightness.collectAsStateWithLifecycle()
                val mediaVolume by viewModel.mediaVolume.collectAsStateWithLifecycle()
                val batteryLevel by viewModel.batteryLevel.collectAsStateWithLifecycle()
                val isBatteryCharging by viewModel.isBatteryCharging.collectAsStateWithLifecycle()

                // File system states
                val currentPath by viewModel.currentFolderPath.collectAsStateWithLifecycle()
                val currentFiles by viewModel.currentFiles.collectAsStateWithLifecycle()
                val viewingFilePath by viewModel.viewingTextFilePath.collectAsStateWithLifecycle()
                val viewingFileContent by viewModel.viewingTextFileContent.collectAsStateWithLifecycle()

                // Camera & Photo editing
                val lastCapturedPhoto by viewModel.lastCapturedPhoto.collectAsStateWithLifecycle()
                val photoEditState by viewModel.photoEditState.collectAsStateWithLifecycle()

                // Video calls
                val videoCallSettings by viewModel.videoCallSettings.collectAsStateWithLifecycle()

                // Updates
                val updateState by viewModel.updateState.collectAsStateWithLifecycle()
                val creatorItems by viewModel.creatorItems.collectAsStateWithLifecycle()
                val lockScreenSettings by viewModel.lockScreenSettings.collectAsStateWithLifecycle()
                val installedPhoneApps by viewModel.installedPhoneApps.collectAsStateWithLifecycle()
                val isAgentOpen by viewModel.isAgentOpen.collectAsStateWithLifecycle()
                val isAgentEnabled by viewModel.isAgentEnabled.collectAsStateWithLifecycle()
                val desktopWidgetSettings by viewModel.desktopWidgetSettings.collectAsStateWithLifecycle()
                val desktopAppOrder by viewModel.desktopAppOrder.collectAsStateWithLifecycle()
                val controlCenterSettings by viewModel.controlCenterSettings.collectAsStateWithLifecycle()
                val quickTileIds by viewModel.quickTileIds.collectAsStateWithLifecycle()
                val isLiquidIslandOpen by viewModel.isLiquidIslandOpen.collectAsStateWithLifecycle()
                val realMemoryInfo by viewModel.realMemoryInfo.collectAsStateWithLifecycle()
                val isCleaning by viewModel.isCleaning.collectAsStateWithLifecycle()
                val lastCleanResult by viewModel.lastCleanResult.collectAsStateWithLifecycle()
                val multiLaunchedApps by viewModel.multiLaunchedApps.collectAsStateWithLifecycle()
                val isMusicPlaying by viewModel.isMusicPlaying.collectAsStateWithLifecycle()
                val currentTrackIndex by viewModel.currentTrackIndex.collectAsStateWithLifecycle()
                val musicProgress by viewModel.musicProgress.collectAsStateWithLifecycle()
                val musicElapsedText by viewModel.musicElapsedText.collectAsStateWithLifecycle()
                val realMediaState by viewModel.realMediaState.collectAsStateWithLifecycle()
                val stepsCount by viewModel.stepsCount.collectAsStateWithLifecycle()
                val stepsState by viewModel.stepsState.collectAsStateWithLifecycle()

                // Real Android Window Brightness control + Real Hardware Step Permission & Resume Sync
                val activity = this@MainActivity
                val lifecycleOwner = LocalLifecycleOwner.current
                var askedStepPermission by rememberSaveable { mutableStateOf(false) }

                val stepPermissionLauncher = rememberLauncherForActivityResult(
                    contract = ActivityResultContracts.RequestPermission()
                ) {
                    viewModel.refreshStepSensor()
                }

                LaunchedEffect(powerState) {
                    if (powerState == OsPowerState.DESKTOP &&
                        Build.VERSION.SDK_INT >= Build.VERSION_CODES.Q &&
                        !askedStepPermission
                    ) {
                        val granted = ContextCompat.checkSelfPermission(
                            activity,
                            Manifest.permission.ACTIVITY_RECOGNITION
                        ) == PackageManager.PERMISSION_GRANTED
                        if (granted) {
                            viewModel.refreshStepSensor()
                        } else {
                            askedStepPermission = true
                            stepPermissionLauncher.launch(Manifest.permission.ACTIVITY_RECOGNITION)
                        }
                    }
                }

                DisposableEffect(lifecycleOwner) {
                    val observer = LifecycleEventObserver { _, event ->
                        if (event == Lifecycle.Event.ON_RESUME) {
                            viewModel.onAppResumed()
                        }
                    }
                    lifecycleOwner.lifecycle.addObserver(observer)
                    onDispose {
                        lifecycleOwner.lifecycle.removeObserver(observer)
                    }
                }

                DisposableEffect(brightness) {
                    try {
                        val lp = activity.window.attributes
                        lp.screenBrightness = brightness.coerceIn(0.05f, 1.0f)
                        activity.window.attributes = lp
                    } catch (e: Exception) {
                        e.printStackTrace()
                    }
                    onDispose { }
                }

                Box(
                    modifier = Modifier
                        .fillMaxSize()
                        .drawWithContent {
                            drawContent()
                            if (brightness < 0.98f) {
                                val dimAlpha = (1f - brightness.coerceIn(0.1f, 1.0f)) * 0.78f
                                drawRect(Color.Black.copy(alpha = dimAlpha))
                            }
                        }
                ) {
                    when (powerState) {
                    OsPowerState.BOOTING -> {
                        OsosBootScreen(
                            progress = bootProgress,
                            logs = bootLogs,
                            onSkip = { viewModel.skipBoot() }
                        )
                    }

                    OsPowerState.FACTORY_SETUP -> {
                        FactorySetupWizard(
                            onCompleteSetup = { deviceName, accentColor ->
                                viewModel.completeFactorySetup(deviceName, accentColor)
                            }
                        )
                    }

                    OsPowerState.INSTALLING_UPDATE -> {
                        OsosUpdateInstallScreen(
                            progress = updateState.installProgress,
                            remainingSeconds = updateState.installRemainingSeconds,
                            statusText = updateState.installStatusText,
                            packageTitle = updateState.availableUpdate?.version ?: "Osos V2.3 Liquid Origin Beta",
                            onTurboAccelerate = { viewModel.accelerateInstall() }
                        )
                    }

                    OsPowerState.OFF -> {
                        DevicePoweredOffScreen(onPowerOn = { viewModel.powerOn() })
                    }

                    OsPowerState.LOCK_SCREEN -> {
                        OsosLockScreen(
                            settings = lockScreenSettings,
                            flashlightActive = flashlightActive,
                            notificationMessage = systemNotification,
                            batteryLevel = batteryLevel,
                            isBatteryCharging = isBatteryCharging,
                            wallpaperTheme = desktopWidgetSettings.wallpaperTheme,
                            isMusicPlaying = isMusicPlaying,
                            currentTrackIndex = currentTrackIndex,
                            realMediaState = realMediaState,
                            onToggleMusicPlayPause = { viewModel.toggleMusicPlayPause() },
                            onNextTrack = { viewModel.nextTrack() },
                            onPrevTrack = { viewModel.prevTrack() },
                            onDoubleTap = { viewModel.openLiquidIsland() },
                            onUnlock = { viewModel.unlockScreen() },
                            onOpenEmergencyCamera = { viewModel.unlockAndLaunchCamera() },
                            onToggleFlashlight = { viewModel.toggleFlashlight() }
                        )
                    }

                    OsPowerState.DESKTOP -> {
                        val isAnyOverlayOpen = isQuickSettingsOpen || isRecentsOpen || isPowerMenuOpen || isAgentOpen || isLiquidIslandOpen
                        val backdropBlur by animateDpAsState(
                            targetValue = if (isAnyOverlayOpen) 34.dp else 0.dp,
                            animationSpec = tween(165),
                            label = "osos_backdrop_blur"
                        )

                        BackHandler(enabled = isPowerMenuOpen || isLiquidIslandOpen || isAgentOpen || currentApp != null || isQuickSettingsOpen || isRecentsOpen) {
                            if (isPowerMenuOpen) {
                                viewModel.closePowerMenu()
                            } else if (isLiquidIslandOpen) {
                                viewModel.closeLiquidIsland()
                            } else if (isAgentOpen) {
                                viewModel.closeAgent()
                            } else if (isRecentsOpen) {
                                viewModel.closeRecents()
                            } else if (isQuickSettingsOpen) {
                                viewModel.closeQuickSettings()
                            } else if (currentApp != null) {
                                viewModel.closeCurrentApp()
                            }
                        }

                        Box(modifier = Modifier.fillMaxSize()) {
                            Box(
                                modifier = Modifier
                                    .fillMaxSize()
                                    .blur(backdropBlur)
                            ) {
                                Scaffold(
                                    modifier = Modifier.fillMaxSize(),
                                    containerColor = Color.Black,
                            topBar = {
                                OsosTopBar(
                                    notificationMessage = systemNotification,
                                    turboMode = kernelStats.turboMode,
                                    drift1Enabled = kernelStats.drift1Enabled,
                                    batteryLevel = batteryLevel,
                                    isCharging = isBatteryCharging,
                                    multiLaunchedApps = multiLaunchedApps,
                                    currentApp = currentApp,
                                    onSwitchMultiApp = { viewModel.openApp(it) },
                                    onCloseMultiBar = { viewModel.clearMultiLaunchedApps() },
                                    onStatusClick = { viewModel.toggleQuickSettings() }
                                )
                            },
                            bottomBar = {
                                OsosBottomNavigationBar(
                                    canGoBack = currentApp != null || isQuickSettingsOpen || isRecentsOpen,
                                    onBack = {
                                        if (isLiquidIslandOpen) {
                                            viewModel.closeLiquidIsland()
                                        } else if (isAgentOpen) {
                                            viewModel.closeAgent()
                                        } else if (isRecentsOpen) {
                                            viewModel.closeRecents()
                                        } else if (isQuickSettingsOpen) {
                                            viewModel.closeQuickSettings()
                                        } else if (currentApp != null) {
                                            viewModel.closeCurrentApp()
                                        }
                                    },
                                    onHome = {
                                        viewModel.closeLiquidIsland()
                                        viewModel.closeAgent()
                                        viewModel.closeRecents()
                                        viewModel.closeQuickSettings()
                                        viewModel.closeCurrentApp()
                                    },
                                    onRecents = {
                                        viewModel.toggleRecents()
                                    },
                                    onPower = {
                                        viewModel.togglePowerMenu()
                                    }
                                )
                            }
                        ) { paddingValues ->
                            var lastRenderedApp by remember { mutableStateOf<OsAppId?>(currentApp) }
                            if (currentApp != null) {
                                lastRenderedApp = currentApp
                            }

                            val isAppOpen = currentApp != null
                            val desktopScale by animateFloatAsState(
                                targetValue = if (isAppOpen) 0.90f else 1f,
                                animationSpec = spring(dampingRatio = 0.86f, stiffness = 580f),
                                label = "desktop_app_zoom_scale"
                            )
                            val desktopAlpha by animateFloatAsState(
                                targetValue = if (isAppOpen) 0.35f else 1f,
                                animationSpec = tween(150),
                                label = "desktop_app_zoom_alpha"
                            )

                            Box(
                                modifier = Modifier
                                    .fillMaxSize()
                                    .padding(paddingValues)
                            ) {
                                // Smoothly scaling Background Desktop Layer (always stays warm for zero-lag iOS open/close zoom)
                                Box(
                                    modifier = Modifier
                                        .fillMaxSize()
                                        .graphicsLayer {
                                            scaleX = desktopScale
                                            scaleY = desktopScale
                                            alpha = desktopAlpha
                                        }
                                ) {
                                    OsosDesktopScreen(
                                        kernelStats = kernelStats,
                                        installedPhoneApps = installedPhoneApps,
                                        widgetSettings = desktopWidgetSettings,
                                        appOrderKeys = desktopAppOrder,
                                        stepsCount = stepsCount,
                                        stepsState = stepsState,
                                        flashlightActive = flashlightActive,
                                        isMusicPlaying = isMusicPlaying,
                                        currentTrackIndex = currentTrackIndex,
                                        musicProgress = musicProgress,
                                        musicElapsedText = musicElapsedText,
                                        realMediaState = realMediaState,
                                        onRequestMediaAccess = { viewModel.openNotificationAccessSettings() },
                                        onUpdateWidgetSettings = { viewModel.updateDesktopWidgetSettings(it) },
                                        onUpdateAppOrder = { viewModel.updateDesktopAppOrder(it) },
                                        onToggleMusicPlayPause = { viewModel.toggleMusicPlayPause() },
                                        onSelectTrack = { idx -> viewModel.selectTrack(idx) },
                                        onNextTrack = { viewModel.nextTrack() },
                                        onPrevTrack = { viewModel.prevTrack() },
                                        onAddSteps = { delta -> viewModel.addSteps(delta) },
                                        onResetSteps = { viewModel.resetStepsToday() },
                                        onSetDailyStepGoal = { goal -> viewModel.setDailyStepGoal(goal) },
                                        onRefreshStepSensor = { viewModel.refreshStepSensor() },
                                        onToggleDrift1 = { viewModel.toggleDrift1Mode() },
                                        onToggleTurboMode = { viewModel.toggleTurboMode() },
                                        onToggleFlashlight = { viewModel.toggleFlashlight() },
                                        onDoubleTap = { viewModel.openLiquidIsland() },
                                        onOpenApp = { appId -> viewModel.openApp(appId) },
                                        onLaunchPhoneApp = { pkg -> viewModel.launchPhoneApp(pkg) },
                                        onOpenAgent = { viewModel.openAgent() },
                                        onOpenQuickSettings = { viewModel.toggleQuickSettings() }
                                    )
                                }

                                // Fast, Fluid iOS-style App Open & Close Zoom Transition
                                AnimatedVisibility(
                                    visible = isAppOpen,
                                    enter = fadeIn(tween(115)) + scaleIn(
                                        initialScale = 0.80f,
                                        animationSpec = spring(dampingRatio = 0.86f, stiffness = 640f)
                                    ),
                                    exit = fadeOut(tween(125)) + scaleOut(
                                        targetScale = 0.82f,
                                        animationSpec = tween(155, easing = FastOutSlowInEasing)
                                    )
                                ) {
                                    val appToShow = currentApp ?: lastRenderedApp
                                    if (appToShow != null) {
                                        Box(
                                            modifier = Modifier
                                                .fillMaxSize()
                                                .clickable(
                                                    interactionSource = remember { MutableInteractionSource() },
                                                    indication = null
                                                ) {}
                                        ) {
                                            when (appToShow) {
                                        OsAppId.FILES -> {
                                            FilesApp(
                                                currentPath = currentPath,
                                                files = currentFiles,
                                                viewingFilePath = viewingFilePath,
                                                viewingFileContent = viewingFileContent,
                                                onNavigateToFolder = { viewModel.navigateToFolder(it) },
                                                onNavigateUp = { viewModel.navigateUpFolder() },
                                                onOpenFile = { viewModel.openTextFileForViewing(it) },
                                                onSaveTextFile = { viewModel.saveCurrentTextFile(it) },
                                                onCloseViewer = { viewModel.closeTextFileViewer() },
                                                onCreateNewFile = { name, content ->
                                                    viewModel.createNewFileInCurrentFolder(name, content)
                                                },
                                                onCreateNewFolder = { name ->
                                                    viewModel.createNewFolderInCurrentFolder(name)
                                                },
                                                onDeleteItem = { viewModel.deleteItem(it) },
                                                onRefresh = { viewModel.refreshFiles() },
                                                onOpenImageInEditor = { viewModel.startEditingImage(it) }
                                            )
                                        }

                                        OsAppId.CAMERA -> {
                                            CameraApp(
                                                lastCapturedPhoto = lastCapturedPhoto,
                                                onPhotoCaptured = { bitmap -> viewModel.onPhotoCaptured(bitmap) },
                                                onOpenImageEditor = { path -> viewModel.startEditingImage(path) },
                                                onClose = { viewModel.closeCurrentApp() }
                                            )
                                        }

                                        OsAppId.IMAGE_EDITOR -> {
                                            ImageEditorApp(
                                                editState = photoEditState,
                                                fsManager = viewModel.fsManager,
                                                onSaveBitmap = { bitmap -> viewModel.saveEditedPhoto(bitmap) },
                                                onClose = { viewModel.closeCurrentApp() }
                                            )
                                        }

                                        OsAppId.VIDEO_CALL -> {
                                            VideoCallSettingsApp(
                                                settings = videoCallSettings,
                                                onUpdateVirtualBackground = { viewModel.updateVirtualBackground(it) },
                                                onToggleBeauty = { viewModel.toggleBeautyFilter(it) },
                                                onSetBeautyStrength = { viewModel.setBeautyStrength(it) },
                                                onToggleLighting = { viewModel.toggleLightingBoost(it) },
                                                onToggleNoiseSuppression = { viewModel.toggleNoiseSuppression(it) },
                                                onToggleLowLatency = { viewModel.toggleLowLatency(it) },
                                                onSetResolution = { viewModel.setVideoResolution(it) },
                                                onToggleCall = { viewModel.toggleCallSimulation() },
                                                onClose = { viewModel.closeCurrentApp() }
                                            )
                                        }

                                        OsAppId.SETTINGS -> {
                                            SettingsApp(
                                                updateState = updateState,
                                                kernelStats = kernelStats,
                                                lockScreenSettings = lockScreenSettings,
                                                creatorItems = creatorItems,
                                                isAgentEnabled = isAgentEnabled,
                                                realMemoryInfo = realMemoryInfo,
                                                isCleaning = isCleaning,
                                                lastCleanResult = lastCleanResult,
                                                onCleanRam = { viewModel.cleanRealRam() },
                                                onCleanRom = { viewModel.cleanRealRom() },
                                                onCleanBoth = { viewModel.cleanBothRamAndRom() },
                                                onRefreshMemory = { viewModel.refreshRealMemoryInfo() },
                                                onToggleAgentEnabled = { viewModel.toggleAgentEnabled(it) },
                                                onOpenAgent = { viewModel.openAgent() },
                                                onCheckForUpdates = { viewModel.checkForUpdates() },
                                                onStartDownloadUpdate = { viewModel.startDownloadUpdate() },
                                                onStartDownloadBetaUpdate = { viewModel.startDownloadBetaUpdate() },
                                                onAccelerateDownload = { viewModel.accelerateDownload() },
                                                onRebootToInstall = { viewModel.rebootToInstallUpdate() },
                                                onToggleBetaProgram = { viewModel.toggleBetaProgram(it) },
                                                onUpdateLockScreenSettings = { viewModel.updateLockScreenSettings(it) },
                                                oneFingerJiggleEnabled = desktopWidgetSettings.enableOneFingerJiggle,
                                                onToggleOneFingerJiggle = { viewModel.toggleOneFingerJiggle(it) },
                                                onLockScreenNow = { viewModel.lockScreen() },
                                                onAddCreatorItem = { title, cat, content ->
                                                    viewModel.addCreatorItem(title, cat, content)
                                                },
                                                onDeleteCreatorItem = { id -> viewModel.deleteCreatorItem(id) },
                                                onToggleAutoUpdateWifi = { viewModel.toggleAutoUpdateWifi(it) },
                                                onToggleTurboMode = { viewModel.toggleTurboMode() },
                                                onToggleDrift1 = { viewModel.toggleDrift1Mode() },
                                                onFactoryReset = { viewModel.performFactoryReset() },
                                                onReboot = { viewModel.reboot() },
                                                onPowerOff = { viewModel.powerOff() },
                                                onClose = { viewModel.closeCurrentApp() }
                                            )
                                        }

                                        OsAppId.TERMINAL -> {
                                            TerminalApp(
                                                kernelStats = kernelStats,
                                                onClose = { viewModel.closeCurrentApp() }
                                            )
                                        }

                                        OsAppId.NOTES -> {
                                            NotesApp(
                                                fsManager = viewModel.fsManager,
                                                onShowNotification = { viewModel.showNotification(it) },
                                                onClose = { viewModel.closeCurrentApp() }
                                            )
                                        }

                                        OsAppId.GALLERY -> {
                                            GalleryApp(
                                                fsManager = viewModel.fsManager,
                                                onOpenImageEditor = { path -> viewModel.startEditingImage(path) },
                                                onImportPhotoFromUri = { uri -> viewModel.importPhotoFromUri(uri) },
                                                onDeletePhoto = { path -> viewModel.deletePhoto(path) },
                                                onOpenCamera = { viewModel.openApp(OsAppId.CAMERA) },
                                                onClose = { viewModel.closeCurrentApp() }
                                            )
                                        }
                                    }
                                }
                            }
                        }
                    }
                }
            }

                            // Quick Settings Control Center Overlay (above blurred screen)
                            AnimatedVisibility(
                                visible = isQuickSettingsOpen,
                                enter = fadeIn(tween(150)) + slideInVertically(
                                    animationSpec = spring(dampingRatio = 0.86f, stiffness = 580f)
                                ) { -it / 5 } + scaleIn(
                                    initialScale = 0.94f,
                                    animationSpec = spring(dampingRatio = 0.86f, stiffness = 580f)
                                ),
                                exit = fadeOut(tween(130)) + slideOutVertically(tween(150)) { -it / 6 }
                            ) {
                                QuickSettingsDrawer(
                                    isOpen = isQuickSettingsOpen,
                                    kernelStats = kernelStats,
                                    controlCenterSettings = controlCenterSettings,
                                    activeTileIds = quickTileIds,
                                    onUpdateControlCenterSettings = { viewModel.updateControlCenterSettings(it) },
                                    onUpdateActiveTileIds = { viewModel.updateQuickTileIds(it) },
                                    wifiActive = wifiActive,
                                    bluetoothActive = bluetoothActive,
                                    flashlightActive = flashlightActive,
                                    flashlightMode = flashlightMode,
                                    brightness = brightness,
                                    mediaVolume = mediaVolume,
                                    batteryLevel = batteryLevel,
                                    isBatteryCharging = isBatteryCharging,
                                    isMusicPlaying = isMusicPlaying,
                                    currentTrackIndex = currentTrackIndex,
                                    realMediaState = realMediaState,
                                    onToggleWifi = { viewModel.toggleWifi() },
                                    onToggleBluetooth = { viewModel.toggleBluetooth() },
                                    onToggleFlashlight = { viewModel.toggleFlashlight() },
                                    onSelectFlashlightMode = { viewModel.setFlashlightMode(it) },
                                    onUpdateBrightness = { viewModel.updateBrightness(it) },
                                    onUpdateMediaVolume = { viewModel.updateMediaVolume(it) },
                                    onToggleTurbo = { viewModel.toggleTurboMode() },
                                    onToggleDrift1 = { viewModel.toggleDrift1Mode() },
                                    onToggleMusicPlayPause = { viewModel.toggleMusicPlayPause() },
                                    onNextTrack = { viewModel.nextTrack() },
                                    onPrevTrack = { viewModel.prevTrack() },
                                    onOpenSettings = { viewModel.openApp(OsAppId.SETTINGS) },
                                    onQuickLock = { viewModel.lockScreen() },
                                    onQuickCamera = { viewModel.openApp(OsAppId.CAMERA) },
                                    onPowerClick = { viewModel.togglePowerMenu() },
                                    onClose = { viewModel.closeQuickSettings() }
                                )
                            }

                            // App Switcher (Tabs Overview & Close Tabs)
                            AppSwitcherScreen(
                                isOpen = isRecentsOpen,
                                openedApps = openedApps,
                                currentApp = currentApp,
                                onSelectApp = { appId -> viewModel.openApp(appId) },
                                onCloseApp = { appId -> viewModel.closeAppTab(appId) },
                                onCloseAll = { viewModel.closeAllAppTabs() },
                                onDismiss = { viewModel.closeRecents() }
                            )

                            // Power Menu Overlay (frosted liquid glass above blurred screen)
                            PowerMenuDialog(
                                isOpen = isPowerMenuOpen,
                                onDismiss = { viewModel.closePowerMenu() },
                                onReboot = { viewModel.reboot() },
                                onPowerOff = { viewModel.powerOff() },
                                onLock = if (updateState.hasLockScreenFeature) { { viewModel.lockScreen() } } else null
                            )

                            // Osos Agent Dialog (Classic Siri-style Voice/Command Assistant)
                            OsosAgentDialog(
                                isOpen = isAgentOpen,
                                onDismiss = { viewModel.closeAgent() },
                                onExecuteCommand = { command, onResult ->
                                    viewModel.processAgentCommand(command, onResult)
                                }
                            )

                            // Apple Liquid Dynamic Island Overlay (Interactive Siri-style local capsule)
                            AppleLiquidIslandOverlay(
                                isOpen = isLiquidIslandOpen,
                                onDismiss = { viewModel.closeLiquidIsland() },
                                onExecuteCommand = { command, onResult ->
                                    viewModel.processAgentCommand(command, onResult)
                                }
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
fun DevicePoweredOffScreen(onPowerOn: () -> Unit) {
    val infiniteTransition = rememberInfiniteTransition(label = "power_pulse")
    val alphaPulse by infiniteTransition.animateFloat(
        initialValue = 0.3f,
        targetValue = 0.9f,
        animationSpec = infiniteRepeatable(
            animation = tween(1200, easing = FastOutSlowInEasing),
            repeatMode = RepeatMode.Reverse
        ),
        label = "pulse"
    )

    Box(
        modifier = Modifier
            .fillMaxSize()
            .background(Color.Black),
        contentAlignment = Alignment.Center
    ) {
        Column(
            horizontalAlignment = Alignment.CenterHorizontally,
            verticalArrangement = Arrangement.Center
        ) {
            Box(
                modifier = Modifier
                    .size(80.dp)
                    .clip(CircleShape)
                    .background(Color(0xFF1E293B).copy(alpha = alphaPulse))
                    .clickable { onPowerOn() },
                contentAlignment = Alignment.Center
            ) {
                Icon(
                    imageVector = Icons.Default.PowerSettingsNew,
                    contentDescription = "Включи Osos",
                    tint = OsosCyan,
                    modifier = Modifier.size(40.dp)
                )
            }

            Spacer(modifier = Modifier.height(20.dp))

            Text(
                text = "Osos устройството е изключено",
                color = Color.White,
                fontSize = 16.sp,
                fontWeight = FontWeight.Bold
            )

            Spacer(modifier = Modifier.height(6.dp))

            Text(
                text = "Докоснете бутона за стартиране на ядрото",
                color = Color(0xFF64748B),
                fontSize = 12.sp,
                fontFamily = FontFamily.Monospace
            )
        }
    }
}
