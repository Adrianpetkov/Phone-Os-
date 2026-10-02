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
    }

    init {
        incrementBootCount()
        syncToSystemFile()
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
        val isInstalled = prefs.getBoolean(KEY_UPDATE_INSTALLED, false)
        val version = prefs.getString(
            KEY_CURRENT_VERSION,
            if (isInstalled) "Osos 1.1.0 Phoenix Shield (Build OS-9988)" else "Osos 1.0.4 Phoenix (Build OS-9942)"
        ) ?: "Osos 1.0.4 Phoenix (Build OS-9942)"

        val securityPatch = prefs.getString(
            KEY_SECURITY_PATCH,
            if (isInstalled) "Osos Shield v2.0 (Подобрена хардуерна защита)" else "Osos Shield 2026-10 (Стандартна)"
        ) ?: "Osos Shield 2026-10 (Стандартна)"

        val creatorUnlocked = prefs.getBoolean(KEY_CREATOR_UNLOCKED, isInstalled)
        val pending = prefs.getBoolean(KEY_UPDATE_DOWNLOADED_PENDING, false)
        val isBetaEnrolled = prefs.getBoolean(KEY_BETA_ENROLLED, false)
        val isBetaInstalled = prefs.getBoolean(KEY_BETA_INSTALLED, false)

        val activeVersion = if (isBetaInstalled) {
            "Osos 1.2.0-BETA Nova Horizon (Build OS-BETA-772)"
        } else if (isInstalled) {
            "Osos 1.1.0 Phoenix Shield (Build OS-9988)"
        } else {
            "Osos 1.0.4 Phoenix (Build OS-9942)"
        }

        return UpdateState(
            lastChecked = prefs.getString(KEY_LAST_CHECKED, "Днес, 14:20") ?: "Днес, 14:20",
            autoUpdateWifi = prefs.getBoolean(KEY_AUTO_UPDATE_WIFI, true),
            isInstalled = isInstalled,
            isDownloadedPendingInstall = pending,
            currentVersion = prefs.getString(KEY_CURRENT_VERSION, activeVersion) ?: activeVersion,
            securityPatch = securityPatch,
            hasCreatorFeature = creatorUnlocked,
            isBetaEnrolled = isBetaEnrolled,
            isBetaInstalled = isBetaInstalled,
            hasLockScreenFeature = isBetaInstalled,
            statusMessage = if (isBetaInstalled)
                "Системата работи с Osos 1.2.0-BETA Nova Horizon! Новият начален екран с часовник и време са активни."
            else if (isInstalled)
                "Системата е напълно актуална с Osos 1.1.0 Phoenix Shield. Новата защита и функция за създаване са активни."
            else if (pending)
                "Актуализацията е изтеглена! Рестартирайте устройството, за да се инсталира на началния екран."
            else
                "Системата работи нормално. Проверете за налични OTA актуализации от ososgroup."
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
            .putString(KEY_CURRENT_VERSION, state.currentVersion)
            .putString(KEY_SECURITY_PATCH, state.securityPatch)
            .putBoolean(KEY_CREATOR_UNLOCKED, state.hasCreatorFeature)
            .apply()

        syncToSystemFile()
    }

    // --- Lock Screen Settings Persistence ---
    fun loadLockScreenSettings(): com.example.model.LockScreenSettings {
        return com.example.model.LockScreenSettings(
            isEnabled = prefs.getBoolean(KEY_LOCKSCREEN_ENABLED, true),
            clockStyle = prefs.getString(KEY_LOCKSCREEN_CLOCK_STYLE, "Неон Кибер") ?: "Неон Кибер",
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

            val isUpdated = prefs.getBoolean(KEY_UPDATE_INSTALLED, false)
            val configFile = File(sysDir, "os_config.json")
            val jsonContent = """
            {
              "system": {
                "os": "${if (isUpdated) "Osos 1.1.0 Phoenix Shield" else "Osos 1.0.4 Phoenix"}",
                "kernel": "Osos Native MicroKernel v6.1",
                "developer": "ososgroup",
                "android_runtime": false,
                "boot_count": ${getBootCount()},
                "enhanced_protection": $isUpdated,
                "creator_feature_active": ${prefs.getBoolean(KEY_CREATOR_UNLOCKED, isUpdated)}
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
                "ota_installed": $isUpdated
              }
            }
            """.trimIndent()

            configFile.writeText(jsonContent)
        } catch (e: Exception) {
            e.printStackTrace()
        }
    }
}
