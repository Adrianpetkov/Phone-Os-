package com.example.ui.apps

import androidx.compose.foundation.background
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
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.items
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.automirrored.filled.ArrowBack
import androidx.compose.material.icons.automirrored.filled.InsertDriveFile
import androidx.compose.material.icons.filled.Close
import androidx.compose.material.icons.filled.CreateNewFolder
import androidx.compose.material.icons.filled.Delete
import androidx.compose.material.icons.filled.Description
import androidx.compose.material.icons.filled.Folder
import androidx.compose.material.icons.filled.Image
import androidx.compose.material.icons.filled.Info
import androidx.compose.material.icons.filled.MoreVert
import androidx.compose.material.icons.filled.NoteAdd
import androidx.compose.material.icons.filled.Refresh
import androidx.compose.material.icons.filled.Save
import androidx.compose.material.icons.filled.SettingsSuggest
import androidx.compose.material3.BasicAlertDialog
import androidx.compose.material3.Button
import androidx.compose.material3.ButtonDefaults
import androidx.compose.material3.Card
import androidx.compose.material3.CardDefaults
import androidx.compose.material3.DropdownMenu
import androidx.compose.material3.DropdownMenuItem
import androidx.compose.material3.ExperimentalMaterial3Api
import androidx.compose.material3.Icon
import androidx.compose.material3.IconButton
import androidx.compose.material3.LinearProgressIndicator
import androidx.compose.material3.OutlinedTextField
import androidx.compose.material3.OutlinedTextFieldDefaults
import androidx.compose.material3.Text
import androidx.compose.material3.TextButton
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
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
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import com.example.model.OsFile
import com.example.ui.theme.OsosCyan
import com.example.ui.theme.OsosEmerald
import java.text.SimpleDateFormat
import java.util.Date
import java.util.Locale

@OptIn(ExperimentalMaterial3Api::class)
@Composable
fun FilesApp(
    currentPath: String,
    files: List<OsFile>,
    viewingFilePath: String?,
    viewingFileContent: String,
    onNavigateToFolder: (String) -> Unit,
    onNavigateUp: () -> Unit,
    onOpenFile: (OsFile) -> Unit,
    onSaveTextFile: (String) -> Unit,
    onCloseViewer: () -> Unit,
    onCreateNewFile: (String, String) -> Unit,
    onCreateNewFolder: (String) -> Unit,
    onDeleteItem: (String) -> Unit,
    onRefresh: () -> Unit,
    onOpenImageInEditor: (String) -> Unit
) {
    var showCreateFileDialog by remember { mutableStateOf(false) }
    var showCreateFolderDialog by remember { mutableStateOf(false) }
    var selectedFileInfo by remember { mutableStateOf<OsFile?>(null) }

    // If currently viewing/editing a text file, display the Editor screen
    if (viewingFilePath != null) {
        TextFileEditorScreen(
            filePath = viewingFilePath,
            initialContent = viewingFileContent,
            onSave = onSaveTextFile,
            onClose = onCloseViewer
        )
        return
    }

    Column(
        modifier = Modifier
            .fillMaxSize()
            .background(Color(0xFF070B12))
            .padding(16.dp)
    ) {
        // App Header & Path Breadcrumbs
        Row(
            modifier = Modifier.fillMaxWidth(),
            horizontalArrangement = Arrangement.SpaceBetween,
            verticalAlignment = Alignment.CenterVertically
        ) {
            Row(verticalAlignment = Alignment.CenterVertically) {
                if (currentPath != "/root" && currentPath != "root") {
                    IconButton(onClick = onNavigateUp) {
                        Icon(
                            imageVector = Icons.AutoMirrored.Filled.ArrowBack,
                            contentDescription = "Нагоре",
                            tint = Color.White
                        )
                    }
                }
                Column {
                    Text(
                        text = "Osos Файлове",
                        color = Color.White,
                        fontSize = 20.sp,
                        fontWeight = FontWeight.Bold
                    )
                    Text(
                        text = currentPath,
                        color = OsosCyan,
                        fontSize = 12.sp,
                        fontFamily = FontFamily.Monospace
                    )
                }
            }

            Row {
                IconButton(onClick = { showCreateFileDialog = true }) {
                    Icon(
                        imageVector = Icons.Default.NoteAdd,
                        contentDescription = "Нов файл",
                        tint = OsosCyan
                    )
                }
                IconButton(onClick = { showCreateFolderDialog = true }) {
                    Icon(
                        imageVector = Icons.Default.CreateNewFolder,
                        contentDescription = "Нова папка",
                        tint = OsosCyan
                    )
                }
                IconButton(onClick = onRefresh) {
                    Icon(
                        imageVector = Icons.Default.Refresh,
                        contentDescription = "Опресни",
                        tint = Color.White
                    )
                }
            }
        }

        Spacer(modifier = Modifier.height(10.dp))

        // Quick Directory Shortcut Tabs
        Row(
            modifier = Modifier.fillMaxWidth(),
            horizontalArrangement = Arrangement.spacedBy(8.dp)
        ) {
            QuickFolderTab("Корен", "/root", currentPath == "/root") { onNavigateToFolder("/root") }
            QuickFolderTab("Документи", "/root/documents", currentPath == "/root/documents") { onNavigateToFolder("/root/documents") }
            QuickFolderTab("Снимки", "/root/pictures", currentPath == "/root/pictures") { onNavigateToFolder("/root/pictures") }
            QuickFolderTab("Камера", "/root/camera", currentPath == "/root/camera") { onNavigateToFolder("/root/camera") }
            QuickFolderTab("Система", "/root/system", currentPath == "/root/system") { onNavigateToFolder("/root/system") }
        }

        Spacer(modifier = Modifier.height(14.dp))

        // Files List
        if (files.isEmpty()) {
            Box(
                modifier = Modifier
                    .fillMaxWidth()
                    .weight(1f),
                contentAlignment = Alignment.Center
            ) {
                Column(horizontalAlignment = Alignment.CenterHorizontally) {
                    Icon(
                        imageVector = Icons.Default.Folder,
                        contentDescription = null,
                        tint = Color(0xFF263238),
                        modifier = Modifier.size(64.dp)
                    )
                    Spacer(modifier = Modifier.height(8.dp))
                    Text(
                        text = "Тази папка е празна",
                        color = Color(0xFF90A4AE),
                        fontSize = 14.sp
                    )
                    Spacer(modifier = Modifier.height(8.dp))
                    Button(
                        onClick = { showCreateFileDialog = true },
                        colors = ButtonDefaults.buttonColors(containerColor = Color(0xFF1E293B))
                    ) {
                        Text("Създай нов файл тук", color = OsosCyan)
                    }
                }
            }
        } else {
            LazyColumn(
                modifier = Modifier
                    .fillMaxWidth()
                    .weight(1f),
                verticalArrangement = Arrangement.spacedBy(8.dp)
            ) {
                items(files) { file ->
                    FileItemRow(
                        file = file,
                        onOpen = {
                            if (file.isDirectory) {
                                onNavigateToFolder(file.path)
                            } else if (file.isImage) {
                                onOpenImageInEditor(file.path)
                            } else {
                                onOpenFile(file)
                            }
                        },
                        onInfo = { selectedFileInfo = file },
                        onDelete = { onDeleteItem(file.path) },
                        onEditImage = { onOpenImageInEditor(file.path) }
                    )
                }
            }
        }

        Spacer(modifier = Modifier.height(12.dp))

        // Storage & NVMe Engine Status Card
        Card(
            colors = CardDefaults.cardColors(containerColor = Color(0xFF0F1726)),
            shape = RoundedCornerShape(16.dp),
            modifier = Modifier.fillMaxWidth()
        ) {
            Column(modifier = Modifier.padding(14.dp)) {
                Row(
                    modifier = Modifier.fillMaxWidth(),
                    horizontalArrangement = Arrangement.SpaceBetween,
                    verticalAlignment = Alignment.CenterVertically
                ) {
                    Text(
                        text = "OsFS Вградена Файлова Система",
                        color = Color.White,
                        fontSize = 12.sp,
                        fontWeight = FontWeight.Bold
                    )
                    Text(
                        text = "Скорост: 7240 MB/s Direct",
                        color = OsosEmerald,
                        fontSize = 11.sp,
                        fontFamily = FontFamily.Monospace,
                        fontWeight = FontWeight.Bold
                    )
                }

                Spacer(modifier = Modifier.height(6.dp))

                LinearProgressIndicator(
                    progress = { 0.08f },
                    modifier = Modifier
                        .fillMaxWidth()
                        .height(4.dp)
                        .clip(RoundedCornerShape(2.dp)),
                    color = OsosCyan,
                    trackColor = Color(0xFF1E293B)
                )

                Spacer(modifier = Modifier.height(6.dp))

                Row(
                    modifier = Modifier.fillMaxWidth(),
                    horizontalArrangement = Arrangement.SpaceBetween
                ) {
                    Text(
                        text = "Използвани: 42.6 MB / 512 GB Flash",
                        color = Color(0xFF94A3B8),
                        fontSize = 11.sp
                    )
                    Text(
                        text = "Свободни: 511.9 GB",
                        color = Color(0xFF94A3B8),
                        fontSize = 11.sp
                    )
                }
            }
        }
    }

    // Create File Dialog
    if (showCreateFileDialog) {
        CreateItemDialog(
            title = "Създай нов файл",
            hint = "например бележка.txt",
            onDismiss = { showCreateFileDialog = false },
            onConfirm = { name ->
                val finalName = if (!name.contains(".")) "$name.txt" else name
                onCreateNewFile(finalName, "Създаден в Osos на ${Date()}")
                showCreateFileDialog = false
            }
        )
    }

    // Create Folder Dialog
    if (showCreateFolderDialog) {
        CreateItemDialog(
            title = "Създай нова папка",
            hint = "например Мои_Документи",
            onDismiss = { showCreateFolderDialog = false },
            onConfirm = { name ->
                onCreateNewFolder(name)
                showCreateFolderDialog = false
            }
        )
    }

    // File Info Dialog
    if (selectedFileInfo != null) {
        FileInfoDialog(
            file = selectedFileInfo!!,
            onDismiss = { selectedFileInfo = null }
        )
    }
}

@Composable
private fun QuickFolderTab(
    label: String,
    path: String,
    isSelected: Boolean,
    onClick: () -> Unit
) {
    Box(
        modifier = Modifier
            .clip(RoundedCornerShape(12.dp))
            .background(if (isSelected) OsosCyan.copy(alpha = 0.25f) else Color(0xFF131B28))
            .clickable { onClick() }
            .padding(horizontal = 10.dp, vertical = 6.dp)
    ) {
        Text(
            text = label,
            color = if (isSelected) OsosCyan else Color(0xFF94A3B8),
            fontSize = 11.sp,
            fontWeight = if (isSelected) FontWeight.Bold else FontWeight.Normal
        )
    }
}

@Composable
private fun FileItemRow(
    file: OsFile,
    onOpen: () -> Unit,
    onInfo: () -> Unit,
    onDelete: () -> Unit,
    onEditImage: () -> Unit
) {
    var menuExpanded by remember { mutableStateOf(false) }

    val icon: ImageVector = when {
        file.isDirectory -> Icons.Default.Folder
        file.isImage -> Icons.Default.Image
        file.extension in listOf("conf", "sys") -> Icons.Default.SettingsSuggest
        else -> Icons.Default.Description
    }

    val iconColor: Color = when {
        file.isDirectory -> OsosCyan
        file.isImage -> Color(0xFFF472B6)
        file.extension in listOf("conf", "sys") -> Color(0xFFFBBF24)
        else -> Color.White
    }

    Card(
        modifier = Modifier
            .fillMaxWidth()
            .clickable { onOpen() },
        colors = CardDefaults.cardColors(containerColor = Color(0xFF0F1726)),
        shape = RoundedCornerShape(14.dp)
    ) {
        Row(
            modifier = Modifier
                .fillMaxWidth()
                .padding(12.dp),
            verticalAlignment = Alignment.CenterVertically,
            horizontalArrangement = Arrangement.SpaceBetween
        ) {
            Row(
                verticalAlignment = Alignment.CenterVertically,
                modifier = Modifier.weight(1f)
            ) {
                Box(
                    modifier = Modifier
                        .size(42.dp)
                        .clip(RoundedCornerShape(10.dp))
                        .background(iconColor.copy(alpha = 0.15f)),
                    contentAlignment = Alignment.Center
                ) {
                    Icon(
                        imageVector = icon,
                        contentDescription = null,
                        tint = iconColor,
                        modifier = Modifier.size(24.dp)
                    )
                }

                Spacer(modifier = Modifier.width(12.dp))

                Column {
                    Text(
                        text = file.name,
                        color = Color.White,
                        fontSize = 14.sp,
                        fontWeight = FontWeight.SemiBold,
                        maxLines = 1
                    )
                    Spacer(modifier = Modifier.height(2.dp))
                    Text(
                        text = if (file.isDirectory) "Папка" else "${file.sizeBytes} B • ${formatDate(file.lastModified)}",
                        color = Color(0xFF64748B),
                        fontSize = 11.sp,
                        fontFamily = FontFamily.Monospace
                    )
                    if (file.contentPreview.isNotEmpty()) {
                        Text(
                            text = file.contentPreview.replace("\n", " "),
                            color = Color(0xFF94A3B8),
                            fontSize = 10.sp,
                            maxLines = 1
                        )
                    }
                }
            }

            Box {
                IconButton(onClick = { menuExpanded = true }) {
                    Icon(
                        imageVector = Icons.Default.MoreVert,
                        contentDescription = "Опции",
                        tint = Color(0xFF94A3B8)
                    )
                }

                DropdownMenu(
                    expanded = menuExpanded,
                    onDismissRequest = { menuExpanded = false },
                    modifier = Modifier.background(Color(0xFF1E293B))
                ) {
                    if (file.isImage) {
                        DropdownMenuItem(
                            text = { Text("Отвори в Редактор", color = OsosCyan) },
                            onClick = {
                                menuExpanded = false
                                onEditImage()
                            }
                        )
                    }
                    DropdownMenuItem(
                        text = { Text("Информация", color = Color.White) },
                        onClick = {
                            menuExpanded = false
                            onInfo()
                        }
                    )
                    DropdownMenuItem(
                        text = { Text("Изтрий", color = Color(0xFFFF6B6B)) },
                        onClick = {
                            menuExpanded = false
                            onDelete()
                        }
                    )
                }
            }
        }
    }
}

@Composable
private fun TextFileEditorScreen(
    filePath: String,
    initialContent: String,
    onSave: (String) -> Unit,
    onClose: () -> Unit
) {
    var content by remember { mutableStateOf(initialContent) }

    Column(
        modifier = Modifier
            .fillMaxSize()
            .background(Color(0xFF070B12))
            .padding(16.dp)
    ) {
        Row(
            modifier = Modifier.fillMaxWidth(),
            horizontalArrangement = Arrangement.SpaceBetween,
            verticalAlignment = Alignment.CenterVertically
        ) {
            Row(verticalAlignment = Alignment.CenterVertically) {
                IconButton(onClick = onClose) {
                    Icon(
                        imageVector = Icons.AutoMirrored.Filled.ArrowBack,
                        contentDescription = "Назад",
                        tint = Color.White
                    )
                }
                Column {
                    Text(
                        text = filePath.substringAfterLast("/"),
                        color = Color.White,
                        fontSize = 16.sp,
                        fontWeight = FontWeight.Bold
                    )
                    Text(
                        text = filePath,
                        color = OsosCyan,
                        fontSize = 11.sp,
                        fontFamily = FontFamily.Monospace
                    )
                }
            }

            Button(
                onClick = { onSave(content) },
                colors = ButtonDefaults.buttonColors(containerColor = OsosCyan)
            ) {
                Icon(
                    imageVector = Icons.Default.Save,
                    contentDescription = null,
                    tint = Color.Black,
                    modifier = Modifier.size(16.dp)
                )
                Spacer(modifier = Modifier.width(6.dp))
                Text("Запази", color = Color.Black, fontWeight = FontWeight.Bold)
            }
        }

        Spacer(modifier = Modifier.height(14.dp))

        OutlinedTextField(
            value = content,
            onValueChange = { content = it },
            modifier = Modifier
                .fillMaxWidth()
                .weight(1f),
            colors = OutlinedTextFieldDefaults.colors(
                focusedContainerColor = Color(0xFF0F172A),
                unfocusedContainerColor = Color(0xFF0F172A),
                focusedTextColor = Color.White,
                unfocusedTextColor = Color.White,
                focusedBorderColor = OsosCyan,
                unfocusedBorderColor = Color(0xFF334155)
            ),
            textStyle = androidx.compose.ui.text.TextStyle(
                fontFamily = FontFamily.Monospace,
                fontSize = 13.sp
            ),
            shape = RoundedCornerShape(14.dp)
        )
    }
}

@OptIn(ExperimentalMaterial3Api::class)
@Composable
private fun CreateItemDialog(
    title: String,
    hint: String,
    onDismiss: () -> Unit,
    onConfirm: (String) -> Unit
) {
    var text by remember { mutableStateOf("") }

    BasicAlertDialog(onDismissRequest = onDismiss) {
        Card(
            colors = CardDefaults.cardColors(containerColor = Color(0xFF131B2A)),
            shape = RoundedCornerShape(20.dp)
        ) {
            Column(
                modifier = Modifier
                    .fillMaxWidth()
                    .padding(20.dp)
            ) {
                Text(
                    text = title,
                    color = Color.White,
                    fontSize = 18.sp,
                    fontWeight = FontWeight.Bold
                )
                Spacer(modifier = Modifier.height(12.dp))
                OutlinedTextField(
                    value = text,
                    onValueChange = { text = it },
                    placeholder = { Text(hint, color = Color(0xFF64748B)) },
                    colors = OutlinedTextFieldDefaults.colors(
                        focusedTextColor = Color.White,
                        unfocusedTextColor = Color.White,
                        focusedBorderColor = OsosCyan
                    ),
                    modifier = Modifier.fillMaxWidth()
                )
                Spacer(modifier = Modifier.height(16.dp))
                Row(
                    modifier = Modifier.fillMaxWidth(),
                    horizontalArrangement = Arrangement.End
                ) {
                    TextButton(onClick = onDismiss) {
                        Text("Отказ", color = Color(0xFF94A3B8))
                    }
                    Button(
                        onClick = { if (text.isNotBlank()) onConfirm(text.trim()) },
                        colors = ButtonDefaults.buttonColors(containerColor = OsosCyan)
                    ) {
                        Text("Създай", color = Color.Black, fontWeight = FontWeight.Bold)
                    }
                }
            }
        }
    }
}

@OptIn(ExperimentalMaterial3Api::class)
@Composable
private fun FileInfoDialog(
    file: OsFile,
    onDismiss: () -> Unit
) {
    BasicAlertDialog(onDismissRequest = onDismiss) {
        Card(
            colors = CardDefaults.cardColors(containerColor = Color(0xFF131B2A)),
            shape = RoundedCornerShape(20.dp)
        ) {
            Column(modifier = Modifier.padding(20.dp)) {
                Text(
                    text = "Свойства на файла",
                    color = Color.White,
                    fontSize = 18.sp,
                    fontWeight = FontWeight.Bold
                )
                Spacer(modifier = Modifier.height(12.dp))
                InfoItemRow("Име", file.name)
                InfoItemRow("Път", file.path)
                InfoItemRow("Размер", "${file.sizeBytes} байта")
                InfoItemRow("Тип", if (file.isDirectory) "Директория (Directory)" else "Файл (${file.extension})")
                InfoItemRow("Права (OsFS)", if (file.isDirectory) "drwxr-xr-x (0755)" else "-rw-r--r-- (0644)")
                InfoItemRow("Модифициран", formatDate(file.lastModified))
                Spacer(modifier = Modifier.height(16.dp))
                Row(
                    modifier = Modifier.fillMaxWidth(),
                    horizontalArrangement = Arrangement.End
                ) {
                    Button(
                        onClick = onDismiss,
                        colors = ButtonDefaults.buttonColors(containerColor = OsosCyan)
                    ) {
                        Text("Добре", color = Color.Black)
                    }
                }
            }
        }
    }
}

@Composable
private fun InfoItemRow(label: String, value: String) {
    Row(
        modifier = Modifier
            .fillMaxWidth()
            .padding(vertical = 4.dp),
        horizontalArrangement = Arrangement.SpaceBetween
    ) {
        Text(text = label, color = Color(0xFF94A3B8), fontSize = 12.sp)
        Text(
            text = value,
            color = Color.White,
            fontSize = 12.sp,
            fontFamily = FontFamily.Monospace,
            maxLines = 1
        )
    }
}

private fun formatDate(millis: Long): String {
    val sdf = SimpleDateFormat("dd.MM.yyyy HH:mm", Locale.getDefault())
    return sdf.format(Date(millis))
}
