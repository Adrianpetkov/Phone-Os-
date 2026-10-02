package com.example.ui.apps

import androidx.compose.animation.AnimatedVisibility
import androidx.compose.animation.core.FastOutSlowInEasing
import androidx.compose.animation.core.RepeatMode
import androidx.compose.animation.core.animateFloat
import androidx.compose.animation.core.infiniteRepeatable
import androidx.compose.animation.core.rememberInfiniteTransition
import androidx.compose.animation.core.tween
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
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.foundation.verticalScroll
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.automirrored.filled.ArrowBack
import androidx.compose.material.icons.filled.AutoAwesome
import androidx.compose.material.icons.filled.Bolt
import androidx.compose.material.icons.filled.CallEnd
import androidx.compose.material.icons.filled.Cameraswitch
import androidx.compose.material.icons.filled.GraphicEq
import androidx.compose.material.icons.filled.Mic
import androidx.compose.material.icons.filled.MicOff
import androidx.compose.material.icons.filled.Security
import androidx.compose.material.icons.filled.VideoCall
import androidx.compose.material.icons.filled.Videocam
import androidx.compose.material.icons.filled.VideocamOff
import androidx.compose.material.icons.filled.WbIncandescent
import androidx.compose.material3.Button
import androidx.compose.material3.ButtonDefaults
import androidx.compose.material3.Card
import androidx.compose.material3.CardDefaults
import androidx.compose.material3.Icon
import androidx.compose.material3.IconButton
import androidx.compose.material3.Slider
import androidx.compose.material3.SliderDefaults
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
import androidx.compose.ui.graphics.Brush
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.text.font.FontFamily
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import com.example.model.VideoCallSettings
import com.example.model.VirtualBackground
import com.example.ui.theme.OsosCyan
import com.example.ui.theme.OsosEmerald

@Composable
fun VideoCallSettingsApp(
    settings: VideoCallSettings,
    onUpdateVirtualBackground: (VirtualBackground) -> Unit,
    onToggleBeauty: (Boolean) -> Unit,
    onSetBeautyStrength: (Float) -> Unit,
    onToggleLighting: (Boolean) -> Unit,
    onToggleNoiseSuppression: (Boolean) -> Unit,
    onToggleLowLatency: (Boolean) -> Unit,
    onSetResolution: (String) -> Unit,
    onToggleCall: () -> Unit,
    onClose: () -> Unit
) {
    if (settings.isCallActive) {
        ActiveVideoCallRoom(
            settings = settings,
            onEndCall = onToggleCall
        )
        return
    }

    val scrollState = rememberScrollState()

    Column(
        modifier = Modifier
            .fillMaxSize()
            .background(Color(0xFF070B12))
            .padding(16.dp)
            .verticalScroll(scrollState)
    ) {
        // Header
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
                    text = "Настройки за видео разговори",
                    color = Color.White,
                    fontSize = 17.sp,
                    fontWeight = FontWeight.Bold
                )
                Text(
                    text = "Osos Direct Telephony Core • ososgroup",
                    color = OsosCyan,
                    fontSize = 11.sp,
                    fontFamily = FontFamily.Monospace
                )
            }
            Spacer(modifier = Modifier.width(44.dp))
        }

        Spacer(modifier = Modifier.height(14.dp))

        // Live Virtual Background Camera Preview Box
        Card(
            modifier = Modifier
                .fillMaxWidth()
                .height(200.dp),
            colors = CardDefaults.cardColors(containerColor = Color(0xFF0F1726)),
            shape = RoundedCornerShape(20.dp)
        ) {
            Box(
                modifier = Modifier
                    .fillMaxSize()
                    .background(getVirtualBgBrush(settings.virtualBackground)),
                contentAlignment = Alignment.Center
            ) {
                // Mannequin / User silhouette with beauty glow simulation
                Box(
                    modifier = Modifier
                        .size(90.dp)
                        .clip(CircleShape)
                        .background(
                            if (settings.lightingBoost) Color(0xFF64B5F6) else Color(0xFF1E293B)
                        )
                        .border(
                            width = if (settings.beautyFilterEnabled) 3.dp else 1.dp,
                            color = if (settings.beautyFilterEnabled) OsosCyan else Color.White,
                            shape = CircleShape
                        ),
                    contentAlignment = Alignment.Center
                ) {
                    Icon(
                        imageVector = Icons.Default.Videocam,
                        contentDescription = null,
                        tint = Color.White,
                        modifier = Modifier.size(46.dp)
                    )
                }

                // Overlay badges
                Box(
                    modifier = Modifier
                        .align(Alignment.TopStart)
                        .padding(12.dp)
                        .clip(RoundedCornerShape(8.dp))
                        .background(Color.Black.copy(alpha = 0.6f))
                        .padding(horizontal = 8.dp, vertical = 4.dp)
                ) {
                    Text(
                        text = "Фон: ${settings.virtualBackground.label}",
                        color = Color.White,
                        fontSize = 10.sp
                    )
                }

                Box(
                    modifier = Modifier
                        .align(Alignment.BottomEnd)
                        .padding(12.dp)
                        .clip(RoundedCornerShape(8.dp))
                        .background(OsosEmerald.copy(alpha = 0.2f))
                        .padding(horizontal = 8.dp, vertical = 4.dp)
                ) {
                    Text(
                        text = "0.3ms P2P Direct",
                        color = OsosEmerald,
                        fontSize = 10.sp,
                        fontWeight = FontWeight.Bold,
                        fontFamily = FontFamily.Monospace
                    )
                }
            }
        }

        Spacer(modifier = Modifier.height(16.dp))

        // 1. Virtual Background Selection
        Text(
            text = "Виртуален фон за разговори",
            color = Color.White,
            fontSize = 14.sp,
            fontWeight = FontWeight.Bold
        )
        Spacer(modifier = Modifier.height(8.dp))
        Row(
            modifier = Modifier.fillMaxWidth(),
            horizontalArrangement = Arrangement.spacedBy(8.dp)
        ) {
            VirtualBackground.entries.forEach { bg ->
                val isSelected = bg == settings.virtualBackground
                Box(
                    modifier = Modifier
                        .weight(1f)
                        .clip(RoundedCornerShape(12.dp))
                        .background(if (isSelected) OsosCyan else Color(0xFF131B2A))
                        .clickable { onUpdateVirtualBackground(bg) }
                        .padding(vertical = 10.dp, horizontal = 4.dp),
                    contentAlignment = Alignment.Center
                ) {
                    Text(
                        text = bg.label.substringBefore(" "),
                        color = if (isSelected) Color.Black else Color.White,
                        fontSize = 11.sp,
                        fontWeight = if (isSelected) FontWeight.Bold else FontWeight.Normal,
                        maxLines = 1
                    )
                }
            }
        }

        Spacer(modifier = Modifier.height(20.dp))

        // 2. Video Enhancement Section
        Text(
            text = "Подобрения на видео и лице в реално време",
            color = Color.White,
            fontSize = 14.sp,
            fontWeight = FontWeight.Bold
        )
        Spacer(modifier = Modifier.height(8.dp))

        Card(
            colors = CardDefaults.cardColors(containerColor = Color(0xFF0F1726)),
            shape = RoundedCornerShape(16.dp)
        ) {
            Column(modifier = Modifier.padding(16.dp)) {
                // Beauty filter
                Row(
                    modifier = Modifier.fillMaxWidth(),
                    horizontalArrangement = Arrangement.SpaceBetween,
                    verticalAlignment = Alignment.CenterVertically
                ) {
                    Row(verticalAlignment = Alignment.CenterVertically) {
                        Icon(
                            imageVector = Icons.Default.AutoAwesome,
                            contentDescription = null,
                            tint = OsosCyan,
                            modifier = Modifier.size(20.dp)
                        )
                        Spacer(modifier = Modifier.width(10.dp))
                        Column {
                            Text("Филтър за изглаждане на кожата", color = Color.White, fontSize = 13.sp, fontWeight = FontWeight.SemiBold)
                            Text("Интелигентно изравняване на тена", color = Color(0xFF94A3B8), fontSize = 11.sp)
                        }
                    }
                    Switch(
                        checked = settings.beautyFilterEnabled,
                        onCheckedChange = onToggleBeauty,
                        colors = SwitchDefaults.colors(checkedThumbColor = Color.Black, checkedTrackColor = OsosCyan)
                    )
                }

                if (settings.beautyFilterEnabled) {
                    Spacer(modifier = Modifier.height(8.dp))
                    Row(verticalAlignment = Alignment.CenterVertically) {
                        Text("Сила:", color = Color(0xFF94A3B8), fontSize = 11.sp, modifier = Modifier.width(40.dp))
                        Slider(
                            value = settings.beautyStrength,
                            onValueChange = onSetBeautyStrength,
                            colors = SliderDefaults.colors(thumbColor = OsosCyan, activeTrackColor = OsosCyan),
                            modifier = Modifier.weight(1f)
                        )
                        Text("${(settings.beautyStrength * 100).toInt()}%", color = OsosCyan, fontSize = 11.sp, fontFamily = FontFamily.Monospace)
                    }
                }

                Spacer(modifier = Modifier.height(14.dp))

                // Studio Lighting
                Row(
                    modifier = Modifier.fillMaxWidth(),
                    horizontalArrangement = Arrangement.SpaceBetween,
                    verticalAlignment = Alignment.CenterVertically
                ) {
                    Row(verticalAlignment = Alignment.CenterVertically) {
                        Icon(
                            imageVector = Icons.Default.WbIncandescent,
                            contentDescription = null,
                            tint = Color(0xFFFFD600),
                            modifier = Modifier.size(20.dp)
                        )
                        Spacer(modifier = Modifier.width(10.dp))
                        Column {
                            Text("Студийно осветяване (Studio Light)", color = Color.White, fontSize = 13.sp, fontWeight = FontWeight.SemiBold)
                            Text("Динамично повишаване на яркостта на лицето", color = Color(0xFF94A3B8), fontSize = 11.sp)
                        }
                    }
                    Switch(
                        checked = settings.lightingBoost,
                        onCheckedChange = onToggleLighting,
                        colors = SwitchDefaults.colors(checkedThumbColor = Color.Black, checkedTrackColor = Color(0xFFFFD600))
                    )
                }
            }
        }

        Spacer(modifier = Modifier.height(20.dp))

        // 3. Audio & Network Section
        Text(
            text = "Аудио филтри и протокол на ядрото",
            color = Color.White,
            fontSize = 14.sp,
            fontWeight = FontWeight.Bold
        )
        Spacer(modifier = Modifier.height(8.dp))

        Card(
            colors = CardDefaults.cardColors(containerColor = Color(0xFF0F1726)),
            shape = RoundedCornerShape(16.dp)
        ) {
            Column(modifier = Modifier.padding(16.dp)) {
                // Noise cancellation
                Row(
                    modifier = Modifier.fillMaxWidth(),
                    horizontalArrangement = Arrangement.SpaceBetween,
                    verticalAlignment = Alignment.CenterVertically
                ) {
                    Row(verticalAlignment = Alignment.CenterVertically) {
                        Icon(
                            imageVector = Icons.Default.GraphicEq,
                            contentDescription = null,
                            tint = OsosEmerald,
                            modifier = Modifier.size(20.dp)
                        )
                        Spacer(modifier = Modifier.width(10.dp))
                        Column {
                            Text("Osos DeepSound Изолиране на шум", color = Color.White, fontSize = 13.sp, fontWeight = FontWeight.SemiBold)
                            Text("Премахва фонови звуци, лай, клавиатури", color = Color(0xFF94A3B8), fontSize = 11.sp)
                        }
                    }
                    Switch(
                        checked = settings.noiseSuppressionEnabled,
                        onCheckedChange = onToggleNoiseSuppression,
                        colors = SwitchDefaults.colors(checkedThumbColor = Color.Black, checkedTrackColor = OsosEmerald)
                    )
                }

                Spacer(modifier = Modifier.height(14.dp))

                // Low Latency P2P Codec
                Row(
                    modifier = Modifier.fillMaxWidth(),
                    horizontalArrangement = Arrangement.SpaceBetween,
                    verticalAlignment = Alignment.CenterVertically
                ) {
                    Row(verticalAlignment = Alignment.CenterVertically) {
                        Icon(
                            imageVector = Icons.Default.Bolt,
                            contentDescription = null,
                            tint = OsosCyan,
                            modifier = Modifier.size(20.dp)
                        )
                        Spacer(modifier = Modifier.width(10.dp))
                        Column {
                            Text("Свръхбърз AV1-Osos Pro Кодек", color = Color.White, fontSize = 13.sp, fontWeight = FontWeight.SemiBold)
                            Text("0.3ms латентност през нативното ядро", color = Color(0xFF94A3B8), fontSize = 11.sp)
                        }
                    }
                    Switch(
                        checked = settings.lowLatencyCodec,
                        onCheckedChange = onToggleLowLatency,
                        colors = SwitchDefaults.colors(checkedThumbColor = Color.Black, checkedTrackColor = OsosCyan)
                    )
                }
            }
        }

        Spacer(modifier = Modifier.height(24.dp))

        // Launch Test Call Studio Button
        Button(
            onClick = onToggleCall,
            modifier = Modifier
                .fillMaxWidth()
                .height(54.dp),
            colors = ButtonDefaults.buttonColors(containerColor = OsosCyan),
            shape = RoundedCornerShape(16.dp)
        ) {
            Icon(
                imageVector = Icons.Default.VideoCall,
                contentDescription = null,
                tint = Color.Black,
                modifier = Modifier.size(24.dp)
            )
            Spacer(modifier = Modifier.width(8.dp))
            Text(
                text = "Стартирай тестово видео обаждане",
                color = Color.Black,
                fontSize = 15.sp,
                fontWeight = FontWeight.Bold
            )
        }

        Spacer(modifier = Modifier.height(20.dp))
    }
}

@Composable
private fun ActiveVideoCallRoom(
    settings: VideoCallSettings,
    onEndCall: () -> Unit
) {
    var isMuted by remember { mutableStateOf(false) }
    var isVideoOff by remember { mutableStateOf(false) }

    val infiniteTransition = rememberInfiniteTransition(label = "audio_wave")
    val waveScale by infiniteTransition.animateFloat(
        initialValue = 0.3f,
        targetValue = 1.0f,
        animationSpec = infiniteRepeatable(
            animation = tween(400, easing = FastOutSlowInEasing),
            repeatMode = RepeatMode.Reverse
        ),
        label = "wave"
    )

    Box(
        modifier = Modifier
            .fillMaxSize()
            .background(Color.Black)
    ) {
        // Main Video Feed (with virtual background applied)
        Box(
            modifier = Modifier
                .fillMaxSize()
                .background(getVirtualBgBrush(settings.virtualBackground)),
            contentAlignment = Alignment.Center
        ) {
            if (!isVideoOff) {
                Column(horizontalAlignment = Alignment.CenterHorizontally) {
                    Box(
                        modifier = Modifier
                            .size(140.dp)
                            .clip(CircleShape)
                            .background(if (settings.lightingBoost) Color(0xFF60A5FA) else Color(0xFF1E293B))
                            .border(3.dp, OsosCyan, CircleShape),
                        contentAlignment = Alignment.Center
                    ) {
                        Icon(
                            imageVector = Icons.Default.Videocam,
                            contentDescription = null,
                            tint = Color.White,
                            modifier = Modifier.size(72.dp)
                        )
                    }
                    Spacer(modifier = Modifier.height(16.dp))
                    Text(
                        text = "Osos Video Call Room (P2P)",
                        color = Color.White,
                        fontSize = 18.sp,
                        fontWeight = FontWeight.Bold
                    )
                    Text(
                        text = "Фон: ${settings.virtualBackground.label} • Красота: ${(settings.beautyStrength * 100).toInt()}%",
                        color = OsosCyan,
                        fontSize = 12.sp
                    )
                }
            } else {
                Text(
                    text = "Камерата е изключена",
                    color = Color(0xFF94A3B8),
                    fontSize = 16.sp
                )
            }
        }

        // Top Telemetry Banner
        Box(
            modifier = Modifier
                .fillMaxWidth()
                .padding(20.dp)
                .align(Alignment.TopCenter)
        ) {
            Card(
                colors = CardDefaults.cardColors(containerColor = Color.Black.copy(alpha = 0.7f)),
                shape = RoundedCornerShape(14.dp),
                modifier = Modifier.fillMaxWidth()
            ) {
                Row(
                    modifier = Modifier
                        .fillMaxWidth()
                        .padding(horizontal = 14.dp, vertical = 8.dp),
                    horizontalArrangement = Arrangement.SpaceBetween,
                    verticalAlignment = Alignment.CenterVertically
                ) {
                    Row(verticalAlignment = Alignment.CenterVertically) {
                        Icon(
                            imageVector = Icons.Default.Security,
                            contentDescription = null,
                            tint = OsosEmerald,
                            modifier = Modifier.size(16.dp)
                        )
                        Spacer(modifier = Modifier.width(6.dp))
                        Text(
                            text = "Криптирана P2P връзка • 0.3ms латентност",
                            color = Color.White,
                            fontSize = 11.sp,
                            fontFamily = FontFamily.Monospace
                        )
                    }

                    // Live Audio wave indicator
                    Row(
                        verticalAlignment = Alignment.CenterVertically,
                        horizontalArrangement = Arrangement.spacedBy(3.dp)
                    ) {
                        Box(modifier = Modifier.size(4.dp, (12 * waveScale).dp).background(OsosCyan))
                        Box(modifier = Modifier.size(4.dp, (18 * (1 - waveScale)).dp).background(OsosCyan))
                        Box(modifier = Modifier.size(4.dp, (14 * waveScale).dp).background(OsosCyan))
                    }
                }
            }
        }

        // Bottom Controls: Mute, Video, End Call
        Row(
            modifier = Modifier
                .fillMaxWidth()
                .padding(bottom = 36.dp)
                .align(Alignment.BottomCenter),
            horizontalArrangement = Arrangement.SpaceEvenly,
            verticalAlignment = Alignment.CenterVertically
        ) {
            IconButton(
                onClick = { isMuted = !isMuted },
                modifier = Modifier
                    .size(56.dp)
                    .clip(CircleShape)
                    .background(if (isMuted) Color(0xFF7F1D1D) else Color(0xFF1E293B))
            ) {
                Icon(
                    imageVector = if (isMuted) Icons.Default.MicOff else Icons.Default.Mic,
                    contentDescription = "Микрофон",
                    tint = Color.White,
                    modifier = Modifier.size(26.dp)
                )
            }

            // End Call Button
            IconButton(
                onClick = onEndCall,
                modifier = Modifier
                    .size(68.dp)
                    .clip(CircleShape)
                    .background(Color(0xFFDC2626))
            ) {
                Icon(
                    imageVector = Icons.Default.CallEnd,
                    contentDescription = "Прекрати",
                    tint = Color.White,
                    modifier = Modifier.size(34.dp)
                )
            }

            IconButton(
                onClick = { isVideoOff = !isVideoOff },
                modifier = Modifier
                    .size(56.dp)
                    .clip(CircleShape)
                    .background(if (isVideoOff) Color(0xFF7F1D1D) else Color(0xFF1E293B))
            ) {
                Icon(
                    imageVector = if (isVideoOff) Icons.Default.VideocamOff else Icons.Default.Videocam,
                    contentDescription = "Видео",
                    tint = Color.White,
                    modifier = Modifier.size(26.dp)
                )
            }
        }
    }
}

private fun getVirtualBgBrush(bg: VirtualBackground): Brush {
    return when (bg) {
        VirtualBackground.NONE -> Brush.verticalGradient(listOf(Color(0xFF0F172A), Color(0xFF020617)))
        VirtualBackground.STUDIO_BLUR -> Brush.radialGradient(listOf(Color(0xFF1E293B), Color(0xFF090D16)))
        VirtualBackground.CYBER_OFFICE -> Brush.linearGradient(listOf(Color(0xFF0F172A), Color(0xFF003847)))
        VirtualBackground.NEON_SPACE -> Brush.linearGradient(listOf(Color(0xFF3B0764), Color(0xFF082F49)))
        VirtualBackground.PITCH_BLACK -> Brush.verticalGradient(listOf(Color.Black, Color.Black))
    }
}
