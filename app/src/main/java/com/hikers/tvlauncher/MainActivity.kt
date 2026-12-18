package com.hikers.tvlauncher

import android.content.Intent
import android.net.Uri
import android.os.Bundle
import android.provider.Settings
import androidx.activity.ComponentActivity
import androidx.activity.compose.BackHandler
import androidx.activity.compose.setContent
import androidx.compose.runtime.DisposableEffect
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.rememberCoroutineScope
import androidx.compose.runtime.setValue
import androidx.lifecycle.Lifecycle
import androidx.lifecycle.LifecycleEventObserver
import androidx.lifecycle.compose.LocalLifecycleOwner
import com.hikers.tvlauncher.data.AppEntry
import com.hikers.tvlauncher.data.AppRepository
import com.hikers.tvlauncher.data.LauncherPrefs
import com.hikers.tvlauncher.ui.HomeScreen
import com.hikers.tvlauncher.ui.SettingsScreen
import com.hikers.tvlauncher.ui.theme.LauncherTheme
import kotlinx.coroutines.launch

private enum class Screen {
    HOME,
    SETTINGS
}

class MainActivity : ComponentActivity() {
    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)

        val prefs = LauncherPrefs(applicationContext)
        val repository = AppRepository(applicationContext)

        setContent {
            LauncherTheme {
                val scope = rememberCoroutineScope()
                val lifecycleOwner = LocalLifecycleOwner.current

                var currentScreen by remember { mutableStateOf(Screen.HOME) }
                var apps by remember { mutableStateOf<List<AppEntry>>(emptyList()) }
                var pinnedPackages by remember { mutableStateOf(prefs.getPinnedPackages()) }
                var wallpaper by remember { mutableStateOf(prefs.getWallpaper()) }
                var tileSize by remember { mutableStateOf(prefs.getTileSize()) }
                var hasUsagePermission by remember {
                    mutableStateOf(repository.hasUsageStatsPermission())
                }

                DisposableEffect(lifecycleOwner) {
                    val observer = LifecycleEventObserver { _, event ->
                        if (event == Lifecycle.Event.ON_RESUME) {
                            hasUsagePermission = repository.hasUsageStatsPermission()
                            pinnedPackages = prefs.getPinnedPackages()
                            scope.launch {
                                apps = repository.loadApps()
                            }
                        }
                    }
                    lifecycleOwner.lifecycle.addObserver(observer)
                    onDispose {
                        lifecycleOwner.lifecycle.removeObserver(observer)
                    }
                }

                BackHandler(enabled = currentScreen == Screen.SETTINGS) {
                    currentScreen = Screen.HOME
                }

                when (currentScreen) {
                    Screen.HOME -> HomeScreen(
                        apps = apps,
                        pinnedPackages = pinnedPackages,
                        wallpaper = wallpaper,
                        tileSize = tileSize,
                        hasUsagePermission = hasUsagePermission,
                        repository = repository,
                        onLaunchApp = { app ->
                            runCatching { startActivity(app.launchIntent) }
                        },
                        onTogglePin = { app ->
                            pinnedPackages = prefs.togglePinned(app.packageName)
                        },
                        onOpenAppInfo = { app ->
                            val intent = Intent(Settings.ACTION_APPLICATION_DETAILS_SETTINGS).apply {
                                data = Uri.fromParts("package", app.packageName, null)
                            }
                            runCatching { startActivity(intent) }
                        },
                        onUninstallApp = { app ->
                            val intent = Intent(Intent.ACTION_DELETE).apply {
                                data = Uri.fromParts("package", app.packageName, null)
                            }
                            runCatching { startActivity(intent) }
                        },
                        onOpenUsageAccess = {
                            runCatching {
                                startActivity(Intent(Settings.ACTION_USAGE_ACCESS_SETTINGS))
                            }
                        },
                        onOpenSettings = {
                            currentScreen = Screen.SETTINGS
                        }
                    )

                    Screen.SETTINGS -> SettingsScreen(
                        currentWallpaper = wallpaper,
                        currentTileSize = tileSize,
                        onSelectWallpaper = { preset ->
                            prefs.setWallpaper(preset)
                            wallpaper = preset
                        },
                        onSelectTileSize = { preset ->
                            prefs.setTileSize(preset)
                            tileSize = preset
                        },
                        onOpenUsageAccess = {
                            runCatching {
                                startActivity(Intent(Settings.ACTION_USAGE_ACCESS_SETTINGS))
                            }
                        },
                        onOpenSystemSettings = {
                            runCatching {
                                startActivity(Intent(Settings.ACTION_SETTINGS))
                            }
                        },
                        onBack = {
                            currentScreen = Screen.HOME
                        }
                    )
                }
            }
        }
    }
}
