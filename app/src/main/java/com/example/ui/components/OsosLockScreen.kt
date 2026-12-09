package com.example.ui.components

import androidx.compose.animation.core.FastOutSlowInEasing
import androidx.compose.animation.core.RepeatMode
import androidx.compose.animation.core.animateFloat
import androidx.compose.animation.core.infiniteRepeatable
import androidx.compose.animation.core.rememberInfiniteTransition
import androidx.compose.animation.core.tween
import androidx.compose.foundation.background
import androidx.compose.foundation.clickable
import androidx.compose.foundation.gestures.Orientation
import androidx.compose.foundation.gestures.detectTapGestures
import androidx.compose.foundation.gestures.draggable
import androidx.compose.foundation.gestures.rememberDraggableState
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.navigationBarsPadding
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.statusBarsPadding
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.BatteryChargingFull
import androidx.compose.material.icons.filled.BatteryFull
import androidx.compose.material.icons.filled.CameraAlt
import androidx.compose.material.icons.filled.FlashlightOn
import androidx.compose.material.icons.filled.KeyboardArrowUp
import androidx.compose.material.icons.filled.LockOpen
import androidx.compose.material.icons.filled.MusicNote
import androidx.compose.material.icons.filled.Pause
import androidx.compose.material.icons.filled.PlayArrow
import androidx.compose.material.icons.filled.Shield
import androidx.compose.material.icons.filled.SkipNext
import androidx.compose.material.icons.filled.SkipPrevious
import androidx.compose.material.icons.filled.WbSunny
import androidx.compose.material.icons.filled.Wifi
import androidx.compose.material3.Icon
import androidx.compose.material3.IconButton
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableFloatStateOf
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.graphics.Brush
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.graphicsLayer
import androidx.compose.ui.input.pointer.pointerInput
import androidx.compose.ui.text.font.FontFamily
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import com.example.model.LockScreenSettings
import com.example.model.RealMediaState
import com.example.ui.theme.LiquidAmberGold
import com.example.ui.theme.OriginLiquidWallpaper
import com.example.ui.theme.OsosCyan
import com.example.ui.theme.OsosEmerald
import com.example.ui.theme.getLiquidGlassPalette
import com.example.ui.theme.liquidGlassButton
import com.example.ui.theme.liquidGlassSurface
import com.example.util.OsosTimeUtils
import kotlinx.coroutines.delay
import java.text.SimpleDateFormat
import java.util.Date
import java.util.Locale

private val LOCK_TRACKS = listOf(
    "Smooth at Origin" to "Osos Audio Studio",
    "Weight of the World" to "Drift 1 Acoustics",
    "Liquid Horizon" to "MicroKernel Synth"
)

@Composable
fun OsosLockScreen(
    settings: LockScreenSettings,
    flashlightActive: Boolean,
    notificationMessage: String?,
    batteryLevel: Int = 100,
    isBatteryCharging: Boolean = false,
    wallpaperTheme: String = "Liquid Amber",
    isMusicPlaying: Boolean = false,
    currentTrackIndex: Int = 0,
    realMediaState: RealMediaState = RealMediaState(),
    onToggleMusicPlayPause: () -> Unit = {},
    onNextTrack: () -> Unit = {},
    onPrevTrack: () -> Unit = {},
    onDoubleTap: () -> Unit = {},
    onUnlock: () -> Unit,
    onOpenEmergencyCamera: () -> Unit,
    onToggleFlashlight: () -> Unit
) {
    var currentTime by remember { mutableStateOf("") }
    var currentDate by remember { mutableStateOf("") }
    var deviceCityName by remember { mutableStateOf("") }

    LaunchedEffect(Unit) {
        val timeFormat = SimpleDateFormat("HH:mm", Locale.getDefault())
        val dateFormat = SimpleDateFormat("EEEE, d MMMM", Locale.getDefault())
        while (true) {
            val currentTz = OsosTimeUtils.deviceTimeZone
            timeFormat.timeZone = currentTz
            dateFormat.timeZone = currentTz
            deviceCityName = OsosTimeUtils.getDeviceCity()
            val now = Date()
            currentTime = timeFormat.format(now)
            currentDate = dateFormat.format(now).replaceFirstChar { it.uppercase() }
            delay(1000)
        }
    }

    val infiniteTransition = rememberInfiniteTransition(label = "lock_arrow")
    val arrowOffset by infiniteTransition.animateFloat(
        initialValue = 0f,
        targetValue = -10f,
        animationSpec = infiniteRepeatable(
            animation = tween(900, easing = FastOutSlowInEasing),
            repeatMode = RepeatMode.Reverse
        ),
        label = "bounce"
    )

    var dragOffset by remember { mutableFloatStateOf(0f) }
    val palette = getLiquidGlassPalette("Liquid Amber")

    Box(modifier = Modifier.fillMaxSize()) {
        OriginLiquidWallpaper(theme = wallpaperTheme)

        Box(
            modifier = Modifier
                .fillMaxSize()
                .pointerInput(Unit) {
                    detectTapGestures(onDoubleTap = { onDoubleTap() })
                }
                .draggable(
                    orientation = Orientation.Vertical,
                    state = rememberDraggableState { delta ->
                        dragOffset += delta
                        if (dragOffset < -80f) {
                            onUnlock()
                        }
                    },
                    onDragStopped = { dragOffset = 0f }
                )
                .statusBarsPadding()
                .navigationBarsPadding()
                .padding(horizontal = 22.dp, vertical = 20.dp)
        ) {
            Column(
                modifier = Modifier.fillMaxSize(),
                verticalArrangement = Arrangement.SpaceBetween,
                horizontalAlignment = Alignment.CenterHorizontally
            ) {
                // Top Status Row
                Column(
                    horizontalAlignment = Alignment.CenterHorizontally,
                    modifier = Modifier.fillMaxWidth()
                ) {
                    Row(
                        modifier = Modifier.fillMaxWidth(),
                        horizontalArrangement = Arrangement.SpaceBetween,
                        verticalAlignment = Alignment.CenterVertically
                    ) {
                        Row(
                            verticalAlignment = Alignment.CenterVertically,
                            modifier = Modifier
                                .liquidGlassButton(shape = RoundedCornerShape(10.dp), opacity = 0.40f)
                                .padding(horizontal = 8.dp, vertical = 4.dp)
                        ) {
                            Icon(Icons.Default.Shield, contentDescription = null, tint = LiquidAmberGold, modifier = Modifier.size(13.dp))
                            Spacer(modifier = Modifier.width(5.dp))
                            Text(
                                text = "Drift 1 • Shield v2.0",
                                color = Color.White.copy(alpha = 0.88f),
                                fontSize = 10.sp,
                                fontFamily = FontFamily.Monospace
                            )
                        }

                        Row(
                            verticalAlignment = Alignment.CenterVertically,
                            horizontalArrangement = Arrangement.spacedBy(6.dp),
                            modifier = Modifier
                                .liquidGlassButton(shape = RoundedCornerShape(10.dp), opacity = 0.40f)
                                .padding(horizontal = 8.dp, vertical = 4.dp)
                        ) {
                            Icon(Icons.Default.Wifi, contentDescription = null, tint = Color.White, modifier = Modifier.size(13.dp))
                            Text("$batteryLevel%", color = Color.White, fontSize = 10.sp, fontFamily = FontFamily.Monospace)
                            Icon(
                                imageVector = if (isBatteryCharging) Icons.Default.BatteryChargingFull else Icons.Default.BatteryFull,
                                contentDescription = "Батерия",
                                tint = OsosEmerald,
                                modifier = Modifier.size(13.dp)
                            )
                        }
                    }

                    Spacer(modifier = Modifier.height(10.dp))

                    Text(
                        text = settings.customMessage,
                        color = Color.White.copy(alpha = 0.72f),
                        fontSize = 11.sp,
                        fontFamily = FontFamily.Monospace,
                        textAlign = TextAlign.Center
                    )
                }

                // OriginOS 6 Depth Center Clock + Weather Glass Pill
                Column(
                    horizontalAlignment = Alignment.CenterHorizontally,
                    modifier = Modifier.fillMaxWidth()
                ) {
                    Text(
                        text = currentTime.ifEmpty { "09:40" },
                        color = when (settings.clockStyle) {
                            "Класически Osos" -> OsosEmerald
                            "Неон Кибер" -> OsosCyan
                            else -> Color.White.copy(alpha = 0.94f)
                        },
                        fontSize = if (settings.clockStyle == "iOS Стил (12:38)") 86.sp else 74.sp,
                        fontWeight = FontWeight.ExtraBold,
                        letterSpacing = (-3).sp,
                        fontFamily = if (settings.clockStyle == "Класически Osos") FontFamily.Monospace else FontFamily.SansSerif
                    )

                    Text(
                        text = currentDate.ifEmpty { "Сряда, 9 декември" },
                        color = Color.White.copy(alpha = 0.90f),
                        fontSize = 15.sp,
                        fontWeight = FontWeight.Medium
                    )

                    if (settings.showWeather) {
                        Spacer(modifier = Modifier.height(12.dp))
                        Row(
                            verticalAlignment = Alignment.CenterVertically,
                            modifier = Modifier
                                .liquidGlassSurface(shape = RoundedCornerShape(16.dp), opacity = 0.45f, palette = palette)
                                .padding(horizontal = 14.dp, vertical = 8.dp)
                        ) {
                            Icon(Icons.Default.WbSunny, contentDescription = null, tint = LiquidAmberGold, modifier = Modifier.size(20.dp))
                            Spacer(modifier = Modifier.width(8.dp))
                            Text(
                                text = "${OsosTimeUtils.COMMON_WEATHER_TEMP} • Слънчево • ${deviceCityName.ifEmpty { OsosTimeUtils.getDeviceCity() }}",
                                color = Color.White,
                                fontSize = 12.sp,
                                fontWeight = FontWeight.SemiBold
                            )
                        }
                    }

                    if (!notificationMessage.isNullOrEmpty()) {
                        Spacer(modifier = Modifier.height(12.dp))
                        Box(
                            modifier = Modifier
                                .fillMaxWidth(0.92f)
                                .liquidGlassSurface(shape = RoundedCornerShape(14.dp), opacity = 0.60f, palette = palette)
                                .padding(10.dp)
                        ) {
                            Text(
                                text = notificationMessage,
                                color = Color.White,
                                fontSize = 11.sp,
                                maxLines = 2
                            )
                        }
                    }
                }

                // Bottom OriginOS Frosted Music Card + Unlock + Square Glass Action Buttons
                Column(
                    horizontalAlignment = Alignment.CenterHorizontally,
                    modifier = Modifier.fillMaxWidth()
                ) {
                    // OriginOS 6 Lock Screen Liquid Glass Music Card (synced with real phone audio if active)
                    val (localTitle, localArtist) = LOCK_TRACKS[currentTrackIndex.coerceIn(0, LOCK_TRACKS.lastIndex)]
                    val showExternal = realMediaState.isExternalActive
                    val title = if (showExternal) realMediaState.externalTitle else localTitle
                    val artist = if (showExternal) "${realMediaState.externalArtist} • ${realMediaState.externalAppName}" else localArtist
                    val activePlaying = if (showExternal) realMediaState.isExternalPlaying else isMusicPlaying
                    Column(
                        modifier = Modifier
                            .fillMaxWidth()
                            .liquidGlassSurface(shape = RoundedCornerShape(24.dp), opacity = 0.62f, palette = palette, borderWidth = 1.2.dp)
                            .padding(14.dp)
                    ) {
                        Row(
                            verticalAlignment = Alignment.CenterVertically,
                            horizontalArrangement = Arrangement.SpaceBetween,
                            modifier = Modifier.fillMaxWidth()
                        ) {
                            Row(verticalAlignment = Alignment.CenterVertically, modifier = Modifier.weight(1f)) {
                                Box(
                                    modifier = Modifier
                                        .size(38.dp)
                                        .clip(RoundedCornerShape(11.dp))
                                        .background(
                                            if (showExternal) {
                                                Brush.linearGradient(listOf(OsosEmerald, OsosCyan))
                                            } else {
                                                Brush.linearGradient(listOf(LiquidAmberGold, Color(0xFFEC4899)))
                                            }
                                        ),
                                    contentAlignment = Alignment.Center
                                ) {
                                    Icon(Icons.Default.MusicNote, contentDescription = null, tint = Color.White, modifier = Modifier.size(20.dp))
                                }
                                Spacer(modifier = Modifier.width(10.dp))
                                Column {
                                    Text(title, color = Color.White, fontSize = 13.sp, fontWeight = FontWeight.Bold, maxLines = 1)
                                    Text(artist, color = Color.White.copy(alpha = 0.72f), fontSize = 10.sp, maxLines = 1)
                                }
                            }
                            Text(
                                text = when {
                                    showExternal && activePlaying -> "ТЕЛЕФОН"
                                    activePlaying -> "LIVE"
                                    else -> "OSOS"
                                },
                                color = if (showExternal) OsosEmerald else LiquidAmberGold,
                                fontSize = 10.sp,
                                fontFamily = FontFamily.Monospace,
                                fontWeight = FontWeight.Bold
                            )
                        }

                        Spacer(modifier = Modifier.height(10.dp))

                        Row(
                            modifier = Modifier.fillMaxWidth(),
                            horizontalArrangement = Arrangement.SpaceEvenly,
                            verticalAlignment = Alignment.CenterVertically
                        ) {
                            IconButton(
                                onClick = onPrevTrack,
                                modifier = Modifier
                                    .size(38.dp)
                                    .liquidGlassButton(shape = RoundedCornerShape(12.dp))
                            ) {
                                Icon(Icons.Default.SkipPrevious, contentDescription = "Предишна", tint = Color.White)
                            }
                            IconButton(
                                onClick = onToggleMusicPlayPause,
                                modifier = Modifier
                                    .size(44.dp)
                                    .liquidGlassButton(isSelected = true, accent = Color.White, shape = RoundedCornerShape(14.dp))
                            ) {
                                Icon(
                                    imageVector = if (activePlaying) Icons.Default.Pause else Icons.Default.PlayArrow,
                                    contentDescription = "Пусни/Пауза",
                                    tint = Color.Black
                                )
                            }
                            IconButton(
                                onClick = onNextTrack,
                                modifier = Modifier
                                    .size(38.dp)
                                    .liquidGlassButton(shape = RoundedCornerShape(12.dp))
                            ) {
                                Icon(Icons.Default.SkipNext, contentDescription = "Следваща", tint = Color.White)
                            }
                        }
                    }

                    Spacer(modifier = Modifier.height(12.dp))

                    // Swipe to unlock handle
                    Column(
                        horizontalAlignment = Alignment.CenterHorizontally,
                        modifier = Modifier
                            .clickable { onUnlock() }
                            .padding(6.dp)
                    ) {
                        Icon(
                            imageVector = Icons.Default.KeyboardArrowUp,
                            contentDescription = "Отключване",
                            tint = LiquidAmberGold,
                            modifier = Modifier
                                .size(26.dp)
                                .graphicsLayer { translationY = arrowOffset * density }
                        )
                        Row(verticalAlignment = Alignment.CenterVertically) {
                            Icon(Icons.Default.LockOpen, contentDescription = null, tint = Color.White.copy(alpha = 0.8f), modifier = Modifier.size(13.dp))
                            Spacer(modifier = Modifier.width(6.dp))
                            Text(
                                text = "Плъзнете нагоре или докоснете за отключване",
                                color = Color.White.copy(alpha = 0.85f),
                                fontSize = 11.sp,
                                fontWeight = FontWeight.Medium
                            )
                        }
                    }

                    Spacer(modifier = Modifier.height(10.dp))

                    // Bottom Square-Rounded Liquid Glass Action Shortcuts
                    if (settings.showShortcuts) {
                        Row(
                            modifier = Modifier.fillMaxWidth(),
                            horizontalArrangement = Arrangement.SpaceBetween,
                            verticalAlignment = Alignment.CenterVertically
                        ) {
                            IconButton(
                                onClick = onToggleFlashlight,
                                modifier = Modifier
                                    .size(50.dp)
                                    .liquidGlassButton(
                                        isSelected = flashlightActive,
                                        accent = LiquidAmberGold,
                                        shape = RoundedCornerShape(14.dp)
                                    )
                            ) {
                                Icon(
                                    imageVector = Icons.Default.FlashlightOn,
                                    contentDescription = "Фенерче",
                                    tint = if (flashlightActive) Color.Black else Color.White,
                                    modifier = Modifier.size(22.dp)
                                )
                            }

                            Text(
                                text = "Osos V2.3 • Drift 1",
                                color = Color.White.copy(alpha = 0.65f),
                                fontSize = 10.sp,
                                fontFamily = FontFamily.Monospace
                            )

                            IconButton(
                                onClick = onOpenEmergencyCamera,
                                modifier = Modifier
                                    .size(50.dp)
                                    .liquidGlassButton(
                                        isSelected = false,
                                        accent = OsosCyan,
                                        shape = RoundedCornerShape(14.dp)
                                    )
                            ) {
                                Icon(
                                    imageVector = Icons.Default.CameraAlt,
                                    contentDescription = "Камера",
                                    tint = Color.White,
                                    modifier = Modifier.size(22.dp)
                                )
                            }
                        }
                    }
                }
            }
        }
    }
}
