package com.example.ui.components

import androidx.compose.foundation.Canvas
import androidx.compose.foundation.background
import androidx.compose.foundation.border
import androidx.compose.foundation.clickable
import androidx.compose.foundation.horizontalScroll
import androidx.compose.foundation.interaction.MutableInteractionSource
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
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.foundation.verticalScroll
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.automirrored.filled.Send
import androidx.compose.material.icons.filled.Close
import androidx.compose.material.icons.filled.GraphicEq
import androidx.compose.material.icons.filled.Mic
import androidx.compose.material3.Icon
import androidx.compose.material3.IconButton
import androidx.compose.material3.OutlinedTextField
import androidx.compose.material3.OutlinedTextFieldDefaults
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.geometry.Offset
import androidx.compose.ui.graphics.Brush
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.StrokeCap
import androidx.compose.ui.graphics.drawscope.Stroke
import androidx.compose.ui.platform.LocalFocusManager
import androidx.compose.ui.text.font.FontFamily
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import androidx.compose.animation.core.FastOutSlowInEasing
import androidx.compose.animation.core.LinearEasing
import androidx.compose.animation.core.RepeatMode
import androidx.compose.animation.core.animateFloat
import androidx.compose.animation.core.infiniteRepeatable
import androidx.compose.animation.core.rememberInfiniteTransition
import androidx.compose.animation.core.tween
import com.example.ui.theme.LiquidAmberGold
import com.example.ui.theme.OsosCyan
import com.example.ui.theme.OsosEmerald
import com.example.ui.theme.getLiquidGlassPalette
import com.example.ui.theme.liquidGlassButton
import com.example.ui.theme.liquidGlassSurface
import kotlin.math.cos
import kotlin.math.sin

/**
 * Osos Agent V2.3: Deterministic local command overlay (0% AI).
 * Now supports Multi-App commands such as "open camera and settings" or "отвори файлове и бележки".
 */
@OptIn(ExperimentalLayoutApi::class)
@Composable
fun OsosAgentDialog(
    isOpen: Boolean,
    onDismiss: () -> Unit,
    onExecuteCommand: (command: String, onResult: (Boolean, String) -> Unit) -> Unit
) {
    if (!isOpen) return

    var inputText by remember { mutableStateOf("") }
    var assistantMessage by remember {
        mutableStateOf("Как мога да помогна?\nВече можеш да отваряш няколко приложения наведнъж: 'отвори камера и настройки'.")
    }
    var isSuccessResponse by remember { mutableStateOf<Boolean?>(null) }

    val focusManager = LocalFocusManager.current
    val palette = getLiquidGlassPalette("Liquid Amber")

    val infiniteTransition = rememberInfiniteTransition(label = "siri_orb")
    val pulseScale by infiniteTransition.animateFloat(
        initialValue = 0.90f,
        targetValue = 1.15f,
        animationSpec = infiniteRepeatable(
            animation = tween(1200, easing = FastOutSlowInEasing),
            repeatMode = RepeatMode.Reverse
        ),
        label = "pulseScale"
    )

    val wavePhase by infiniteTransition.animateFloat(
        initialValue = 0f,
        targetValue = 360f,
        animationSpec = infiniteRepeatable(
            animation = tween(3500, easing = LinearEasing),
            repeatMode = RepeatMode.Restart
        ),
        label = "wavePhase"
    )

    val sendCommand: (String) -> Unit = { cmd ->
        val trimmed = cmd.trim()
        if (trimmed.isNotEmpty()) {
            focusManager.clearFocus()
            onExecuteCommand(trimmed) { success, reply ->
                isSuccessResponse = success
                assistantMessage = reply
            }
            inputText = ""
        }
    }

    Box(
        modifier = Modifier
            .fillMaxSize()
            .background(Color(0xFF050A14).copy(alpha = 0.28f))
            .clickable(
                interactionSource = remember { MutableInteractionSource() },
                indication = null
            ) { onDismiss() },
        contentAlignment = Alignment.Center
    ) {
        Box(
            modifier = Modifier
                .fillMaxWidth(0.92f)
                .liquidGlassSurface(
                    shape = RoundedCornerShape(30.dp),
                    opacity = 0.50f,
                    palette = palette,
                    borderWidth = 1.4.dp
                )
                .clickable(
                    interactionSource = remember { MutableInteractionSource() },
                    indication = null
                ) { }
                .padding(20.dp)
        ) {
            Column(
                modifier = Modifier
                    .fillMaxWidth()
                    .verticalScroll(rememberScrollState()),
                horizontalAlignment = Alignment.CenterHorizontally
            ) {
                Row(
                    modifier = Modifier.fillMaxWidth(),
                    horizontalArrangement = Arrangement.SpaceBetween,
                    verticalAlignment = Alignment.CenterVertically
                ) {
                    Row(verticalAlignment = Alignment.CenterVertically) {
                        Box(
                            modifier = Modifier
                                .size(36.dp)
                                .clip(RoundedCornerShape(11.dp))
                                .background(
                                    Brush.linearGradient(
                                        listOf(Color(0xFFA855F7), OsosCyan, LiquidAmberGold)
                                    )
                                ),
                            contentAlignment = Alignment.Center
                        ) {
                            Icon(
                                imageVector = Icons.Default.GraphicEq,
                                contentDescription = null,
                                tint = Color.White,
                                modifier = Modifier.size(19.dp)
                            )
                        }
                        Spacer(modifier = Modifier.width(10.dp))
                        Column {
                            Text(
                                text = "Osos Agent V2.3",
                                color = Color.White,
                                fontSize = 16.sp,
                                fontWeight = FontWeight.Bold
                            )
                            Text(
                                text = "Multi-App контрол • Drift 1 • Без AI",
                                color = LiquidAmberGold,
                                fontSize = 10.sp,
                                fontFamily = FontFamily.Monospace
                            )
                        }
                    }

                    IconButton(
                        onClick = onDismiss,
                        modifier = Modifier
                            .size(34.dp)
                            .liquidGlassButton(shape = RoundedCornerShape(10.dp))
                    ) {
                        Icon(
                            imageVector = Icons.Default.Close,
                            contentDescription = "Затвори",
                            tint = Color.White,
                            modifier = Modifier.size(18.dp)
                        )
                    }
                }

                Spacer(modifier = Modifier.height(16.dp))

                Box(
                    modifier = Modifier.size(110.dp),
                    contentAlignment = Alignment.Center
                ) {
                    Canvas(modifier = Modifier.fillMaxSize()) {
                        val center = Offset(size.width / 2f, size.height / 2f)
                        val radius = (size.minDimension / 2.3f) * pulseScale
                        drawCircle(
                            brush = Brush.radialGradient(
                                colors = listOf(
                                    LiquidAmberGold.copy(alpha = 0.30f),
                                    Color(0xFFA855F7).copy(alpha = 0.25f),
                                    Color.Transparent
                                ),
                                center = center,
                                radius = radius * 1.5f
                            ),
                            radius = radius * 1.4f,
                            center = center
                        )
                        val ringColors = listOf(
                            LiquidAmberGold,
                            Color(0xFFEC4899),
                            Color(0xFF8B5CF6),
                            OsosCyan
                        )
                        for (i in ringColors.indices) {
                            val angleRad = Math.toRadians((wavePhase + i * 90.0)).toFloat()
                            val offsetX = cos(angleRad) * (5f * (i + 1))
                            val offsetY = sin(angleRad) * (5f * (i + 1))
                            drawCircle(
                                color = ringColors[i].copy(alpha = 0.65f),
                                radius = radius * (0.85f - i * 0.1f),
                                center = Offset(center.x + offsetX, center.y + offsetY),
                                style = Stroke(width = 3.2f, cap = StrokeCap.Round)
                            )
                        }
                        drawCircle(
                            brush = Brush.radialGradient(
                                colors = listOf(Color.White, LiquidAmberGold, Color(0xFF7C3AED)),
                                center = center,
                                radius = radius * 0.65f
                            ),
                            radius = radius * 0.6f,
                            center = center
                        )
                    }

                    Icon(
                        imageVector = Icons.Default.Mic,
                        contentDescription = "Микрофон",
                        tint = Color.White,
                        modifier = Modifier.size(26.dp)
                    )
                }

                Spacer(modifier = Modifier.height(14.dp))

                Box(
                    modifier = Modifier
                        .fillMaxWidth()
                        .liquidGlassButton(
                            isSelected = false,
                            accent = when (isSuccessResponse) {
                                true -> OsosEmerald
                                false -> Color(0xFFEF4444)
                                null -> LiquidAmberGold
                            },
                            shape = RoundedCornerShape(16.dp),
                            opacity = 0.55f
                        )
                        .padding(horizontal = 14.dp, vertical = 10.dp)
                ) {
                    Text(
                        text = assistantMessage,
                        color = Color.White,
                        fontSize = 12.sp,
                        fontWeight = FontWeight.Medium,
                        textAlign = TextAlign.Center,
                        modifier = Modifier.fillMaxWidth()
                    )
                }

                Spacer(modifier = Modifier.height(14.dp))

                Text(
                    text = "Multi-App команди (отвори няколко наведнъж):",
                    color = LiquidAmberGold,
                    fontSize = 11.sp,
                    fontFamily = FontFamily.Monospace,
                    modifier = Modifier.fillMaxWidth()
                )

                Spacer(modifier = Modifier.height(6.dp))

                FlowRow(
                    modifier = Modifier.fillMaxWidth(),
                    horizontalArrangement = Arrangement.spacedBy(6.dp),
                    verticalArrangement = Arrangement.spacedBy(6.dp)
                ) {
                    listOf(
                        "📷+⚙️ Камера и Настройки" to "отвори камера и настройки",
                        "📁+📝 Файлове и Бележки" to "отвори файлове и бележки",
                        "🎨+🖼️ Редактор и Галерия" to "отвори редактор и галерия",
                        "🚀 Drift 1 статус" to "drift 1",
                        "🧹 Почисти RAM/ROM" to "почисти"
                    ).forEach { (label, cmd) ->
                        Box(
                            modifier = Modifier
                                .liquidGlassButton(shape = RoundedCornerShape(11.dp))
                                .clickable { sendCommand(cmd) }
                                .padding(horizontal = 10.dp, vertical = 6.dp)
                        ) {
                            Text(
                                text = label,
                                color = Color.White,
                                fontSize = 11.sp,
                                fontWeight = FontWeight.SemiBold
                            )
                        }
                    }
                }

                Spacer(modifier = Modifier.height(14.dp))

                Row(
                    modifier = Modifier.fillMaxWidth(),
                    verticalAlignment = Alignment.CenterVertically
                ) {
                    OutlinedTextField(
                        value = inputText,
                        onValueChange = { inputText = it },
                        placeholder = {
                            Text(
                                text = "Напр. 'отвори камера, бележки и терминал'...",
                                color = Color(0xFF94A3B8),
                                fontSize = 11.sp
                            )
                        },
                        modifier = Modifier.weight(1f),
                        singleLine = true,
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

                    Spacer(modifier = Modifier.width(8.dp))

                    IconButton(
                        onClick = {
                            if (inputText.isNotBlank()) sendCommand(inputText) else sendCommand("Hi Osos agent")
                        },
                        modifier = Modifier
                            .size(48.dp)
                            .liquidGlassButton(isSelected = true, accent = LiquidAmberGold, shape = RoundedCornerShape(14.dp))
                    ) {
                        Icon(
                            imageVector = Icons.AutoMirrored.Filled.Send,
                            contentDescription = "Изпрати",
                            tint = Color.Black,
                            modifier = Modifier.size(20.dp)
                        )
                    }
                }
            }
        }
    }
}
