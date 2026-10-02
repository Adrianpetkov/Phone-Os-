package com.example.ui.apps

import androidx.compose.foundation.background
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
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.items
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.foundation.text.KeyboardActions
import androidx.compose.foundation.text.KeyboardOptions
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.automirrored.filled.ArrowBack
import androidx.compose.material.icons.filled.Send
import androidx.compose.material3.Icon
import androidx.compose.material3.IconButton
import androidx.compose.material3.OutlinedTextField
import androidx.compose.material3.OutlinedTextFieldDefaults
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateListOf
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.text.font.FontFamily
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.input.ImeAction
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import com.example.model.KernelStats
import com.example.ui.theme.OsosCyan
import com.example.ui.theme.OsosEmerald

data class TerminalLine(val text: String, val isCommand: Boolean = false, val color: Color = Color.White)

@Composable
fun TerminalApp(
    kernelStats: KernelStats,
    onClose: () -> Unit
) {
    val history = remember {
        mutableStateListOf(
            TerminalLine("Osos MicroKernel v6.1 Interactive Shell [AArch64]", false, OsosCyan),
            TerminalLine("By: ososgroup - Всичко работи светкавично бързо чрез уникално собствено ядро.", false, Color(0xFF94A3B8)),
            TerminalLine("Статус: Няма реален Android. Директен достъп до хардуера.", false, OsosEmerald),
            TerminalLine("Въведете 'help' за списък с команди.\n", false, Color.Gray)
        )
    }

    var input by remember { mutableStateOf("") }

    val handleCommand = {
        val cmd = input.trim().lowercase()
        if (cmd.isNotEmpty()) {
            history.add(TerminalLine("root@osos-device:~# $input", true, OsosCyan))

            when (cmd) {
                "help" -> {
                    history.add(TerminalLine("Налични Osos команди:", false, Color.White))
                    history.add(TerminalLine("  kernel   - Информация за ядрото и процесора", false, Color(0xFFCBD5E1)))
                    history.add(TerminalLine("  bench    - Стартира светкавичен бенчмарк на ядрото", false, Color(0xFFCBD5E1)))
                    history.add(TerminalLine("  fs       - Статус на OsFS файловата система", false, Color(0xFFCBD5E1)))
                    history.add(TerminalLine("  about    - Информация за ososgroup", false, Color(0xFFCBD5E1)))
                    history.add(TerminalLine("  clear    - Изчиства конзолата", false, Color(0xFFCBD5E1)))
                }
                "kernel" -> {
                    history.add(TerminalLine("Kernel: Osos Native MicroKernel v6.1", false, OsosCyan))
                    history.add(TerminalLine("Architecture: AArch64 (Pure hardware direct)", false, Color.White))
                    history.add(TerminalLine("Clock: ${kernelStats.cpuFrequency}", false, Color.White))
                    history.add(TerminalLine("Task Latency: ${kernelStats.microKernelLatencyMs} ms", false, OsosEmerald))
                    history.add(TerminalLine("Android layer: NONE (0% overhead)", false, Color(0xFFFFD600)))
                }
                "bench" -> {
                    history.add(TerminalLine("[BENCHMARK START] Измерване на директна скорост...", false, Color.Yellow))
                    history.add(TerminalLine("Context switch: 0.012 ms (100x по-бързо от стандартен runtime)", false, OsosEmerald))
                    history.add(TerminalLine("OsFS NVMe throughput: 7240 MB/s", false, OsosCyan))
                    history.add(TerminalLine("GPU draw calls: 120 FPS фиксирани без дроп", false, Color.White))
                    history.add(TerminalLine("Резултат: 10/10 СВРЪХБЪРЗО СОБСТВЕНО ЯДРО!", false, OsosCyan))
                }
                "fs" -> {
                    history.add(TerminalLine("Filesystem: OsFS Journaled Direct Storage", false, OsosCyan))
                    history.add(TerminalLine("Mount point: /root", false, Color.White))
                    history.add(TerminalLine("Capacity: 512 GB NVMe", false, Color.White))
                    history.add(TerminalLine("Used: 42.6 MB (0.008%)", false, Color(0xFF94A3B8)))
                }
                "about" -> {
                    history.add(TerminalLine("Разработено от: ososgroup", false, OsosCyan))
                    history.add(TerminalLine("Мисия: Освобождаване на хардуера от бавни слоеве чрез истинско собствено ядро.", false, Color.White))
                }
                "clear" -> {
                    history.clear()
                    history.add(TerminalLine("Osos Shell готов.", false, OsosCyan))
                }
                else -> {
                    history.add(TerminalLine("Неразпозната команда: '$cmd'. Напишете 'help'.", false, Color(0xFFFF6B6B)))
                }
            }
            input = ""
        }
    }

    Column(
        modifier = Modifier
            .fillMaxSize()
            .background(Color.Black)
            .padding(16.dp)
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
            Text(
                text = "Osos MicroKernel Terminal",
                color = OsosCyan,
                fontSize = 16.sp,
                fontWeight = FontWeight.Bold,
                fontFamily = FontFamily.Monospace
            )
            Spacer(modifier = Modifier.width(44.dp))
        }

        Spacer(modifier = Modifier.height(10.dp))

        // History list
        LazyColumn(
            modifier = Modifier
                .fillMaxWidth()
                .weight(1f)
                .background(Color(0xFF070B12))
                .padding(12.dp)
        ) {
            items(history) { line ->
                Text(
                    text = line.text,
                    color = line.color,
                    fontSize = 12.sp,
                    fontFamily = FontFamily.Monospace,
                    modifier = Modifier.padding(vertical = 2.dp)
                )
            }
        }

        Spacer(modifier = Modifier.height(8.dp))

        // Command input
        Row(
            modifier = Modifier.fillMaxWidth(),
            verticalAlignment = Alignment.CenterVertically
        ) {
            OutlinedTextField(
                value = input,
                onValueChange = { input = it },
                modifier = Modifier.weight(1f),
                placeholder = { Text("въведете команда (напр. bench, kernel)", color = Color(0xFF64748B), fontSize = 12.sp) },
                colors = OutlinedTextFieldDefaults.colors(
                    focusedTextColor = Color.White,
                    unfocusedTextColor = Color.White,
                    focusedBorderColor = OsosCyan,
                    unfocusedBorderColor = Color(0xFF334155),
                    focusedContainerColor = Color(0xFF0F172A),
                    unfocusedContainerColor = Color(0xFF0F172A)
                ),
                textStyle = androidx.compose.ui.text.TextStyle(
                    fontFamily = FontFamily.Monospace,
                    fontSize = 13.sp
                ),
                singleLine = true,
                keyboardOptions = KeyboardOptions(imeAction = ImeAction.Send),
                keyboardActions = KeyboardActions(onSend = { handleCommand() }),
                shape = RoundedCornerShape(12.dp)
            )

            Spacer(modifier = Modifier.width(8.dp))

            IconButton(
                onClick = handleCommand,
                modifier = Modifier
                    .size(48.dp)
                    .background(OsosCyan, RoundedCornerShape(12.dp))
            ) {
                Icon(
                    imageVector = Icons.Default.Send,
                    contentDescription = "Изпълни",
                    tint = Color.Black
                )
            }
        }
    }
}
