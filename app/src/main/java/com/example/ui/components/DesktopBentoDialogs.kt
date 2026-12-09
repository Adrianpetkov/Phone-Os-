package com.example.ui.components

import android.Manifest
import android.os.Build
import androidx.activity.compose.rememberLauncherForActivityResult
import androidx.activity.result.contract.ActivityResultContracts
import androidx.compose.animation.core.RepeatMode
import androidx.compose.animation.core.animateFloat
import androidx.compose.animation.core.infiniteRepeatable
import androidx.compose.animation.core.rememberInfiniteTransition
import androidx.compose.animation.core.tween
import androidx.compose.foundation.Canvas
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
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.layout.widthIn
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.foundation.verticalScroll
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.Bolt
import androidx.compose.material.icons.filled.CameraAlt
import androidx.compose.material.icons.filled.Check
import androidx.compose.material.icons.filled.Close
import androidx.compose.material.icons.filled.DirectionsWalk
import androidx.compose.material.icons.filled.Edit
import androidx.compose.material.icons.filled.FlashlightOn
import androidx.compose.material.icons.filled.Folder
import androidx.compose.material.icons.filled.GraphicEq
import androidx.compose.material.icons.filled.LocalFireDepartment
import androidx.compose.material.icons.filled.Memory
import androidx.compose.material.icons.filled.MusicNote
import androidx.compose.material.icons.filled.Pause
import androidx.compose.material.icons.filled.PlayArrow
import androidx.compose.material.icons.filled.Refresh
import androidx.compose.material.icons.filled.Route
import androidx.compose.material.icons.filled.Sensors
import androidx.compose.material.icons.filled.Settings
import androidx.compose.material.icons.filled.Shield
import androidx.compose.material.icons.filled.SkipNext
import androidx.compose.material.icons.filled.SkipPrevious
import androidx.compose.material.icons.filled.Terminal
import androidx.compose.material.icons.filled.Timer
import androidx.compose.material.icons.filled.VideoCall
import androidx.compose.material.icons.filled.WbSunny
import androidx.compose.material3.Button
import androidx.compose.material3.ButtonDefaults
import androidx.compose.material3.Icon
import androidx.compose.material3.IconButton
import androidx.compose.material3.LinearProgressIndicator
import androidx.compose.material3.OutlinedButton
import androidx.compose.material3.Switch
import androidx.compose.material3.SwitchDefaults
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.geometry.CornerRadius
import androidx.compose.ui.geometry.Offset
import androidx.compose.ui.geometry.Size
import androidx.compose.ui.graphics.Brush
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.vector.ImageVector
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.text.font.FontFamily
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import androidx.compose.ui.window.Dialog
import com.example.model.DesktopWidgetSettings
import com.example.model.KernelStats
import com.example.model.OsAppId
import com.example.model.RealMediaState
import com.example.model.StepsState
import com.example.ui.theme.LiquidAmberGold
import com.example.ui.theme.LiquidGlassPalette
import com.example.ui.theme.OsosCyan
import com.example.ui.theme.OsosEmerald
import com.example.ui.theme.liquidGlassButton
import com.example.ui.theme.liquidGlassSurface
import java.util.Locale

@OptIn(ExperimentalLayoutApi::class)
@Composable
fun StepsDashboardDialog(
    isOpen: Boolean,
    stepsState: StepsState,
    palette: LiquidGlassPalette,
    onAddSteps: (Int) -> Unit,
    onResetSteps: () -> Unit,
    onSetGoal: (Int) -> Unit,
    onRefreshSensor: () -> Unit,
    onDismiss: () -> Unit
) {
    if (!isOpen) return

    val permissionLauncher = rememberLauncherForActivityResult(
        contract = ActivityResultContracts.RequestPermission()
    ) { granted ->
        onRefreshSensor()
    }

    val goal = stepsState.dailyGoal.coerceAtLeast(1000)
    val progress = (stepsState.stepsToday.toFloat() / goal).coerceIn(0f, 1f)
    val pct = (progress * 100).toInt()
    val distanceKm = String.format(Locale.US, "%.2f км", stepsState.stepsToday * 0.00075)
    val caloriesKcal = "${(stepsState.stepsToday * 0.04).toInt()} kcal"
    val activeMin = "${stepsState.stepsToday / 95} мин"

    Box(
        modifier = Modifier
            .fillMaxSize()
            .background(Color(0xFF050A14).copy(alpha = 0.26f))
            .clickable { onDismiss() }
            .padding(horizontal = 16.dp, vertical = 20.dp),
        contentAlignment = Alignment.Center
    ) {
        Box(
            modifier = Modifier
                .widthIn(max = 440.dp)
                .fillMaxWidth()
                .heightIn(max = 620.dp)
                .liquidGlassSurface(
                    shape = RoundedCornerShape(28.dp),
                    opacity = 0.50f,
                    palette = palette,
                    borderWidth = 1.4.dp
                )
                .clickable(enabled = false) {}
        ) {
            Column(
                modifier = Modifier
                    .fillMaxWidth()
                    .padding(20.dp)
                    .verticalScroll(rememberScrollState())
            ) {
                Row(
                    modifier = Modifier.fillMaxWidth(),
                    horizontalArrangement = Arrangement.SpaceBetween,
                    verticalAlignment = Alignment.CenterVertically
                ) {
                    Row(verticalAlignment = Alignment.CenterVertically) {
                        Box(
                            modifier = Modifier
                                .size(38.dp)
                                .liquidGlassButton(isSelected = true, accent = Color(0xFF38BDF8), shape = RoundedCornerShape(12.dp)),
                            contentAlignment = Alignment.Center
                        ) {
                            Icon(Icons.Default.DirectionsWalk, contentDescription = null, tint = Color.Black, modifier = Modifier.size(21.dp))
                        }
                        Spacer(modifier = Modifier.width(10.dp))
                        Column {
                            Row(verticalAlignment = Alignment.CenterVertically) {
                                Text("Стъпки и Активност", color = Color.White, fontSize = 16.sp, fontWeight = FontWeight.Bold)
                                if (stepsState.isLiveTracking) {
                                    Spacer(modifier = Modifier.width(6.dp))
                                    Box(
                                        modifier = Modifier
                                            .size(8.dp)
                                            .clip(RoundedCornerShape(50))
                                            .background(OsosEmerald)
                                    )
                                }
                            }
                            Text(
                                text = "${stepsState.sensorStatus} (${stepsState.sensorTypeLabel})",
                                color = when {
                                    stepsState.isLiveTracking -> OsosEmerald
                                    stepsState.sensorStatus.contains("разрешение", ignoreCase = true) -> LiquidAmberGold
                                    else -> Color(0xFF94A3B8)
                                },
                                fontSize = 10.sp,
                                maxLines = 1,
                                overflow = TextOverflow.Ellipsis
                            )
                        }
                    }

                    IconButton(
                        onClick = onDismiss,
                        modifier = Modifier
                            .size(34.dp)
                            .liquidGlassButton(shape = RoundedCornerShape(10.dp))
                    ) {
                        Icon(Icons.Default.Close, contentDescription = "Затвори", tint = Color.White, modifier = Modifier.size(17.dp))
                    }
                }

                Spacer(modifier = Modifier.height(14.dp))

                // Main Count + Progress Card
                Box(
                    modifier = Modifier
                        .fillMaxWidth()
                        .liquidGlassButton(isSelected = false, accent = Color(0xFF38BDF8), shape = RoundedCornerShape(18.dp), opacity = 0.50f)
                        .padding(16.dp)
                ) {
                    Column(modifier = Modifier.fillMaxWidth()) {
                        Row(
                            modifier = Modifier.fillMaxWidth(),
                            horizontalArrangement = Arrangement.SpaceBetween,
                            verticalAlignment = Alignment.Bottom
                        ) {
                            Column {
                                Text("Днес (Истински крачки)", color = Color(0xFF94A3B8), fontSize = 11.sp)
                                Text(
                                    text = "${stepsState.stepsToday}",
                                    color = Color.White,
                                    fontSize = 34.sp,
                                    fontWeight = FontWeight.Black,
                                    letterSpacing = (-1).sp
                                )
                            }
                            Text(
                                text = "Цел: $goal • $pct%",
                                color = Color(0xFF38BDF8),
                                fontSize = 12.sp,
                                fontWeight = FontWeight.Bold,
                                fontFamily = FontFamily.Monospace
                            )
                        }
                        Spacer(modifier = Modifier.height(10.dp))
                        LinearProgressIndicator(
                            progress = { progress },
                            modifier = Modifier
                                .fillMaxWidth()
                                .height(9.dp)
                                .clip(RoundedCornerShape(5.dp)),
                            color = Color(0xFF38BDF8),
                            trackColor = Color.White.copy(alpha = 0.14f)
                        )
                    }
                }

                Spacer(modifier = Modifier.height(12.dp))

                // Metrics Row: Distance, Calories, Active Time
                Row(
                    modifier = Modifier.fillMaxWidth(),
                    horizontalArrangement = Arrangement.spacedBy(8.dp)
                ) {
                    StepsMetricPill(Modifier.weight(1f), Icons.Default.Route, distanceKm, "Разстояние", OsosCyan)
                    StepsMetricPill(Modifier.weight(1f), Icons.Default.LocalFireDepartment, caloriesKcal, "Калории", LiquidAmberGold)
                    StepsMetricPill(Modifier.weight(1f), Icons.Default.Timer, activeMin, "Активност", OsosEmerald)
                }

                Spacer(modifier = Modifier.height(14.dp))

                // 7-Day Activity Bar Chart
                Text("Последни 7 дни (Днес е последната колона):", color = Color(0xFFCBD5E1), fontSize = 11.sp, fontWeight = FontWeight.SemiBold)
                Spacer(modifier = Modifier.height(8.dp))
                Box(
                    modifier = Modifier
                        .fillMaxWidth()
                        .liquidGlassButton(shape = RoundedCornerShape(16.dp), opacity = 0.42f)
                        .padding(horizontal = 14.dp, vertical = 12.dp)
                ) {
                    val maxBar = (stepsState.weeklyHistory.maxOrNull() ?: goal).coerceAtLeast(goal).toFloat()
                    val dayLabels = listOf("-6д", "-5д", "-4д", "-3д", "-2д", "Вчера", "Днес")
                    Column(modifier = Modifier.fillMaxWidth()) {
                        Canvas(
                            modifier = Modifier
                                .fillMaxWidth()
                                .height(64.dp)
                        ) {
                            val count = stepsState.weeklyHistory.size.coerceAtLeast(1)
                            val barW = 14.dp.toPx()
                            val stepX = if (count > 1) (size.width - barW) / (count - 1) else 0f
                            stepsState.weeklyHistory.forEachIndexed { idx, value ->
                                val ratio = if (value > 0) (value.toFloat() / maxBar).coerceIn(0.14f, 1f) else 0.08f
                                val barH = size.height * ratio
                                val x = idx * stepX
                                val y = size.height - barH
                                val isToday = idx == stepsState.weeklyHistory.lastIndex
                                drawRoundRect(
                                    color = when {
                                        isToday -> Color(0xFF38BDF8)
                                        value > 0 -> Color(0xFF93C5FD).copy(alpha = 0.52f)
                                        else -> Color.White.copy(alpha = 0.16f)
                                    },
                                    topLeft = Offset(x, y),
                                    size = Size(barW, barH),
                                    cornerRadius = CornerRadius(barW / 2f, barW / 2f)
                                )
                            }
                        }
                        Spacer(modifier = Modifier.height(4.dp))
                        Row(
                            modifier = Modifier.fillMaxWidth(),
                            horizontalArrangement = Arrangement.SpaceBetween
                        ) {
                            dayLabels.forEachIndexed { idx, label ->
                                Text(
                                    text = label,
                                    color = if (idx == dayLabels.lastIndex) Color(0xFF38BDF8) else Color(0xFF94A3B8),
                                    fontSize = 10.sp,
                                    fontWeight = if (idx == dayLabels.lastIndex) FontWeight.Bold else FontWeight.Normal
                                )
                            }
                        }
                    }
                }

                Spacer(modifier = Modifier.height(14.dp))

                // Daily Goal Selector
                Text("Дневна цел:", color = Color(0xFFCBD5E1), fontSize = 11.sp, fontWeight = FontWeight.SemiBold)
                Spacer(modifier = Modifier.height(6.dp))
                FlowRow(
                    modifier = Modifier.fillMaxWidth(),
                    horizontalArrangement = Arrangement.spacedBy(8.dp),
                    verticalArrangement = Arrangement.spacedBy(8.dp)
                ) {
                    listOf(5000, 8000, 10000, 12000).forEach { target ->
                        val isSel = stepsState.dailyGoal == target
                        Box(
                            modifier = Modifier
                                .liquidGlassButton(isSelected = isSel, accent = Color(0xFF38BDF8), shape = RoundedCornerShape(11.dp))
                                .clickable { onSetGoal(target) }
                                .padding(horizontal = 12.dp, vertical = 7.dp)
                        ) {
                            Text(
                                text = "$target",
                                color = if (isSel) Color.Black else Color.White,
                                fontSize = 11.sp,
                                fontWeight = FontWeight.Bold
                            )
                        }
                    }
                }

                Spacer(modifier = Modifier.height(14.dp))

                // Sensor Permission & Live Calibration Controls
                if (Build.VERSION.SDK_INT >= Build.VERSION_CODES.Q &&
                    (stepsState.sensorStatus.contains("разрешение", ignoreCase = true) ||
                        stepsState.sensorTypeLabel.contains("разрешение", ignoreCase = true))
                ) {
                    Button(
                        onClick = { permissionLauncher.launch(Manifest.permission.ACTIVITY_RECOGNITION) },
                        modifier = Modifier
                            .fillMaxWidth()
                            .height(46.dp)
                            .testTag("steps_permission_button"),
                        colors = ButtonDefaults.buttonColors(containerColor = OsosEmerald),
                        shape = RoundedCornerShape(13.dp)
                    ) {
                        Icon(Icons.Default.Sensors, contentDescription = null, tint = Color.Black, modifier = Modifier.size(18.dp))
                        Spacer(modifier = Modifier.width(6.dp))
                        Text("Разреши достъп до крачкомера", color = Color.Black, fontWeight = FontWeight.Bold, fontSize = 12.sp)
                    }
                    Spacer(modifier = Modifier.height(8.dp))
                }

                Row(
                    modifier = Modifier.fillMaxWidth(),
                    horizontalArrangement = Arrangement.spacedBy(8.dp)
                ) {
                    Button(
                        onClick = onRefreshSensor,
                        modifier = Modifier
                            .weight(1f)
                            .height(46.dp)
                            .testTag("steps_sync_sensor_button"),
                        colors = ButtonDefaults.buttonColors(containerColor = Color(0xFF38BDF8)),
                        shape = RoundedCornerShape(13.dp)
                    ) {
                        Icon(Icons.Default.Sensors, contentDescription = null, tint = Color.Black, modifier = Modifier.size(18.dp))
                        Spacer(modifier = Modifier.width(4.dp))
                        Text("Синхронизирай", color = Color.Black, fontWeight = FontWeight.Bold, fontSize = 12.sp)
                    }

                    OutlinedButton(
                        onClick = onResetSteps,
                        modifier = Modifier
                            .weight(1f)
                            .height(46.dp)
                            .testTag("steps_reset_button"),
                        shape = RoundedCornerShape(13.dp),
                        border = androidx.compose.foundation.BorderStroke(1.dp, Color.White.copy(alpha = 0.25f))
                    ) {
                        Icon(Icons.Default.Refresh, contentDescription = null, tint = Color.White, modifier = Modifier.size(16.dp))
                        Spacer(modifier = Modifier.width(4.dp))
                        Text("Нулирай днес", color = Color.White, fontSize = 12.sp)
                    }
                }
            }
        }
    }
}

@Composable
private fun StepsMetricPill(
    modifier: Modifier,
    icon: ImageVector,
    value: String,
    label: String,
    tint: Color
) {
    Column(
        modifier = modifier
            .liquidGlassButton(shape = RoundedCornerShape(14.dp), opacity = 0.45f)
            .padding(horizontal = 8.dp, vertical = 10.dp),
        horizontalAlignment = Alignment.CenterHorizontally
    ) {
        Icon(icon, contentDescription = null, tint = tint, modifier = Modifier.size(17.dp))
        Spacer(modifier = Modifier.height(4.dp))
        Text(value, color = Color.White, fontSize = 12.sp, fontWeight = FontWeight.Bold, maxLines = 1)
        Text(label, color = Color(0xFF94A3B8), fontSize = 9.sp, maxLines = 1)
    }
}

@Composable
fun ToolsFolderExpandedDialog(
    isOpen: Boolean,
    flashlightActive: Boolean,
    palette: LiquidGlassPalette,
    onOpenApp: (OsAppId) -> Unit,
    onToggleFlashlight: () -> Unit,
    onOpenAgent: () -> Unit,
    onOpenQuickSettings: () -> Unit,
    onDismiss: () -> Unit
) {
    if (!isOpen) return

    data class ExpandedTool(
        val label: String,
        val icon: ImageVector,
        val color: Color,
        val action: () -> Unit
    )

    val tools = listOf(
        ExpandedTool("Терминал", Icons.Default.Terminal, Color(0xFF0F172A)) { onDismiss(); onOpenApp(OsAppId.TERMINAL) },
        ExpandedTool("Редактор", Icons.Default.Edit, Color(0xFFEC4899)) { onDismiss(); onOpenApp(OsAppId.IMAGE_EDITOR) },
        ExpandedTool("Видео", Icons.Default.VideoCall, Color(0xFF0EA5E9)) { onDismiss(); onOpenApp(OsAppId.VIDEO_CALL) },
        ExpandedTool(
            if (flashlightActive) "Фенер (ON)" else "Фенер",
            Icons.Default.FlashlightOn,
            if (flashlightActive) Color(0xFFD97706) else Color(0xFFF59E0B)
        ) { onToggleFlashlight() },
        ExpandedTool("Osos Агент", Icons.Default.GraphicEq, Color(0xFF8B5CF6)) { onDismiss(); onOpenAgent() },
        ExpandedTool("Камера", Icons.Default.CameraAlt, Color(0xFFEA580C)) { onDismiss(); onOpenApp(OsAppId.CAMERA) },
        ExpandedTool("Файлове", Icons.Default.Folder, Color(0xFFEAB308)) { onDismiss(); onOpenApp(OsAppId.FILES) },
        ExpandedTool("Настройки", Icons.Default.Settings, Color(0xFF3B82F6)) { onDismiss(); onOpenApp(OsAppId.SETTINGS) },
        ExpandedTool("Control", Icons.Default.Bolt, Color(0xFF10B981)) { onDismiss(); onOpenQuickSettings() }
    )

    Box(
        modifier = Modifier
            .fillMaxSize()
            .background(Color(0xFF050A14).copy(alpha = 0.26f))
            .clickable { onDismiss() }
            .padding(horizontal = 16.dp, vertical = 20.dp),
        contentAlignment = Alignment.Center
    ) {
        Box(
            modifier = Modifier
                .widthIn(max = 420.dp)
                .fillMaxWidth()
                .liquidGlassSurface(
                    shape = RoundedCornerShape(28.dp),
                    opacity = 0.48f,
                    palette = palette,
                    borderWidth = 1.4.dp
                )
                .clickable(enabled = false) {}
                .padding(20.dp)
        ) {
            Column(modifier = Modifier.fillMaxWidth()) {
                Row(
                    modifier = Modifier.fillMaxWidth(),
                    horizontalArrangement = Arrangement.SpaceBetween,
                    verticalAlignment = Alignment.CenterVertically
                ) {
                    Text("Инструменти (Папка)", color = Color.White, fontSize = 17.sp, fontWeight = FontWeight.Bold)
                    IconButton(
                        onClick = onDismiss,
                        modifier = Modifier
                            .size(34.dp)
                            .liquidGlassButton(shape = RoundedCornerShape(10.dp))
                    ) {
                        Icon(Icons.Default.Close, contentDescription = "Затвори", tint = Color.White, modifier = Modifier.size(17.dp))
                    }
                }

                Spacer(modifier = Modifier.height(16.dp))

                Column(
                    modifier = Modifier.fillMaxWidth(),
                    verticalArrangement = Arrangement.spacedBy(14.dp)
                ) {
                    tools.chunked(3).forEach { row ->
                        Row(
                            modifier = Modifier.fillMaxWidth(),
                            horizontalArrangement = Arrangement.SpaceEvenly
                        ) {
                            row.forEach { tool ->
                                Column(
                                    modifier = Modifier
                                        .weight(1f)
                                        .clickable { tool.action() }
                                        .padding(vertical = 4.dp),
                                    horizontalAlignment = Alignment.CenterHorizontally
                                ) {
                                    Box(
                                        modifier = Modifier
                                            .size(58.dp)
                                            .clip(RoundedCornerShape(16.dp))
                                            .background(tool.color)
                                            .border(1.2.dp, Color.White.copy(alpha = 0.65f), RoundedCornerShape(16.dp)),
                                        contentAlignment = Alignment.Center
                                    ) {
                                        Icon(tool.icon, contentDescription = tool.label, tint = Color.White, modifier = Modifier.size(28.dp))
                                    }
                                    Spacer(modifier = Modifier.height(5.dp))
                                    Text(
                                        text = tool.label,
                                        color = Color.White,
                                        fontSize = 11.sp,
                                        fontWeight = FontWeight.Medium,
                                        maxLines = 1,
                                        overflow = TextOverflow.Ellipsis,
                                        textAlign = TextAlign.Center
                                    )
                                }
                            }
                        }
                    }
                }
            }
        }
    }
}

@Composable
fun MusicPlayerExpandedDialog(
    isOpen: Boolean,
    tracks: List<Pair<String, String>>,
    currentTrackIndex: Int,
    isPlaying: Boolean,
    musicProgress: Float,
    musicElapsedText: String,
    realMediaState: RealMediaState = RealMediaState(),
    palette: LiquidGlassPalette,
    onRequestMediaAccess: () -> Unit = {},
    onSelectTrack: (Int) -> Unit,
    onPlayPause: () -> Unit,
    onNext: () -> Unit,
    onPrev: () -> Unit,
    onDismiss: () -> Unit
) {
    if (!isOpen) return

    val activeTrack = tracks.getOrElse(currentTrackIndex) { tracks.first() }
    val showExternal = realMediaState.isExternalActive
    val displayTitle = if (showExternal) realMediaState.externalTitle else activeTrack.first
    val displayArtist = if (showExternal) realMediaState.externalArtist else activeTrack.second
    val activePlaying = if (showExternal) realMediaState.isExternalPlaying else isPlaying
    val activeProgress = if (showExternal) realMediaState.externalProgress else musicProgress
    val activeElapsed = if (showExternal) realMediaState.externalElapsedText else musicElapsedText

    val transition = rememberInfiniteTransition(label = "eq")
    val eqPulse by transition.animateFloat(
        initialValue = 0.3f,
        targetValue = 1.0f,
        animationSpec = infiniteRepeatable(tween(480), RepeatMode.Reverse),
        label = "eqPulse"
    )

    Box(
        modifier = Modifier
            .fillMaxSize()
            .background(Color(0xFF050A14).copy(alpha = 0.26f))
            .clickable { onDismiss() }
            .padding(horizontal = 16.dp, vertical = 20.dp),
        contentAlignment = Alignment.Center
    ) {
        Box(
            modifier = Modifier
                .widthIn(max = 430.dp)
                .fillMaxWidth()
                .liquidGlassSurface(
                    shape = RoundedCornerShape(28.dp),
                    opacity = 0.52f,
                    palette = palette,
                    borderWidth = 1.4.dp
                )
                .clickable(enabled = false) {}
                .padding(20.dp)
        ) {
            Column(
                modifier = Modifier.fillMaxWidth(),
                horizontalAlignment = Alignment.CenterHorizontally
            ) {
                Row(
                    modifier = Modifier.fillMaxWidth(),
                    horizontalArrangement = Arrangement.SpaceBetween,
                    verticalAlignment = Alignment.CenterVertically
                ) {
                    Column(modifier = Modifier.weight(1f)) {
                        Text(
                            text = if (showExternal) "От телефона (${realMediaState.externalAppName})" else "Osos Liquid Аудио",
                            color = Color.White,
                            fontSize = 15.sp,
                            fontWeight = FontWeight.Bold,
                            maxLines = 1,
                            overflow = TextOverflow.Ellipsis
                        )
                        Text(
                            text = if (showExternal) "Реална песен от телефона" else "Вграден аудио плеър",
                            color = if (showExternal) OsosEmerald else Color(0xFF94A3B8),
                            fontSize = 10.sp
                        )
                    }
                    IconButton(
                        onClick = onDismiss,
                        modifier = Modifier
                            .size(34.dp)
                            .liquidGlassButton(shape = RoundedCornerShape(10.dp))
                    ) {
                        Icon(Icons.Default.Close, contentDescription = "Затвори", tint = Color.White, modifier = Modifier.size(17.dp))
                    }
                }

                Spacer(modifier = Modifier.height(14.dp))

                Box(
                    modifier = Modifier
                        .size(86.dp)
                        .clip(RoundedCornerShape(22.dp))
                        .background(
                            if (showExternal) {
                                Brush.linearGradient(listOf(OsosEmerald, OsosCyan, Color(0xFF2563EB)))
                            } else {
                                Brush.linearGradient(listOf(LiquidAmberGold, Color(0xFFEC4899), Color(0xFF7C3AED)))
                            }
                        )
                        .border(1.4.dp, Color.White.copy(alpha = 0.7f), RoundedCornerShape(22.dp)),
                    contentAlignment = Alignment.Center
                ) {
                    Icon(Icons.Default.MusicNote, contentDescription = null, tint = Color.White, modifier = Modifier.size(40.dp))
                }

                Spacer(modifier = Modifier.height(10.dp))

                Text(
                    text = displayTitle,
                    color = Color.White,
                    fontSize = 17.sp,
                    fontWeight = FontWeight.Bold,
                    textAlign = TextAlign.Center,
                    maxLines = 2,
                    overflow = TextOverflow.Ellipsis
                )
                Text(
                    text = "$displayArtist • ${if (activePlaying) "Възпроизвеждане" else "Пауза"}",
                    color = if (showExternal) OsosEmerald else LiquidAmberGold,
                    fontSize = 11.sp,
                    maxLines = 1,
                    overflow = TextOverflow.Ellipsis
                )

                Spacer(modifier = Modifier.height(12.dp))

                // Equalizer & Progress
                Row(
                    modifier = Modifier.height(18.dp),
                    horizontalArrangement = Arrangement.spacedBy(4.dp),
                    verticalAlignment = Alignment.Bottom
                ) {
                    repeat(7) { i ->
                        val hFrac = if (activePlaying) ((eqPulse + (i % 3) * 0.25f) % 1.0f).coerceIn(0.25f, 1f) else 0.22f
                        Box(
                            modifier = Modifier
                                .width(5.dp)
                                .height((18 * hFrac).dp)
                                .clip(RoundedCornerShape(3.dp))
                                .background(if (showExternal) OsosEmerald else LiquidAmberGold)
                        )
                    }
                }

                Spacer(modifier = Modifier.height(10.dp))

                LinearProgressIndicator(
                    progress = { activeProgress },
                    modifier = Modifier
                        .fillMaxWidth()
                        .height(6.dp)
                        .clip(RoundedCornerShape(3.dp)),
                    color = if (showExternal) OsosEmerald else LiquidAmberGold,
                    trackColor = Color.White.copy(alpha = 0.16f)
                )
                Spacer(modifier = Modifier.height(4.dp))
                Text(activeElapsed, color = Color(0xFF94A3B8), fontSize = 10.sp, fontFamily = FontFamily.Monospace)

                Spacer(modifier = Modifier.height(12.dp))

                Row(
                    horizontalArrangement = Arrangement.spacedBy(18.dp),
                    verticalAlignment = Alignment.CenterVertically
                ) {
                    IconButton(
                        onClick = onPrev,
                        modifier = Modifier
                            .size(44.dp)
                            .liquidGlassButton(shape = RoundedCornerShape(14.dp))
                    ) {
                        Icon(Icons.Default.SkipPrevious, contentDescription = "Предишна", tint = Color.White, modifier = Modifier.size(24.dp))
                    }
                    IconButton(
                        onClick = onPlayPause,
                        modifier = Modifier
                            .size(54.dp)
                            .liquidGlassButton(
                                isSelected = true,
                                accent = if (showExternal) OsosEmerald else LiquidAmberGold,
                                shape = RoundedCornerShape(18.dp)
                            )
                    ) {
                        Icon(
                            imageVector = if (activePlaying) Icons.Default.Pause else Icons.Default.PlayArrow,
                            contentDescription = if (activePlaying) "Пауза" else "Пусни",
                            tint = Color.Black,
                            modifier = Modifier.size(30.dp)
                        )
                    }
                    IconButton(
                        onClick = onNext,
                        modifier = Modifier
                            .size(44.dp)
                            .liquidGlassButton(shape = RoundedCornerShape(14.dp))
                    ) {
                        Icon(Icons.Default.SkipNext, contentDescription = "Следваща", tint = Color.White, modifier = Modifier.size(24.dp))
                    }
                }

                if (!realMediaState.hasMediaAccessPermission) {
                    Spacer(modifier = Modifier.height(12.dp))
                    Button(
                        onClick = onRequestMediaAccess,
                        modifier = Modifier
                            .fillMaxWidth()
                            .height(42.dp)
                            .testTag("connect_real_phone_music_button"),
                        colors = ButtonDefaults.buttonColors(containerColor = OsosEmerald),
                        shape = RoundedCornerShape(12.dp)
                    ) {
                        Icon(Icons.Default.MusicNote, contentDescription = null, tint = Color.Black, modifier = Modifier.size(16.dp))
                        Spacer(modifier = Modifier.width(6.dp))
                        Text(
                            text = if (realMediaState.isAudioActiveWithoutAccess)
                                "Разреши показване на реалната песен"
                            else
                                "Свържи с реалния плеър на телефона",
                            color = Color.Black,
                            fontWeight = FontWeight.Bold,
                            fontSize = 11.sp
                        )
                    }
                }

                if (!showExternal) {
                    Spacer(modifier = Modifier.height(14.dp))
                    tracks.forEachIndexed { idx, (title, artist) ->
                        val isCur = idx == currentTrackIndex
                        Row(
                            modifier = Modifier
                                .fillMaxWidth()
                                .padding(vertical = 3.dp)
                                .liquidGlassButton(isSelected = isCur, accent = LiquidAmberGold, shape = RoundedCornerShape(12.dp))
                                .clickable { onSelectTrack(idx) }
                                .padding(horizontal = 12.dp, vertical = 9.dp),
                            horizontalArrangement = Arrangement.SpaceBetween,
                            verticalAlignment = Alignment.CenterVertically
                        ) {
                            Column {
                                Text(title, color = if (isCur) Color.Black else Color.White, fontSize = 12.sp, fontWeight = FontWeight.Bold)
                                Text(artist, color = if (isCur) Color(0xFF1E293B) else Color(0xFF94A3B8), fontSize = 10.sp)
                            }
                            if (isCur && isPlaying) {
                                Icon(Icons.Default.GraphicEq, contentDescription = null, tint = Color.Black, modifier = Modifier.size(16.dp))
                            }
                        }
                    }
                }
            }
        }
    }
}

@OptIn(ExperimentalLayoutApi::class)
@Composable
fun WeatherClockQuickDialog(
    isOpen: Boolean,
    settings: DesktopWidgetSettings,
    palette: LiquidGlassPalette,
    onUpdateSettings: (DesktopWidgetSettings) -> Unit,
    onOpenFullCustomizer: () -> Unit,
    onDismiss: () -> Unit
) {
    if (!isOpen) return

    val cities = listOf("София", "Пловдив", "Варна", "Бургас")
    val presets = listOf(
        "Слънчево" to "24°C",
        "Лека облачност" to "20°C",
        "Ясна нощ" to "17°C",
        "Дъжд" to "14°C"
    )

    Box(
        modifier = Modifier
            .fillMaxSize()
            .background(Color(0xFF050A14).copy(alpha = 0.26f))
            .clickable { onDismiss() }
            .padding(horizontal = 16.dp, vertical = 20.dp),
        contentAlignment = Alignment.Center
    ) {
        Box(
            modifier = Modifier
                .widthIn(max = 430.dp)
                .fillMaxWidth()
                .liquidGlassSurface(
                    shape = RoundedCornerShape(28.dp),
                    opacity = 0.50f,
                    palette = palette,
                    borderWidth = 1.4.dp
                )
                .clickable(enabled = false) {}
                .padding(20.dp)
        ) {
            Column(modifier = Modifier.fillMaxWidth()) {
                Row(
                    modifier = Modifier.fillMaxWidth(),
                    horizontalArrangement = Arrangement.SpaceBetween,
                    verticalAlignment = Alignment.CenterVertically
                ) {
                    Row(verticalAlignment = Alignment.CenterVertically) {
                        Icon(Icons.Default.WbSunny, contentDescription = null, tint = LiquidAmberGold, modifier = Modifier.size(22.dp))
                        Spacer(modifier = Modifier.width(8.dp))
                        Text("Време и Град", color = Color.White, fontSize = 16.sp, fontWeight = FontWeight.Bold)
                    }
                    IconButton(
                        onClick = onDismiss,
                        modifier = Modifier
                            .size(34.dp)
                            .liquidGlassButton(shape = RoundedCornerShape(10.dp))
                    ) {
                        Icon(Icons.Default.Close, contentDescription = "Затвори", tint = Color.White, modifier = Modifier.size(17.dp))
                    }
                }

                Spacer(modifier = Modifier.height(12.dp))

                Box(
                    modifier = Modifier
                        .fillMaxWidth()
                        .liquidGlassButton(shape = RoundedCornerShape(16.dp), opacity = 0.50f)
                        .padding(14.dp)
                ) {
                    Row(
                        modifier = Modifier.fillMaxWidth(),
                        horizontalArrangement = Arrangement.SpaceBetween,
                        verticalAlignment = Alignment.CenterVertically
                    ) {
                        Column {
                            Text(settings.weatherCity, color = Color.White, fontSize = 18.sp, fontWeight = FontWeight.Bold)
                            Text(settings.weatherCondition, color = LiquidAmberGold, fontSize = 12.sp)
                        }
                        Text(settings.weatherTemp, color = Color.White, fontSize = 30.sp, fontWeight = FontWeight.Black)
                    }
                }

                Spacer(modifier = Modifier.height(12.dp))
                Text("Избери град:", color = Color(0xFFCBD5E1), fontSize = 11.sp, fontWeight = FontWeight.SemiBold)
                Spacer(modifier = Modifier.height(6.dp))
                FlowRow(
                    modifier = Modifier.fillMaxWidth(),
                    horizontalArrangement = Arrangement.spacedBy(8.dp),
                    verticalArrangement = Arrangement.spacedBy(8.dp)
                ) {
                    cities.forEach { city ->
                        val isSel = settings.weatherCity == city
                        Box(
                            modifier = Modifier
                                .liquidGlassButton(isSelected = isSel, accent = LiquidAmberGold, shape = RoundedCornerShape(11.dp))
                                .clickable { onUpdateSettings(settings.copy(weatherCity = city)) }
                                .padding(horizontal = 12.dp, vertical = 7.dp)
                        ) {
                            Text(city, color = if (isSel) Color.Black else Color.White, fontSize = 11.sp, fontWeight = FontWeight.Bold)
                        }
                    }
                }

                Spacer(modifier = Modifier.height(12.dp))
                Text("Прогноза / Условия:", color = Color(0xFFCBD5E1), fontSize = 11.sp, fontWeight = FontWeight.SemiBold)
                Spacer(modifier = Modifier.height(6.dp))
                FlowRow(
                    modifier = Modifier.fillMaxWidth(),
                    horizontalArrangement = Arrangement.spacedBy(8.dp),
                    verticalArrangement = Arrangement.spacedBy(8.dp)
                ) {
                    presets.forEach { (cond, temp) ->
                        val isSel = settings.weatherCondition == cond
                        Box(
                            modifier = Modifier
                                .liquidGlassButton(isSelected = isSel, accent = OsosCyan, shape = RoundedCornerShape(11.dp))
                                .clickable { onUpdateSettings(settings.copy(weatherCondition = cond, weatherTemp = temp)) }
                                .padding(horizontal = 10.dp, vertical = 7.dp)
                        ) {
                            Text("$cond ($temp)", color = if (isSel) Color.Black else Color.White, fontSize = 11.sp, fontWeight = FontWeight.Bold)
                        }
                    }
                }

                Spacer(modifier = Modifier.height(14.dp))
                Button(
                    onClick = {
                        onDismiss()
                        onOpenFullCustomizer()
                    },
                    modifier = Modifier
                        .fillMaxWidth()
                        .height(46.dp),
                    colors = ButtonDefaults.buttonColors(containerColor = LiquidAmberGold),
                    shape = RoundedCornerShape(13.dp)
                ) {
                    Text("Още настройки за стил и часовник", color = Color.Black, fontWeight = FontWeight.Bold, fontSize = 12.sp)
                }
            }
        }
    }
}

@Composable
fun Drift1QuickDialog(
    isOpen: Boolean,
    kernelStats: KernelStats,
    palette: LiquidGlassPalette,
    onToggleDrift1: () -> Unit,
    onToggleTurbo: () -> Unit,
    onOpenSettings: () -> Unit,
    onDismiss: () -> Unit
) {
    if (!isOpen) return

    Box(
        modifier = Modifier
            .fillMaxSize()
            .background(Color(0xFF050A14).copy(alpha = 0.26f))
            .clickable { onDismiss() }
            .padding(horizontal = 16.dp, vertical = 20.dp),
        contentAlignment = Alignment.Center
    ) {
        Box(
            modifier = Modifier
                .widthIn(max = 430.dp)
                .fillMaxWidth()
                .liquidGlassSurface(
                    shape = RoundedCornerShape(28.dp),
                    opacity = 0.50f,
                    palette = palette,
                    borderWidth = 1.4.dp
                )
                .clickable(enabled = false) {}
                .padding(20.dp)
        ) {
            Column(modifier = Modifier.fillMaxWidth()) {
                Row(
                    modifier = Modifier.fillMaxWidth(),
                    horizontalArrangement = Arrangement.SpaceBetween,
                    verticalAlignment = Alignment.CenterVertically
                ) {
                    Row(verticalAlignment = Alignment.CenterVertically) {
                        Icon(Icons.Default.Memory, contentDescription = null, tint = OsosCyan, modifier = Modifier.size(22.dp))
                        Spacer(modifier = Modifier.width(8.dp))
                        Text("Drift 1.0 Engine & Shield", color = Color.White, fontSize = 16.sp, fontWeight = FontWeight.Bold)
                    }
                    IconButton(
                        onClick = onDismiss,
                        modifier = Modifier
                            .size(34.dp)
                            .liquidGlassButton(shape = RoundedCornerShape(10.dp))
                    ) {
                        Icon(Icons.Default.Close, contentDescription = "Затвори", tint = Color.White, modifier = Modifier.size(17.dp))
                    }
                }

                Spacer(modifier = Modifier.height(14.dp))

                Row(
                    modifier = Modifier
                        .fillMaxWidth()
                        .liquidGlassButton(shape = RoundedCornerShape(14.dp), opacity = 0.45f)
                        .padding(horizontal = 12.dp, vertical = 10.dp),
                    horizontalArrangement = Arrangement.SpaceBetween,
                    verticalAlignment = Alignment.CenterVertically
                ) {
                    Column(modifier = Modifier.weight(1f)) {
                        Text("Drift 1.0 Подсистема", color = Color.White, fontSize = 13.sp, fontWeight = FontWeight.Bold)
                        Text("Нативно ядро (Без Android • 0% AI)", color = OsosEmerald, fontSize = 10.sp)
                    }
                    Switch(
                        checked = kernelStats.drift1Enabled,
                        onCheckedChange = { onToggleDrift1() },
                        colors = SwitchDefaults.colors(checkedThumbColor = Color.Black, checkedTrackColor = LiquidAmberGold)
                    )
                }

                Spacer(modifier = Modifier.height(8.dp))

                Row(
                    modifier = Modifier
                        .fillMaxWidth()
                        .liquidGlassButton(shape = RoundedCornerShape(14.dp), opacity = 0.45f)
                        .padding(horizontal = 12.dp, vertical = 10.dp),
                    horizontalArrangement = Arrangement.SpaceBetween,
                    verticalAlignment = Alignment.CenterVertically
                ) {
                    Column(modifier = Modifier.weight(1f)) {
                        Text("Turbo Boost (4.20 GHz)", color = Color.White, fontSize = 13.sp, fontWeight = FontWeight.Bold)
                        Text("Текуща честота: ${kernelStats.cpuFrequency}", color = OsosCyan, fontSize = 10.sp)
                    }
                    Switch(
                        checked = kernelStats.turboMode,
                        onCheckedChange = { onToggleTurbo() },
                        colors = SwitchDefaults.colors(checkedThumbColor = Color.Black, checkedTrackColor = OsosCyan)
                    )
                }

                Spacer(modifier = Modifier.height(10.dp))

                Row(
                    modifier = Modifier
                        .fillMaxWidth()
                        .liquidGlassButton(shape = RoundedCornerShape(14.dp), opacity = 0.40f)
                        .padding(12.dp),
                    verticalAlignment = Alignment.CenterVertically
                ) {
                    Icon(Icons.Default.Shield, contentDescription = null, tint = OsosEmerald, modifier = Modifier.size(18.dp))
                    Spacer(modifier = Modifier.width(8.dp))
                    Text("Osos Shield v2.0 е активен и криптира всички сензори.", color = Color(0xFFCBD5E1), fontSize = 11.sp)
                }

                Spacer(modifier = Modifier.height(14.dp))
                Button(
                    onClick = {
                        onDismiss()
                        onOpenSettings()
                    },
                    modifier = Modifier
                        .fillMaxWidth()
                        .height(46.dp),
                    colors = ButtonDefaults.buttonColors(containerColor = LiquidAmberGold),
                    shape = RoundedCornerShape(13.dp)
                ) {
                    Text("Отвори системни настройки", color = Color.Black, fontWeight = FontWeight.Bold, fontSize = 12.sp)
                }
            }
        }
    }
}
