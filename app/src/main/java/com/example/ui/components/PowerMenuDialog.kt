package com.example.ui.components

import androidx.compose.animation.AnimatedVisibility
import androidx.compose.animation.core.spring
import androidx.compose.animation.core.tween
import androidx.compose.animation.fadeIn
import androidx.compose.animation.fadeOut
import androidx.compose.animation.scaleIn
import androidx.compose.animation.scaleOut
import androidx.compose.foundation.background
import androidx.compose.foundation.border
import androidx.compose.foundation.clickable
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
import androidx.compose.foundation.layout.widthIn
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.Close
import androidx.compose.material.icons.filled.Lock
import androidx.compose.material.icons.filled.PowerSettingsNew
import androidx.compose.material.icons.filled.RestartAlt
import androidx.compose.material3.Icon
import androidx.compose.material3.IconButton
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.graphics.Brush
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.vector.ImageVector
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.text.font.FontFamily
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import com.example.ui.theme.LiquidAmberGold
import com.example.ui.theme.OsosCyan
import com.example.ui.theme.getLiquidGlassPalette
import com.example.ui.theme.liquidGlassButton
import com.example.ui.theme.liquidGlassSurface

@Composable
fun PowerMenuDialog(
    isOpen: Boolean,
    onDismiss: () -> Unit,
    onReboot: () -> Unit,
    onPowerOff: () -> Unit,
    onLock: (() -> Unit)? = null
) {
    val palette = getLiquidGlassPalette("Liquid Amber")

    AnimatedVisibility(
        visible = isOpen,
        enter = fadeIn(tween(145)) + scaleIn(
            initialScale = 0.90f,
            animationSpec = spring(dampingRatio = 0.86f, stiffness = 620f)
        ),
        exit = fadeOut(tween(120)) + scaleOut(targetScale = 0.92f, animationSpec = tween(135))
    ) {
        // Light frosted veil directly over the live 34dp Gaussian-blurred desktop/app
        Box(
            modifier = Modifier
                .fillMaxSize()
                .background(Color(0xFF050A14).copy(alpha = 0.26f))
                .clickable { onDismiss() }
                .statusBarsPadding()
                .navigationBarsPadding()
                .padding(horizontal = 20.dp),
            contentAlignment = Alignment.Center
        ) {
            Column(
                modifier = Modifier
                    .widthIn(max = 420.dp)
                    .fillMaxWidth()
                    .liquidGlassSurface(
                        shape = RoundedCornerShape(30.dp),
                        opacity = 0.48f,
                        palette = palette,
                        borderWidth = 1.4.dp
                    )
                    .clickable(enabled = false) {}
                    .padding(22.dp),
                horizontalAlignment = Alignment.CenterHorizontally
            ) {
                Row(
                    modifier = Modifier.fillMaxWidth(),
                    horizontalArrangement = Arrangement.SpaceBetween,
                    verticalAlignment = Alignment.CenterVertically
                ) {
                    Column {
                        Text(
                            text = "Захранване на Osos",
                            color = Color.White,
                            fontSize = 18.sp,
                            fontWeight = FontWeight.Bold
                        )
                        Text(
                            text = "Drift 1.0 • Liquid Glass",
                            color = OsosCyan,
                            fontSize = 11.sp,
                            fontFamily = FontFamily.Monospace
                        )
                    }
                    IconButton(
                        onClick = onDismiss,
                        modifier = Modifier
                            .size(36.dp)
                            .liquidGlassButton(shape = RoundedCornerShape(12.dp), opacity = 0.45f)
                    ) {
                        Icon(
                            imageVector = Icons.Default.Close,
                            contentDescription = "Затвори",
                            tint = Color.White,
                            modifier = Modifier.size(18.dp)
                        )
                    }
                }

                Spacer(modifier = Modifier.height(18.dp))

                Column(
                    modifier = Modifier.fillMaxWidth(),
                    verticalArrangement = Arrangement.spacedBy(12.dp)
                ) {
                    if (onLock != null) {
                        PowerGlassActionCard(
                            icon = Icons.Default.Lock,
                            title = "Заключен екран",
                            subtitle = "Заключи екрана веднага с Origin Liquid UI",
                            accentColor = OsosCyan,
                            tag = "power_lock_button",
                            onClick = {
                                onDismiss()
                                onLock()
                            }
                        )
                    }

                    PowerGlassActionCard(
                        icon = Icons.Default.RestartAlt,
                        title = "Рестартиране",
                        subtitle = "Презареди ядрото и приложи актуализациите",
                        accentColor = LiquidAmberGold,
                        tag = "power_reboot_button",
                        onClick = onReboot
                    )

                    PowerGlassActionCard(
                        icon = Icons.Default.PowerSettingsNew,
                        title = "Изключване",
                        subtitle = "Безопасно спиране на устройството Osos",
                        accentColor = Color(0xFFFF6B6B),
                        tag = "power_off_button",
                        onClick = onPowerOff
                    )
                }

                Spacer(modifier = Modifier.height(16.dp))

                Box(
                    modifier = Modifier
                        .fillMaxWidth()
                        .height(46.dp)
                        .liquidGlassButton(isSelected = false, shape = RoundedCornerShape(16.dp), opacity = 0.45f)
                        .clickable { onDismiss() },
                    contentAlignment = Alignment.Center
                ) {
                    Text(
                        text = "Отказ",
                        color = Color.White,
                        fontSize = 13.sp,
                        fontWeight = FontWeight.SemiBold,
                        textAlign = TextAlign.Center
                    )
                }
            }
        }
    }
}

@Composable
private fun PowerGlassActionCard(
    icon: ImageVector,
    title: String,
    subtitle: String,
    accentColor: Color,
    tag: String,
    onClick: () -> Unit
) {
    Row(
        verticalAlignment = Alignment.CenterVertically,
        modifier = Modifier
            .fillMaxWidth()
            .clip(RoundedCornerShape(20.dp))
            .background(
                Brush.horizontalGradient(
                    listOf(
                        accentColor.copy(alpha = 0.22f),
                        Color.White.copy(alpha = 0.08f)
                    )
                )
            )
            .border(
                width = 1.2.dp,
                brush = Brush.linearGradient(
                    listOf(
                        Color.White.copy(alpha = 0.58f),
                        accentColor.copy(alpha = 0.55f),
                        Color.White.copy(alpha = 0.16f)
                    )
                ),
                shape = RoundedCornerShape(20.dp)
            )
            .clickable { onClick() }
            .padding(horizontal = 14.dp, vertical = 14.dp)
            .testTag(tag)
    ) {
        Box(
            modifier = Modifier
                .size(48.dp)
                .clip(RoundedCornerShape(15.dp))
                .background(accentColor.copy(alpha = 0.26f))
                .border(1.dp, Color.White.copy(alpha = 0.52f), RoundedCornerShape(15.dp)),
            contentAlignment = Alignment.Center
        ) {
            Icon(
                imageVector = icon,
                contentDescription = title,
                tint = accentColor,
                modifier = Modifier.size(26.dp)
            )
        }
        Spacer(modifier = Modifier.width(14.dp))
        Column(modifier = Modifier.weight(1f)) {
            Text(
                text = title,
                color = Color.White,
                fontSize = 15.sp,
                fontWeight = FontWeight.Bold
            )
            Spacer(modifier = Modifier.height(2.dp))
            Text(
                text = subtitle,
                color = Color.White.copy(alpha = 0.80f),
                fontSize = 11.sp
            )
        }
    }
}
