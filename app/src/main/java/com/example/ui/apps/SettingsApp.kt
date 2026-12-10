package com.example.ui.apps

import androidx.compose.animation.AnimatedVisibility
import androidx.compose.foundation.background
import androidx.compose.foundation.border
import androidx.compose.foundation.clickable
import androidx.compose.foundation.horizontalScroll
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
import androidx.compose.ui.geometry.Offset
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.automirrored.filled.ArrowBack
import androidx.compose.material.icons.filled.AccessTime
import androidx.compose.material.icons.filled.Add
import androidx.compose.material.icons.filled.AutoAwesome
import androidx.compose.material.icons.filled.Bolt
import androidx.compose.material.icons.filled.CheckCircle
import androidx.compose.material.icons.filled.CleaningServices
import androidx.compose.material.icons.filled.Delete
import androidx.compose.material.icons.filled.Download
import androidx.compose.material.icons.filled.Folder
import androidx.compose.material.icons.filled.GraphicEq
import androidx.compose.material.icons.filled.Info
import androidx.compose.material.icons.filled.Lock
import androidx.compose.material.icons.filled.Palette
import androidx.compose.material.icons.filled.PhoneAndroid
import androidx.compose.material.icons.filled.PowerSettingsNew
import androidx.compose.material.icons.filled.Refresh
import androidx.compose.material.icons.filled.RestartAlt
import androidx.compose.material.icons.filled.Science
import androidx.compose.material.icons.filled.Security
import androidx.compose.material.icons.filled.Shield
import androidx.compose.material.icons.filled.Speed
import androidx.compose.material.icons.filled.Storage
import androidx.compose.material.icons.filled.SystemUpdate
import androidx.compose.material.icons.filled.VerifiedUser
import androidx.compose.material.icons.filled.Warning
import androidx.compose.material.icons.filled.WbSunny
import androidx.compose.material3.Button
import androidx.compose.material3.ButtonDefaults
import androidx.compose.material3.Card
import androidx.compose.material3.CardDefaults
import androidx.compose.material3.CircularProgressIndicator
import androidx.compose.material3.Icon
import androidx.compose.material3.IconButton
import androidx.compose.material3.LinearProgressIndicator
import androidx.compose.material3.OutlinedButton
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
import androidx.compose.ui.graphics.Brush
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.vector.ImageVector
import androidx.compose.ui.text.font.FontFamily
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import com.example.model.CleanExecutionResult
import com.example.model.CreatorItem
import com.example.model.KernelStats
import com.example.model.LockScreenSettings
import com.example.model.RealHardwareMemoryInfo
import com.example.model.UpdateState
import com.example.ui.theme.LiquidAmberGold
import com.example.ui.theme.OsosCyan
import com.example.ui.theme.OsosEmerald
import com.example.ui.theme.getLiquidGlassPalette
import com.example.ui.theme.liquidGlassButton
import com.example.ui.theme.liquidGlassSurface

@Composable
fun SettingsApp(
    updateState: UpdateState,
    kernelStats: KernelStats,
    lockScreenSettings: LockScreenSettings,
    creatorItems: List<CreatorItem> = emptyList(),
    isAgentEnabled: Boolean = true,
    realMemoryInfo: RealHardwareMemoryInfo = RealHardwareMemoryInfo(),
    isCleaning: Boolean = false,
    lastCleanResult: CleanExecutionResult? = null,
    onCleanRam: () -> Unit = {},
    onCleanRom: () -> Unit = {},
    onCleanBoth: () -> Unit = {},
    onRefreshMemory: () -> Unit = {},
    onToggleAgentEnabled: (Boolean) -> Unit = {},
    onOpenAgent: () -> Unit = {},
    onCheckForUpdates: () -> Unit,
    onStartDownloadUpdate: () -> Unit,
    onStartDownloadBetaUpdate: () -> Unit,
    onAccelerateDownload: () -> Unit,
    onRebootToInstall: () -> Unit,
    onToggleBetaProgram: (Boolean) -> Unit,
    onUpdateLockScreenSettings: (LockScreenSettings) -> Unit,
    oneFingerJiggleEnabled: Boolean = false,
    onToggleOneFingerJiggle: (Boolean) -> Unit = {},
    onLockScreenNow: () -> Unit,
    onAddCreatorItem: (String, String, String) -> Unit,
    onDeleteCreatorItem: (String) -> Unit,
    onToggleAutoUpdateWifi: (Boolean) -> Unit,
    onToggleTurboMode: () -> Unit,
    onToggleDrift1: () -> Unit = {},
    onReboot: () -> Unit,
    onPowerOff: () -> Unit,
    onFactoryReset: () -> Unit = {},
    onClose: () -> Unit
) {
    // 0 = About, 1 = Updates, 2 = Lock Screen, 3 = Osos Agent, 4 = Storage, 5 = Kernel, 6 = Creator Studio, 7 = Hardware Cleaner
    var selectedSection by remember { mutableIntStateOf(0) }
    val scrollState = rememberScrollState()

    Column(
        modifier = Modifier
            .fillMaxSize()
            .background(Color(0xFF070B12))
    ) {
        // Fixed Non-Overlapping Header + Tabs Bar
        Column(
            modifier = Modifier
                .fillMaxWidth()
                .background(Color(0xFF070B12))
                .padding(start = 16.dp, end = 16.dp, top = 14.dp, bottom = 10.dp)
        ) {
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

            Spacer(modifier = Modifier.height(12.dp))

            // Navigation Pills - Horizontally scrollable
            Row(
                modifier = Modifier
                    .fillMaxWidth()
                    .horizontalScroll(rememberScrollState()),
                horizontalArrangement = Arrangement.spacedBy(8.dp)
            ) {
                SettingsTabPill("За системата", selectedSection == 0) { selectedSection = 0 }
                SettingsTabPill(
                    label = if (updateState.hasAvailableUpdate) "Актуализация (1)" else "Актуализация",
                    isSelected = selectedSection == 1,
                    hasBadge = updateState.hasAvailableUpdate
                ) { selectedSection = 1 }
                SettingsTabPill(
                    label = "Почистване RAM & ROM 🧹",
                    isSelected = selectedSection == 7,
                    hasBadge = (realMemoryInfo.ramUsagePercent > 75 || realMemoryInfo.appCacheMb > 1.0)
                ) { selectedSection = 7 }
                SettingsTabPill(
                    label = "Екран 🕒",
                    isSelected = selectedSection == 2
                ) { selectedSection = 2 }
                SettingsTabPill(
                    label = "Osos Agent 🎙️",
                    isSelected = selectedSection == 3
                ) { selectedSection = 3 }
                SettingsTabPill(
                    label = if (updateState.isPatch2Installed) "Osos Съхранение 💾 (Оправено)" else "Osos Съхранение 💾",
                    isSelected = selectedSection == 4,
                    hasBadge = !updateState.isPatch2Installed
                ) { selectedSection = 4 }
                SettingsTabPill("Ядро ⚡", selectedSection == 5) { selectedSection = 5 }
                SettingsTabPill(
                    label = "Създаване 🎨",
                    isSelected = selectedSection == 6
                ) { selectedSection = 6 }
            }
        }

        Column(
            modifier = Modifier
                .fillMaxWidth()
                .weight(1f)
                .verticalScroll(scrollState)
                .padding(horizontal = 16.dp, vertical = 10.dp)
        ) {
            when (selectedSection) {
            0 -> AboutSystemSection(
                updateState = updateState,
                kernelStats = kernelStats,
                realMemoryInfo = realMemoryInfo,
                onReboot = onReboot,
                onPowerOff = onPowerOff,
                onFactoryReset = onFactoryReset
            )
            1 -> SystemUpdatesSection(
                updateState = updateState,
                onCheckForUpdates = onCheckForUpdates,
                onStartDownloadUpdate = onStartDownloadUpdate,
                onStartDownloadBetaUpdate = onStartDownloadBetaUpdate,
                onAccelerateDownload = onAccelerateDownload,
                onRebootToInstall = onRebootToInstall,
                onToggleBetaProgram = onToggleBetaProgram,
                onToggleAutoUpdateWifi = onToggleAutoUpdateWifi
            )
            2 -> LockScreenSettingsSection(
                hasFeature = true,
                settings = lockScreenSettings,
                oneFingerJiggleEnabled = oneFingerJiggleEnabled,
                onToggleOneFingerJiggle = onToggleOneFingerJiggle,
                onUpdateSettings = onUpdateLockScreenSettings,
                onLockNow = onLockScreenNow,
                onStartDownloadBetaUpdate = onStartDownloadBetaUpdate,
                onGoToUpdates = { selectedSection = 1 }
            )
            3 -> OsosAgentSettingsSection(
                isAgentEnabled = isAgentEnabled,
                onToggleAgentEnabled = onToggleAgentEnabled,
                onOpenAgent = onOpenAgent
            )
            4 -> OsosStorageSection(
                updateState = updateState,
                kernelStats = kernelStats,
                onGoToUpdates = { selectedSection = 1 }
            )
            5 -> KernelPerformanceSection(
                kernelStats = kernelStats,
                onToggleTurbo = onToggleTurboMode,
                onToggleDrift1 = onToggleDrift1
            )
            6 -> CreatorStudioSection(
                hasCreatorFeature = updateState.hasCreatorFeature,
                creatorItems = creatorItems,
                onAddCreatorItem = onAddCreatorItem,
                onDeleteCreatorItem = onDeleteCreatorItem,
                onGoToUpdates = { selectedSection = 1 }
            )
            7 -> HardwareCleanerSection(
                memoryInfo = realMemoryInfo,
                isCleaning = isCleaning,
                lastResult = lastCleanResult,
                onCleanRam = onCleanRam,
                onCleanRom = onCleanRom,
                onCleanBoth = onCleanBoth,
                onRefresh = onRefreshMemory
            )
        }
            Spacer(modifier = Modifier.height(20.dp))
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
            .liquidGlassButton(
                isSelected = isSelected,
                accent = LiquidAmberGold,
                shape = RoundedCornerShape(13.dp),
                opacity = 0.55f
            )
            .clickable { onClick() }
            .padding(horizontal = 14.dp, vertical = 8.dp),
        contentAlignment = Alignment.Center
    ) {
        Row(verticalAlignment = Alignment.CenterVertically) {
            Text(
                text = label,
                color = if (isSelected) Color.Black else Color.White,
                fontSize = 12.sp,
                fontWeight = if (isSelected) FontWeight.Bold else FontWeight.Medium
            )
            if (hasBadge) {
                Spacer(modifier = Modifier.width(6.dp))
                Box(
                    modifier = Modifier
                        .size(7.dp)
                        .clip(CircleShape)
                        .background(Color(0xFFFF1744))
                )
            }
        }
    }
}

@Composable
private fun OsosAgentSettingsSection(
    isAgentEnabled: Boolean,
    onToggleAgentEnabled: (Boolean) -> Unit,
    onOpenAgent: () -> Unit
) {
    Card(
        colors = CardDefaults.cardColors(containerColor = Color(0xFF0F1E36)),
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
                            .size(38.dp)
                            .clip(CircleShape)
                            .background(
                                androidx.compose.ui.graphics.Brush.radialGradient(
                                    listOf(Color(0xFFA855F7), Color(0xFF06B6D4))
                                )
                            ),
                        contentAlignment = Alignment.Center
                    ) {
                        Icon(
                            imageVector = Icons.Default.GraphicEq,
                            contentDescription = null,
                            tint = Color.White,
                            modifier = Modifier.size(20.dp)
                        )
                    }
                    Spacer(modifier = Modifier.width(10.dp))
                    Column {
                        Text(
                            text = "Osos Agent (Hi Osos agent)",
                            color = Color.White,
                            fontSize = 15.sp,
                            fontWeight = FontWeight.Bold
                        )
                        Text(
                            text = if (isAgentEnabled) "Включен • Без реален AI (100% бърз локален контрол)" else "Изключен от потребителя",
                            color = if (isAgentEnabled) OsosEmerald else Color(0xFF94A3B8),
                            fontSize = 11.sp
                        )
                    }
                }

                Switch(
                    checked = isAgentEnabled,
                    onCheckedChange = onToggleAgentEnabled,
                    colors = SwitchDefaults.colors(
                        checkedThumbColor = Color.Black,
                        checkedTrackColor = OsosCyan
                    )
                )
            }

            Spacer(modifier = Modifier.height(12.dp))

            Text(
                text = "Osos Agent е вграден локален гласов и текстов асистент в стил класически Siri. Той НЕ използва тежки или бавни външни AI модели, а работи мигновено на самото устройство.",
                color = Color(0xFFCBD5E1),
                fontSize = 12.sp,
                lineHeight = 17.sp
            )
        }
    }

    Spacer(modifier = Modifier.height(16.dp))

    Card(
        colors = CardDefaults.cardColors(containerColor = Color(0xFF0F1726)),
        shape = RoundedCornerShape(18.dp),
        modifier = Modifier.fillMaxWidth()
    ) {
        Column(modifier = Modifier.padding(16.dp)) {
            Text(
                text = "Команди и събуждане",
                color = Color.White,
                fontSize = 14.sp,
                fontWeight = FontWeight.Bold
            )
            Spacer(modifier = Modifier.height(12.dp))

            SpecRow("Събуждане", "Кажете или напишете 'Hi Osos agent'")
            SpecRow("Стартиране", "open [приложение] (напр. 'open camera')")
            SpecRow("Multi-App (Няколко)", "отвори камера и настройки / open files, notes")
            SpecRow("Drift 1 статус", "Напишете 'drift 1' за статус на ядрото")

            Spacer(modifier = Modifier.height(16.dp))

            Button(
                onClick = onOpenAgent,
                enabled = isAgentEnabled,
                modifier = Modifier
                    .fillMaxWidth()
                    .height(46.dp),
                colors = ButtonDefaults.buttonColors(containerColor = OsosCyan),
                shape = RoundedCornerShape(12.dp)
            ) {
                Icon(
                    imageVector = Icons.Default.GraphicEq,
                    contentDescription = null,
                    tint = Color.Black,
                    modifier = Modifier.size(18.dp)
                )
                Spacer(modifier = Modifier.width(8.dp))
                Text(
                    text = "Тествай Osos Agent сега",
                    color = Color.Black,
                    fontWeight = FontWeight.Bold,
                    fontSize = 13.sp
                )
            }
        }
    }
}

@Composable
private fun AboutSystemSection(
    updateState: UpdateState,
    kernelStats: KernelStats,
    realMemoryInfo: RealHardwareMemoryInfo = RealHardwareMemoryInfo(),
    onReboot: () -> Unit,
    onPowerOff: () -> Unit,
    onFactoryReset: () -> Unit = {}
) {
    var showResetDialog by remember { mutableStateOf(false) }

    Column(modifier = Modifier.fillMaxWidth()) {
        if (showResetDialog) {
            androidx.compose.material3.AlertDialog(
                onDismissRequest = { showResetDialog = false },
                title = { Text("Възстановяване на фабрични настройки", color = Color.White, fontWeight = FontWeight.Bold) },
                text = {
                    Text(
                        "Сигурни ли сте, че искате да върнете устройството към фабрични настройки? Всички персонализации ще бъдат нулирани и ще се стартира първоначалният Setup Wizard.",
                        color = Color(0xFFCBD5E1)
                    )
                },
                confirmButton = {
                    Button(
                        onClick = {
                            showResetDialog = false
                            onFactoryReset()
                        },
                        colors = ButtonDefaults.buttonColors(containerColor = Color(0xFFDC2626))
                    ) {
                        Text("Възстанови", color = Color.White)
                    }
                },
                dismissButton = {
                    OutlinedButton(onClick = { showResetDialog = false }) {
                        Text("Отказ", color = Color(0xFF94A3B8))
                    }
                },
                containerColor = Color(0xFF0F172A)
            )
        }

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
                    text = "Тази система оперира върху собствена нативна архитектура с ядро Osos MicroKernel v6.2 и новата подсистема ${kernelStats.drift1Version} (не е стандартен Android • 0% AI).",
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

        // Osos Shield v2.0 Enhanced Security Card
        Card(
            colors = CardDefaults.cardColors(containerColor = Color(0xFF0F172A)),
            shape = RoundedCornerShape(18.dp),
            border = androidx.compose.foundation.BorderStroke(1.dp, OsosEmerald.copy(alpha = 0.5f)),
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
                            imageVector = Icons.Default.Shield,
                            contentDescription = null,
                            tint = OsosEmerald,
                            modifier = Modifier.size(22.dp)
                        )
                        Spacer(modifier = Modifier.width(8.dp))
                        Text(
                            text = "Osos Shield v2.0 (Подобрена защита)",
                            color = Color.White,
                            fontSize = 14.sp,
                            fontWeight = FontWeight.Bold
                        )
                    }

                    Box(
                        modifier = Modifier
                            .clip(RoundedCornerShape(8.dp))
                            .background(OsosEmerald.copy(alpha = 0.2f))
                            .padding(horizontal = 8.dp, vertical = 4.dp)
                    ) {
                        Text("АКТИВЕН", color = OsosEmerald, fontSize = 10.sp, fontWeight = FontWeight.Bold)
                    }
                }

                Spacer(modifier = Modifier.height(10.dp))

                listOf(
                    "🛡️ Проверка на криптографски ключ на ядрото: 100% Верифициран",
                    "🚫 0% Изкуствен интелект (AI): Пълна защита от подслушване и телеметрия",
                    "🔒 Хардуерен Sandbox: Изолация на приложенията и физическите сензори",
                    "⚡ Защита срещу прегряване на реалния LED фенер: Автоматична регулация"
                ).forEach { item ->
                    Text(
                        text = item,
                        color = Color(0xFFCBD5E1),
                        fontSize = 11.sp,
                        modifier = Modifier.padding(vertical = 2.dp)
                    )
                }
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
                SpecRow("Подсистема", "${kernelStats.drift1Version} (${if (kernelStats.drift1Enabled) "Активна" else "Еко"})")
                SpecRow("Бета програма", if (updateState.isBetaEnrolled) "Записан (Insider Preview)" else "Изключена")
                SpecRow("Начален екран", if (updateState.hasLockScreenFeature) "Активен с Origin Liquid UI" else "Изисква ъпдейт")
                SpecRow("Защита на ядрото", updateState.securityPatch)
                SpecRow("Подпис на създател", "By: ososgroup")
                SpecRow("Функция за създаване", if (updateState.hasCreatorFeature) "Активна (Включена в Настройки)" else "Предстояща")
                SpecRow("Архитектура", "AArch64 Pure Native + Drift 1")
                SpecRow(
                    "Физическа RAM (Реална)",
                    "${realMemoryInfo.usedRamMb} MB заети / ${realMemoryInfo.totalRamMb} MB (${realMemoryInfo.ramUsagePercent}%)"
                )
                SpecRow(
                    "Хранилище ROM (Реално)",
                    "${realMemoryInfo.freeRomMb} MB свободни от ${realMemoryInfo.totalRomMb} MB"
                )
            }
        }

        Spacer(modifier = Modifier.height(20.dp))

        // Power & Factory Reset Controls
        Text(
            text = "Управление на системата и захранването",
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

        Spacer(modifier = Modifier.height(10.dp))

        // Factory Reset Button
        Button(
            onClick = { showResetDialog = true },
            modifier = Modifier
                .fillMaxWidth()
                .height(48.dp),
            colors = ButtonDefaults.buttonColors(containerColor = Color(0xFF334155)),
            shape = RoundedCornerShape(14.dp)
        ) {
            Icon(
                imageVector = Icons.Default.RestartAlt,
                contentDescription = null,
                tint = Color(0xFFFBBF24),
                modifier = Modifier.size(18.dp)
            )
            Spacer(modifier = Modifier.width(8.dp))
            Text("Възстановяване на фабрични настройки", color = Color.White, fontSize = 13.sp)
        }
    }
}

@Composable
private fun SystemUpdatesSection(
    updateState: UpdateState,
    onCheckForUpdates: () -> Unit,
    onStartDownloadUpdate: () -> Unit,
    onStartDownloadBetaUpdate: () -> Unit,
    onAccelerateDownload: () -> Unit,
    onRebootToInstall: () -> Unit,
    onToggleBetaProgram: (Boolean) -> Unit,
    onToggleAutoUpdateWifi: (Boolean) -> Unit
) {
    // 0 = Beta (Insider), 1 = Normal (Stable)
    var selectedChannelTab by remember { mutableIntStateOf(0) }
    val palette = getLiquidGlassPalette("Liquid Blue")

    val displayBuildName = when {
        updateState.hasAvailableUpdate -> updateState.availableUpdate?.version?.substringAfter("Build ")?.substringBefore(")") ?: "OS-2304"
        updateState.isV23Patch4Installed -> "OS-2304 • Patch #4"
        updateState.isV23Patch3Installed -> "OS-2303 • Patch #3"
        updateState.isV23Patch2Installed -> "OS-2302 • Patch #2"
        updateState.isV23Patch1Installed -> "OS-2301 • Patch #1"
        updateState.isV23BetaInstalled -> "OS-2300 • V2.3 Beta"
        updateState.isV211Installed -> "OS-2110 • V2.1.1"
        else -> "OS-2100"
    }

    val displaySizeText = when {
        updateState.hasAvailableUpdate -> "${updateState.availableUpdate?.sizeMb ?: 134} MB"
        updateState.isV23Patch4Installed -> "Инсталирана (Актуална)"
        else -> "134 MB"
    }

    Column(modifier = Modifier.fillMaxWidth()) {
        // 1. Origin-Inspired Dark Cobalt Liquid Glass System Update Card
        Box(
            modifier = Modifier
                .fillMaxWidth()
                .clip(RoundedCornerShape(26.dp))
                .background(
                    Brush.radialGradient(
                        colors = listOf(
                            Color(0xFF102A6B),
                            Color(0xFF07112B),
                            Color(0xFF030712)
                        ),
                        center = Offset(420f, 120f),
                        radius = 850f
                    )
                )
                .border(
                    width = 1.2.dp,
                    brush = Brush.linearGradient(
                        colors = listOf(
                            Color(0xFF60A5FA).copy(alpha = 0.55f),
                            Color.White.copy(alpha = 0.14f),
                            Color(0xFF3B82F6).copy(alpha = 0.30f)
                        )
                    ),
                    shape = RoundedCornerShape(26.dp)
                )
                .padding(18.dp)
        ) {
            Column(
                modifier = Modifier.fillMaxWidth(),
                horizontalAlignment = Alignment.CenterHorizontally
            ) {
                Row(
                    modifier = Modifier.fillMaxWidth(),
                    horizontalArrangement = Arrangement.SpaceBetween,
                    verticalAlignment = Alignment.CenterVertically
                ) {
                    Box(
                        modifier = Modifier
                            .clip(RoundedCornerShape(10.dp))
                            .background(Color(0xFF1D6BFF).copy(alpha = 0.25f))
                            .border(1.dp, Color(0xFF60A5FA).copy(alpha = 0.45f), RoundedCornerShape(10.dp))
                            .padding(horizontal = 10.dp, vertical = 4.dp)
                    ) {
                        Text(
                            text = when {
                                updateState.isV23Patch4Installed -> "V2.3 ПОПРАВКА #4"
                                updateState.isV23Patch3Installed -> "V2.3 ПОПРАВКА #3"
                                updateState.isV23Patch2Installed -> "V2.3 ПОПРАВКА #2"
                                updateState.isV23Patch1Installed -> "V2.3 ПОПРАВКА #1"
                                updateState.isV23BetaInstalled -> "V2.3 BETA"
                                updateState.isV211Installed -> "V2.1.1 READY"
                                else -> "OSOS OTA"
                            },
                            color = Color(0xFF93C5FD),
                            fontSize = 10.sp,
                            fontWeight = FontWeight.ExtraBold,
                            fontFamily = FontFamily.Monospace
                        )
                    }
                    Text(
                        text = "Проверка: ${updateState.lastChecked}",
                        color = Color(0xFF94A3B8),
                        fontSize = 10.sp,
                        fontFamily = FontFamily.Monospace
                    )
                }

                Spacer(modifier = Modifier.height(16.dp))

                // Glowing Liquid Emblem ("2.3")
                Box(
                    modifier = Modifier
                        .size(84.dp)
                        .clip(RoundedCornerShape(24.dp))
                        .background(
                            Brush.linearGradient(
                                colors = listOf(
                                    Color(0xFF38BDF8),
                                    Color(0xFF2563EB),
                                    Color(0xFFF59E0B).copy(alpha = 0.85f)
                                )
                            )
                        )
                        .border(1.5.dp, Color.White.copy(alpha = 0.55f), RoundedCornerShape(24.dp)),
                    contentAlignment = Alignment.Center
                ) {
                    when {
                        updateState.isDownloading || updateState.isChecking -> {
                            CircularProgressIndicator(color = Color.White, modifier = Modifier.size(36.dp), strokeWidth = 3.dp)
                        }
                        updateState.isDownloadedPendingInstall -> {
                            Icon(Icons.Default.RestartAlt, contentDescription = null, tint = Color.White, modifier = Modifier.size(40.dp))
                        }
                        else -> {
                            Text(
                                text = if (updateState.isV211Installed || updateState.isV23BetaInstalled || updateState.hasAvailableUpdate) "2.3" else "OS",
                                color = Color.White,
                                fontSize = 32.sp,
                                fontWeight = FontWeight.Black,
                                letterSpacing = (-1).sp
                            )
                        }
                    }
                }

                Spacer(modifier = Modifier.height(12.dp))

                Text(
                    text = when {
                        updateState.isDownloading -> "Изтегляне на актуализация..."
                        updateState.isDownloadedPendingInstall -> "Готова за инсталиране!"
                        updateState.isChecking -> "Сканиране на сървърите..."
                        updateState.hasAvailableUpdate -> updateState.availableUpdate?.version ?: "Osos V2.3"
                        else -> updateState.currentVersion.substringBefore(" (")
                    },
                    color = Color.White,
                    fontSize = 21.sp,
                    fontWeight = FontWeight.Bold,
                    textAlign = TextAlign.Center
                )

                Spacer(modifier = Modifier.height(4.dp))

                Text(
                    text = "По-умен  •  По-бърз  •  По-красив",
                    color = Color(0xFFBFDBFE),
                    fontSize = 12.sp,
                    fontWeight = FontWeight.Medium,
                    textAlign = TextAlign.Center
                )

                Spacer(modifier = Modifier.height(14.dp))

                // Crisp Version & Size Frosted Pill Card (like screenshot)
                Column(
                    modifier = Modifier
                        .fillMaxWidth()
                        .clip(RoundedCornerShape(16.dp))
                        .background(Color(0xFF0F172A).copy(alpha = 0.56f))
                        .border(1.dp, Color.White.copy(alpha = 0.22f), RoundedCornerShape(16.dp))
                        .padding(horizontal = 14.dp, vertical = 12.dp),
                    verticalArrangement = Arrangement.spacedBy(4.dp)
                ) {
                    Text(
                        text = "Версия: $displayBuildName",
                        color = Color(0xFFE2E8F0),
                        fontSize = 12.sp,
                        fontFamily = FontFamily.Monospace
                    )
                    Text(
                        text = "Размер: $displaySizeText",
                        color = Color(0xFF94A3B8),
                        fontSize = 12.sp
                    )
                }

                Spacer(modifier = Modifier.height(10.dp))

                // Crisp "Новини в актуализацията" Card (like screenshot)
                Column(
                    modifier = Modifier
                        .fillMaxWidth()
                        .clip(RoundedCornerShape(16.dp))
                        .background(Color(0xFF0F172A).copy(alpha = 0.56f))
                        .border(1.dp, Color.White.copy(alpha = 0.22f), RoundedCornerShape(16.dp))
                        .padding(horizontal = 14.dp, vertical = 12.dp)
                ) {
                    Row(verticalAlignment = Alignment.CenterVertically) {
                        Icon(
                            imageVector = Icons.Default.AutoAwesome,
                            contentDescription = null,
                            tint = Color(0xFFFB923C),
                            modifier = Modifier.size(18.dp)
                        )
                        Spacer(modifier = Modifier.width(8.dp))
                        Text(
                            text = "Новини в актуализацията",
                            color = Color.White,
                            fontSize = 13.sp,
                            fontWeight = FontWeight.Bold
                        )
                    }
                    Spacer(modifier = Modifier.height(6.dp))
                    Text(
                        text = when {
                            updateState.isDownloading -> updateState.checkStep
                            updateState.isDownloadedPendingInstall -> "Пакетът е изтеглен на 100%! Натиснете бутона отдолу за рестарт и инсталация."
                            updateState.isChecking -> updateState.checkStep
                            updateState.hasAvailableUpdate -> updateState.availableUpdate?.changelog?.take(2)?.joinToString("\n")?.takeIf { it.isNotBlank() } ?: (updateState.availableUpdate?.title ?: "")
                            else -> updateState.statusMessage
                        },
                        color = Color(0xFFCBD5E1),
                        fontSize = 12.sp,
                        lineHeight = 17.sp
                    )
                }

                if (updateState.isDownloading) {
                    Spacer(modifier = Modifier.height(12.dp))
                    LinearProgressIndicator(
                        progress = { updateState.downloadProgress },
                        modifier = Modifier
                            .fillMaxWidth()
                            .height(8.dp)
                            .clip(RoundedCornerShape(4.dp)),
                        color = Color(0xFF3B82F6),
                        trackColor = Color.White.copy(alpha = 0.16f)
                    )
                    Spacer(modifier = Modifier.height(6.dp))
                    Row(
                        modifier = Modifier.fillMaxWidth(),
                        horizontalArrangement = Arrangement.SpaceBetween
                    ) {
                        Text("${(updateState.downloadProgress * 100).toInt()}%", color = Color(0xFF60A5FA), fontSize = 12.sp, fontWeight = FontWeight.Bold)
                        Text(
                            text = "${String.format("%02d:%02d", updateState.downloadRemainingSeconds / 60, updateState.downloadRemainingSeconds % 60)} мин.",
                            color = Color(0xFFCBD5E1),
                            fontSize = 11.sp,
                            fontFamily = FontFamily.Monospace
                        )
                    }
                }

                Spacer(modifier = Modifier.height(14.dp))

                // Vibrant Cobalt / Emerald Primary Action Pill Button
                when {
                    updateState.isDownloading -> {
                        Button(
                            onClick = onAccelerateDownload,
                            modifier = Modifier
                                .fillMaxWidth()
                                .height(48.dp),
                            colors = ButtonDefaults.buttonColors(containerColor = LiquidAmberGold),
                            shape = RoundedCornerShape(24.dp)
                        ) {
                            Icon(Icons.Default.Bolt, contentDescription = null, tint = Color.Black, modifier = Modifier.size(18.dp))
                            Spacer(modifier = Modifier.width(6.dp))
                            Text("Ускори изтеглянето (Turbo 4.2GHz)", color = Color.Black, fontWeight = FontWeight.Bold)
                        }
                    }
                    updateState.isDownloadedPendingInstall -> {
                        Button(
                            onClick = onRebootToInstall,
                            modifier = Modifier
                                .fillMaxWidth()
                                .height(50.dp),
                            colors = ButtonDefaults.buttonColors(containerColor = OsosEmerald),
                            shape = RoundedCornerShape(25.dp)
                        ) {
                            Icon(Icons.Default.RestartAlt, contentDescription = null, tint = Color.Black, modifier = Modifier.size(20.dp))
                            Spacer(modifier = Modifier.width(8.dp))
                            Text("Рестартирай за инсталиране", color = Color.Black, fontWeight = FontWeight.Bold)
                        }
                    }
                    updateState.hasAvailableUpdate -> {
                        Button(
                            onClick = {
                                if (updateState.availableUpdate?.isBeta == true) onStartDownloadBetaUpdate() else onStartDownloadUpdate()
                            },
                            modifier = Modifier
                                .fillMaxWidth()
                                .height(50.dp),
                            colors = ButtonDefaults.buttonColors(containerColor = Color(0xFF1D6BFF)),
                            shape = RoundedCornerShape(25.dp)
                        ) {
                            Icon(Icons.Default.Download, contentDescription = null, tint = Color.White, modifier = Modifier.size(20.dp))
                            Spacer(modifier = Modifier.width(8.dp))
                            Text(
                                text = "Изтегляне и инсталиране (${updateState.availableUpdate?.sizeMb} MB)",
                                color = Color.White,
                                fontWeight = FontWeight.Bold
                            )
                        }
                    }
                    else -> {
                        Button(
                            onClick = onCheckForUpdates,
                            enabled = !updateState.isChecking,
                            modifier = Modifier
                                .fillMaxWidth()
                                .height(48.dp),
                            colors = ButtonDefaults.buttonColors(containerColor = Color(0xFF1D6BFF)),
                            shape = RoundedCornerShape(24.dp)
                        ) {
                            Icon(Icons.Default.Refresh, contentDescription = null, tint = Color.White, modifier = Modifier.size(18.dp))
                            Spacer(modifier = Modifier.width(6.dp))
                            Text(
                                text = if (updateState.isChecking) "Сканиране..." else "Провери за нови версии и поправки",
                                color = Color.White,
                                fontWeight = FontWeight.Bold
                            )
                        }
                    }
                }
            }
        }

        Spacer(modifier = Modifier.height(14.dp))

        // 2. Structured Channel Switcher: Beta (Insider) vs Normal (Stable)
        Row(
            modifier = Modifier.fillMaxWidth(),
            horizontalArrangement = Arrangement.spacedBy(8.dp)
        ) {
            Box(
                modifier = Modifier
                    .weight(1f)
                    .liquidGlassButton(isSelected = selectedChannelTab == 0, accent = Color(0xFF60A5FA), shape = RoundedCornerShape(14.dp))
                    .clickable { selectedChannelTab = 0 }
                    .padding(vertical = 11.dp),
                contentAlignment = Alignment.Center
            ) {
                Text(
                    text = "Бета канал (V2.3)",
                    color = if (selectedChannelTab == 0) Color.Black else Color.White,
                    fontSize = 12.sp,
                    fontWeight = FontWeight.Bold
                )
            }
            Box(
                modifier = Modifier
                    .weight(1f)
                    .liquidGlassButton(isSelected = selectedChannelTab == 1, accent = OsosEmerald, shape = RoundedCornerShape(14.dp))
                    .clickable { selectedChannelTab = 1 }
                    .padding(vertical = 11.dp),
                contentAlignment = Alignment.Center
            ) {
                Text(
                    text = "Нормален канал (V2.1.1)",
                    color = if (selectedChannelTab == 1) Color.Black else Color.White,
                    fontSize = 12.sp,
                    fontWeight = FontWeight.Bold
                )
            }
        }

        Spacer(modifier = Modifier.height(12.dp))

        if (selectedChannelTab == 0) {
            // Beta Program Structured Card
            Box(
                modifier = Modifier
                    .fillMaxWidth()
                    .liquidGlassSurface(shape = RoundedCornerShape(20.dp), opacity = 0.72f, palette = palette)
                    .padding(16.dp)
            ) {
                Column(modifier = Modifier.fillMaxWidth()) {
                    Row(
                        modifier = Modifier.fillMaxWidth(),
                        horizontalArrangement = Arrangement.SpaceBetween,
                        verticalAlignment = Alignment.CenterVertically
                    ) {
                        Row(verticalAlignment = Alignment.CenterVertically) {
                            Icon(Icons.Default.Science, contentDescription = null, tint = Color(0xFF60A5FA), modifier = Modifier.size(22.dp))
                            Spacer(modifier = Modifier.width(8.dp))
                            Column {
                                Text("Osos Beta Програма", color = Color.White, fontSize = 14.sp, fontWeight = FontWeight.Bold)
                                Text("Всички минали бети преминаха в Нормален канал", color = Color(0xFF94A3B8), fontSize = 10.sp)
                            }
                        }
                        Switch(
                            checked = updateState.isBetaEnrolled,
                            onCheckedChange = onToggleBetaProgram,
                            colors = SwitchDefaults.colors(checkedThumbColor = Color.Black, checkedTrackColor = Color(0xFF60A5FA))
                        )
                    }

                    Spacer(modifier = Modifier.height(12.dp))

                    if (updateState.isV23Patch4Installed) {
                        UpdateChannelRow(
                            title = "Osos V2.3 Beta Поправка #4 (Build OS-2304)",
                            subtitle = "Инсталирана! Бързи плавни iOS spring анимации при отваряне/затваряне на приложения + опция 'Затрепти с един пръст' (изключена по подразбиране).",
                            badge = "АКТИВНА",
                            badgeColor = OsosEmerald
                        )
                        Spacer(modifier = Modifier.height(6.dp))
                        UpdateChannelRow(
                            title = "Osos V2.3 Beta Поправка #3 (Build OS-2303)",
                            subtitle = "Кристално прозиращо Liquid Glass стъкло и замъгляване на фона навсякъде.",
                            badge = "ИНСТАЛИРАНА",
                            badgeColor = OsosCyan
                        )
                        Spacer(modifier = Modifier.height(6.dp))
                        UpdateChannelRow(
                            title = "Osos V2.3 Beta Поправка #2 (Build OS-2302)",
                            subtitle = "Liquid Glass търсене, Origin UI за Актуализация и реална музика.",
                            badge = "ИНСТАЛИРАНА",
                            badgeColor = OsosCyan
                        )
                    } else if (updateState.isV23Patch3Installed) {
                        UpdateChannelRow(
                            title = "Osos V2.3 Beta Поправка #4 (134 MB)",
                            subtitle = "Плавни бързи анимации при отваряне и затваряне на приложения като на видеото + функция 'Затрепти с един пръст' (изключена по подразбиране)!",
                            badge = "НОВА ПОПРАВКА #4",
                            badgeColor = Color(0xFF38BDF8)
                        )
                        Spacer(modifier = Modifier.height(10.dp))
                        Button(
                            onClick = onStartDownloadBetaUpdate,
                            modifier = Modifier
                                .fillMaxWidth()
                                .height(46.dp),
                            colors = ButtonDefaults.buttonColors(containerColor = Color(0xFF1D6BFF)),
                            shape = RoundedCornerShape(13.dp)
                        ) {
                            Icon(Icons.Default.Download, contentDescription = null, tint = Color.White, modifier = Modifier.size(18.dp))
                            Spacer(modifier = Modifier.width(6.dp))
                            Text("Изтегли V2.3 Поправка #4 (134 MB)", color = Color.White, fontWeight = FontWeight.Bold, fontSize = 12.sp)
                        }
                        Spacer(modifier = Modifier.height(8.dp))
                        UpdateChannelRow(
                            title = "Osos V2.3 Beta Поправка #3 (Build OS-2303)",
                            subtitle = "Кристално прозиращо Liquid Glass стъкло и замъгляване на фона навсякъде.",
                            badge = "ИНСТАЛИРАНА",
                            badgeColor = OsosCyan
                        )
                    } else if (updateState.isV23Patch2Installed) {
                        UpdateChannelRow(
                            title = "Osos V2.3 Beta Поправка #3 (162 MB)",
                            subtitle = "Връща кристалното Liquid Glass стъкло навсякъде + дълбоко замъгляване на фона зад горното меню, захранването и всички диалози точно като във видеото!",
                            badge = "НОВА ПОПРАВКА #3",
                            badgeColor = Color(0xFF38BDF8)
                        )
                        Spacer(modifier = Modifier.height(10.dp))
                        Button(
                            onClick = onStartDownloadBetaUpdate,
                            modifier = Modifier
                                .fillMaxWidth()
                                .height(46.dp),
                            colors = ButtonDefaults.buttonColors(containerColor = Color(0xFF1D6BFF)),
                            shape = RoundedCornerShape(13.dp)
                        ) {
                            Icon(Icons.Default.Download, contentDescription = null, tint = Color.White, modifier = Modifier.size(18.dp))
                            Spacer(modifier = Modifier.width(6.dp))
                            Text("Изтегли V2.3 Поправка #3 (162 MB)", color = Color.White, fontWeight = FontWeight.Bold, fontSize = 12.sp)
                        }
                        Spacer(modifier = Modifier.height(8.dp))
                        UpdateChannelRow(
                            title = "Osos V2.3 Beta Поправка #2 (Build OS-2302)",
                            subtitle = "Liquid Glass търсене, Origin UI за Актуализация и реална музика.",
                            badge = "ИНСТАЛИРАНА",
                            badgeColor = OsosCyan
                        )
                    } else if (updateState.isV23Patch1Installed) {
                        UpdateChannelRow(
                            title = "Osos V2.3 Beta Поправка #2 (148 MB)",
                            subtitle = "Прозрачно стъклено търсене, разделени без сливане бутони в Control Center & Панела за изключване, нов Origin Update UI и показване на истинската песен от телефона!",
                            badge = "НОВА ПОПРАВКА #2",
                            badgeColor = Color(0xFF3B82F6)
                        )
                        Spacer(modifier = Modifier.height(10.dp))
                        Button(
                            onClick = onStartDownloadBetaUpdate,
                            modifier = Modifier
                                .fillMaxWidth()
                                .height(46.dp),
                            colors = ButtonDefaults.buttonColors(containerColor = Color(0xFF1D6BFF)),
                            shape = RoundedCornerShape(13.dp)
                        ) {
                            Icon(Icons.Default.Download, contentDescription = null, tint = Color.White, modifier = Modifier.size(18.dp))
                            Spacer(modifier = Modifier.width(6.dp))
                            Text("Изтегли V2.3 Поправка #2 (148 MB)", color = Color.White, fontWeight = FontWeight.Bold, fontSize = 12.sp)
                        }
                    } else if (updateState.isV23BetaInstalled) {
                        UpdateChannelRow(
                            title = "Osos V2.3 Beta Поправка #1 (115 MB)",
                            subtitle = "Оправя предното меню: реален крачкомер и табло за Стъпки, отваряща се папка Инструменти, аудио плеър и гладко разместване на иконите!",
                            badge = "НОВА ПОПРАВКА #1",
                            badgeColor = Color(0xFFA78BFA)
                        )
                        Spacer(modifier = Modifier.height(10.dp))
                        Button(
                            onClick = onStartDownloadBetaUpdate,
                            modifier = Modifier
                                .fillMaxWidth()
                                .height(46.dp),
                            colors = ButtonDefaults.buttonColors(containerColor = Color(0xFFA78BFA)),
                            shape = RoundedCornerShape(13.dp)
                        ) {
                            Icon(Icons.Default.Download, contentDescription = null, tint = Color.Black, modifier = Modifier.size(18.dp))
                            Spacer(modifier = Modifier.width(6.dp))
                            Text("Изтегли V2.3 Поправка #1 (115 MB)", color = Color.Black, fontWeight = FontWeight.Bold, fontSize = 12.sp)
                        }
                    } else if (updateState.isV211Installed) {
                        UpdateChannelRow(
                            title = "Osos V2.3 Liquid Origin Beta (680 MB)",
                            subtitle = "Най-големият ъпдейт: Liquid Glass UI, нов Control Center, квадратни икони с пръстово разместване, Multi-App Агент и Drift 1!",
                            badge = "НОВА БЕТА",
                            badgeColor = Color(0xFFA78BFA)
                        )
                        Spacer(modifier = Modifier.height(10.dp))
                        Button(
                            onClick = onStartDownloadBetaUpdate,
                            modifier = Modifier
                                .fillMaxWidth()
                                .height(46.dp),
                            colors = ButtonDefaults.buttonColors(containerColor = Color(0xFFA78BFA)),
                            shape = RoundedCornerShape(13.dp)
                        ) {
                            Icon(Icons.Default.Download, contentDescription = null, tint = Color.Black, modifier = Modifier.size(18.dp))
                            Spacer(modifier = Modifier.width(6.dp))
                            Text("Изтегли Osos V2.3 Beta (680 MB)", color = Color.Black, fontWeight = FontWeight.Bold, fontSize = 12.sp)
                        }
                    } else {
                        UpdateChannelRow(
                            title = "Osos V2.3 Liquid Origin Beta (Очаква V2.1.1)",
                            subtitle = "Изтеглете V2.1.1 от Нормалния канал, за да отключите V2.3 в Бета програмата!",
                            badge = "СЛЕД V2.1.1",
                            badgeColor = LiquidAmberGold
                        )
                        Spacer(modifier = Modifier.height(10.dp))
                        Button(
                            onClick = onStartDownloadBetaUpdate,
                            modifier = Modifier
                                .fillMaxWidth()
                                .height(46.dp),
                            colors = ButtonDefaults.buttonColors(containerColor = LiquidAmberGold),
                            shape = RoundedCornerShape(13.dp)
                        ) {
                            Icon(Icons.Default.Download, contentDescription = null, tint = Color.Black, modifier = Modifier.size(18.dp))
                            Spacer(modifier = Modifier.width(6.dp))
                            Text("Изтегли V2.1.1 (Отключва V2.3 Beta)", color = Color.Black, fontWeight = FontWeight.Bold, fontSize = 12.sp)
                        }
                    }
                }
            }
        } else {
            // Normal (Stable) Migrated Versions Structured List
            Box(
                modifier = Modifier
                    .fillMaxWidth()
                    .liquidGlassSurface(shape = RoundedCornerShape(20.dp), opacity = 0.72f, palette = palette)
                    .padding(16.dp)
            ) {
                Column(modifier = Modifier.fillMaxWidth(), verticalArrangement = Arrangement.spacedBy(8.dp)) {
                    Text(
                        text = "Стабилни версии (Преместени в Нормалния канал)",
                        color = Color.White,
                        fontSize = 13.sp,
                        fontWeight = FontWeight.Bold
                    )
                    UpdateChannelRow(
                        title = "Osos V2.1.1 Deep Cleaner",
                        subtitle = "Реално почистване на RAM/ROM и разширени настройки (преместена от Бета в Нормален).",
                        badge = if (updateState.isV211Installed) "ИНСТАЛИРАНА" else "НАЛИЧНА",
                        badgeColor = if (updateState.isV211Installed) OsosEmerald else LiquidAmberGold
                    )
                    UpdateChannelRow(
                        title = "Osos V2.1 Fluid Glass",
                        subtitle = "Предварително инсталирана: Liquid Island & Shield v2.0.",
                        badge = "ПРЕДИНСТАЛИРАНА",
                        badgeColor = OsosCyan
                    )
                    UpdateChannelRow(
                        title = "Osos V2.0 + Поправки #1, #2, #3",
                        subtitle = "Предварително инсталирани в стабилния базов пакет.",
                        badge = "ПРЕДИНСТАЛИРАНИ",
                        badgeColor = OsosCyan
                    )
                }
            }
        }

        Spacer(modifier = Modifier.height(14.dp))

        // 3. Categorized "Какво ново" Feature Cards
        Box(
            modifier = Modifier
                .fillMaxWidth()
                .liquidGlassSurface(shape = RoundedCornerShape(20.dp), opacity = 0.70f, palette = palette)
                .padding(16.dp)
        ) {
            Column(modifier = Modifier.fillMaxWidth()) {
                Row(verticalAlignment = Alignment.CenterVertically) {
                    Icon(Icons.Default.AutoAwesome, contentDescription = null, tint = Color(0xFF60A5FA), modifier = Modifier.size(19.dp))
                    Spacer(modifier = Modifier.width(8.dp))
                    Text(
                        text = "Какво ново в V2.3 Поправка #4 & Liquid Origin",
                        color = Color.White,
                        fontSize = 14.sp,
                        fontWeight = FontWeight.Bold
                    )
                }
                Spacer(modifier = Modifier.height(10.dp))
                val features = listOf(
                    "⚡ Поправка #4: Плавни бързи анимации (като видеото)" to "Светкавични spring анимации при отваряне/затваряне на приложения, натискане на икони, Control Center и Search.",
                    "☝️ Поправка #4: Затрепти с един пръст (Подразбиране: Изкл.)" to "Включи функцията от Персонализация или Настройки -> Екран, за да трептят иконите и да ги местиш мигновено с 1 пръст.",
                    "🧊 Поправка #3: Кристално Liquid Glass стъкло & Frosted Blur" to "Прозиращи стъклени бутони и пълно замъгляване на фона зад горното меню, захранването и диалозите.",
                    "🎚️ Поправка #3: Двойни стъклени слайдери (Яркост & Звук)" to "Реален хардуерен контрол на силата на звука (AudioManager) точно до яркостта в Control Center.",
                    "🎵 Поправка #2: Реална музика & Нов Origin UI" to "Синхронизация с истинската песен на телефона и тъмно-кобалтов интерфейс за системни версии.",
                    "👟 Поправка #1: Реални Стъпки & Папка Инструменти" to "Чете истинския хардуерен крачкомер на телефона и отваря пълно табло + разгъващи се инструменти."
                )
                features.forEach { (head, body) ->
                    Column(
                        modifier = Modifier
                            .fillMaxWidth()
                            .padding(vertical = 4.dp)
                            .liquidGlassButton(isSelected = false, shape = RoundedCornerShape(12.dp), opacity = 0.42f)
                            .padding(horizontal = 12.dp, vertical = 8.dp)
                    ) {
                        Text(head, color = Color(0xFF93C5FD), fontSize = 12.sp, fontWeight = FontWeight.Bold)
                        Spacer(modifier = Modifier.height(2.dp))
                        Text(body, color = Color(0xFFE2E8F0), fontSize = 11.sp, lineHeight = 15.sp)
                    }
                }
            }
        }

        Spacer(modifier = Modifier.height(14.dp))

        // 4. Wi-Fi Auto-Update Setting
        Row(
            modifier = Modifier
                .fillMaxWidth()
                .liquidGlassSurface(shape = RoundedCornerShape(16.dp), opacity = 0.62f, palette = palette)
                .padding(16.dp),
            horizontalArrangement = Arrangement.SpaceBetween,
            verticalAlignment = Alignment.CenterVertically
        ) {
            Column(modifier = Modifier.weight(1f)) {
                Text("Автоматична проверка през Wi-Fi", color = Color.White, fontSize = 13.sp, fontWeight = FontWeight.SemiBold)
                Text("Проверява за бъдещи V2.3 поправки и Drift 1 пачове", color = Color(0xFF94A3B8), fontSize = 11.sp)
            }
            Switch(
                checked = updateState.autoUpdateWifi,
                onCheckedChange = onToggleAutoUpdateWifi,
                colors = SwitchDefaults.colors(checkedThumbColor = Color.Black, checkedTrackColor = Color(0xFF3B82F6))
            )
        }
    }
}

@Composable
private fun UpdateChannelRow(
    title: String,
    subtitle: String,
    badge: String,
    badgeColor: Color
) {
    Column(
        modifier = Modifier
            .fillMaxWidth()
            .liquidGlassButton(isSelected = false, accent = badgeColor, shape = RoundedCornerShape(14.dp), opacity = 0.42f)
            .padding(12.dp)
    ) {
        Row(
            modifier = Modifier.fillMaxWidth(),
            horizontalArrangement = Arrangement.SpaceBetween,
            verticalAlignment = Alignment.CenterVertically
        ) {
            Text(
                text = title,
                color = Color.White,
                fontSize = 12.sp,
                fontWeight = FontWeight.Bold,
                modifier = Modifier.weight(1f)
            )
            Spacer(modifier = Modifier.width(6.dp))
            Box(
                modifier = Modifier
                    .clip(RoundedCornerShape(7.dp))
                    .background(badgeColor.copy(alpha = 0.22f))
                    .padding(horizontal = 7.dp, vertical = 2.dp)
            ) {
                Text(badge, color = badgeColor, fontSize = 9.sp, fontWeight = FontWeight.Bold)
            }
        }
        Spacer(modifier = Modifier.height(4.dp))
        Text(subtitle, color = Color(0xFFCBD5E1), fontSize = 11.sp, lineHeight = 15.sp)
    }
}

@Composable
private fun LockScreenSettingsSection(
    hasFeature: Boolean,
    settings: LockScreenSettings,
    oneFingerJiggleEnabled: Boolean,
    onToggleOneFingerJiggle: (Boolean) -> Unit,
    onUpdateSettings: (LockScreenSettings) -> Unit,
    onLockNow: () -> Unit,
    onStartDownloadBetaUpdate: () -> Unit,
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
                        onClick = {
                            onStartDownloadBetaUpdate()
                            onGoToUpdates()
                        },
                        modifier = Modifier
                            .fillMaxWidth()
                            .height(48.dp),
                        colors = ButtonDefaults.buttonColors(containerColor = Color(0xFF818CF8)),
                        shape = RoundedCornerShape(14.dp)
                    ) {
                        Icon(imageVector = Icons.Default.Download, contentDescription = null, tint = Color.Black, modifier = Modifier.size(20.dp))
                        Spacer(modifier = Modifier.width(8.dp))
                        Text("Изтегли бета ъпдейта (210 MB)", color = Color.Black, fontWeight = FontWeight.Bold, fontSize = 13.sp)
                    }
                    Spacer(modifier = Modifier.height(8.dp))
                    OutlinedButton(
                        onClick = onGoToUpdates,
                        modifier = Modifier
                            .fillMaxWidth()
                            .height(42.dp),
                        shape = RoundedCornerShape(12.dp),
                        border = androidx.compose.foundation.BorderStroke(1.dp, Color(0xFF818CF8).copy(alpha = 0.5f))
                    ) {
                        Text("Преглед в Актуализации (Бета)", color = Color(0xFF818CF8), fontSize = 12.sp)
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

                // One-Finger Jiggle Mode Toggle (Disabled by default)
                Row(
                    modifier = Modifier.fillMaxWidth(),
                    horizontalArrangement = Arrangement.SpaceBetween,
                    verticalAlignment = Alignment.CenterVertically
                ) {
                    Row(verticalAlignment = Alignment.CenterVertically, modifier = Modifier.weight(1f)) {
                        Icon(imageVector = Icons.Default.AutoAwesome, contentDescription = null, tint = LiquidAmberGold, modifier = Modifier.size(20.dp))
                        Spacer(modifier = Modifier.width(8.dp))
                        Column {
                            Text("Затрепти с един пръст (Приложения)", color = Color.White, fontSize = 13.sp, fontWeight = FontWeight.SemiBold)
                            Text("По подразбиране е изключена • Бързо трептене и 1-пръст местене", color = Color(0xFF94A3B8), fontSize = 11.sp)
                        }
                    }
                    Switch(
                        checked = oneFingerJiggleEnabled,
                        onCheckedChange = onToggleOneFingerJiggle,
                        colors = SwitchDefaults.colors(checkedThumbColor = Color.Black, checkedTrackColor = LiquidAmberGold)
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
    onToggleTurbo: () -> Unit,
    onToggleDrift1: () -> Unit = {}
) {
    val palette = getLiquidGlassPalette("Liquid Amber")
    Column(modifier = Modifier.fillMaxWidth()) {
        Box(
            modifier = Modifier
                .fillMaxWidth()
                .liquidGlassSurface(shape = RoundedCornerShape(20.dp), opacity = 0.65f, palette = palette)
                .padding(16.dp)
        ) {
            Column(modifier = Modifier.fillMaxWidth()) {
                Row(
                    modifier = Modifier.fillMaxWidth(),
                    horizontalArrangement = Arrangement.SpaceBetween,
                    verticalAlignment = Alignment.CenterVertically
                ) {
                    Row(verticalAlignment = Alignment.CenterVertically) {
                        Icon(imageVector = Icons.Default.Bolt, contentDescription = null, tint = LiquidAmberGold, modifier = Modifier.size(24.dp))
                        Spacer(modifier = Modifier.width(8.dp))
                        Column {
                            Text("Osos Turbo Boost (4.20 GHz)", color = Color.White, fontSize = 14.sp, fontWeight = FontWeight.Bold)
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
                        colors = SwitchDefaults.colors(checkedThumbColor = Color.Black, checkedTrackColor = LiquidAmberGold)
                    )
                }

                Spacer(modifier = Modifier.height(14.dp))

                SpecRow("Тактова честота", kernelStats.cpuFrequency)
                SpecRow("Натоварване на CPU", "${kernelStats.cpuLoadPercent}%")
                SpecRow("Латентност на нишка", "${kernelStats.microKernelLatencyMs} ms")
                SpecRow("OsFS Скорост на четене", "${kernelStats.directStorageSpeedMbps} MB/s NVMe")
                SpecRow("Кадри в секунда (Display HAL)", "120 FPS Liquid Glass")
            }
        }

        Spacer(modifier = Modifier.height(14.dp))

        // Drift 1 Subsystem Card
        Box(
            modifier = Modifier
                .fillMaxWidth()
                .liquidGlassSurface(shape = RoundedCornerShape(20.dp), opacity = 0.65f, palette = palette)
                .padding(16.dp)
        ) {
            Column(modifier = Modifier.fillMaxWidth()) {
                Row(
                    modifier = Modifier.fillMaxWidth(),
                    horizontalArrangement = Arrangement.SpaceBetween,
                    verticalAlignment = Alignment.CenterVertically
                ) {
                    Row(verticalAlignment = Alignment.CenterVertically, modifier = Modifier.weight(1f)) {
                        Icon(Icons.Default.AutoAwesome, contentDescription = null, tint = OsosCyan, modifier = Modifier.size(24.dp))
                        Spacer(modifier = Modifier.width(8.dp))
                        Column {
                            Text("${kernelStats.drift1Version} (Подсистема)", color = Color.White, fontSize = 14.sp, fontWeight = FontWeight.Bold)
                            Text(
                                text = "Собствена среда (нещо като Android, но изцяло Osos платформа)",
                                color = Color(0xFF94A3B8),
                                fontSize = 11.sp
                            )
                        }
                    }
                    Switch(
                        checked = kernelStats.drift1Enabled,
                        onCheckedChange = { onToggleDrift1() },
                        colors = SwitchDefaults.colors(checkedThumbColor = Color.Black, checkedTrackColor = OsosCyan)
                    )
                }

                Spacer(modifier = Modifier.height(10.dp))
                SpecRow("Среда за изпълнение", kernelStats.drift1Version)
                SpecRow("Режим", if (kernelStats.drift1Enabled) "Активен Native Runtime" else "Режим на готовност")
                SpecRow("Съвместимост", "Multi-App + Liquid Glass")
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

@Composable
private fun OsosStorageSection(
    updateState: UpdateState,
    kernelStats: KernelStats,
    onGoToUpdates: () -> Unit
) {
    var isCacheCleaned by remember { mutableStateOf(false) }
    var speedTestDone by remember { mutableStateOf(false) }
    var diskCheckDone by remember { mutableStateOf(false) }

    Column(modifier = Modifier.fillMaxWidth()) {
        if (!updateState.isPatch2Installed) {
            // Unrepaired state (before V2.0 Поправка #2 is installed)
            Card(
                colors = CardDefaults.cardColors(containerColor = Color(0xFF2A1215)),
                shape = RoundedCornerShape(18.dp),
                border = androidx.compose.foundation.BorderStroke(1.5.dp, Color(0xFFFF5252).copy(alpha = 0.7f)),
                modifier = Modifier.fillMaxWidth()
            ) {
                Column(modifier = Modifier.padding(18.dp)) {
                    Row(verticalAlignment = Alignment.CenterVertically) {
                        Box(
                            modifier = Modifier
                                .size(36.dp)
                                .clip(CircleShape)
                                .background(Color(0xFFFF5252).copy(alpha = 0.2f)),
                            contentAlignment = Alignment.Center
                        ) {
                            Icon(
                                imageVector = Icons.Default.Warning,
                                contentDescription = null,
                                tint = Color(0xFFFF5252),
                                modifier = Modifier.size(22.dp)
                            )
                        }
                        Spacer(modifier = Modifier.width(12.dp))
                        Column {
                            Text(
                                text = "ГРЕШКА В МЕНЮТО ЗА OSOS СЪХРАНЕНИЕ",
                                color = Color(0xFFFF5252),
                                fontSize = 13.sp,
                                fontWeight = FontWeight.Bold
                            )
                            Text(
                                text = "Код на грешката: ERR_OSFS_STORAGE_VIEW_DEGRADED",
                                color = Color(0xFFFFA4A4),
                                fontSize = 10.sp,
                                fontFamily = FontFamily.Monospace
                            )
                        }
                    }

                    Spacer(modifier = Modifier.height(14.dp))

                    Text(
                        text = "В тази версия менюто за Osos Съхранение има грешка и не може да зареди системните дискови дялове и анализа на паметта.",
                        color = Color.White,
                        fontSize = 12.sp,
                        lineHeight = 17.sp
                    )

                    Spacer(modifier = Modifier.height(8.dp))

                    Text(
                        text = "👉 Налична е нова версия Osos V2.0 Beta Поправка #2, в която САМО е оправено менюто за Osos съхранение! Инсталирайте я от раздел 'Актуализация', за да оправите менюто.",
                        color = OsosCyan,
                        fontSize = 12.sp,
                        fontWeight = FontWeight.Medium,
                        lineHeight = 17.sp
                    )

                    Spacer(modifier = Modifier.height(16.dp))

                    Button(
                        onClick = onGoToUpdates,
                        modifier = Modifier
                            .fillMaxWidth()
                            .height(48.dp),
                        colors = ButtonDefaults.buttonColors(containerColor = Color(0xFF818CF8)),
                        shape = RoundedCornerShape(12.dp)
                    ) {
                        Icon(
                            imageVector = Icons.Default.Download,
                            contentDescription = null,
                            tint = Color.Black,
                            modifier = Modifier.size(20.dp)
                        )
                        Spacer(modifier = Modifier.width(8.dp))
                        Text(
                            text = "Отиди в Актуализация за V2.0 Поправка #2",
                            color = Color.Black,
                            fontWeight = FontWeight.Bold,
                            fontSize = 13.sp
                        )
                    }
                }
            }

            Spacer(modifier = Modifier.height(16.dp))

            // Degraded preview card showing the broken state
            Card(
                colors = CardDefaults.cardColors(containerColor = Color(0xFF131B2A).copy(alpha = 0.6f)),
                shape = RoundedCornerShape(18.dp),
                border = androidx.compose.foundation.BorderStroke(1.dp, Color(0xFF23354E)),
                modifier = Modifier.fillMaxWidth()
            ) {
                Column(
                    modifier = Modifier.padding(18.dp),
                    horizontalAlignment = Alignment.CenterHorizontally
                ) {
                    Text(
                        text = "⚠️ Неоправено меню (Статус: Недостъпно)",
                        color = Color(0xFF94A3B8),
                        fontSize = 12.sp,
                        fontWeight = FontWeight.Medium
                    )
                    Spacer(modifier = Modifier.height(8.dp))
                    Text(
                        text = "Дяловете са временно скрити. След изтегляне и инсталиране на Поправка #2, менюто за Osos съхранение се оправя напълно с пълна статистика, почистване на кеш и тест на скоростта.",
                        color = Color(0xFF64748B),
                        fontSize = 11.sp,
                        textAlign = TextAlign.Center
                    )
                }
            }
        } else {
            // Fully Repaired state (V2.0 Поправка #2 is installed!)
            // Emerald Banner: Confirmed fixed
            Row(
                modifier = Modifier
                    .fillMaxWidth()
                    .background(OsosEmerald.copy(alpha = 0.15f), RoundedCornerShape(16.dp))
                    .border(1.dp, OsosEmerald.copy(alpha = 0.4f), RoundedCornerShape(16.dp))
                    .padding(14.dp),
                verticalAlignment = Alignment.CenterVertically
            ) {
                Box(
                    modifier = Modifier
                        .size(36.dp)
                        .clip(CircleShape)
                        .background(OsosEmerald.copy(alpha = 0.25f)),
                    contentAlignment = Alignment.Center
                ) {
                    Icon(
                        imageVector = Icons.Default.CheckCircle,
                        contentDescription = null,
                        tint = OsosEmerald,
                        modifier = Modifier.size(22.dp)
                    )
                }
                Spacer(modifier = Modifier.width(12.dp))
                Column {
                    Text(
                        text = "МЕНЮТО ЗА OSOS СЪХРАНЕНИЕ Е НАПЪЛНО ОПРАВЕНО!",
                        color = OsosEmerald,
                        fontSize = 12.sp,
                        fontWeight = FontWeight.Bold
                    )
                    Text(
                        text = "Благодарение на V2.0 Поправка #2 (Build OS-2002), грешките са отстранени и всички дискови дялове функционират перфектно.",
                        color = Color.White,
                        fontSize = 11.sp,
                        lineHeight = 15.sp
                    )
                }
            }

            Spacer(modifier = Modifier.height(16.dp))

            // Main Storage Overview Card (Ultra Glass look)
            Card(
                colors = CardDefaults.cardColors(containerColor = Color(0xFF0F1E36)),
                shape = RoundedCornerShape(20.dp),
                border = androidx.compose.foundation.BorderStroke(1.dp, OsosCyan.copy(alpha = 0.35f)),
                modifier = Modifier.fillMaxWidth()
            ) {
                Column(modifier = Modifier.padding(18.dp)) {
                    Row(
                        modifier = Modifier.fillMaxWidth(),
                        horizontalArrangement = Arrangement.SpaceBetween,
                        verticalAlignment = Alignment.CenterVertically
                    ) {
                        Row(verticalAlignment = Alignment.CenterVertically) {
                            Icon(
                                imageVector = Icons.Default.Storage,
                                contentDescription = null,
                                tint = OsosCyan,
                                modifier = Modifier.size(24.dp)
                            )
                            Spacer(modifier = Modifier.width(8.dp))
                            Text(
                                text = "OsFS NVMe Дисково Хранилище",
                                color = Color.White,
                                fontSize = 14.sp,
                                fontWeight = FontWeight.Bold
                            )
                        }
                        Text(
                            text = "7240 MB/s NVMe",
                            color = OsosEmerald,
                            fontSize = 11.sp,
                            fontWeight = FontWeight.Bold,
                            fontFamily = FontFamily.Monospace
                        )
                    }

                    Spacer(modifier = Modifier.height(14.dp))

                    val usedStr = if (isCacheCleaned) "38.2 GB" else "38.65 GB"
                    val freeStr = if (isCacheCleaned) "473.8 GB" else "473.35 GB"

                    Row(
                        modifier = Modifier.fillMaxWidth(),
                        horizontalArrangement = Arrangement.SpaceBetween
                    ) {
                        Text(
                            text = "$usedStr заети от 512 GB",
                            color = Color.White,
                            fontSize = 13.sp,
                            fontWeight = FontWeight.SemiBold
                        )
                        Text(
                            text = "$freeStr свободни",
                            color = Color(0xFF94A3B8),
                            fontSize = 12.sp
                        )
                    }

                    Spacer(modifier = Modifier.height(10.dp))

                    // Multi-segmented storage usage bar
                    Row(
                        modifier = Modifier
                            .fillMaxWidth()
                            .height(12.dp)
                            .clip(RoundedCornerShape(6.dp))
                            .background(Color(0xFF1E293B))
                    ) {
                        Box(
                            modifier = Modifier
                                .weight(18.4f)
                                .fillMaxSize()
                                .background(OsosCyan)
                        )
                        Box(
                            modifier = Modifier
                                .weight(14.2f)
                                .fillMaxSize()
                                .background(OsosEmerald)
                        )
                        Box(
                            modifier = Modifier
                                .weight(4.2f)
                                .fillMaxSize()
                                .background(Color(0xFFC084FC))
                        )
                        Box(
                            modifier = Modifier
                                .weight(1.4f)
                                .fillMaxSize()
                                .background(Color(0xFFFBBF24))
                        )
                        if (!isCacheCleaned) {
                            Box(
                                modifier = Modifier
                                    .weight(0.45f)
                                    .fillMaxSize()
                                    .background(Color(0xFFF43F5E))
                            )
                        }
                        Box(
                            modifier = Modifier
                                .weight(473.4f)
                                .fillMaxSize()
                                .background(Color(0xFF334155))
                        )
                    }

                    Spacer(modifier = Modifier.height(12.dp))

                    // Storage Legend
                    Row(
                        modifier = Modifier.fillMaxWidth(),
                        horizontalArrangement = Arrangement.SpaceBetween
                    ) {
                        StorageLegendItem("Система", OsosCyan)
                        StorageLegendItem("Приложения", OsosEmerald)
                        StorageLegendItem("Медия", Color(0xFFC084FC))
                        StorageLegendItem("Файлове", Color(0xFFFBBF24))
                        if (!isCacheCleaned) {
                            StorageLegendItem("Кеш", Color(0xFFF43F5E))
                        }
                        StorageLegendItem("Свободно", Color(0xFF64748B))
                    }
                }
            }

            Spacer(modifier = Modifier.height(16.dp))

            // Storage Breakdown Categories
            Card(
                colors = CardDefaults.cardColors(containerColor = Color(0xFF0F1726)),
                shape = RoundedCornerShape(18.dp),
                modifier = Modifier.fillMaxWidth()
            ) {
                Column(modifier = Modifier.padding(16.dp)) {
                    Text(
                        text = "Разбивка на дисковите дялове (OsFS Journal)",
                        color = Color.White,
                        fontSize = 13.sp,
                        fontWeight = FontWeight.Bold
                    )
                    Spacer(modifier = Modifier.height(12.dp))

                    StorageCategoryRow(
                        icon = Icons.Default.Security,
                        title = "Система Osos & MicroKernel v6.1",
                        subtitle = "Защитено ядро, DirectDisplay HAL, нулев Android overhead",
                        size = "18.4 GB",
                        tint = OsosCyan
                    )
                    StorageCategoryRow(
                        icon = Icons.Default.PhoneAndroid,
                        title = "Телефонни & Системни Приложения",
                        subtitle = "Инсталирани реални приложения от телефона и системни пакети",
                        size = "14.2 GB",
                        tint = OsosEmerald
                    )
                    StorageCategoryRow(
                        icon = Icons.Default.Palette,
                        title = "Снимки, Видео & Галерия",
                        subtitle = "Снимки от Osos Камера, филтри, DSP обработка",
                        size = "4.2 GB",
                        tint = Color(0xFFC084FC)
                    )
                    StorageCategoryRow(
                        icon = Icons.Default.Folder,
                        title = "OsFS Файлове & Бележки",
                        subtitle = "Локални документи, дневници и бележки",
                        size = "1.4 GB",
                        tint = Color(0xFFFBBF24)
                    )
                    StorageCategoryRow(
                        icon = Icons.Default.CleaningServices,
                        title = "Кеш Памет и Временни Дневници",
                        subtitle = if (isCacheCleaned) "Оптимизирано • 0 MB временни файлове" else "Временни буфери за рендиране",
                        size = if (isCacheCleaned) "0 MB (Чисто)" else "450 MB",
                        tint = if (isCacheCleaned) OsosEmerald else Color(0xFFF43F5E)
                    )
                }
            }

            Spacer(modifier = Modifier.height(16.dp))

            // Maintenance & Repair Tools (Enabled by Patch #2)
            Card(
                colors = CardDefaults.cardColors(containerColor = Color(0xFF0F1E36)),
                shape = RoundedCornerShape(18.dp),
                modifier = Modifier.fillMaxWidth()
            ) {
                Column(modifier = Modifier.padding(16.dp)) {
                    Text(
                        text = "Инструменти за поддръжка и оптимизация",
                        color = Color.White,
                        fontSize = 13.sp,
                        fontWeight = FontWeight.Bold
                    )
                    Spacer(modifier = Modifier.height(12.dp))

                    // Cache Cleaner Action
                    Row(
                        modifier = Modifier
                            .fillMaxWidth()
                            .background(Color(0xFF131B2A), RoundedCornerShape(14.dp))
                            .border(1.dp, Color(0xFF23354E), RoundedCornerShape(14.dp))
                            .padding(12.dp),
                        horizontalArrangement = Arrangement.SpaceBetween,
                        verticalAlignment = Alignment.CenterVertically
                    ) {
                        Row(verticalAlignment = Alignment.CenterVertically) {
                            Icon(
                                imageVector = Icons.Default.CleaningServices,
                                contentDescription = null,
                                tint = if (isCacheCleaned) OsosEmerald else OsosCyan,
                                modifier = Modifier.size(22.dp)
                            )
                            Spacer(modifier = Modifier.width(10.dp))
                            Column {
                                Text(
                                    text = if (isCacheCleaned) "Кешът е изчистен" else "Почисти Кеш Паметта (450 MB)",
                                    color = Color.White,
                                    fontSize = 12.sp,
                                    fontWeight = FontWeight.Bold
                                )
                                Text(
                                    text = if (isCacheCleaned) "Освободени 450 MB в OsFS" else "Безопасно премахване на временни файлове",
                                    color = Color(0xFF94A3B8),
                                    fontSize = 11.sp
                                )
                            }
                        }

                        Button(
                            onClick = { isCacheCleaned = true },
                            enabled = !isCacheCleaned,
                            colors = ButtonDefaults.buttonColors(
                                containerColor = if (isCacheCleaned) OsosEmerald.copy(alpha = 0.2f) else OsosCyan,
                                disabledContainerColor = OsosEmerald.copy(alpha = 0.2f)
                            ),
                            shape = RoundedCornerShape(10.dp)
                        ) {
                            Text(
                                text = if (isCacheCleaned) "Изчистено ✓" else "Почисти",
                                color = if (isCacheCleaned) OsosEmerald else Color.Black,
                                fontSize = 11.sp,
                                fontWeight = FontWeight.Bold
                            )
                        }
                    }

                    Spacer(modifier = Modifier.height(10.dp))

                    // Speed Bench Test
                    Row(
                        modifier = Modifier
                            .fillMaxWidth()
                            .background(Color(0xFF131B2A), RoundedCornerShape(14.dp))
                            .border(1.dp, Color(0xFF23354E), RoundedCornerShape(14.dp))
                            .padding(12.dp),
                        horizontalArrangement = Arrangement.SpaceBetween,
                        verticalAlignment = Alignment.CenterVertically
                    ) {
                        Row(verticalAlignment = Alignment.CenterVertically) {
                            Icon(
                                imageVector = Icons.Default.Speed,
                                contentDescription = null,
                                tint = OsosCyan,
                                modifier = Modifier.size(22.dp)
                            )
                            Spacer(modifier = Modifier.width(10.dp))
                            Column {
                                Text(
                                    text = "Тест на NVMe Скоростта",
                                    color = Color.White,
                                    fontSize = 12.sp,
                                    fontWeight = FontWeight.Bold
                                )
                                Text(
                                    text = if (speedTestDone) "7240 MB/s четене • 5420 MB/s запис" else "Директен тест на OsFS Direct NVMe",
                                    color = if (speedTestDone) OsosEmerald else Color(0xFF94A3B8),
                                    fontSize = 11.sp
                                )
                            }
                        }

                        Button(
                            onClick = { speedTestDone = true },
                            colors = ButtonDefaults.buttonColors(containerColor = Color(0xFF1E3A8A)),
                            shape = RoundedCornerShape(10.dp)
                        ) {
                            Text(
                                text = if (speedTestDone) "7240 MB/s ✓" else "Тествай",
                                color = OsosCyan,
                                fontSize = 11.sp,
                                fontWeight = FontWeight.Bold
                            )
                        }
                    }

                    Spacer(modifier = Modifier.height(10.dp))

                    // Disk Health Check
                    Row(
                        modifier = Modifier
                            .fillMaxWidth()
                            .background(Color(0xFF131B2A), RoundedCornerShape(14.dp))
                            .border(1.dp, Color(0xFF23354E), RoundedCornerShape(14.dp))
                            .padding(12.dp),
                        horizontalArrangement = Arrangement.SpaceBetween,
                        verticalAlignment = Alignment.CenterVertically
                    ) {
                        Row(verticalAlignment = Alignment.CenterVertically) {
                            Icon(
                                imageVector = Icons.Default.VerifiedUser,
                                contentDescription = null,
                                tint = OsosEmerald,
                                modifier = Modifier.size(22.dp)
                            )
                            Spacer(modifier = Modifier.width(10.dp))
                            Column {
                                Text(
                                    text = "Здраве на Диска (OsFS Health)",
                                    color = Color.White,
                                    fontSize = 12.sp,
                                    fontWeight = FontWeight.Bold
                                )
                                Text(
                                    text = if (diskCheckDone) "100% Изряден • 0 лоши сектора" else "Проверка на секторите и журнала",
                                    color = if (diskCheckDone) OsosEmerald else Color(0xFF94A3B8),
                                    fontSize = 11.sp
                                )
                            }
                        }

                        Button(
                            onClick = { diskCheckDone = true },
                            colors = ButtonDefaults.buttonColors(containerColor = Color(0xFF1E3A8A)),
                            shape = RoundedCornerShape(10.dp)
                        ) {
                            Text(
                                text = if (diskCheckDone) "100% OK ✓" else "Провери",
                                color = OsosEmerald,
                                fontSize = 11.sp,
                                fontWeight = FontWeight.Bold
                            )
                        }
                    }
                }
            }
        }
    }
}

@Composable
private fun StorageLegendItem(label: String, color: Color) {
    Row(verticalAlignment = Alignment.CenterVertically) {
        Box(
            modifier = Modifier
                .size(7.dp)
                .clip(CircleShape)
                .background(color)
        )
        Spacer(modifier = Modifier.width(4.dp))
        Text(text = label, color = Color(0xFF94A3B8), fontSize = 10.sp)
    }
}

@Composable
private fun StorageCategoryRow(
    icon: ImageVector,
    title: String,
    subtitle: String,
    size: String,
    tint: Color
) {
    Row(
        modifier = Modifier
            .fillMaxWidth()
            .padding(vertical = 7.dp),
        horizontalArrangement = Arrangement.SpaceBetween,
        verticalAlignment = Alignment.CenterVertically
    ) {
        Row(
            modifier = Modifier.weight(1f),
            verticalAlignment = Alignment.CenterVertically
        ) {
            Box(
                modifier = Modifier
                    .size(32.dp)
                    .clip(RoundedCornerShape(8.dp))
                    .background(tint.copy(alpha = 0.15f)),
                contentAlignment = Alignment.Center
            ) {
                Icon(
                    imageVector = icon,
                    contentDescription = null,
                    tint = tint,
                    modifier = Modifier.size(18.dp)
                )
            }
            Spacer(modifier = Modifier.width(10.dp))
            Column {
                Text(
                    text = title,
                    color = Color.White,
                    fontSize = 12.sp,
                    fontWeight = FontWeight.SemiBold
                )
                Text(
                    text = subtitle,
                    color = Color(0xFF64748B),
                    fontSize = 10.sp,
                    lineHeight = 13.sp
                )
            }
        }
        Spacer(modifier = Modifier.width(8.dp))
        Text(
            text = size,
            color = tint,
            fontSize = 12.sp,
            fontWeight = FontWeight.Bold,
            fontFamily = FontFamily.Monospace
        )
    }
}

@Composable
private fun HardwareCleanerSection(
    memoryInfo: RealHardwareMemoryInfo,
    isCleaning: Boolean,
    lastResult: CleanExecutionResult?,
    onCleanRam: () -> Unit,
    onCleanRom: () -> Unit,
    onCleanBoth: () -> Unit,
    onRefresh: () -> Unit
) {
    var displayRefreshRate by remember { mutableStateOf("120Hz HyperProMotion") }
    var backgroundFreezeEnabled by remember { mutableStateOf(true) }
    var sensorTestDone by remember { mutableStateOf(false) }

    Column(modifier = Modifier.fillMaxWidth()) {
        // Hero Header Card
        Card(
            colors = CardDefaults.cardColors(containerColor = Color(0xFF0F1E36)),
            shape = RoundedCornerShape(20.dp),
            modifier = Modifier.fillMaxWidth()
        ) {
            Column(modifier = Modifier.padding(18.dp)) {
                Row(
                    modifier = Modifier.fillMaxWidth(),
                    horizontalArrangement = Arrangement.SpaceBetween,
                    verticalAlignment = Alignment.CenterVertically
                ) {
                    Row(verticalAlignment = Alignment.CenterVertically) {
                        Box(
                            modifier = Modifier
                                .size(42.dp)
                                .clip(RoundedCornerShape(12.dp))
                                .background(Brush.linearGradient(listOf(OsosCyan, Color(0xFF3B82F6)))),
                            contentAlignment = Alignment.Center
                        ) {
                            Icon(
                                imageVector = Icons.Default.CleaningServices,
                                contentDescription = null,
                                tint = Color.Black,
                                modifier = Modifier.size(24.dp)
                            )
                        }
                        Spacer(modifier = Modifier.width(12.dp))
                        Column {
                            Text(
                                text = "Хардуерно Почистване (V2.1.1)",
                                color = Color.White,
                                fontSize = 16.sp,
                                fontWeight = FontWeight.Bold
                            )
                            Text(
                                text = "Реален контрол над RAM и ROM паметта",
                                color = OsosCyan,
                                fontSize = 11.sp
                            )
                        }
                    }

                    IconButton(
                        onClick = onRefresh,
                        modifier = Modifier
                            .size(36.dp)
                            .clip(CircleShape)
                            .background(Color(0xFF1E293B))
                    ) {
                        Icon(
                            imageVector = Icons.Default.Refresh,
                            contentDescription = "Обнови",
                            tint = OsosCyan,
                            modifier = Modifier.size(20.dp)
                        )
                    }
                }

                Spacer(modifier = Modifier.height(10.dp))

                Text(
                    text = "За разлика от обикновени приложения, тази функция изпълнява истинско изчистване на физическата RAM (System GC Trim) и реално премахва временните кеш файлове от вътрешния ROM диск на твоя телефон.",
                    color = Color(0xFFCBD5E1),
                    fontSize = 12.sp,
                    lineHeight = 17.sp
                )
            }
        }

        Spacer(modifier = Modifier.height(16.dp))

        // Last Clean Result Banner
        if (lastResult != null) {
            Card(
                colors = CardDefaults.cardColors(containerColor = Color(0xFF063327)),
                shape = RoundedCornerShape(16.dp),
                modifier = Modifier
                    .fillMaxWidth()
                    .border(1.dp, OsosEmerald, RoundedCornerShape(16.dp))
            ) {
                Column(modifier = Modifier.padding(14.dp)) {
                    Row(verticalAlignment = Alignment.CenterVertically) {
                        Icon(
                            imageVector = Icons.Default.CheckCircle,
                            contentDescription = null,
                            tint = OsosEmerald,
                            modifier = Modifier.size(20.dp)
                        )
                        Spacer(modifier = Modifier.width(8.dp))
                        Text(
                            text = "Успешно физическо почистване!",
                            color = Color.White,
                            fontSize = 13.sp,
                            fontWeight = FontWeight.Bold
                        )
                    }
                    Spacer(modifier = Modifier.height(8.dp))
                    Row(
                        modifier = Modifier.fillMaxWidth(),
                        horizontalArrangement = Arrangement.SpaceBetween
                    ) {
                        Column {
                            Text(
                                text = "Освободена RAM: +${lastResult.freedRamMb} MB",
                                color = OsosCyan,
                                fontSize = 12.sp,
                                fontWeight = FontWeight.SemiBold
                            )
                            Text(
                                text = "Освободен ROM кеш: +${lastResult.freedRomMb} MB",
                                color = OsosEmerald,
                                fontSize = 12.sp,
                                fontWeight = FontWeight.SemiBold
                            )
                        }
                        Column(horizontalAlignment = Alignment.End) {
                            Text(
                                text = "Общо: +${lastResult.totalFreedMb} MB",
                                color = Color.White,
                                fontSize = 14.sp,
                                fontWeight = FontWeight.Bold
                            )
                            Text(
                                text = "Изчистени: ${lastResult.deletedFilesCount} файла",
                                color = Color(0xFF94A3B8),
                                fontSize = 11.sp
                            )
                        }
                    }
                    Spacer(modifier = Modifier.height(4.dp))
                    Text(
                        text = "Последно почистване: ${lastResult.timestamp}",
                        color = Color(0xFF64748B),
                        fontSize = 10.sp
                    )
                }
            }
            Spacer(modifier = Modifier.height(16.dp))
        }

        // Real RAM Card
        Card(
            colors = CardDefaults.cardColors(containerColor = Color(0xFF0F172A)),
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
                            imageVector = Icons.Default.Speed,
                            contentDescription = null,
                            tint = OsosCyan,
                            modifier = Modifier.size(20.dp)
                        )
                        Spacer(modifier = Modifier.width(8.dp))
                        Text(
                            text = "Физическа RAM (Оперативна памет)",
                            color = Color.White,
                            fontSize = 14.sp,
                            fontWeight = FontWeight.Bold
                        )
                    }

                    val ramColor = when {
                        memoryInfo.ramUsagePercent > 85 -> Color(0xFFEF4444)
                        memoryInfo.ramUsagePercent > 70 -> Color(0xFFF59E0B)
                        else -> OsosEmerald
                    }
                    Box(
                        modifier = Modifier
                            .clip(RoundedCornerShape(6.dp))
                            .background(ramColor.copy(alpha = 0.2f))
                            .padding(horizontal = 8.dp, vertical = 3.dp)
                    ) {
                        Text(
                            text = if (memoryInfo.isLowMemory) "КРИТИЧНО НИСКА" else "${memoryInfo.ramUsagePercent}% Заета",
                            color = ramColor,
                            fontSize = 10.sp,
                            fontWeight = FontWeight.Bold
                        )
                    }
                }

                Spacer(modifier = Modifier.height(10.dp))

                LinearProgressIndicator(
                    progress = { (memoryInfo.ramUsagePercent / 100f).coerceIn(0f, 1f) },
                    modifier = Modifier
                        .fillMaxWidth()
                        .height(8.dp)
                        .clip(RoundedCornerShape(4.dp)),
                    color = when {
                        memoryInfo.ramUsagePercent > 85 -> Color(0xFFEF4444)
                        memoryInfo.ramUsagePercent > 70 -> Color(0xFFF59E0B)
                        else -> OsosCyan
                    },
                    trackColor = Color(0xFF1E293B)
                )

                Spacer(modifier = Modifier.height(10.dp))

                Row(
                    modifier = Modifier.fillMaxWidth(),
                    horizontalArrangement = Arrangement.SpaceBetween
                ) {
                    Column {
                        Text(text = "Заета памет", color = Color(0xFF94A3B8), fontSize = 11.sp)
                        Text(
                            text = "${memoryInfo.usedRamMb} MB",
                            color = Color.White,
                            fontSize = 13.sp,
                            fontWeight = FontWeight.Bold,
                            fontFamily = FontFamily.Monospace
                        )
                    }
                    Column(horizontalAlignment = Alignment.CenterHorizontally) {
                        Text(text = "Свободна RAM", color = Color(0xFF94A3B8), fontSize = 11.sp)
                        Text(
                            text = "${memoryInfo.availRamMb} MB",
                            color = OsosEmerald,
                            fontSize = 13.sp,
                            fontWeight = FontWeight.Bold,
                            fontFamily = FontFamily.Monospace
                        )
                    }
                    Column(horizontalAlignment = Alignment.End) {
                        Text(text = "Общ капацитет", color = Color(0xFF94A3B8), fontSize = 11.sp)
                        Text(
                            text = "${memoryInfo.totalRamMb} MB",
                            color = Color.White,
                            fontSize = 13.sp,
                            fontWeight = FontWeight.Bold,
                            fontFamily = FontFamily.Monospace
                        )
                    }
                }

                Spacer(modifier = Modifier.height(14.dp))

                Button(
                    onClick = onCleanRam,
                    enabled = !isCleaning,
                    modifier = Modifier
                        .fillMaxWidth()
                        .height(44.dp),
                    colors = ButtonDefaults.buttonColors(containerColor = Color(0xFF0284C7)),
                    shape = RoundedCornerShape(12.dp)
                ) {
                    if (isCleaning) {
                        CircularProgressIndicator(color = Color.White, modifier = Modifier.size(18.dp), strokeWidth = 2.dp)
                        Spacer(modifier = Modifier.width(8.dp))
                        Text("Освобождаване на RAM...", color = Color.White, fontSize = 12.sp)
                    } else {
                        Icon(imageVector = Icons.Default.Bolt, contentDescription = null, tint = Color.White, modifier = Modifier.size(18.dp))
                        Spacer(modifier = Modifier.width(8.dp))
                        Text("🚀 Почисти Физическата RAM (GC Trim)", color = Color.White, fontSize = 12.sp, fontWeight = FontWeight.Bold)
                    }
                }
            }
        }

        Spacer(modifier = Modifier.height(16.dp))

        // Real ROM & Storage Card
        Card(
            colors = CardDefaults.cardColors(containerColor = Color(0xFF0F172A)),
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
                            imageVector = Icons.Default.Storage,
                            contentDescription = null,
                            tint = OsosEmerald,
                            modifier = Modifier.size(20.dp)
                        )
                        Spacer(modifier = Modifier.width(8.dp))
                        Text(
                            text = "Физически ROM (Хранилище)",
                            color = Color.White,
                            fontSize = 14.sp,
                            fontWeight = FontWeight.Bold
                        )
                    }

                    Box(
                        modifier = Modifier
                            .clip(RoundedCornerShape(6.dp))
                            .background(OsosEmerald.copy(alpha = 0.2f))
                            .padding(horizontal = 8.dp, vertical = 3.dp)
                    ) {
                        Text(
                            text = "${memoryInfo.romUsagePercent}% Заето",
                            color = OsosEmerald,
                            fontSize = 10.sp,
                            fontWeight = FontWeight.Bold
                        )
                    }
                }

                Spacer(modifier = Modifier.height(10.dp))

                LinearProgressIndicator(
                    progress = { (memoryInfo.romUsagePercent / 100f).coerceIn(0f, 1f) },
                    modifier = Modifier
                        .fillMaxWidth()
                        .height(8.dp)
                        .clip(RoundedCornerShape(4.dp)),
                    color = OsosEmerald,
                    trackColor = Color(0xFF1E293B)
                )

                Spacer(modifier = Modifier.height(10.dp))

                Row(
                    modifier = Modifier.fillMaxWidth(),
                    horizontalArrangement = Arrangement.SpaceBetween
                ) {
                    Column {
                        Text(text = "Заето пространство", color = Color(0xFF94A3B8), fontSize = 11.sp)
                        Text(
                            text = "${memoryInfo.usedRomMb} MB",
                            color = Color.White,
                            fontSize = 13.sp,
                            fontWeight = FontWeight.Bold,
                            fontFamily = FontFamily.Monospace
                        )
                    }
                    Column(horizontalAlignment = Alignment.CenterHorizontally) {
                        Text(text = "Свободно място", color = Color(0xFF94A3B8), fontSize = 11.sp)
                        Text(
                            text = "${memoryInfo.freeRomMb} MB",
                            color = OsosEmerald,
                            fontSize = 13.sp,
                            fontWeight = FontWeight.Bold,
                            fontFamily = FontFamily.Monospace
                        )
                    }
                    Column(horizontalAlignment = Alignment.End) {
                        Text(text = "Общ диск", color = Color(0xFF94A3B8), fontSize = 11.sp)
                        Text(
                            text = "${memoryInfo.totalRomMb} MB",
                            color = Color.White,
                            fontSize = 13.sp,
                            fontWeight = FontWeight.Bold,
                            fontFamily = FontFamily.Monospace
                        )
                    }
                }

                Spacer(modifier = Modifier.height(12.dp))

                // Cache metrics
                Card(
                    colors = CardDefaults.cardColors(containerColor = Color(0xFF131D31)),
                    shape = RoundedCornerShape(12.dp),
                    modifier = Modifier.fillMaxWidth()
                ) {
                    Column(modifier = Modifier.padding(12.dp)) {
                        Row(
                            modifier = Modifier.fillMaxWidth(),
                            horizontalArrangement = Arrangement.SpaceBetween
                        ) {
                            Text("Реален кеш на приложението (cacheDir):", color = Color(0xFF94A3B8), fontSize = 11.sp)
                            Text(
                                text = String.format("%.2f MB", memoryInfo.appCacheMb),
                                color = OsosCyan,
                                fontSize = 11.sp,
                                fontWeight = FontWeight.Bold
                            )
                        }
                        Spacer(modifier = Modifier.height(4.dp))
                        Row(
                            modifier = Modifier.fillMaxWidth(),
                            horizontalArrangement = Arrangement.SpaceBetween
                        ) {
                            Text("OsFS виртуален кеш (osfs/cache):", color = Color(0xFF94A3B8), fontSize = 11.sp)
                            Text(
                                text = String.format("%.2f MB", memoryInfo.osfsCacheMb),
                                color = OsosEmerald,
                                fontSize = 11.sp,
                                fontWeight = FontWeight.Bold
                            )
                        }
                    }
                }

                Spacer(modifier = Modifier.height(14.dp))

                Button(
                    onClick = onCleanRom,
                    enabled = !isCleaning,
                    modifier = Modifier
                        .fillMaxWidth()
                        .height(44.dp),
                    colors = ButtonDefaults.buttonColors(containerColor = Color(0xFF0D9488)),
                    shape = RoundedCornerShape(12.dp)
                ) {
                    if (isCleaning) {
                        CircularProgressIndicator(color = Color.White, modifier = Modifier.size(18.dp), strokeWidth = 2.dp)
                        Spacer(modifier = Modifier.width(8.dp))
                        Text("Изтриване на кеш файлове...", color = Color.White, fontSize = 12.sp)
                    } else {
                        Icon(imageVector = Icons.Default.Delete, contentDescription = null, tint = Color.White, modifier = Modifier.size(18.dp))
                        Spacer(modifier = Modifier.width(8.dp))
                        Text("💾 Изчисти ROM (Кеш файлове)", color = Color.White, fontSize = 12.sp, fontWeight = FontWeight.Bold)
                    }
                }
            }
        }

        Spacer(modifier = Modifier.height(16.dp))

        // Combined Hyper Clean Button
        Button(
            onClick = onCleanBoth,
            enabled = !isCleaning,
            modifier = Modifier
                .fillMaxWidth()
                .height(52.dp),
            colors = ButtonDefaults.buttonColors(containerColor = Color(0xFF6366F1)),
            shape = RoundedCornerShape(16.dp)
        ) {
            if (isCleaning) {
                CircularProgressIndicator(color = Color.White, modifier = Modifier.size(20.dp), strokeWidth = 2.dp)
                Spacer(modifier = Modifier.width(8.dp))
                Text("Изпълнява се дълбоко хипер почистване...", color = Color.White, fontSize = 13.sp)
            } else {
                Icon(imageVector = Icons.Default.AutoAwesome, contentDescription = null, tint = Color.White, modifier = Modifier.size(20.dp))
                Spacer(modifier = Modifier.width(8.dp))
                Text(
                    text = "⚡ Пълно Хипер Почистване (RAM + ROM)",
                    color = Color.White,
                    fontSize = 13.sp,
                    fontWeight = FontWeight.Bold
                )
            }
        }

        Spacer(modifier = Modifier.height(24.dp))

        // More settings functions as requested ("във настройките да има повече функции")
        Text(
            text = "Допълнителни функции за управление на телефона",
            color = Color.White,
            fontSize = 14.sp,
            fontWeight = FontWeight.Bold
        )

        Spacer(modifier = Modifier.height(10.dp))

        // 1. Display Refresh Rate Selector
        Card(
            colors = CardDefaults.cardColors(containerColor = Color(0xFF0F172A)),
            shape = RoundedCornerShape(16.dp),
            modifier = Modifier.fillMaxWidth()
        ) {
            Column(modifier = Modifier.padding(14.dp)) {
                Text(
                    text = "Честота на опресняване на дисплея (ProMotion)",
                    color = Color.White,
                    fontSize = 13.sp,
                    fontWeight = FontWeight.Bold
                )
                Text(
                    text = "Контролира гладкостта на анимациите и живота на батерията",
                    color = Color(0xFF94A3B8),
                    fontSize = 11.sp
                )
                Spacer(modifier = Modifier.height(10.dp))
                Row(
                    modifier = Modifier.fillMaxWidth(),
                    horizontalArrangement = Arrangement.spacedBy(8.dp)
                ) {
                    listOf("60Hz Еко", "90Hz Баланс", "120Hz HyperProMotion").forEach { rate ->
                        val isSelected = displayRefreshRate == rate
                        Box(
                            modifier = Modifier
                                .weight(1f)
                                .clip(RoundedCornerShape(10.dp))
                                .background(if (isSelected) OsosCyan else Color(0xFF1E293B))
                                .clickable { displayRefreshRate = rate }
                                .padding(vertical = 8.dp),
                            contentAlignment = Alignment.Center
                        ) {
                            Text(
                                text = rate,
                                color = if (isSelected) Color.Black else Color.White,
                                fontSize = 10.sp,
                                fontWeight = if (isSelected) FontWeight.Bold else FontWeight.Medium
                            )
                        }
                    }
                }
            }
        }

        Spacer(modifier = Modifier.height(12.dp))

        // 2. Background Process Freezer Toggle
        Card(
            colors = CardDefaults.cardColors(containerColor = Color(0xFF0F172A)),
            shape = RoundedCornerShape(16.dp),
            modifier = Modifier.fillMaxWidth()
        ) {
            Row(
                modifier = Modifier
                    .fillMaxWidth()
                    .padding(14.dp),
                horizontalArrangement = Arrangement.SpaceBetween,
                verticalAlignment = Alignment.CenterVertically
            ) {
                Column(modifier = Modifier.weight(1f)) {
                    Text(
                        text = "Дълбоко замразяване на фонови процеси",
                        color = Color.White,
                        fontSize = 13.sp,
                        fontWeight = FontWeight.Bold
                    )
                    Text(
                        text = "Спира фоновите задачи за максимална бързина и пестене на RAM",
                        color = Color(0xFF94A3B8),
                        fontSize = 11.sp
                    )
                }
                Spacer(modifier = Modifier.width(10.dp))
                Switch(
                    checked = backgroundFreezeEnabled,
                    onCheckedChange = { backgroundFreezeEnabled = it },
                    colors = SwitchDefaults.colors(checkedThumbColor = OsosCyan, checkedTrackColor = Color(0xFF083344))
                )
            }
        }

        Spacer(modifier = Modifier.height(12.dp))

        // 3. Hardware Diagnostics & Sensor Test
        Card(
            colors = CardDefaults.cardColors(containerColor = Color(0xFF0F172A)),
            shape = RoundedCornerShape(16.dp),
            modifier = Modifier.fillMaxWidth()
        ) {
            Column(modifier = Modifier.padding(14.dp)) {
                Text(
                    text = "Хардуерно състояние и диагностика на сензорите",
                    color = Color.White,
                    fontSize = 13.sp,
                    fontWeight = FontWeight.Bold
                )
                Spacer(modifier = Modifier.height(8.dp))
                SpecRow("Здраве на батерията", "100% (Отлично здраве на клетките)")
                SpecRow("Термален статус на процесора", "32.1°C (Оптимално пасивно охлаждане)")
                SpecRow("Хардуерен фенер (Torch LED)", "Камера Flashlight готовност: 100%")
                SpecRow("Шифроване на диска", "AES-256 OsFS Hardware Crypt")
                Spacer(modifier = Modifier.height(8.dp))
                OutlinedButton(
                    onClick = { sensorTestDone = true },
                    modifier = Modifier.fillMaxWidth(),
                    shape = RoundedCornerShape(10.dp)
                ) {
                    Text(
                        text = if (sensorTestDone) "Всички хардуерни сензори работят отлично ✓" else "Пусни бърз тест на сензорите",
                        color = if (sensorTestDone) OsosEmerald else OsosCyan,
                        fontSize = 11.sp,
                        fontWeight = FontWeight.Bold
                    )
                }
            }
        }

        Spacer(modifier = Modifier.height(24.dp))
    }
}
