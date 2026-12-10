package com.example.ui.desktop

import androidx.activity.compose.BackHandler
import androidx.compose.animation.AnimatedVisibility
import androidx.compose.animation.core.LinearEasing
import androidx.compose.animation.core.RepeatMode
import androidx.compose.animation.core.Spring
import androidx.compose.animation.core.animateDpAsState
import androidx.compose.animation.core.animateFloat
import androidx.compose.animation.core.animateFloatAsState
import androidx.compose.animation.core.infiniteRepeatable
import androidx.compose.animation.core.rememberInfiniteTransition
import androidx.compose.animation.core.spring
import androidx.compose.animation.core.tween
import androidx.compose.animation.expandVertically
import androidx.compose.animation.fadeIn
import androidx.compose.animation.fadeOut
import androidx.compose.animation.shrinkVertically
import androidx.compose.ui.draw.blur
import androidx.compose.foundation.Canvas
import androidx.compose.foundation.Image
import androidx.compose.foundation.background
import androidx.compose.foundation.border
import androidx.compose.foundation.clickable
import androidx.compose.foundation.gestures.detectDragGestures
import androidx.compose.foundation.gestures.detectDragGesturesAfterLongPress
import androidx.compose.foundation.gestures.detectTapGestures
import androidx.compose.foundation.horizontalScroll
import androidx.compose.foundation.interaction.MutableInteractionSource
import androidx.compose.foundation.interaction.collectIsPressedAsState
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.PaddingValues
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.pager.HorizontalPager
import androidx.compose.foundation.pager.rememberPagerState
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.Apps
import androidx.compose.material.icons.filled.Bolt
import androidx.compose.material.icons.filled.CameraAlt
import androidx.compose.material.icons.filled.Clear
import androidx.compose.material.icons.filled.Collections
import androidx.compose.material.icons.filled.DirectionsWalk
import androidx.compose.material.icons.filled.DragIndicator
import androidx.compose.material.icons.filled.Edit
import androidx.compose.material.icons.filled.FlashlightOn
import androidx.compose.material.icons.filled.Folder
import androidx.compose.material.icons.filled.GraphicEq
import androidx.compose.material.icons.filled.LocationOn
import androidx.compose.material.icons.filled.Memory
import androidx.compose.material.icons.filled.MusicNote
import androidx.compose.material.icons.filled.NoteAlt
import androidx.compose.material.icons.filled.Palette
import androidx.compose.material.icons.filled.Pause
import androidx.compose.material.icons.filled.PhoneAndroid
import androidx.compose.material.icons.filled.PlayArrow
import androidx.compose.material.icons.filled.Search
import androidx.compose.material.icons.filled.Settings
import androidx.compose.material.icons.filled.SkipNext
import androidx.compose.material.icons.filled.SkipPrevious
import androidx.compose.material.icons.filled.Terminal
import androidx.compose.material.icons.filled.VideoCall
import androidx.compose.material.icons.filled.WbSunny
import androidx.compose.material3.Icon
import androidx.compose.material3.IconButton
import androidx.compose.material3.OutlinedTextField
import androidx.compose.material3.OutlinedTextFieldDefaults
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableIntStateOf
import androidx.compose.runtime.mutableStateMapOf
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.rememberCoroutineScope
import androidx.compose.runtime.rememberUpdatedState
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.draw.shadow
import androidx.compose.ui.geometry.CornerRadius
import androidx.compose.ui.geometry.Offset
import androidx.compose.ui.geometry.Rect
import androidx.compose.ui.geometry.Size
import androidx.compose.ui.graphics.Brush
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.asImageBitmap
import androidx.compose.ui.graphics.graphicsLayer
import androidx.compose.ui.graphics.vector.ImageVector
import androidx.compose.ui.hapticfeedback.HapticFeedbackType
import androidx.compose.ui.input.pointer.pointerInput
import androidx.compose.ui.layout.ContentScale
import androidx.compose.ui.layout.boundsInRoot
import androidx.compose.ui.layout.onGloballyPositioned
import androidx.compose.ui.platform.LocalHapticFeedback
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.text.font.FontFamily
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import androidx.compose.ui.zIndex
import com.example.model.DesktopWidgetSettings
import com.example.model.InstalledAppInfo
import com.example.model.KernelStats
import com.example.model.OsAppId
import com.example.model.RealMediaState
import com.example.model.StepsState
import com.example.ui.components.Drift1QuickDialog
import com.example.ui.components.MusicPlayerExpandedDialog
import com.example.ui.components.ScreenCustomizerDialog
import com.example.ui.components.StepsDashboardDialog
import com.example.ui.components.ToolsFolderExpandedDialog
import com.example.ui.components.WeatherClockQuickDialog
import com.example.ui.theme.LiquidAmberGold
import com.example.ui.theme.LiquidIceBlue
import com.example.ui.theme.OriginLiquidWallpaper
import com.example.ui.theme.OsosCyan
import com.example.ui.theme.OsosEmerald
import com.example.ui.theme.getLiquidGlassPalette
import com.example.ui.theme.liquidGlassButton
import com.example.ui.theme.liquidGlassSurface
import kotlinx.coroutines.delay
import kotlinx.coroutines.launch

sealed class DesktopAppItem {
    abstract val key: String
    abstract val label: String

    data class OsosApp(
        val appId: OsAppId,
        val icon: ImageVector,
        val gradientTop: Color,
        val gradientBottom: Color,
        val iconColor: Color,
        val isDockApp: Boolean = false
    ) : DesktopAppItem() {
        override val key: String = appId.name
        override val label: String = appId.title
    }

    data class PhoneApp(
        val appInfo: InstalledAppInfo
    ) : DesktopAppItem() {
        override val key: String = appInfo.packageName
        override val label: String = appInfo.label
    }
}

private data class DemoTrack(val title: String, val artist: String)

private val LOCAL_TRACKS = listOf(
    DemoTrack("Smooth at Origin", "Osos Studio Audio"),
    DemoTrack("Weight of the World", "Drift 1 Acoustics"),
    DemoTrack("Liquid Horizon", "MicroKernel Synth")
)

@Composable
fun OsosDesktopScreen(
    kernelStats: KernelStats,
    installedPhoneApps: List<InstalledAppInfo> = emptyList(),
    widgetSettings: DesktopWidgetSettings = DesktopWidgetSettings(),
    appOrderKeys: List<String> = emptyList(),
    stepsCount: Int = 0,
    stepsState: StepsState = StepsState(),
    flashlightActive: Boolean = false,
    isMusicPlaying: Boolean = false,
    currentTrackIndex: Int = 0,
    musicProgress: Float = 0.18f,
    musicElapsedText: String = "00:31 / 02:45",
    realMediaState: RealMediaState = RealMediaState(),
    onRequestMediaAccess: () -> Unit = {},
    onUpdateWidgetSettings: (DesktopWidgetSettings) -> Unit = {},
    onUpdateAppOrder: (List<String>) -> Unit = {},
    onToggleMusicPlayPause: () -> Unit = {},
    onSelectTrack: (Int) -> Unit = {},
    onNextTrack: () -> Unit = {},
    onPrevTrack: () -> Unit = {},
    onAddSteps: (Int) -> Unit = {},
    onResetSteps: () -> Unit = {},
    onSetDailyStepGoal: (Int) -> Unit = {},
    onRefreshStepSensor: () -> Unit = {},
    onToggleDrift1: () -> Unit = {},
    onToggleTurboMode: () -> Unit = {},
    onToggleFlashlight: () -> Unit = {},
    onDoubleTap: () -> Unit = {},
    onOpenApp: (OsAppId) -> Unit,
    onLaunchPhoneApp: (String) -> Unit = {},
    onOpenAgent: () -> Unit = {},
    onOpenQuickSettings: () -> Unit
) {
    var currentTime by remember { mutableStateOf("") }
    var currentDate by remember { mutableStateOf("") }
    var isCustomizerOpen by remember { mutableStateOf(false) }
    var isStepsDialogOpen by remember { mutableStateOf(false) }
    var isToolsExpandedOpen by remember { mutableStateOf(false) }
    var isMusicExpandedOpen by remember { mutableStateOf(false) }
    var isWeatherDialogOpen by remember { mutableStateOf(false) }
    var isDriftDialogOpen by remember { mutableStateOf(false) }

    // Section filtering: 0 = All, 1 = Osos OS, 2 = Phone Apps
    var selectedSection by remember { mutableIntStateOf(0) }
    var searchQuery by remember { mutableStateOf("") }
    var isSearchVisible by remember { mutableStateOf(false) }

    // Drag-and-drop & 1-finger Jiggle icon reordering state
    var draggedKey by remember { mutableStateOf<String?>(null) }
    var dragStartRoot by remember { mutableStateOf(Offset.Zero) }
    var dragDelta by remember { mutableStateOf(Offset.Zero) }
    val cellBounds = remember { mutableStateMapOf<String, Rect>() }
    var isJiggleEditMode by remember { mutableStateOf(false) }
    var prevJiggleSetting by remember { mutableStateOf(widgetSettings.enableOneFingerJiggle) }

    LaunchedEffect(widgetSettings.enableOneFingerJiggle) {
        if (widgetSettings.enableOneFingerJiggle && !prevJiggleSetting) {
            isJiggleEditMode = true
        } else if (!widgetSettings.enableOneFingerJiggle) {
            isJiggleEditMode = false
        }
        prevJiggleSetting = widgetSettings.enableOneFingerJiggle
    }

    val isJigglingActive = widgetSettings.enableOneFingerJiggle && (isJiggleEditMode || draggedKey != null)
    val jiggleTransition = rememberInfiniteTransition(label = "desktop_jiggle_phase")
    val jigglePhase by jiggleTransition.animateFloat(
        initialValue = 0f,
        targetValue = (Math.PI * 2.0).toFloat(),
        animationSpec = infiniteRepeatable(
            animation = tween(durationMillis = 280, easing = LinearEasing),
            repeatMode = RepeatMode.Restart
        ),
        label = "jiggle_angle_phase"
    )

    val haptic = LocalHapticFeedback.current
    val coroutineScope = rememberCoroutineScope()
    val glassPalette = remember(widgetSettings.wallpaperTheme) {
        getLiquidGlassPalette(
            when (widgetSettings.wallpaperTheme) {
                "Cyber Glass" -> "Cyber Cyan"
                "Origin Aurora" -> "Violet Origin"
                else -> "Liquid Amber"
            }
        )
    }

    LaunchedEffect(searchQuery) {
        val trimmed = searchQuery.trim().lowercase(java.util.Locale.getDefault())
        if (trimmed == "hi osos agent" || trimmed == "hello osos agent" || trimmed == "agent" || trimmed == "здравей osos agent") {
            onOpenAgent()
            searchQuery = ""
        }
    }

    LaunchedEffect(Unit) {
        while (true) {
            currentTime = com.example.util.OsosTimeUtils.getDeviceTime("HH:mm")
            currentDate = com.example.util.OsosTimeUtils.getDeviceTime("EEE, d MMM")
            delay(1000)
        }
    }

    val ososApps = remember {
        listOf(
            DesktopAppItem.OsosApp(OsAppId.SETTINGS, Icons.Default.Settings, Color(0xFF475569), Color(0xFF1E293B), Color.White, true),
            DesktopAppItem.OsosApp(OsAppId.FILES, Icons.Default.Folder, Color(0xFFFBBF24), Color(0xFFD97706), Color.White, true),
            DesktopAppItem.OsosApp(OsAppId.CAMERA, Icons.Default.CameraAlt, Color(0xFF334155), Color(0xFF0F172A), Color(0xFF7DD3FC), true),
            DesktopAppItem.OsosApp(OsAppId.GALLERY, Icons.Default.Collections, Color(0xFF34D399), Color(0xFF059669), Color.White),
            DesktopAppItem.OsosApp(OsAppId.NOTES, Icons.Default.NoteAlt, Color(0xFFFDE047), Color(0xFFEAB308), Color(0xFF422006)),
            DesktopAppItem.OsosApp(OsAppId.IMAGE_EDITOR, Icons.Default.Edit, Color(0xFFF472B6), Color(0xFF9333EA), Color.White),
            DesktopAppItem.OsosApp(OsAppId.VIDEO_CALL, Icons.Default.VideoCall, Color(0xFF38BDF8), Color(0xFF0284C7), Color.White, true),
            DesktopAppItem.OsosApp(OsAppId.TERMINAL, Icons.Default.Terminal, Color(0xFF1E293B), Color(0xFF090D16), OsosCyan)
        )
    }

    val phoneAppItems = remember(installedPhoneApps) {
        installedPhoneApps.map { DesktopAppItem.PhoneApp(it) }
    }

    // Apply custom user drag-and-drop ordering across ALL icons
    val orderedCombinedApps = remember(selectedSection, ososApps, phoneAppItems, appOrderKeys) {
        val baseList = when (selectedSection) {
            1 -> ososApps
            2 -> phoneAppItems
            else -> ososApps + phoneAppItems
        }
        if (appOrderKeys.isEmpty()) {
            baseList
        } else {
            val rankMap = appOrderKeys.withIndex().associate { it.value to it.index }
            baseList.sortedWith(compareBy({ rankMap[it.key] ?: Int.MAX_VALUE }))
        }
    }
    val latestOrderedApps by rememberUpdatedState(orderedCombinedApps)

    val filteredApps = remember(orderedCombinedApps, searchQuery) {
        if (searchQuery.isBlank()) {
            orderedCombinedApps
        } else {
            val q = searchQuery.trim().lowercase()
            orderedCombinedApps.filter { it.label.lowercase().contains(q) }
        }
    }

    // Show 8 apps per page on Page 0 when Bento widgets are visible, or 16 when hidden
    val hasBentoWidgets = widgetSettings.showToolsFolderWidget || widgetSettings.showStepsWidget || widgetSettings.showMusicWidget
    val pageSize = if (hasBentoWidgets) 8 else 12
    val pages = remember(filteredApps, pageSize) {
        val chunked = filteredApps.chunked(pageSize)
        if (chunked.isEmpty()) listOf(emptyList()) else chunked
    }

    val pagerState = rememberPagerState(
        initialPage = 0,
        pageCount = { pages.size.coerceAtLeast(1) }
    )

    LaunchedEffect(selectedSection, searchQuery) {
        if (pagerState.currentPage != 0) {
            pagerState.scrollToPage(0)
        }
    }

    val isAnyDesktopDialogOpen = isCustomizerOpen || isStepsDialogOpen || isToolsExpandedOpen || isMusicExpandedOpen || isWeatherDialogOpen || isDriftDialogOpen
    val desktopModalBlur by animateDpAsState(
        targetValue = if (isAnyDesktopDialogOpen) 28.dp else 0.dp,
        animationSpec = tween(170),
        label = "desktop_modal_blur"
    )

    BackHandler(enabled = isAnyDesktopDialogOpen || isJiggleEditMode) {
        if (isAnyDesktopDialogOpen) {
            isCustomizerOpen = false
            isStepsDialogOpen = false
            isToolsExpandedOpen = false
            isMusicExpandedOpen = false
            isWeatherDialogOpen = false
            isDriftDialogOpen = false
        } else {
            isJiggleEditMode = false
        }
    }

    Box(modifier = Modifier.fillMaxSize()) {
        Box(
            modifier = Modifier
                .fillMaxSize()
                .blur(desktopModalBlur)
        ) {
            // Luminous OriginOS 6 Depth Wallpaper
            OriginLiquidWallpaper(theme = widgetSettings.wallpaperTheme)

            // Double-Tap layer for Apple Liquid Dynamic Island
            Box(
                modifier = Modifier
                    .fillMaxSize()
                    .pointerInput(Unit) {
                        detectTapGestures(onDoubleTap = { onDoubleTap() })
                    }
            )

            Column(
                modifier = Modifier
                    .fillMaxSize()
                    .padding(horizontal = 14.dp, vertical = 4.dp),
                verticalArrangement = Arrangement.SpaceBetween
            ) {
            // Top Controls & OriginOS 6 Hero Clock + Weather Header
            Column(
                modifier = Modifier.fillMaxWidth(),
                horizontalAlignment = Alignment.CenterHorizontally
            ) {
                // Sleek Action & Section Filter Bar
                Row(
                    modifier = Modifier.fillMaxWidth(),
                    horizontalArrangement = Arrangement.SpaceBetween,
                    verticalAlignment = Alignment.CenterVertically
                ) {
                    Row(
                        modifier = Modifier
                            .weight(1f, fill = false)
                            .horizontalScroll(rememberScrollState()),
                        horizontalArrangement = Arrangement.spacedBy(6.dp),
                        verticalAlignment = Alignment.CenterVertically
                    ) {
                        DesktopSectionPill(
                            label = "Всички (${ososApps.size + phoneAppItems.size})",
                            isSelected = selectedSection == 0,
                            icon = Icons.Default.Apps,
                            onClick = { selectedSection = 0 }
                        )
                        DesktopSectionPill(
                            label = "Osos",
                            isSelected = selectedSection == 1,
                            icon = Icons.Default.Bolt,
                            onClick = { selectedSection = 1 }
                        )
                        DesktopSectionPill(
                            label = "Телефон (${phoneAppItems.size})",
                            isSelected = selectedSection == 2,
                            icon = Icons.Default.PhoneAndroid,
                            onClick = { selectedSection = 2 }
                        )
                    }

                    Row(
                        verticalAlignment = Alignment.CenterVertically,
                        horizontalArrangement = Arrangement.spacedBy(6.dp)
                    ) {
                        if (widgetSettings.enableOneFingerJiggle) {
                            Box(
                                modifier = Modifier
                                    .liquidGlassButton(
                                        isSelected = isJiggleEditMode,
                                        accent = OsosEmerald,
                                        shape = RoundedCornerShape(11.dp)
                                    )
                                    .clickable { isJiggleEditMode = !isJiggleEditMode }
                                    .padding(horizontal = 10.dp, vertical = 7.dp)
                                    .testTag("jiggle_mode_button")
                            ) {
                                Text(
                                    text = if (isJiggleEditMode) "Готово ✓" else "☝️ Трепти",
                                    color = if (isJiggleEditMode) Color.Black else Color.White,
                                    fontSize = 11.sp,
                                    fontWeight = FontWeight.Bold
                                )
                            }
                        }

                        IconButton(
                            onClick = { isCustomizerOpen = true },
                            modifier = Modifier
                                .size(34.dp)
                                .liquidGlassButton(isSelected = false, accent = LiquidAmberGold, shape = RoundedCornerShape(11.dp))
                                .testTag("customize_screen_button")
                        ) {
                            Icon(
                                imageVector = Icons.Default.Palette,
                                contentDescription = "Персонализиране на екрана",
                                tint = LiquidAmberGold,
                                modifier = Modifier.size(17.dp)
                            )
                        }

                        IconButton(
                            onClick = onOpenAgent,
                            modifier = Modifier
                                .size(34.dp)
                                .liquidGlassButton(isSelected = false, accent = Color(0xFFA855F7), shape = RoundedCornerShape(11.dp))
                                .testTag("open_agent_button")
                        ) {
                            Icon(
                                imageVector = Icons.Default.GraphicEq,
                                contentDescription = "Osos Agent",
                                tint = Color(0xFFE9D5FF),
                                modifier = Modifier.size(17.dp)
                            )
                        }
                    }
                }

                // Dragging / 1-Finger Jiggle indicator badge
                AnimatedVisibility(
                    visible = draggedKey != null || isJiggleEditMode,
                    enter = fadeIn(tween(130)) + expandVertically(spring(dampingRatio = 0.82f, stiffness = 640f)),
                    exit = fadeOut(tween(110)) + shrinkVertically(tween(130))
                ) {
                    Row(
                        verticalAlignment = Alignment.CenterVertically,
                        modifier = Modifier
                            .padding(top = 4.dp)
                            .liquidGlassButton(isSelected = true, accent = LiquidAmberGold, shape = RoundedCornerShape(12.dp))
                            .clickable { if (draggedKey == null) isJiggleEditMode = false }
                            .padding(horizontal = 12.dp, vertical = 4.dp)
                    ) {
                        Icon(
                            imageVector = Icons.Default.DragIndicator,
                            contentDescription = null,
                            tint = Color.Black,
                            modifier = Modifier.size(14.dp)
                        )
                        Spacer(modifier = Modifier.width(4.dp))
                        Text(
                            text = if (draggedKey != null) {
                                "Разместване с 1 пръст — пусни на желаното място"
                            } else {
                                "Иконите трептят — влачи с 1 пръст или натисни Готово"
                            },
                            color = Color.Black,
                            fontSize = 10.sp,
                            fontWeight = FontWeight.Bold
                        )
                    }
                }

                // OriginOS Centered Large Clock & Single-line Date/Weather (Interactive!)
                if (widgetSettings.showClockWidget && draggedKey == null) {
                    Spacer(modifier = Modifier.height(2.dp))
                    Column(
                        horizontalAlignment = Alignment.CenterHorizontally,
                        modifier = Modifier
                            .clip(RoundedCornerShape(16.dp))
                            .clickable { isWeatherDialogOpen = true }
                            .padding(horizontal = 12.dp, vertical = 2.dp)
                    ) {
                        Text(
                            text = currentTime.ifEmpty { "11:02" },
                            color = Color.White.copy(alpha = 0.94f),
                            fontSize = when (widgetSettings.clockStyle) {
                                "iOS Стил (12:38)" -> 52.sp
                                "Минимален" -> 42.sp
                                "Класически Osos" -> 44.sp
                                else -> 48.sp
                            },
                            fontWeight = when (widgetSettings.clockStyle) {
                                "iOS Стил (12:38)" -> FontWeight.Medium
                                "Класически Osos" -> FontWeight.Bold
                                else -> FontWeight.SemiBold
                            },
                            fontFamily = if (widgetSettings.clockStyle == "Класически Osos") FontFamily.Monospace else FontFamily.SansSerif,
                            letterSpacing = (-1.5).sp
                        )

                        Row(
                            verticalAlignment = Alignment.CenterVertically,
                            horizontalArrangement = Arrangement.Center
                        ) {
                            if (widgetSettings.showDateWidget) {
                                Text(
                                    text = currentDate.replaceFirstChar { it.uppercase() },
                                    color = Color.White.copy(alpha = 0.88f),
                                    fontSize = 13.sp,
                                    fontWeight = FontWeight.Medium
                                )
                            }
                            if (widgetSettings.showDateWidget && widgetSettings.showWeatherWidget) {
                                Text(
                                    text = "  •  ",
                                    color = Color.White.copy(alpha = 0.55f),
                                    fontSize = 12.sp
                                )
                            }
                            if (widgetSettings.showWeatherWidget) {
                                Icon(
                                    imageVector = Icons.Default.LocationOn,
                                    contentDescription = null,
                                    tint = LiquidAmberGold,
                                    modifier = Modifier.size(13.dp)
                                )
                                Spacer(modifier = Modifier.width(2.dp))
                                Text(
                                    text = "${widgetSettings.weatherCondition} ${widgetSettings.weatherTemp} (${widgetSettings.weatherCity})",
                                    color = Color.White.copy(alpha = 0.86f),
                                    fontSize = 12.sp,
                                    fontWeight = FontWeight.Normal
                                )
                            }
                        }
                    }

                    if (widgetSettings.showBatteryWidget) {
                        Spacer(modifier = Modifier.height(3.dp))
                        Row(
                            verticalAlignment = Alignment.CenterVertically,
                            modifier = Modifier
                                .liquidGlassButton(isSelected = false, shape = RoundedCornerShape(10.dp), opacity = 0.35f)
                                .clickable { isDriftDialogOpen = true }
                                .padding(horizontal = 9.dp, vertical = 3.dp)
                                .testTag("drift1_status_pill")
                        ) {
                            Icon(
                                imageVector = Icons.Default.Memory,
                                contentDescription = null,
                                tint = OsosCyan,
                                modifier = Modifier.size(11.dp)
                            )
                            Spacer(modifier = Modifier.width(4.dp))
                            Text(
                                text = "${kernelStats.drift1Version} • ${if (kernelStats.turboMode) "4.2GHz" else "2.8GHz"} • Shield v2.0",
                                color = Color.White.copy(alpha = 0.86f),
                                fontSize = 9.sp,
                                fontFamily = FontFamily.Monospace
                            )
                        }
                    }
                }

                // Transparent Crystalline Liquid Glass Search Bar
                AnimatedVisibility(
                    visible = isSearchVisible,
                    enter = fadeIn(tween(140)) + expandVertically(spring(dampingRatio = 0.84f, stiffness = 580f)),
                    exit = fadeOut(tween(120)) + shrinkVertically(tween(140))
                ) {
                    Column(
                        modifier = Modifier
                            .fillMaxWidth()
                            .padding(top = 8.dp)
                            .clip(RoundedCornerShape(24.dp))
                            .background(
                                Brush.verticalGradient(
                                    listOf(
                                        Color.White.copy(alpha = 0.20f),
                                        Color(0xFF0F172A).copy(alpha = 0.42f),
                                        Color(0xFF020617).copy(alpha = 0.60f)
                                    )
                                )
                            )
                            .border(
                                width = 1.4.dp,
                                brush = Brush.linearGradient(
                                    listOf(
                                        Color.White.copy(alpha = 0.78f),
                                        glassPalette.primaryAccent.copy(alpha = 0.52f),
                                        Color(0xFF38BDF8).copy(alpha = 0.44f),
                                        Color.White.copy(alpha = 0.20f)
                                    )
                                ),
                                shape = RoundedCornerShape(24.dp)
                            )
                            .padding(horizontal = 12.dp, vertical = 10.dp)
                    ) {
                        Row(
                            verticalAlignment = Alignment.CenterVertically,
                            modifier = Modifier.fillMaxWidth()
                        ) {
                            Box(
                                modifier = Modifier
                                    .size(34.dp)
                                    .clip(RoundedCornerShape(11.dp))
                                    .background(
                                        Brush.linearGradient(
                                            listOf(
                                                Color.White.copy(alpha = 0.28f),
                                                glassPalette.primaryAccent.copy(alpha = 0.24f)
                                            )
                                        )
                                    )
                                    .border(0.9.dp, Color.White.copy(alpha = 0.55f), RoundedCornerShape(11.dp)),
                                contentAlignment = Alignment.Center
                            ) {
                                Icon(
                                    imageVector = Icons.Default.Search,
                                    contentDescription = "Търсене",
                                    tint = Color.White,
                                    modifier = Modifier.size(18.dp)
                                )
                            }
                            Spacer(modifier = Modifier.width(8.dp))
                            OutlinedTextField(
                                value = searchQuery,
                                onValueChange = { searchQuery = it },
                                placeholder = {
                                    Text(
                                        text = "Търси приложения или 'Hi Osos agent'...",
                                        color = Color.White.copy(alpha = 0.68f),
                                        fontSize = 12.sp,
                                        maxLines = 1,
                                        overflow = TextOverflow.Ellipsis
                                    )
                                },
                                modifier = Modifier
                                    .weight(1f)
                                    .testTag("liquid_search_input"),
                                singleLine = true,
                                colors = OutlinedTextFieldDefaults.colors(
                                    focusedTextColor = Color.White,
                                    unfocusedTextColor = Color.White,
                                    cursorColor = glassPalette.primaryAccent,
                                    focusedBorderColor = Color.Transparent,
                                    unfocusedBorderColor = Color.Transparent,
                                    focusedContainerColor = Color.Transparent,
                                    unfocusedContainerColor = Color.Transparent
                                )
                            )
                            IconButton(
                                onClick = onOpenAgent,
                                modifier = Modifier
                                    .size(34.dp)
                                    .liquidGlassButton(isSelected = false, accent = Color(0xFFA855F7), shape = RoundedCornerShape(11.dp), opacity = 0.40f)
                            ) {
                                Icon(
                                    imageVector = Icons.Default.GraphicEq,
                                    contentDescription = "Гласов Агент",
                                    tint = Color(0xFFE9D5FF),
                                    modifier = Modifier.size(17.dp)
                                )
                            }
                            Spacer(modifier = Modifier.width(4.dp))
                            IconButton(
                                onClick = { isSearchVisible = false; searchQuery = "" },
                                modifier = Modifier
                                    .size(34.dp)
                                    .liquidGlassButton(isSelected = false, accent = Color(0xFFFF6B6B), shape = RoundedCornerShape(11.dp), opacity = 0.36f)
                            ) {
                                Icon(
                                    imageVector = Icons.Default.Clear,
                                    contentDescription = "Затвори търсене",
                                    tint = Color(0xFFFF8A8A),
                                    modifier = Modifier.size(17.dp)
                                )
                            }
                        }

                        // Glass Quick Action Chips inside Search
                        Spacer(modifier = Modifier.height(6.dp))
                        Row(
                            modifier = Modifier
                                .fillMaxWidth()
                                .horizontalScroll(rememberScrollState()),
                            horizontalArrangement = Arrangement.spacedBy(6.dp)
                        ) {
                            listOf(
                                "Настройки" to { onOpenApp(OsAppId.SETTINGS); isSearchVisible = false },
                                "Камера" to { onOpenApp(OsAppId.CAMERA); isSearchVisible = false },
                                "Галерия" to { onOpenApp(OsAppId.GALLERY); isSearchVisible = false },
                                "Стъпки" to { isStepsDialogOpen = true; isSearchVisible = false },
                                "Бележки" to { onOpenApp(OsAppId.NOTES); isSearchVisible = false },
                                "Агент" to { onOpenAgent(); isSearchVisible = false }
                            ).forEach { (chipLabel, chipAction) ->
                                Box(
                                    modifier = Modifier
                                        .clip(RoundedCornerShape(10.dp))
                                        .background(Color.White.copy(alpha = 0.14f))
                                        .border(0.8.dp, Color.White.copy(alpha = 0.36f), RoundedCornerShape(10.dp))
                                        .clickable { chipAction() }
                                        .padding(horizontal = 10.dp, vertical = 5.dp)
                                ) {
                                    Text(
                                        text = chipLabel,
                                        color = Color.White,
                                        fontSize = 10.sp,
                                        fontWeight = FontWeight.SemiBold
                                    )
                                }
                            }
                        }
                    }
                }
            }

            // OriginOS 6 Side-by-Side Bento Glass Widgets (Tools 3x3 + Steps Today + Music)
            if (hasBentoWidgets && !isSearchVisible && pagerState.currentPage == 0) {
                Column(modifier = Modifier.fillMaxWidth()) {
                    if (widgetSettings.showToolsFolderWidget || widgetSettings.showStepsWidget) {
                        Row(
                            modifier = Modifier.fillMaxWidth(),
                            horizontalArrangement = Arrangement.spacedBy(12.dp)
                        ) {
                            if (widgetSettings.showToolsFolderWidget) {
                                ToolsFolderBentoCard(
                                    modifier = Modifier.weight(1f),
                                    flashlightActive = flashlightActive,
                                    palette = glassPalette,
                                    onExpandFolder = { isToolsExpandedOpen = true },
                                    onOpenApp = onOpenApp,
                                    onToggleFlashlight = onToggleFlashlight,
                                    onOpenAgent = onOpenAgent,
                                    onOpenQuickSettings = onOpenQuickSettings
                                )
                            }
                            if (widgetSettings.showStepsWidget) {
                                StepsBentoCard(
                                    modifier = Modifier.weight(1f),
                                    stepsCount = stepsCount,
                                    stepsState = stepsState,
                                    palette = glassPalette,
                                    onOpenStepsDashboard = { isStepsDialogOpen = true }
                                )
                            }
                        }
                    }

                    if (widgetSettings.showMusicWidget) {
                        Spacer(modifier = Modifier.height(8.dp))
                        MusicBentoMiniCard(
                            track = LOCAL_TRACKS[currentTrackIndex.coerceIn(0, LOCAL_TRACKS.lastIndex)],
                            isPlaying = isMusicPlaying,
                            musicProgress = musicProgress,
                            musicElapsedText = musicElapsedText,
                            realMediaState = realMediaState,
                            palette = glassPalette,
                            onExpandPlayer = { isMusicExpandedOpen = true },
                            onPlayPause = onToggleMusicPlayPause,
                            onNext = onNextTrack,
                            onPrev = onPrevTrack
                        )
                    }
                }
            }

            // Middle Paged Square-Icon Grid with Hold & Drag Reordering
            Box(
                modifier = Modifier
                    .fillMaxWidth()
                    .weight(1f),
                contentAlignment = Alignment.Center
            ) {
                if (filteredApps.isEmpty()) {
                    Column(
                        horizontalAlignment = Alignment.CenterHorizontally,
                        modifier = Modifier.padding(20.dp)
                    ) {
                        Icon(
                            imageVector = Icons.Default.PhoneAndroid,
                            contentDescription = null,
                            tint = Color.White.copy(alpha = 0.5f),
                            modifier = Modifier.size(40.dp)
                        )
                        Spacer(modifier = Modifier.height(6.dp))
                        Text(
                            text = if (searchQuery.isNotEmpty()) "Няма резултати за \"$searchQuery\"" else "Няма приложения в този раздел",
                            color = Color.White.copy(alpha = 0.75f),
                            fontSize = 13.sp
                        )
                    }
                } else {
                    Column(modifier = Modifier.fillMaxSize()) {
                        HorizontalPager(
                            state = pagerState,
                            userScrollEnabled = draggedKey == null && !isJiggleEditMode,
                            modifier = Modifier
                                .fillMaxWidth()
                                .weight(1f)
                        ) { pageIndex ->
                            val pageItems = pages.getOrElse(pageIndex) { emptyList() }
                            val rows = pageItems.chunked(4)

                            Column(
                                modifier = Modifier
                                    .fillMaxSize()
                                    .padding(vertical = 4.dp),
                                verticalArrangement = Arrangement.spacedBy(10.dp, Alignment.CenterVertically)
                            ) {
                                rows.forEachIndexed { rowIdx, rowItems ->
                                    Row(
                                        modifier = Modifier.fillMaxWidth(),
                                        horizontalArrangement = Arrangement.spacedBy(8.dp)
                                    ) {
                                        rowItems.forEachIndexed { colIdx, item ->
                                            val itemIndex = rowIdx * 4 + colIdx
                                            val isDragging = draggedKey == item.key
                                            val scale by animateFloatAsState(
                                                targetValue = when {
                                                    isDragging -> 1.15f
                                                    isJigglingActive -> 0.96f
                                                    else -> 1f
                                                },
                                                animationSpec = spring(
                                                    dampingRatio = Spring.DampingRatioMediumBouncy,
                                                    stiffness = 700f
                                                ),
                                                label = "drag_scale"
                                            )
                                            val wobbleRotation = if (isJigglingActive && !isDragging) {
                                                kotlin.math.sin((jigglePhase + itemIndex * 1.15f).toDouble()).toFloat() * 2.7f
                                            } else {
                                                0f
                                            }
                                            val currentSlotCenter = cellBounds[item.key]?.center
                                            val translation = if (isDragging && currentSlotCenter != null) {
                                                (dragStartRoot + dragDelta) - currentSlotCenter
                                            } else {
                                                Offset.Zero
                                            }

                                            Box(
                                                modifier = Modifier
                                                    .weight(1f)
                                                    .zIndex(if (isDragging) 10f else 0f)
                                                    .onGloballyPositioned { coords ->
                                                        cellBounds[item.key] = coords.boundsInRoot()
                                                    }
                                                    .graphicsLayer {
                                                        scaleX = scale
                                                        scaleY = scale
                                                        rotationZ = wobbleRotation
                                                        translationX = translation.x
                                                        translationY = translation.y
                                                    }
                                                    .pointerInput(item.key, widgetSettings.enableOneFingerJiggle, isJiggleEditMode) {
                                                        val onStartMove: (Offset) -> Unit = { localOffset ->
                                                            haptic.performHapticFeedback(HapticFeedbackType.LongPress)
                                                            if (widgetSettings.enableOneFingerJiggle) {
                                                                isJiggleEditMode = true
                                                            }
                                                            val startBounds = cellBounds[item.key]
                                                            dragStartRoot = (startBounds?.topLeft ?: Offset.Zero) + localOffset
                                                            dragDelta = Offset.Zero
                                                            draggedKey = item.key
                                                        }
                                                        val onMoveBy: (Offset) -> Unit = { dragAmount ->
                                                            dragDelta += dragAmount
                                                            val fingerRoot = dragStartRoot + dragDelta
                                                            val hoveredEntry = cellBounds.entries.firstOrNull { entry ->
                                                                entry.key != item.key && entry.value.contains(fingerRoot)
                                                            }
                                                            if (hoveredEntry != null) {
                                                                val currentKeys = latestOrderedApps.map { it.key }.toMutableList()
                                                                val fromIdx = currentKeys.indexOf(item.key)
                                                                val toIdx = currentKeys.indexOf(hoveredEntry.key)
                                                                if (fromIdx >= 0 && toIdx >= 0 && fromIdx != toIdx) {
                                                                    val moving = currentKeys.removeAt(fromIdx)
                                                                    currentKeys.add(toIdx, moving)
                                                                    haptic.performHapticFeedback(HapticFeedbackType.TextHandleMove)
                                                                    onUpdateAppOrder(currentKeys)
                                                                }
                                                            }
                                                        }
                                                        if (widgetSettings.enableOneFingerJiggle && isJiggleEditMode) {
                                                            detectDragGestures(
                                                                onDragStart = onStartMove,
                                                                onDrag = { change, dragAmount ->
                                                                    change.consume()
                                                                    onMoveBy(dragAmount)
                                                                },
                                                                onDragEnd = {
                                                                    draggedKey = null
                                                                    dragDelta = Offset.Zero
                                                                },
                                                                onDragCancel = {
                                                                    draggedKey = null
                                                                    dragDelta = Offset.Zero
                                                                }
                                                            )
                                                        } else {
                                                            detectDragGesturesAfterLongPress(
                                                                onDragStart = onStartMove,
                                                                onDrag = { change, dragAmount ->
                                                                    change.consume()
                                                                    onMoveBy(dragAmount)
                                                                },
                                                                onDragEnd = {
                                                                    draggedKey = null
                                                                    dragDelta = Offset.Zero
                                                                },
                                                                onDragCancel = {
                                                                    draggedKey = null
                                                                    dragDelta = Offset.Zero
                                                                }
                                                            )
                                                        }
                                                    },
                                                contentAlignment = Alignment.Center
                                            ) {
                                                when (item) {
                                                    is DesktopAppItem.OsosApp -> {
                                                        OsosSquareIconCell(
                                                            item = item,
                                                            isDragging = isDragging || isJiggleEditMode,
                                                            onClick = {
                                                                if (!isJiggleEditMode) onOpenApp(item.appId)
                                                            }
                                                        )
                                                    }
                                                    is DesktopAppItem.PhoneApp -> {
                                                        PhoneSquareIconCell(
                                                            item = item,
                                                            isDragging = isDragging || isJiggleEditMode,
                                                            onClick = {
                                                                if (!isJiggleEditMode) onLaunchPhoneApp(item.appInfo.packageName)
                                                            }
                                                        )
                                                    }
                                                }
                                            }
                                        }
                                        // Fill empty grid slots so 4 columns stay aligned
                                        repeat(4 - rowItems.size) {
                                            Spacer(modifier = Modifier.weight(1f))
                                        }
                                    }
                                }
                            }
                        }

                        // Page Dots
                        if (pages.size > 1) {
                            Row(
                                modifier = Modifier
                                    .fillMaxWidth()
                                    .padding(vertical = 3.dp),
                                horizontalArrangement = Arrangement.Center,
                                verticalAlignment = Alignment.CenterVertically
                            ) {
                                repeat(pages.size) { index ->
                                    val isCurrent = pagerState.currentPage == index
                                    Box(
                                        modifier = Modifier
                                            .padding(horizontal = 3.dp)
                                            .width(if (isCurrent) 16.dp else 6.dp)
                                            .height(6.dp)
                                            .clip(RoundedCornerShape(3.dp))
                                            .background(if (isCurrent) Color.White else Color.White.copy(alpha = 0.35f))
                                            .clickable {
                                                coroutineScope.launch { pagerState.animateScrollToPage(index) }
                                            }
                                    )
                                }
                            }
                        }
                    }
                }
            }

            // Bottom Floating Liquid Search Pill + Floating Liquid Glass Dock (Square-Rounded Icons)
            Column(
                modifier = Modifier.fillMaxWidth(),
                horizontalAlignment = Alignment.CenterHorizontally
            ) {
                // Crystalline Transparent Liquid Glass Search Capsule above Dock
                Box(
                    modifier = Modifier
                        .fillMaxWidth(0.74f)
                        .clip(RoundedCornerShape(22.dp))
                        .background(
                            if (isSearchVisible) {
                                Brush.linearGradient(
                                    listOf(
                                        glassPalette.primaryAccent.copy(alpha = 0.85f),
                                        Color(0xFF38BDF8).copy(alpha = 0.62f)
                                    )
                                )
                            } else {
                                Brush.verticalGradient(
                                    listOf(
                                        Color.White.copy(alpha = 0.24f),
                                        Color.White.copy(alpha = 0.08f)
                                    )
                                )
                            }
                        )
                        .border(
                            width = 1.2.dp,
                            brush = Brush.linearGradient(
                                listOf(
                                    Color.White.copy(alpha = 0.72f),
                                    glassPalette.primaryAccent.copy(alpha = 0.40f),
                                    Color.White.copy(alpha = 0.22f)
                                )
                            ),
                            shape = RoundedCornerShape(22.dp)
                        )
                        .clickable {
                            isSearchVisible = !isSearchVisible
                            if (!isSearchVisible) searchQuery = ""
                        }
                        .padding(horizontal = 14.dp, vertical = 8.dp)
                        .testTag("desktop_search_pill")
                ) {
                    Row(
                        modifier = Modifier.fillMaxWidth(),
                        verticalAlignment = Alignment.CenterVertically,
                        horizontalArrangement = Arrangement.SpaceBetween
                    ) {
                        Row(verticalAlignment = Alignment.CenterVertically) {
                            Icon(
                                imageVector = Icons.Default.Search,
                                contentDescription = "Търси",
                                tint = if (isSearchVisible) Color.Black else Color.White.copy(alpha = 0.94f),
                                modifier = Modifier.size(15.dp)
                            )
                            Spacer(modifier = Modifier.width(8.dp))
                            Text(
                                text = if (isSearchVisible) "Скрий търсене" else "Търси приложения & команди...",
                                color = if (isSearchVisible) Color.Black else Color.White.copy(alpha = 0.90f),
                                fontSize = 11.sp,
                                fontWeight = FontWeight.SemiBold,
                                maxLines = 1,
                                overflow = TextOverflow.Ellipsis
                            )
                        }
                        Icon(
                            imageVector = Icons.Default.GraphicEq,
                            contentDescription = "Osos Agent",
                            tint = if (isSearchVisible) Color.Black else glassPalette.primaryAccent,
                            modifier = Modifier.size(14.dp)
                        )
                    }
                }

                Spacer(modifier = Modifier.height(8.dp))

                // Floating Liquid Glass Dock with Crisp Square-Rounded Icons
                Box(
                    modifier = Modifier
                        .fillMaxWidth()
                        .liquidGlassSurface(
                            shape = RoundedCornerShape(26.dp),
                            opacity = 0.56f,
                            palette = glassPalette,
                            borderWidth = 1.3.dp
                        )
                        .padding(horizontal = 14.dp, vertical = 9.dp)
                ) {
                    Row(
                        modifier = Modifier.fillMaxWidth(),
                        horizontalArrangement = Arrangement.SpaceAround,
                        verticalAlignment = Alignment.CenterVertically
                    ) {
                        val dockApps = ososApps.filter { it.isDockApp }
                        for (dockItem in dockApps) {
                            DockSquareIconCell(
                                item = dockItem,
                                onClick = { onOpenApp(dockItem.appId) }
                            )
                        }

                        // Square-Rounded Osos Agent icon in Dock
                        Box(
                            modifier = Modifier
                                .size(48.dp)
                                .clip(RoundedCornerShape(14.dp))
                                .background(
                                    Brush.linearGradient(
                                        listOf(Color(0xFFA855F7), Color(0xFF06B6D4), Color(0xFF312E81))
                                    )
                                )
                                .border(1.2.dp, Color.White.copy(alpha = 0.72f), RoundedCornerShape(14.dp))
                                .clickable { onOpenAgent() },
                            contentAlignment = Alignment.Center
                        ) {
                            Icon(
                                imageVector = Icons.Default.GraphicEq,
                                contentDescription = "Osos Agent",
                                tint = Color.White,
                                modifier = Modifier.size(24.dp)
                            )
                        }
                    }
                }
            }
        }
        }

        if (isCustomizerOpen) {
            ScreenCustomizerDialog(
                isOpen = true,
                settings = widgetSettings,
                onSaveSettings = onUpdateWidgetSettings,
                onDismiss = { isCustomizerOpen = false }
            )
        }

        StepsDashboardDialog(
            isOpen = isStepsDialogOpen,
            stepsState = stepsState,
            palette = glassPalette,
            onAddSteps = onAddSteps,
            onResetSteps = onResetSteps,
            onSetGoal = onSetDailyStepGoal,
            onRefreshSensor = onRefreshStepSensor,
            onDismiss = { isStepsDialogOpen = false }
        )

        ToolsFolderExpandedDialog(
            isOpen = isToolsExpandedOpen,
            flashlightActive = flashlightActive,
            palette = glassPalette,
            onOpenApp = onOpenApp,
            onToggleFlashlight = onToggleFlashlight,
            onOpenAgent = onOpenAgent,
            onOpenQuickSettings = onOpenQuickSettings,
            onDismiss = { isToolsExpandedOpen = false }
        )

        MusicPlayerExpandedDialog(
            isOpen = isMusicExpandedOpen,
            tracks = LOCAL_TRACKS.map { it.title to it.artist },
            currentTrackIndex = currentTrackIndex,
            isPlaying = isMusicPlaying,
            musicProgress = musicProgress,
            musicElapsedText = musicElapsedText,
            realMediaState = realMediaState,
            palette = glassPalette,
            onRequestMediaAccess = onRequestMediaAccess,
            onSelectTrack = onSelectTrack,
            onPlayPause = onToggleMusicPlayPause,
            onNext = onNextTrack,
            onPrev = onPrevTrack,
            onDismiss = { isMusicExpandedOpen = false }
        )

        WeatherClockQuickDialog(
            isOpen = isWeatherDialogOpen,
            settings = widgetSettings,
            palette = glassPalette,
            onUpdateSettings = onUpdateWidgetSettings,
            onOpenFullCustomizer = { isCustomizerOpen = true },
            onDismiss = { isWeatherDialogOpen = false }
        )

        Drift1QuickDialog(
            isOpen = isDriftDialogOpen,
            kernelStats = kernelStats,
            palette = glassPalette,
            onToggleDrift1 = onToggleDrift1,
            onToggleTurbo = onToggleTurboMode,
            onOpenSettings = { onOpenApp(OsAppId.SETTINGS) },
            onDismiss = { isDriftDialogOpen = false }
        )
    }
}

@Composable
private fun ToolsFolderBentoCard(
    modifier: Modifier = Modifier,
    flashlightActive: Boolean,
    palette: com.example.ui.theme.LiquidGlassPalette,
    onExpandFolder: () -> Unit,
    onOpenApp: (OsAppId) -> Unit,
    onToggleFlashlight: () -> Unit,
    onOpenAgent: () -> Unit,
    onOpenQuickSettings: () -> Unit
) {
    Column(
        modifier = modifier,
        horizontalAlignment = Alignment.CenterHorizontally
    ) {
        Box(
            modifier = Modifier
                .fillMaxWidth()
                .height(136.dp)
                .liquidGlassSurface(
                    shape = RoundedCornerShape(22.dp),
                    opacity = 0.50f,
                    palette = palette,
                    borderWidth = 1.2.dp
                )
                .clickable { onExpandFolder() }
                .padding(10.dp)
                .testTag("bento_tools_card")
        ) {
            val miniTools = listOf(
                Triple(Icons.Default.Terminal, Color(0xFF0F172A), { onOpenApp(OsAppId.TERMINAL) }),
                Triple(Icons.Default.Edit, Color(0xFFEC4899), { onOpenApp(OsAppId.IMAGE_EDITOR) }),
                Triple(Icons.Default.VideoCall, Color(0xFF0EA5E9), { onOpenApp(OsAppId.VIDEO_CALL) }),
                Triple(
                    Icons.Default.FlashlightOn,
                    if (flashlightActive) LiquidAmberGold else Color(0xFFF59E0B),
                    onToggleFlashlight
                ),
                Triple(Icons.Default.GraphicEq, Color(0xFF8B5CF6), onOpenAgent),
                Triple(Icons.Default.CameraAlt, Color(0xFFEA580C), { onOpenApp(OsAppId.CAMERA) }),
                Triple(Icons.Default.Folder, Color(0xFFEAB308), { onOpenApp(OsAppId.FILES) }),
                Triple(Icons.Default.Settings, Color(0xFF3B82F6), { onOpenApp(OsAppId.SETTINGS) }),
                Triple(Icons.Default.Bolt, Color(0xFF10B981), onOpenQuickSettings)
            )
            Column(
                modifier = Modifier.fillMaxSize(),
                verticalArrangement = Arrangement.SpaceBetween
            ) {
                miniTools.chunked(3).forEach { row ->
                    Row(
                        modifier = Modifier.fillMaxWidth(),
                        horizontalArrangement = Arrangement.SpaceBetween
                    ) {
                        row.forEach { (icon, tint, action) ->
                            Box(
                                modifier = Modifier
                                    .size(34.dp)
                                    .clip(RoundedCornerShape(10.dp))
                                    .background(tint)
                                    .border(0.8.dp, Color.White.copy(alpha = 0.55f), RoundedCornerShape(10.dp))
                                    .clickable { action() },
                                contentAlignment = Alignment.Center
                            ) {
                                Icon(
                                    imageVector = icon,
                                    contentDescription = null,
                                    tint = Color.White,
                                    modifier = Modifier.size(18.dp)
                                )
                            }
                        }
                    }
                }
            }
        }
        Spacer(modifier = Modifier.height(4.dp))
        Text(
            text = "Инструменти ↗",
            color = Color.White.copy(alpha = 0.92f),
            fontSize = 11.sp,
            fontWeight = FontWeight.Medium,
            modifier = Modifier.clickable { onExpandFolder() }
        )
    }
}

@Composable
private fun StepsBentoCard(
    modifier: Modifier = Modifier,
    stepsCount: Int,
    stepsState: StepsState,
    palette: com.example.ui.theme.LiquidGlassPalette,
    onOpenStepsDashboard: () -> Unit
) {
    Column(
        modifier = modifier,
        horizontalAlignment = Alignment.CenterHorizontally
    ) {
        Box(
            modifier = Modifier
                .fillMaxWidth()
                .height(136.dp)
                .liquidGlassSurface(
                    shape = RoundedCornerShape(22.dp),
                    opacity = 0.50f,
                    palette = palette,
                    borderWidth = 1.2.dp
                )
                .clickable { onOpenStepsDashboard() }
                .padding(12.dp)
                .testTag("bento_steps_card")
        ) {
            Column(
                modifier = Modifier.fillMaxSize(),
                verticalArrangement = Arrangement.SpaceBetween
            ) {
                Row(
                    modifier = Modifier.fillMaxWidth(),
                    horizontalArrangement = Arrangement.SpaceBetween,
                    verticalAlignment = Alignment.Top
                ) {
                    Column {
                        Row(verticalAlignment = Alignment.CenterVertically) {
                            Text(
                                text = "Стъпки",
                                color = Color.White.copy(alpha = 0.92f),
                                fontSize = 11.sp,
                                fontWeight = FontWeight.SemiBold
                            )
                            Spacer(modifier = Modifier.width(5.dp))
                            Box(
                                modifier = Modifier
                                    .size(6.dp)
                                    .clip(RoundedCornerShape(50))
                                    .background(
                                        when {
                                            stepsState.isLiveTracking -> OsosEmerald
                                            stepsState.sensorStatus.contains("разрешение", ignoreCase = true) -> LiquidAmberGold
                                            else -> Color.White.copy(alpha = 0.45f)
                                        }
                                    )
                            )
                        }
                        Text(
                            text = when {
                                stepsState.isLiveTracking -> "На живо • цел ${stepsState.dailyGoal}"
                                stepsState.sensorStatus.contains("разрешение", ignoreCase = true) -> "Чака достъп • натисни"
                                else -> "Днес • цел ${stepsState.dailyGoal}"
                            },
                            color = when {
                                stepsState.isLiveTracking -> OsosEmerald.copy(alpha = 0.90f)
                                stepsState.sensorStatus.contains("разрешение", ignoreCase = true) -> LiquidAmberGold
                                else -> Color.White.copy(alpha = 0.58f)
                            },
                            fontSize = 9.sp,
                            maxLines = 1,
                            overflow = TextOverflow.Ellipsis
                        )
                    }
                    Icon(
                        imageVector = Icons.Default.DirectionsWalk,
                        contentDescription = "Отвори Стъпки",
                        tint = Color(0xFF38BDF8),
                        modifier = Modifier.size(18.dp)
                    )
                }

                // Live 7-Day OriginOS Steps Pill Bar Chart synced with real StepsState
                Canvas(
                    modifier = Modifier
                        .fillMaxWidth()
                        .height(34.dp)
                ) {
                    val history = stepsState.weeklyHistory
                    val maxGoal = (history.maxOrNull() ?: stepsState.dailyGoal).coerceAtLeast(stepsState.dailyGoal).toFloat()
                    val barW = 7.dp.toPx()
                    val stepX = if (history.size > 1) (size.width - barW) / (history.size - 1) else 0f
                    history.forEachIndexed { idx, value ->
                        val ratio = if (value > 0) (value.toFloat() / maxGoal).coerceIn(0.22f, 1f) else 0.14f
                        val x = idx * stepX
                        val barH = (size.height * ratio).coerceAtLeast(6.dp.toPx())
                        val y = size.height - barH
                        val isToday = idx == history.lastIndex
                        drawRoundRect(
                            color = when {
                                isToday -> Color(0xFF38BDF8)
                                value > 0 -> Color(0xFF93C5FD).copy(alpha = 0.55f)
                                else -> Color.White.copy(alpha = 0.20f)
                            },
                            topLeft = Offset(x, y),
                            size = Size(barW, barH),
                            cornerRadius = CornerRadius(barW / 2f, barW / 2f)
                        )
                        drawCircle(
                            color = when {
                                isToday -> Color.White
                                value > 0 -> Color(0xFF0EA5E9)
                                else -> Color.White.copy(alpha = 0.35f)
                            },
                            radius = barW * 0.55f,
                            center = Offset(x + barW / 2f, y + barW * 0.5f)
                        )
                    }
                }

                Row(verticalAlignment = Alignment.Bottom) {
                    Text(
                        text = "$stepsCount",
                        color = Color.White,
                        fontSize = 22.sp,
                        fontWeight = FontWeight.Bold,
                        letterSpacing = (-0.5).sp
                    )
                    Spacer(modifier = Modifier.width(4.dp))
                    Text(
                        text = "Стъпки",
                        color = Color.White.copy(alpha = 0.70f),
                        fontSize = 10.sp,
                        modifier = Modifier.padding(bottom = 3.dp)
                    )
                }
            }
        }
        Spacer(modifier = Modifier.height(4.dp))
        Text(
            text = "Стъпки ↗",
            color = Color.White.copy(alpha = 0.92f),
            fontSize = 11.sp,
            fontWeight = FontWeight.Medium,
            modifier = Modifier.clickable { onOpenStepsDashboard() }
        )
    }
}

@Composable
private fun MusicBentoMiniCard(
    track: DemoTrack,
    isPlaying: Boolean,
    musicProgress: Float,
    musicElapsedText: String,
    realMediaState: RealMediaState = RealMediaState(),
    palette: com.example.ui.theme.LiquidGlassPalette,
    onExpandPlayer: () -> Unit,
    onPlayPause: () -> Unit,
    onNext: () -> Unit,
    onPrev: () -> Unit
) {
    val activePlaying = if (realMediaState.isExternalActive) realMediaState.isExternalPlaying else isPlaying
    val displayTitle = when {
        realMediaState.isExternalActive -> realMediaState.externalTitle
        realMediaState.isAudioActiveWithoutAccess -> "Музика на телефона (Активна)"
        else -> track.title
    }
    val displaySub = when {
        realMediaState.isExternalActive ->
            "${if (activePlaying) "▶" else "❚❚"} ${realMediaState.externalArtist} • ${realMediaState.externalAppName}"
        realMediaState.isAudioActiveWithoutAccess ->
            "Натисни за показване на реалната песен ↗"
        activePlaying -> "▶ $musicElapsedText"
        else -> "${track.artist} • Отвори ↗"
    }

    Row(
        modifier = Modifier
            .fillMaxWidth()
            .liquidGlassSurface(
                shape = RoundedCornerShape(18.dp),
                opacity = 0.56f,
                palette = palette,
                borderWidth = 1.dp
            )
            .clickable { onExpandPlayer() }
            .padding(horizontal = 12.dp, vertical = 8.dp)
            .testTag("bento_music_card"),
        verticalAlignment = Alignment.CenterVertically,
        horizontalArrangement = Arrangement.SpaceBetween
    ) {
        Row(verticalAlignment = Alignment.CenterVertically, modifier = Modifier.weight(1f)) {
            Box(
                modifier = Modifier
                    .size(34.dp)
                    .clip(RoundedCornerShape(10.dp))
                    .background(
                        if (realMediaState.isExternalActive) {
                            Brush.linearGradient(listOf(OsosEmerald, OsosCyan))
                        } else {
                            Brush.linearGradient(listOf(LiquidAmberGold, Color(0xFFEC4899)))
                        }
                    ),
                contentAlignment = Alignment.Center
            ) {
                Icon(Icons.Default.MusicNote, contentDescription = null, tint = Color.White, modifier = Modifier.size(18.dp))
            }
            Spacer(modifier = Modifier.width(10.dp))
            Column {
                Row(verticalAlignment = Alignment.CenterVertically) {
                    Text(
                        text = displayTitle,
                        color = Color.White,
                        fontSize = 12.sp,
                        fontWeight = FontWeight.Bold,
                        maxLines = 1,
                        overflow = TextOverflow.Ellipsis,
                        modifier = Modifier.weight(1f, fill = false)
                    )
                    if (realMediaState.isExternalActive) {
                        Spacer(modifier = Modifier.width(5.dp))
                        Box(
                            modifier = Modifier
                                .clip(RoundedCornerShape(5.dp))
                                .background(OsosEmerald.copy(alpha = 0.24f))
                                .padding(horizontal = 4.dp, vertical = 1.dp)
                        ) {
                            Text("ТЕЛЕФОН", color = OsosEmerald, fontSize = 8.sp, fontWeight = FontWeight.Black)
                        }
                    }
                }
                Text(
                    text = displaySub,
                    color = when {
                        realMediaState.isExternalActive -> OsosEmerald
                        realMediaState.isAudioActiveWithoutAccess -> LiquidAmberGold
                        activePlaying -> LiquidAmberGold
                        else -> Color.White.copy(alpha = 0.70f)
                    },
                    fontSize = 10.sp,
                    maxLines = 1,
                    overflow = TextOverflow.Ellipsis
                )
            }
        }
        Row(verticalAlignment = Alignment.CenterVertically) {
            IconButton(onClick = onPrev, modifier = Modifier.size(30.dp)) {
                Icon(Icons.Default.SkipPrevious, contentDescription = "Предишна", tint = Color.White, modifier = Modifier.size(18.dp))
            }
            IconButton(
                onClick = onPlayPause,
                modifier = Modifier
                    .size(32.dp)
                    .liquidGlassButton(isSelected = true, accent = Color.White, shape = RoundedCornerShape(10.dp))
            ) {
                Icon(
                    imageVector = if (activePlaying) Icons.Default.Pause else Icons.Default.PlayArrow,
                    contentDescription = if (activePlaying) "Пауза" else "Пусни",
                    tint = Color.Black,
                    modifier = Modifier.size(18.dp)
                )
            }
            IconButton(onClick = onNext, modifier = Modifier.size(30.dp)) {
                Icon(Icons.Default.SkipNext, contentDescription = "Следваща", tint = Color.White, modifier = Modifier.size(18.dp))
            }
        }
    }
}

@Composable
private fun DesktopSectionPill(
    label: String,
    isSelected: Boolean,
    icon: ImageVector,
    onClick: () -> Unit
) {
    Box(
        modifier = Modifier
            .liquidGlassButton(
                isSelected = isSelected,
                accent = LiquidAmberGold,
                shape = RoundedCornerShape(13.dp),
                opacity = 0.45f
            )
            .clickable { onClick() }
            .padding(horizontal = 10.dp, vertical = 6.dp)
    ) {
        Row(verticalAlignment = Alignment.CenterVertically) {
            Icon(
                imageVector = icon,
                contentDescription = null,
                tint = if (isSelected) Color.Black else LiquidAmberGold,
                modifier = Modifier.size(13.dp)
            )
            Spacer(modifier = Modifier.width(5.dp))
            Text(
                text = label,
                color = if (isSelected) Color.Black else Color.White,
                fontSize = 11.sp,
                fontWeight = if (isSelected) FontWeight.Bold else FontWeight.Medium
            )
        }
    }
}

@Composable
private fun OsosSquareIconCell(
    item: DesktopAppItem.OsosApp,
    isDragging: Boolean,
    onClick: () -> Unit
) {
    val shape = RoundedCornerShape(14.dp)
    val interactionSource = remember { MutableInteractionSource() }
    val isPressed by interactionSource.collectIsPressedAsState()
    val pressScale by animateFloatAsState(
        targetValue = if (isPressed && !isDragging) 0.89f else 1f,
        animationSpec = spring(dampingRatio = 0.65f, stiffness = 850f),
        label = "osos_icon_press"
    )

    Column(
        horizontalAlignment = Alignment.CenterHorizontally,
        modifier = Modifier
            .graphicsLayer {
                scaleX = pressScale
                scaleY = pressScale
            }
            .clickable(
                interactionSource = interactionSource,
                indication = null,
                enabled = !isDragging
            ) { onClick() }
    ) {
        Box(
            modifier = Modifier
                .size(54.dp)
                .shadow(if (isDragging) 14.dp else 4.dp, shape)
                .clip(shape)
                .background(Brush.verticalGradient(listOf(item.gradientTop, item.gradientBottom)))
                .border(
                    width = if (isDragging) 2.dp else 1.dp,
                    brush = Brush.linearGradient(
                        listOf(
                            Color.White.copy(alpha = if (isDragging) 0.95f else 0.52f),
                            item.iconColor.copy(alpha = 0.35f)
                        )
                    ),
                    shape = shape
                ),
            contentAlignment = Alignment.Center
        ) {
            Icon(
                imageVector = item.icon,
                contentDescription = item.label,
                tint = item.iconColor,
                modifier = Modifier.size(27.dp)
            )
        }
        Spacer(modifier = Modifier.height(4.dp))
        Text(
            text = item.label,
            color = Color.White,
            fontSize = 11.sp,
            fontWeight = FontWeight.Medium,
            maxLines = 1,
            overflow = TextOverflow.Ellipsis,
            textAlign = TextAlign.Center
        )
    }
}

@Composable
private fun PhoneSquareIconCell(
    item: DesktopAppItem.PhoneApp,
    isDragging: Boolean,
    onClick: () -> Unit
) {
    val shape = RoundedCornerShape(14.dp)
    val interactionSource = remember { MutableInteractionSource() }
    val isPressed by interactionSource.collectIsPressedAsState()
    val pressScale by animateFloatAsState(
        targetValue = if (isPressed && !isDragging) 0.89f else 1f,
        animationSpec = spring(dampingRatio = 0.65f, stiffness = 850f),
        label = "phone_icon_press"
    )

    Column(
        horizontalAlignment = Alignment.CenterHorizontally,
        modifier = Modifier
            .graphicsLayer {
                scaleX = pressScale
                scaleY = pressScale
            }
            .clickable(
                interactionSource = interactionSource,
                indication = null,
                enabled = !isDragging
            ) { onClick() }
    ) {
        Box(
            modifier = Modifier
                .size(54.dp)
                .shadow(if (isDragging) 14.dp else 4.dp, shape)
                .clip(shape)
                .background(Color.White.copy(alpha = 0.14f))
                .border(
                    width = if (isDragging) 2.dp else 1.dp,
                    color = if (isDragging) LiquidAmberGold else Color.White.copy(alpha = 0.35f),
                    shape = shape
                ),
            contentAlignment = Alignment.Center
        ) {
            if (item.appInfo.iconBitmap != null) {
                Image(
                    bitmap = item.appInfo.iconBitmap.asImageBitmap(),
                    contentDescription = item.label,
                    modifier = Modifier
                        .size(46.dp)
                        .clip(RoundedCornerShape(11.dp)),
                    contentScale = ContentScale.Crop
                )
            } else {
                Icon(
                    imageVector = Icons.Default.PhoneAndroid,
                    contentDescription = item.label,
                    tint = LiquidIceBlue,
                    modifier = Modifier.size(26.dp)
                )
            }
        }
        Spacer(modifier = Modifier.height(4.dp))
        Text(
            text = item.label,
            color = Color.White.copy(alpha = 0.92f),
            fontSize = 11.sp,
            fontWeight = FontWeight.Normal,
            maxLines = 1,
            overflow = TextOverflow.Ellipsis,
            textAlign = TextAlign.Center
        )
    }
}

@Composable
private fun DockSquareIconCell(
    item: DesktopAppItem.OsosApp,
    onClick: () -> Unit
) {
    val shape = RoundedCornerShape(14.dp)
    val interactionSource = remember { MutableInteractionSource() }
    val isPressed by interactionSource.collectIsPressedAsState()
    val pressScale by animateFloatAsState(
        targetValue = if (isPressed) 0.88f else 1f,
        animationSpec = spring(dampingRatio = 0.65f, stiffness = 850f),
        label = "dock_icon_press"
    )

    Box(
        modifier = Modifier
            .size(48.dp)
            .graphicsLayer {
                scaleX = pressScale
                scaleY = pressScale
            }
            .clip(shape)
            .background(Brush.verticalGradient(listOf(item.gradientTop, item.gradientBottom)))
            .border(1.1.dp, Color.White.copy(alpha = 0.55f), shape)
            .clickable(interactionSource = interactionSource, indication = null) { onClick() },
        contentAlignment = Alignment.Center
    ) {
        Icon(
            imageVector = item.icon,
            contentDescription = item.label,
            tint = item.iconColor,
            modifier = Modifier.size(24.dp)
        )
    }
}
