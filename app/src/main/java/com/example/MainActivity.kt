package com.example

import android.os.Bundle
import androidx.activity.ComponentActivity
import androidx.activity.compose.BackHandler
import androidx.activity.compose.setContent
import androidx.activity.enableEdgeToEdge
import androidx.activity.viewModels
import androidx.compose.animation.AnimatedVisibility
import androidx.compose.animation.core.FastOutSlowInEasing
import androidx.compose.animation.core.RepeatMode
import androidx.compose.animation.core.animateFloat
import androidx.compose.animation.core.infiniteRepeatable
import androidx.compose.animation.core.rememberInfiniteTransition
import androidx.compose.animation.core.tween
import androidx.compose.animation.fadeIn
import androidx.compose.animation.fadeOut
import androidx.compose.foundation.background
import androidx.compose.foundation.clickable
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
import androidx.compose.runtime.getValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.text.font.FontFamily
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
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
import com.example.ui.components.AppSwitcherScreen
import com.example.ui.components.OsosLockScreen
import com.example.ui.components.OsosBottomNavigationBar
import com.example.ui.components.OsosTopBar
import com.example.ui.components.PowerMenuDialog
import com.example.ui.components.QuickSettingsDrawer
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
                val brightness by viewModel.brightness.collectAsStateWithLifecycle()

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

                when (powerState) {
                    OsPowerState.BOOTING -> {
                        OsosBootScreen(
                            progress = bootProgress,
                            logs = bootLogs,
                            onSkip = { viewModel.skipBoot() }
                        )
                    }

                    OsPowerState.INSTALLING_UPDATE -> {
                        OsosUpdateInstallScreen(
                            progress = updateState.installProgress,
                            remainingSeconds = updateState.installRemainingSeconds,
                            statusText = updateState.installStatusText,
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
                            onUnlock = { viewModel.unlockScreen() },
                            onOpenEmergencyCamera = { viewModel.unlockAndLaunchCamera() },
                            onToggleFlashlight = { viewModel.toggleFlashlight() }
                        )
                    }

                    OsPowerState.DESKTOP -> {
                        BackHandler(enabled = currentApp != null || isQuickSettingsOpen || isRecentsOpen) {
                            if (isRecentsOpen) {
                                viewModel.closeRecents()
                            } else if (isQuickSettingsOpen) {
                                viewModel.closeQuickSettings()
                            } else if (currentApp != null) {
                                viewModel.closeCurrentApp()
                            }
                        }

                        Scaffold(
                            modifier = Modifier.fillMaxSize(),
                            containerColor = Color.Black,
                            topBar = {
                                OsosTopBar(
                                    notificationMessage = systemNotification,
                                    turboMode = kernelStats.turboMode,
                                    onStatusClick = { viewModel.toggleQuickSettings() }
                                )
                            },
                            bottomBar = {
                                OsosBottomNavigationBar(
                                    canGoBack = currentApp != null || isQuickSettingsOpen || isRecentsOpen,
                                    onBack = {
                                        if (isRecentsOpen) {
                                            viewModel.closeRecents()
                                        } else if (isQuickSettingsOpen) {
                                            viewModel.closeQuickSettings()
                                        } else if (currentApp != null) {
                                            viewModel.closeCurrentApp()
                                        }
                                    },
                                    onHome = {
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
                            Box(
                                modifier = Modifier
                                    .fillMaxSize()
                                    .padding(paddingValues)
                            ) {
                                // Background Desktop or Current Active App
                                if (currentApp == null) {
                                    OsosDesktopScreen(
                                        kernelStats = kernelStats,
                                        onOpenApp = { appId -> viewModel.openApp(appId) },
                                        onOpenQuickSettings = { viewModel.toggleQuickSettings() }
                                    )
                                } else {
                                    when (currentApp!!) {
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
                                                onCheckForUpdates = { viewModel.checkForUpdates() },
                                                onStartDownloadUpdate = { viewModel.startDownloadUpdate() },
                                                onAccelerateDownload = { viewModel.accelerateDownload() },
                                                onRebootToInstall = { viewModel.rebootToInstallUpdate() },
                                                onToggleBetaProgram = { viewModel.toggleBetaProgram(it) },
                                                onUpdateLockScreenSettings = { viewModel.updateLockScreenSettings(it) },
                                                onLockScreenNow = { viewModel.lockScreen() },
                                                onAddCreatorItem = { title, cat, content ->
                                                    viewModel.addCreatorItem(title, cat, content)
                                                },
                                                onDeleteCreatorItem = { id -> viewModel.deleteCreatorItem(id) },
                                                onToggleAutoUpdateWifi = { viewModel.toggleAutoUpdateWifi(it) },
                                                onToggleTurboMode = { viewModel.toggleTurboMode() },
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
                                                onClose = { viewModel.closeCurrentApp() }
                                            )
                                        }
                                    }
                                }

                                // Quick Settings Overlay Drawer
                                AnimatedVisibility(
                                    visible = isQuickSettingsOpen,
                                    enter = fadeIn(),
                                    exit = fadeOut()
                                ) {
                                    QuickSettingsDrawer(
                                        isOpen = isQuickSettingsOpen,
                                        kernelStats = kernelStats,
                                        wifiActive = wifiActive,
                                        bluetoothActive = bluetoothActive,
                                        flashlightActive = flashlightActive,
                                        brightness = brightness,
                                        onToggleWifi = { viewModel.toggleWifi() },
                                        onToggleBluetooth = { viewModel.toggleBluetooth() },
                                        onToggleFlashlight = { viewModel.toggleFlashlight() },
                                        onUpdateBrightness = { viewModel.updateBrightness(it) },
                                        onToggleTurbo = { viewModel.toggleTurboMode() },
                                        onOpenSettings = { viewModel.openApp(OsAppId.SETTINGS) },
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

                                // Power Menu Dialog
                                PowerMenuDialog(
                                    isOpen = isPowerMenuOpen,
                                    onDismiss = { viewModel.closePowerMenu() },
                                    onReboot = { viewModel.reboot() },
                                    onPowerOff = { viewModel.powerOff() },
                                    onLock = if (updateState.hasLockScreenFeature) { { viewModel.lockScreen() } } else null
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
