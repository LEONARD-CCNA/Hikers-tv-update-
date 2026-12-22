package com.hikers.tvlauncher.data

import android.app.AppOpsManager
import android.app.usage.UsageStatsManager
import android.content.Context
import android.content.Intent
import android.content.pm.PackageManager
import android.graphics.Bitmap
import android.graphics.Canvas
import android.graphics.drawable.BitmapDrawable
import android.graphics.drawable.Drawable
import android.os.Process
import androidx.compose.ui.graphics.ImageBitmap
import androidx.compose.ui.graphics.asImageBitmap
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.withContext
import java.util.concurrent.ConcurrentHashMap

data class AppEntry(
    val packageName: String,
    val label: String,
    val lastUsedMs: Long,
    val launchIntent: Intent
)

class AppRepository(private val context: Context) {
    private val pm: PackageManager = context.packageManager
    private val iconCache = ConcurrentHashMap<String, ImageBitmap>()

    fun hasUsageStatsPermission(): Boolean {
        val appOps = context.getSystemService(Context.APP_OPS_SERVICE) as AppOpsManager
        val mode = appOps.unsafeCheckOpNoThrow(
            AppOpsManager.OPSTR_GET_USAGE_STATS,
            Process.myUid(),
            context.packageName
        )
        return mode == AppOpsManager.MODE_ALLOWED
    }

    suspend fun loadApps(): List<AppEntry> = withContext(Dispatchers.IO) {
        val usageMap = queryLastUsedMap()
        val seen = LinkedHashMap<String, AppEntry>()
        val ownPackage = context.packageName

        val tvIntent = Intent(Intent.ACTION_MAIN).addCategory(Intent.CATEGORY_LEANBACK_LAUNCHER)
        val mobileIntent = Intent(Intent.ACTION_MAIN).addCategory(Intent.CATEGORY_LAUNCHER)

        val candidates = pm.queryIntentActivities(tvIntent, 0) +
            pm.queryIntentActivities(mobileIntent, 0)

        for (info in candidates) {
            val pkg = info.activityInfo.packageName
            if (pkg == ownPackage || seen.containsKey(pkg)) continue

            val launchIntent = pm.getLeanbackLaunchIntentForPackage(pkg)
                ?: pm.getLaunchIntentForPackage(pkg)
                ?: continue

            val label = info.loadLabel(pm)?.toString()?.trim().orEmpty().ifEmpty { pkg }
            seen[pkg] = AppEntry(
                packageName = pkg,
                label = label,
                lastUsedMs = usageMap[pkg] ?: 0L,
                launchIntent = launchIntent
            )
        }

        seen.values.sortedWith(
            compareByDescending<AppEntry> { it.lastUsedMs }
                .thenBy { it.label.lowercase() }
        )
    }

    suspend fun getAppIcon(packageName: String): ImageBitmap? = withContext(Dispatchers.IO) {
        iconCache[packageName]?.let { return@withContext it }

        val drawable = runCatching {
            pm.getApplicationIcon(packageName)
        }.getOrNull() ?: return@withContext null

        val bitmap = drawableToBitmap(drawable, 128, 128).asImageBitmap()
        iconCache[packageName] = bitmap
        bitmap
    }

    /** Call when an app is installed, updated or removed: an update can bring a new icon. */
    fun forgetIcon(packageName: String) {
        iconCache.remove(packageName)
    }

    private fun queryLastUsedMap(): Map<String, Long> {
        if (!hasUsageStatsPermission()) return emptyMap()
        val usm = context.getSystemService(Context.USAGE_STATS_SERVICE) as? UsageStatsManager
            ?: return emptyMap()
        val end = System.currentTimeMillis()
        val start = end - 30L * 24L * 60L * 60L * 1000L
        val stats = usm.queryUsageStats(UsageStatsManager.INTERVAL_MONTHLY, start, end)
            ?: return emptyMap()
        val map = HashMap<String, Long>(stats.size)
        for (item in stats) {
            val prev = map[item.packageName] ?: 0L
            if (item.lastTimeUsed > prev) {
                map[item.packageName] = item.lastTimeUsed
            }
        }
        return map
    }

    private fun drawableToBitmap(drawable: Drawable, width: Int, height: Int): Bitmap {
        if (drawable is BitmapDrawable && drawable.bitmap != null) {
            return Bitmap.createScaledBitmap(drawable.bitmap, width, height, true)
        }
        val bitmap = Bitmap.createBitmap(width, height, Bitmap.Config.ARGB_8888)
        val canvas = Canvas(bitmap)
        drawable.setBounds(0, 0, canvas.width, canvas.height)
        drawable.draw(canvas)
        return bitmap
    }
}
