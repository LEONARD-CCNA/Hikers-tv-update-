package com.hikers.tvlauncher.ui

import androidx.compose.foundation.BorderStroke
import androidx.compose.foundation.background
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
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.LazyRow
import androidx.compose.foundation.lazy.items
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.runtime.Composable
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import androidx.tv.material3.Border
import androidx.tv.material3.Button
import androidx.tv.material3.ClickableSurfaceDefaults
import androidx.tv.material3.Surface
import androidx.tv.material3.Text
import com.hikers.tvlauncher.data.AppEntry
import com.hikers.tvlauncher.data.TileSizePreset
import com.hikers.tvlauncher.data.WallpaperPreset

@Composable
fun SettingsScreen(
    currentWallpaper: WallpaperPreset,
    currentTileSize: TileSizePreset,
    hiddenApps: List<AppEntry>,
    onShowApp: (AppEntry) -> Unit,
    onSelectWallpaper: (WallpaperPreset) -> Unit,
    onSelectTileSize: (TileSizePreset) -> Unit,
    onOpenUsageAccess: () -> Unit,
    onOpenSystemSettings: () -> Unit,
    onBack: () -> Unit
) {
    LazyColumn(
        modifier = Modifier
            .fillMaxSize()
            .background(Color(currentWallpaper.colorHex)),
        contentPadding = PaddingValues(horizontal = 36.dp, vertical = 28.dp),
        verticalArrangement = Arrangement.spacedBy(24.dp)
    ) {
        item {
            Row(
                modifier = Modifier.fillMaxWidth(),
                horizontalArrangement = Arrangement.SpaceBetween,
                verticalAlignment = Alignment.CenterVertically
            ) {
                Text(
                    text = "Launcher Settings",
                    color = Color(0xFFF8FAFC),
                    fontSize = 26.sp,
                    fontWeight = FontWeight.SemiBold
                )
                Button(onClick = onBack) {
                    Text("Back to Home")
                }
            }
        }

        item {
            Text(
                text = "Wallpaper Colour",
                color = Color(0xFFE2E8F0),
                fontSize = 18.sp,
                fontWeight = FontWeight.Medium
            )
            Spacer(modifier = Modifier.height(10.dp))
            LazyRow(horizontalArrangement = Arrangement.spacedBy(14.dp)) {
                items(WallpaperPreset.entries) { preset ->
                    val selected = preset == currentWallpaper
                    Surface(
                        onClick = { onSelectWallpaper(preset) },
                        shape = ClickableSurfaceDefaults.shape(RoundedCornerShape(12.dp)),
                        colors = ClickableSurfaceDefaults.colors(
                            containerColor = Color(0xFF1E293B),
                            focusedContainerColor = Color(0xFF283548)
                        ),
                        border = ClickableSurfaceDefaults.border(
                            border = if (selected) {
                                Border(
                                    border = BorderStroke(2.dp, Color(0xFF94A3B8)),
                                    shape = RoundedCornerShape(12.dp)
                                )
                            } else {
                                Border.None
                            },
                            focusedBorder = Border(
                                border = BorderStroke(3.dp, Color(0xFF38BDF8)),
                                shape = RoundedCornerShape(12.dp)
                            )
                        )
                    ) {
                        Row(
                            modifier = Modifier.padding(horizontal = 14.dp, vertical = 12.dp),
                            verticalAlignment = Alignment.CenterVertically,
                            horizontalArrangement = Arrangement.spacedBy(10.dp)
                        ) {
                            Box(
                                modifier = Modifier
                                    .size(24.dp)
                                    .background(Color(preset.colorHex), RoundedCornerShape(6.dp))
                            )
                            Text(
                                text = preset.label,
                                color = Color(0xFFF8FAFC),
                                fontSize = 14.sp
                            )
                        }
                    }
                }
            }
        }

        item {
            Text(
                text = "Tile Size",
                color = Color(0xFFE2E8F0),
                fontSize = 18.sp,
                fontWeight = FontWeight.Medium
            )
            Spacer(modifier = Modifier.height(10.dp))
            Row(horizontalArrangement = Arrangement.spacedBy(14.dp)) {
                TileSizePreset.entries.forEach { preset ->
                    val selected = preset == currentTileSize
                    Button(onClick = { onSelectTileSize(preset) }) {
                        Text(if (selected) "${preset.label} (Active)" else preset.label)
                    }
                }
            }
        }

        if (hiddenApps.isNotEmpty()) {
            item {
                Text(
                    text = "Hidden Apps",
                    color = Color(0xFFE2E8F0),
                    fontSize = 18.sp,
                    fontWeight = FontWeight.Medium
                )
                Spacer(modifier = Modifier.height(10.dp))
                LazyRow(horizontalArrangement = Arrangement.spacedBy(14.dp)) {
                    items(hiddenApps, key = { it.packageName }) { app ->
                        Button(onClick = { onShowApp(app) }) {
                            Text("Show ${app.label}")
                        }
                    }
                }
            }
        }

        item {
            Text(
                text = "System & Permissions",
                color = Color(0xFFE2E8F0),
                fontSize = 18.sp,
                fontWeight = FontWeight.Medium
            )
            Spacer(modifier = Modifier.height(10.dp))
            Row(horizontalArrangement = Arrangement.spacedBy(14.dp)) {
                Button(onClick = onOpenUsageAccess) {
                    Text("Usage Access (Recent Sort)")
                }
                Button(onClick = onOpenSystemSettings) {
                    Text("TV System Settings")
                }
            }
        }
    }
}
