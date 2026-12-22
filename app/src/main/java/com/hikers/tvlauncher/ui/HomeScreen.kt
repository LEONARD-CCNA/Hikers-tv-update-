package com.hikers.tvlauncher.ui

import androidx.activity.compose.BackHandler
import androidx.compose.foundation.BorderStroke
import androidx.compose.foundation.Image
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
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.LazyRow
import androidx.compose.foundation.lazy.items
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.runtime.Composable
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.produceState
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.focus.FocusRequester
import androidx.compose.ui.focus.focusRequester
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.ImageBitmap
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import androidx.tv.material3.Border
import androidx.tv.material3.Button
import androidx.tv.material3.ClickableSurfaceDefaults
import androidx.tv.material3.Surface
import androidx.tv.material3.Text
import com.hikers.tvlauncher.data.AppEntry
import com.hikers.tvlauncher.data.AppRepository
import com.hikers.tvlauncher.data.HomeLayout
import com.hikers.tvlauncher.data.TileSizePreset
import com.hikers.tvlauncher.data.WallpaperPreset
import kotlinx.coroutines.delay
import java.text.SimpleDateFormat
import java.util.Date
import java.util.Locale

@Composable
fun HomeScreen(
    apps: List<AppEntry>,
    homePress: Int,
    pinnedPackages: List<String>,
    wallpaper: WallpaperPreset,
    tileSize: TileSizePreset,
    hasUsagePermission: Boolean,
    repository: AppRepository,
    onLaunchApp: (AppEntry) -> Unit,
    onTogglePin: (AppEntry) -> Unit,
    onMovePin: (AppEntry, Int) -> Unit,
    onHideApp: (AppEntry) -> Unit,
    onOpenAppInfo: (AppEntry) -> Unit,
    onUninstallApp: (AppEntry) -> Unit,
    onOpenUsageAccess: () -> Unit,
    onOpenSettings: () -> Unit
) {
    var selectedApp by remember { mutableStateOf<AppEntry?>(null) }
    LaunchedEffect(homePress) { selectedApp = null }
    val pinnedApps = remember(apps, pinnedPackages) {
        val byPkg = apps.associateBy { it.packageName }
        pinnedPackages.mapNotNull { byPkg[it] }
    }

    Box(
        modifier = Modifier
            .fillMaxSize()
            .background(Color(wallpaper.colorHex))
    ) {
        LazyColumn(
            modifier = Modifier.fillMaxSize(),
            contentPadding = PaddingValues(horizontal = 36.dp, vertical = 24.dp),
            verticalArrangement = Arrangement.spacedBy(22.dp)
        ) {
            item {
                TopHeader(
                    hasUsagePermission = hasUsagePermission,
                    onOpenUsageAccess = onOpenUsageAccess,
                    onOpenSettings = onOpenSettings
                )
            }

            item {
                SectionTitle("Pinned Shortcuts")
                Spacer(modifier = Modifier.height(10.dp))
                if (pinnedApps.isEmpty()) {
                    Text(
                        text = "Long-press OK on any app below to pin a shortcut here.",
                        color = Color(0xFF94A3B8),
                        fontSize = 14.sp
                    )
                } else {
                    LazyRow(
                        horizontalArrangement = Arrangement.spacedBy(16.dp),
                        contentPadding = PaddingValues(vertical = 4.dp)
                    ) {
                        items(pinnedApps, key = { "pin_${it.packageName}" }) { app ->
                            AppTile(
                                app = app,
                                tileSize = tileSize,
                                repository = repository,
                                onClick = { onLaunchApp(app) },
                                onLongClick = { selectedApp = app }
                            )
                        }
                    }
                }
            }

            item {
                SectionTitle(
                    if (hasUsagePermission) "Apps (Recently Used)" else "Apps"
                )
                Spacer(modifier = Modifier.height(10.dp))
                LazyRow(
                    horizontalArrangement = Arrangement.spacedBy(16.dp),
                    contentPadding = PaddingValues(vertical = 4.dp)
                ) {
                    items(apps, key = { "all_${it.packageName}" }) { app ->
                        AppTile(
                            app = app,
                            tileSize = tileSize,
                            repository = repository,
                            onClick = { onLaunchApp(app) },
                            onLongClick = { selectedApp = app }
                        )
                    }
                }
            }
        }

        BackHandler(enabled = selectedApp != null) { selectedApp = null }

        selectedApp?.let { app ->
            val place = pinnedApps.indexOfFirst { it.packageName == app.packageName }
            AppActionOverlay(
                app = app,
                isPinned = pinnedPackages.contains(app.packageName),
                canMoveLeft = place > 0,
                canMoveRight = place >= 0 && place < pinnedApps.lastIndex,
                onMove = { by -> onMovePin(app, by) },
                onHide = {
                    selectedApp = null
                    onHideApp(app)
                },
                onDismiss = { selectedApp = null },
                onLaunch = {
                    selectedApp = null
                    onLaunchApp(app)
                },
                onTogglePin = {
                    selectedApp = null
                    onTogglePin(app)
                },
                onAppInfo = {
                    selectedApp = null
                    onOpenAppInfo(app)
                },
                onUninstall = {
                    selectedApp = null
                    onUninstallApp(app)
                }
            )
        }
    }
}

@Composable
private fun TopHeader(
    hasUsagePermission: Boolean,
    onOpenUsageAccess: () -> Unit,
    onOpenSettings: () -> Unit
) {
    var nowMs by remember { mutableStateOf(System.currentTimeMillis()) }
    LaunchedEffect(Unit) {
        while (true) {
            nowMs = System.currentTimeMillis()
            delay(HomeLayout.untilNextMinute(nowMs))
        }
    }

    val timeFormat = remember { SimpleDateFormat("HH:mm", Locale.getDefault()) }
    val dateFormat = remember { SimpleDateFormat("EEE, d MMM yyyy", Locale.getDefault()) }
    val dateObj = remember(nowMs) { Date(nowMs) }

    Row(
        modifier = Modifier.fillMaxWidth(),
        verticalAlignment = Alignment.CenterVertically,
        horizontalArrangement = Arrangement.SpaceBetween
    ) {
        Column {
            Text(
                text = timeFormat.format(dateObj),
                color = Color(0xFFF8FAFC),
                fontSize = 36.sp,
                fontWeight = FontWeight.SemiBold
            )
            Text(
                text = dateFormat.format(dateObj),
                color = Color(0xFF94A3B8),
                fontSize = 15.sp
            )
        }

        Row(
            horizontalArrangement = Arrangement.spacedBy(12.dp),
            verticalAlignment = Alignment.CenterVertically
        ) {
            if (!hasUsagePermission) {
                Button(onClick = onOpenUsageAccess) {
                    Text(text = "Enable Recent Sort", fontSize = 14.sp)
                }
            }
            Button(onClick = onOpenSettings) {
                Text(text = "Settings", fontSize = 14.sp)
            }
        }
    }
}

@Composable
private fun SectionTitle(title: String) {
    Text(
        text = title,
        color = Color(0xFFE2E8F0),
        fontSize = 18.sp,
        fontWeight = FontWeight.Medium
    )
}

@Composable
private fun AppTile(
    app: AppEntry,
    tileSize: TileSizePreset,
    repository: AppRepository,
    onClick: () -> Unit,
    onLongClick: () -> Unit
) {
    val iconBitmap by produceState<ImageBitmap?>(initialValue = null, key1 = app.packageName) {
        value = repository.getAppIcon(app.packageName)
    }

    Surface(
        onClick = onClick,
        onLongClick = onLongClick,
        modifier = Modifier
            .width(tileSize.widthDp.dp)
            .height(tileSize.heightDp.dp),
        shape = ClickableSurfaceDefaults.shape(RoundedCornerShape(14.dp)),
        colors = ClickableSurfaceDefaults.colors(
            containerColor = Color(0xFF1E293B),
            focusedContainerColor = Color(0xFF283548),
            pressedContainerColor = Color(0xFF334155)
        ),
        border = ClickableSurfaceDefaults.border(
            focusedBorder = Border(
                border = BorderStroke(3.dp, Color(0xFF38BDF8)),
                shape = RoundedCornerShape(14.dp)
            )
        ),
        scale = ClickableSurfaceDefaults.scale(focusedScale = 1.06f)
    ) {
        Column(
            modifier = Modifier
                .fillMaxSize()
                .padding(10.dp),
            horizontalAlignment = Alignment.CenterHorizontally,
            verticalArrangement = Arrangement.Center
        ) {
            if (iconBitmap != null) {
                Image(
                    bitmap = iconBitmap!!,
                    contentDescription = app.label,
                    modifier = Modifier.size(tileSize.iconDp.dp)
                )
            } else {
                Box(
                    modifier = Modifier
                        .size(tileSize.iconDp.dp)
                        .background(Color(0xFF334155), RoundedCornerShape(10.dp))
                )
            }
            Spacer(modifier = Modifier.height(8.dp))
            Text(
                text = app.label,
                color = Color(0xFFF8FAFC),
                fontSize = 13.sp,
                maxLines = 1,
                overflow = TextOverflow.Ellipsis,
                textAlign = TextAlign.Center
            )
        }
    }
}

@Composable
private fun AppActionOverlay(
    app: AppEntry,
    isPinned: Boolean,
    canMoveLeft: Boolean,
    canMoveRight: Boolean,
    onMove: (Int) -> Unit,
    onHide: () -> Unit,
    onDismiss: () -> Unit,
    onLaunch: () -> Unit,
    onTogglePin: () -> Unit,
    onAppInfo: () -> Unit,
    onUninstall: () -> Unit
) {
    val focusRequester = remember { FocusRequester() }
    LaunchedEffect(Unit) {
        focusRequester.requestFocus()
    }

    Box(
        modifier = Modifier
            .fillMaxSize()
            .background(Color(0xCC020617)),
        contentAlignment = Alignment.Center
    ) {
        Column(
            modifier = Modifier
                .width(340.dp)
                .background(Color(0xFF1E293B), RoundedCornerShape(16.dp))
                .padding(24.dp),
            verticalArrangement = Arrangement.spacedBy(10.dp),
            horizontalAlignment = Alignment.CenterHorizontally
        ) {
            Text(
                text = app.label,
                color = Color(0xFFF8FAFC),
                fontSize = 20.sp,
                fontWeight = FontWeight.SemiBold,
                maxLines = 1,
                overflow = TextOverflow.Ellipsis
            )
            Spacer(modifier = Modifier.height(4.dp))

            Button(
                onClick = onLaunch,
                modifier = Modifier
                    .fillMaxWidth()
                    .focusRequester(focusRequester)
            ) {
                Text("Open")
            }
            Button(onClick = onTogglePin, modifier = Modifier.fillMaxWidth()) {
                Text(if (isPinned) "Unpin Shortcut" else "Pin to Shortcuts")
            }
            if (canMoveLeft || canMoveRight) {
                // The menu stays open, so an app can be moved several places. The buttons stay in place too, or the
                // remote would lose its focus at the end of the row.
                Row(horizontalArrangement = Arrangement.spacedBy(10.dp)) {
                    Button(onClick = { onMove(-1) }, modifier = Modifier.weight(1f)) {
                        Text(if (canMoveLeft) "Move Left" else "First")
                    }
                    Button(onClick = { onMove(1) }, modifier = Modifier.weight(1f)) {
                        Text(if (canMoveRight) "Move Right" else "Last")
                    }
                }
            }
            Button(onClick = onHide, modifier = Modifier.fillMaxWidth()) {
                Text("Hide from Home")
            }
            Button(onClick = onAppInfo, modifier = Modifier.fillMaxWidth()) {
                Text("App Info")
            }
            Button(onClick = onUninstall, modifier = Modifier.fillMaxWidth()) {
                Text("Uninstall")
            }
            Button(onClick = onDismiss, modifier = Modifier.fillMaxWidth()) {
                Text("Cancel")
            }
        }
    }
}
