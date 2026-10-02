package com.example.viewmodel

import android.app.Application
import android.graphics.Bitmap
import androidx.lifecycle.AndroidViewModel
import androidx.lifecycle.viewModelScope
import com.example.fs.OsosFileSystemManager
import com.example.fs.OsosPersistenceManager
import com.example.model.CreatorItem
import com.example.model.FilterPreset
import com.example.model.KernelStats
import com.example.model.LockScreenSettings
import com.example.model.OsAppId
import com.example.model.OsFile
import com.example.model.OsPowerState
import com.example.model.PhotoEditState
import com.example.model.SystemUpdatePackage
import com.example.model.UpdateState
import com.example.model.VideoCallSettings
import com.example.model.VirtualBackground
import kotlinx.coroutines.delay
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.asStateFlow
import kotlinx.coroutines.launch
import java.text.SimpleDateFormat
import java.util.Date
import java.util.Locale

class OsosViewModel(application: Application) : AndroidViewModel(application) {

    val fsManager = OsosFileSystemManager(application.applicationContext)
    val persistenceManager = OsosPersistenceManager(application.applicationContext, fsManager.rootDir)

    // Power & Boot State
    private val _powerState = MutableStateFlow(OsPowerState.BOOTING)
    val powerState: StateFlow<OsPowerState> = _powerState.asStateFlow()

    private val _bootProgress = MutableStateFlow(0f)
    val bootProgress: StateFlow<Float> = _bootProgress.asStateFlow()

    private val _bootLogs = MutableStateFlow<List<String>>(emptyList())
    val bootLogs: StateFlow<List<String>> = _bootLogs.asStateFlow()

    // Apps & UI State
    private val _currentApp = MutableStateFlow<OsAppId?>(null)
    val currentApp: StateFlow<OsAppId?> = _currentApp.asStateFlow()

    private val _openedApps = MutableStateFlow<List<OsAppId>>(listOf(OsAppId.FILES))
    val openedApps: StateFlow<List<OsAppId>> = _openedApps.asStateFlow()

    private val _isRecentsOpen = MutableStateFlow(false)
    val isRecentsOpen: StateFlow<Boolean> = _isRecentsOpen.asStateFlow()

    private val _isQuickSettingsOpen = MutableStateFlow(false)
    val isQuickSettingsOpen: StateFlow<Boolean> = _isQuickSettingsOpen.asStateFlow()

    private val _isPowerMenuOpen = MutableStateFlow(false)
    val isPowerMenuOpen: StateFlow<Boolean> = _isPowerMenuOpen.asStateFlow()

    // File System State
    private val _currentFolderPath = MutableStateFlow("/root")
    val currentFolderPath: StateFlow<String> = _currentFolderPath.asStateFlow()

    private val _currentFiles = MutableStateFlow<List<OsFile>>(emptyList())
    val currentFiles: StateFlow<List<OsFile>> = _currentFiles.asStateFlow()

    private val _viewingTextFilePath = MutableStateFlow<String?>(null)
    val viewingTextFilePath: StateFlow<String?> = _viewingTextFilePath.asStateFlow()

    private val _viewingTextFileContent = MutableStateFlow("")
    val viewingTextFileContent: StateFlow<String> = _viewingTextFileContent.asStateFlow()

    // Camera & Image Editing - loaded from persistent storage
    private val _lastCapturedPhoto = MutableStateFlow<OsFile?>(null)
    val lastCapturedPhoto: StateFlow<OsFile?> = _lastCapturedPhoto.asStateFlow()

    private val _photoEditState = MutableStateFlow(
        PhotoEditState(
            imagePath = persistenceManager.loadLastPhotoPath() ?: "",
            showWatermark = persistenceManager.loadWatermarkEnabled()
        )
    )
    val photoEditState: StateFlow<PhotoEditState> = _photoEditState.asStateFlow()

    // Video Call - loaded from persistent storage
    private val _videoCallSettings = MutableStateFlow(persistenceManager.loadVideoCallSettings())
    val videoCallSettings: StateFlow<VideoCallSettings> = _videoCallSettings.asStateFlow()

    // Updates - loaded from persistent storage
    private val _updateState = MutableStateFlow(persistenceManager.loadUpdateState())
    val updateState: StateFlow<UpdateState> = _updateState.asStateFlow()

    // Creator Feature Items - loaded from persistent storage
    private val _creatorItems = MutableStateFlow(persistenceManager.loadCreatorItems())
    val creatorItems: StateFlow<List<CreatorItem>> = _creatorItems.asStateFlow()

    // Lock Screen Settings - loaded from persistent storage
    private val _lockScreenSettings = MutableStateFlow(persistenceManager.loadLockScreenSettings())
    val lockScreenSettings: StateFlow<LockScreenSettings> = _lockScreenSettings.asStateFlow()

    // Kernel Stats - loaded from persistent storage
    private val savedTurbo = persistenceManager.loadKernelTurboMode()
    private val _kernelStats = MutableStateFlow(
        KernelStats(
            turboMode = savedTurbo,
            cpuFrequency = if (savedTurbo) "4.20 GHz (Turbo Boost)" else "2.80 GHz (Eco)",
            cpuLoadPercent = if (savedTurbo) 8 else 18
        )
    )
    val kernelStats: StateFlow<KernelStats> = _kernelStats.asStateFlow()

    // Quick Settings - loaded from persistent storage
    private val _wifiActive = MutableStateFlow(persistenceManager.loadWifiActive())
    val wifiActive: StateFlow<Boolean> = _wifiActive.asStateFlow()

    private val _bluetoothActive = MutableStateFlow(persistenceManager.loadBluetoothActive())
    val bluetoothActive: StateFlow<Boolean> = _bluetoothActive.asStateFlow()

    private val _flashlightActive = MutableStateFlow(persistenceManager.loadFlashlightActive())
    val flashlightActive: StateFlow<Boolean> = _flashlightActive.asStateFlow()

    private val _brightness = MutableStateFlow(persistenceManager.loadBrightness())
    val brightness: StateFlow<Float> = _brightness.asStateFlow()

    // Toast/Status message banner in OS
    private val _systemNotification = MutableStateFlow<String?>(null)
    val systemNotification: StateFlow<String?> = _systemNotification.asStateFlow()

    init {
        // Resolve last captured photo if file exists
        val savedPath = persistenceManager.loadLastPhotoPath()
        if (!savedPath.isNullOrEmpty()) {
            val file = fsManager.getPhysicalFile(savedPath)
            if (file.exists()) {
                _lastCapturedPhoto.value = OsFile(
                    name = file.name,
                    path = savedPath,
                    isDirectory = false,
                    sizeBytes = file.length(),
                    lastModified = file.lastModified(),
                    isImage = true,
                    extension = file.extension
                )
            }
        }

        startBootSequence()
        refreshFiles()
    }

    fun startBootSequence() {
        if (_updateState.value.isDownloadedPendingInstall) {
            startUpdateInstallationSequence()
            return
        }

        _powerState.value = OsPowerState.BOOTING
        _bootProgress.value = 0f
        _bootLogs.value = emptyList()

        viewModelScope.launch {
            val logs = listOf(
                "[0.0008s] Osos MicroKernel v6.1 loading...",
                "[0.0015s] Checking architecture: Native AArch64 (Pure hardware)",
                "[0.0023s] Status: Zero Android runtime overhead detected",
                "[0.0034s] Initializing Osos Direct Display HAL (120Hz)",
                "[0.0048s] Mounting OsFS ultra-fast NVMe journal storage (7240 MB/s)",
                "[0.0055s] Restoring persistent OS configuration from /root/system",
                "[0.0068s] Loading Camera DSP & Live Video Call neural engine",
                "[0.0079s] Security signature verified: By ososgroup (Boot #${persistenceManager.getBootCount()})",
                "[0.0090s] Osos OS Desktop environment ready"
            )

            for (i in logs.indices) {
                delay(280)
                _bootProgress.value = (i + 1).toFloat() / logs.size
                _bootLogs.value = _bootLogs.value + logs[i]
            }

            delay(350)
            if (_updateState.value.hasLockScreenFeature && _lockScreenSettings.value.isEnabled) {
                _powerState.value = OsPowerState.LOCK_SCREEN
            } else {
                _powerState.value = OsPowerState.DESKTOP
            }
            showNotification("Добре дошли в Osos OS! Всички настройки и файлове са запаметени.")
        }
    }

    fun skipBoot() {
        _bootProgress.value = 1f
        if (_updateState.value.hasLockScreenFeature && _lockScreenSettings.value.isEnabled) {
            _powerState.value = OsPowerState.LOCK_SCREEN
        } else {
            _powerState.value = OsPowerState.DESKTOP
        }
    }

    fun reboot() {
        _isPowerMenuOpen.value = false
        _currentApp.value = null
        startBootSequence()
    }

    fun powerOff() {
        _isPowerMenuOpen.value = false
        _currentApp.value = null
        _powerState.value = OsPowerState.OFF
    }

    fun powerOn() {
        startBootSequence()
    }

    fun openApp(appId: OsAppId) {
        if (!_openedApps.value.contains(appId)) {
            _openedApps.value = _openedApps.value + appId
        }
        _currentApp.value = appId
        _isRecentsOpen.value = false
        _isQuickSettingsOpen.value = false
        if (appId == OsAppId.FILES) {
            refreshFiles()
        }
    }

    fun toggleRecents() {
        if (!_isRecentsOpen.value && _currentApp.value != null) {
            val curr = _currentApp.value!!
            if (!_openedApps.value.contains(curr)) {
                _openedApps.value = _openedApps.value + curr
            }
        }
        _isRecentsOpen.value = !_isRecentsOpen.value
        _isQuickSettingsOpen.value = false
    }

    fun closeRecents() {
        _isRecentsOpen.value = false
    }

    fun closeAppTab(appId: OsAppId) {
        val updated = _openedApps.value.toMutableList()
        updated.remove(appId)
        _openedApps.value = updated
        if (_currentApp.value == appId) {
            _currentApp.value = updated.lastOrNull()
        }
        showNotification("Затворен таб: ${appId.title}")
    }

    fun closeAllAppTabs() {
        _openedApps.value = emptyList()
        _currentApp.value = null
        _isRecentsOpen.value = false
        showNotification("Всички отворени табове бяха затворени. RAM е освободена.")
    }

    fun closeCurrentApp() {
        if (_viewingTextFilePath.value != null) {
            _viewingTextFilePath.value = null
        } else {
            _currentApp.value = null
        }
    }

    fun toggleQuickSettings() {
        _isQuickSettingsOpen.value = !_isQuickSettingsOpen.value
    }

    fun closeQuickSettings() {
        _isQuickSettingsOpen.value = false
    }

    fun togglePowerMenu() {
        _isPowerMenuOpen.value = !_isPowerMenuOpen.value
    }

    fun closePowerMenu() {
        _isPowerMenuOpen.value = false
    }

    // --- Quick Settings Persistence ---
    fun toggleWifi() {
        val newVal = !_wifiActive.value
        _wifiActive.value = newVal
        persistenceManager.saveWifiActive(newVal)
        showNotification(if (newVal) "Wi-Fi 7: Свързан" else "Wi-Fi: Изключен")
    }

    fun toggleBluetooth() {
        val newVal = !_bluetoothActive.value
        _bluetoothActive.value = newVal
        persistenceManager.saveBluetoothActive(newVal)
        showNotification(if (newVal) "Bluetooth: Включен" else "Bluetooth: Изключен")
    }

    fun toggleFlashlight() {
        val newVal = !_flashlightActive.value
        _flashlightActive.value = newVal
        persistenceManager.saveFlashlightActive(newVal)
    }

    fun updateBrightness(value: Float) {
        _brightness.value = value
        persistenceManager.saveBrightness(value)
    }

    // --- File System Operations ---
    fun refreshFiles() {
        val files = fsManager.listFiles(_currentFolderPath.value)
        _currentFiles.value = files
    }

    fun navigateToFolder(path: String) {
        _currentFolderPath.value = path
        refreshFiles()
    }

    fun navigateUpFolder() {
        val current = _currentFolderPath.value.trim().removeSuffix("/")
        if (current == "/root" || current == "root" || current.isEmpty()) {
            return
        }
        val lastSlash = current.lastIndexOf('/')
        val parent = if (lastSlash <= 0) "/root" else current.substring(0, lastSlash)
        _currentFolderPath.value = parent
        refreshFiles()
    }

    fun openTextFileForViewing(file: OsFile) {
        val content = fsManager.readFileText(file.path)
        _viewingTextFilePath.value = file.path
        _viewingTextFileContent.value = content
    }

    fun saveCurrentTextFile(newContent: String) {
        val path = _viewingTextFilePath.value ?: return
        val success = fsManager.saveFileText(path, newContent)
        if (success) {
            _viewingTextFileContent.value = newContent
            refreshFiles()
            showNotification("Файлът е запаметен в OsFS!")
        } else {
            showNotification("Грешка при запаметяване!")
        }
    }

    fun closeTextFileViewer() {
        _viewingTextFilePath.value = null
    }

    fun createNewFileInCurrentFolder(name: String, content: String = "") {
        val success = fsManager.createNewFile(_currentFolderPath.value, name, content)
        if (success) {
            refreshFiles()
            showNotification("Файлът '$name' е запаметен!")
        } else {
            showNotification("Грешка или файлът вече съществува!")
        }
    }

    fun createNewFolderInCurrentFolder(name: String) {
        val success = fsManager.createNewFolder(_currentFolderPath.value, name)
        if (success) {
            refreshFiles()
            showNotification("Папката '$name' е запаметена!")
        } else {
            showNotification("Грешка или папката вече съществува!")
        }
    }

    fun deleteItem(path: String) {
        val success = fsManager.deleteItem(path)
        if (success) {
            refreshFiles()
            showNotification("Елементът беше изтрит.")
        } else {
            showNotification("Неуспешно изтриване.")
        }
    }

    // --- Camera & Photo Editing ---
    fun onPhotoCaptured(bitmap: Bitmap) {
        val timeStamp = SimpleDateFormat("yyyyMMdd_HHmmss", Locale.getDefault()).format(Date())
        val fileName = "OSOS_IMG_$timeStamp.jpg"
        val saved = fsManager.saveBitmap("/root/camera", fileName, bitmap)
        if (saved != null) {
            _lastCapturedPhoto.value = saved
            _photoEditState.value = _photoEditState.value.copy(imagePath = saved.path)
            persistenceManager.saveLastPhotoPath(saved.path)
            showNotification("Снимката е запаметена трайно в /root/camera/$fileName")
        }
    }

    fun startEditingImage(path: String) {
        _photoEditState.value = _photoEditState.value.copy(imagePath = path)
        persistenceManager.saveLastPhotoPath(path)
        openApp(OsAppId.IMAGE_EDITOR)
    }

    fun updatePhotoFilter(preset: FilterPreset) {
        _photoEditState.value = _photoEditState.value.copy(filterPreset = preset)
    }

    fun updatePhotoBrightness(value: Float) {
        _photoEditState.value = _photoEditState.value.copy(brightness = value)
    }

    fun updatePhotoContrast(value: Float) {
        _photoEditState.value = _photoEditState.value.copy(contrast = value)
    }

    fun updatePhotoSaturation(value: Float) {
        _photoEditState.value = _photoEditState.value.copy(saturation = value)
    }

    fun rotatePhoto() {
        val newRotation = (_photoEditState.value.rotationDegrees + 90) % 360
        _photoEditState.value = _photoEditState.value.copy(rotationDegrees = newRotation)
    }

    fun toggleWatermark() {
        val current = _photoEditState.value.showWatermark
        val newVal = !current
        _photoEditState.value = _photoEditState.value.copy(showWatermark = newVal)
        persistenceManager.saveWatermarkEnabled(newVal)
    }

    fun saveEditedPhoto(bitmap: Bitmap) {
        val timeStamp = SimpleDateFormat("yyyyMMdd_HHmmss", Locale.getDefault()).format(Date())
        val fileName = "OSOS_EDIT_$timeStamp.jpg"
        val saved = fsManager.saveBitmap("/root/pictures", fileName, bitmap)
        if (saved != null) {
            persistenceManager.saveLastPhotoPath(saved.path)
            refreshFiles()
            showNotification("Редактираната снимка е запаметена в /root/pictures/$fileName!")
        }
    }

    // --- Video Call Settings (Persistent) ---
    fun updateVirtualBackground(bg: VirtualBackground) {
        val updated = _videoCallSettings.value.copy(virtualBackground = bg)
        _videoCallSettings.value = updated
        persistenceManager.saveVideoCallSettings(updated)
    }

    fun toggleBeautyFilter(enabled: Boolean) {
        val updated = _videoCallSettings.value.copy(beautyFilterEnabled = enabled)
        _videoCallSettings.value = updated
        persistenceManager.saveVideoCallSettings(updated)
    }

    fun setBeautyStrength(strength: Float) {
        val updated = _videoCallSettings.value.copy(beautyStrength = strength)
        _videoCallSettings.value = updated
        persistenceManager.saveVideoCallSettings(updated)
    }

    fun toggleNoiseSuppression(enabled: Boolean) {
        val updated = _videoCallSettings.value.copy(noiseSuppressionEnabled = enabled)
        _videoCallSettings.value = updated
        persistenceManager.saveVideoCallSettings(updated)
    }

    fun toggleLowLatency(enabled: Boolean) {
        val updated = _videoCallSettings.value.copy(lowLatencyCodec = enabled)
        _videoCallSettings.value = updated
        persistenceManager.saveVideoCallSettings(updated)
    }

    fun setVideoResolution(res: String) {
        val updated = _videoCallSettings.value.copy(resolution = res)
        _videoCallSettings.value = updated
        persistenceManager.saveVideoCallSettings(updated)
    }

    fun toggleLightingBoost(enabled: Boolean) {
        val updated = _videoCallSettings.value.copy(lightingBoost = enabled)
        _videoCallSettings.value = updated
        persistenceManager.saveVideoCallSettings(updated)
    }

    fun toggleCallSimulation() {
        val current = _videoCallSettings.value.isCallActive
        _videoCallSettings.value = _videoCallSettings.value.copy(isCallActive = !current)
        if (!current) {
            showNotification("Свързано видео обаждане през нативното ядро.")
        } else {
            showNotification("Видео разговори: Обаждането приключи.")
        }
    }

    // --- Updates (Persistent) ---
    fun checkForUpdates() {
        if (_updateState.value.isChecking || _updateState.value.isDownloading) return

        viewModelScope.launch {
            _updateState.value = _updateState.value.copy(
                isChecking = true,
                checkStep = "Свързване със защитените сървъри на ososgroup..."
            )
            delay(750)

            _updateState.value = _updateState.value.copy(
                checkStep = "Проверка на криптографски ключ на MicroKernel v6.1..."
            )
            delay(800)

            _updateState.value = _updateState.value.copy(
                checkStep = "Анализ на налични софтуерни пакети за Osos Phone Ultra..."
            )
            delay(850)

            val now = SimpleDateFormat("dd.MM.yyyy HH:mm", Locale.getDefault()).format(Date())

            if (_updateState.value.isBetaEnrolled && !_updateState.value.isBetaInstalled) {
                // Beta update available with new lock screen (Time, Weather and more!)
                val betaPkg = SystemUpdatePackage(
                    version = "Osos 1.2.0-BETA Nova Horizon (Build OS-BETA-772)",
                    sizeMb = 210,
                    releaseDate = "02.10.2026",
                    title = "Бета програма: Нов начален екран с часовник и още!",
                    isBeta = true,
                    changelog = listOf(
                        "🕒 Нов интерактивен начален екран (Lock Screen) с голям часовник, час, минути, секунди и пълна дата.",
                        "🌤️ Вграден уиджет за прогноза за времето и температурен сензор (21°C • Слънчево).",
                        "⚡ Бързи преки пътища за камера и фенерче директно от заключения екран.",
                        "🎨 Пълна персонализация на стиловете на часовника от Настройки."
                    )
                )
                val updated = _updateState.value.copy(
                    isChecking = false,
                    checkStep = "",
                    lastChecked = now,
                    availableUpdate = betaPkg,
                    statusMessage = "Намерена е нова бета актуализация: ${betaPkg.version} (${betaPkg.sizeMb} MB)!"
                )
                _updateState.value = updated
                persistenceManager.saveUpdateState(updated)
                showNotification("Налична е нова бета актуализация с начален екран и часовник!")
            } else if (!_updateState.value.isInstalled) {
                // Found OTA update 1.1.0 with New Protection & Creator Feature!
                val otaPackage = SystemUpdatePackage()
                val updated = _updateState.value.copy(
                    isChecking = false,
                    checkStep = "",
                    lastChecked = now,
                    availableUpdate = otaPackage,
                    statusMessage = "Намерена е нова актуализация: ${otaPackage.version} (${otaPackage.sizeMb} MB)!"
                )
                _updateState.value = updated
                persistenceManager.saveUpdateState(updated)
                showNotification("Налична е нова актуализация от ososgroup с нова защита!")
            } else if (_updateState.value.isBetaInstalled) {
                val updated = _updateState.value.copy(
                    isChecking = false,
                    checkStep = "",
                    lastChecked = now,
                    availableUpdate = null,
                    statusMessage = "Системата работи с последната бета версия Osos 1.2.0-BETA Nova Horizon. Всички нови функции са активни."
                )
                _updateState.value = updated
                persistenceManager.saveUpdateState(updated)
                showNotification("Системата е напълно актуална с бета функциите.")
            } else {
                // Already installed and up to date
                val updated = _updateState.value.copy(
                    isChecking = false,
                    checkStep = "",
                    lastChecked = now,
                    availableUpdate = null,
                    statusMessage = "Системата е напълно актуална с Osos 1.1.0 Phoenix Shield. Можете да се запишете в Бета Програмата от Настройки за новия начален екран."
                )
                _updateState.value = updated
                persistenceManager.saveUpdateState(updated)
                showNotification("Системата работи с най-новата версия и защита.")
            }
        }
    }

    private var downloadJob: kotlinx.coroutines.Job? = null
    private var installJob: kotlinx.coroutines.Job? = null

    fun startDownloadUpdate() {
        if (_updateState.value.isDownloading) return

        _updateState.value = _updateState.value.copy(
            isDownloading = true,
            downloadProgress = 0f,
            downloadRemainingSeconds = 600,
            checkStep = "Свързване със защитения OTA сървър на ososgroup..."
        )

        downloadJob?.cancel()
        downloadJob = viewModelScope.launch {
            val totalSeconds = 600
            for (sec in 1..totalSeconds) {
                delay(1000)
                val remaining = totalSeconds - sec
                val progress = sec.toFloat() / totalSeconds
                val downloadedMb = (progress * 184).toInt()

                _updateState.value = _updateState.value.copy(
                    downloadProgress = progress,
                    downloadRemainingSeconds = remaining,
                    checkStep = "Изтегляне: $downloadedMb MB / 184 MB • Оставащо време: ${String.format("%02d:%02d", remaining / 60, remaining % 60)} мин."
                )

                if (remaining <= 0) break
            }

            finishDownload()
        }
    }

    fun accelerateDownload() {
        downloadJob?.cancel()
        viewModelScope.launch {
            _updateState.value = _updateState.value.copy(
                downloadProgress = 1f,
                downloadRemainingSeconds = 0,
                checkStep = "Изтеглен на 100% чрез Osos Turbo 4.2GHz (184 MB)!"
            )
            delay(300)
            finishDownload()
        }
    }

    private fun finishDownload() {
        val updated = _updateState.value.copy(
            isDownloading = false,
            downloadProgress = 1f,
            downloadRemainingSeconds = 0,
            isDownloadedPendingInstall = true,
            checkStep = "Пакетът е изтеглен напълно! Натиснете 'Рестартирай за инсталиране'.",
            statusMessage = "Актуализацията е изтеглена! Рестартирайте устройството, за да се инсталира на началния екран с таймер и проценти."
        )
        _updateState.value = updated
        persistenceManager.saveUpdateState(updated)
        showNotification("Пакетът е изтеглен! Рестартирайте за инсталация на началния екран.")
    }

    fun rebootToInstallUpdate() {
        _isPowerMenuOpen.value = false
        _currentApp.value = null
        startUpdateInstallationSequence()
    }

    fun startUpdateInstallationSequence() {
        _powerState.value = OsPowerState.INSTALLING_UPDATE
        _updateState.value = _updateState.value.copy(
            installProgress = 0f,
            installRemainingSeconds = 600,
            installStatusText = "[1/5] Проверка на криптографски ключ на пакета..."
        )

        installJob?.cancel()
        installJob = viewModelScope.launch {
            val totalSeconds = 600
            val steps = listOf(
                "[1/5] Проверка на цифров подпис на MicroKernel v6.1 от ososgroup...",
                "[2/5] Записване на новата хардуерна защита Osos Shield v2.0...",
                "[3/5] Криптиране на системните дялове на OsFS файловата система...",
                "[4/5] Добавяне на Студио за създаване (Creator Studio) в Настройки...",
                "[5/5] Финализиране на инсталацията и презареждане на ядрото..."
            )

            for (sec in 1..totalSeconds) {
                delay(1000)
                val remaining = totalSeconds - sec
                val progress = sec.toFloat() / totalSeconds
                val stepIdx = (progress * (steps.size - 1)).toInt().coerceIn(0, steps.size - 1)

                _updateState.value = _updateState.value.copy(
                    installProgress = progress,
                    installRemainingSeconds = remaining,
                    installStatusText = steps[stepIdx]
                )

                if (remaining <= 0) break
            }

            finalizeUpdateInstallation()
        }
    }

    fun accelerateInstall() {
        installJob?.cancel()
        viewModelScope.launch {
            _updateState.value = _updateState.value.copy(
                installProgress = 1f,
                installRemainingSeconds = 0,
                installStatusText = "Инсталацията приключи светкавично чрез Osos Turbo Core (4.20 GHz)!"
            )
            delay(400)
            finalizeUpdateInstallation()
        }
    }

    private fun finalizeUpdateInstallation() {
        val isBeta = _updateState.value.availableUpdate?.isBeta == true || _updateState.value.isBetaEnrolled
        val updated = _updateState.value.copy(
            isInstalled = true,
            isDownloadedPendingInstall = false,
            installProgress = 1f,
            installRemainingSeconds = 0,
            isBetaInstalled = if (isBeta) true else _updateState.value.isBetaInstalled,
            hasLockScreenFeature = if (isBeta) true else _updateState.value.hasLockScreenFeature,
            currentVersion = if (isBeta) "Osos 1.2.0-BETA Nova Horizon (Build OS-BETA-772)" else "Osos 1.1.0 Phoenix Shield (Build OS-9988)",
            securityPatch = "Osos Shield v2.0 (Подобрена хардуерна защита)",
            hasCreatorFeature = true,
            availableUpdate = null,
            statusMessage = if (isBeta)
                "Бета актуализацията е инсталирана успешно! Новият начален екран с часовник и време е активен и запаметен."
            else
                "Актуализацията е инсталирана успешно! Новата защита и функция за създаване са активни и запаметени."
        )
        _updateState.value = updated
        persistenceManager.saveUpdateState(updated)

        // Seed initial creator item if not present
        val existing = persistenceManager.loadCreatorItems().toMutableList()
        if (existing.none { it.title.contains("Osos Shield") }) {
            existing.add(
                0,
                CreatorItem(
                    id = System.currentTimeMillis().toString(),
                    title = "Osos Shield v2.0 Защита",
                    category = "Защита",
                    content = "Активирана нова хардуерна защита от ososgroup с нулево натоварване."
                )
            )
            persistenceManager.saveCreatorItems(existing)
            _creatorItems.value = existing
        }

        if (updated.hasLockScreenFeature && _lockScreenSettings.value.isEnabled) {
            _powerState.value = OsPowerState.LOCK_SCREEN
            showNotification("Добре дошли в новия начален екран на Osos Beta!")
        } else {
            _powerState.value = OsPowerState.DESKTOP
            showNotification("Актуализацията е завършена и запаметена!")
        }
    }

    fun toggleBetaProgram(enrolled: Boolean) {
        val updated = _updateState.value.copy(isBetaEnrolled = enrolled)
        _updateState.value = updated
        persistenceManager.saveUpdateState(updated)
        if (enrolled) {
            showNotification("Присъединихте се към Osos Beta Програмата!")
            checkForUpdates()
        } else {
            showNotification("Напускане на бета програмата.")
        }
    }

    fun lockScreen() {
        if (_updateState.value.hasLockScreenFeature && _lockScreenSettings.value.isEnabled) {
            _powerState.value = OsPowerState.LOCK_SCREEN
        } else {
            showNotification("Началният екран изисква бета актуализацията.")
        }
    }

    fun unlockScreen() {
        _powerState.value = OsPowerState.DESKTOP
    }

    fun unlockAndLaunchCamera() {
        _powerState.value = OsPowerState.DESKTOP
        openApp(OsAppId.CAMERA)
    }

    fun updateLockScreenSettings(newSettings: LockScreenSettings) {
        _lockScreenSettings.value = newSettings
        persistenceManager.saveLockScreenSettings(newSettings)
        showNotification("Настройките на началния екран са запаметени!")
    }

    fun addCreatorItem(title: String, category: String, content: String) {
        val newItem = CreatorItem(
            id = System.currentTimeMillis().toString(),
            title = title,
            category = category,
            content = content
        )
        val list = listOf(newItem) + _creatorItems.value
        _creatorItems.value = list
        persistenceManager.saveCreatorItems(list)
        showNotification("Създаден и запаметен нов елемент: $title")
    }

    fun deleteCreatorItem(id: String) {
        val list = _creatorItems.value.filterNot { it.id == id }
        _creatorItems.value = list
        persistenceManager.saveCreatorItems(list)
        showNotification("Елементът беше премахнат.")
    }

    fun toggleAutoUpdateWifi(enabled: Boolean) {
        val updated = _updateState.value.copy(autoUpdateWifi = enabled)
        _updateState.value = updated
        persistenceManager.saveUpdateState(updated)
    }

    // --- Kernel & Performance (Persistent) ---
    fun toggleTurboMode() {
        val current = _kernelStats.value.turboMode
        val next = !current
        _kernelStats.value = _kernelStats.value.copy(
            turboMode = next,
            cpuFrequency = if (next) "4.20 GHz (Turbo Boost)" else "2.80 GHz (Eco)",
            cpuLoadPercent = if (next) 8 else 18
        )
        persistenceManager.saveKernelTurboMode(next)
        showNotification(if (next) "Osos Turbo Режим активиран и запаметен (4.20 GHz)!" else "Стандартен режим запаметен.")
    }

    fun showNotification(message: String) {
        viewModelScope.launch {
            _systemNotification.value = message
            delay(3200)
            if (_systemNotification.value == message) {
                _systemNotification.value = null
            }
        }
    }
}
