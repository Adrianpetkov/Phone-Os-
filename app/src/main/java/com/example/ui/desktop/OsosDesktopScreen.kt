package com.example.ui.desktop

import androidx.compose.foundation.Image
import androidx.compose.foundation.background
import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.PaddingValues
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.lazy.grid.GridCells
import androidx.compose.foundation.lazy.grid.LazyVerticalGrid
import androidx.compose.foundation.lazy.grid.items
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.Bolt
import androidx.compose.material.icons.filled.CameraAlt
import androidx.compose.material.icons.filled.Collections
import androidx.compose.material.icons.filled.Edit
import androidx.compose.material.icons.filled.Folder
import androidx.compose.material.icons.filled.NoteAlt
import androidx.compose.material.icons.filled.Settings
import androidx.compose.material.icons.filled.Terminal
import androidx.compose.material.icons.filled.VideoCall
import androidx.compose.material3.Card
import androidx.compose.material3.CardDefaults
import androidx.compose.material3.Icon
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
import androidx.compose.ui.graphics.Brush
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.vector.ImageVector
import androidx.compose.ui.layout.ContentScale
import androidx.compose.ui.res.painterResource
import androidx.compose.ui.text.font.FontFamily
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import com.example.R
import com.example.model.KernelStats
import com.example.model.OsAppId
import com.example.ui.theme.OsosCyan
import com.example.ui.theme.OsosEmerald
import kotlinx.coroutines.delay
import java.text.SimpleDateFormat
import java.util.Date
import java.util.Locale

data class AppGridItem(
    val appId: OsAppId,
    val icon: ImageVector,
    val iconBackground: Color,
    val iconColor: Color,
    val isDockApp: Boolean = false
)

@Composable
fun OsosDesktopScreen(
    kernelStats: KernelStats,
    onOpenApp: (OsAppId) -> Unit,
    onOpenQuickSettings: () -> Unit
) {
    var currentTime by remember { mutableStateOf("") }
    var currentDate by remember { mutableStateOf("") }

    LaunchedEffect(Unit) {
        while (true) {
            val timeSdf = SimpleDateFormat("HH:mm", Locale.getDefault())
            val dateSdf = SimpleDateFormat("EEEE, d MMMM", Locale("bg"))
            currentTime = timeSdf.format(Date())
            currentDate = dateSdf.format(Date())
            delay(1000)
        }
    }

    val allApps = remember {
        listOf(
            AppGridItem(OsAppId.FILES, Icons.Default.Folder, Color(0xFF1E3A8A), OsosCyan, true),
            AppGridItem(OsAppId.CAMERA, Icons.Default.CameraAlt, Color(0xFF065F46), OsosEmerald, true),
            AppGridItem(OsAppId.IMAGE_EDITOR, Icons.Default.Edit, Color(0xFF701A75), Color(0xFFF472B6)),
            AppGridItem(OsAppId.VIDEO_CALL, Icons.Default.VideoCall, Color(0xFF831843), Color(0xFFFB7185), true),
            AppGridItem(OsAppId.SETTINGS, Icons.Default.Settings, Color(0xFF334155), Color.White, true),
            AppGridItem(OsAppId.TERMINAL, Icons.Default.Terminal, Color(0xFF0F172A), OsosCyan),
            AppGridItem(OsAppId.NOTES, Icons.Default.NoteAlt, Color(0xFF78350F), Color(0xFFFBBF24)),
            AppGridItem(OsAppId.GALLERY, Icons.Default.Collections, Color(0xFF312E81), Color(0xFF818CF8))
        )
    }

    Box(modifier = Modifier.fillMaxSize()) {
        // Wallpaper background
        Image(
            painter = painterResource(id = R.drawable.osos_wallpaper),
            contentDescription = "Osos Wallpaper",
            modifier = Modifier.fillMaxSize(),
            contentScale = ContentScale.Crop
        )

        // Subtle dark cyber overlay
        Box(
            modifier = Modifier
                .fillMaxSize()
                .background(
                    Brush.verticalGradient(
                        colors = listOf(
                            Color.Black.copy(alpha = 0.5f),
                            Color.Black.copy(alpha = 0.25f),
                            Color.Black.copy(alpha = 0.8f)
                        )
                    )
                )
        )

        Column(
            modifier = Modifier
                .fillMaxSize()
                .padding(horizontal = 20.dp, vertical = 8.dp),
            verticalArrangement = Arrangement.SpaceBetween
        ) {
            // Top Section: Time, Date & Kernel Telemetry Widget
            Column(modifier = Modifier.fillMaxWidth()) {
                Spacer(modifier = Modifier.height(14.dp))

                // Clock
                Text(
                    text = currentTime,
                    color = Color.White,
                    fontSize = 62.sp,
                    fontWeight = FontWeight.Bold,
                    fontFamily = FontFamily.SansSerif,
                    letterSpacing = (-1.5).sp
                )

                Text(
                    text = currentDate.replaceFirstChar { it.uppercase() },
                    color = Color(0xFFE2E8F0),
                    fontSize = 17.sp,
                    fontWeight = FontWeight.Normal
                )

                Spacer(modifier = Modifier.height(16.dp))

                // Kernel Live Status Widget
                Card(
                    modifier = Modifier
                        .fillMaxWidth()
                        .clip(RoundedCornerShape(20.dp))
                        .clickable { onOpenQuickSettings() },
                    colors = CardDefaults.cardColors(containerColor = Color(0xFF09111D).copy(alpha = 0.85f)),
                    shape = RoundedCornerShape(20.dp)
                ) {
                    Row(
                        modifier = Modifier
                            .fillMaxWidth()
                            .padding(horizontal = 16.dp, vertical = 12.dp),
                        horizontalArrangement = Arrangement.SpaceBetween,
                        verticalAlignment = Alignment.CenterVertically
                    ) {
                        Column {
                            Row(verticalAlignment = Alignment.CenterVertically) {
                                Text(
                                    text = "Osos MicroKernel v6.1",
                                    color = Color.White,
                                    fontSize = 13.sp,
                                    fontWeight = FontWeight.Bold
                                )
                                Spacer(modifier = Modifier.width(6.dp))
                                Text(
                                    text = "By: ososgroup",
                                    color = OsosCyan,
                                    fontSize = 11.sp,
                                    fontWeight = FontWeight.SemiBold
                                )
                            }
                            Spacer(modifier = Modifier.height(2.dp))
                            Text(
                                text = "Няма реален Android • 100% Собствена архитектура",
                                color = Color(0xFF94A3B8),
                                fontSize = 11.sp
                            )
                        }

                        Box(
                            modifier = Modifier
                                .clip(RoundedCornerShape(10.dp))
                                .background(OsosCyan.copy(alpha = 0.18f))
                                .padding(horizontal = 8.dp, vertical = 4.dp)
                        ) {
                            Row(verticalAlignment = Alignment.CenterVertically) {
                                Icon(
                                    imageVector = Icons.Default.Bolt,
                                    contentDescription = null,
                                    tint = OsosCyan,
                                    modifier = Modifier.size(14.dp)
                                )
                                Text(
                                    text = kernelStats.cpuFrequency,
                                    color = OsosCyan,
                                    fontSize = 11.sp,
                                    fontWeight = FontWeight.Bold,
                                    fontFamily = FontFamily.Monospace
                                )
                            }
                        }
                    }
                }
            }

            // Middle Section: Apps Grid
            LazyVerticalGrid(
                columns = GridCells.Fixed(4),
                modifier = Modifier
                    .fillMaxWidth()
                    .weight(1f)
                    .padding(vertical = 16.dp),
                contentPadding = PaddingValues(4.dp),
                horizontalArrangement = Arrangement.spacedBy(12.dp),
                verticalArrangement = Arrangement.spacedBy(20.dp)
            ) {
                items(allApps) { item ->
                    AppIconCell(item = item, onClick = { onOpenApp(item.appId) })
                }
            }

            // Bottom Dock Section (Glassmorphic Tray)
            Box(
                modifier = Modifier
                    .fillMaxWidth()
                    .clip(RoundedCornerShape(32.dp))
                    .background(Color(0xFF0F172A).copy(alpha = 0.85f))
                    .padding(horizontal = 14.dp, vertical = 10.dp)
            ) {
                Row(
                    modifier = Modifier.fillMaxWidth(),
                    horizontalArrangement = Arrangement.SpaceAround,
                    verticalAlignment = Alignment.CenterVertically
                ) {
                    val dockApps = allApps.filter { it.isDockApp }
                    for (dockItem in dockApps) {
                        DockIconCell(item = dockItem, onClick = { onOpenApp(dockItem.appId) })
                    }
                }
            }
        }
    }
}

@Composable
private fun AppIconCell(
    item: AppGridItem,
    onClick: () -> Unit
) {
    Column(
        horizontalAlignment = Alignment.CenterHorizontally,
        modifier = Modifier.clickable { onClick() }
    ) {
        Box(
            modifier = Modifier
                .size(60.dp)
                .clip(RoundedCornerShape(18.dp))
                .background(item.iconBackground),
            contentAlignment = Alignment.Center
        ) {
            Icon(
                imageVector = item.icon,
                contentDescription = item.appId.title,
                tint = item.iconColor,
                modifier = Modifier.size(30.dp)
            )
        }
        Spacer(modifier = Modifier.height(6.dp))
        Text(
            text = item.appId.title,
            color = Color.White,
            fontSize = 12.sp,
            fontWeight = FontWeight.Medium,
            maxLines = 1
        )
    }
}

@Composable
private fun DockIconCell(
    item: AppGridItem,
    onClick: () -> Unit
) {
    Column(
        horizontalAlignment = Alignment.CenterHorizontally,
        modifier = Modifier.clickable { onClick() }
    ) {
        Box(
            modifier = Modifier
                .size(56.dp)
                .clip(CircleShape)
                .background(item.iconBackground),
            contentAlignment = Alignment.Center
        ) {
            Icon(
                imageVector = item.icon,
                contentDescription = item.appId.title,
                tint = item.iconColor,
                modifier = Modifier.size(28.dp)
            )
        }
    }
}
