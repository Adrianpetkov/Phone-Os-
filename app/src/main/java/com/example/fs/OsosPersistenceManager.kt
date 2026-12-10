package com.example.fs

import android.content.Context
import android.content.SharedPreferences
import com.example.model.CreatorItem
import com.example.model.KernelStats
import com.example.model.SystemUpdatePackage
import com.example.model.UpdateState
import com.example.model.VideoCallSettings
import com.example.model.VirtualBackground
import java.io.File

class OsosPersistenceManager(private val context: Context, private val rootDir: File) {

    private val prefs: SharedPreferences =
        context.getSharedPreferences("osos_native_system_prefs", Context.MODE_PRIVATE)

    companion object {
        private const val KEY_TURBO_MODE = "kernel_turbo_mode"
        private const val KEY_VIRTUAL_BG = "video_virtual_bg"
        private const val KEY_BEAUTY_ENABLED = "video_beauty_enabled"
        private const val KEY_BEAUTY_STRENGTH = "video_beauty_strength"
        private const val KEY_LIGHTING_BOOST = "video_lighting_boost"
        private const val KEY_NOISE_SUPPRESSION = "video_noise_suppression"
        private const val KEY_LOW_LATENCY = "video_low_latency"
        private const val KEY_VIDEO_RES = "video_resolution"
        private const val KEY_AUTO_UPDATE_WIFI = "update_auto_wifi"
        private const val KEY_LAST_CHECKED = "update_last_checked"
        private const val KEY_UPDATE_INSTALLED = "update_is_installed"
        private const val KEY_UPDATE_DOWNLOADED_PENDING = "update_downloaded_pending"
        private const val KEY_BETA_ENROLLED = "beta_enrolled"
        private const val KEY_BETA_INSTALLED = "beta_installed"
        private const val KEY_PATCH1_INSTALLED = "patch1_installed"
        private const val KEY_PATCH2_INSTALLED = "patch2_installed"
        private const val KEY_PATCH3_INSTALLED = "patch3_installed"
        private const val KEY_LOCKSCREEN_ENABLED = "lockscreen_enabled"
        private const val KEY_LOCKSCREEN_CLOCK_STYLE = "lockscreen_clock_style"
        private const val KEY_LOCKSCREEN_SHOW_WEATHER = "lockscreen_show_weather"
        private const val KEY_LOCKSCREEN_MESSAGE = "lockscreen_message"
        private const val KEY_CURRENT_VERSION = "system_current_version"
        private const val KEY_SECURITY_PATCH = "system_security_patch"
        private const val KEY_CREATOR_UNLOCKED = "system_creator_unlocked"
        private const val KEY_WIFI_ACTIVE = "quick_wifi_active"
        private const val KEY_BT_ACTIVE = "quick_bt_active"
        private const val KEY_FLASHLIGHT_ACTIVE = "quick_flashlight_active"
        private const val KEY_BRIGHTNESS = "quick_brightness"
        private const val KEY_WATERMARK = "photo_watermark"
        private const val KEY_LAST_PHOTO_PATH = "last_captured_photo_path"
        private const val KEY_BOOT_COUNT = "system_boot_count"
        private const val KEY_AGENT_ENABLED = "osos_agent_enabled"
        private const val KEY_SETUP_COMPLETED = "system_setup_completed"
        private const val KEY_V21_BETA_INSTALLED = "v21_beta_installed"
        private const val KEY_V211_INSTALLED = "v211_installed"
        private const val KEY_V23_BETA_INSTALLED = "v23_beta_installed"
        private const val KEY_V23_PATCH1_INSTALLED = "v23_patch1_installed"
        private const val KEY_V23_PATCH2_INSTALLED = "v23_patch2_installed"
        private const val KEY_V23_PATCH3_INSTALLED = "v23_patch3_installed"
        private const val KEY_V23_PATCH4_INSTALLED = "v23_patch4_installed"
        private const val KEY_STEPS_TODAY = "steps_today_count"
        private const val KEY_STEPS_DATE = "steps_today_date"
        private const val KEY_STEPS_SENSOR_BASELINE = "steps_sensor_baseline"
        private const val KEY_STEPS_GOAL = "steps_daily_goal"
        private const val KEY_LAST_CLEAN_TIME = "system_last_clean_time"
        private const val KEY_LAST_CLEANED_MB = "system_last_cleaned_mb"
        private const val KEY_DESKTOP_CLOCK_STYLE = "desktop_clock_style"
        private const val KEY_DESKTOP_SHOW_WEATHER = "desktop_show_weather"
        private const val KEY_DESKTOP_SHOW_CLOCK = "desktop_show_clock"
        private const val KEY_DESKTOP_SHOW_BATTERY = "desktop_show_battery"
        private const val KEY_DESKTOP_SHOW_DATE = "desktop_show_date"
        private const val KEY_DESKTOP_SHOW_TOOLS = "desktop_show_tools_folder"
        private const val KEY_DESKTOP_SHOW_STEPS = "desktop_show_steps"
        private const val KEY_DESKTOP_SHOW_MUSIC = "desktop_show_music"
        private const val KEY_DESKTOP_WALLPAPER_THEME = "desktop_wallpaper_theme"
        private const val KEY_DESKTOP_CITY = "desktop_weather_city"
        private const val KEY_DESKTOP_TEMP = "desktop_weather_temp"
        private const val KEY_DESKTOP_CONDITION = "desktop_weather_condition"
        private const val KEY_DESKTOP_ONE_FINGER_JIGGLE = "desktop_one_finger_jiggle"
        private const val KEY_DESKTOP_APP_ORDER = "desktop_custom_app_order"
        private const val KEY_QUICK_TILES = "custom_quick_tiles"
        private const val KEY_CC_GLASS_THEME = "cc_glass_theme"
        private const val KEY_CC_GLASS_OPACITY = "cc_glass_opacity"
        private const val KEY_CC_SHOW_MEDIA = "cc_show_media"
        private const val KEY_CC_SHOW_DRIFT = "cc_show_drift"
        private const val KEY_DRIFT1_ENABLED = "system_drift1_enabled"
        private const val KEY_ACCENT_COLOR = "system_accent_color"
        private const val KEY_DEVICE_NAME = "system_device_name"
    }

    init {
        incrementBootCount()
        syncToSystemFile()
    }

    // --- First Boot & Factory Setup Wizard ---
    fun isSetupCompleted(): Boolean {
        return prefs.getBoolean(KEY_SETUP_COMPLETED, false)
    }

    fun saveSetupCompleted(completed: Boolean) {
        prefs.edit().putBoolean(KEY_SETUP_COMPLETED, completed).apply()
        syncToSystemFile()
    }

    fun getDeviceName(): String {
        return prefs.getString(KEY_DEVICE_NAME, "Osos Phone Ultra") ?: "Osos Phone Ultra"
    }

    fun saveDeviceName(name: String) {
        prefs.edit().putString(KEY_DEVICE_NAME, name).apply()
    }

    fun getAccentColorName(): String {
        return prefs.getString(KEY_ACCENT_COLOR, "CYBER_CYAN") ?: "CYBER_CYAN"
    }

    fun saveAccentColorName(color: String) {
        prefs.edit().putString(KEY_ACCENT_COLOR, color).apply()
    }

    fun performFactoryReset() {
        prefs.edit().clear().apply()
        saveSetupCompleted(false)
        syncToSystemFile()
    }

    // --- Desktop Widget Customization ---
    fun loadDesktopWidgetSettings(): com.example.model.DesktopWidgetSettings {
        return com.example.model.DesktopWidgetSettings(
            showWeatherWidget = prefs.getBoolean(KEY_DESKTOP_SHOW_WEATHER, true),
            showClockWidget = prefs.getBoolean(KEY_DESKTOP_SHOW_CLOCK, true),
            clockStyle = prefs.getString(KEY_DESKTOP_CLOCK_STYLE, "iOS Стил (12:38)") ?: "iOS Стил (12:38)",
            showBatteryWidget = prefs.getBoolean(KEY_DESKTOP_SHOW_BATTERY, true),
            showDateWidget = prefs.getBoolean(KEY_DESKTOP_SHOW_DATE, true),
            showToolsFolderWidget = prefs.getBoolean(KEY_DESKTOP_SHOW_TOOLS, true),
            showStepsWidget = prefs.getBoolean(KEY_DESKTOP_SHOW_STEPS, true),
            showMusicWidget = prefs.getBoolean(KEY_DESKTOP_SHOW_MUSIC, true),
            wallpaperTheme = prefs.getString(KEY_DESKTOP_WALLPAPER_THEME, "Liquid Amber") ?: "Liquid Amber",
            weatherCity = prefs.getString(KEY_DESKTOP_CITY, "София") ?: "София",
            weatherTemp = prefs.getString(KEY_DESKTOP_TEMP, "24°C") ?: "24°C",
            weatherCondition = prefs.getString(KEY_DESKTOP_CONDITION, "Слънчево") ?: "Слънчево",
            enableOneFingerJiggle = prefs.getBoolean(KEY_DESKTOP_ONE_FINGER_JIGGLE, false)
        )
    }

    fun saveDesktopWidgetSettings(settings: com.example.model.DesktopWidgetSettings) {
        prefs.edit()
            .putBoolean(KEY_DESKTOP_SHOW_WEATHER, settings.showWeatherWidget)
            .putBoolean(KEY_DESKTOP_SHOW_CLOCK, settings.showClockWidget)
            .putString(KEY_DESKTOP_CLOCK_STYLE, settings.clockStyle)
            .putBoolean(KEY_DESKTOP_SHOW_BATTERY, settings.showBatteryWidget)
            .putBoolean(KEY_DESKTOP_SHOW_DATE, settings.showDateWidget)
            .putBoolean(KEY_DESKTOP_SHOW_TOOLS, settings.showToolsFolderWidget)
            .putBoolean(KEY_DESKTOP_SHOW_STEPS, settings.showStepsWidget)
            .putBoolean(KEY_DESKTOP_SHOW_MUSIC, settings.showMusicWidget)
            .putString(KEY_DESKTOP_WALLPAPER_THEME, settings.wallpaperTheme)
            .putString(KEY_DESKTOP_CITY, settings.weatherCity)
            .putString(KEY_DESKTOP_TEMP, settings.weatherTemp)
            .putString(KEY_DESKTOP_CONDITION, settings.weatherCondition)
            .putBoolean(KEY_DESKTOP_ONE_FINGER_JIGGLE, settings.enableOneFingerJiggle)
            .apply()
        syncToSystemFile()
    }

    // --- Custom Desktop App Icon Order (Hold & Drag Reordering) ---
    fun loadDesktopAppOrder(): List<String> {
        val raw = prefs.getString(KEY_DESKTOP_APP_ORDER, null)
        return if (!raw.isNullOrEmpty()) {
            raw.split("|||").map { it.trim() }.filter { it.isNotEmpty() }
        } else {
            emptyList()
        }
    }

    fun saveDesktopAppOrder(orderKeys: List<String>) {
        prefs.edit().putString(KEY_DESKTOP_APP_ORDER, orderKeys.joinToString("|||")).apply()
    }

    // --- Quick Settings Tile & Control Center Customization ---
    fun loadQuickTileIds(): List<String> {
        val raw = prefs.getString(KEY_QUICK_TILES, null)
        return if (!raw.isNullOrEmpty()) {
            raw.split(",").map { it.trim() }.filter { it.isNotEmpty() }
        } else {
            listOf("WIFI", "BT", "TURBO", "TORCH", "HOTSPOT", "AIRPLANE", "DND", "BATTERY_SAVER")
        }
    }

    fun saveQuickTileIds(tileIds: List<String>) {
        prefs.edit().putString(KEY_QUICK_TILES, tileIds.joinToString(",")).apply()
        syncToSystemFile()
    }

    fun loadControlCenterSettings(): com.example.model.ControlCenterSettings {
        return com.example.model.ControlCenterSettings(
            glassTheme = prefs.getString(KEY_CC_GLASS_THEME, "Liquid Amber") ?: "Liquid Amber",
            glassOpacity = prefs.getFloat(KEY_CC_GLASS_OPACITY, 0.46f),
            showMediaPlayer = prefs.getBoolean(KEY_CC_SHOW_MEDIA, true),
            showDriftTelemetry = prefs.getBoolean(KEY_CC_SHOW_DRIFT, true),
            tileShape = "SQUARE"
        )
    }

    fun saveControlCenterSettings(settings: com.example.model.ControlCenterSettings) {
        prefs.edit()
            .putString(KEY_CC_GLASS_THEME, settings.glassTheme)
            .putFloat(KEY_CC_GLASS_OPACITY, settings.glassOpacity)
            .putBoolean(KEY_CC_SHOW_MEDIA, settings.showMediaPlayer)
            .putBoolean(KEY_CC_SHOW_DRIFT, settings.showDriftTelemetry)
            .apply()
    }

    fun loadDrift1Enabled(): Boolean = prefs.getBoolean(KEY_DRIFT1_ENABLED, true)
    fun saveDrift1Enabled(enabled: Boolean) {
        prefs.edit().putBoolean(KEY_DRIFT1_ENABLED, enabled).apply()
    }

    // --- Real Hardware Steps Persistence ---
    fun loadStepsToday(todayDateKey: String): Int {
        val perDay = prefs.getInt("steps_history_$todayDateKey", -1)
        if (perDay >= 0) return perDay
        val savedDate = prefs.getString(KEY_STEPS_DATE, "") ?: ""
        return if (savedDate == todayDateKey) prefs.getInt(KEY_STEPS_TODAY, 0) else 0
    }

    fun saveStepsToday(todayDateKey: String, steps: Int) {
        prefs.edit()
            .putString(KEY_STEPS_DATE, todayDateKey)
            .putInt(KEY_STEPS_TODAY, steps)
            .putInt("steps_history_$todayDateKey", steps)
            .apply()
    }

    fun loadWeeklyStepsHistory(last7DateKeys: List<String>): List<Int> {
        return last7DateKeys.map { key ->
            prefs.getInt("steps_history_$key", 0).coerceAtLeast(0)
        }
    }

    fun loadStepsSensorBaseline(todayDateKey: String): Float {
        val savedDate = prefs.getString(KEY_STEPS_DATE, "") ?: ""
        return if (savedDate == todayDateKey) prefs.getFloat(KEY_STEPS_SENSOR_BASELINE, -1f) else -1f
    }

    fun saveStepsSensorBaseline(todayDateKey: String, baseline: Float) {
        prefs.edit()
            .putString(KEY_STEPS_DATE, todayDateKey)
            .putFloat(KEY_STEPS_SENSOR_BASELINE, baseline)
            .apply()
    }

    fun loadStepsGoal(): Int = prefs.getInt(KEY_STEPS_GOAL, 8000)
    fun saveStepsGoal(goal: Int) {
        prefs.edit().putInt(KEY_STEPS_GOAL, goal).apply()
    }

    // --- Osos Agent Settings ---
    fun loadAgentEnabled(): Boolean {
        return prefs.getBoolean(KEY_AGENT_ENABLED, true)
    }

    fun saveAgentEnabled(enabled: Boolean) {
        prefs.edit().putBoolean(KEY_AGENT_ENABLED, enabled).apply()
    }

    // --- Video Call Settings ---
    fun loadVideoCallSettings(): VideoCallSettings {
        val bgName = prefs.getString(KEY_VIRTUAL_BG, VirtualBackground.STUDIO_BLUR.name) ?: VirtualBackground.STUDIO_BLUR.name
        val bg = try {
            VirtualBackground.valueOf(bgName)
        } catch (e: Exception) {
            VirtualBackground.STUDIO_BLUR
        }

        return VideoCallSettings(
            virtualBackground = bg,
            beautyFilterEnabled = prefs.getBoolean(KEY_BEAUTY_ENABLED, true),
            beautyStrength = prefs.getFloat(KEY_BEAUTY_STRENGTH, 0.65f),
            lightingBoost = prefs.getBoolean(KEY_LIGHTING_BOOST, true),
            noiseSuppressionEnabled = prefs.getBoolean(KEY_NOISE_SUPPRESSION, true),
            lowLatencyCodec = prefs.getBoolean(KEY_LOW_LATENCY, true),
            resolution = prefs.getString(KEY_VIDEO_RES, "1080p Crystal (60fps)") ?: "1080p Crystal (60fps)"
        )
    }

    fun saveVideoCallSettings(settings: VideoCallSettings) {
        prefs.edit()
            .putString(KEY_VIRTUAL_BG, settings.virtualBackground.name)
            .putBoolean(KEY_BEAUTY_ENABLED, settings.beautyFilterEnabled)
            .putFloat(KEY_BEAUTY_STRENGTH, settings.beautyStrength)
            .putBoolean(KEY_LIGHTING_BOOST, settings.lightingBoost)
            .putBoolean(KEY_NOISE_SUPPRESSION, settings.noiseSuppressionEnabled)
            .putBoolean(KEY_LOW_LATENCY, settings.lowLatencyCodec)
            .putString(KEY_VIDEO_RES, settings.resolution)
            .apply()

        syncToSystemFile()
    }

    // --- Update State & Installed OTA ---
    fun loadUpdateState(): UpdateState {
        val securityPatch = prefs.getString(
            KEY_SECURITY_PATCH,
            "Osos Shield v2.0 • Drift 1 Ready"
        ) ?: "Osos Shield v2.0 • Drift 1 Ready"

        val pending = prefs.getBoolean(KEY_UPDATE_DOWNLOADED_PENDING, false)
        val isBetaEnrolled = prefs.getBoolean(KEY_BETA_ENROLLED, true)
        val isBetaInstalled = prefs.getBoolean(KEY_BETA_INSTALLED, true)
        val isPatch1Installed = prefs.getBoolean(KEY_PATCH1_INSTALLED, true)
        val isPatch2Installed = prefs.getBoolean(KEY_PATCH2_INSTALLED, true)
        val isPatch3Installed = prefs.getBoolean(KEY_PATCH3_INSTALLED, true)
        // Previous normal versions are pre-installed; V2.1 & V2.1.1 moved from beta into Normal channel!
        val isV21BetaInstalled = prefs.getBoolean(KEY_V21_BETA_INSTALLED, true)
        val isV211Installed = prefs.getBoolean(KEY_V211_INSTALLED, false)
        val isV23BetaInstalled = prefs.getBoolean(KEY_V23_BETA_INSTALLED, false)
        val isV23Patch1Installed = prefs.getBoolean(KEY_V23_PATCH1_INSTALLED, false)
        val isV23Patch2Installed = prefs.getBoolean(KEY_V23_PATCH2_INSTALLED, false)
        val isV23Patch3Installed = prefs.getBoolean(KEY_V23_PATCH3_INSTALLED, false)
        val isV23Patch4Installed = prefs.getBoolean(KEY_V23_PATCH4_INSTALLED, false)

        val activeVersion = when {
            isV23Patch4Installed -> "Osos V2.3 Поправка #4 (Build OS-2304)"
            isV23Patch3Installed -> "Osos V2.3 Поправка #3 (Build OS-2303)"
            isV23Patch2Installed -> "Osos V2.3 Поправка #2 (Build OS-2302)"
            isV23Patch1Installed -> "Osos V2.3 Поправка #1 (Build OS-2301)"
            isV23BetaInstalled -> "Osos V2.3 Liquid Origin Beta (Build OS-2300)"
            isV211Installed -> "Osos V2.1.1 Deep Cleaner (Build OS-2101)"
            isV21BetaInstalled -> "Osos V2.1 Fluid Glass (Build OS-2100)"
            else -> "Osos V2.0 (Build OS-2003)"
        }

        val v211NormalPkg = com.example.model.SystemUpdatePackage(
            version = "Osos V2.1.1 Deep Cleaner (Build OS-2101)",
            sizeMb = 95,
            releaseDate = "16.10.2026",
            title = "Osos V2.1.1 — Стабилна версия (Преместена от Бета в Нормалния канал)",
            isBeta = false,
            changelog = listOf(
                "🧹 Истинско дълбоко почистване на RAM: Принудително изчистване на паметта (Real Garbage Collection & Cache Trimming), освобождава реална RAM на физическия ви телефон!",
                "💾 Истинско почистване на ROM / Кеш: Реално изтриване на временните кеш файлове на телефона (app cache, code cache, external cache и OsFS временни файлове).",
                "📊 Хардуерен мониторинг в реално време: Живи диаграми за точното количество свободна и заета физическа RAM и ROM памет.",
                "✨ След инсталиране на V2.1.1 в Бета програмата веднага се отключва НАЙ-ГОЛЕМИЯТ ъпдейт — Osos V2.3!"
            )
        )

        val v23BetaPkg = com.example.model.SystemUpdatePackage(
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

        val v23Patch1Pkg = com.example.model.SystemUpdatePackage(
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

        val v23Patch2Pkg = com.example.model.SystemUpdatePackage(
            version = "Osos V2.3 Beta Поправка #2 (Build OS-2302)",
            sizeMb = 148,
            releaseDate = "09.12.2026",
            title = "Osos V2.3 Бета Поправка #2 — Прозрачен Search, Нов Панел Захранване & Реална Музика",
            isBeta = true,
            changelog = listOf(
                "🔍 Преобразен Liquid Glass Search бар: Кристално прозрачно стъкло с оптичен отблясък, бързи команди и мигновено търсене.",
                "🔌 Изцяло нов Панел за Захранване & Control Center без сливане: Плътен затъмнен стъклен фон предотвратява преливането на долните икони зад бутоните горе — кристална четимост за Изключване, Рестартиране и Заключване!",
                "🎨 Модерен OriginOS дизайн за Актуализация на системата: Светеща значка, разделени стъклени карти за версия/новини и бутон 'Изтегляне и инсталиране'.",
                "🎵 Истинската песен от телефона в реално време: Показва и управлява реалната песен, която слушаш на телефона (Spotify, YouTube Music и др.), а когато не слушаш — показва вградения Osos плеър."
            )
        )

        val v23Patch3Pkg = com.example.model.SystemUpdatePackage(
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

        val v23Patch4Pkg = com.example.model.SystemUpdatePackage(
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

        val initialAvailable = when {
            !isV211Installed -> v211NormalPkg
            !isV23BetaInstalled -> v23BetaPkg
            !isV23Patch1Installed -> v23Patch1Pkg
            !isV23Patch2Installed -> v23Patch2Pkg
            !isV23Patch3Installed -> v23Patch3Pkg
            !isV23Patch4Installed -> v23Patch4Pkg
            else -> null
        }

        return UpdateState(
            lastChecked = prefs.getString(KEY_LAST_CHECKED, "Днес, 13:28") ?: "Днес, 13:28",
            autoUpdateWifi = prefs.getBoolean(KEY_AUTO_UPDATE_WIFI, true),
            isInstalled = true,
            isDownloadedPendingInstall = pending,
            availableUpdate = initialAvailable,
            currentVersion = prefs.getString(KEY_CURRENT_VERSION, activeVersion) ?: activeVersion,
            securityPatch = securityPatch,
            hasCreatorFeature = true,
            isBetaEnrolled = isBetaEnrolled,
            isBetaInstalled = isBetaInstalled,
            isPatch1Installed = isPatch1Installed,
            isPatch2Installed = isPatch2Installed,
            isPatch3Installed = isPatch3Installed,
            isV21BetaInstalled = isV21BetaInstalled,
            isV211Installed = isV211Installed,
            isV23BetaInstalled = isV23BetaInstalled,
            isV23Patch1Installed = isV23Patch1Installed,
            isV23Patch2Installed = isV23Patch2Installed,
            isV23Patch3Installed = isV23Patch3Installed,
            isV23Patch4Installed = isV23Patch4Installed,
            hasLockScreenFeature = true,
            statusMessage = when {
                isV23Patch4Installed ->
                    "Osos V2.3 Бета Поправка #4 (Build OS-2304) е активна! Бързите плавни анимации и опцията за трептене с 1 пръст са готови."
                isV23Patch3Installed ->
                    "Osos V2.3 Бета Поправка #3 е активна! Налична е нова Бета Поправка #4 (Бързи плавни анимации & 1-пръст трептене)!"
                isV23Patch2Installed ->
                    "Osos V2.3 Бета Поправка #2 е активна! Налична е нова Бета Поправка #3 (Кристално стъкло + Frosted Blur навсякъде)!"
                isV23Patch1Installed ->
                    "Osos V2.3 Бета Поправка #1 е активна! Налична е нова Бета Поправка #2 (Прозрачен Search, Панел Захранване & Реална музика)!"
                isV23BetaInstalled ->
                    "Osos V2.3 Liquid Origin Beta е активна! Налична е нова бета поправка: V2.3 Поправка #1 за предния екран и стъпките!"
                isV211Installed ->
                    "Osos V2.1.1 (Нормален канал) е активна! В Бета програмата вече е наличен НАЙ-ГОЛЕМИЯТ ъпдейт: Osos V2.3 Liquid Origin Beta!"
                pending ->
                    "Актуализацията е изтеглена! Рестартирайте устройството, за да се инсталира."
                else ->
                    "Предишните версии (до V2.1) са предварително инсталирани. V2.1.1 вече е в Нормалния канал — изтеглете я, за да отключите V2.3 в Бета!"
            }
        )
    }

    fun saveUpdateState(state: UpdateState) {
        prefs.edit()
            .putString(KEY_LAST_CHECKED, state.lastChecked)
            .putBoolean(KEY_AUTO_UPDATE_WIFI, state.autoUpdateWifi)
            .putBoolean(KEY_UPDATE_INSTALLED, state.isInstalled)
            .putBoolean(KEY_UPDATE_DOWNLOADED_PENDING, state.isDownloadedPendingInstall)
            .putBoolean(KEY_BETA_ENROLLED, state.isBetaEnrolled)
            .putBoolean(KEY_BETA_INSTALLED, state.isBetaInstalled)
            .putBoolean(KEY_PATCH1_INSTALLED, state.isPatch1Installed)
            .putBoolean(KEY_PATCH2_INSTALLED, state.isPatch2Installed)
            .putBoolean(KEY_PATCH3_INSTALLED, state.isPatch3Installed)
            .putBoolean(KEY_V21_BETA_INSTALLED, state.isV21BetaInstalled)
            .putBoolean(KEY_V211_INSTALLED, state.isV211Installed)
            .putBoolean(KEY_V23_BETA_INSTALLED, state.isV23BetaInstalled)
            .putBoolean(KEY_V23_PATCH1_INSTALLED, state.isV23Patch1Installed)
            .putBoolean(KEY_V23_PATCH2_INSTALLED, state.isV23Patch2Installed)
            .putBoolean(KEY_V23_PATCH3_INSTALLED, state.isV23Patch3Installed)
            .putBoolean(KEY_V23_PATCH4_INSTALLED, state.isV23Patch4Installed)
            .putString(KEY_CURRENT_VERSION, state.currentVersion)
            .putString(KEY_SECURITY_PATCH, state.securityPatch)
            .putBoolean(KEY_CREATOR_UNLOCKED, state.hasCreatorFeature)
            .apply()

        syncToSystemFile()
    }

    fun saveLastCleanStats(time: String, mb: Double) {
        prefs.edit()
            .putString(KEY_LAST_CLEAN_TIME, time)
            .putFloat(KEY_LAST_CLEANED_MB, mb.toFloat())
            .apply()
    }

    fun loadLastCleanTime(): String = prefs.getString(KEY_LAST_CLEAN_TIME, "Не е почиствано") ?: "Не е почиствано"
    fun loadLastCleanedMb(): Double = prefs.getFloat(KEY_LAST_CLEANED_MB, 0f).toDouble()

    // --- Lock Screen Settings Persistence ---
    fun loadLockScreenSettings(): com.example.model.LockScreenSettings {
        return com.example.model.LockScreenSettings(
            isEnabled = prefs.getBoolean(KEY_LOCKSCREEN_ENABLED, true),
            clockStyle = prefs.getString(KEY_LOCKSCREEN_CLOCK_STYLE, "iOS Стил (12:38)") ?: "iOS Стил (12:38)",
            showWeather = prefs.getBoolean(KEY_LOCKSCREEN_SHOW_WEATHER, true),
            customMessage = prefs.getString(KEY_LOCKSCREEN_MESSAGE, "Osos Phone Ultra • Shield v2.0 Активен") ?: "Osos Phone Ultra • Shield v2.0 Активен"
        )
    }

    fun saveLockScreenSettings(settings: com.example.model.LockScreenSettings) {
        prefs.edit()
            .putBoolean(KEY_LOCKSCREEN_ENABLED, settings.isEnabled)
            .putString(KEY_LOCKSCREEN_CLOCK_STYLE, settings.clockStyle)
            .putBoolean(KEY_LOCKSCREEN_SHOW_WEATHER, settings.showWeather)
            .putString(KEY_LOCKSCREEN_MESSAGE, settings.customMessage)
            .apply()

        syncToSystemFile()
    }

    // --- Creator Feature Items Persistence ---
    fun loadCreatorItems(): List<CreatorItem> {
        val file = File(File(rootDir, "system"), "creator_items.txt")
        if (!file.exists()) {
            return listOf(
                CreatorItem(
                    id = "1",
                    title = "AMOLED Cyan Кибер Тема",
                    category = "Тема",
                    content = "Акцент: #00E5FF, Повърхност: #070B12, Честота: 120Hz DirectSync"
                ),
                CreatorItem(
                    id = "2",
                    title = "Osos Shield Анти-подслушване",
                    category = "Защита",
                    content = "Пълно криптиране на микрофона и камерата при изключен екран"
                )
            )
        }

        val result = mutableListOf<CreatorItem>()
        file.readLines().forEach { line ->
            val parts = line.split("|||")
            if (parts.size >= 4) {
                result.add(
                    CreatorItem(
                        id = parts[0],
                        title = parts[1],
                        category = parts[2],
                        content = parts[3]
                    )
                )
            }
        }
        return result
    }

    fun saveCreatorItems(items: List<CreatorItem>) {
        val sysDir = File(rootDir, "system").apply { mkdirs() }
        val file = File(sysDir, "creator_items.txt")
        val lines = items.map { "${it.id}|||${it.title}|||${it.category}|||${it.content}" }
        file.writeText(lines.joinToString("\n"))
        syncToSystemFile()
    }

    // --- Kernel Stats ---
    fun loadKernelTurboMode(): Boolean {
        return prefs.getBoolean(KEY_TURBO_MODE, true)
    }

    fun saveKernelTurboMode(turbo: Boolean) {
        prefs.edit().putBoolean(KEY_TURBO_MODE, turbo).apply()
        syncToSystemFile()
    }

    // --- Quick Settings ---
    fun loadWifiActive(): Boolean = prefs.getBoolean(KEY_WIFI_ACTIVE, true)
    fun saveWifiActive(active: Boolean) {
        prefs.edit().putBoolean(KEY_WIFI_ACTIVE, active).apply()
        syncToSystemFile()
    }

    fun loadBluetoothActive(): Boolean = prefs.getBoolean(KEY_BT_ACTIVE, true)
    fun saveBluetoothActive(active: Boolean) {
        prefs.edit().putBoolean(KEY_BT_ACTIVE, active).apply()
        syncToSystemFile()
    }

    fun loadFlashlightActive(): Boolean = prefs.getBoolean(KEY_FLASHLIGHT_ACTIVE, false)
    fun saveFlashlightActive(active: Boolean) {
        prefs.edit().putBoolean(KEY_FLASHLIGHT_ACTIVE, active).apply()
        syncToSystemFile()
    }

    fun loadBrightness(): Float = prefs.getFloat(KEY_BRIGHTNESS, 0.85f)
    fun saveBrightness(brightness: Float) {
        prefs.edit().putFloat(KEY_BRIGHTNESS, brightness).apply()
        syncToSystemFile()
    }

    // --- Photo Watermark ---
    fun loadWatermarkEnabled(): Boolean = prefs.getBoolean(KEY_WATERMARK, true)
    fun saveWatermarkEnabled(enabled: Boolean) {
        prefs.edit().putBoolean(KEY_WATERMARK, enabled).apply()
        syncToSystemFile()
    }

    fun loadLastPhotoPath(): String? = prefs.getString(KEY_LAST_PHOTO_PATH, null)
    fun saveLastPhotoPath(path: String) {
        prefs.edit().putString(KEY_LAST_PHOTO_PATH, path).apply()
        syncToSystemFile()
    }

    // --- Boot Count ---
    fun getBootCount(): Int = prefs.getInt(KEY_BOOT_COUNT, 1)
    private fun incrementBootCount() {
        val current = prefs.getInt(KEY_BOOT_COUNT, 0)
        prefs.edit().putInt(KEY_BOOT_COUNT, current + 1).apply()
    }

    // --- Mirror persistent configuration to /root/system/os_config.json ---
    fun syncToSystemFile() {
        try {
            val sysDir = File(rootDir, "system")
            if (!sysDir.exists()) sysDir.mkdirs()

            val currentVer = prefs.getString(KEY_CURRENT_VERSION, "Osos V2.1 (Build OS-2100)")
            val configFile = File(sysDir, "os_config.json")
            val jsonContent = """
            {
              "system": {
                "os": "$currentVer",
                "kernel": "Osos Native MicroKernel v6.2",
                "subsystem": "Drift 1.0 Engine",
                "developer": "ososgroup",
                "drift1_active": ${loadDrift1Enabled()},
                "boot_count": ${getBootCount()},
                "enhanced_protection": true,
                "creator_feature_active": true
              },
              "kernel": {
                "turbo_boost": ${loadKernelTurboMode()},
                "target_frequency": "${if (loadKernelTurboMode()) "4.20 GHz" else "2.80 GHz"}"
              },
              "video_call": {
                "virtual_background": "${prefs.getString(KEY_VIRTUAL_BG, "STUDIO_BLUR")}",
                "beauty_filter": ${prefs.getBoolean(KEY_BEAUTY_ENABLED, true)},
                "beauty_strength": ${prefs.getFloat(KEY_BEAUTY_STRENGTH, 0.65f)},
                "lighting_boost": ${prefs.getBoolean(KEY_LIGHTING_BOOST, true)},
                "noise_suppression": ${prefs.getBoolean(KEY_NOISE_SUPPRESSION, true)},
                "low_latency_codec": ${prefs.getBoolean(KEY_LOW_LATENCY, true)},
                "resolution": "${prefs.getString(KEY_VIDEO_RES, "1080p Crystal (60fps)")}"
              },
              "quick_settings": {
                "wifi": ${loadWifiActive()},
                "bluetooth": ${loadBluetoothActive()},
                "flashlight": ${loadFlashlightActive()},
                "brightness": ${loadBrightness()}
              },
              "updates": {
                "last_checked": "${prefs.getString(KEY_LAST_CHECKED, "Днес, 14:20")}",
                "auto_update_wifi": ${prefs.getBoolean(KEY_AUTO_UPDATE_WIFI, true)},
                "ota_installed": ${prefs.getBoolean(KEY_V23_BETA_INSTALLED, false)}
              }
            }
            """.trimIndent()

            configFile.writeText(jsonContent)
        } catch (e: Exception) {
            e.printStackTrace()
        }
    }
}
