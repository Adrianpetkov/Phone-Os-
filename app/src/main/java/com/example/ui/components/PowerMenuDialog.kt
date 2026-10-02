package com.example.ui.components

import androidx.compose.foundation.background
import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.Close
import androidx.compose.material.icons.filled.Lock
import androidx.compose.material.icons.filled.PowerSettingsNew
import androidx.compose.material.icons.filled.RestartAlt
import androidx.compose.material3.BasicAlertDialog
import androidx.compose.material3.ExperimentalMaterial3Api
import androidx.compose.material3.Icon
import androidx.compose.material3.IconButton
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.vector.ImageVector
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import com.example.ui.theme.OsosCyan

@OptIn(ExperimentalMaterial3Api::class)
@Composable
fun PowerMenuDialog(
    isOpen: Boolean,
    onDismiss: () -> Unit,
    onReboot: () -> Unit,
    onPowerOff: () -> Unit,
    onLock: (() -> Unit)? = null
) {
    if (!isOpen) return

    BasicAlertDialog(onDismissRequest = onDismiss) {
        Box(
            modifier = Modifier
                .clip(RoundedCornerShape(24.dp))
                .background(Color(0xFF0F1726))
                .padding(24.dp)
        ) {
            Column(
                modifier = Modifier.fillMaxWidth(),
                horizontalAlignment = Alignment.CenterHorizontally
            ) {
                // Header
                Row(
                    modifier = Modifier.fillMaxWidth(),
                    horizontalArrangement = Arrangement.SpaceBetween,
                    verticalAlignment = Alignment.CenterVertically
                ) {
                    Column {
                        Text(
                            text = "Osos Захранване",
                            color = Color.White,
                            fontSize = 18.sp,
                            fontWeight = FontWeight.Bold
                        )
                        Text(
                            text = "By: ososgroup MicroKernel",
                            color = OsosCyan,
                            fontSize = 11.sp
                        )
                    }
                    IconButton(onClick = onDismiss) {
                        Icon(
                            imageVector = Icons.Default.Close,
                            contentDescription = "Затвори",
                            tint = Color.Gray
                        )
                    }
                }

                Spacer(modifier = Modifier.height(24.dp))

                // Actions row
                Row(
                    modifier = Modifier.fillMaxWidth(),
                    horizontalArrangement = Arrangement.SpaceEvenly
                ) {
                    if (onLock != null) {
                        PowerActionButton(
                            icon = Icons.Default.Lock,
                            label = "Заключи",
                            sublabel = "Начален екран",
                            backgroundColor = Color(0xFF1E293B),
                            iconColor = OsosCyan,
                            onClick = {
                                onDismiss()
                                onLock()
                            }
                        )
                    }

                    PowerActionButton(
                        icon = Icons.Default.RestartAlt,
                        label = "Рестарт",
                        sublabel = "Зареди ядрото",
                        backgroundColor = Color(0xFF1E3A8A),
                        iconColor = OsosCyan,
                        onClick = onReboot
                    )

                    PowerActionButton(
                        icon = Icons.Default.PowerSettingsNew,
                        label = "Изключи",
                        sublabel = "Спри захранване",
                        backgroundColor = Color(0xFF7F1D1D),
                        iconColor = Color(0xFFFF6B6B),
                        onClick = onPowerOff
                    )
                }

                Spacer(modifier = Modifier.height(16.dp))
                Text(
                    text = "При рестартиране ще видите черния начален екран на Osos с анимация.",
                    color = Color(0xFF94A3B8),
                    fontSize = 11.sp,
                    textAlign = androidx.compose.ui.text.style.TextAlign.Center
                )
            }
        }
    }
}

@Composable
private fun PowerActionButton(
    icon: ImageVector,
    label: String,
    sublabel: String,
    backgroundColor: Color,
    iconColor: Color,
    onClick: () -> Unit
) {
    Column(
        horizontalAlignment = Alignment.CenterHorizontally,
        modifier = Modifier
            .clip(RoundedCornerShape(16.dp))
            .clickable { onClick() }
            .padding(12.dp)
    ) {
        Box(
            modifier = Modifier
                .size(62.dp)
                .clip(CircleShape)
                .background(backgroundColor),
            contentAlignment = Alignment.Center
        ) {
            Icon(
                imageVector = icon,
                contentDescription = label,
                tint = iconColor,
                modifier = Modifier.size(32.dp)
            )
        }
        Spacer(modifier = Modifier.height(8.dp))
        Text(
            text = label,
            color = Color.White,
            fontSize = 14.sp,
            fontWeight = FontWeight.Bold
        )
        Text(
            text = sublabel,
            color = Color(0xFF94A3B8),
            fontSize = 10.sp
        )
    }
}
