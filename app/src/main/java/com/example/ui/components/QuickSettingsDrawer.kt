package com.example.ui.components

import androidx.compose.animation.AnimatedVisibility
import androidx.compose.animation.fadeIn
import androidx.compose.animation.fadeOut
import androidx.compose.foundation.background
import androidx.compose.foundation.border
import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.ExperimentalLayoutApi
import androidx.compose.foundation.layout.FlowRow
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.heightIn
import androidx.compose.foundation.layout.navigationBarsPadding
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.statusBarsPadding
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.foundation.verticalScroll
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.AirplanemodeActive
import androidx.compose.material.icons.filled.BatteryChargingFull
import androidx.compose.material.icons.filled.BatteryFull
import androidx.compose.material.icons.filled.BatterySaver
import androidx.compose.material.icons.filled.Bluetooth
import androidx.compose.material.icons.filled.Bolt
import androidx.compose.material.icons.filled.BrightnessMedium
import androidx.compose.material.icons.filled.CameraAlt
import androidx.compose.material.icons.filled.Check
import androidx.compose.material.icons.filled.DarkMode
import androidx.compose.material.icons.filled.DoNotDisturb
import androidx.compose.material.icons.filled.FlashlightOn
import androidx.compose.material.icons.filled.Lock
import androidx.compose.material.icons.filled.Memory
import androidx.compose.material.icons.filled.MusicNote
import androidx.compose.material.icons.filled.NetworkWifi
import androidx.compose.material.icons.filled.Palette
import androidx.compose.material.icons.filled.Pause
import androidx.compose.material.icons.filled.PlayArrow
import androidx.compose.material.icons.filled.PowerSettingsNew
import androidx.compose.material.icons.filled.Settings
import androidx.compose.material.icons.filled.SignalCellularAlt
import androidx.compose.material.icons.filled.SkipNext
import androidx.compose.material.icons.filled.SkipPrevious
import androidx.compose.material.icons.filled.Tune
import androidx.compose.material.icons.filled.VolumeOff
import androidx.compose.material.icons.filled.VolumeUp
import androidx.compose.material.icons.filled.WifiTethering
import androidx.compose.material3.Icon
import androidx.compose.material3.IconButton
import androidx.compose.material3.Slider
import androidx.compose.material3.SliderDefaults
import androidx.compose.material3.Switch
import androidx.compose.material3.SwitchDefaults
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.graphics.Brush
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.vector.ImageVector
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.text.font.FontFamily
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import com.example.model.ControlCenterSettings
import com.example.model.KernelStats
import com.example.model.RealMediaState
import com.example.ui.theme.LiquidAmberGold
import com.example.ui.theme.OsosCyan
import com.example.ui.theme.OsosEmerald
import com.example.ui.theme.getLiquidGlassPalette
import com.example.ui.theme.liquidGlassButton
import com.example.ui.theme.liquidGlassSurface

data class QuickTileDef(
    val id: String,
    val defaultLabel: String,
    val icon: ImageVector
)

val ALL_AVAILABLE_QUICK_TILES = listOf(
    QuickTileDef("WIFI", "Wi-Fi 7", Icons.Default.NetworkWifi),
    QuickTileDef("BT", "Bluetooth", Icons.Default.Bluetooth),
    QuickTileDef("TURBO", "Turbo 4.2GHz", Icons.Default.Bolt),
    QuickTileDef("DRIFT1", "Drift 1", Icons.Default.Memory),
    QuickTileDef("TORCH", "Фенер", Icons.Default.FlashlightOn),
    QuickTileDef("HOTSPOT", "Hotspot", Icons.Default.WifiTethering),
    QuickTileDef("AIRPLANE", "Самолетен", Icons.Default.AirplanemodeActive),
    QuickTileDef("DND", "Не безпокой", Icons.Default.DoNotDisturb),
    QuickTileDef("DARK_MODE", "Тъмен", Icons.Default.DarkMode),
    QuickTileDef("BATTERY_SAVER", "Пестене", Icons.Default.BatterySaver),
    QuickTileDef("CAMERA", "Камера", Icons.Default.CameraAlt),
    QuickTileDef("MUTE", "Звук", Icons.Default.VolumeUp),
    QuickTileDef("LOCK", "Заключи", Icons.Default.Lock)
)

private val CONTROL_TRACK_TITLES = listOf(
    "Smooth at Origin",
    "Weight of the World",
    "Liquid Horizon"
)

@OptIn(ExperimentalLayoutApi::class)
@Composable
fun QuickSettingsDrawer(
    isOpen: Boolean,
    kernelStats: KernelStats,
    controlCenterSettings: ControlCenterSettings = ControlCenterSettings(),
    wifiActive: Boolean,
    bluetoothActive: Boolean,
    flashlightActive: Boolean,
    flashlightMode: String = "NORMAL",
    brightness: Float,
    mediaVolume: Float = 0.7f,
    batteryLevel: Int = 100,
    isBatteryCharging: Boolean = false,
    isMusicPlaying: Boolean = false,
    currentTrackIndex: Int = 0,
    realMediaState: RealMediaState = RealMediaState(),
    activeTileIds: List<String> = listOf("WIFI", "BT", "TURBO", "TORCH", "HOTSPOT", "AIRPLANE", "DND", "BATTERY_SAVER"),
    onUpdateControlCenterSettings: (ControlCenterSettings) -> Unit = {},
    onUpdateActiveTileIds: (List<String>) -> Unit = {},
    onToggleWifi: () -> Unit,
    onToggleBluetooth: () -> Unit,
    onToggleFlashlight: () -> Unit,
    onSelectFlashlightMode: (String) -> Unit = {},
    onUpdateBrightness: (Float) -> Unit,
    onUpdateMediaVolume: (Float) -> Unit = {},
    onToggleTurbo: () -> Unit,
    onToggleDrift1: () -> Unit = {},
    onToggleMusicPlayPause: () -> Unit = {},
    onNextTrack: () -> Unit = {},
    onPrevTrack: () -> Unit = {},
    onOpenSettings: () -> Unit,
    onPowerClick: () -> Unit,
    onQuickLock: () -> Unit = {},
    onQuickCamera: () -> Unit = {},
    onClose: () -> Unit
) {
    if (!isOpen) return

    var isPersonalizing by remember { mutableStateOf(false) }
    var hotspotActive by remember { mutableStateOf(false) }
    var data5GActive by remember { mutableStateOf(true) }
    var airplaneActive by remember { mutableStateOf(false) }
    var dndActive by remember { mutableStateOf(false) }
    var darkModeActive by remember { mutableStateOf(true) }
    var batterySaverActive by remember { mutableStateOf(false) }
    var muteActive by remember { mutableStateOf(false) }

    val palette = remember(controlCenterSettings.glassTheme) {
        getLiquidGlassPalette(controlCenterSettings.glassTheme)
    }

    // Soft translucent glass veil over the live 34dp blurred desktop/app behind Control Center
    Box(
        modifier = Modifier
            .fillMaxSize()
            .background(Color(0xFF060B16).copy(alpha = 0.28f))
            .clickable { onClose() }
            .statusBarsPadding()
            .navigationBarsPadding()
            .padding(horizontal = 12.dp, vertical = 10.dp)
    ) {
        Box(
            modifier = Modifier
                .fillMaxWidth()
                .heightIn(max = 650.dp)
                .clickable(enabled = false) {}
                .liquidGlassSurface(
                    shape = RoundedCornerShape(30.dp),
                    opacity = controlCenterSettings.glassOpacity.coerceIn(0.32f, 0.78f),
                    palette = palette,
                    borderWidth = 1.3.dp
                )
                .padding(16.dp)
        ) {
            Column(
                modifier = Modifier
                    .fillMaxWidth()
                    .verticalScroll(rememberScrollState())
            ) {
            // Top Header Bar
            Row(
                modifier = Modifier.fillMaxWidth(),
                horizontalArrangement = Arrangement.SpaceBetween,
                verticalAlignment = Alignment.CenterVertically
            ) {
                Column {
                    Text(
                        text = "Control Center V2.3",
                        color = Color.White,
                        fontSize = 17.sp,
                        fontWeight = FontWeight.Bold
                    )
                    Text(
                        text = "Liquid Glass • ${controlCenterSettings.glassTheme} • Drift 1",
                        color = palette.primaryAccent,
                        fontSize = 10.sp,
                        fontFamily = FontFamily.Monospace
                    )
                }

                Row(
                    verticalAlignment = Alignment.CenterVertically,
                    horizontalArrangement = Arrangement.spacedBy(6.dp)
                ) {
                    IconButton(
                        onClick = { isPersonalizing = !isPersonalizing },
                        modifier = Modifier
                            .size(36.dp)
                            .liquidGlassButton(
                                isSelected = isPersonalizing,
                                accent = palette.primaryAccent,
                                shape = RoundedCornerShape(12.dp)
                            )
                            .testTag("control_center_personalize_btn")
                    ) {
                        Icon(
                            imageVector = Icons.Default.Palette,
                            contentDescription = "Персонализация на Control Center",
                            tint = if (isPersonalizing) Color.Black else Color.White,
                            modifier = Modifier.size(18.dp)
                        )
                    }

                    IconButton(
                        onClick = onOpenSettings,
                        modifier = Modifier
                            .size(36.dp)
                            .liquidGlassButton(shape = RoundedCornerShape(12.dp))
                    ) {
                        Icon(
                            imageVector = Icons.Default.Settings,
                            contentDescription = "Настройки",
                            tint = Color.White,
                            modifier = Modifier.size(18.dp)
                        )
                    }

                    IconButton(
                        onClick = onPowerClick,
                        modifier = Modifier
                            .size(36.dp)
                            .liquidGlassButton(shape = RoundedCornerShape(12.dp))
                    ) {
                        Icon(
                            imageVector = Icons.Default.PowerSettingsNew,
                            contentDescription = "Захранване",
                            tint = Color(0xFFFF6B6B),
                            modifier = Modifier.size(18.dp)
                        )
                    }
                }
            }

            Spacer(modifier = Modifier.height(10.dp))

            // Expandable V2.3 Personalization Panel
            AnimatedVisibility(
                visible = isPersonalizing,
                enter = fadeIn(),
                exit = fadeOut()
            ) {
                Box(
                    modifier = Modifier
                        .fillMaxWidth()
                        .padding(bottom = 12.dp)
                        .liquidGlassSurface(
                            shape = RoundedCornerShape(20.dp),
                            opacity = 0.72f,
                            palette = palette,
                            borderWidth = 1.dp
                        )
                        .padding(14.dp)
                ) {
                    Column(modifier = Modifier.fillMaxWidth()) {
                        Row(
                            modifier = Modifier.fillMaxWidth(),
                            horizontalArrangement = Arrangement.SpaceBetween,
                            verticalAlignment = Alignment.CenterVertically
                        ) {
                            Row(verticalAlignment = Alignment.CenterVertically) {
                                Icon(
                                    imageVector = Icons.Default.Tune,
                                    contentDescription = null,
                                    tint = palette.primaryAccent,
                                    modifier = Modifier.size(16.dp)
                                )
                                Spacer(modifier = Modifier.width(6.dp))
                                Text(
                                    text = "Персонализация на Control Center",
                                    color = Color.White,
                                    fontSize = 13.sp,
                                    fontWeight = FontWeight.Bold
                                )
                            }
                            Text(
                                text = "Готово",
                                color = palette.primaryAccent,
                                fontSize = 12.sp,
                                fontWeight = FontWeight.Bold,
                                modifier = Modifier
                                    .clickable { isPersonalizing = false }
                                    .padding(4.dp)
                            )
                        }

                        Spacer(modifier = Modifier.height(10.dp))

                        // Glass Theme Chips
                        Text(
                            text = "Стъклено излъчване (Liquid Theme):",
                            color = Color(0xFFCBD5E1),
                            fontSize = 11.sp,
                            fontWeight = FontWeight.SemiBold
                        )
                        Spacer(modifier = Modifier.height(6.dp))
                        FlowRow(
                            horizontalArrangement = Arrangement.spacedBy(6.dp),
                            verticalArrangement = Arrangement.spacedBy(6.dp)
                        ) {
                            listOf("Liquid Amber", "Crystal Frost", "Cyber Cyan", "Violet Origin").forEach { theme ->
                                val active = controlCenterSettings.glassTheme == theme
                                Box(
                                    modifier = Modifier
                                        .liquidGlassButton(
                                            isSelected = active,
                                            accent = getLiquidGlassPalette(theme).primaryAccent,
                                            shape = RoundedCornerShape(10.dp)
                                        )
                                        .clickable {
                                            onUpdateControlCenterSettings(controlCenterSettings.copy(glassTheme = theme))
                                        }
                                        .padding(horizontal = 10.dp, vertical = 6.dp)
                                ) {
                                    Text(
                                        text = theme,
                                        color = if (active) Color.Black else Color.White,
                                        fontSize = 11.sp,
                                        fontWeight = FontWeight.Bold
                                    )
                                }
                            }
                        }

                        Spacer(modifier = Modifier.height(10.dp))

                        // Glass Opacity Slider
                        Row(
                            modifier = Modifier.fillMaxWidth(),
                            horizontalArrangement = Arrangement.SpaceBetween,
                            verticalAlignment = Alignment.CenterVertically
                        ) {
                            Text(
                                text = "Прозрачност на стъклото:",
                                color = Color(0xFFCBD5E1),
                                fontSize = 11.sp
                            )
                            Text(
                                text = "${(controlCenterSettings.glassOpacity * 100).toInt()}%",
                                color = palette.primaryAccent,
                                fontSize = 11.sp,
                                fontFamily = FontFamily.Monospace,
                                fontWeight = FontWeight.Bold
                            )
                        }
                        Slider(
                            value = controlCenterSettings.glassOpacity,
                            onValueChange = {
                                onUpdateControlCenterSettings(controlCenterSettings.copy(glassOpacity = it))
                            },
                            valueRange = 0.35f..0.90f,
                            colors = SliderDefaults.colors(
                                thumbColor = palette.primaryAccent,
                                activeTrackColor = palette.primaryAccent,
                                inactiveTrackColor = Color.White.copy(alpha = 0.2f)
                            )
                        )

                        // Bento Module Switches
                        Row(
                            modifier = Modifier.fillMaxWidth(),
                            horizontalArrangement = Arrangement.SpaceBetween,
                            verticalAlignment = Alignment.CenterVertically
                        ) {
                            Text("Показвай Музикален блок", color = Color.White, fontSize = 11.sp)
                            Switch(
                                checked = controlCenterSettings.showMediaPlayer,
                                onCheckedChange = {
                                    onUpdateControlCenterSettings(controlCenterSettings.copy(showMediaPlayer = it))
                                },
                                colors = SwitchDefaults.colors(checkedThumbColor = Color.Black, checkedTrackColor = palette.primaryAccent)
                            )
                        }
                        Row(
                            modifier = Modifier.fillMaxWidth(),
                            horizontalArrangement = Arrangement.SpaceBetween,
                            verticalAlignment = Alignment.CenterVertically
                        ) {
                            Text("Показвай Drift 1 телеметрия", color = Color.White, fontSize = 11.sp)
                            Switch(
                                checked = controlCenterSettings.showDriftTelemetry,
                                onCheckedChange = {
                                    onUpdateControlCenterSettings(controlCenterSettings.copy(showDriftTelemetry = it))
                                },
                                colors = SwitchDefaults.colors(checkedThumbColor = Color.Black, checkedTrackColor = palette.primaryAccent)
                            )
                        }

                        Spacer(modifier = Modifier.height(6.dp))
                        Text(
                            text = "Активни бутони в мрежата:",
                            color = Color(0xFFCBD5E1),
                            fontSize = 11.sp,
                            fontWeight = FontWeight.SemiBold
                        )
                        Spacer(modifier = Modifier.height(6.dp))
                        FlowRow(
                            modifier = Modifier.fillMaxWidth(),
                            horizontalArrangement = Arrangement.spacedBy(6.dp),
                            verticalArrangement = Arrangement.spacedBy(6.dp)
                        ) {
                            ALL_AVAILABLE_QUICK_TILES.forEach { tileDef ->
                                val isEnabled = activeTileIds.contains(tileDef.id)
                                Row(
                                    verticalAlignment = Alignment.CenterVertically,
                                    modifier = Modifier
                                        .liquidGlassButton(
                                            isSelected = isEnabled,
                                            accent = palette.primaryAccent,
                                            shape = RoundedCornerShape(10.dp)
                                        )
                                        .clickable {
                                            val newList = if (isEnabled) {
                                                if (activeTileIds.size > 2) activeTileIds - tileDef.id else activeTileIds
                                            } else {
                                                activeTileIds + tileDef.id
                                            }
                                            onUpdateActiveTileIds(newList)
                                        }
                                        .padding(horizontal = 8.dp, vertical = 5.dp)
                                ) {
                                    Icon(
                                        imageVector = tileDef.icon,
                                        contentDescription = null,
                                        tint = if (isEnabled) Color.Black else Color.White.copy(alpha = 0.8f),
                                        modifier = Modifier.size(13.dp)
                                    )
                                    Spacer(modifier = Modifier.width(4.dp))
                                    Text(
                                        text = tileDef.defaultLabel,
                                        color = if (isEnabled) Color.Black else Color.White,
                                        fontSize = 10.sp,
                                        fontWeight = if (isEnabled) FontWeight.Bold else FontWeight.Normal
                                    )
                                    if (isEnabled) {
                                        Spacer(modifier = Modifier.width(3.dp))
                                        Icon(Icons.Default.Check, contentDescription = null, tint = Color.Black, modifier = Modifier.size(11.dp))
                                    }
                                }
                            }
                        }
                    }
                }
            }

            // Bento Top Row: 2x2 Connectivity Glass Block + Media / Battery Glass Block
            Row(
                modifier = Modifier.fillMaxWidth(),
                horizontalArrangement = Arrangement.spacedBy(10.dp)
            ) {
                // Left Bento: 2x2 Connectivity
                Box(
                    modifier = Modifier
                        .weight(1f)
                        .height(124.dp)
                        .liquidGlassSurface(
                            shape = RoundedCornerShape(22.dp),
                            opacity = 0.42f,
                            palette = palette
                        )
                        .padding(10.dp)
                ) {
                    Column(
                        modifier = Modifier.fillMaxWidth(),
                        verticalArrangement = Arrangement.spacedBy(8.dp)
                    ) {
                        Row(
                            modifier = Modifier.fillMaxWidth(),
                            horizontalArrangement = Arrangement.spacedBy(8.dp)
                        ) {
                            BentoSquareTile(
                                icon = Icons.Default.NetworkWifi,
                                label = "Wi-Fi",
                                isActive = wifiActive,
                                accent = OsosCyan,
                                modifier = Modifier.weight(1f),
                                onClick = onToggleWifi
                            )
                            BentoSquareTile(
                                icon = Icons.Default.Bluetooth,
                                label = "BT",
                                isActive = bluetoothActive,
                                accent = Color(0xFF60A5FA),
                                modifier = Modifier.weight(1f),
                                onClick = onToggleBluetooth
                            )
                        }
                        Row(
                            modifier = Modifier.fillMaxWidth(),
                            horizontalArrangement = Arrangement.spacedBy(8.dp)
                        ) {
                            BentoSquareTile(
                                icon = Icons.Default.SignalCellularAlt,
                                label = "5G",
                                isActive = data5GActive,
                                accent = OsosEmerald,
                                modifier = Modifier.weight(1f),
                                onClick = { data5GActive = !data5GActive }
                            )
                            BentoSquareTile(
                                icon = Icons.Default.WifiTethering,
                                label = "Hotspot",
                                isActive = hotspotActive,
                                accent = LiquidAmberGold,
                                modifier = Modifier.weight(1f),
                                onClick = { hotspotActive = !hotspotActive }
                            )
                        }
                    }
                }

                // Right Bento: Media Player Card or Power & Focus Status
                Box(
                    modifier = Modifier
                        .weight(1f)
                        .height(124.dp)
                        .liquidGlassSurface(
                            shape = RoundedCornerShape(22.dp),
                            opacity = 0.42f,
                            palette = palette
                        )
                        .padding(12.dp)
                ) {
                    if (controlCenterSettings.showMediaPlayer) {
                        val activePlaying = if (realMediaState.isExternalActive) realMediaState.isExternalPlaying else isMusicPlaying
                        val ccTrackTitle = if (realMediaState.isExternalActive) {
                            realMediaState.externalTitle
                        } else {
                            CONTROL_TRACK_TITLES[currentTrackIndex.coerceIn(0, CONTROL_TRACK_TITLES.lastIndex)]
                        }
                        val ccTrackSub = when {
                            realMediaState.isExternalActive ->
                                "${if (activePlaying) "▶" else "❚❚"} ${realMediaState.externalAppName}"
                            activePlaying -> "Възпроизвеждане"
                            else -> "Пауза • Osos Audio"
                        }
                        Column(
                            modifier = Modifier.fillMaxWidth(),
                            verticalArrangement = Arrangement.SpaceBetween
                        ) {
                            Row(verticalAlignment = Alignment.CenterVertically) {
                                Box(
                                    modifier = Modifier
                                        .size(28.dp)
                                        .clip(RoundedCornerShape(8.dp))
                                        .background(
                                            if (realMediaState.isExternalActive) {
                                                Brush.linearGradient(listOf(OsosEmerald, OsosCyan))
                                            } else {
                                                Brush.linearGradient(listOf(palette.primaryAccent, Color(0xFFEC4899)))
                                            }
                                        ),
                                    contentAlignment = Alignment.Center
                                ) {
                                    Icon(Icons.Default.MusicNote, contentDescription = null, tint = Color.White, modifier = Modifier.size(16.dp))
                                }
                                Spacer(modifier = Modifier.width(8.dp))
                                Column {
                                    Text(
                                        text = ccTrackTitle,
                                        color = Color.White,
                                        fontSize = 11.sp,
                                        fontWeight = FontWeight.Bold,
                                        maxLines = 1,
                                        overflow = TextOverflow.Ellipsis
                                    )
                                    Text(
                                        text = ccTrackSub,
                                        color = if (realMediaState.isExternalActive) OsosEmerald else Color.White.copy(alpha = 0.65f),
                                        fontSize = 9.sp,
                                        maxLines = 1,
                                        overflow = TextOverflow.Ellipsis
                                    )
                                }
                            }

                            Spacer(modifier = Modifier.height(14.dp))

                            Row(
                                modifier = Modifier.fillMaxWidth(),
                                horizontalArrangement = Arrangement.SpaceBetween,
                                verticalAlignment = Alignment.CenterVertically
                            ) {
                                IconButton(
                                    onClick = onPrevTrack,
                                    modifier = Modifier
                                        .size(34.dp)
                                        .liquidGlassButton(shape = RoundedCornerShape(10.dp))
                                ) {
                                    Icon(Icons.Default.SkipPrevious, contentDescription = "Предишна", tint = Color.White, modifier = Modifier.size(18.dp))
                                }
                                IconButton(
                                    onClick = onToggleMusicPlayPause,
                                    modifier = Modifier
                                        .size(38.dp)
                                        .liquidGlassButton(isSelected = true, accent = Color.White, shape = RoundedCornerShape(12.dp))
                                ) {
                                    Icon(
                                        imageVector = if (activePlaying) Icons.Default.Pause else Icons.Default.PlayArrow,
                                        contentDescription = "Пусни/Пауза",
                                        tint = Color.Black,
                                        modifier = Modifier.size(20.dp)
                                    )
                                }
                                IconButton(
                                    onClick = onNextTrack,
                                    modifier = Modifier
                                        .size(34.dp)
                                        .liquidGlassButton(shape = RoundedCornerShape(10.dp))
                                ) {
                                    Icon(Icons.Default.SkipNext, contentDescription = "Следваща", tint = Color.White, modifier = Modifier.size(18.dp))
                                }
                            }
                        }
                    } else {
                        Column(
                            modifier = Modifier.fillMaxWidth(),
                            verticalArrangement = Arrangement.SpaceBetween
                        ) {
                            Row(verticalAlignment = Alignment.CenterVertically) {
                                Icon(
                                    imageVector = if (isBatteryCharging) Icons.Default.BatteryChargingFull else Icons.Default.BatteryFull,
                                    contentDescription = null,
                                    tint = OsosEmerald,
                                    modifier = Modifier.size(20.dp)
                                )
                                Spacer(modifier = Modifier.width(6.dp))
                                Text(
                                    text = "$batteryLevel%",
                                    color = Color.White,
                                    fontSize = 20.sp,
                                    fontWeight = FontWeight.Bold
                                )
                            }
                            Spacer(modifier = Modifier.height(12.dp))
                            Text(
                                text = if (isBatteryCharging) "Бързо зареждане" else "На батерия",
                                color = OsosEmerald,
                                fontSize = 11.sp,
                                fontWeight = FontWeight.SemiBold
                            )
                            Text(
                                text = com.example.util.OsosTimeUtils.getDeviceCity(),
                                color = Color.White.copy(alpha = 0.68f),
                                fontSize = 10.sp
                            )
                        }
                    }
                }
            }

            Spacer(modifier = Modifier.height(10.dp))

            // Drift 1 Telemetry Pill (Toggleable in Personalization)
            if (controlCenterSettings.showDriftTelemetry) {
                Row(
                    modifier = Modifier
                        .fillMaxWidth()
                        .liquidGlassButton(
                            isSelected = false,
                            accent = palette.primaryAccent,
                            shape = RoundedCornerShape(14.dp),
                            opacity = 0.44f
                        )
                        .padding(horizontal = 12.dp, vertical = 7.dp),
                    horizontalArrangement = Arrangement.SpaceBetween,
                    verticalAlignment = Alignment.CenterVertically
                ) {
                    Row(verticalAlignment = Alignment.CenterVertically) {
                        Icon(Icons.Default.Memory, contentDescription = null, tint = OsosCyan, modifier = Modifier.size(15.dp))
                        Spacer(modifier = Modifier.width(6.dp))
                        Text(
                            text = "${kernelStats.drift1Version}: ${if (kernelStats.drift1Enabled) "Активен" else "Еко"}",
                            color = Color.White,
                            fontSize = 11.sp,
                            fontWeight = FontWeight.Bold
                        )
                    }
                    Row(verticalAlignment = Alignment.CenterVertically) {
                        Icon(
                            imageVector = if (isBatteryCharging) Icons.Default.BatteryChargingFull else Icons.Default.BatteryFull,
                            contentDescription = null,
                            tint = OsosEmerald,
                            modifier = Modifier.size(14.dp)
                        )
                        Spacer(modifier = Modifier.width(3.dp))
                        Text(
                            text = "$batteryLevel% • ${kernelStats.cpuLoadPercent}% CPU",
                            color = palette.primaryAccent,
                            fontSize = 10.sp,
                            fontFamily = FontFamily.Monospace
                        )
                    }
                }

                Spacer(modifier = Modifier.height(10.dp))
            }

            // Customizable Square-Rounded Quick Tiles Grid
            val displayedTiles = ALL_AVAILABLE_QUICK_TILES.filter { activeTileIds.contains(it.id) }
            FlowRow(
                modifier = Modifier.fillMaxWidth(),
                horizontalArrangement = Arrangement.spacedBy(8.dp),
                verticalArrangement = Arrangement.spacedBy(10.dp),
                maxItemsInEachRow = 4
            ) {
                displayedTiles.forEach { tile ->
                    when (tile.id) {
                        "WIFI" -> SquareQuickTileItem(Icons.Default.NetworkWifi, "Wi-Fi 7", wifiActive, OsosCyan, onToggleWifi)
                        "BT" -> SquareQuickTileItem(Icons.Default.Bluetooth, "Bluetooth", bluetoothActive, Color(0xFF60A5FA), onToggleBluetooth)
                        "TURBO" -> SquareQuickTileItem(Icons.Default.Bolt, "Turbo 4.2G", kernelStats.turboMode, LiquidAmberGold, onToggleTurbo)
                        "DRIFT1" -> SquareQuickTileItem(Icons.Default.Memory, "Drift 1", kernelStats.drift1Enabled, OsosCyan, onToggleDrift1)
                        "TORCH" -> SquareQuickTileItem(Icons.Default.FlashlightOn, "Фенер", flashlightActive, LiquidAmberGold, onToggleFlashlight)
                        "HOTSPOT" -> SquareQuickTileItem(Icons.Default.WifiTethering, "Hotspot", hotspotActive, OsosEmerald) { hotspotActive = !hotspotActive }
                        "AIRPLANE" -> SquareQuickTileItem(Icons.Default.AirplanemodeActive, "Самолетен", airplaneActive, Color(0xFFF59E0B)) { airplaneActive = !airplaneActive }
                        "DND" -> SquareQuickTileItem(Icons.Default.DoNotDisturb, "Не безпокой", dndActive, Color(0xFFA855F7)) { dndActive = !dndActive }
                        "DARK_MODE" -> SquareQuickTileItem(Icons.Default.DarkMode, "Тъмен", darkModeActive, Color(0xFF818CF8)) { darkModeActive = !darkModeActive }
                        "BATTERY_SAVER" -> SquareQuickTileItem(Icons.Default.BatterySaver, "Пестене", batterySaverActive, OsosEmerald) { batterySaverActive = !batterySaverActive }
                        "CAMERA" -> SquareQuickTileItem(Icons.Default.CameraAlt, "Камера", false, OsosCyan, onQuickCamera)
                        "MUTE" -> SquareQuickTileItem(if (muteActive) Icons.Default.VolumeOff else Icons.Default.VolumeUp, if (muteActive) "Без звук" else "Звук", muteActive, Color(0xFFFB7185)) { muteActive = !muteActive }
                        "LOCK" -> SquareQuickTileItem(Icons.Default.Lock, "Заключи", false, Color.White, onQuickLock)
                    }
                }
            }

            // Real LED Torch Modes (Normal / Strobe / SOS)
            if (flashlightActive) {
                Spacer(modifier = Modifier.height(10.dp))
                Row(
                    modifier = Modifier
                        .fillMaxWidth()
                        .liquidGlassButton(isSelected = false, accent = LiquidAmberGold, shape = RoundedCornerShape(14.dp))
                        .padding(horizontal = 10.dp, vertical = 6.dp),
                    verticalAlignment = Alignment.CenterVertically,
                    horizontalArrangement = Arrangement.SpaceBetween
                ) {
                    Text(
                        text = "LED Хардуер:",
                        color = Color.White,
                        fontSize = 11.sp,
                        fontWeight = FontWeight.Bold
                    )
                    Row(horizontalArrangement = Arrangement.spacedBy(6.dp)) {
                        listOf("NORMAL" to "Нормален", "STROBE" to "Строб", "SOS" to "SOS").forEach { (m, lbl) ->
                            val active = flashlightMode == m
                            Box(
                                modifier = Modifier
                                    .liquidGlassButton(isSelected = active, accent = LiquidAmberGold, shape = RoundedCornerShape(9.dp))
                                    .clickable { onSelectFlashlightMode(m) }
                                    .padding(horizontal = 8.dp, vertical = 4.dp)
                            ) {
                                Text(
                                    text = lbl,
                                    color = if (active) Color.Black else Color.White,
                                    fontSize = 10.sp,
                                    fontWeight = FontWeight.Bold
                                )
                            }
                        }
                    }
                }
            }

            Spacer(modifier = Modifier.height(12.dp))

            // Dual Liquid Glass Controls: Brightness & Real System Media Volume
            Column(
                modifier = Modifier.fillMaxWidth(),
                verticalArrangement = Arrangement.spacedBy(8.dp)
            ) {
                Row(
                    modifier = Modifier
                        .fillMaxWidth()
                        .liquidGlassSurface(shape = RoundedCornerShape(18.dp), opacity = 0.42f, palette = palette)
                        .padding(horizontal = 14.dp, vertical = 2.dp),
                    verticalAlignment = Alignment.CenterVertically
                ) {
                    Icon(
                        imageVector = Icons.Default.BrightnessMedium,
                        contentDescription = "Яркост",
                        tint = palette.primaryAccent,
                        modifier = Modifier.size(19.dp)
                    )
                    Spacer(modifier = Modifier.width(10.dp))
                    Slider(
                        value = brightness,
                        onValueChange = onUpdateBrightness,
                        valueRange = 0.05f..1.0f,
                        modifier = Modifier.weight(1f),
                        colors = SliderDefaults.colors(
                            thumbColor = Color.White,
                            activeTrackColor = palette.primaryAccent,
                            inactiveTrackColor = Color.White.copy(alpha = 0.22f)
                        )
                    )
                    Spacer(modifier = Modifier.width(8.dp))
                    Text(
                        text = "${(brightness * 100).toInt()}%",
                        color = Color.White,
                        fontSize = 11.sp,
                        fontWeight = FontWeight.Bold,
                        fontFamily = FontFamily.Monospace,
                        modifier = Modifier.width(36.dp)
                    )
                }

                Row(
                    modifier = Modifier
                        .fillMaxWidth()
                        .liquidGlassSurface(shape = RoundedCornerShape(18.dp), opacity = 0.42f, palette = palette)
                        .padding(horizontal = 14.dp, vertical = 2.dp),
                    verticalAlignment = Alignment.CenterVertically
                ) {
                    Icon(
                        imageVector = if (mediaVolume <= 0.02f) Icons.Default.VolumeOff else Icons.Default.VolumeUp,
                        contentDescription = "Сила на звука",
                        tint = OsosCyan,
                        modifier = Modifier.size(19.dp)
                    )
                    Spacer(modifier = Modifier.width(10.dp))
                    Slider(
                        value = mediaVolume,
                        onValueChange = onUpdateMediaVolume,
                        valueRange = 0f..1f,
                        modifier = Modifier.weight(1f),
                        colors = SliderDefaults.colors(
                            thumbColor = Color.White,
                            activeTrackColor = OsosCyan,
                            inactiveTrackColor = Color.White.copy(alpha = 0.22f)
                        )
                    )
                    Spacer(modifier = Modifier.width(8.dp))
                    Text(
                        text = "${(mediaVolume * 100).toInt()}%",
                        color = Color.White,
                        fontSize = 11.sp,
                        fontWeight = FontWeight.Bold,
                        fontFamily = FontFamily.Monospace,
                        modifier = Modifier.width(36.dp)
                    )
                }
            }

            Spacer(modifier = Modifier.height(10.dp))

            // Bottom Handle to Close
            Box(
                modifier = Modifier
                    .fillMaxWidth()
                    .clickable { onClose() }
                    .padding(vertical = 4.dp),
                contentAlignment = Alignment.Center
            ) {
                Box(
                    modifier = Modifier
                        .width(46.dp)
                        .height(4.dp)
                        .clip(RoundedCornerShape(2.dp))
                        .background(Color.White.copy(alpha = 0.45f))
                )
            }
        }
        }
    }
}

@Composable
private fun BentoSquareTile(
    icon: ImageVector,
    label: String,
    isActive: Boolean,
    accent: Color,
    modifier: Modifier = Modifier,
    onClick: () -> Unit
) {
    Row(
        verticalAlignment = Alignment.CenterVertically,
        horizontalArrangement = Arrangement.Center,
        modifier = modifier
            .height(48.dp)
            .liquidGlassButton(isSelected = isActive, accent = accent, shape = RoundedCornerShape(13.dp))
            .clickable { onClick() }
            .padding(horizontal = 6.dp)
    ) {
        Icon(
            imageVector = icon,
            contentDescription = label,
            tint = if (isActive) Color.Black else Color.White,
            modifier = Modifier.size(16.dp)
        )
        Spacer(modifier = Modifier.width(4.dp))
        Text(
            text = label,
            color = if (isActive) Color.Black else Color.White,
            fontSize = 10.sp,
            fontWeight = FontWeight.Bold,
            maxLines = 1
        )
    }
}

@Composable
private fun SquareQuickTileItem(
    icon: ImageVector,
    label: String,
    isActive: Boolean,
    activeColor: Color = LiquidAmberGold,
    onClick: () -> Unit
) {
    Column(
        horizontalAlignment = Alignment.CenterHorizontally,
        modifier = Modifier
            .width(72.dp)
            .clickable { onClick() }
            .padding(vertical = 3.dp)
    ) {
        Box(
            modifier = Modifier
                .size(48.dp)
                .liquidGlassButton(
                    isSelected = isActive,
                    accent = activeColor,
                    shape = RoundedCornerShape(14.dp),
                    opacity = 0.52f
                ),
            contentAlignment = Alignment.Center
        ) {
            Icon(
                imageVector = icon,
                contentDescription = label,
                tint = if (isActive) Color.Black else Color.White,
                modifier = Modifier.size(22.dp)
            )
        }
        Spacer(modifier = Modifier.height(4.dp))
        Text(
            text = label,
            color = if (isActive) Color.White else Color.White.copy(alpha = 0.78f),
            fontSize = 10.sp,
            fontWeight = if (isActive) FontWeight.Bold else FontWeight.Normal,
            maxLines = 1,
            overflow = TextOverflow.Ellipsis
        )
    }
}
