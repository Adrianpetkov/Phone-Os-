package com.example.ui.boot

import androidx.compose.animation.core.FastOutSlowInEasing
import androidx.compose.animation.core.LinearEasing
import androidx.compose.animation.core.RepeatMode
import androidx.compose.animation.core.animateFloat
import androidx.compose.animation.core.infiniteRepeatable
import androidx.compose.animation.core.rememberInfiniteTransition
import androidx.compose.animation.core.tween
import androidx.compose.foundation.Canvas
import androidx.compose.foundation.background
import androidx.compose.foundation.clickable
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
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.Bolt
import androidx.compose.material3.Icon
import androidx.compose.material3.LinearProgressIndicator
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.remember
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.geometry.Offset
import androidx.compose.ui.graphics.Brush
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.StrokeCap
import androidx.compose.ui.graphics.drawscope.Stroke
import androidx.compose.ui.graphics.drawscope.rotate
import androidx.compose.ui.text.font.FontFamily
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import com.example.ui.theme.OsosCyan

@Composable
fun OsosBootScreen(
    progress: Float,
    logs: List<String>,
    onSkip: () -> Unit
) {
    val infiniteTransition = rememberInfiniteTransition(label = "boot_animation")

    // Pulsing glow for the logo
    val glowAlpha by infiniteTransition.animateFloat(
        initialValue = 0.4f,
        targetValue = 1.0f,
        animationSpec = infiniteRepeatable(
            animation = tween(900, easing = FastOutSlowInEasing),
            repeatMode = RepeatMode.Reverse
        ),
        label = "glow"
    )

    // Rotating microkernel orbit ring
    val ringRotation by infiniteTransition.animateFloat(
        initialValue = 0f,
        targetValue = 360f,
        animationSpec = infiniteRepeatable(
            animation = tween(2400, easing = LinearEasing),
            repeatMode = RepeatMode.Restart
        ),
        label = "rotation"
    )

    // Pure black AMOLED screen like Samsung Galaxy
    Box(
        modifier = Modifier
            .fillMaxSize()
            .background(Color.Black)
            .clickable(
                interactionSource = remember { MutableInteractionSource() },
                indication = null,
                onClick = onSkip
            ),
        contentAlignment = Alignment.Center
    ) {
        Column(
            modifier = Modifier
                .fillMaxSize()
                .padding(horizontal = 28.dp, vertical = 40.dp),
            horizontalAlignment = Alignment.CenterHorizontally,
            verticalArrangement = Arrangement.SpaceBetween
        ) {
            // Top minimal hardware notification
            Row(
                modifier = Modifier
                    .fillMaxWidth()
                    .padding(top = 16.dp),
                horizontalArrangement = Arrangement.Center,
                verticalAlignment = Alignment.CenterVertically
            ) {
                Icon(
                    imageVector = Icons.Default.Bolt,
                    contentDescription = null,
                    tint = OsosCyan.copy(alpha = glowAlpha),
                    modifier = Modifier.size(16.dp)
                )
                Spacer(modifier = Modifier.width(6.dp))
                Text(
                    text = "OSOS HYPER-FAST NATIVE MICROKERNEL 4.20 GHz",
                    color = Color(0xFF6B7280),
                    fontSize = 11.sp,
                    fontFamily = FontFamily.Monospace,
                    letterSpacing = 1.2.sp
                )
            }

            // Center: Animated Samsung-style White Osos Logo
            Column(
                horizontalAlignment = Alignment.CenterHorizontally,
                verticalArrangement = Arrangement.Center
            ) {
                // High-tech microkernel canvas animated icon
                Box(
                    modifier = Modifier.size(130.dp),
                    contentAlignment = Alignment.Center
                ) {
                    Canvas(modifier = Modifier.fillMaxSize()) {
                        val center = Offset(size.width / 2f, size.height / 2f)
                        val radius = size.minDimension / 2.6f

                        // Outer glowing pulse ring
                        drawCircle(
                            brush = Brush.radialGradient(
                                colors = listOf(
                                    OsosCyan.copy(alpha = 0.35f * glowAlpha),
                                    Color.Transparent
                                ),
                                center = center,
                                radius = radius * 1.8f
                            ),
                            center = center,
                            radius = radius * 1.6f
                        )

                        // Outer thin orbit ring
                        rotate(ringRotation, center) {
                            drawCircle(
                                color = Color.White.copy(alpha = 0.25f),
                                center = center,
                                radius = radius * 1.2f,
                                style = Stroke(width = 2.dp.toPx(), cap = StrokeCap.Round)
                            )
                            // Satellite node
                            drawCircle(
                                color = OsosCyan,
                                center = Offset(center.x + radius * 1.2f, center.y),
                                radius = 4.dp.toPx()
                            )
                        }

                        // Reverse inner cybernetic ring
                        rotate(-ringRotation * 1.5f, center) {
                            drawCircle(
                                color = Color.White.copy(alpha = 0.5f),
                                center = center,
                                radius = radius * 0.85f,
                                style = Stroke(
                                    width = 3.dp.toPx(),
                                    pathEffect = androidx.compose.ui.graphics.PathEffect.dashPathEffect(
                                        floatArrayOf(20f, 15f), 0f
                                    )
                                )
                            )
                        }

                        // Central core
                        drawCircle(
                            color = Color.White,
                            center = center,
                            radius = 9.dp.toPx()
                        )
                    }
                }

                Spacer(modifier = Modifier.height(16.dp))

                // Crisp White Osos Title (Samsung Boot Style)
                Text(
                    text = "Osos",
                    color = Color.White,
                    fontSize = 54.sp,
                    fontWeight = FontWeight.Bold,
                    letterSpacing = 4.sp,
                    textAlign = TextAlign.Center
                )

                Spacer(modifier = Modifier.height(6.dp))

                // By: ososgroup
                Text(
                    text = "By: ososgroup",
                    color = Color(0xFFE0E0E0),
                    fontSize = 18.sp,
                    fontWeight = FontWeight.SemiBold,
                    letterSpacing = 2.sp
                )

                Spacer(modifier = Modifier.height(18.dp))

                // Explicit notification: No real Android, pure custom system!
                Box(
                    modifier = Modifier
                        .clip(RoundedCornerShape(8.dp))
                        .background(Color(0xFF141A24))
                        .padding(horizontal = 14.dp, vertical = 8.dp)
                ) {
                    Column(horizontalAlignment = Alignment.CenterHorizontally) {
                        Text(
                            text = "Няма реален Android • 100% Собствено Ядро",
                            color = OsosCyan,
                            fontSize = 13.sp,
                            fontWeight = FontWeight.Bold,
                            textAlign = TextAlign.Center
                        )
                        Text(
                            text = "No Android runtime • Pure Osos Native MicroKernel",
                            color = Color(0xFF9E9E9E),
                            fontSize = 11.sp,
                            fontFamily = FontFamily.Monospace,
                            textAlign = TextAlign.Center
                        )
                    }
                }

                Spacer(modifier = Modifier.height(28.dp))

                // Smooth sleek progress bar
                LinearProgressIndicator(
                    progress = { progress },
                    modifier = Modifier
                        .width(220.dp)
                        .height(3.dp)
                        .clip(RoundedCornerShape(2.dp)),
                    color = Color.White,
                    trackColor = Color(0xFF212121),
                )
            }

            // Bottom: Lightning fast kernel log feed & Skip prompt
            Column(
                modifier = Modifier.fillMaxWidth(),
                horizontalAlignment = Alignment.CenterHorizontally
            ) {
                // Latest kernel boot log
                val latestLog = logs.lastOrNull() ?: "[0.0000s] Osos Hardware Direct Ready"
                Text(
                    text = latestLog,
                    color = Color(0xFF757575),
                    fontSize = 11.sp,
                    fontFamily = FontFamily.Monospace,
                    maxLines = 1,
                    textAlign = TextAlign.Center
                )

                Spacer(modifier = Modifier.height(12.dp))

                Text(
                    text = "Докоснете екрана за моментален вход",
                    color = Color(0xFF424242),
                    fontSize = 11.sp
                )
            }
        }
    }
}
