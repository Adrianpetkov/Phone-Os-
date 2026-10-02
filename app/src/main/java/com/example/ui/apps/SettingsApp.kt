package com.example.ui.apps

import androidx.compose.animation.AnimatedVisibility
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
import androidx.compose.material.icons.filled.AccessTime
import androidx.compose.material.icons.filled.Add
import androidx.compose.material.icons.filled.AutoAwesome
import androidx.compose.material.icons.filled.Bolt
import androidx.compose.material.icons.filled.CheckCircle
import androidx.compose.material.icons.filled.Delete
import androidx.compose.material.icons.filled.Download
import androidx.compose.material.icons.filled.Info
import androidx.compose.material.icons.filled.Lock
import androidx.compose.material.icons.filled.Palette
import androidx.compose.material.icons.filled.PowerSettingsNew
import androidx.compose.material.icons.filled.Refresh
import androidx.compose.material.icons.filled.RestartAlt
import androidx.compose.material.icons.filled.Science
import androidx.compose.material.icons.filled.Security
import androidx.compose.material.icons.filled.Shield
import androidx.compose.material.icons.filled.Storage
import androidx.compose.material.icons.filled.SystemUpdate
import androidx.compose.material.icons.filled.VerifiedUser
import androidx.compose.material.icons.filled.WbSunny
import androidx.compose.material3.Button
import androidx.compose.material3.ButtonDefaults
import androidx.compose.material3.Card
import androidx.compose.material3.CardDefaults
import androidx.compose.material3.CircularProgressIndicator
import androidx.compose.material3.Icon
import androidx.compose.material3.IconButton
import androidx.compose.material3.LinearProgressIndicator
import androidx.compose.material3.OutlinedTextField
import androidx.compose.material3.OutlinedTextFieldDefaults
import androidx.compose.material3.Switch
import androidx.compose.material3.SwitchDefaults
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableIntStateOf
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
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import com.example.model.CreatorItem
import com.example.model.KernelStats
import com.example.model.LockScreenSettings
import com.example.model.UpdateState
import com.example.ui.theme.OsosCyan
import com.example.ui.theme.OsosEmerald

@Composable
fun SettingsApp(
    updateState: UpdateState,
    kernelStats: KernelStats,
    lockScreenSettings: LockScreenSettings,
    creatorItems: List<CreatorItem> = emptyList(),
    onCheckForUpdates: () -> Unit,
    onStartDownloadUpdate: () -> Unit,
    onAccelerateDownload: () -> Unit,
    onRebootToInstall: () -> Unit,
    onToggleBetaProgram: (Boolean) -> Unit,
    onUpdateLockScreenSettings: (LockScreenSettings) -> Unit,
    onLockScreenNow: () -> Unit,
    onAddCreatorItem: (String, String, String) -> Unit,
    onDeleteCreatorItem: (String) -> Unit,
    onToggleAutoUpdateWifi: (Boolean) -> Unit,
    onToggleTurboMode: () -> Unit,
    onReboot: () -> Unit,
    onPowerOff: () -> Unit,
    onClose: () -> Unit
) {
    // 0 = About, 1 = Updates, 2 = Performance, 3 = Creator Studio, 4 = Lock Screen
    var selectedSection by remember { mutableIntStateOf(0) }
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
                    text = "Настройки на Osos",
                    color = Color.White,
                    fontSize = 18.sp,
                    fontWeight = FontWeight.Bold
                )
                Text(
                    text = "${updateState.currentVersion.substringBefore(" (")} • By: ososgroup",
                    color = OsosCyan,
                    fontSize = 10.sp,
                    fontFamily = FontFamily.Monospace
                )
            }
            Spacer(modifier = Modifier.width(44.dp))
        }

        Spacer(modifier = Modifier.height(14.dp))

        // Navigation Pills
        Row(
            modifier = Modifier.fillMaxWidth(),
            horizontalArrangement = Arrangement.spacedBy(6.dp)
        ) {
            SettingsTabPill("За системата", selectedSection == 0) { selectedSection = 0 }
            SettingsTabPill(
                label = if (updateState.availableUpdate != null && !updateState.isInstalled) "Актуализация (1)" else "Актуализация",
                isSelected = selectedSection == 1,
                hasBadge = updateState.availableUpdate != null && !updateState.isInstalled
            ) { selectedSection = 1 }
            SettingsTabPill("Ядро", selectedSection == 2) { selectedSection = 2 }
            SettingsTabPill(
                label = if (updateState.hasCreatorFeature) "Създаване 🎨" else "Създаване",
                isSelected = selectedSection == 3
            ) { selectedSection = 3 }
            SettingsTabPill(
                label = if (updateState.hasLockScreenFeature) "Начален екран 🕒" else "Екран",
                isSelected = selectedSection == 4
            ) { selectedSection = 4 }
        }

        Spacer(modifier = Modifier.height(18.dp))

        when (selectedSection) {
            0 -> AboutSystemSection(
                updateState = updateState,
                kernelStats = kernelStats,
                onReboot = onReboot,
                onPowerOff = onPowerOff
            )
            1 -> SystemUpdatesSection(
                updateState = updateState,
                onCheckForUpdates = onCheckForUpdates,
                onStartDownloadUpdate = onStartDownloadUpdate,
                onAccelerateDownload = onAccelerateDownload,
                onRebootToInstall = onRebootToInstall,
                onToggleBetaProgram = onToggleBetaProgram,
                onToggleAutoUpdateWifi = onToggleAutoUpdateWifi
            )
            2 -> KernelPerformanceSection(
                kernelStats = kernelStats,
                onToggleTurbo = onToggleTurboMode
            )
            3 -> CreatorStudioSection(
                hasCreatorFeature = updateState.hasCreatorFeature,
                creatorItems = creatorItems,
                onAddCreatorItem = onAddCreatorItem,
                onDeleteCreatorItem = onDeleteCreatorItem,
                onGoToUpdates = { selectedSection = 1 }
            )
            4 -> LockScreenSettingsSection(
                hasFeature = updateState.hasLockScreenFeature,
                settings = lockScreenSettings,
                onUpdateSettings = onUpdateLockScreenSettings,
                onLockNow = onLockScreenNow,
                onGoToUpdates = { selectedSection = 1 }
            )
        }
    }
}

@Composable
private fun SettingsTabPill(
    label: String,
    isSelected: Boolean,
    hasBadge: Boolean = false,
    onClick: () -> Unit
) {
    Box(
        modifier = Modifier
            .clip(RoundedCornerShape(12.dp))
            .background(if (isSelected) OsosCyan else Color(0xFF131B2A))
            .clickable { onClick() }
            .padding(horizontal = 10.dp, vertical = 8.dp),
        contentAlignment = Alignment.Center
    ) {
        Row(verticalAlignment = Alignment.CenterVertically) {
            Text(
                text = label,
                color = if (isSelected) Color.Black else Color.White,
                fontSize = 11.sp,
                fontWeight = if (isSelected) FontWeight.Bold else FontWeight.Normal
            )
            if (hasBadge) {
                Spacer(modifier = Modifier.width(4.dp))
                Box(
                    modifier = Modifier
                        .size(6.dp)
                        .clip(CircleShape)
                        .background(Color(0xFFFF1744))
                )
            }
        }
    }
}

@Composable
private fun AboutSystemSection(
    updateState: UpdateState,
    kernelStats: KernelStats,
    onReboot: () -> Unit,
    onPowerOff: () -> Unit
) {
    Column(modifier = Modifier.fillMaxWidth()) {
        Card(
            colors = CardDefaults.cardColors(containerColor = Color(0xFF0F1E36)),
            shape = RoundedCornerShape(18.dp),
            modifier = Modifier.fillMaxWidth()
        ) {
            Column(modifier = Modifier.padding(16.dp)) {
                Row(verticalAlignment = Alignment.CenterVertically) {
                    Icon(
                        imageVector = Icons.Default.Security,
                        contentDescription = null,
                        tint = OsosCyan,
                        modifier = Modifier.size(24.dp)
                    )
                    Spacer(modifier = Modifier.width(8.dp))
                    Text(
                        text = "Официална Сертификация на Ядрото",
                        color = Color.White,
                        fontSize = 14.sp,
                        fontWeight = FontWeight.Bold
                    )
                }

                Spacer(modifier = Modifier.height(8.dp))

                Text(
                    text = "Тази система НЕ съдържа реален Android! Тя оперира изцяло върху наша уникална нативна архитектура със собствено светкавично ядро Osos MicroKernel v6.1.",
                    color = Color(0xFFE2E8F0),
                    fontSize = 12.sp,
                    lineHeight = 18.sp
                )

                if (updateState.isInstalled) {
                    Spacer(modifier = Modifier.height(10.dp))
                    Box(
                        modifier = Modifier
                            .clip(RoundedCornerShape(8.dp))
                            .background(OsosEmerald.copy(alpha = 0.2f))
                            .padding(horizontal = 10.dp, vertical = 6.dp)
                    ) {
                        Row(verticalAlignment = Alignment.CenterVertically) {
                            Icon(
                                imageVector = Icons.Default.VerifiedUser,
                                contentDescription = null,
                                tint = OsosEmerald,
                                modifier = Modifier.size(16.dp)
                            )
                            Spacer(modifier = Modifier.width(6.dp))
                            Text(
                                text = "Нова защита Osos Shield v2.0 е активна • Функция за създаване отключена",
                                color = OsosEmerald,
                                fontSize = 11.sp,
                                fontWeight = FontWeight.Bold
                            )
                        }
                    }
                }

                Spacer(modifier = Modifier.height(6.dp))

                Text(
                    text = "Разработчик: ososgroup • Нулев симулативен overhead",
                    color = OsosCyan,
                    fontSize = 11.sp,
                    fontFamily = FontFamily.Monospace,
                    fontWeight = FontWeight.Bold
                )
            }
        }

        Spacer(modifier = Modifier.height(16.dp))

        // Device Specs List
        Card(
            colors = CardDefaults.cardColors(containerColor = Color(0xFF0F1726)),
            shape = RoundedCornerShape(18.dp),
            modifier = Modifier.fillMaxWidth()
        ) {
            Column(modifier = Modifier.padding(16.dp)) {
                SpecRow("Устройство", "Osos Phone Ultra")
                SpecRow("Версия на OS", updateState.currentVersion)
                SpecRow("Бета програма", if (updateState.isBetaEnrolled) "Записан (Insider Preview)" else "Изключена")
                SpecRow("Начален екран", if (updateState.hasLockScreenFeature) "Активен с часовник & време" else "Изисква Бета 1.2.0")
                SpecRow("Защита на ядрото", updateState.securityPatch)
                SpecRow("Подпис на създател", "By: ososgroup")
                SpecRow("Функция за създаване", if (updateState.hasCreatorFeature) "Активна (Включена в Настройки)" else "Предстояща")
                SpecRow("Архитектура", "AArch64 Pure Native")
                SpecRow("Оперативна памет (RAM)", "16 GB LPDDR5X (3.4 GB заети)")
                SpecRow("Хранилище", "512 GB OsFS Direct NVMe (7240 MB/s)")
            }
        }

        Spacer(modifier = Modifier.height(20.dp))

        // Power & Reboot Controls
        Text(
            text = "Управление на захранването",
            color = Color.White,
            fontSize = 14.sp,
            fontWeight = FontWeight.Bold
        )

        Spacer(modifier = Modifier.height(8.dp))

        Row(
            modifier = Modifier.fillMaxWidth(),
            horizontalArrangement = Arrangement.spacedBy(10.dp)
        ) {
            Button(
                onClick = onReboot,
                modifier = Modifier
                    .weight(1f)
                    .height(48.dp),
                colors = ButtonDefaults.buttonColors(containerColor = Color(0xFF1E3A8A)),
                shape = RoundedCornerShape(14.dp)
            ) {
                Icon(
                    imageVector = Icons.Default.RestartAlt,
                    contentDescription = null,
                    tint = OsosCyan,
                    modifier = Modifier.size(18.dp)
                )
                Spacer(modifier = Modifier.width(6.dp))
                Text("Рестарт", color = Color.White)
            }

            Button(
                onClick = onPowerOff,
                modifier = Modifier
                    .weight(1f)
                    .height(48.dp),
                colors = ButtonDefaults.buttonColors(containerColor = Color(0xFF7F1D1D)),
                shape = RoundedCornerShape(14.dp)
            ) {
                Icon(
                    imageVector = Icons.Default.PowerSettingsNew,
                    contentDescription = null,
                    tint = Color(0xFFFF6B6B),
                    modifier = Modifier.size(18.dp)
                )
                Spacer(modifier = Modifier.width(6.dp))
                Text("Изключи", color = Color.White)
            }
        }
    }
}

@Composable
private fun SystemUpdatesSection(
    updateState: UpdateState,
    onCheckForUpdates: () -> Unit,
    onStartDownloadUpdate: () -> Unit,
    onAccelerateDownload: () -> Unit,
    onRebootToInstall: () -> Unit,
    onToggleBetaProgram: (Boolean) -> Unit,
    onToggleAutoUpdateWifi: (Boolean) -> Unit
) {
    Column(modifier = Modifier.fillMaxWidth()) {
        Card(
            colors = CardDefaults.cardColors(containerColor = Color(0xFF0F1726)),
            shape = RoundedCornerShape(20.dp),
            modifier = Modifier.fillMaxWidth()
        ) {
            Column(
                modifier = Modifier.padding(20.dp),
                horizontalAlignment = Alignment.CenterHorizontally
            ) {
                // Status Icon
                Box(
                    modifier = Modifier
                        .size(72.dp)
                        .clip(CircleShape)
                        .background(
                            when {
                                updateState.isDownloading || updateState.isChecking -> Color(0xFF1E293B)
                                updateState.isDownloadedPendingInstall -> Color(0xFF1E3A8A)
                                updateState.availableUpdate != null && !updateState.isInstalled -> Color(0xFF004D5A)
                                else -> OsosEmerald.copy(alpha = 0.2f)
                            }
                        ),
                    contentAlignment = Alignment.Center
                ) {
                    when {
                        updateState.isDownloading || updateState.isChecking -> {
                            CircularProgressIndicator(
                                color = OsosCyan,
                                modifier = Modifier.size(38.dp),
                                strokeWidth = 3.dp
                            )
                        }
                        updateState.isDownloadedPendingInstall -> {
                            Icon(
                                imageVector = Icons.Default.RestartAlt,
                                contentDescription = null,
                                tint = OsosCyan,
                                modifier = Modifier.size(42.dp)
                            )
                        }
                        updateState.availableUpdate != null && !updateState.isInstalled -> {
                            Icon(
                                imageVector = Icons.Default.Download,
                                contentDescription = null,
                                tint = OsosCyan,
                                modifier = Modifier.size(42.dp)
                            )
                        }
                        else -> {
                            Icon(
                                imageVector = Icons.Default.CheckCircle,
                                contentDescription = null,
                                tint = OsosEmerald,
                                modifier = Modifier.size(42.dp)
                            )
                        }
                    }
                }

                Spacer(modifier = Modifier.height(14.dp))

                Text(
                    text = when {
                        updateState.isDownloading -> "Изтегляне на актуализация (10 мин.)..."
                        updateState.isDownloadedPendingInstall -> "Готова за инсталиране при рестарт!"
                        updateState.isChecking -> "Проверка за актуализации..."
                        updateState.availableUpdate != null && !updateState.isInstalled -> "Налична е нова актуализация!"
                        else -> "Системата е напълно актуална"
                    },
                    color = Color.White,
                    fontSize = 17.sp,
                    fontWeight = FontWeight.Bold,
                    textAlign = TextAlign.Center
                )

                Spacer(modifier = Modifier.height(6.dp))

                Text(
                    text = when {
                        updateState.isDownloading -> updateState.checkStep
                        updateState.isDownloadedPendingInstall ->
                            "Пакетът е изтеглен на 100%! Рестартирайте телефона, за да се инсталира на началния екран с 10-минутния таймер и проценти."
                        updateState.isChecking -> updateState.checkStep
                        updateState.availableUpdate != null && !updateState.isInstalled ->
                            "Намерен е нов пакет: ${updateState.availableUpdate.version} (${updateState.availableUpdate.sizeMb} MB)"
                        else -> updateState.statusMessage
                    },
                    color = if (updateState.isDownloading || updateState.isChecking) OsosCyan else Color(0xFF94A3B8),
                    fontSize = 12.sp,
                    textAlign = TextAlign.Center
                )

                if (updateState.isDownloading) {
                    Spacer(modifier = Modifier.height(14.dp))
                    LinearProgressIndicator(
                        progress = { updateState.downloadProgress },
                        modifier = Modifier
                            .fillMaxWidth()
                            .height(8.dp)
                            .clip(RoundedCornerShape(4.dp)),
                        color = OsosCyan,
                        trackColor = Color(0xFF1E293B)
                    )
                    Spacer(modifier = Modifier.height(8.dp))
                    Row(
                        modifier = Modifier.fillMaxWidth(),
                        horizontalArrangement = Arrangement.SpaceBetween
                    ) {
                        Text(
                            text = "${(updateState.downloadProgress * 100).toInt()}% завършени",
                            color = OsosCyan,
                            fontSize = 12.sp,
                            fontWeight = FontWeight.Bold,
                            fontFamily = FontFamily.Monospace
                        )
                        Text(
                            text = "Оставащо време: ${String.format("%02d:%02d", updateState.downloadRemainingSeconds / 60, updateState.downloadRemainingSeconds % 60)} мин.",
                            color = Color(0xFF94A3B8),
                            fontSize = 12.sp,
                            fontFamily = FontFamily.Monospace
                        )
                    }
                }

                Spacer(modifier = Modifier.height(10.dp))

                Text(
                    text = "Последна проверка: ${updateState.lastChecked}",
                    color = Color(0xFF64748B),
                    fontSize = 11.sp,
                    fontFamily = FontFamily.Monospace
                )

                Spacer(modifier = Modifier.height(18.dp))

                // Action Buttons
                when {
                    updateState.isDownloading -> {
                        Button(
                            onClick = onAccelerateDownload,
                            modifier = Modifier
                                .fillMaxWidth()
                                .height(48.dp),
                            colors = ButtonDefaults.buttonColors(containerColor = Color(0xFF1E293B)),
                            shape = RoundedCornerShape(14.dp),
                            border = androidx.compose.foundation.BorderStroke(1.dp, OsosCyan)
                        ) {
                            Icon(
                                imageVector = Icons.Default.Bolt,
                                contentDescription = null,
                                tint = OsosCyan,
                                modifier = Modifier.size(18.dp)
                            )
                            Spacer(modifier = Modifier.width(6.dp))
                            Text(
                                text = "Ускори изтеглянето (Турбо 4.2GHz)",
                                color = Color.White,
                                fontSize = 13.sp,
                                fontWeight = FontWeight.Bold
                            )
                        }
                    }

                    updateState.isDownloadedPendingInstall -> {
                        Button(
                            onClick = onRebootToInstall,
                            modifier = Modifier
                                .fillMaxWidth()
                                .height(52.dp),
                            colors = ButtonDefaults.buttonColors(containerColor = OsosCyan),
                            shape = RoundedCornerShape(14.dp)
                        ) {
                            Icon(
                                imageVector = Icons.Default.RestartAlt,
                                contentDescription = null,
                                tint = Color.Black,
                                modifier = Modifier.size(20.dp)
                            )
                            Spacer(modifier = Modifier.width(8.dp))
                            Text(
                                text = "Рестартирай за инсталиране на екрана",
                                color = Color.Black,
                                fontWeight = FontWeight.Bold,
                                fontSize = 13.sp
                            )
                        }
                    }

                    updateState.availableUpdate != null && !updateState.isInstalled -> {
                        Button(
                            onClick = onStartDownloadUpdate,
                            modifier = Modifier
                                .fillMaxWidth()
                                .height(52.dp),
                            colors = ButtonDefaults.buttonColors(containerColor = OsosCyan),
                            shape = RoundedCornerShape(14.dp)
                        ) {
                            Icon(
                                imageVector = Icons.Default.Download,
                                contentDescription = null,
                                tint = Color.Black,
                                modifier = Modifier.size(20.dp)
                            )
                            Spacer(modifier = Modifier.width(8.dp))
                            Text(
                                text = "Изтегли актуализацията (${updateState.availableUpdate.sizeMb} MB • ~10 мин)",
                                color = Color.Black,
                                fontWeight = FontWeight.Bold,
                                fontSize = 13.sp
                            )
                        }
                    }

                    else -> {
                        Button(
                            onClick = onCheckForUpdates,
                            enabled = !updateState.isChecking,
                            modifier = Modifier
                                .fillMaxWidth()
                                .height(50.dp),
                            colors = ButtonDefaults.buttonColors(containerColor = OsosCyan),
                            shape = RoundedCornerShape(14.dp)
                        ) {
                            Icon(
                                imageVector = Icons.Default.Refresh,
                                contentDescription = null,
                                tint = Color.Black,
                                modifier = Modifier.size(18.dp)
                            )
                            Spacer(modifier = Modifier.width(6.dp))
                            Text(
                                text = if (updateState.isChecking) "Сканиране..." else "Проверка за актуализации",
                                color = Color.Black,
                                fontWeight = FontWeight.Bold,
                                fontSize = 14.sp
                            )
                        }
                    }
                }
            }
        }

        Spacer(modifier = Modifier.height(16.dp))

        // Osos Beta Program Card
        Card(
            colors = CardDefaults.cardColors(containerColor = Color(0xFF131D2E)),
            shape = RoundedCornerShape(18.dp),
            modifier = Modifier.fillMaxWidth()
        ) {
            Column(modifier = Modifier.padding(16.dp)) {
                Row(
                    modifier = Modifier.fillMaxWidth(),
                    horizontalArrangement = Arrangement.SpaceBetween,
                    verticalAlignment = Alignment.CenterVertically
                ) {
                    Row(verticalAlignment = Alignment.CenterVertically) {
                        Box(
                            modifier = Modifier
                                .size(36.dp)
                                .clip(CircleShape)
                                .background(Color(0xFF818CF8).copy(alpha = 0.2f)),
                            contentAlignment = Alignment.Center
                        ) {
                            Icon(
                                imageVector = Icons.Default.Science,
                                contentDescription = null,
                                tint = Color(0xFF818CF8),
                                modifier = Modifier.size(20.dp)
                            )
                        }
                        Spacer(modifier = Modifier.width(10.dp))
                        Column {
                            Text(
                                text = "Osos Beta Програма",
                                color = Color.White,
                                fontSize = 14.sp,
                                fontWeight = FontWeight.Bold
                            )
                            Text(
                                text = "Предварителен достъп до нови функции",
                                color = Color(0xFF94A3B8),
                                fontSize = 11.sp
                            )
                        }
                    }
                    Switch(
                        checked = updateState.isBetaEnrolled,
                        onCheckedChange = { onToggleBetaProgram(it) },
                        colors = SwitchDefaults.colors(
                            checkedThumbColor = Color.Black,
                            checkedTrackColor = Color(0xFF818CF8)
                        )
                    )
                }

                Spacer(modifier = Modifier.height(10.dp))

                Text(
                    text = "Включете бета програмата, за да изтеглите предварителния ъпдейт Osos 1.2.0-BETA, който добавя нов интерактивен начален екран (Lock Screen) с голям часовник, време и прогноза за времето!",
                    color = Color(0xFFCBD5E1),
                    fontSize = 11.sp,
                    lineHeight = 16.sp
                )

                if (updateState.isBetaEnrolled && !updateState.isBetaInstalled) {
                    Spacer(modifier = Modifier.height(12.dp))
                    Button(
                        onClick = onCheckForUpdates,
                        modifier = Modifier
                            .fillMaxWidth()
                            .height(44.dp),
                        colors = ButtonDefaults.buttonColors(containerColor = Color(0xFF818CF8))
                    ) {
                        Icon(imageVector = Icons.Default.Download, contentDescription = null, tint = Color.Black)
                        Spacer(modifier = Modifier.width(6.dp))
                        Text("Изтегли бета ъпдейта (Начален екран)", color = Color.Black, fontWeight = FontWeight.Bold)
                    }
                }
            }
        }

        // Available or Installed Highlights
        Spacer(modifier = Modifier.height(16.dp))

        if (updateState.availableUpdate != null && !updateState.isInstalled) {
            Card(
                colors = CardDefaults.cardColors(containerColor = Color(0xFF0F1E36)),
                shape = RoundedCornerShape(18.dp),
                modifier = Modifier.fillMaxWidth()
            ) {
                Column(modifier = Modifier.padding(16.dp)) {
                    Row(verticalAlignment = Alignment.CenterVertically) {
                        Icon(
                            imageVector = Icons.Default.AutoAwesome,
                            contentDescription = null,
                            tint = OsosCyan,
                            modifier = Modifier.size(20.dp)
                        )
                        Spacer(modifier = Modifier.width(8.dp))
                        Text(
                            text = updateState.availableUpdate.title,
                            color = Color.White,
                            fontSize = 14.sp,
                            fontWeight = FontWeight.Bold
                        )
                    }
                    Spacer(modifier = Modifier.height(10.dp))
                    updateState.availableUpdate.changelog.forEach { item ->
                        Text(
                            text = item,
                            color = Color(0xFFCBD5E1),
                            fontSize = 12.sp,
                            lineHeight = 18.sp,
                            modifier = Modifier.padding(vertical = 3.dp)
                        )
                    }
                }
            }
        } else if (updateState.isInstalled) {
            Card(
                colors = CardDefaults.cardColors(containerColor = Color(0xFF0F291E)),
                shape = RoundedCornerShape(18.dp),
                modifier = Modifier.fillMaxWidth()
            ) {
                Column(modifier = Modifier.padding(16.dp)) {
                    Row(verticalAlignment = Alignment.CenterVertically) {
                        Icon(
                            imageVector = Icons.Default.Shield,
                            contentDescription = null,
                            tint = OsosEmerald,
                            modifier = Modifier.size(20.dp)
                        )
                        Spacer(modifier = Modifier.width(8.dp))
                        Text(
                            text = "Инсталирана и запаметена актуализация:",
                            color = Color.White,
                            fontSize = 14.sp,
                            fontWeight = FontWeight.Bold
                        )
                    }
                    Spacer(modifier = Modifier.height(8.dp))
                    ChangelogItem("🛡️ Устройството е подобрено с нова хардуерна защита Osos Shield v2.0.")
                    ChangelogItem("🎨 Добавена е нова функция от настройките за създаване (Студио за създаване).")
                    if (updateState.hasLockScreenFeature) {
                        ChangelogItem("🕒 Добавен е нов интерактивен начален екран с часовник, време и бързи бутони!")
                    }
                    ChangelogItem("⚡ Всички актуализации са запаметени трайно в ядрото на Osos.")
                }
            }
        }

        Spacer(modifier = Modifier.height(16.dp))

        // Auto update toggle
        Card(
            colors = CardDefaults.cardColors(containerColor = Color(0xFF0F1726)),
            shape = RoundedCornerShape(16.dp),
            modifier = Modifier.fillMaxWidth()
        ) {
            Row(
                modifier = Modifier
                    .fillMaxWidth()
                    .padding(16.dp),
                horizontalArrangement = Arrangement.SpaceBetween,
                verticalAlignment = Alignment.CenterVertically
            ) {
                Column(modifier = Modifier.weight(1f)) {
                    Text(
                        text = "Автоматична проверка през Wi-Fi",
                        color = Color.White,
                        fontSize = 13.sp,
                        fontWeight = FontWeight.SemiBold
                    )
                    Text(
                        text = "Проверява за критични пачове на ядрото на ososgroup",
                        color = Color(0xFF94A3B8),
                        fontSize = 11.sp
                    )
                }
                Switch(
                    checked = updateState.autoUpdateWifi,
                    onCheckedChange = onToggleAutoUpdateWifi,
                    colors = SwitchDefaults.colors(checkedThumbColor = Color.Black, checkedTrackColor = OsosCyan)
                )
            }
        }
    }
}

@Composable
private fun LockScreenSettingsSection(
    hasFeature: Boolean,
    settings: LockScreenSettings,
    onUpdateSettings: (LockScreenSettings) -> Unit,
    onLockNow: () -> Unit,
    onGoToUpdates: () -> Unit
) {
    Column(modifier = Modifier.fillMaxWidth()) {
        if (!hasFeature) {
            Card(
                colors = CardDefaults.cardColors(containerColor = Color(0xFF131B2A)),
                shape = RoundedCornerShape(18.dp),
                modifier = Modifier.fillMaxWidth()
            ) {
                Column(
                    modifier = Modifier.padding(20.dp),
                    horizontalAlignment = Alignment.CenterHorizontally
                ) {
                    Icon(
                        imageVector = Icons.Default.AccessTime,
                        contentDescription = null,
                        tint = Color(0xFF818CF8),
                        modifier = Modifier.size(54.dp)
                    )
                    Spacer(modifier = Modifier.height(12.dp))
                    Text(
                        text = "Началният екран е част от Бета Програмата",
                        color = Color.White,
                        fontSize = 16.sp,
                        fontWeight = FontWeight.Bold,
                        textAlign = TextAlign.Center
                    )
                    Spacer(modifier = Modifier.height(6.dp))
                    Text(
                        text = "Присъединете се към Osos Beta Програмата в раздел 'Актуализация', за да отключите началния екран с голям часовник, прогноза за времето и бързи преки пътища!",
                        color = Color(0xFF94A3B8),
                        fontSize = 12.sp,
                        textAlign = TextAlign.Center
                    )
                    Spacer(modifier = Modifier.height(16.dp))
                    Button(
                        onClick = onGoToUpdates,
                        colors = ButtonDefaults.buttonColors(containerColor = Color(0xFF818CF8))
                    ) {
                        Text("Отиди в Актуализации (Бета)", color = Color.Black, fontWeight = FontWeight.Bold)
                    }
                }
            }
            return
        }

        // Active Lock Screen Customizer
        Card(
            colors = CardDefaults.cardColors(containerColor = Color(0xFF0F1E36)),
            shape = RoundedCornerShape(18.dp),
            modifier = Modifier.fillMaxWidth()
        ) {
            Column(modifier = Modifier.padding(16.dp)) {
                Row(verticalAlignment = Alignment.CenterVertically) {
                    Icon(
                        imageVector = Icons.Default.AccessTime,
                        contentDescription = null,
                        tint = OsosCyan,
                        modifier = Modifier.size(22.dp)
                    )
                    Spacer(modifier = Modifier.width(8.dp))
                    Text(
                        text = "Начален екран (Lock Screen)",
                        color = Color.White,
                        fontSize = 16.sp,
                        fontWeight = FontWeight.Bold
                    )
                }
                Spacer(modifier = Modifier.height(6.dp))
                Text(
                    text = "Персонализирайте часовника, прогнозата за времето и бързите действия при включване на телефона.",
                    color = Color(0xFFCBD5E1),
                    fontSize = 11.sp
                )
            }
        }

        Spacer(modifier = Modifier.height(16.dp))

        // Settings options card
        Card(
            colors = CardDefaults.cardColors(containerColor = Color(0xFF0F1726)),
            shape = RoundedCornerShape(18.dp),
            modifier = Modifier.fillMaxWidth()
        ) {
            Column(modifier = Modifier.padding(16.dp)) {
                // Enable toggle
                Row(
                    modifier = Modifier.fillMaxWidth(),
                    horizontalArrangement = Arrangement.SpaceBetween,
                    verticalAlignment = Alignment.CenterVertically
                ) {
                    Column(modifier = Modifier.weight(1f)) {
                        Text("Показвай начален екран", color = Color.White, fontSize = 13.sp, fontWeight = FontWeight.Bold)
                        Text("Показва часовник и време при включване/събуждане", color = Color(0xFF94A3B8), fontSize = 11.sp)
                    }
                    Switch(
                        checked = settings.isEnabled,
                        onCheckedChange = { onUpdateSettings(settings.copy(isEnabled = it)) },
                        colors = SwitchDefaults.colors(checkedThumbColor = Color.Black, checkedTrackColor = OsosCyan)
                    )
                }

                Spacer(modifier = Modifier.height(16.dp))

                // Clock Style Selector
                Text("Стил на часовника (Time Style):", color = Color.White, fontSize = 13.sp, fontWeight = FontWeight.SemiBold)
                Spacer(modifier = Modifier.height(8.dp))
                Row(horizontalArrangement = Arrangement.spacedBy(8.dp)) {
                    listOf("Неон Кибер", "Минимален", "Класически Osos").forEach { style ->
                        val isSel = settings.clockStyle == style
                        Box(
                            modifier = Modifier
                                .clip(RoundedCornerShape(10.dp))
                                .background(if (isSel) OsosCyan else Color(0xFF1E293B))
                                .clickable { onUpdateSettings(settings.copy(clockStyle = style)) }
                                .padding(horizontal = 10.dp, vertical = 6.dp)
                        ) {
                            Text(
                                text = style,
                                color = if (isSel) Color.Black else Color.White,
                                fontSize = 11.sp,
                                fontWeight = if (isSel) FontWeight.Bold else FontWeight.Normal
                            )
                        }
                    }
                }

                Spacer(modifier = Modifier.height(16.dp))

                // Weather Widget Toggle
                Row(
                    modifier = Modifier.fillMaxWidth(),
                    horizontalArrangement = Arrangement.SpaceBetween,
                    verticalAlignment = Alignment.CenterVertically
                ) {
                    Row(verticalAlignment = Alignment.CenterVertically) {
                        Icon(imageVector = Icons.Default.WbSunny, contentDescription = null, tint = Color(0xFFFBBF24), modifier = Modifier.size(20.dp))
                        Spacer(modifier = Modifier.width(8.dp))
                        Column {
                            Text("Прогноза за времето (Weather)", color = Color.White, fontSize = 13.sp, fontWeight = FontWeight.SemiBold)
                            Text("Показва температура и състояние", color = Color(0xFF94A3B8), fontSize = 11.sp)
                        }
                    }
                    Switch(
                        checked = settings.showWeather,
                        onCheckedChange = { onUpdateSettings(settings.copy(showWeather = it)) },
                        colors = SwitchDefaults.colors(checkedThumbColor = Color.Black, checkedTrackColor = OsosCyan)
                    )
                }

                Spacer(modifier = Modifier.height(16.dp))

                // Custom message input
                OutlinedTextField(
                    value = settings.customMessage,
                    onValueChange = { onUpdateSettings(settings.copy(customMessage = it)) },
                    label = { Text("Съобщение на началния екран", color = Color(0xFF94A3B8)) },
                    colors = OutlinedTextFieldDefaults.colors(
                        focusedTextColor = Color.White,
                        unfocusedTextColor = Color.White,
                        focusedBorderColor = OsosCyan,
                        unfocusedBorderColor = Color(0xFF334155)
                    ),
                    modifier = Modifier.fillMaxWidth()
                )

                Spacer(modifier = Modifier.height(16.dp))

                // Lock Screen Now button
                Button(
                    onClick = onLockNow,
                    modifier = Modifier
                        .fillMaxWidth()
                        .height(48.dp),
                    colors = ButtonDefaults.buttonColors(containerColor = OsosCyan),
                    shape = RoundedCornerShape(12.dp)
                ) {
                    Icon(imageVector = Icons.Default.Lock, contentDescription = null, tint = Color.Black, modifier = Modifier.size(18.dp))
                    Spacer(modifier = Modifier.width(6.dp))
                    Text("Заключи екрана сега (Тествай началния екран)", color = Color.Black, fontWeight = FontWeight.Bold)
                }
            }
        }
    }
}

@Composable
private fun CreatorStudioSection(
    hasCreatorFeature: Boolean,
    creatorItems: List<CreatorItem>,
    onAddCreatorItem: (String, String, String) -> Unit,
    onDeleteCreatorItem: (String) -> Unit,
    onGoToUpdates: () -> Unit
) {
    var title by remember { mutableStateOf("") }
    var content by remember { mutableStateOf("") }
    var selectedCategory by remember { mutableStateOf("Тема") }

    Column(modifier = Modifier.fillMaxWidth()) {
        if (!hasCreatorFeature) {
            Card(
                colors = CardDefaults.cardColors(containerColor = Color(0xFF131B2A)),
                shape = RoundedCornerShape(18.dp),
                modifier = Modifier.fillMaxWidth()
            ) {
                Column(
                    modifier = Modifier.padding(20.dp),
                    horizontalAlignment = Alignment.CenterHorizontally
                ) {
                    Icon(
                        imageVector = Icons.Default.Palette,
                        contentDescription = null,
                        tint = OsosCyan,
                        modifier = Modifier.size(54.dp)
                    )
                    Spacer(modifier = Modifier.height(12.dp))
                    Text(
                        text = "Функцията за създаване е налична в Актуализация 1.1.0",
                        color = Color.White,
                        fontSize = 16.sp,
                        fontWeight = FontWeight.Bold,
                        textAlign = TextAlign.Center
                    )
                    Spacer(modifier = Modifier.height(6.dp))
                    Text(
                        text = "Изтеглете новата актуализация от раздела 'Актуализация', за да отключите подобрената защита и Студиото за създаване!",
                        color = Color(0xFF94A3B8),
                        fontSize = 12.sp,
                        textAlign = TextAlign.Center
                    )
                    Spacer(modifier = Modifier.height(16.dp))
                    Button(
                        onClick = onGoToUpdates,
                        colors = ButtonDefaults.buttonColors(containerColor = OsosCyan)
                    ) {
                        Text("Отиди в Актуализации", color = Color.Black, fontWeight = FontWeight.Bold)
                    }
                }
            }
            return
        }

        // Active Creator Studio
        Card(
            colors = CardDefaults.cardColors(containerColor = Color(0xFF0F1E36)),
            shape = RoundedCornerShape(18.dp),
            modifier = Modifier.fillMaxWidth()
        ) {
            Column(modifier = Modifier.padding(16.dp)) {
                Row(verticalAlignment = Alignment.CenterVertically) {
                    Icon(
                        imageVector = Icons.Default.AutoAwesome,
                        contentDescription = null,
                        tint = OsosCyan,
                        modifier = Modifier.size(22.dp)
                    )
                    Spacer(modifier = Modifier.width(8.dp))
                    Text(
                        text = "Студио за създаване (Нова функция)",
                        color = Color.White,
                        fontSize = 16.sp,
                        fontWeight = FontWeight.Bold
                    )
                }
                Spacer(modifier = Modifier.height(6.dp))
                Text(
                    text = "Създавайте персонализирани теми, системни правила за защита и скриптове за ядрото. Всичко се запаметява веднага в Osos.",
                    color = Color(0xFFCBD5E1),
                    fontSize = 11.sp
                )
            }
        }

        Spacer(modifier = Modifier.height(16.dp))

        // Create New Item Form Card
        Card(
            colors = CardDefaults.cardColors(containerColor = Color(0xFF0F1726)),
            shape = RoundedCornerShape(18.dp),
            modifier = Modifier.fillMaxWidth()
        ) {
            Column(modifier = Modifier.padding(16.dp)) {
                Text(
                    text = "Създай нов системен елемент",
                    color = Color.White,
                    fontSize = 14.sp,
                    fontWeight = FontWeight.Bold
                )

                Spacer(modifier = Modifier.height(10.dp))

                Row(
                    modifier = Modifier.fillMaxWidth(),
                    horizontalArrangement = Arrangement.spacedBy(6.dp)
                ) {
                    listOf("Тема", "Защита", "Скрипт", "Воден знак").forEach { cat ->
                        val isSelected = selectedCategory == cat
                        Box(
                            modifier = Modifier
                                .clip(RoundedCornerShape(10.dp))
                                .background(if (isSelected) OsosCyan else Color(0xFF1E293B))
                                .clickable { selectedCategory = cat }
                                .padding(horizontal = 10.dp, vertical = 6.dp)
                        ) {
                            Text(
                                text = cat,
                                color = if (isSelected) Color.Black else Color.White,
                                fontSize = 11.sp,
                                fontWeight = if (isSelected) FontWeight.Bold else FontWeight.Normal
                            )
                        }
                    }
                }

                Spacer(modifier = Modifier.height(12.dp))

                OutlinedTextField(
                    value = title,
                    onValueChange = { title = it },
                    label = { Text("Заглавие", color = Color(0xFF94A3B8)) },
                    placeholder = { Text("напр. Моя Неонова Тема", color = Color(0xFF64748B)) },
                    colors = OutlinedTextFieldDefaults.colors(
                        focusedTextColor = Color.White,
                        unfocusedTextColor = Color.White,
                        focusedBorderColor = OsosCyan,
                        unfocusedBorderColor = Color(0xFF334155)
                    ),
                    modifier = Modifier.fillMaxWidth()
                )

                Spacer(modifier = Modifier.height(8.dp))

                OutlinedTextField(
                    value = content,
                    onValueChange = { content = it },
                    label = { Text("Описание / Конфигурация", color = Color(0xFF94A3B8)) },
                    placeholder = { Text("въведете параметри за създаването...", color = Color(0xFF64748B)) },
                    colors = OutlinedTextFieldDefaults.colors(
                        focusedTextColor = Color.White,
                        unfocusedTextColor = Color.White,
                        focusedBorderColor = OsosCyan,
                        unfocusedBorderColor = Color(0xFF334155)
                    ),
                    modifier = Modifier.fillMaxWidth(),
                    maxLines = 3
                )

                Spacer(modifier = Modifier.height(14.dp))

                Button(
                    onClick = {
                        if (title.isNotBlank()) {
                            onAddCreatorItem(title.trim(), selectedCategory, content.trim())
                            title = ""
                            content = ""
                        }
                    },
                    modifier = Modifier
                        .fillMaxWidth()
                        .height(46.dp),
                    colors = ButtonDefaults.buttonColors(containerColor = OsosCyan),
                    shape = RoundedCornerShape(12.dp)
                ) {
                    Icon(
                        imageVector = Icons.Default.Add,
                        contentDescription = null,
                        tint = Color.Black,
                        modifier = Modifier.size(18.dp)
                    )
                    Spacer(modifier = Modifier.width(6.dp))
                    Text("Създай и запамети в системата", color = Color.Black, fontWeight = FontWeight.Bold)
                }
            }
        }

        Spacer(modifier = Modifier.height(16.dp))

        // List of Created Items
        Text(
            text = "Създадени елементи (${creatorItems.size})",
            color = Color.White,
            fontSize = 14.sp,
            fontWeight = FontWeight.Bold
        )

        Spacer(modifier = Modifier.height(8.dp))

        if (creatorItems.isEmpty()) {
            Box(
                modifier = Modifier
                    .fillMaxWidth()
                    .padding(20.dp),
                contentAlignment = Alignment.Center
            ) {
                Text("Все още няма създадени елементи.", color = Color(0xFF64748B), fontSize = 12.sp)
            }
        } else {
            creatorItems.forEach { item ->
                Card(
                    colors = CardDefaults.cardColors(containerColor = Color(0xFF0F1726)),
                    shape = RoundedCornerShape(14.dp),
                    modifier = Modifier
                        .fillMaxWidth()
                        .padding(vertical = 4.dp)
                ) {
                    Row(
                        modifier = Modifier
                            .fillMaxWidth()
                            .padding(14.dp),
                        horizontalArrangement = Arrangement.SpaceBetween,
                        verticalAlignment = Alignment.CenterVertically
                    ) {
                        Column(modifier = Modifier.weight(1f)) {
                            Row(verticalAlignment = Alignment.CenterVertically) {
                                Box(
                                    modifier = Modifier
                                        .clip(RoundedCornerShape(6.dp))
                                        .background(OsosCyan.copy(alpha = 0.2f))
                                        .padding(horizontal = 6.dp, vertical = 2.dp)
                                ) {
                                    Text(
                                        text = item.category,
                                        color = OsosCyan,
                                        fontSize = 10.sp,
                                        fontWeight = FontWeight.Bold
                                    )
                                }
                                Spacer(modifier = Modifier.width(8.dp))
                                Text(
                                    text = item.title,
                                    color = Color.White,
                                    fontSize = 13.sp,
                                    fontWeight = FontWeight.Bold
                                )
                            }
                            if (item.content.isNotEmpty()) {
                                Spacer(modifier = Modifier.height(4.dp))
                                Text(
                                    text = item.content,
                                    color = Color(0xFF94A3B8),
                                    fontSize = 11.sp
                                )
                            }
                        }

                        IconButton(onClick = { onDeleteCreatorItem(item.id) }) {
                            Icon(
                                imageVector = Icons.Default.Delete,
                                contentDescription = "Премахни",
                                tint = Color(0xFFFF6B6B)
                            )
                        }
                    }
                }
            }
        }
    }
}

@Composable
private fun KernelPerformanceSection(
    kernelStats: KernelStats,
    onToggleTurbo: () -> Unit
) {
    Column(modifier = Modifier.fillMaxWidth()) {
        Card(
            colors = CardDefaults.cardColors(containerColor = Color(0xFF0F1726)),
            shape = RoundedCornerShape(18.dp),
            modifier = Modifier.fillMaxWidth()
        ) {
            Column(modifier = Modifier.padding(16.dp)) {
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
                            modifier = Modifier.size(24.dp)
                        )
                        Spacer(modifier = Modifier.width(8.dp))
                        Column {
                            Text(
                                text = "Osos Turbo Boost (4.20 GHz)",
                                color = Color.White,
                                fontSize = 14.sp,
                                fontWeight = FontWeight.Bold
                            )
                            Text(
                                text = if (kernelStats.turboMode) "Всички 8 ядра работят на максимум" else "Енергоспестяващ режим 2.80 GHz",
                                color = Color(0xFF94A3B8),
                                fontSize = 11.sp
                            )
                        }
                    }
                    Switch(
                        checked = kernelStats.turboMode,
                        onCheckedChange = { onToggleTurbo() },
                        colors = SwitchDefaults.colors(checkedThumbColor = Color.Black, checkedTrackColor = OsosCyan)
                    )
                }

                Spacer(modifier = Modifier.height(16.dp))

                SpecRow("Тактова честота", kernelStats.cpuFrequency)
                SpecRow("Натоварване на CPU", "${kernelStats.cpuLoadPercent}%")
                SpecRow("Латентност на нишка", "${kernelStats.microKernelLatencyMs} ms")
                SpecRow("OsFS Скорост на четене", "${kernelStats.directStorageSpeedMbps} MB/s NVMe")
                SpecRow("Кадри в секунда (Display HAL)", "120 FPS фиксирани")
            }
        }
    }
}

@Composable
private fun SpecRow(label: String, value: String) {
    Row(
        modifier = Modifier
            .fillMaxWidth()
            .padding(vertical = 5.dp),
        horizontalArrangement = Arrangement.SpaceBetween
    ) {
        Text(text = label, color = Color(0xFF94A3B8), fontSize = 12.sp)
        Text(
            text = value,
            color = Color.White,
            fontSize = 12.sp,
            fontWeight = FontWeight.Medium,
            fontFamily = FontFamily.Monospace,
            maxLines = 1
        )
    }
}

@Composable
private fun ChangelogItem(text: String) {
    Text(
        text = text,
        color = Color(0xFFCBD5E1),
        fontSize = 11.sp,
        modifier = Modifier.padding(vertical = 2.dp)
    )
}
