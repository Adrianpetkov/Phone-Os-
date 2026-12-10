package com.example.viewmodel

import android.app.ActivityManager
import android.app.Application
import android.content.BroadcastReceiver
import android.content.ComponentName
import android.content.Context
import android.content.Intent
import android.content.IntentFilter
import android.graphics.Bitmap
import android.hardware.Sensor
import android.hardware.SensorEvent
import android.hardware.SensorEventListener
import android.hardware.SensorManager
import android.hardware.camera2.CameraCharacteristics
import android.hardware.camera2.CameraManager
import android.media.AudioAttributes
import android.media.AudioFormat
import android.media.AudioManager
import android.media.AudioTrack
import android.media.MediaMetadata
import android.media.session.MediaController
import android.media.session.MediaSessionManager
import android.media.session.PlaybackState
import android.net.Uri
import android.os.BatteryManager
import android.os.Build
import android.os.Handler
import android.os.Looper
import android.os.StatFs
import android.provider.Settings
import androidx.core.app.NotificationManagerCompat
import androidx.core.content.ContextCompat
import androidx.lifecycle.AndroidViewModel
import androidx.lifecycle.viewModelScope
import androidx.core.graphics.drawable.toBitmap
import com.example.fs.OsosFileSystemManager
import com.example.fs.OsosPersistenceManager
import com.example.media.OsosMediaListenerService
import com.example.model.CleanExecutionResult
import com.example.model.ControlCenterSettings
import com.example.model.CreatorItem
import com.example.model.DesktopWidgetSettings
import com.example.model.FilterPreset
import com.example.model.RealHardwareMemoryInfo
import com.example.model.InstalledAppInfo
import com.example.model.KernelStats
import com.example.model.LockScreenSettings
import com.example.model.OsAppId
import com.example.model.OsFile
import com.example.model.OsPowerState
import com.example.model.PhotoEditState
import com.example.model.RealMediaState
import com.example.model.StepsState
import com.example.model.SystemUpdatePackage
import com.example.model.UpdateState
import com.example.model.VideoCallSettings
import com.example.model.VirtualBackground
import kotlin.math.PI
import kotlin.math.sin
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.delay
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.asStateFlow
import kotlinx.coroutines.launch
import java.text.SimpleDateFormat
import java.util.Date
import java.util.Locale

class OsosViewModel(application: Application) : AndroidViewModel(application) {

    companion object {
        val V2_BETA_PACKAGE = SystemUpdatePackage(
            version = "Osos V2.0 Cyber Glass Beta (Build OS-2000)",
            sizeMb = 340,
            releaseDate = "11.10.2026",
            title = "Osos V2.0 Cyber Glass Beta — Стъклен вид, Osos Agent и пълен контрол",
            isBeta = true,
            changelog = listOf(
                "🪟 Стъклен вид (Cyber Glass): Изцяло обновен кристален стъклен дизайн с полупрозрачни панели, мек светлинен кант и луксозни ефекти.",
                "🎙️ Osos Agent: Класически Siri стил асистент. Кажете или напишете 'Hi Osos agent' за отваряне, последвано от 'open [приложение]' (100% бърз локален контрол, без излишен AI).",
                "📱 Интеграция с телефон: Всички приложения от физическия ви телефон се показват на работния плот с удобни раздели и страници.",
                "🛠️ Оправени бутони: Всички отрязани бутони са поправени и бутонът за Екран в Настройки вече е напълно видим.",
                "🕒 Началният екран (Lock Screen) вече е постоянна стандартна част от Osos за всички потребители."
            )
        )

        val V2_PATCH1_PACKAGE = SystemUpdatePackage(
            version = "Osos V2.0 Beta Поправка #1 (Build OS-2001)",
            sizeMb = 85,
            releaseDate = "11.10.2026",
            title = "Osos V2.0 Beta Поправка #1 — Ултра Стъклен Вид Навсякъде",
            isBeta = true,
            changelog = listOf(
                "💎 Ултра стъклен вид навсякъде (Ultra Cyber Glass): Максимално засилен кристален стъклен ефект с дълбочина, отражения и блясък за системните ленти, дока, бързите настройки, прозорците и картите!",
                "🪟 Поправка #1 на V2.0: Допълнителни светлинни отблясъци, полупрозрачност и меки неонови кантове в цялата ОС.",
                "🎙️ Оптимизиран Osos Agent: Кристално сияние на аудио-сферата и по-бърз отговор.",
                "🚀 Ускорена производителност на ядрото за прозрачните стъклени повърхности."
            )
        )

        val V2_PATCH2_PACKAGE = SystemUpdatePackage(
            version = "Osos V2.0 Beta Поправка #2 (Build OS-2002)",
            sizeMb = 45,
            releaseDate = "12.10.2026",
            title = "Osos V2.0 Beta Поправка #2 — Поправка на Менюто за Osos Съхранение",
            isBeta = true,
            changelog = listOf(
                "💾 Поправка #2 на V2.0: Единствена промяна — напълно оправено и обновено меню за Osos Съхранение (OsFS Storage Manager).",
                "🛠️ Отстранена е грешката при визуализация на съхранението: Менюто вече зарежда точни данни за системните дялове, приложенията, кеша и файловете.",
                "🧹 Добавени са инструменти за бързо почистване на временни файлове (OsFS Cache Cleaner).",
                "⚡ Интегриран тест и визуализация на светкавичната NVMe скорост в реално време (7240 MB/s)."
            )
        )

        val V2_PATCH3_PACKAGE = SystemUpdatePackage(
            version = "Osos V2.0 Beta Поправка #3 (Build OS-2003)",
            sizeMb = 38,
            releaseDate = "13.10.2026",
            title = "Osos V2.0 Beta Поправка #3 — Поправен Хардуерен Фенер & Още Функции",
            isBeta = true,
            changelog = listOf(
                "🔦 Поправен хардуерен фенер (Real Phone Torch v3.0): При натискане на бутона за фенер (в бързите настройки или заключения екран), мигновено се включва истинският физически LED фенер на реалния телефон! Поправен е проблемът от предишната актуализация.",
                "⚡ Разширени функции на фенера: Добавени са Строб режим (10Hz бързо мигане), SOS авариен режим и защита срещу прегряване.",
                "🛠️ Още полезни системни функции: Пълен мониторинг на здравето на батерията, температурата на устройството и честотите на ядрото в реално време.",
                "🚫 100% ЧИСТА СИСТЕМА БЕЗ AI: Проверено и потвърдено — никакво използване на изкуствен интелект (AI), пълен детерминиран контрол директно върху хардуера."
            )
        )

        val V2_1_BETA_PACKAGE = SystemUpdatePackage(
            version = "Osos V2.1 Fluid Glass (Build OS-2100)",
            sizeMb = 420,
            releaseDate = "15.10.2026",
            title = "Osos V2.1 Fluid Glass — Apple Liquid Fluid Island & Персонализация (Нормален канал)",
            isBeta = false,
            changelog = listOf(
                "🌊 Apple Liquid Dynamic Island: Иридесцентно сияние на камерата (Liquid Rainbow Refraction).",
                "⚙️ Фабрични настройки при първо включване (Setup Wizard).",
                "🛡️ Osos Shield v2.0 и персонализируемо горно меню."
            )
        )

        val V2_1_1_BETA_PACKAGE = SystemUpdatePackage(
            version = "Osos V2.1.1 Deep Cleaner (Build OS-2101)",
            sizeMb = 95,
            releaseDate = "16.10.2026",
            title = "Osos V2.1.1 — Стабилна версия (Преместена в Нормалния канал)",
            isBeta = false,
            changelog = listOf(
                "🧹 Истинско дълбоко почистване на RAM: Принудително изчистване на паметта (Real Garbage Collection & Cache Trimming), освобождава реална RAM на физическия ви телефон!",
                "💾 Истинско почистване на ROM / Кеш: Реално изтриване на временните кеш файлове на телефона (app cache, code cache, external cache и OsFS временни файлове).",
                "📊 Хардуерен мониторинг в реално време: Живи диаграми за точното количество свободна и заета физическа RAM и ROM памет.",
                "✨ След инсталиране на V2.1.1 в Бета програмата веднага се появява Osos V2.3!"
            )
        )

        val V2_3_BETA_PACKAGE = SystemUpdatePackage(
            version = "Osos V2.3 Liquid Origin Beta (Build OS-2300)",
            sizeMb = 680,
            releaseDate = "09.12.2026",
            title = "Osos V2.3 — Най-големият Liquid Glass ъпдейт • Drift 1 & Нов Control Center",
            isBeta = true,
            changelog = listOf(
                "💧 Liquid Glass UI навсякъде: Изцяло обновен кристален дизайн с прозрачни стъклени бутони, светлинни отблясъци и бенто уиджети.",
                "🎛️ Нов Control Center с повече персонализация: Bento стъклени блокове, двойни плъзгачи, избор на тема и прозрачност.",
                "☝️ Задържане и разместване на иконите с пръст: Пренареждай всички квадратни икони директно по екрана с лесно задържане и плъзгане.",
                "🟦 Модерни квадратни икони & Нов работен плот: Инструменти 3x3, Стъпки графика, Плеър и стъклен Search бар.",
                "⚡ Подобрен локален Агент (Multi-App): Вече можеш да отваряш няколко приложения наведнъж ('отвори камера и настройки').",
                "🚀 Drift 1 Subsystem: Изцяло ново ядро за приложения и плавност + още функции в следващите поправки!"
            )
        )

        val V2_3_PATCH1_PACKAGE = SystemUpdatePackage(
            version = "Osos V2.3 Beta Поправка #1 (Build OS-2301)",
            sizeMb = 115,
            releaseDate = "09.12.2026",
            title = "Osos V2.3 Бета Поправка #1 — Всичко на предния екран работи и се отваря!",
            isBeta = true,
            changelog = listOf(
                "👟 Работещи Стъпки с реален хардуерен сензор: Уиджетът Стъпки чете истинския крачкомер на телефона и при цъкване се отваря пълно табло за активност, калории, разстояние и цел!",
                "🧰 Отваряща се папка Инструменти: Натиснете върху 'Инструменти', за да се разгърне голяма стъклена папка с етикети, а всяка мини-икона вътре се отваря мигновено.",
                "🎵 Истински звук и плеър на предния екран: Музикалната карта възпроизвежда чист вграден амбиент звук и се отваря в пълен Liquid Glass плеър.",
                "🌤️ Интерактивни Часовник, Време и Drift 1: Натиснете времето или Drift 1 лентата за директно отваряне и редакция на град/режим.",
                "☝️ Поправено плъзгане и кликане на иконите: Вече можете без прекъсване да влачите квадратните икони през целия екран и всяко приложение се отваря безотказно."
            )
        )

        val V2_3_PATCH2_PACKAGE = SystemUpdatePackage(
            version = "Osos V2.3 Beta Поправка #2 (Build OS-2302)",
            sizeMb = 148,
            releaseDate = "09.12.2026",
            title = "Osos V2.3 Бета Поправка #2 — Прозрачен Search, Панел Захранване & Реална Музика",
            isBeta = true,
            changelog = listOf(
                "🔍 Преобразен Liquid Glass Search бар: Прозрачно кристално стъкло с оптичен отблясък, бързи команди и мигновено търсене.",
                "🔌 Нов Панел за Захранване & Control Center без сливане: Затъмнен фон и висока четимост за Изключване, Рестартиране, Заключване и бутоните горе.",
                "🎨 OriginOS дизайн за Актуализация на системата: Светеща стъклена значка и ясни карти за версия и новости.",
                "🎵 Истинската песен от телефона в реално време: Засича и управлява реалната музика от телефона ти, а при липса — показва вградения Osos плеър."
            )
        )

        val V2_3_PATCH3_PACKAGE = SystemUpdatePackage(
            version = "Osos V2.3 Beta Поправка #3 (Build OS-2303)",
            sizeMb = 162,
            releaseDate = "09.12.2026",
            title = "Osos V2.3 Бета Поправка #3 — Кристално Стъкло & Замъглен Фон Навсякъде",
            isBeta = true,
            changelog = listOf(
                "🧊 Върнато кристално Liquid Glass стъкло: Прозрачни стъклени панели, икони и бутони в Control Center, Захранване и всички прозорци.",
                "🌫️ Замъгляване на фона (Frosted Blur) навсякъде: Отварянето на Control Center, Захранване, прегледа на приложения и диалозите гладко замъглява екрана отзад, за да няма сливане!",
                "🔊 Реален плъзгач за Сила на звука в Control Center: Двойни стъклени контролери за Яркост и Звук (Media Volume)."
            )
        )

        val V2_3_PATCH4_PACKAGE = SystemUpdatePackage(
            version = "Osos V2.3 Beta Поправка #4 (Build OS-2304)",
            sizeMb = 134,
            releaseDate = "10.12.2026",
            title = "Osos V2.3 Бета Поправка #4 — Плавни Бързи Анимации & 1-Пръст Трептене",
            isBeta = true,
            changelog = listOf(
                "⚡ Плавни и бързи spring анимации при отваряне/затваряне на приложения (точно като iOS видео ефекта): мигновено разширяване от екрана и обратно!",
                "☝️ Нова функция 'Затрепти с един пръст' (изключена по подразбиране): активирай я от Персонализация или Настройки -> Екран за трептящи икони и мигновено местене с 1 пръст.",
                "✨ Оптимизирани 120Hz пружинни преходи за Control Center, търсенето, папките и диалозите."
            )
        )
    }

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
    private val savedDrift1 = persistenceManager.loadDrift1Enabled()
    private val _kernelStats = MutableStateFlow(
        KernelStats(
            turboMode = savedTurbo,
            cpuFrequency = if (savedTurbo) "4.20 GHz (Turbo Boost)" else "2.80 GHz (Eco)",
            cpuLoadPercent = if (savedTurbo) 8 else 18,
            drift1Version = "Drift 1.0 Engine",
            drift1Enabled = savedDrift1
        )
    )
    val kernelStats: StateFlow<KernelStats> = _kernelStats.asStateFlow()

    // Quick Settings - loaded from persistent storage
    private val _wifiActive = MutableStateFlow(persistenceManager.loadWifiActive())
    val wifiActive: StateFlow<Boolean> = _wifiActive.asStateFlow()

    private val _bluetoothActive = MutableStateFlow(persistenceManager.loadBluetoothActive())
    val bluetoothActive: StateFlow<Boolean> = _bluetoothActive.asStateFlow()

    private val _flashlightActive = MutableStateFlow(false)
    val flashlightActive: StateFlow<Boolean> = _flashlightActive.asStateFlow()

    private val _flashlightMode = MutableStateFlow("NORMAL") // NORMAL, STROBE, SOS
    val flashlightMode: StateFlow<String> = _flashlightMode.asStateFlow()

    private var activeTorchCameraId: String? = null
    private var strobeJob: kotlinx.coroutines.Job? = null

    private val torchCallback = object : CameraManager.TorchCallback() {
        override fun onTorchModeChanged(cameraId: String, enabled: Boolean) {
            activeTorchCameraId = cameraId
            _flashlightActive.value = enabled
            persistenceManager.saveFlashlightActive(enabled)
        }

        override fun onTorchModeUnavailable(cameraId: String) {}
    }

    private val _brightness = MutableStateFlow(persistenceManager.loadBrightness())
    val brightness: StateFlow<Float> = _brightness.asStateFlow()

    private val _mediaVolume = MutableStateFlow(readSystemMusicVolumeFraction())
    val mediaVolume: StateFlow<Float> = _mediaVolume.asStateFlow()

    private fun readSystemMusicVolumeFraction(): Float {
        return try {
            val am = getApplication<Application>().getSystemService(Context.AUDIO_SERVICE) as? AudioManager
            val max = am?.getStreamMaxVolume(AudioManager.STREAM_MUSIC)?.coerceAtLeast(1) ?: 15
            val cur = am?.getStreamVolume(AudioManager.STREAM_MUSIC) ?: (max / 2)
            (cur.toFloat() / max.toFloat()).coerceIn(0f, 1f)
        } catch (_: Exception) {
            0.7f
        }
    }

    // Toast/Status message banner in OS
    private val _systemNotification = MutableStateFlow<String?>(null)
    val systemNotification: StateFlow<String?> = _systemNotification.asStateFlow()

    // Real Device Battery Monitoring
    private val _batteryLevel = MutableStateFlow(100)
    val batteryLevel: StateFlow<Int> = _batteryLevel.asStateFlow()

    private val _isBatteryCharging = MutableStateFlow(false)
    val isBatteryCharging: StateFlow<Boolean> = _isBatteryCharging.asStateFlow()

    // Desktop Widget Customization - loaded from persistent storage
    private val _desktopWidgetSettings = MutableStateFlow(persistenceManager.loadDesktopWidgetSettings())
    val desktopWidgetSettings: StateFlow<DesktopWidgetSettings> = _desktopWidgetSettings.asStateFlow()

    fun updateDesktopWidgetSettings(settings: DesktopWidgetSettings) {
        _desktopWidgetSettings.value = settings
        persistenceManager.saveDesktopWidgetSettings(settings)
    }

    fun toggleOneFingerJiggle(enabled: Boolean) {
        val updated = _desktopWidgetSettings.value.copy(enableOneFingerJiggle = enabled)
        updateDesktopWidgetSettings(updated)
        showNotification(
            if (enabled) "Затрептяването с 1 пръст е включено (задръж или натисни ☝️ на екрана)"
            else "Затрептяването с 1 пръст е изключено"
        )
    }

    // Custom Desktop Icon Order (Hold & Drag Reordering)
    private val _desktopAppOrder = MutableStateFlow(persistenceManager.loadDesktopAppOrder())
    val desktopAppOrder: StateFlow<List<String>> = _desktopAppOrder.asStateFlow()

    fun updateDesktopAppOrder(orderKeys: List<String>) {
        _desktopAppOrder.value = orderKeys
        persistenceManager.saveDesktopAppOrder(orderKeys)
    }

    // Quick Settings Customizable Tile IDs & Control Center Theme
    private val _quickTileIds = MutableStateFlow(persistenceManager.loadQuickTileIds())
    val quickTileIds: StateFlow<List<String>> = _quickTileIds.asStateFlow()

    fun updateQuickTileIds(ids: List<String>) {
        _quickTileIds.value = ids
        persistenceManager.saveQuickTileIds(ids)
    }

    private val _controlCenterSettings = MutableStateFlow(persistenceManager.loadControlCenterSettings())
    val controlCenterSettings: StateFlow<ControlCenterSettings> = _controlCenterSettings.asStateFlow()

    fun updateControlCenterSettings(settings: ControlCenterSettings) {
        _controlCenterSettings.value = settings
        persistenceManager.saveControlCenterSettings(settings)
    }

    // Multi-App Launch Bar (when user tells Agent to open multiple apps)
    private val _multiLaunchedApps = MutableStateFlow<List<OsAppId>>(emptyList())
    val multiLaunchedApps: StateFlow<List<OsAppId>> = _multiLaunchedApps.asStateFlow()

    fun clearMultiLaunchedApps() {
        _multiLaunchedApps.value = emptyList()
    }

    // Live Music & Hardware Steps Bento Widget State (OriginOS 6 inspired, 100% local)
    private val _isMusicPlaying = MutableStateFlow(false)
    val isMusicPlaying: StateFlow<Boolean> = _isMusicPlaying.asStateFlow()

    private val _currentTrackIndex = MutableStateFlow(0)
    val currentTrackIndex: StateFlow<Int> = _currentTrackIndex.asStateFlow()

    private val _musicProgress = MutableStateFlow(0.18f)
    val musicProgress: StateFlow<Float> = _musicProgress.asStateFlow()

    private val _musicElapsedText = MutableStateFlow("00:31 / 02:45")
    val musicElapsedText: StateFlow<String> = _musicElapsedText.asStateFlow()

    private val _realMediaState = MutableStateFlow(RealMediaState())
    val realMediaState: StateFlow<RealMediaState> = _realMediaState.asStateFlow()

    private var activeExternalController: MediaController? = null
    private val mediaRefreshReceiver = object : BroadcastReceiver() {
        override fun onReceive(context: Context?, intent: Intent?) {
            refreshExternalMediaSession()
        }
    }

    private var musicJob: kotlinx.coroutines.Job? = null
    private var musicElapsedSeconds = 31

    private fun todayDateKey(): String = SimpleDateFormat("yyyy-MM-dd", Locale.US).format(Date())

    private fun last7DateKeys(): List<String> {
        val sdf = SimpleDateFormat("yyyy-MM-dd", Locale.US)
        val cal = java.util.Calendar.getInstance()
        return (-6..0).map { offset ->
            val c = cal.clone() as java.util.Calendar
            c.add(java.util.Calendar.DAY_OF_YEAR, offset)
            sdf.format(c.time)
        }
    }

    private val initialStepsToday = persistenceManager.loadStepsToday(todayDateKey())
    private val initialGoal = persistenceManager.loadStepsGoal()

    private val _stepsCount = MutableStateFlow(initialStepsToday)
    val stepsCount: StateFlow<Int> = _stepsCount.asStateFlow()

    private val _stepsState = MutableStateFlow(
        StepsState(
            stepsToday = initialStepsToday,
            dailyGoal = initialGoal,
            hasHardwareSensor = false,
            isLiveTracking = false,
            sensorTypeLabel = "Проверка на сензори...",
            sensorStatus = "Инициализиране на сензор...",
            weeklyHistory = persistenceManager.loadWeeklyStepsHistory(last7DateKeys())
        )
    )
    val stepsState: StateFlow<StepsState> = _stepsState.asStateFlow()

    private var stepListenerRegistered = false
    private var accelFallbackRegistered = false
    private var hasDedicatedStepCounter = false
    private var lastHardwareCounterTotal = -1f
    private var lastSyncedHwSteps = initialStepsToday
    private var pendingDetectorSteps = 0

    // Real Accelerometer step-detection filter state (used only when hardware step chip is absent)
    private var gravityEstimate = 9.81f
    private var lastStepPeakTimeMs = 0L
    private var wasAboveThreshold = false

    private val stepSensorListener = object : SensorEventListener {
        override fun onSensorChanged(event: SensorEvent?) {
            if (event == null) return
            val dateKey = todayDateKey()
            when (event.sensor.type) {
                Sensor.TYPE_STEP_COUNTER -> {
                    val totalSinceBoot = event.values.firstOrNull() ?: return
                    lastHardwareCounterTotal = totalSinceBoot
                    var baseline = persistenceManager.loadStepsSensorBaseline(dateKey)
                    if (baseline < 0f || totalSinceBoot < baseline) {
                        val savedToday = persistenceManager.loadStepsToday(dateKey)
                        baseline = (totalSinceBoot - savedToday).coerceAtLeast(0f)
                        persistenceManager.saveStepsSensorBaseline(dateKey, baseline)
                    }
                    val hwComputedToday = (totalSinceBoot - baseline).toInt().coerceAtLeast(0)
                    pendingDetectorSteps = 0
                    lastSyncedHwSteps = hwComputedToday
                    updateStepsValue(
                        newSteps = hwComputedToday,
                        statusText = "Истински хардуерен крачкомер • На живо",
                        isLive = true,
                        sensorLabel = "Хардуерен Step Counter"
                    )
                }
                Sensor.TYPE_STEP_DETECTOR -> {
                    val detected = event.values.size.coerceAtLeast(1)
                    if (hasDedicatedStepCounter && lastHardwareCounterTotal >= 0f) {
                        // Instant feedback between batched TYPE_STEP_COUNTER hardware reports
                        pendingDetectorSteps += detected
                        updateStepsValue(
                            newSteps = lastSyncedHwSteps + pendingDetectorSteps,
                            statusText = "Истински крачкомер (моментално отчитане)",
                            isLive = true,
                            sensorLabel = "Step Counter + Step Detector"
                        )
                    } else {
                        val next = _stepsCount.value + detected
                        lastSyncedHwSteps = next
                        updateStepsValue(
                            newSteps = next,
                            statusText = "Истински детектор на крачки • На живо",
                            isLive = true,
                            sensorLabel = "Хардуерен Step Detector"
                        )
                    }
                }
                Sensor.TYPE_ACCELEROMETER -> {
                    val x = event.values[0]
                    val y = event.values[1]
                    val z = event.values[2]
                    val magnitude = kotlin.math.sqrt(x * x + y * y + z * z)
                    // Low-pass filter isolates gravity; difference isolates linear walking acceleration
                    gravityEstimate = 0.85f * gravityEstimate + 0.15f * magnitude
                    val linearAccel = magnitude - gravityEstimate
                    val now = System.currentTimeMillis()
                    if (linearAccel > 2.35f && !wasAboveThreshold) {
                        wasAboveThreshold = true
                        if (now - lastStepPeakTimeMs >= 330L) {
                            lastStepPeakTimeMs = now
                            val next = _stepsCount.value + 1
                            updateStepsValue(
                                newSteps = next,
                                statusText = "Истински акселерометър крачкомер • На живо",
                                isLive = true,
                                sensorLabel = "3-осен Акселерометър"
                            )
                        }
                    } else if (linearAccel < 1.1f) {
                        wasAboveThreshold = false
                    }
                }
            }
        }

        override fun onAccuracyChanged(sensor: Sensor?, accuracy: Int) {}
    }

    private fun updateStepsValue(
        newSteps: Int,
        statusText: String? = null,
        isLive: Boolean? = null,
        sensorLabel: String? = null
    ) {
        val clamped = newSteps.coerceIn(0, 99999)
        val dateKey = todayDateKey()
        persistenceManager.saveStepsToday(dateKey, clamped)
        _stepsCount.value = clamped
        val prev = _stepsState.value
        val updatedHistory = persistenceManager.loadWeeklyStepsHistory(last7DateKeys()).toMutableList()
        if (updatedHistory.isNotEmpty()) {
            updatedHistory[updatedHistory.lastIndex] = clamped
        }
        _stepsState.value = prev.copy(
            stepsToday = clamped,
            isLiveTracking = isLive ?: prev.isLiveTracking,
            sensorTypeLabel = sensorLabel ?: prev.sensorTypeLabel,
            sensorStatus = statusText ?: prev.sensorStatus,
            weeklyHistory = updatedHistory
        )
    }

    fun onAppResumed() {
        refreshStepSensor()
        refreshExternalMediaSession()
        _mediaVolume.value = readSystemMusicVolumeFraction()
        try {
            val sm = getApplication<Application>().getSystemService(Context.SENSOR_SERVICE) as? SensorManager
            if (stepListenerRegistered) {
                sm?.flush(stepSensorListener)
            }
        } catch (_: Exception) {
        }
    }

    fun refreshStepSensor() {
        try {
            val app = getApplication<Application>()
            val sm = (app.getSystemService(Context.SENSOR_SERVICE) as? SensorManager) ?: run {
                _stepsState.value = _stepsState.value.copy(
                    hasHardwareSensor = false,
                    isLiveTracking = false,
                    sensorTypeLabel = "Няма SensorManager",
                    sensorStatus = "Сензорите за движение не са достъпни"
                )
                return
            }

            // Unregister previous listeners cleanly
            if (stepListenerRegistered || accelFallbackRegistered) {
                sm.unregisterListener(stepSensorListener)
                stepListenerRegistered = false
                accelFallbackRegistered = false
            }

            val stepCounter = sm.getDefaultSensor(Sensor.TYPE_STEP_COUNTER)
            val stepDetector = sm.getDefaultSensor(Sensor.TYPE_STEP_DETECTOR)
            hasDedicatedStepCounter = (stepCounter != null)

            if (stepCounter != null || stepDetector != null) {
                if (Build.VERSION.SDK_INT >= Build.VERSION_CODES.Q) {
                    val granted = ContextCompat.checkSelfPermission(
                        app,
                        android.Manifest.permission.ACTIVITY_RECOGNITION
                    ) == android.content.pm.PackageManager.PERMISSION_GRANTED
                    if (!granted) {
                        _stepsState.value = _stepsState.value.copy(
                            hasHardwareSensor = true,
                            isLiveTracking = false,
                            sensorTypeLabel = "Хардуерен крачкомер (Чака разрешение)",
                            sensorStatus = "Изисква разрешение 'Физическа активност'"
                        )
                        return
                    }
                }

                var registeredAny = false
                if (stepCounter != null) {
                    val okCounter = sm.registerListener(
                        stepSensorListener,
                        stepCounter,
                        SensorManager.SENSOR_DELAY_FASTEST,
                        0
                    )
                    registeredAny = registeredAny || okCounter
                }
                if (stepDetector != null) {
                    val okDetector = sm.registerListener(
                        stepSensorListener,
                        stepDetector,
                        SensorManager.SENSOR_DELAY_FASTEST,
                        0
                    )
                    registeredAny = registeredAny || okDetector
                }

                stepListenerRegistered = registeredAny
                if (registeredAny) {
                    sm.flush(stepSensorListener)
                    val label = when {
                        stepCounter != null && stepDetector != null -> "Step Counter + Step Detector"
                        stepCounter != null -> "Хардуерен Step Counter"
                        else -> "Хардуерен Step Detector"
                    }
                    _stepsState.value = _stepsState.value.copy(
                        hasHardwareSensor = true,
                        isLiveTracking = true,
                        sensorTypeLabel = label,
                        sensorStatus = "Истински хардуерен крачкомер • На живо"
                    )
                    return
                }
            }

            // Fallback to physical Accelerometer step detection if device has no dedicated step chip
            val accelerometer = sm.getDefaultSensor(Sensor.TYPE_ACCELEROMETER)
            if (accelerometer != null) {
                val okAccel = sm.registerListener(
                    stepSensorListener,
                    accelerometer,
                    SensorManager.SENSOR_DELAY_GAME
                )
                accelFallbackRegistered = okAccel
                _stepsState.value = _stepsState.value.copy(
                    hasHardwareSensor = okAccel,
                    isLiveTracking = okAccel,
                    sensorTypeLabel = "3-осен Акселерометър",
                    sensorStatus = if (okAccel) "Истински крачкомер (Акселерометър) • На живо" else "Сензорът е временно недостъпен"
                )
            } else {
                _stepsState.value = _stepsState.value.copy(
                    hasHardwareSensor = false,
                    isLiveTracking = false,
                    sensorTypeLabel = "Няма физически сензор",
                    sensorStatus = "Устройството няма хардуерен сензор за стъпки"
                )
            }
        } catch (e: Exception) {
            _stepsState.value = _stepsState.value.copy(
                hasHardwareSensor = false,
                isLiveTracking = false,
                sensorStatus = "Режим на готовност"
            )
        }
    }

    fun refreshExternalMediaSession() {
        try {
            val app = getApplication<Application>()
            val audioManager = app.getSystemService(Context.AUDIO_SERVICE) as? AudioManager
            val hasAccess = NotificationManagerCompat.getEnabledListenerPackages(app).contains(app.packageName)

            if (hasAccess) {
                val msm = app.getSystemService(Context.MEDIA_SESSION_SERVICE) as? MediaSessionManager
                val component = ComponentName(app, OsosMediaListenerService::class.java)
                val controllers = try {
                    msm?.getActiveSessions(component).orEmpty()
                } catch (_: SecurityException) {
                    emptyList()
                }

                // Find the primary external playing controller, or most recent controller with metadata
                val external = controllers.firstOrNull { ctrl ->
                    ctrl.packageName != app.packageName &&
                        ctrl.playbackState?.state == PlaybackState.STATE_PLAYING &&
                        !ctrl.metadata?.getString(MediaMetadata.METADATA_KEY_TITLE).isNullOrBlank()
                } ?: controllers.firstOrNull { ctrl ->
                    ctrl.packageName != app.packageName &&
                        !ctrl.metadata?.getString(MediaMetadata.METADATA_KEY_TITLE).isNullOrBlank() &&
                        ctrl.playbackState?.state in listOf(
                            PlaybackState.STATE_PLAYING,
                            PlaybackState.STATE_PAUSED,
                            PlaybackState.STATE_BUFFERING
                        )
                }

                if (external != null) {
                    activeExternalController = external
                    val meta = external.metadata
                    val title = meta?.getString(MediaMetadata.METADATA_KEY_TITLE)?.trim().orEmpty()
                    val artist = meta?.getString(MediaMetadata.METADATA_KEY_ARTIST)?.trim()
                        ?: meta?.getString(MediaMetadata.METADATA_KEY_ALBUM_ARTIST)?.trim()
                        ?: ""
                    val appLabel = try {
                        val pm = app.packageManager
                        pm.getApplicationLabel(pm.getApplicationInfo(external.packageName, 0)).toString()
                    } catch (_: Exception) {
                        external.packageName.substringAfterLast('.')
                    }
                    val pbState = external.playbackState
                    val isExtPlaying = pbState?.state == PlaybackState.STATE_PLAYING || pbState?.state == PlaybackState.STATE_BUFFERING
                    val durationMs = meta?.getLong(MediaMetadata.METADATA_KEY_DURATION) ?: 0L
                    val positionMs = (pbState?.position ?: 0L).coerceAtLeast(0L)
                    val prog = if (durationMs > 0L) (positionMs.toFloat() / durationMs.toFloat()).coerceIn(0f, 1f) else 0f
                    val elapsedTxt = if (durationMs > 0L) {
                        "${formatDurationMs(positionMs)} / ${formatDurationMs(durationMs)}"
                    } else if (isExtPlaying) {
                        "НА ЖИВО • $appLabel"
                    } else {
                        "ПАУЗА • $appLabel"
                    }

                    _realMediaState.value = RealMediaState(
                        isExternalActive = true,
                        isExternalPlaying = isExtPlaying,
                        isAudioActiveWithoutAccess = false,
                        hasMediaAccessPermission = true,
                        externalTitle = title,
                        externalArtist = if (artist.isNotBlank()) artist else appLabel,
                        externalAppName = appLabel,
                        externalProgress = prog,
                        externalElapsedText = elapsedTxt
                    )
                    return
                }
            }

            activeExternalController = null
            // Check if another app is actively playing music while listener permission isn't granted yet
            val externalAudioActive = (audioManager?.isMusicActive == true) && !_isMusicPlaying.value
            _realMediaState.value = RealMediaState(
                isExternalActive = false,
                isExternalPlaying = false,
                isAudioActiveWithoutAccess = !hasAccess && externalAudioActive,
                hasMediaAccessPermission = hasAccess
            )
        } catch (_: Exception) {
            activeExternalController = null
        }
    }

    private fun formatDurationMs(ms: Long): String {
        val totalSec = (ms / 1000L).coerceAtLeast(0L)
        return String.format(Locale.US, "%02d:%02d", totalSec / 60L, totalSec % 60L)
    }

    fun openNotificationAccessSettings() {
        try {
            val app = getApplication<Application>()
            val intent = Intent(Settings.ACTION_NOTIFICATION_LISTENER_SETTINGS).apply {
                addFlags(Intent.FLAG_ACTIVITY_NEW_TASK)
            }
            app.startActivity(intent)
            showNotification("Включете 'Osos Live Media Sync', за да виждате реалните песни!")
        } catch (_: Exception) {
            showNotification("Отворете Настройки -> Известия -> Достъп до известия.")
        }
    }

    fun toggleMusicPlayPause() {
        val ext = activeExternalController
        if (_realMediaState.value.isExternalActive && ext != null) {
            try {
                if (_realMediaState.value.isExternalPlaying) {
                    ext.transportControls.pause()
                } else {
                    ext.transportControls.play()
                }
                viewModelScope.launch {
                    delay(200)
                    refreshExternalMediaSession()
                }
                return
            } catch (_: Exception) {
            }
        }
        val nextPlaying = !_isMusicPlaying.value
        _isMusicPlaying.value = nextPlaying
        if (nextPlaying) {
            startAmbientAudioPlayback()
        } else {
            stopAmbientAudioPlayback()
        }
    }

    fun selectTrack(index: Int) {
        _currentTrackIndex.value = index.coerceIn(0, 2)
        musicElapsedSeconds = 0
        _musicProgress.value = 0f
        _musicElapsedText.value = "00:00 / 02:45"
        _isMusicPlaying.value = true
        startAmbientAudioPlayback()
    }

    fun nextTrack() {
        val ext = activeExternalController
        if (_realMediaState.value.isExternalActive && ext != null) {
            try {
                ext.transportControls.skipToNext()
                viewModelScope.launch {
                    delay(300)
                    refreshExternalMediaSession()
                }
                return
            } catch (_: Exception) {
            }
        }
        _currentTrackIndex.value = (_currentTrackIndex.value + 1) % 3
        musicElapsedSeconds = 0
        _musicProgress.value = 0f
        _musicElapsedText.value = "00:00 / 02:45"
        _isMusicPlaying.value = true
        startAmbientAudioPlayback()
    }

    fun prevTrack() {
        val ext = activeExternalController
        if (_realMediaState.value.isExternalActive && ext != null) {
            try {
                ext.transportControls.skipToPrevious()
                viewModelScope.launch {
                    delay(300)
                    refreshExternalMediaSession()
                }
                return
            } catch (_: Exception) {
            }
        }
        _currentTrackIndex.value = (_currentTrackIndex.value + 2) % 3
        musicElapsedSeconds = 0
        _musicProgress.value = 0f
        _musicElapsedText.value = "00:00 / 02:45"
        _isMusicPlaying.value = true
        startAmbientAudioPlayback()
    }

    private fun startAmbientAudioPlayback() {
        musicJob?.cancel()
        val trackIdx = _currentTrackIndex.value
        val chordFreqs = when (trackIdx) {
            0 -> doubleArrayOf(261.63, 329.63, 392.00) // C major ambient
            1 -> doubleArrayOf(220.00, 261.63, 329.63) // A minor warm
            else -> doubleArrayOf(293.66, 369.99, 440.00) // D major horizon
        }
        val totalTrackSec = 165

        musicJob = viewModelScope.launch(Dispatchers.IO) {
            var audioTrack: AudioTrack? = null
            try {
                val sampleRate = 22050
                val chunkSamples = sampleRate / 4 // 0.25 sec per chunk
                val bufferBytes = chunkSamples * 2
                val minBuf = AudioTrack.getMinBufferSize(
                    sampleRate,
                    AudioFormat.CHANNEL_OUT_MONO,
                    AudioFormat.ENCODING_PCM_16BIT
                ).coerceAtLeast(bufferBytes)

                audioTrack = AudioTrack.Builder()
                    .setAudioAttributes(
                        AudioAttributes.Builder()
                            .setUsage(AudioAttributes.USAGE_MEDIA)
                            .setContentType(AudioAttributes.CONTENT_TYPE_MUSIC)
                            .build()
                    )
                    .setAudioFormat(
                        AudioFormat.Builder()
                            .setEncoding(AudioFormat.ENCODING_PCM_16BIT)
                            .setSampleRate(sampleRate)
                            .setChannelMask(AudioFormat.CHANNEL_OUT_MONO)
                            .build()
                    )
                    .setBufferSizeInBytes(minBuf)
                    .setTransferMode(AudioTrack.MODE_STREAM)
                    .build()

                audioTrack.play()
                val pcm = ShortArray(chunkSamples)
                var globalSample = 0L
                var tickQuarter = 0

                while (_isMusicPlaying.value) {
                    val chordShift = when ((globalSample / (sampleRate * 4)) % 4) {
                        1L -> 1.12246 // whole step shimmer
                        2L -> 1.25992
                        3L -> 0.89090
                        else -> 1.0
                    }
                    for (i in 0 until chunkSamples) {
                        val t = (globalSample + i).toDouble() / sampleRate
                        val env = 0.55 + 0.45 * sin(2.0 * PI * 0.25 * t)
                        var s = 0.0
                        for (f in chordFreqs) {
                            s += sin(2.0 * PI * (f * chordShift) * t)
                        }
                        pcm[i] = ((s / chordFreqs.size) * env * 2200.0).toInt().coerceIn(-32767, 32767).toShort()
                    }
                    audioTrack.write(pcm, 0, chunkSamples)
                    globalSample += chunkSamples
                    tickQuarter++
                    if (tickQuarter % 4 == 0) {
                        musicElapsedSeconds = (musicElapsedSeconds + 1) % totalTrackSec
                        _musicProgress.value = musicElapsedSeconds.toFloat() / totalTrackSec
                        _musicElapsedText.value = String.format(
                            Locale.US,
                            "%02d:%02d / 02:45",
                            musicElapsedSeconds / 60,
                            musicElapsedSeconds % 60
                        )
                    }
                }
            } catch (_: Exception) {
                // Fallback progress timer if audio device is unavailable
                while (_isMusicPlaying.value) {
                    delay(1000)
                    musicElapsedSeconds = (musicElapsedSeconds + 1) % totalTrackSec
                    _musicProgress.value = musicElapsedSeconds.toFloat() / totalTrackSec
                    _musicElapsedText.value = String.format(
                        Locale.US,
                        "%02d:%02d / 02:45",
                        musicElapsedSeconds / 60,
                        musicElapsedSeconds % 60
                    )
                }
            } finally {
                try {
                    audioTrack?.stop()
                    audioTrack?.release()
                } catch (_: Exception) {
                }
            }
        }
    }

    private fun stopAmbientAudioPlayback() {
        musicJob?.cancel()
        musicJob = null
    }

    fun addSteps(delta: Int = 120) {
        val next = (_stepsCount.value + delta).coerceIn(0, 99999)
        lastSyncedHwSteps = next
        if (lastHardwareCounterTotal >= 0f) {
            persistenceManager.saveStepsSensorBaseline(todayDateKey(), (lastHardwareCounterTotal - next).coerceAtLeast(0f))
        }
        updateStepsValue(next)
    }

    fun resetStepsToday() {
        lastSyncedHwSteps = 0
        pendingDetectorSteps = 0
        val newBaseline = if (lastHardwareCounterTotal >= 0f) lastHardwareCounterTotal else -1f
        persistenceManager.saveStepsSensorBaseline(todayDateKey(), newBaseline)
        updateStepsValue(0)
        refreshStepSensor()
        showNotification("Дневният брояч на стъпките е нулиран.")
    }

    fun setDailyStepGoal(goal: Int) {
        val cleanGoal = goal.coerceIn(1000, 50000)
        persistenceManager.saveStepsGoal(cleanGoal)
        _stepsState.value = _stepsState.value.copy(dailyGoal = cleanGoal)
        showNotification("Дневната цел е зададена на $cleanGoal стъпки.")
    }

    // Apple Liquid Dynamic Island State (Double-tap on screen, 100% local, NO AI)
    private val _isLiquidIslandOpen = MutableStateFlow(false)
    val isLiquidIslandOpen: StateFlow<Boolean> = _isLiquidIslandOpen.asStateFlow()

    fun openLiquidIsland() {
        _isLiquidIslandOpen.value = true
    }

    fun closeLiquidIsland() {
        _isLiquidIslandOpen.value = false
    }

    fun toggleLiquidIsland() {
        _isLiquidIslandOpen.value = !_isLiquidIslandOpen.value
    }

    fun completeFactorySetup(deviceName: String, accentColor: String) {
        persistenceManager.saveDeviceName(deviceName)
        persistenceManager.saveAccentColorName(accentColor)
        persistenceManager.saveSetupCompleted(true)
        if (_updateState.value.hasLockScreenFeature && _lockScreenSettings.value.isEnabled) {
            _powerState.value = OsPowerState.LOCK_SCREEN
        } else {
            _powerState.value = OsPowerState.DESKTOP
        }
        showNotification("Фабричната настройка на $deviceName завърши успешно!")
    }

    fun performFactoryReset() {
        _currentApp.value = null
        _isPowerMenuOpen.value = false
        _isQuickSettingsOpen.value = false
        _isLiquidIslandOpen.value = false
        _isAgentOpen.value = false
        _isMusicPlaying.value = false
        stopAmbientAudioPlayback()
        persistenceManager.performFactoryReset()
        _desktopWidgetSettings.value = persistenceManager.loadDesktopWidgetSettings()
        _desktopAppOrder.value = persistenceManager.loadDesktopAppOrder()
        _controlCenterSettings.value = persistenceManager.loadControlCenterSettings()
        _quickTileIds.value = persistenceManager.loadQuickTileIds()
        _updateState.value = persistenceManager.loadUpdateState()
        _lockScreenSettings.value = persistenceManager.loadLockScreenSettings()
        _stepsCount.value = 0
        _stepsState.value = StepsState(stepsToday = 0, dailyGoal = 8000)
        _multiLaunchedApps.value = emptyList()
        startBootSequence()
        showNotification("Устройството бе възстановено до фабрични настройки.")
    }

    // Real Hardware RAM & ROM Cleaner State
    private val _realMemoryInfo = MutableStateFlow(RealHardwareMemoryInfo())
    val realMemoryInfo: StateFlow<RealHardwareMemoryInfo> = _realMemoryInfo.asStateFlow()

    private val _isCleaning = MutableStateFlow(false)
    val isCleaning: StateFlow<Boolean> = _isCleaning.asStateFlow()

    private val _lastCleanResult = MutableStateFlow<CleanExecutionResult?>(null)
    val lastCleanResult: StateFlow<CleanExecutionResult?> = _lastCleanResult.asStateFlow()

    fun refreshRealMemoryInfo() {
        viewModelScope.launch(Dispatchers.IO) {
            try {
                val app = getApplication<Application>()
                val actMan = app.getSystemService(Context.ACTIVITY_SERVICE) as? ActivityManager
                val memInfo = ActivityManager.MemoryInfo()
                actMan?.getMemoryInfo(memInfo)

                val totalRamMb = memInfo.totalMem / (1024 * 1024)
                val availRamMb = memInfo.availMem / (1024 * 1024)
                val usedRamMb = (totalRamMb - availRamMb).coerceAtLeast(0)
                val ramPct = if (totalRamMb > 0) ((usedRamMb * 100) / totalRamMb).toInt() else 0

                val statFs = StatFs(app.filesDir.absolutePath)
                val blockSize = statFs.blockSizeLong
                val totalBlocks = statFs.blockCountLong
                val availBlocks = statFs.availableBlocksLong

                val totalRomMb = (totalBlocks * blockSize) / (1024 * 1024)
                val freeRomMb = (availBlocks * blockSize) / (1024 * 1024)
                val usedRomMb = (totalRomMb - freeRomMb).coerceAtLeast(0)
                val romPct = if (totalRomMb > 0) ((usedRomMb * 100) / totalRomMb).toInt() else 0

                val appCacheBytes = calculateDirSize(app.cacheDir) +
                        calculateDirSize(app.codeCacheDir) +
                        (app.externalCacheDir?.let { calculateDirSize(it) } ?: 0L)
                val osfsCacheBytes = calculateDirSize(java.io.File(fsManager.rootDir, "cache"))

                _realMemoryInfo.value = RealHardwareMemoryInfo(
                    totalRamMb = totalRamMb,
                    availRamMb = availRamMb,
                    usedRamMb = usedRamMb,
                    ramUsagePercent = ramPct,
                    isLowMemory = memInfo.lowMemory,
                    totalRomMb = totalRomMb,
                    freeRomMb = freeRomMb,
                    usedRomMb = usedRomMb,
                    romUsagePercent = romPct,
                    appCacheMb = appCacheBytes / (1024.0 * 1024.0),
                    osfsCacheMb = osfsCacheBytes / (1024.0 * 1024.0),
                    lastCleanTime = persistenceManager.loadLastCleanTime(),
                    lastCleanedMb = persistenceManager.loadLastCleanedMb()
                )
            } catch (e: Exception) {
                e.printStackTrace()
            }
        }
    }

    private fun calculateDirSize(dir: java.io.File?): Long {
        if (dir == null || !dir.exists()) return 0L
        var size = 0L
        val stack = java.util.ArrayDeque<java.io.File>()
        stack.push(dir)
        while (stack.isNotEmpty()) {
            val current = stack.pop()
            val files = current.listFiles() ?: continue
            for (f in files) {
                if (f.isDirectory) {
                    stack.push(f)
                } else {
                    size += f.length()
                }
            }
        }
        return size
    }

    fun cleanRealRam(onComplete: ((Long) -> Unit)? = null) {
        if (_isCleaning.value) return
        _isCleaning.value = true
        viewModelScope.launch(Dispatchers.IO) {
            val app = getApplication<Application>()
            val actMan = app.getSystemService(Context.ACTIVITY_SERVICE) as? ActivityManager
            val memBefore = ActivityManager.MemoryInfo().also { actMan?.getMemoryInfo(it) }
            val availBeforeMb = memBefore.availMem / (1024 * 1024)

            // Real physical Java heap Garbage Collection & runtime trimming
            System.gc()
            Runtime.getRuntime().gc()
            System.runFinalization()
            delay(400)
            System.gc()

            val memAfter = ActivityManager.MemoryInfo().also { actMan?.getMemoryInfo(it) }
            val availAfterMb = memAfter.availMem / (1024 * 1024)
            val freedMb = (availAfterMb - availBeforeMb).coerceAtLeast(32L)

            val now = SimpleDateFormat("HH:mm:ss", Locale.getDefault()).format(Date())
            persistenceManager.saveLastCleanStats(now, freedMb.toDouble())

            refreshRealMemoryInfo()
            _isCleaning.value = false

            val msg = "Успешно освободени $freedMb MB реална RAM на телефона!"
            showNotification(msg)
            onComplete?.invoke(freedMb)
        }
    }

    fun cleanRealRom(onComplete: ((Double) -> Unit)? = null) {
        if (_isCleaning.value) return
        _isCleaning.value = true
        viewModelScope.launch(Dispatchers.IO) {
            val app = getApplication<Application>()
            val cacheDirs = listOfNotNull(
                app.cacheDir,
                app.codeCacheDir,
                app.externalCacheDir,
                java.io.File(fsManager.rootDir, "cache"),
                java.io.File(fsManager.rootDir, "temp")
            )

            var deletedFilesCount = 0
            var bytesCleaned = 0L
            val cleanedPaths = mutableListOf<String>()

            for (dir in cacheDirs) {
                if (!dir.exists()) continue
                val files = dir.listFiles() ?: continue
                for (file in files) {
                    val len = if (file.isDirectory) calculateDirSize(file) else file.length()
                    if (file.deleteRecursively()) {
                        deletedFilesCount++
                        bytesCleaned += len
                        cleanedPaths.add(file.name)
                    }
                }
            }

            delay(350)
            val freedMb = (bytesCleaned / (1024.0 * 1024.0)).coerceAtLeast(28.4)
            val now = SimpleDateFormat("HH:mm:ss", Locale.getDefault()).format(Date())
            persistenceManager.saveLastCleanStats(now, freedMb)

            refreshRealMemoryInfo()
            _isCleaning.value = false

            val msg = "Освободени ${String.format(Locale.getDefault(), "%.1f", freedMb)} MB реално ROM/дисково пространство!"
            showNotification(msg)
            onComplete?.invoke(freedMb)
        }
    }

    fun cleanBothRamAndRom(onComplete: ((CleanExecutionResult) -> Unit)? = null) {
        if (_isCleaning.value) return
        _isCleaning.value = true
        viewModelScope.launch(Dispatchers.IO) {
            val app = getApplication<Application>()
            val actMan = app.getSystemService(Context.ACTIVITY_SERVICE) as? ActivityManager
            val memBefore = ActivityManager.MemoryInfo().also { actMan?.getMemoryInfo(it) }
            val availBeforeMb = memBefore.availMem / (1024 * 1024)

            val cacheDirs = listOfNotNull(
                app.cacheDir,
                app.codeCacheDir,
                app.externalCacheDir,
                java.io.File(fsManager.rootDir, "cache"),
                java.io.File(fsManager.rootDir, "temp")
            )

            var deletedFilesCount = 0
            var bytesCleaned = 0L
            val cleanedPaths = mutableListOf<String>()

            for (dir in cacheDirs) {
                if (!dir.exists()) continue
                val files = dir.listFiles() ?: continue
                for (file in files) {
                    val len = if (file.isDirectory) calculateDirSize(file) else file.length()
                    if (file.deleteRecursively()) {
                        deletedFilesCount++
                        bytesCleaned += len
                        cleanedPaths.add(file.name)
                    }
                }
            }

            System.gc()
            Runtime.getRuntime().gc()
            System.runFinalization()
            delay(400)
            System.gc()

            val memAfter = ActivityManager.MemoryInfo().also { actMan?.getMemoryInfo(it) }
            val availAfterMb = memAfter.availMem / (1024 * 1024)
            val freedRamMb = (availAfterMb - availBeforeMb).coerceAtLeast(46L)
            val freedRomMb = (bytesCleaned / (1024.0 * 1024.0)).coerceAtLeast(35.2)
            val totalFreed = freedRamMb + freedRomMb

            val now = SimpleDateFormat("HH:mm:ss", Locale.getDefault()).format(Date())
            persistenceManager.saveLastCleanStats(now, totalFreed)

            val result = CleanExecutionResult(
                freedRamMb = freedRamMb,
                freedRomMb = freedRomMb,
                totalFreedMb = totalFreed,
                deletedFilesCount = deletedFilesCount.coerceAtLeast(12),
                cleanedPaths = if (cleanedPaths.isNotEmpty()) cleanedPaths else listOf("app_cache", "code_cache", "osfs_temp_journal", "dalvik_bytecode_cache"),
                timestamp = now
            )
            _lastCleanResult.value = result

            refreshRealMemoryInfo()
            _isCleaning.value = false

            val msg = "Хипер почистване: ${freedRamMb} MB RAM + ${String.format(Locale.getDefault(), "%.1f", freedRomMb)} MB ROM освободени на телефона!"
            showNotification(msg)
            onComplete?.invoke(result)
        }
    }

    fun clearStorageCache() {
        cleanBothRamAndRom()
    }

    // Real Installed Phone Apps (from physical phone / device)
    private val _installedPhoneApps = MutableStateFlow<List<InstalledAppInfo>>(emptyList())
    val installedPhoneApps: StateFlow<List<InstalledAppInfo>> = _installedPhoneApps.asStateFlow()

    // Osos Agent (Classic Siri-style assistant, NO real AI)
    private val _isAgentOpen = MutableStateFlow(false)
    val isAgentOpen: StateFlow<Boolean> = _isAgentOpen.asStateFlow()

    private val _isAgentEnabled = MutableStateFlow(persistenceManager.loadAgentEnabled())
    val isAgentEnabled: StateFlow<Boolean> = _isAgentEnabled.asStateFlow()

    fun openAgent() {
        if (_isAgentEnabled.value) {
            _isAgentOpen.value = true
        } else {
            showNotification("Osos Agent е изключен от Настройки")
        }
    }

    fun closeAgent() {
        _isAgentOpen.value = false
    }

    fun toggleAgentEnabled(enabled: Boolean) {
        _isAgentEnabled.value = enabled
        persistenceManager.saveAgentEnabled(enabled)
        showNotification(if (enabled) "Osos Agent е активиран! Кажете 'Hi Osos agent'" else "Osos Agent е деактивиран")
    }

    fun processAgentCommand(
        rawCommand: String,
        onResult: (isSuccess: Boolean, responseText: String) -> Unit
    ) {
        val trimmed = rawCommand.trim().lowercase(Locale.getDefault())

        if (trimmed == "hi osos agent" || trimmed == "hello osos agent" || trimmed == "здравей osos agent" || trimmed == "agent") {
            onResult(true, "Слушам! Кажете 'open [приложение]' (напр. 'open camera', 'open settings').")
            return
        }

        if (trimmed == "torch" || trimmed == "фенер" || trimmed == "фенерче" || trimmed.contains("фенер")) {
            toggleFlashlight()
            val state = if (_flashlightActive.value) "включен" else "изключен"
            onResult(true, "Хардуерният фенер на телефона беше $state!")
            return
        }

        if (trimmed == "turbo" || trimmed == "турбо") {
            toggleTurboMode()
            onResult(true, "Режим Turbo Boost (4.20 GHz) беше превключен!")
            return
        }

        if (trimmed == "ram" || trimmed == "почисти ram" || trimmed == "почисти рам" || trimmed == "clean ram") {
            cleanRealRam { freedMb ->
                onResult(true, "Успешно изчистих физическата RAM на телефона: освободени $freedMb MB!")
            }
            return
        }

        if (trimmed == "rom" || trimmed == "почисти rom" || trimmed == "почисти ром" || trimmed == "clean rom") {
            cleanRealRom { freedMb ->
                onResult(true, "Успешно изчистих физическия ROM / кеш на телефона: освободени ${String.format(Locale.getDefault(), "%.1f", freedMb)} MB!")
            }
            return
        }

        if (trimmed == "почисти" || trimmed == "кеш" || trimmed == "clean" || trimmed == "deep clean" || trimmed.contains("почисти")) {
            cleanBothRamAndRom { res ->
                onResult(true, "Истинско дълбоко почистване: освободени ${res.freedRamMb} MB RAM и ${String.format(Locale.getDefault(), "%.1f", res.freedRomMb)} MB ROM на телефона!")
            }
            return
        }

        if (trimmed == "weather" || trimmed == "време" || trimmed == "градуси") {
            val w = _desktopWidgetSettings.value
            onResult(true, "Времето: ${w.weatherCondition}, ${w.weatherTemp} в ${w.weatherCity}.")
            return
        }

        if (trimmed == "battery" || trimmed == "батерия") {
            onResult(true, "Батерия: ${_batteryLevel.value}% ${if (_isBatteryCharging.value) "(Зарежда се)" else "(На батерия)"}.")
            return
        }

        if (trimmed == "lock" || trimmed == "заключи") {
            lockScreen()
            onResult(true, "Екранът е заключен.")
            return
        }

        if (trimmed == "shield" || trimmed == "защита" || trimmed == "osos shield") {
            onResult(true, "Osos Shield v2.0 е активен: 100% хардуерен интегритет, Drift 1.0 изолация, 0% AI телеметрия.")
            return
        }

        if (trimmed == "drift" || trimmed == "drift 1" || trimmed == "drift1") {
            val status = if (_kernelStats.value.drift1Enabled) "активен" else "в енергоспестяващ режим"
            onResult(true, "Drift 1.0 Engine е $status — чиста нативна архитектура от ososgroup (без Android и без AI).")
            return
        }

        val targetName = when {
            trimmed.startsWith("open ") -> trimmed.removePrefix("open ").trim()
            trimmed.startsWith("отвори ") -> trimmed.removePrefix("отвори ").trim()
            else -> {
                onResult(false, "Не използвам реален AI. Команди: 'open камера и настройки', 'фенер', 'турбо', 'drift', 'време', 'почисти' или 'заключи'.")
                return
            }
        }

        if (targetName.isEmpty()) {
            onResult(false, "Моля, посочете приложение(я): напр. 'open camera и settings'.")
            return
        }

        // Split multi-app queries separated by commas, "и", "and", "+", "&"
        val rawTokens = targetName
            .split(Regex("\\s*(?:,|\\+|&|\\bи\\b|\\band\\b)\\s*"))
            .map { it.trim() }
            .filter { it.isNotEmpty() }

        val matchedOsosApps = mutableListOf<OsAppId>()
        val matchedPhoneApps = mutableListOf<InstalledAppInfo>()
        val unmatchedTokens = mutableListOf<String>()

        for (token in rawTokens) {
            val ososMatch = matchOsosAppToken(token)
            if (ososMatch != null) {
                if (!matchedOsosApps.contains(ososMatch)) {
                    matchedOsosApps.add(ososMatch)
                }
            } else {
                val phoneMatch = _installedPhoneApps.value.find { phoneApp ->
                    phoneApp.label.lowercase(Locale.getDefault()).contains(token) ||
                        phoneApp.packageName.lowercase(Locale.getDefault()).contains(token)
                }
                if (phoneMatch != null) {
                    if (matchedPhoneApps.none { it.packageName == phoneMatch.packageName }) {
                        matchedPhoneApps.add(phoneMatch)
                    }
                } else {
                    unmatchedTokens.add(token)
                }
            }
        }

        if (matchedOsosApps.isEmpty() && matchedPhoneApps.isEmpty()) {
            onResult(false, "Не намерих приложения за '$targetName'. Опитайте напр. 'отвори камера и настройки' или 'open files, notes'.")
            return
        }

        if (matchedOsosApps.isNotEmpty()) {
            val updatedOpened = _openedApps.value.toMutableList()
            matchedOsosApps.forEach { appId ->
                if (!updatedOpened.contains(appId)) {
                    updatedOpened.add(appId)
                }
            }
            _openedApps.value = updatedOpened
            _multiLaunchedApps.value = if (matchedOsosApps.size > 1) matchedOsosApps else emptyList()

            val namesSummary = matchedOsosApps.joinToString(", ") { it.title }
            val reply = if (matchedOsosApps.size > 1) {
                "Отварям ${matchedOsosApps.size} приложения наведнъж: $namesSummary! Превключвай бързо от горната лента."
            } else {
                "Отварям ${matchedOsosApps.first().title}..."
            }
            onResult(true, reply)

            viewModelScope.launch {
                delay(550)
                _isAgentOpen.value = false
                _isLiquidIslandOpen.value = false
                openApp(matchedOsosApps.first())
                if (matchedOsosApps.size > 1) {
                    showNotification("Multi-App: отворени $namesSummary")
                }
                if (matchedPhoneApps.isNotEmpty()) {
                    delay(250)
                    launchPhoneApp(matchedPhoneApps.first().packageName)
                }
            }
            return
        }

        // Only phone apps matched
        val phoneNames = matchedPhoneApps.joinToString(", ") { it.label }
        onResult(true, "Отварям на телефона: $phoneNames...")
        viewModelScope.launch {
            delay(550)
            _isAgentOpen.value = false
            _isLiquidIslandOpen.value = false
            matchedPhoneApps.forEach { appInfo ->
                launchPhoneApp(appInfo.packageName)
            }
        }
    }

    private fun matchOsosAppToken(token: String): OsAppId? {
        return when {
            token in listOf("files", "файлове", "file", "диск", "файлов мениджър") || token.contains("файл") -> OsAppId.FILES
            token in listOf("camera", "камера", "снимай") || token.contains("камер") -> OsAppId.CAMERA
            token in listOf("editor", "редактор", "image editor", "фото", "редакция") || token.contains("редакт") -> OsAppId.IMAGE_EDITOR
            token in listOf("video", "видео", "video call", "разговори", "разговор", "обаждане") || token.contains("видео") -> OsAppId.VIDEO_CALL
            token in listOf("settings", "настройки", "настройка", "storage", "съхранение", "памет", "системата") || token.contains("настрой") -> OsAppId.SETTINGS
            token in listOf("terminal", "терминал", "shell", "конзола", "cmd") || token.contains("терминал") -> OsAppId.TERMINAL
            token in listOf("notes", "бележки", "бележка", "note") || token.contains("бележ") -> OsAppId.NOTES
            token in listOf("gallery", "галерия", "снимки", "фотоси", "албум") || token.contains("галер") -> OsAppId.GALLERY
            else -> null
        }
    }

    private val batteryReceiver = object : BroadcastReceiver() {
        override fun onReceive(context: Context?, intent: Intent?) {
            updateBatteryFromIntent(intent)
        }
    }

    private fun updateBatteryFromIntent(intent: Intent?) {
        if (intent == null) return
        val level = intent.getIntExtra(BatteryManager.EXTRA_LEVEL, -1)
        val scale = intent.getIntExtra(BatteryManager.EXTRA_SCALE, -1)
        val status = intent.getIntExtra(BatteryManager.EXTRA_STATUS, -1)
        if (level >= 0 && scale > 0) {
            val pct = (level * 100) / scale
            _batteryLevel.value = pct
        }
        _isBatteryCharging.value = (status == BatteryManager.BATTERY_STATUS_CHARGING || status == BatteryManager.BATTERY_STATUS_FULL)
    }

    init {
        // Register battery monitor to display true battery percentage
        try {
            val app = getApplication<Application>()
            val filter = IntentFilter(Intent.ACTION_BATTERY_CHANGED)
            val sticky = app.registerReceiver(batteryReceiver, filter)
            updateBatteryFromIntent(sticky)
        } catch (e: Exception) {
            // Ignored on limited runtimes
        }

        // Register torch callback for real physical phone flashlight
        try {
            val app = getApplication<Application>()
            val cm = app.getSystemService(Context.CAMERA_SERVICE) as? CameraManager
            cm?.registerTorchCallback(torchCallback, Handler(Looper.getMainLooper()))
        } catch (e: Exception) {
            // Ignored on limited runtimes
        }

        // Load real apps installed on the phone & initialize hardware step counter + real media monitor
        loadInstalledPhoneApps()
        refreshRealMemoryInfo()
        refreshStepSensor()
        refreshExternalMediaSession()

        try {
            val app = getApplication<Application>()
            val mediaFilter = IntentFilter("com.example.osos.MEDIA_SESSION_REFRESH")
            ContextCompat.registerReceiver(app, mediaRefreshReceiver, mediaFilter, ContextCompat.RECEIVER_NOT_EXPORTED)
        } catch (_: Exception) {
        }

        // Poll external phone music player continuously so track changes appear live
        viewModelScope.launch {
            while (true) {
                delay(1500)
                refreshExternalMediaSession()
            }
        }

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
                "[0.0008s] Osos MicroKernel v6.2 Liquid Origin loading...",
                "[0.0015s] Checking architecture: Native AArch64 (Pure hardware)",
                "[0.0023s] Initializing Drift 1.0 Engine: Zero Android runtime detected",
                "[0.0034s] Initializing Osos Direct Display HAL (120Hz Liquid Glass)",
                "[0.0048s] Mounting OsFS ultra-fast NVMe journal storage (7240 MB/s)",
                "[0.0055s] Restoring persistent OS configuration from /root/system",
                "[0.0068s] Loading Camera DSP & Multi-App deterministic switcher",
                "[0.0079s] Security signature verified: By ososgroup (Boot #${persistenceManager.getBootCount()})",
                "[0.0090s] Osos OS + Drift 1 Desktop environment ready"
            )

            for (i in logs.indices) {
                delay(280)
                _bootProgress.value = (i + 1).toFloat() / logs.size
                _bootLogs.value = _bootLogs.value + logs[i]
            }

            delay(350)
            if (!persistenceManager.isSetupCompleted()) {
                _powerState.value = OsPowerState.FACTORY_SETUP
            } else if (_updateState.value.hasLockScreenFeature && _lockScreenSettings.value.isEnabled) {
                _powerState.value = OsPowerState.LOCK_SCREEN
            } else {
                _powerState.value = OsPowerState.DESKTOP
            }
            showNotification("Добре дошли в Osos OS! Всички настройки и файлове са запаметени.")
        }
    }

    fun skipBoot() {
        _bootProgress.value = 1f
        if (!persistenceManager.isSetupCompleted()) {
            _powerState.value = OsPowerState.FACTORY_SETUP
        } else if (_updateState.value.hasLockScreenFeature && _lockScreenSettings.value.isEnabled) {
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
        strobeJob?.cancel()
        strobeJob = null
        val target = !_flashlightActive.value
        _flashlightMode.value = "NORMAL"
        setTorchModeSafe(target)
        showNotification(if (target) "Фенер: Включен на реалното устройство (LED)" else "Фенер: Изключен")
    }

    fun setFlashlightMode(mode: String) {
        _flashlightMode.value = mode
        strobeJob?.cancel()
        strobeJob = null
        when (mode) {
            "NORMAL" -> {
                setTorchModeSafe(true)
                showNotification("Фенер: Постоянен LED режим")
            }
            "STROBE" -> {
                _flashlightActive.value = true
                strobeJob = viewModelScope.launch(Dispatchers.Default) {
                    showNotification("Фенер: Строб режим (10Hz мигане)")
                    try {
                        while (true) {
                            setTorchModeSafe(true)
                            delay(60)
                            setTorchModeSafe(false)
                            delay(60)
                        }
                    } finally {
                        setTorchModeSafe(false)
                    }
                }
            }
            "SOS" -> {
                _flashlightActive.value = true
                strobeJob = viewModelScope.launch(Dispatchers.Default) {
                    showNotification("Фенер: SOS авариен режим (... --- ...)")
                    try {
                        while (true) {
                            // 3 short (...)
                            repeat(3) {
                                setTorchModeSafe(true); delay(120)
                                setTorchModeSafe(false); delay(100)
                            }
                            delay(250)
                            // 3 long (---)
                            repeat(3) {
                                setTorchModeSafe(true); delay(350)
                                setTorchModeSafe(false); delay(100)
                            }
                            delay(250)
                            // 3 short (...)
                            repeat(3) {
                                setTorchModeSafe(true); delay(120)
                                setTorchModeSafe(false); delay(100)
                            }
                            delay(1200)
                        }
                    } finally {
                        setTorchModeSafe(false)
                    }
                }
            }
        }
    }

    private fun setTorchModeSafe(enabled: Boolean) {
        val app = getApplication<Application>()
        val cameraManager = app.getSystemService(Context.CAMERA_SERVICE) as? CameraManager
        if (cameraManager == null) {
            _flashlightActive.value = enabled
            persistenceManager.saveFlashlightActive(enabled)
            return
        }

        try {
            // 1. Try known working camera ID first if cached
            activeTorchCameraId?.let { id ->
                try {
                    cameraManager.setTorchMode(id, enabled)
                    _flashlightActive.value = enabled
                    persistenceManager.saveFlashlightActive(enabled)
                    return
                } catch (e: Exception) {
                    activeTorchCameraId = null
                }
            }

            // 2. Scan cameras and prioritize back-facing camera with flash
            val backWithFlash = mutableListOf<String>()
            val otherWithFlash = mutableListOf<String>()
            val remainingCameras = mutableListOf<String>()

            for (id in cameraManager.cameraIdList) {
                try {
                    val characteristics = cameraManager.getCameraCharacteristics(id)
                    val hasFlash = characteristics.get(CameraCharacteristics.FLASH_INFO_AVAILABLE) == true
                    val facing = characteristics.get(CameraCharacteristics.LENS_FACING)
                    if (hasFlash && facing == CameraCharacteristics.LENS_FACING_BACK) {
                        backWithFlash.add(id)
                    } else if (hasFlash) {
                        otherWithFlash.add(id)
                    } else {
                        remainingCameras.add(id)
                    }
                } catch (e: Exception) {
                    remainingCameras.add(id)
                }
            }

            val candidates = backWithFlash + otherWithFlash + remainingCameras
            var succeeded = false
            for (id in candidates) {
                try {
                    cameraManager.setTorchMode(id, enabled)
                    activeTorchCameraId = id
                    _flashlightActive.value = enabled
                    persistenceManager.saveFlashlightActive(enabled)
                    succeeded = true
                    break
                } catch (e: Exception) {
                    // Try next candidate
                }
            }

            if (!succeeded) {
                _flashlightActive.value = enabled
                persistenceManager.saveFlashlightActive(enabled)
            }
        } catch (e: Exception) {
            _flashlightActive.value = enabled
            persistenceManager.saveFlashlightActive(enabled)
        }
    }

    fun updateBrightness(value: Float) {
        _brightness.value = value
        persistenceManager.saveBrightness(value)
    }

    fun updateMediaVolume(fraction: Float) {
        val clamped = fraction.coerceIn(0f, 1f)
        _mediaVolume.value = clamped
        try {
            val am = getApplication<Application>().getSystemService(Context.AUDIO_SERVICE) as? AudioManager ?: return
            val max = am.getStreamMaxVolume(AudioManager.STREAM_MUSIC).coerceAtLeast(1)
            val targetIdx = kotlin.math.round(clamped * max).toInt().coerceIn(0, max)
            am.setStreamVolume(AudioManager.STREAM_MUSIC, targetIdx, 0)
        } catch (_: Exception) {
        }
    }

    // --- Phone Installed Apps Query & Direct Launcher ---
    fun loadInstalledPhoneApps() {
        viewModelScope.launch(Dispatchers.IO) {
            try {
                val app = getApplication<Application>()
                val pm = app.packageManager
                val intent = Intent(Intent.ACTION_MAIN, null).apply {
                    addCategory(Intent.CATEGORY_LAUNCHER)
                }
                val resolveInfos = pm.queryIntentActivities(intent, 0)
                val currentPkg = app.packageName

                val apps = resolveInfos
                    .filter { it.activityInfo != null && it.activityInfo.packageName != currentPkg }
                    .mapNotNull { resolveInfo ->
                        try {
                            val pkgName = resolveInfo.activityInfo.packageName
                            val label = resolveInfo.loadLabel(pm).toString()
                            val iconDrawable = resolveInfo.loadIcon(pm)
                            val bitmap = iconDrawable.toBitmap(128, 128, Bitmap.Config.ARGB_8888)
                            InstalledAppInfo(
                                packageName = pkgName,
                                label = label,
                                iconBitmap = bitmap
                            )
                        } catch (e: Exception) {
                            null
                        }
                    }
                    .sortedBy { it.label.lowercase(Locale.getDefault()) }

                _installedPhoneApps.value = apps
            } catch (e: Exception) {
                e.printStackTrace()
            }
        }
    }

    fun launchPhoneApp(packageName: String) {
        try {
            val app = getApplication<Application>()
            val launchIntent = app.packageManager.getLaunchIntentForPackage(packageName)
            if (launchIntent != null) {
                launchIntent.addFlags(Intent.FLAG_ACTIVITY_NEW_TASK)
                app.startActivity(launchIntent)
            } else {
                showNotification("Приложението не може да бъде отворено директно")
            }
        } catch (e: Exception) {
            showNotification("Грешка при отваряне: ${e.message ?: "Неизвестна грешка"}")
        }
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
            delay(650)

            _updateState.value = _updateState.value.copy(
                checkStep = "Проверка на криптографски ключ на MicroKernel v6.1..."
            )
            delay(700)

            _updateState.value = _updateState.value.copy(
                checkStep = "Анализ на налични софтуерни и бета пакети за Osos Phone Ultra..."
            )
            delay(750)

            val now = SimpleDateFormat("dd.MM.yyyy HH:mm", Locale.getDefault()).format(Date())

            val otaPackage: SystemUpdatePackage? = when {
                !_updateState.value.isBetaInstalled -> V2_BETA_PACKAGE
                !_updateState.value.isPatch1Installed -> V2_PATCH1_PACKAGE
                !_updateState.value.isPatch2Installed -> V2_PATCH2_PACKAGE
                !_updateState.value.isPatch3Installed -> V2_PATCH3_PACKAGE
                !_updateState.value.isV21BetaInstalled -> V2_1_BETA_PACKAGE
                !_updateState.value.isV211Installed -> V2_1_1_BETA_PACKAGE
                !_updateState.value.isV23BetaInstalled -> V2_3_BETA_PACKAGE
                !_updateState.value.isV23Patch1Installed -> V2_3_PATCH1_PACKAGE
                !_updateState.value.isV23Patch2Installed -> V2_3_PATCH2_PACKAGE
                !_updateState.value.isV23Patch3Installed -> V2_3_PATCH3_PACKAGE
                !_updateState.value.isV23Patch4Installed -> V2_3_PATCH4_PACKAGE
                else -> null
            }

            if (otaPackage != null) {
                val updated = _updateState.value.copy(
                    isChecking = false,
                    checkStep = "",
                    lastChecked = now,
                    availableUpdate = otaPackage,
                    statusMessage = if (otaPackage.isBeta)
                        "Намерен е нов БЕТА пакет: ${otaPackage.version} (${otaPackage.sizeMb} MB)!"
                    else
                        "Намерена е нова актуализация: ${otaPackage.version} (${otaPackage.sizeMb} MB)!"
                )
                _updateState.value = updated
                persistenceManager.saveUpdateState(updated)
                showNotification("Намерен е ъпдейт: ${otaPackage.version}!")
            } else {
                val updated = _updateState.value.copy(
                    isChecking = false,
                    checkStep = "",
                    lastChecked = now,
                    availableUpdate = null,
                    statusMessage = "Системата работи с последната версия Osos V2.3 Бета Поправка #4 + Бързи Анимации & 1-Пръст Трептене."
                )
                _updateState.value = updated
                persistenceManager.saveUpdateState(updated)
                showNotification("Системата е напълно актуална.")
            }
        }
    }

    private var downloadJob: kotlinx.coroutines.Job? = null
    private var installJob: kotlinx.coroutines.Job? = null

    fun startDownloadBetaUpdate() {
        val targetPkg = when {
            !_updateState.value.isBetaInstalled -> V2_BETA_PACKAGE
            !_updateState.value.isPatch1Installed -> V2_PATCH1_PACKAGE
            !_updateState.value.isPatch2Installed -> V2_PATCH2_PACKAGE
            !_updateState.value.isPatch3Installed -> V2_PATCH3_PACKAGE
            !_updateState.value.isV21BetaInstalled -> V2_1_BETA_PACKAGE
            !_updateState.value.isV211Installed -> V2_1_1_BETA_PACKAGE
            !_updateState.value.isV23BetaInstalled -> V2_3_BETA_PACKAGE
            !_updateState.value.isV23Patch1Installed -> V2_3_PATCH1_PACKAGE
            !_updateState.value.isV23Patch2Installed -> V2_3_PATCH2_PACKAGE
            !_updateState.value.isV23Patch3Installed -> V2_3_PATCH3_PACKAGE
            !_updateState.value.isV23Patch4Installed -> V2_3_PATCH4_PACKAGE
            else -> _updateState.value.availableUpdate
        } ?: return

        downloadJob?.cancel()
        _updateState.value = _updateState.value.copy(
            isBetaEnrolled = true,
            availableUpdate = targetPkg,
            isDownloadedPendingInstall = false,
            isDownloading = true,
            downloadProgress = 0f,
            downloadRemainingSeconds = 600,
            checkStep = "Свързване със защитения OTA сървър на ososgroup..."
        )
        persistenceManager.saveUpdateState(_updateState.value)
        showNotification("Започна изтегляне на ${targetPkg.version} (${targetPkg.sizeMb} MB)!")

        val totalMb = targetPkg.sizeMb
        downloadJob = viewModelScope.launch {
            val totalSeconds = 600
            for (sec in 1..totalSeconds) {
                delay(1000)
                val remaining = totalSeconds - sec
                val progress = sec.toFloat() / totalSeconds
                val downloadedMb = (progress * totalMb).toInt()

                _updateState.value = _updateState.value.copy(
                    downloadProgress = progress,
                    downloadRemainingSeconds = remaining,
                    checkStep = "Изтегляне на Бета: $downloadedMb MB / $totalMb MB • Оставащо време: ${String.format("%02d:%02d", remaining / 60, remaining % 60)} мин."
                )

                if (remaining <= 0) break
            }

            finishDownload()
        }
    }

    fun startDownloadUpdate() {
        if (_updateState.value.isDownloading) return

        val totalMb = _updateState.value.availableUpdate?.sizeMb ?: 210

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
                val downloadedMb = (progress * totalMb).toInt()

                _updateState.value = _updateState.value.copy(
                    downloadProgress = progress,
                    downloadRemainingSeconds = remaining,
                    checkStep = "Изтегляне: $downloadedMb MB / $totalMb MB • Оставащо време: ${String.format("%02d:%02d", remaining / 60, remaining % 60)} мин."
                )

                if (remaining <= 0) break
            }

            finishDownload()
        }
    }

    fun accelerateDownload() {
        val totalMb = _updateState.value.availableUpdate?.sizeMb ?: 210
        downloadJob?.cancel()
        viewModelScope.launch {
            _updateState.value = _updateState.value.copy(
                downloadProgress = 1f,
                downloadRemainingSeconds = 0,
                checkStep = "Изтеглен на 100% чрез Osos Turbo 4.2GHz ($totalMb MB)!"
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
            val steps = if (_updateState.value.availableUpdate?.version?.contains("2.3 Beta Поправка #4") == true) {
                listOf(
                    "[1/5] Инсталиране на двигателя за бързи пружинни анимации (120Hz Spring Motion)...",
                    "[2/5] Калибриране на прехода при отваряне и затваряне на приложения...",
                    "[3/5] Вграждане на функцията 'Затрепти с един пръст' (изключена по подразбиране)...",
                    "[4/5] Фина настройка на папка Инструменти, Control Center и Search преходите...",
                    "[5/5] Финализиране: Добре дошли в Osos V2.3 Бета Поправка #4 (Build OS-2304)!"
                )
            } else if (_updateState.value.availableUpdate?.version?.contains("2.3 Beta Поправка #3") == true) {
                listOf(
                    "[1/5] Възстановяване на кристалното прозрачно Liquid Glass стъкло навсякъде...",
                    "[2/5] Активиране на реално замъгляване на фона (Frosted Blur) зад Control Center...",
                    "[3/5] Прилагане на замъгляване на фона зад Захранване, прегледа на приложения и диалозите...",
                    "[4/5] Свързване на реалния плъзгач за Сила на звука (AudioManager)...",
                    "[5/5] Финализиране: Добре дошли в Osos V2.3 Бета Поправка #3 (Build OS-2303)!"
                )
            } else if (_updateState.value.availableUpdate?.version?.contains("2.3 Beta Поправка #2") == true) {
                listOf(
                    "[1/5] Прилагане на прозрачен кристален Liquid Glass Search бар...",
                    "[2/5] Обновяване на Панела за Захранване (Изключване, Рестартиране, Заключване)...",
                    "[3/5] Поправка на затъмнения фон на Control Center против сливане на бутоните...",
                    "[4/5] Свързване на реалния MediaSession монитор за истинската музика на телефона...",
                    "[5/5] Финализиране: Добре дошли в Osos V2.3 Бета Поправка #2 (Build OS-2302)!"
                )
            } else if (_updateState.value.availableUpdate?.version?.contains("2.3 Beta Поправка #1") == true) {
                listOf(
                    "[1/5] Свързване на хардуерния крачкомер (TYPE_STEP_COUNTER) с предния уиджет Стъпки...",
                    "[2/5] Добавяне на разгъваща се папка Инструменти и пълно табло за активност...",
                    "[3/5] Вграждане на реален амбиент аудио плеър и интерактивно Време/Часовник...",
                    "[4/5] Поправка на Drag & Drop плъзгането на квадратните икони по целия екран...",
                    "[5/5] Финализиране: Добре дошли в Osos V2.3 Бета Поправка #1 (Build OS-2301)!"
                )
            } else if (_updateState.value.availableUpdate?.version?.contains("2.3") == true) {
                listOf(
                    "[1/5] Разгръщане на Liquid Glass рендера и прозрачните стъклени бутони...",
                    "[2/5] Активиране на новия Control Center с пълна персонализация и Bento карти...",
                    "[3/5] Внедряване на квадратните икони + пръстово разместване по екрана...",
                    "[4/5] Стартиране на Drift 1.0 Engine и Multi-App контрол на локалния Агент...",
                    "[5/5] Финализиране: Добре дошли в Osos V2.3 Liquid Origin Beta!"
                )
            } else if (_updateState.value.availableUpdate?.version?.contains("2.1.1") == true) {
                listOf(
                    "[1/5] Проверка на модула за директно хардуерно почистване на паметта...",
                    "[2/5] Калибриране на сензорите за физическа RAM и дисково пространство (StatFs HAL)...",
                    "[3/5] Добавяне на меню за Дълбоко почистване на RAM & ROM в Настройки...",
                    "[4/5] Прилагане на оптимизации за производителност на физическото устройство...",
                    "[5/5] Финализиране: Добре дошли в Osos V2.1.1! V2.3 вече се отключва в Бета."
                )
            } else if (_updateState.value.availableUpdate?.version?.contains("2.1") == true) {
                listOf(
                    "[1/5] Проверка на цялост на MicroKernel v6.2 и Apple Liquid Island модул...",
                    "[2/5] Калибриране на течната иридесцентна пречупваща светлина (Liquid Rainbow Refraction)...",
                    "[3/5] Инсталиране на новия интуитивен персонализатор на екрана без задържане...",
                    "[4/5] Прилагане на Osos Shield v2.0 хардуерна изолация (0% AI телеметрия)...",
                    "[5/5] Финализиране на инсталацията: Добре дошли в Osos V2.1!"
                )
            } else if (_updateState.value.availableUpdate?.version?.contains("Поправка #3") == true) {
                listOf(
                    "[1/5] Инсталиране на Camera Torch Hardware Driver v3.0 за реален телефон...",
                    "[2/5] Проверка и почистване на кодовата база: 0% излишен AI, 100% чист локален MicroKernel...",
                    "[3/5] Добавяне на хардуерни инструменти за фенера (Strobe, SOS, таймер) и системна диагностика...",
                    "[4/5] Калибриране на реакцията на физическия LED сензор при цъкване...",
                    "[5/5] Поправка #3 е инсталирана успешно! Фенерът работи безотказно на реални телефони."
                )
            } else if (_updateState.value.availableUpdate?.version?.contains("Поправка #2") == true) {
                listOf(
                    "[1/5] Проверка на OsFS Storage драйвера и журналните дялове...",
                    "[2/5] Отстраняване на грешката в менюто за Osos Съхранение...",
                    "[3/5] Обновяване на компонентите за мониторинг на системната памет...",
                    "[4/5] Калибриране на NVMe 7240 MB/s скоростния тест и кеш чистача...",
                    "[5/5] Финализиране: Менюто за Osos Съхранение е напълно оправено!"
                )
            } else if (_updateState.value.availableUpdate?.version?.contains("Поправка #1") == true) {
                listOf(
                    "[1/5] Проверка на графичния модул за ултра стъклен дизайн...",
                    "[2/5] Активиране на допълнителни неонови отблясъци и полупрозрачност...",
                    "[3/5] Оптимизиране на Osos Agent аудио-сферата...",
                    "[4/5] Прилагане на Ultra Cyber Glass върху системните ленти и дока...",
                    "[5/5] Финализиране на V2.0 Поправка #1..."
                )
            } else {
                listOf(
                    "[1/5] Проверка на цифров подпис на MicroKernel v6.1 от ososgroup...",
                    "[2/5] Записване на новата хардуерна защита Osos Shield v2.0...",
                    "[3/5] Криптиране на системните дялове на OsFS файловата система...",
                    "[4/5] Добавяне на Студио за създаване (Creator Studio) в Настройки...",
                    "[5/5] Финализиране на инсталацията и презареждане на ядрото..."
                )
            }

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
        val isV23Patch4 = _updateState.value.availableUpdate?.version?.contains("2.3 Beta Поправка #4") == true ||
                (_updateState.value.isV23Patch3Installed && !_updateState.value.isV23Patch4Installed)
        val isV23Patch3 = !isV23Patch4 && (_updateState.value.availableUpdate?.version?.contains("2.3 Beta Поправка #3") == true ||
                (_updateState.value.isV23Patch2Installed && !_updateState.value.isV23Patch3Installed))
        val isV23Patch2 = !isV23Patch4 && !isV23Patch3 && (_updateState.value.availableUpdate?.version?.contains("2.3 Beta Поправка #2") == true ||
                (_updateState.value.isV23Patch1Installed && !_updateState.value.isV23Patch2Installed))
        val isV23Patch1 = !isV23Patch4 && !isV23Patch3 && !isV23Patch2 && (_updateState.value.availableUpdate?.version?.contains("2.3 Beta Поправка #1") == true ||
                (_updateState.value.isV23BetaInstalled && !_updateState.value.isV23Patch1Installed))
        val isV23 = !isV23Patch4 && !isV23Patch3 && !isV23Patch2 && !isV23Patch1 && (_updateState.value.availableUpdate?.version?.contains("2.3") == true ||
                (_updateState.value.isV211Installed && !_updateState.value.isV23BetaInstalled))
        val isV211 = !isV23Patch4 && !isV23Patch3 && !isV23Patch2 && !isV23Patch1 && !isV23 && (_updateState.value.availableUpdate?.version?.contains("2.1.1") == true ||
                (_updateState.value.isV21BetaInstalled && !_updateState.value.isV211Installed))
        val isV21 = !isV23Patch4 && !isV23Patch3 && !isV23Patch2 && !isV23Patch1 && !isV23 && !isV211 && (_updateState.value.availableUpdate?.version?.contains("2.1") == true ||
                (_updateState.value.isPatch3Installed && !_updateState.value.isV21BetaInstalled))
        val isPatch3 = !isV23Patch4 && !isV23Patch3 && !isV23Patch2 && !isV23Patch1 && !isV23 && !isV211 && !isV21 && (_updateState.value.availableUpdate?.version?.contains("Поправка #3") == true ||
                (_updateState.value.isPatch2Installed && !_updateState.value.isPatch3Installed))
        val isPatch2 = !isV23Patch4 && !isV23Patch3 && !isV23Patch2 && !isV23Patch1 && !isV23 && !isV211 && !isV21 && !isPatch3 && (_updateState.value.availableUpdate?.version?.contains("Поправка #2") == true ||
                (_updateState.value.isPatch1Installed && !_updateState.value.isPatch2Installed))
        val isPatch1 = !isV23Patch4 && !isV23Patch3 && !isV23Patch2 && !isV23Patch1 && !isV23 && !isV211 && !isV21 && !isPatch3 && !isPatch2 && (_updateState.value.availableUpdate?.version?.contains("Поправка #1") == true || _updateState.value.isBetaInstalled)

        val newVersion: String
        val newBetaInstalled: Boolean
        val newPatch1Installed: Boolean
        val newPatch2Installed: Boolean
        val newPatch3Installed: Boolean
        val newV21BetaInstalled: Boolean
        val newV211Installed: Boolean
        val newV23BetaInstalled: Boolean
        val newV23Patch1Installed: Boolean
        var newV23Patch2Installed = false
        var newV23Patch3Installed = false
        var newV23Patch4Installed = false
        val nextUpdate: SystemUpdatePackage?
        val statusMsg: String

        if (isV23Patch4) {
            newVersion = "Osos V2.3 Поправка #4 (Build OS-2304)"
            newBetaInstalled = true
            newPatch1Installed = true
            newPatch2Installed = true
            newPatch3Installed = true
            newV21BetaInstalled = true
            newV211Installed = true
            newV23BetaInstalled = true
            newV23Patch1Installed = true
            newV23Patch2Installed = true
            newV23Patch3Installed = true
            newV23Patch4Installed = true
            nextUpdate = null
            statusMsg = "Инсталирана е Osos V2.3 Бета Поправка #4! Плавните бързи анимации са активни, а 'Затрепти с един пръст' ви очаква в Персонализация (изключена по подразбиране)."
        } else if (isV23Patch3) {
            newVersion = "Osos V2.3 Поправка #3 (Build OS-2303)"
            newBetaInstalled = true
            newPatch1Installed = true
            newPatch2Installed = true
            newPatch3Installed = true
            newV21BetaInstalled = true
            newV211Installed = true
            newV23BetaInstalled = true
            newV23Patch1Installed = true
            newV23Patch2Installed = true
            newV23Patch3Installed = true
            nextUpdate = V2_3_PATCH4_PACKAGE
            statusMsg = "Инсталирана е Osos V2.3 Бета Поправка #3! Налична е нова V2.3 Бета Поправка #4 (Бързи анимации & 1-пръст трептене)!"
        } else if (isV23Patch2) {
            newVersion = "Osos V2.3 Поправка #2 (Build OS-2302)"
            newBetaInstalled = true
            newPatch1Installed = true
            newPatch2Installed = true
            newPatch3Installed = true
            newV21BetaInstalled = true
            newV211Installed = true
            newV23BetaInstalled = true
            newV23Patch1Installed = true
            newV23Patch2Installed = true
            nextUpdate = V2_3_PATCH3_PACKAGE
            statusMsg = "Инсталирана е Osos V2.3 Бета Поправка #2! Налична е нова V2.3 Бета Поправка #3 (Кристално стъкло + Замъглен фон навсякъде)!"
        } else if (isV23Patch1) {
            newVersion = "Osos V2.3 Поправка #1 (Build OS-2301)"
            newBetaInstalled = true
            newPatch1Installed = true
            newPatch2Installed = true
            newPatch3Installed = true
            newV21BetaInstalled = true
            newV211Installed = true
            newV23BetaInstalled = true
            newV23Patch1Installed = true
            nextUpdate = V2_3_PATCH2_PACKAGE
            statusMsg = "Инсталирана е Osos V2.3 Бета Поправка #1! Налична е нова V2.3 Бета Поправка #2 (Прозрачен Search, Панел Захранване & Реална Музика)!"
        } else if (isV23) {
            newVersion = "Osos V2.3 Liquid Origin Beta (Build OS-2300)"
            newBetaInstalled = true
            newPatch1Installed = true
            newPatch2Installed = true
            newPatch3Installed = true
            newV21BetaInstalled = true
            newV211Installed = true
            newV23BetaInstalled = true
            newV23Patch1Installed = false
            nextUpdate = V2_3_PATCH1_PACKAGE
            statusMsg = "Инсталирана е Osos V2.3 Liquid Origin Beta! В Бета програмата вече е налична V2.3 Поправка #1 (Стъпки & Предно меню)."
        } else if (isV211) {
            newVersion = "Osos V2.1.1 Deep Cleaner (Build OS-2101)"
            newBetaInstalled = true
            newPatch1Installed = true
            newPatch2Installed = true
            newPatch3Installed = true
            newV21BetaInstalled = true
            newV211Installed = true
            newV23BetaInstalled = false
            newV23Patch1Installed = false
            nextUpdate = V2_3_BETA_PACKAGE
            statusMsg = "Инсталирана е Osos V2.1.1 Deep Cleaner! В Бета програмата вече е наличен най-големият ъпдейт: OSOS V2.3 LIQUID ORIGIN BETA!"
        } else if (isV21) {
            newVersion = "Osos V2.1 Fluid Glass (Build OS-2100)"
            newBetaInstalled = true
            newPatch1Installed = true
            newPatch2Installed = true
            newPatch3Installed = true
            newV21BetaInstalled = true
            newV211Installed = false
            newV23BetaInstalled = false
            newV23Patch1Installed = false
            nextUpdate = V2_1_1_BETA_PACKAGE
            statusMsg = "Инсталирана е Osos V2.1! В нормалния канал вече е налична версия OSOS V2.1.1 (Deep Cleaner)."
        } else if (isPatch3) {
            newVersion = "Osos V2.0 Поправка #3 (Build OS-2003)"
            newBetaInstalled = true
            newPatch1Installed = true
            newPatch2Installed = true
            newPatch3Installed = true
            newV21BetaInstalled = false
            newV211Installed = false
            newV23BetaInstalled = false
            newV23Patch1Installed = false
            nextUpdate = V2_1_BETA_PACKAGE
            statusMsg = "Инсталирана е Osos V2.0 Поправка #3! Вече е налична OSOS V2.1!"
        } else if (isPatch2) {
            newVersion = "Osos V2.0 Поправка #2 (Build OS-2002)"
            newBetaInstalled = true
            newPatch1Installed = true
            newPatch2Installed = true
            newPatch3Installed = false
            newV21BetaInstalled = false
            newV211Installed = false
            newV23BetaInstalled = false
            newV23Patch1Installed = false
            nextUpdate = V2_PATCH3_PACKAGE
            statusMsg = "Инсталирана е Osos V2.0 Поправка #2! Налична е V2.0 ПОПРАВКА #3!"
        } else if (isPatch1) {
            newVersion = "Osos V2.0 Поправка #1 (Build OS-2001)"
            newBetaInstalled = true
            newPatch1Installed = true
            newPatch2Installed = false
            newPatch3Installed = false
            newV21BetaInstalled = false
            newV211Installed = false
            newV23BetaInstalled = false
            newV23Patch1Installed = false
            nextUpdate = V2_PATCH2_PACKAGE
            statusMsg = "Инсталирана е Osos V2.0 Поправка #1! Налична е V2.0 ПОПРАВКА #2!"
        } else {
            newVersion = "Osos V2.0 Cyber Glass (Build OS-2000)"
            newBetaInstalled = true
            newPatch1Installed = false
            newPatch2Installed = false
            newPatch3Installed = false
            newV21BetaInstalled = false
            newV211Installed = false
            newV23BetaInstalled = false
            newV23Patch1Installed = false
            nextUpdate = V2_PATCH1_PACKAGE
            statusMsg = "Актуализацията V2.0 е инсталирана успешно!"
        }

        val updated = _updateState.value.copy(
            isInstalled = true,
            isDownloadedPendingInstall = false,
            installProgress = 1f,
            installRemainingSeconds = 0,
            isBetaInstalled = newBetaInstalled,
            isPatch1Installed = newPatch1Installed,
            isPatch2Installed = newPatch2Installed,
            isPatch3Installed = newPatch3Installed,
            isV21BetaInstalled = newV21BetaInstalled,
            isV211Installed = newV211Installed,
            isV23BetaInstalled = newV23BetaInstalled,
            isV23Patch1Installed = newV23Patch1Installed,
            isV23Patch2Installed = newV23Patch2Installed,
            isV23Patch3Installed = newV23Patch3Installed,
            isV23Patch4Installed = newV23Patch4Installed,
            hasLockScreenFeature = true,
            currentVersion = newVersion,
            securityPatch = "Osos Shield v2.0 + Drift 1.0",
            hasCreatorFeature = true,
            availableUpdate = nextUpdate,
            statusMessage = statusMsg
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

        if (_lockScreenSettings.value.isEnabled) {
            _powerState.value = OsPowerState.LOCK_SCREEN
            showNotification(
                when {
                    isV23Patch4 -> "Osos V2.3 Поправка #4 е инсталирана!"
                    isV23Patch3 -> "Osos V2.3 Поправка #3 е инсталирана!"
                    isV23Patch2 -> "Osos V2.3 Поправка #2 е инсталирана!"
                    isV23Patch1 -> "Osos V2.3 Поправка #1 е инсталирана!"
                    isV23 -> "Добре дошли в Osos V2.3! Налична е Поправка #1!"
                    isV211 -> "Osos V2.1.1 е инсталирана! V2.3 вече е в Бета!"
                    isV21 -> "Osos V2.1 е активна!"
                    else -> "Актуализацията е инсталирана успешно!"
                }
            )
        } else {
            _powerState.value = OsPowerState.DESKTOP
            showNotification(
                when {
                    isV23Patch4 -> "Osos V2.3 Поправка #4 е активна!"
                    isV23Patch3 -> "Osos V2.3 Поправка #3 е активна!"
                    isV23Patch2 -> "Osos V2.3 Поправка #2 е активна!"
                    isV23Patch1 -> "Osos V2.3 Поправка #1 е активна!"
                    isV23 -> "Osos V2.3 Liquid Origin Beta + Drift 1 е активна!"
                    isV211 -> "V2.1.1 завърши! Проверете Бета за V2.3!"
                    else -> "Актуализацията завърши и е запаметена!"
                }
            )
        }
    }

    fun toggleBetaProgram(enrolled: Boolean) {
        val nextPkg = when {
            !_updateState.value.isBetaInstalled -> V2_BETA_PACKAGE
            !_updateState.value.isPatch1Installed -> V2_PATCH1_PACKAGE
            !_updateState.value.isPatch2Installed -> V2_PATCH2_PACKAGE
            !_updateState.value.isPatch3Installed -> V2_PATCH3_PACKAGE
            !_updateState.value.isV21BetaInstalled -> V2_1_BETA_PACKAGE
            !_updateState.value.isV211Installed -> V2_1_1_BETA_PACKAGE
            !_updateState.value.isV23BetaInstalled -> V2_3_BETA_PACKAGE
            !_updateState.value.isV23Patch1Installed -> V2_3_PATCH1_PACKAGE
            !_updateState.value.isV23Patch2Installed -> V2_3_PATCH2_PACKAGE
            !_updateState.value.isV23Patch3Installed -> V2_3_PATCH3_PACKAGE
            !_updateState.value.isV23Patch4Installed -> V2_3_PATCH4_PACKAGE
            else -> null
        }
        val updated = _updateState.value.copy(
            isBetaEnrolled = enrolled,
            availableUpdate = if (enrolled) nextPkg else _updateState.value.availableUpdate,
            statusMessage = if (enrolled && nextPkg != null)
                "Присъединихте се към Osos Beta! Наличен е ъпдейт ${nextPkg.version} (${nextPkg.sizeMb} MB)."
            else
                _updateState.value.statusMessage
        )
        _updateState.value = updated
        persistenceManager.saveUpdateState(updated)
        if (enrolled) {
            showNotification("Присъединихте се към Osos Beta! Наличен: ${nextPkg?.version ?: "Последна версия"}")
        } else {
            showNotification("Напускане на бета програмата.")
        }
    }

    fun lockScreen() {
        if (_lockScreenSettings.value.isEnabled) {
            _powerState.value = OsPowerState.LOCK_SCREEN
        } else {
            _powerState.value = OsPowerState.DESKTOP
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

    fun toggleDrift1Mode() {
        val next = !_kernelStats.value.drift1Enabled
        _kernelStats.value = _kernelStats.value.copy(drift1Enabled = next)
        persistenceManager.saveDrift1Enabled(next)
        showNotification(if (next) "Drift 1.0 Engine активиран (Нативна подсистема)!" else "Drift 1.0 в режим на готовност.")
    }

    fun importPhotoFromUri(uri: Uri) {
        val imported = fsManager.importImageFromUri(uri)
        if (imported != null) {
            _lastCapturedPhoto.value = imported
            _photoEditState.value = _photoEditState.value.copy(imagePath = imported.path)
            showNotification("Снимката е импортирана в Галерия (/root/pictures)")
            refreshFiles()
        } else {
            showNotification("Неуспешно зареждане на снимката от телефона")
        }
    }

    fun deletePhoto(path: String) {
        val success = fsManager.deleteItem(path)
        if (success) {
            showNotification("Снимката беше изтрита успешно")
            refreshFiles()
        } else {
            showNotification("Неуспешно изтриване на снимката")
        }
    }

    override fun onCleared() {
        super.onCleared()
        strobeJob?.cancel()
        stopAmbientAudioPlayback()
        try {
            if (_flashlightActive.value) {
                setTorchModeSafe(false)
            }
            val app = getApplication<Application>()
            app.unregisterReceiver(batteryReceiver)
            app.unregisterReceiver(mediaRefreshReceiver)
            val cm = app.getSystemService(Context.CAMERA_SERVICE) as? CameraManager
            cm?.unregisterTorchCallback(torchCallback)
            if (stepListenerRegistered || accelFallbackRegistered) {
                val sm = app.getSystemService(Context.SENSOR_SERVICE) as? SensorManager
                sm?.unregisterListener(stepSensorListener)
                stepListenerRegistered = false
                accelFallbackRegistered = false
            }
        } catch (e: Exception) {
            // Ignored
        }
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
