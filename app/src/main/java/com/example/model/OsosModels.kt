package com.example.model

enum class OsPowerState {
    BOOTING,
    FACTORY_SETUP,
    INSTALLING_UPDATE,
    LOCK_SCREEN,
    DESKTOP,
    OFF
}

enum class OsAppId(val title: String, val badge: String = "") {
    FILES("Файлове"),
    CAMERA("Камера"),
    IMAGE_EDITOR("Редактор"),
    VIDEO_CALL("Видео разговори"),
    SETTINGS("Настройки"),
    TERMINAL("Osos Shell"),
    NOTES("Бележки"),
    GALLERY("Галерия")
}

data class InstalledAppInfo(
    val packageName: String,
    val label: String,
    val iconBitmap: android.graphics.Bitmap? = null
)

data class OsFile(
    val name: String,
    val path: String,
    val isDirectory: Boolean,
    val sizeBytes: Long = 0,
    val lastModified: Long = System.currentTimeMillis(),
    val isImage: Boolean = false,
    val extension: String = "",
    val contentPreview: String = ""
)

enum class FilterPreset(val displayName: String) {
    NORMAL("Оригинал"),
    CYBER_PUNK("Cyberpunk"),
    AMOLED_VIVID("AMOLED Vivid"),
    MONOCHROME("Черно-бяло"),
    MATRIX_GREEN("Matrix Neo"),
    WARM_SUNSET("Залез")
}

data class PhotoEditState(
    val imagePath: String = "",
    val brightness: Float = 0f,
    val contrast: Float = 1.0f,
    val saturation: Float = 1.0f,
    val filterPreset: FilterPreset = FilterPreset.NORMAL,
    val rotationDegrees: Int = 0,
    val showWatermark: Boolean = true,
    val watermarkText: String = "Shot on Osos Phone Ultra • By: ososgroup"
)

enum class VirtualBackground(val label: String) {
    NONE("Без ефект"),
    STUDIO_BLUR("Студио замъгляване"),
    CYBER_OFFICE("Кибер офис"),
    NEON_SPACE("Osos Neon Space"),
    PITCH_BLACK("AMOLED Черно")
}

data class VideoCallSettings(
    val virtualBackground: VirtualBackground = VirtualBackground.STUDIO_BLUR,
    val beautyFilterEnabled: Boolean = true,
    val beautyStrength: Float = 0.65f,
    val lightingBoost: Boolean = true,
    val noiseSuppressionEnabled: Boolean = true,
    val lowLatencyCodec: Boolean = true,
    val resolution: String = "1080p Crystal (60fps)",
    val isCallActive: Boolean = false
)

data class SystemUpdatePackage(
    val version: String = "Osos V2.3 Liquid Origin Beta (Build OS-2300)",
    val sizeMb: Int = 680,
    val releaseDate: String = "09.12.2026",
    val title: String = "Osos V2.3 — Най-големият Liquid Glass ъпдейт • Drift 1 & Нов Control Center",
    val isBeta: Boolean = true,
    val changelog: List<String> = listOf(
        "💧 Liquid Glass UI навсякъде: Изцяло обновен кристален дизайн с прозрачни стъклени бутони, светлинни отблясъци и бенто уиджети.",
        "🎛️ Нов Control Center с повече персонализация: Bento стъклени блокове, двойни плъзгачи, избор на тема и прозрачност.",
        "☝️ Задържане и разместване на иконите с пръст: Пренареждай всички квадратни икони директно по екрана с лесно задържане и плъзгане.",
        "🟦 Модерни квадратни икони & Нов работен плот: Инструменти 3x3, Стъпки графика, Плеър и стъклен Search бар.",
        "⚡ Подобрен локален Агент (Multi-App): Вече можеш да отваряш няколко приложения наведнъж ('отвори камера и настройки').",
        "🚀 Drift 1 Subsystem: Изцяло ново ядро за приложения и плавност, заместващо остарелите слоеве + още функции в следващите поправки!"
    )
)

data class LockScreenSettings(
    val isEnabled: Boolean = true,
    val clockStyle: String = "iOS Стил (12:38)", // "iOS Стил (12:38)", "Origin Дълбочина", "Неон Кибер", "Класически Osos"
    val showWeather: Boolean = true,
    val weatherTemp: String = com.example.util.OsosTimeUtils.COMMON_WEATHER_TEMP,
    val weatherDesc: String = "Слънчево • ${com.example.util.OsosTimeUtils.COMMON_WEATHER_TEMP}",
    val customMessage: String = "Osos Phone Ultra • Drift 1 & Shield v2.0",
    val showShortcuts: Boolean = true
)

data class DesktopWidgetSettings(
    val showWeatherWidget: Boolean = true,
    val showClockWidget: Boolean = true,
    val clockStyle: String = "iOS Стил (12:38)",
    val showBatteryWidget: Boolean = true,
    val showDateWidget: Boolean = true,
    val showToolsFolderWidget: Boolean = true,
    val showStepsWidget: Boolean = true,
    val showMusicWidget: Boolean = true,
    val wallpaperTheme: String = "Liquid Amber", // "Liquid Amber", "Origin Aurora", "Cyber Glass", "Classic Osos"
    val weatherCity: String = "София",
    val weatherTemp: String = "24°C",
    val weatherCondition: String = "Слънчево",
    val enableOneFingerJiggle: Boolean = false
)

data class ControlCenterSettings(
    val glassTheme: String = "Liquid Amber", // "Liquid Amber", "Crystal Frost", "Cyber Cyan", "Violet Origin"
    val glassOpacity: Float = 0.78f,
    val showMediaPlayer: Boolean = true,
    val showDriftTelemetry: Boolean = true,
    val tileShape: String = "SQUARE" // "SQUARE" (квадратни)
)

data class QuickTileConfig(
    val id: String,
    val label: String,
    val isEnabled: Boolean = true
)

data class UpdateState(
    val isChecking: Boolean = false,
    val checkStep: String = "",
    val lastChecked: String = "Днес, 18:19",
    val availableUpdate: SystemUpdatePackage? = null,
    val isDownloading: Boolean = false,
    val downloadProgress: Float = 0f,
    val downloadRemainingSeconds: Int = 600,
    val isDownloadedPendingInstall: Boolean = false,
    val installProgress: Float = 0f,
    val installRemainingSeconds: Int = 600,
    val installStatusText: String = "",
    val isInstalled: Boolean = true,
    val statusMessage: String = "",
    val currentVersion: String = "Osos V2.1 (Build OS-2100)",
    val securityPatch: String = "Osos Shield v2.0 • Drift 1 Ready",
    val autoUpdateWifi: Boolean = true,
    val hasCreatorFeature: Boolean = true,
    val isBetaEnrolled: Boolean = true,
    val isBetaInstalled: Boolean = true,
    val isPatch1Installed: Boolean = true,
    val isPatch2Installed: Boolean = true,
    val isPatch3Installed: Boolean = true,
    val isV21BetaInstalled: Boolean = true,
    val isV211Installed: Boolean = false,
    val isV23BetaInstalled: Boolean = false,
    val isV23Patch1Installed: Boolean = false,
    val isV23Patch2Installed: Boolean = false,
    val isV23Patch3Installed: Boolean = false,
    val isV23Patch4Installed: Boolean = false,
    val hasLockScreenFeature: Boolean = true
) {
    val hasAvailableUpdate: Boolean
        get() = availableUpdate != null
}

data class RealMediaState(
    val isExternalActive: Boolean = false,
    val isExternalPlaying: Boolean = false,
    val isAudioActiveWithoutAccess: Boolean = false,
    val hasMediaAccessPermission: Boolean = false,
    val externalTitle: String = "",
    val externalArtist: String = "",
    val externalAppName: String = "",
    val externalProgress: Float = 0f,
    val externalElapsedText: String = "LIVE"
)

data class StepsState(
    val stepsToday: Int = 0,
    val dailyGoal: Int = 8000,
    val hasHardwareSensor: Boolean = false,
    val isLiveTracking: Boolean = false,
    val sensorTypeLabel: String = "Инициализиране...",
    val sensorStatus: String = "Готов за измерване",
    val weeklyHistory: List<Int> = listOf(0, 0, 0, 0, 0, 0, 0)
)

data class RealHardwareMemoryInfo(
    val totalRamMb: Long = 0,
    val availRamMb: Long = 0,
    val usedRamMb: Long = 0,
    val ramUsagePercent: Int = 0,
    val isLowMemory: Boolean = false,
    val totalRomMb: Long = 0,
    val freeRomMb: Long = 0,
    val usedRomMb: Long = 0,
    val romUsagePercent: Int = 0,
    val appCacheMb: Double = 0.0,
    val osfsCacheMb: Double = 0.0,
    val lastCleanTime: String = "Не е почиствано",
    val lastCleanedMb: Double = 0.0
)

data class CleanExecutionResult(
    val freedRamMb: Long = 0,
    val freedRomMb: Double = 0.0,
    val totalFreedMb: Double = 0.0,
    val deletedFilesCount: Int = 0,
    val cleanedPaths: List<String> = emptyList(),
    val timestamp: String = ""
)

data class CreatorItem(
    val id: String,
    val title: String,
    val category: String,
    val content: String,
    val timestamp: Long = System.currentTimeMillis()
)

data class KernelStats(
    val cpuFrequency: String = "4.20 GHz",
    val cpuLoadPercent: Int = 14,
    val ramUsedMb: Int = 3420,
    val ramTotalMb: Int = 16384,
    val microKernelLatencyMs: Float = 0.012f,
    val directStorageSpeedMbps: Int = 7240,
    val ososGroupSignature: String = "ososgroup-native-core-v6.1",
    val turboMode: Boolean = true,
    val drift1Version: String = "Drift 1.0 Engine",
    val drift1Enabled: Boolean = true
)
