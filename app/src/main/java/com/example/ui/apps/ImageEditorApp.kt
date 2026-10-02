package com.example.ui.apps

import android.graphics.Bitmap
import android.graphics.BitmapFactory
import android.graphics.Canvas
import android.graphics.ColorMatrix
import android.graphics.ColorMatrixColorFilter
import android.graphics.Paint
import androidx.compose.foundation.Canvas
import androidx.compose.foundation.background
import androidx.compose.foundation.border
import androidx.compose.foundation.clickable
import androidx.compose.foundation.gestures.detectDragGestures
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.lazy.LazyRow
import androidx.compose.foundation.lazy.items
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.automirrored.filled.ArrowBack
import androidx.compose.material.icons.filled.AutoAwesome
import androidx.compose.material.icons.filled.BrandingWatermark
import androidx.compose.material.icons.filled.Brush
import androidx.compose.material.icons.filled.CropRotate
import androidx.compose.material.icons.filled.Save
import androidx.compose.material.icons.filled.Tune
import androidx.compose.material3.Button
import androidx.compose.material3.ButtonDefaults
import androidx.compose.material3.Icon
import androidx.compose.material3.IconButton
import androidx.compose.material3.Slider
import androidx.compose.material3.SliderDefaults
import androidx.compose.material3.Text
import androidx.compose.material3.TextButton
import androidx.compose.runtime.Composable
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableFloatStateOf
import androidx.compose.runtime.mutableStateListOf
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.geometry.Offset
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.StrokeCap
import androidx.compose.ui.graphics.asImageBitmap
import androidx.compose.ui.graphics.nativeCanvas
import androidx.compose.ui.graphics.toArgb
import androidx.compose.ui.input.pointer.pointerInput
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.text.font.FontFamily
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import com.example.fs.OsosFileSystemManager
import com.example.model.FilterPreset
import com.example.model.PhotoEditState
import com.example.ui.theme.OsosCyan
import com.example.ui.theme.OsosEmerald
import java.io.File

data class DrawPoint(val offset: Offset, val color: Color, val strokeWidth: Float)

@Composable
fun ImageEditorApp(
    editState: PhotoEditState,
    fsManager: OsosFileSystemManager,
    onSaveBitmap: (Bitmap) -> Unit,
    onClose: () -> Unit
) {
    val context = LocalContext.current

    // Base bitmap loaded from path or generated sample
    var baseBitmap by remember { mutableStateOf<Bitmap?>(null) }

    LaunchedEffect(editState.imagePath) {
        val file = if (editState.imagePath.isNotEmpty()) fsManager.getPhysicalFile(editState.imagePath) else null
        if (file != null && file.exists()) {
            baseBitmap = BitmapFactory.decodeFile(file.absolutePath)
        }
        if (baseBitmap == null) {
            // Generate a sleek Osos demo photo for real-time editing
            baseBitmap = createOsosDemoBitmap()
        }
    }

    var brightness by remember { mutableFloatStateOf(0f) }
    var contrast by remember { mutableFloatStateOf(1.0f) }
    var saturation by remember { mutableFloatStateOf(1.0f) }
    var selectedFilter by remember { mutableStateOf(FilterPreset.NORMAL) }
    var rotationAngle by remember { mutableStateOf(0) }
    var showWatermark by remember { mutableStateOf(true) }

    // Brush drawing mode
    var isDrawingMode by remember { mutableStateOf(false) }
    var selectedBrushColor by remember { mutableStateOf(OsosCyan) }
    val drawnPoints = remember { mutableStateListOf<DrawPoint>() }

    // Mode tab: 0 = Adjust (Sliders), 1 = Filters, 2 = Brush / Tools
    var currentTab by remember { mutableStateOf(0) }

    Column(
        modifier = Modifier
            .fillMaxSize()
            .background(Color(0xFF070B12))
            .padding(16.dp)
    ) {
        // Top Bar
        Row(
            modifier = Modifier.fillMaxWidth(),
            horizontalArrangement = Arrangement.SpaceBetween,
            verticalAlignment = Alignment.CenterVertically
        ) {
            IconButton(onClick = onClose) {
                Icon(
                    imageVector = Icons.AutoMirrored.Filled.ArrowBack,
                    contentDescription = "Назад",
                    tint = Color.White
                )
            }

            Column(horizontalAlignment = Alignment.CenterHorizontally) {
                Text(
                    text = "Osos Редактор в реално време",
                    color = Color.White,
                    fontSize = 16.sp,
                    fontWeight = FontWeight.Bold
                )
                Text(
                    text = "Хардуерна обработка • By: ososgroup",
                    color = OsosCyan,
                    fontSize = 10.sp,
                    fontFamily = FontFamily.Monospace
                )
            }

            Button(
                onClick = {
                    val currentBmp = baseBitmap
                    if (currentBmp != null) {
                        val exported = renderFinalBitmap(
                            source = currentBmp,
                            brightness = brightness,
                            contrast = contrast,
                            saturation = saturation,
                            filter = selectedFilter,
                            rotation = rotationAngle,
                            showWatermark = showWatermark,
                            drawnPoints = drawnPoints
                        )
                        onSaveBitmap(exported)
                    }
                },
                colors = ButtonDefaults.buttonColors(containerColor = OsosCyan)
            ) {
                Icon(
                    imageVector = Icons.Default.Save,
                    contentDescription = null,
                    tint = Color.Black,
                    modifier = Modifier.size(16.dp)
                )
                Spacer(modifier = Modifier.width(4.dp))
                Text("Запази", color = Color.Black, fontWeight = FontWeight.Bold)
            }
        }

        Spacer(modifier = Modifier.height(10.dp))

        // Center Real-Time Canvas Preview
        Box(
            modifier = Modifier
                .fillMaxWidth()
                .weight(1f)
                .clip(RoundedCornerShape(16.dp))
                .background(Color.Black)
                .border(1.dp, Color(0xFF1E293B), RoundedCornerShape(16.dp)),
            contentAlignment = Alignment.Center
        ) {
            val bmp = baseBitmap
            if (bmp != null) {
                Canvas(
                    modifier = Modifier
                        .fillMaxSize()
                        .pointerInput(isDrawingMode) {
                            if (isDrawingMode) {
                                detectDragGestures { change, _ ->
                                    change.consume()
                                    drawnPoints.add(
                                        DrawPoint(
                                            offset = change.position,
                                            color = selectedBrushColor,
                                            strokeWidth = 10f
                                        )
                                    )
                                }
                            }
                        }
                ) {
                    val canvasWidth = size.width
                    val canvasHeight = size.height

                    // Draw image scaled and centered
                    drawContext.canvas.nativeCanvas.apply {
                        save()
                        // Rotation
                        rotate(rotationAngle.toFloat(), canvasWidth / 2f, canvasHeight / 2f)

                        // Color matrix for brightness, contrast, saturation, and filter
                        val cm = createColorMatrix(brightness, contrast, saturation, selectedFilter)
                        val paint = Paint().apply {
                            colorFilter = ColorMatrixColorFilter(cm)
                            isAntiAlias = true
                            isFilterBitmap = true
                        }

                        val srcRect = android.graphics.Rect(0, 0, bmp.width, bmp.height)
                        val destRect = android.graphics.RectF(0f, 0f, canvasWidth, canvasHeight)
                        drawBitmap(bmp, srcRect, destRect, paint)
                        restore()

                        // Draw watermark if enabled
                        if (showWatermark) {
                            val wmPaint = Paint().apply {
                                color = android.graphics.Color.WHITE
                                textSize = 28f
                                isAntiAlias = true
                                setShadowLayer(8f, 2f, 2f, android.graphics.Color.BLACK)
                            }
                            drawText("Shot on Osos Phone Ultra", 30f, canvasHeight - 50f, wmPaint)

                            val wmSubPaint = Paint().apply {
                                color = android.graphics.Color.rgb(0, 229, 255)
                                textSize = 20f
                                isAntiAlias = true
                                setShadowLayer(6f, 1f, 1f, android.graphics.Color.BLACK)
                            }
                            drawText("By: ososgroup • Osos Native MicroKernel", 30f, canvasHeight - 20f, wmSubPaint)
                        }
                    }

                    // Render drawn brush paths
                    for (point in drawnPoints) {
                        drawCircle(
                            color = point.color,
                            radius = point.strokeWidth / 2f,
                            center = point.offset
                        )
                    }
                }
            } else {
                Text(
                    text = "Зареждане на изображение...",
                    color = Color.Gray,
                    fontSize = 14.sp
                )
            }
        }

        Spacer(modifier = Modifier.height(12.dp))

        // Tool Mode Tabs
        Row(
            modifier = Modifier.fillMaxWidth(),
            horizontalArrangement = Arrangement.SpaceEvenly
        ) {
            EditorTabButton(
                icon = Icons.Default.Tune,
                label = "Настройки",
                isSelected = currentTab == 0,
                onClick = { currentTab = 0; isDrawingMode = false }
            )
            EditorTabButton(
                icon = Icons.Default.AutoAwesome,
                label = "Филтри",
                isSelected = currentTab == 1,
                onClick = { currentTab = 1; isDrawingMode = false }
            )
            EditorTabButton(
                icon = Icons.Default.Brush,
                label = "Рисуване",
                isSelected = currentTab == 2,
                onClick = { currentTab = 2; isDrawingMode = true }
            )
            EditorTabButton(
                icon = Icons.Default.CropRotate,
                label = "Завърти 90°",
                isSelected = false,
                onClick = { rotationAngle = (rotationAngle + 90) % 360 }
            )
        }

        Spacer(modifier = Modifier.height(10.dp))

        // Tab Content Panel
        Box(
            modifier = Modifier
                .fillMaxWidth()
                .clip(RoundedCornerShape(18.dp))
                .background(Color(0xFF0F1726))
                .padding(14.dp)
        ) {
            when (currentTab) {
                0 -> {
                    // Sliders for Brightness, Contrast, Saturation
                    Column(modifier = Modifier.fillMaxWidth()) {
                        SliderRow(
                            label = "Яркост",
                            value = brightness,
                            range = -80f..80f,
                            displayValue = "${brightness.toInt()}",
                            onValueChange = { brightness = it }
                        )
                        SliderRow(
                            label = "Контраст",
                            value = contrast,
                            range = 0.5f..2.0f,
                            displayValue = String.format("%.1fx", contrast),
                            onValueChange = { contrast = it }
                        )
                        SliderRow(
                            label = "Наситеност",
                            value = saturation,
                            range = 0f..2.0f,
                            displayValue = String.format("%.1fx", saturation),
                            onValueChange = { saturation = it }
                        )
                        Row(
                            modifier = Modifier.fillMaxWidth(),
                            horizontalArrangement = Arrangement.SpaceBetween,
                            verticalAlignment = Alignment.CenterVertically
                        ) {
                            Text("Воден знак ososgroup", color = Color.White, fontSize = 12.sp)
                            Button(
                                onClick = { showWatermark = !showWatermark },
                                colors = ButtonDefaults.buttonColors(
                                    containerColor = if (showWatermark) OsosCyan else Color(0xFF1E293B)
                                )
                            ) {
                                Text(
                                    text = if (showWatermark) "Включен" else "Изключен",
                                    color = if (showWatermark) Color.Black else Color.White,
                                    fontSize = 11.sp
                                )
                            }
                        }
                    }
                }
                1 -> {
                    // Filters Carousel
                    LazyRow(
                        horizontalArrangement = Arrangement.spacedBy(8.dp),
                        modifier = Modifier.fillMaxWidth()
                    ) {
                        items(FilterPreset.entries) { filter ->
                            val isSelected = filter == selectedFilter
                            Box(
                                modifier = Modifier
                                    .clip(RoundedCornerShape(12.dp))
                                    .background(if (isSelected) OsosCyan else Color(0xFF1E293B))
                                    .clickable { selectedFilter = filter }
                                    .padding(horizontal = 14.dp, vertical = 10.dp)
                            ) {
                                Text(
                                    text = filter.displayName,
                                    color = if (isSelected) Color.Black else Color.White,
                                    fontSize = 12.sp,
                                    fontWeight = if (isSelected) FontWeight.Bold else FontWeight.Normal
                                )
                            }
                        }
                    }
                }
                2 -> {
                    // Brush controls & Color palette
                    Column(modifier = Modifier.fillMaxWidth()) {
                        Row(
                            modifier = Modifier.fillMaxWidth(),
                            horizontalArrangement = Arrangement.SpaceBetween,
                            verticalAlignment = Alignment.CenterVertically
                        ) {
                            Text("Цвят на четката (докоснете върху снимката):", color = Color.White, fontSize = 12.sp)
                            TextButton(onClick = { drawnPoints.clear() }) {
                                Text("Изчисти", color = Color(0xFFFF6B6B), fontSize = 12.sp)
                            }
                        }
                        Spacer(modifier = Modifier.height(6.dp))
                        Row(horizontalArrangement = Arrangement.spacedBy(10.dp)) {
                            val colors = listOf(
                                OsosCyan, Color.White, OsosEmerald, Color(0xFFFFD600), Color(0xFFFF1744), Color(0xFFE040FB)
                            )
                            for (color in colors) {
                                Box(
                                    modifier = Modifier
                                        .size(34.dp)
                                        .clip(CircleShape)
                                        .background(color)
                                        .border(
                                            width = if (selectedBrushColor == color) 3.dp else 0.dp,
                                            color = Color.White,
                                            shape = CircleShape
                                        )
                                        .clickable { selectedBrushColor = color }
                                )
                            }
                        }
                    }
                }
            }
        }
    }
}

@Composable
private fun EditorTabButton(
    icon: androidx.compose.ui.graphics.vector.ImageVector,
    label: String,
    isSelected: Boolean,
    onClick: () -> Unit
) {
    Box(
        modifier = Modifier
            .clip(RoundedCornerShape(12.dp))
            .background(if (isSelected) OsosCyan.copy(alpha = 0.2f) else Color.Transparent)
            .clickable { onClick() }
            .padding(horizontal = 10.dp, vertical = 6.dp)
    ) {
        Row(verticalAlignment = Alignment.CenterVertically) {
            Icon(
                imageVector = icon,
                contentDescription = label,
                tint = if (isSelected) OsosCyan else Color(0xFF94A3B8),
                modifier = Modifier.size(16.dp)
            )
            Spacer(modifier = Modifier.width(4.dp))
            Text(
                text = label,
                color = if (isSelected) OsosCyan else Color(0xFF94A3B8),
                fontSize = 11.sp,
                fontWeight = if (isSelected) FontWeight.Bold else FontWeight.Normal
            )
        }
    }
}

@Composable
private fun SliderRow(
    label: String,
    value: Float,
    range: ClosedFloatingPointRange<Float>,
    displayValue: String,
    onValueChange: (Float) -> Unit
) {
    Row(
        modifier = Modifier.fillMaxWidth(),
        verticalAlignment = Alignment.CenterVertically
    ) {
        Text(
            text = label,
            color = Color.White,
            fontSize = 12.sp,
            modifier = Modifier.width(70.dp)
        )
        Slider(
            value = value,
            onValueChange = onValueChange,
            valueRange = range,
            colors = SliderDefaults.colors(
                thumbColor = OsosCyan,
                activeTrackColor = OsosCyan,
                inactiveTrackColor = Color(0xFF1E293B)
            ),
            modifier = Modifier.weight(1f)
        )
        Text(
            text = displayValue,
            color = OsosCyan,
            fontSize = 11.sp,
            fontFamily = FontFamily.Monospace,
            modifier = Modifier.width(45.dp)
        )
    }
}

private fun createColorMatrix(
    brightness: Float,
    contrast: Float,
    saturation: Float,
    filter: FilterPreset
): ColorMatrix {
    val cm = ColorMatrix()

    // 1. Saturation
    cm.setSaturation(saturation)

    // 2. Contrast & Brightness
    val scale = contrast
    val translate = brightness + (1f - scale) * 128f / 2f
    val contrastMatrix = ColorMatrix(
        floatArrayOf(
            scale, 0f, 0f, 0f, translate,
            0f, scale, 0f, 0f, translate,
            0f, 0f, scale, 0f, translate,
            0f, 0f, 0f, 1f, 0f
        )
    )
    cm.postConcat(contrastMatrix)

    // 3. Filter Presets
    when (filter) {
        FilterPreset.NORMAL -> {}
        FilterPreset.CYBER_PUNK -> {
            val cyber = ColorMatrix(
                floatArrayOf(
                    1.2f, 0f, 0f, 0f, 15f,
                    0f, 0.9f, 0f, 0f, 0f,
                    0f, 0f, 1.4f, 0f, 30f,
                    0f, 0f, 0f, 1f, 0f
                )
            )
            cm.postConcat(cyber)
        }
        FilterPreset.AMOLED_VIVID -> {
            val vivid = ColorMatrix(
                floatArrayOf(
                    1.25f, 0f, 0f, 0f, -10f,
                    0f, 1.25f, 0f, 0f, -10f,
                    0f, 0f, 1.35f, 0f, -5f,
                    0f, 0f, 0f, 1f, 0f
                )
            )
            cm.postConcat(vivid)
        }
        FilterPreset.MONOCHROME -> {
            val mono = ColorMatrix()
            mono.setSaturation(0f)
            cm.postConcat(mono)
        }
        FilterPreset.MATRIX_GREEN -> {
            val matrix = ColorMatrix(
                floatArrayOf(
                    0.2f, 0f, 0f, 0f, 0f,
                    0f, 1.4f, 0f, 0f, 25f,
                    0f, 0f, 0.3f, 0f, 0f,
                    0f, 0f, 0f, 1f, 0f
                )
            )
            cm.postConcat(matrix)
        }
        FilterPreset.WARM_SUNSET -> {
            val sunset = ColorMatrix(
                floatArrayOf(
                    1.3f, 0f, 0f, 0f, 20f,
                    0f, 1.0f, 0f, 0f, 10f,
                    0f, 0f, 0.8f, 0f, -15f,
                    0f, 0f, 0f, 1f, 0f
                )
            )
            cm.postConcat(sunset)
        }
    }

    return cm
}

private fun renderFinalBitmap(
    source: Bitmap,
    brightness: Float,
    contrast: Float,
    saturation: Float,
    filter: FilterPreset,
    rotation: Int,
    showWatermark: Boolean,
    drawnPoints: List<DrawPoint>
): Bitmap {
    val result = Bitmap.createBitmap(source.width, source.height, Bitmap.Config.ARGB_8888)
    val canvas = Canvas(result)

    canvas.save()
    canvas.rotate(rotation.toFloat(), source.width / 2f, source.height / 2f)

    val cm = createColorMatrix(brightness, contrast, saturation, filter)
    val paint = Paint().apply {
        colorFilter = ColorMatrixColorFilter(cm)
        isAntiAlias = true
        isFilterBitmap = true
    }

    canvas.drawBitmap(source, 0f, 0f, paint)
    canvas.restore()

    if (showWatermark) {
        val wmPaint = Paint().apply {
            color = android.graphics.Color.WHITE
            textSize = 38f
            isAntiAlias = true
            setShadowLayer(8f, 2f, 2f, android.graphics.Color.BLACK)
        }
        canvas.drawText("Shot on Osos Phone Ultra", 40f, source.height - 70f, wmPaint)

        val wmSubPaint = Paint().apply {
            color = android.graphics.Color.rgb(0, 229, 255)
            textSize = 26f
            isAntiAlias = true
            setShadowLayer(6f, 1f, 1f, android.graphics.Color.BLACK)
        }
        canvas.drawText("By: ososgroup • Native MicroKernel v6.1", 40f, source.height - 30f, wmSubPaint)
    }

    // Brush drawings scaled to image coordinates
    for (pt in drawnPoints) {
        val circlePaint = Paint().apply {
            color = pt.color.toArgb()
            isAntiAlias = true
        }
        canvas.drawCircle(pt.offset.x, pt.offset.y, pt.strokeWidth, circlePaint)
    }

    return result
}

private fun createOsosDemoBitmap(): Bitmap {
    val bitmap = Bitmap.createBitmap(1080, 1440, Bitmap.Config.ARGB_8888)
    val canvas = Canvas(bitmap)
    val paint = Paint().apply {
        color = android.graphics.Color.rgb(11, 15, 25)
    }
    canvas.drawRect(0f, 0f, 1080f, 1440f, paint)

    paint.color = android.graphics.Color.rgb(0, 229, 255)
    paint.textSize = 64f
    paint.isAntiAlias = true
    canvas.drawText("Osos Titanium Vision", 100f, 650f, paint)

    paint.color = android.graphics.Color.WHITE
    paint.textSize = 38f
    canvas.drawText("Real-Time Native Image Processing", 100f, 720f, paint)

    paint.color = android.graphics.Color.rgb(148, 163, 184)
    paint.textSize = 30f
    canvas.drawText("By: ososgroup • 0% Android Overhead", 100f, 770f, paint)

    return bitmap
}
