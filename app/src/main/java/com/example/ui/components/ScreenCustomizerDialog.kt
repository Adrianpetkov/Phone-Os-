package com.example.ui.components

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
import androidx.compose.material.icons.filled.Apps
import androidx.compose.material.icons.filled.BatteryChargingFull
import androidx.compose.material.icons.filled.CalendarToday
import androidx.compose.material.icons.filled.Check
import androidx.compose.material.icons.filled.Close
import androidx.compose.material.icons.filled.DirectionsWalk
import androidx.compose.material.icons.filled.FormatPaint
import androidx.compose.material.icons.filled.MusicNote
import androidx.compose.material.icons.filled.Wallpaper
import androidx.compose.material.icons.filled.WbSunny
import androidx.compose.material3.Button
import androidx.compose.material3.ButtonDefaults
import androidx.compose.material3.Icon
import androidx.compose.material3.IconButton
import androidx.compose.material3.OutlinedTextField
import androidx.compose.material3.OutlinedTextFieldDefaults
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
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.vector.ImageVector
import androidx.compose.ui.text.font.FontFamily
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import androidx.compose.ui.window.Dialog
import com.example.model.DesktopWidgetSettings
import com.example.ui.theme.LiquidAmberGold
import com.example.ui.theme.OsosCyan
import com.example.ui.theme.getLiquidGlassPalette
import com.example.ui.theme.liquidGlassButton
import com.example.ui.theme.liquidGlassSurface

/**
 * V2.3 Liquid Origin Screen Personalizer.
 * Customize OriginOS 6 wallpaper, Bento widgets (Tools, Steps, Music, Weather), and clock style.
 */
@OptIn(ExperimentalLayoutApi::class)
@Composable
fun ScreenCustomizerDialog(
    isOpen: Boolean,
    settings: DesktopWidgetSettings,
    onSaveSettings: (DesktopWidgetSettings) -> Unit,
    onDismiss: () -> Unit
) {
    if (!isOpen) return

    var showWeather by remember(settings) { mutableStateOf(settings.showWeatherWidget) }
    var showClock by remember(settings) { mutableStateOf(settings.showClockWidget) }
    var selectedClockStyle by remember(settings) { mutableStateOf(settings.clockStyle) }
    var showBattery by remember(settings) { mutableStateOf(settings.showBatteryWidget) }
    var showDate by remember(settings) { mutableStateOf(settings.showDateWidget) }
    var showTools by remember(settings) { mutableStateOf(settings.showToolsFolderWidget) }
    var showSteps by remember(settings) { mutableStateOf(settings.showStepsWidget) }
    var showMusic by remember(settings) { mutableStateOf(settings.showMusicWidget) }
    var wallpaperTheme by remember(settings) { mutableStateOf(settings.wallpaperTheme) }
    var weatherCity by remember(settings) { mutableStateOf(settings.weatherCity) }
    var enableOneFingerJiggle by remember(settings) { mutableStateOf(settings.enableOneFingerJiggle) }

    val palette = getLiquidGlassPalette("Liquid Amber")

    val clockStyles = listOf(
        "iOS Стил (12:38)" to "Origin / Apple чист шрифт",
        "Неон Кибер" to "Светещ Liquid Glass дисплей",
        "Минимален" to "Изчистен модерен стил",
        "Класически Osos" to "Моноширинен терминал"
    )

    val wallpapers = listOf(
        "Liquid Amber" to Color(0xFFFFB74D),
        "Origin Aurora" to Color(0xFFF472B6),
        "Cyber Glass" to OsosCyan,
        "Classic Osos" to Color(0xFF818CF8)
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
                // Header
                Row(
                    modifier = Modifier.fillMaxWidth(),
                    horizontalArrangement = Arrangement.SpaceBetween,
                    verticalAlignment = Alignment.CenterVertically
                ) {
                    Row(verticalAlignment = Alignment.CenterVertically) {
                        Box(
                            modifier = Modifier
                                .size(38.dp)
                                .liquidGlassButton(isSelected = true, accent = LiquidAmberGold, shape = RoundedCornerShape(12.dp)),
                            contentAlignment = Alignment.Center
                        ) {
                            Icon(
                                imageVector = Icons.Default.FormatPaint,
                                contentDescription = null,
                                tint = Color.Black,
                                modifier = Modifier.size(20.dp)
                            )
                        }
                        Spacer(modifier = Modifier.width(10.dp))
                        Column {
                            Text(
                                text = "Персонализация V2.3",
                                color = Color.White,
                                fontSize = 16.sp,
                                fontWeight = FontWeight.Bold
                            )
                            Text(
                                text = "Liquid Origin UI • Задръж икона за местене",
                                color = LiquidAmberGold,
                                fontSize = 10.sp,
                                fontFamily = FontFamily.Monospace
                            )
                        }
                    }

                    IconButton(
                        onClick = onDismiss,
                        modifier = Modifier
                            .size(32.dp)
                            .liquidGlassButton(isSelected = false, shape = RoundedCornerShape(10.dp))
                    ) {
                        Icon(
                            imageVector = Icons.Default.Close,
                            contentDescription = "Затвори",
                            tint = Color.White,
                            modifier = Modifier.size(16.dp)
                        )
                    }
                }

                Spacer(modifier = Modifier.height(16.dp))

                // Wallpaper Theme Selector
                Row(verticalAlignment = Alignment.CenterVertically) {
                    Icon(
                        imageVector = Icons.Default.Wallpaper,
                        contentDescription = null,
                        tint = LiquidAmberGold,
                        modifier = Modifier.size(16.dp)
                    )
                    Spacer(modifier = Modifier.width(6.dp))
                    Text(
                        text = "Тапет и Liquid светлина:",
                        color = Color(0xFFE2E8F0),
                        fontSize = 12.sp,
                        fontWeight = FontWeight.Bold
                    )
                }

                Spacer(modifier = Modifier.height(8.dp))

                FlowRow(
                    modifier = Modifier.fillMaxWidth(),
                    horizontalArrangement = Arrangement.spacedBy(8.dp),
                    verticalArrangement = Arrangement.spacedBy(8.dp)
                ) {
                    wallpapers.forEach { (name, color) ->
                        val isSel = wallpaperTheme == name
                        Row(
                            verticalAlignment = Alignment.CenterVertically,
                            modifier = Modifier
                                .liquidGlassButton(isSelected = isSel, accent = color, shape = RoundedCornerShape(12.dp))
                                .clickable { wallpaperTheme = name }
                                .padding(horizontal = 10.dp, vertical = 8.dp)
                        ) {
                            Box(
                                modifier = Modifier
                                    .size(12.dp)
                                    .clip(RoundedCornerShape(4.dp))
                                    .background(color)
                            )
                            Spacer(modifier = Modifier.width(6.dp))
                            Text(
                                text = name,
                                color = if (isSel) Color.Black else Color.White,
                                fontSize = 11.sp,
                                fontWeight = FontWeight.Bold
                            )
                        }
                    }
                }

                Spacer(modifier = Modifier.height(16.dp))

                // Clock Style Selector
                Text(
                    text = "Стил на часовника:",
                    color = Color(0xFFE2E8F0),
                    fontSize = 12.sp,
                    fontWeight = FontWeight.Bold
                )

                Spacer(modifier = Modifier.height(8.dp))

                clockStyles.forEach { (style, desc) ->
                    val isSel = selectedClockStyle == style
                    Row(
                        modifier = Modifier
                            .fillMaxWidth()
                            .padding(vertical = 3.dp)
                            .liquidGlassButton(isSelected = isSel, accent = OsosCyan, shape = RoundedCornerShape(14.dp))
                            .clickable { selectedClockStyle = style }
                            .padding(horizontal = 12.dp, vertical = 10.dp),
                        horizontalArrangement = Arrangement.SpaceBetween,
                        verticalAlignment = Alignment.CenterVertically
                    ) {
                        Column {
                            Text(
                                text = style,
                                color = if (isSel) Color.Black else Color.White,
                                fontSize = 13.sp,
                                fontWeight = FontWeight.Bold
                            )
                            Text(
                                text = desc,
                                color = if (isSel) Color(0xFF0F172A) else Color(0xFF94A3B8),
                                fontSize = 10.sp
                            )
                        }
                        if (isSel) {
                            Icon(
                                imageVector = Icons.Default.Check,
                                contentDescription = null,
                                tint = Color.Black,
                                modifier = Modifier.size(18.dp)
                            )
                        }
                    }
                }

                Spacer(modifier = Modifier.height(14.dp))

                // Bento Widgets & Elements
                Text(
                    text = "Origin Bento уиджети на екрана:",
                    color = Color(0xFFE2E8F0),
                    fontSize = 12.sp,
                    fontWeight = FontWeight.Bold
                )

                Spacer(modifier = Modifier.height(8.dp))

                WidgetToggleRow(
                    icon = Icons.Default.Apps,
                    label = "Папка Инструменти (3x3)",
                    sublabel = "Бързи квадратни икони директно на екрана",
                    checked = showTools,
                    onCheckedChange = { showTools = it }
                )

                WidgetToggleRow(
                    icon = Icons.Default.DirectionsWalk,
                    label = "Уиджет Стъпки Днес",
                    sublabel = "Жива графика на активността (Origin стил)",
                    checked = showSteps,
                    onCheckedChange = { showSteps = it }
                )

                WidgetToggleRow(
                    icon = Icons.Default.MusicNote,
                    label = "Музикален Liquid Плеър",
                    sublabel = "Компактен стъклен плеър с управление",
                    checked = showMusic,
                    onCheckedChange = { showMusic = it }
                )

                WidgetToggleRow(
                    icon = Icons.Default.WbSunny,
                    label = "Време и Градуси",
                    sublabel = "Температура (${settings.weatherTemp}) и локация",
                    checked = showWeather,
                    onCheckedChange = { showWeather = it }
                )

                WidgetToggleRow(
                    icon = Icons.Default.BatteryChargingFull,
                    label = "Drift 1 & Shield статус",
                    sublabel = "Системна лента под часовника",
                    checked = showBattery,
                    onCheckedChange = { showBattery = it }
                )

                WidgetToggleRow(
                    icon = Icons.Default.CalendarToday,
                    label = "Дата и ден",
                    sublabel = "Изписана дата под големия часовник",
                    checked = showDate,
                    onCheckedChange = { showDate = it }
                )

                WidgetToggleRow(
                    icon = Icons.Default.Apps,
                    label = "Затрепти с един пръст (Приложения)",
                    sublabel = "Подразбиране: изключена • Трептене и 1-пръст местене",
                    checked = enableOneFingerJiggle,
                    onCheckedChange = { enableOneFingerJiggle = it }
                )

                if (showWeather) {
                    Spacer(modifier = Modifier.height(10.dp))
                    OutlinedTextField(
                        value = weatherCity,
                        onValueChange = { weatherCity = it },
                        label = { Text("Град за времето", color = Color(0xFFCBD5E1), fontSize = 11.sp) },
                        singleLine = true,
                        modifier = Modifier.fillMaxWidth(),
                        colors = OutlinedTextFieldDefaults.colors(
                            focusedTextColor = Color.White,
                            unfocusedTextColor = Color.White,
                            focusedBorderColor = LiquidAmberGold,
                            unfocusedBorderColor = Color.White.copy(alpha = 0.25f),
                            focusedContainerColor = Color.White.copy(alpha = 0.08f),
                            unfocusedContainerColor = Color.White.copy(alpha = 0.05f)
                        ),
                        shape = RoundedCornerShape(14.dp)
                    )
                }

                Spacer(modifier = Modifier.height(18.dp))

                Button(
                    onClick = {
                        val newSettings = settings.copy(
                            showWeatherWidget = showWeather,
                            showClockWidget = showClock,
                            clockStyle = selectedClockStyle,
                            showBatteryWidget = showBattery,
                            showDateWidget = showDate,
                            showToolsFolderWidget = showTools,
                            showStepsWidget = showSteps,
                            showMusicWidget = showMusic,
                            wallpaperTheme = wallpaperTheme,
                            weatherCity = if (weatherCity.trim().isNotEmpty()) weatherCity.trim() else "София",
                            enableOneFingerJiggle = enableOneFingerJiggle
                        )
                        onSaveSettings(newSettings)
                        onDismiss()
                    },
                    modifier = Modifier
                        .fillMaxWidth()
                        .height(48.dp),
                    colors = ButtonDefaults.buttonColors(
                        containerColor = LiquidAmberGold,
                        contentColor = Color.Black
                    ),
                    shape = RoundedCornerShape(14.dp)
                ) {
                    Text(
                        text = "Приложи Liquid Glass",
                        fontSize = 13.sp,
                        fontWeight = FontWeight.Bold
                    )
                }
            }
        }
    }
}

@Composable
private fun WidgetToggleRow(
    icon: ImageVector,
    label: String,
    sublabel: String,
    checked: Boolean,
    onCheckedChange: (Boolean) -> Unit
) {
    Row(
        modifier = Modifier
            .fillMaxWidth()
            .padding(vertical = 4.dp)
            .liquidGlassButton(isSelected = false, shape = RoundedCornerShape(14.dp))
            .padding(horizontal = 12.dp, vertical = 8.dp),
        horizontalArrangement = Arrangement.SpaceBetween,
        verticalAlignment = Alignment.CenterVertically
    ) {
        Row(
            verticalAlignment = Alignment.CenterVertically,
            modifier = Modifier.weight(1f)
        ) {
            Icon(
                imageVector = icon,
                contentDescription = null,
                tint = if (checked) LiquidAmberGold else Color(0xFF94A3B8),
                modifier = Modifier.size(20.dp)
            )
            Spacer(modifier = Modifier.width(10.dp))
            Column {
                Text(
                    text = label,
                    color = Color.White,
                    fontSize = 12.sp,
                    fontWeight = FontWeight.Bold
                )
                Text(
                    text = sublabel,
                    color = Color(0xFF94A3B8),
                    fontSize = 10.sp
                )
            }
        }
        Switch(
            checked = checked,
            onCheckedChange = onCheckedChange,
            colors = SwitchDefaults.colors(
                checkedThumbColor = Color.Black,
                checkedTrackColor = LiquidAmberGold
            )
        )
    }
}
