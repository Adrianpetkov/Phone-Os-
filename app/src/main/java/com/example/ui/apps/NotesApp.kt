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
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.automirrored.filled.ArrowBack
import androidx.compose.material.icons.filled.Add
import androidx.compose.material.icons.filled.Delete
import androidx.compose.material.icons.filled.NoteAlt
import androidx.compose.material.icons.filled.Save
import androidx.compose.material3.Button
import androidx.compose.material3.ButtonDefaults
import androidx.compose.material3.Card
import androidx.compose.material3.CardDefaults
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
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.text.font.FontFamily
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import com.example.fs.OsosFileSystemManager
import com.example.model.OsFile
import com.example.ui.theme.OsosCyan
import java.text.SimpleDateFormat
import java.util.Date
import java.util.Locale

@Composable
fun NotesApp(
    fsManager: OsosFileSystemManager,
    onShowNotification: (String) -> Unit = {},
    onClose: () -> Unit
) {
    var notes by remember { mutableStateOf<List<OsFile>>(emptyList()) }
    var selectedNote by remember { mutableStateOf<OsFile?>(null) }
    var currentContent by remember { mutableStateOf("") }
    var isCreatingNew by remember { mutableStateOf(false) }
    var newTitle by remember { mutableStateOf("") }

    val reloadNotes = {
        val allDocs = fsManager.listFiles("/root/documents")
        notes = allDocs.filter { it.extension in listOf("txt", "md") }
    }

    LaunchedEffect(Unit) {
        reloadNotes()
    }

    Column(
        modifier = Modifier
            .fillMaxSize()
            .background(Color(0xFF070B12))
            .padding(16.dp)
    ) {
        // Top Header
        Row(
            modifier = Modifier.fillMaxWidth(),
            horizontalArrangement = Arrangement.SpaceBetween,
            verticalAlignment = Alignment.CenterVertically
        ) {
            Row(verticalAlignment = Alignment.CenterVertically) {
                IconButton(onClick = {
                    if (selectedNote != null || isCreatingNew) {
                        selectedNote = null
                        isCreatingNew = false
                    } else {
                        onClose()
                    }
                }) {
                    Icon(
                        imageVector = Icons.AutoMirrored.Filled.ArrowBack,
                        contentDescription = "Назад",
                        tint = Color.White
                    )
                }
                Text(
                    text = if (selectedNote != null) selectedNote!!.name else if (isCreatingNew) "Нова бележка" else "Osos Бележник",
                    color = Color.White,
                    fontSize = 18.sp,
                    fontWeight = FontWeight.Bold
                )
            }

            if (selectedNote == null && !isCreatingNew) {
                IconButton(onClick = {
                    isCreatingNew = true
                    newTitle = "Бележка_${SimpleDateFormat("ddMM_HHmm", Locale.getDefault()).format(Date())}"
                    currentContent = ""
                }) {
                    Icon(
                        imageVector = Icons.Default.Add,
                        contentDescription = "Нова",
                        tint = OsosCyan
                    )
                }
            } else {
                Button(
                    onClick = {
                        if (isCreatingNew) {
                            val fileName = if (!newTitle.endsWith(".txt")) "$newTitle.txt" else newTitle
                            fsManager.createNewFile("/root/documents", fileName, currentContent)
                            isCreatingNew = false
                            reloadNotes()
                            onShowNotification("Бележката '$fileName' е запаметена!")
                        } else if (selectedNote != null) {
                            fsManager.saveFileText(selectedNote!!.path, currentContent)
                            reloadNotes()
                            onShowNotification("Бележката е запаметена в OsFS!")
                        }
                    },
                    colors = ButtonDefaults.buttonColors(containerColor = OsosCyan)
                ) {
                    Icon(
                        imageVector = Icons.Default.Save,
                        contentDescription = null,
                        tint = Color.Black,
                        modifier = Modifier.size(16.dp)
                    )
                    Spacer(modifier = Modifier.width(4.dp))
                    Text("Запази", color = Color.Black, fontWeight = FontWeight.Bold)
                }
            }
        }

        Spacer(modifier = Modifier.height(12.dp))

        if (selectedNote == null && !isCreatingNew) {
            // Notes List
            if (notes.isEmpty()) {
                Box(
                    modifier = Modifier
                        .fillMaxWidth()
                        .weight(1f),
                    contentAlignment = Alignment.Center
                ) {
                    Text("Няма запазени бележки в /root/documents", color = Color.Gray)
                }
            } else {
                LazyColumn(
                    modifier = Modifier.fillMaxWidth().weight(1f),
                    verticalArrangement = Arrangement.spacedBy(10.dp)
                ) {
                    items(notes) { note ->
                        Card(
                            colors = CardDefaults.cardColors(containerColor = Color(0xFF0F1726)),
                            shape = RoundedCornerShape(14.dp),
                            modifier = Modifier
                                .fillMaxWidth()
                                .clickable {
                                    selectedNote = note
                                    currentContent = fsManager.readFileText(note.path)
                                }
                        ) {
                            Row(
                                modifier = Modifier
                                    .fillMaxWidth()
                                    .padding(14.dp),
                                horizontalArrangement = Arrangement.SpaceBetween,
                                verticalAlignment = Alignment.CenterVertically
                            ) {
                                Row(verticalAlignment = Alignment.CenterVertically) {
                                    Icon(
                                        imageVector = Icons.Default.NoteAlt,
                                        contentDescription = null,
                                        tint = Color(0xFFFBBF24),
                                        modifier = Modifier.size(24.dp)
                                    )
                                    Spacer(modifier = Modifier.width(12.dp))
                                    Column {
                                        Text(note.name, color = Color.White, fontWeight = FontWeight.Bold, fontSize = 14.sp)
                                        Text(note.contentPreview.take(60), color = Color(0xFF94A3B8), fontSize = 11.sp, maxLines = 1)
                                    }
                                }

                                IconButton(onClick = {
                                    fsManager.deleteItem(note.path)
                                    reloadNotes()
                                }) {
                                    Icon(imageVector = Icons.Default.Delete, contentDescription = "Изтрий", tint = Color(0xFFFF6B6B))
                                }
                            }
                        }
                    }
                }
            }
        } else {
            // Editor
            if (isCreatingNew) {
                OutlinedTextField(
                    value = newTitle,
                    onValueChange = { newTitle = it },
                    label = { Text("Заглавие", color = Color(0xFF94A3B8)) },
                    colors = OutlinedTextFieldDefaults.colors(
                        focusedTextColor = Color.White,
                        unfocusedTextColor = Color.White,
                        focusedBorderColor = OsosCyan
                    ),
                    modifier = Modifier.fillMaxWidth()
                )
                Spacer(modifier = Modifier.height(10.dp))
            }

            OutlinedTextField(
                value = currentContent,
                onValueChange = { currentContent = it },
                modifier = Modifier
                    .fillMaxWidth()
                    .weight(1f),
                colors = OutlinedTextFieldDefaults.colors(
                    focusedTextColor = Color.White,
                    unfocusedTextColor = Color.White,
                    focusedBorderColor = OsosCyan,
                    focusedContainerColor = Color(0xFF0F172A),
                    unfocusedContainerColor = Color(0xFF0F172A)
                ),
                shape = RoundedCornerShape(14.dp)
            )
        }
    }
}
