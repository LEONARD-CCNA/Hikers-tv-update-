package com.hikers.tvlauncher.data

import android.content.Context
import android.content.SharedPreferences

enum class WallpaperPreset(val id: String, val label: String, val colorHex: Long) {
    MIDNIGHT("midnight", "Midnight Slate", 0xFF0F172A),
    NAVY("navy", "Deep Navy", 0xFF0B1120),
    CHARCOAL("charcoal", "Charcoal", 0xFF18181B),
    FOREST("forest", "Dark Forest", 0xFF0B1F17),
    PLUM("plum", "Deep Plum", 0xFF1E1028),
    AMOLED("amoled", "Pure Black", 0xFF000000)
}

enum class TileSizePreset(
    val id: String,
    val label: String,
    val widthDp: Int,
    val heightDp: Int,
    val iconDp: Int
) {
    COMPACT("compact", "Compact", 128, 92, 44),
    MEDIUM("medium", "Medium", 156, 112, 54),
    LARGE("large", "Large", 188, 132, 64)
}

class LauncherPrefs(context: Context) {
    private val prefs: SharedPreferences =
        context.getSharedPreferences("hikers_launcher_prefs", Context.MODE_PRIVATE)

    fun getWallpaper(): WallpaperPreset {
        val id = prefs.getString(KEY_WALLPAPER, WallpaperPreset.MIDNIGHT.id)
        return WallpaperPreset.entries.firstOrNull { it.id == id } ?: WallpaperPreset.MIDNIGHT
    }

    fun setWallpaper(preset: WallpaperPreset) {
        prefs.edit().putString(KEY_WALLPAPER, preset.id).apply()
    }

    fun getTileSize(): TileSizePreset {
        val id = prefs.getString(KEY_TILE_SIZE, TileSizePreset.MEDIUM.id)
        return TileSizePreset.entries.firstOrNull { it.id == id } ?: TileSizePreset.MEDIUM
    }

    fun setTileSize(preset: TileSizePreset) {
        prefs.edit().putString(KEY_TILE_SIZE, preset.id).apply()
    }

    fun getPinnedPackages(): List<String> {
        val raw = prefs.getString(KEY_PINNED, "") ?: ""
        if (raw.isBlank()) return emptyList()
        return raw.split(",").filter { it.isNotBlank() }
    }

    fun togglePinned(packageName: String): List<String> =
        savePinned(HomeLayout.togglePin(getPinnedPackages(), packageName))

    fun movePinned(packageName: String, by: Int, installed: Set<String>): List<String> =
        savePinned(HomeLayout.moveVisible(getPinnedPackages(), installed, packageName, by))

    private fun savePinned(pinned: List<String>): List<String> {
        prefs.edit().putString(KEY_PINNED, pinned.joinToString(",")).apply()
        return pinned
    }

    fun getHiddenPackages(): Set<String> =
        prefs.getString(KEY_HIDDEN, "").orEmpty().split(",").filter { it.isNotBlank() }.toSet()

    fun toggleHidden(packageName: String): Set<String> {
        val hidden = HomeLayout.toggleHidden(getHiddenPackages(), packageName)
        prefs.edit().putString(KEY_HIDDEN, hidden.joinToString(",")).apply()
        return hidden
    }

    companion object {
        private const val KEY_WALLPAPER = "wallpaper_preset"
        private const val KEY_TILE_SIZE = "tile_size_preset"
        private const val KEY_PINNED = "pinned_packages"
        private const val KEY_HIDDEN = "hidden_packages"
    }
}
