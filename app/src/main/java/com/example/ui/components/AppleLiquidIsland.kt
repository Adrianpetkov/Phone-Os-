package com.example.ui.components

import androidx.compose.animation.core.animateDpAsState
import androidx.compose.animation.core.animateFloat
import androidx.compose.animation.core.infiniteRepeatable
import androidx.compose.animation.core.rememberInfiniteTransition
import androidx.compose.animation.core.spring
import androidx.compose.animation.core.tween
import androidx.compose.animation.core.LinearEasing
import androidx.compose.animation.core.RepeatMode
import androidx.compose.foundation.Canvas
import androidx.compose.foundation.background
import androidx.compose.foundation.border
import androidx.compose.foundation.clickable
import androidx.compose.foundation.horizontalScroll
import androidx.compose.foundation.interaction.MutableInteractionSource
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
import androidx.compose.foundation.layout.statusBarsPadding
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.automirrored.filled.Send
import androidx.compose.material.icons.filled.Close
import androidx.compose.material.icons.filled.Mic
import androidx.compose.material.icons.filled.Search
import androidx.compose.material3.Icon
import androidx.compose.material3.IconButton
import androidx.compose.material3.OutlinedTextField
import androidx.compose.material3.OutlinedTextFieldDefaults
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.draw.shadow
import androidx.compose.ui.geometry.Offset
import androidx.compose.ui.geometry.Size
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
import com.example.ui.theme.LiquidAmberGold
import com.example.ui.theme.OsosCyan
import com.example.ui.theme.OsosEmerald
import com.example.ui.theme.liquidGlassButton
import kotlin.math.cos
import kotlin.math.sin

/**
 * Apple-style Liquid Dynamic Island with Iridescent Rainbow Refraction and Multi-App command support.
 * 100% deterministic local control without external AI.
 */
@Composable
fun AppleLiquidIslandOverlay(
    isOpen: Boolean,
    onDismiss: () -> Unit,
    onExecuteCommand: (command: String, onResult: (Boolean, String) -> Unit) -> Unit
) {
    if (!isOpen) return

    var inputText by remember { mutableStateOf("") }
    var responseMessage by remember { mutableStateOf<String?>(null) }
    var isSuccessResponse by remember { mutableStateOf<Boolean?>(null) }
    var isExpanded by remember { mutableStateOf(false) }

    val focusManager = LocalFocusManager.current

    LaunchedEffect(Unit) {
        kotlinx.coroutines.delay(300)
        isExpanded = true
    }

    val infiniteTransition = rememberInfiniteTransition(label = "liquid_orb")
    val liquidPhase by infiniteTransition.animateFloat(
        initialValue = 0f,
        targetValue = 360f,
        animationSpec = infiniteRepeatable(
            animation = tween(4000, easing = LinearEasing),
            repeatMode = RepeatMode.Restart
        ),
        label = "liquidPhase"
    )

    val capsuleWidth by animateDpAsState(
        targetValue = if (isExpanded) 360.dp else 120.dp,
        animationSpec = spring(dampingRatio = 0.72f, stiffness = 320f),
        label = "capsuleWidth"
    )

    val capsuleHeight by animateDpAsState(
        targetValue = if (isExpanded) (if (responseMessage != null) 225.dp else 148.dp) else 44.dp,
        animationSpec = spring(dampingRatio = 0.75f, stiffness = 300f),
        label = "capsuleHeight"
    )

    val runCommand: (String) -> Unit = { cmd ->
        val trimmed = cmd.trim()
        if (trimmed.isNotEmpty()) {
            focusManager.clearFocus()
            onExecuteCommand(trimmed) { success, reply ->
                isSuccessResponse = success
                responseMessage = reply
            }
            inputText = ""
        }
    }

    Box(
        modifier = Modifier
            .fillMaxSize()
            .background(Color(0xFF050A14).copy(alpha = 0.24f))
            .clickable(
                interactionSource = remember { MutableInteractionSource() },
                indication = null
            ) { onDismiss() }
            .statusBarsPadding(),
        contentAlignment = Alignment.TopCenter
    ) {
        Column(
            horizontalAlignment = Alignment.CenterHorizontally,
            modifier = Modifier.padding(top = 10.dp)
        ) {
            Box(
                modifier = Modifier
                    .width(capsuleWidth)
                    .height(capsuleHeight)
                    .shadow(24.dp, RoundedCornerShape(30.dp), spotColor = LiquidAmberGold.copy(alpha = 0.45f))
                    .clip(RoundedCornerShape(30.dp))
                    .background(
                        Brush.verticalGradient(
                            listOf(
                                Color(0xFF1E1B24).copy(alpha = 0.66f),
                                Color(0xFF060812).copy(alpha = 0.78f)
                            )
                        )
                    )
                    .border(
                        1.5.dp,
                        Brush.sweepGradient(
                            listOf(
                                Color(0xFFFFB74D).copy(alpha = 0.85f),
                                Color(0xFFEC4899).copy(alpha = 0.85f),
                                Color(0xFFA855F7).copy(alpha = 0.85f),
                                Color(0xFF00E5FF).copy(alpha = 0.85f),
                                Color(0xFFFFB74D).copy(alpha = 0.85f)
                            )
                        ),
                        RoundedCornerShape(30.dp)
                    )
                    .clickable(
                        interactionSource = remember { MutableInteractionSource() },
                        indication = null
                    ) { }
            ) {
                Canvas(modifier = Modifier.fillMaxSize()) {
                    val w = size.width
                    val h = size.height
                    drawArc(
                        brush = Brush.horizontalGradient(
                            listOf(
                                Color.Transparent,
                                Color.White.copy(alpha = 0.50f),
                                LiquidAmberGold.copy(alpha = 0.55f),
                                Color(0xFF00E5FF).copy(alpha = 0.50f),
                                Color.Transparent
                            )
                        ),
                        startAngle = 180f,
                        sweepAngle = 180f,
                        useCenter = false,
                        topLeft = Offset(w * 0.15f, 2f),
                        size = Size(w * 0.70f, h * 0.4f),
                        style = Stroke(width = 2.5f, cap = StrokeCap.Round)
                    )
                    val rad = (liquidPhase * Math.PI / 180.0).toFloat()
                    val cx = w / 2f + cos(rad) * 6f
                    val cy = 18f + sin(rad) * 3f
                    drawCircle(
                        brush = Brush.radialGradient(
                            listOf(
                                LiquidAmberGold.copy(alpha = 0.28f),
                                Color(0xFFA855F7).copy(alpha = 0.20f),
                                Color.Transparent
                            ),
                            center = Offset(cx, cy),
                            radius = 45f
                        ),
                        radius = 45f,
                        center = Offset(cx, cy)
                    )
                }

                if (!isExpanded) {
                    Row(
                        modifier = Modifier.fillMaxSize(),
                        horizontalArrangement = Arrangement.Center,
                        verticalAlignment = Alignment.CenterVertically
                    ) {
                        Box(
                            modifier = Modifier
                                .size(12.dp)
                                .clip(CircleShape)
                                .background(Color.Black)
                                .border(1.dp, LiquidAmberGold, CircleShape)
                        )
                    }
                } else {
                    Column(
                        modifier = Modifier
                            .fillMaxSize()
                            .padding(horizontal = 16.dp, vertical = 10.dp),
                        verticalArrangement = Arrangement.SpaceBetween
                    ) {
                        Row(
                            modifier = Modifier.fillMaxWidth(),
                            verticalAlignment = Alignment.CenterVertically,
                            horizontalArrangement = Arrangement.SpaceBetween
                        ) {
                            Row(
                                verticalAlignment = Alignment.CenterVertically,
                                modifier = Modifier.weight(1f)
                            ) {
                                Icon(Icons.Default.Search, contentDescription = null, tint = LiquidAmberGold, modifier = Modifier.size(18.dp))
                                Spacer(modifier = Modifier.width(8.dp))
                                OutlinedTextField(
                                    value = inputText,
                                    onValueChange = { inputText = it },
                                    placeholder = {
                                        Text(
                                            text = "Напр. 'open camera и settings'...",
                                            color = Color(0xFF94A3B8),
                                            fontSize = 12.sp
                                        )
                                    },
                                    singleLine = true,
                                    colors = OutlinedTextFieldDefaults.colors(
                                        focusedTextColor = Color.White,
                                        unfocusedTextColor = Color.White,
                                        focusedBorderColor = Color.Transparent,
                                        unfocusedBorderColor = Color.Transparent,
                                        focusedContainerColor = Color.Transparent,
                                        unfocusedContainerColor = Color.Transparent
                                    ),
                                    modifier = Modifier.weight(1f)
                                )
                            }

                            Row(verticalAlignment = Alignment.CenterVertically) {
                                if (inputText.trim().isNotEmpty()) {
                                    IconButton(
                                        onClick = { runCommand(inputText) },
                                        modifier = Modifier.size(32.dp)
                                    ) {
                                        Icon(Icons.AutoMirrored.Filled.Send, contentDescription = "Изпрати", tint = LiquidAmberGold, modifier = Modifier.size(18.dp))
                                    }
                                } else {
                                    Icon(Icons.Default.Mic, contentDescription = "Микрофон", tint = Color.White.copy(alpha = 0.85f), modifier = Modifier.size(20.dp))
                                }

                                Spacer(modifier = Modifier.width(4.dp))

                                IconButton(onClick = onDismiss, modifier = Modifier.size(28.dp)) {
                                    Icon(Icons.Default.Close, contentDescription = "Затвори", tint = Color(0xFF94A3B8), modifier = Modifier.size(16.dp))
                                }
                            }
                        }

                        if (responseMessage != null) {
                            Box(
                                modifier = Modifier
                                    .fillMaxWidth()
                                    .liquidGlassButton(
                                        isSelected = false,
                                        accent = if (isSuccessResponse == true) OsosEmerald else Color(0xFFFF5252),
                                        shape = RoundedCornerShape(13.dp),
                                        opacity = 0.65f
                                    )
                                    .padding(horizontal = 12.dp, vertical = 7.dp)
                            ) {
                                Text(
                                    text = responseMessage!!,
                                    color = Color.White,
                                    fontSize = 11.sp,
                                    fontWeight = FontWeight.Medium,
                                    lineHeight = 15.sp
                                )
                            }
                        }

                        Row(
                            modifier = Modifier
                                .fillMaxWidth()
                                .horizontalScroll(rememberScrollState()),
                            horizontalArrangement = Arrangement.spacedBy(6.dp),
                            verticalAlignment = Alignment.CenterVertically
                        ) {
                            LiquidChip("📷+⚙️ Камера & Настройки") { runCommand("отвори камера и настройки") }
                            LiquidChip("📁+📝 Файлове & Бележки") { runCommand("отвори файлове и бележки") }
                            LiquidChip("🚀 Drift 1") { runCommand("drift 1") }
                            LiquidChip("🔦 Фенер") { runCommand("torch") }
                            LiquidChip("⚡ Turbo 4.2G") { runCommand("turbo") }
                            LiquidChip("🧹 Изчисти") { runCommand("почисти") }
                            LiquidChip("🔒 Заключи") { runCommand("lock") }
                        }
                    }
                }
            }

            Spacer(modifier = Modifier.height(10.dp))

            Text(
                text = "✨ Multi-App Liquid Island • 2x докосване • 0% AI",
                color = Color(0xFF94A3B8),
                fontSize = 10.sp,
                fontFamily = FontFamily.Monospace,
                textAlign = TextAlign.Center
            )
        }
    }
}

@Composable
private fun LiquidChip(
    label: String,
    onClick: () -> Unit
) {
    Box(
        modifier = Modifier
            .liquidGlassButton(shape = RoundedCornerShape(11.dp), opacity = 0.55f)
            .clickable { onClick() }
            .padding(horizontal = 10.dp, vertical = 5.dp)
    ) {
        Text(
            text = label,
            color = Color.White,
            fontSize = 11.sp,
            fontWeight = FontWeight.Medium
        )
    }
}
