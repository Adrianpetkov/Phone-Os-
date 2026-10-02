package com.example.model

enum class OsPowerState {
    BOOTING,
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
    val version: String = "Osos 1.1.0 Phoenix Shield (Build OS-9988)",
    val sizeMb: Int = 184,
    val releaseDate: String = "02.10.2026",
    val title: String = "Подобрена нова защита и Студио за създаване",
    val isBeta: Boolean = false,
    val changelog: List<String> = listOf(
        "🛡️ Нова защита: Устройството е подобрено с нова хардуерна защита Osos Shield v2.0 с изолиране на системните процеси и криптиране.",
        "🎨 Функция за създаване: Добавена е нова функция от настройките за създаване на системни профили, скриптове и персонализирани водни знаци.",
        "⚡ Оптимизация на ядрото: 15% по-бърз директен достъп до OsFS файловата система и нулев лаг."
    )
)

data class LockScreenSettings(
    val isEnabled: Boolean = true,
    val clockStyle: String = "Неон Кибер", // "Неон Кибер", "Минимален", "Класически Osos"
    val showWeather: Boolean = true,
    val weatherTemp: String = "21°C",
    val weatherDesc: String = "Слънчево • София",
    val customMessage: String = "Osos Phone Ultra • Shield v2.0 Активен",
    val showShortcuts: Boolean = true
)

data class UpdateState(
    val isChecking: Boolean = false,
    val checkStep: String = "",
    val lastChecked: String = "Днес, 14:20",
    val availableUpdate: SystemUpdatePackage? = null,
    val isDownloading: Boolean = false,
    val downloadProgress: Float = 0f,
    val downloadRemainingSeconds: Int = 600,
    val isDownloadedPendingInstall: Boolean = false,
    val installProgress: Float = 0f,
    val installRemainingSeconds: Int = 600,
    val installStatusText: String = "",
    val isInstalled: Boolean = false,
    val statusMessage: String = "",
    val currentVersion: String = "Osos 1.0.4 Phoenix (Build OS-9942)",
    val securityPatch: String = "Osos Shield 2026-10 (Стандартна)",
    val autoUpdateWifi: Boolean = true,
    val hasCreatorFeature: Boolean = false,
    val isBetaEnrolled: Boolean = false,
    val isBetaInstalled: Boolean = false,
    val hasLockScreenFeature: Boolean = false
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
    val turboMode: Boolean = true
)
