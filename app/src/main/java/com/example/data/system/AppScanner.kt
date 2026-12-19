package com.example.data.system

import android.content.Context
import android.content.Intent
import android.content.pm.ApplicationInfo
import android.content.pm.PackageManager
import android.graphics.Bitmap
import android.graphics.Canvas
import android.graphics.drawable.BitmapDrawable
import android.graphics.drawable.Drawable
import android.os.Build
import android.util.LruCache
import androidx.compose.ui.graphics.ImageBitmap
import androidx.compose.ui.graphics.asImageBitmap
import com.example.data.model.InstalledAppInfo
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.withContext
import java.io.File

class AppScanner(private val context: Context) {

    private val iconCache = LruCache<String, ImageBitmap>(120)

    private val knownGameTokens = listOf(
        "epicgames", "fortnite", "supercell", "clash", "brawlstars", "hayday",
        "mojang", "minecraft", "roblox", "mihoyo", "hoyoverse", "genshin", "honkai",
        "riotgames", "valorant", "wildrift", "activision", "callofduty", "pubg",
        "freefire", "garena", "gameloft", "asphalt", "ea.game", "fifa", "fc2",
        "niantic", "pokemon", "king.candy", "subway", "amongus", "innersloth",
        "konami", "efootball", "bandai", "squareenix", "ubisoft", "rockstar",
        "playstack", "balatro", "stardew", "terraria", "geometrydash", "plague",
        "brawl", "racing", "shooter", "arcade"
    )

    suspend fun scanInstalledApps(): List<InstalledAppInfo> = withContext(Dispatchers.IO) {
        val pm = context.packageManager
        val selfPkg = context.packageName
        val launcherIntent = Intent(Intent.ACTION_MAIN).apply {
            addCategory(Intent.CATEGORY_LAUNCHER)
        }

        val resolveInfos = try {
            if (Build.VERSION.SDK_INT >= Build.VERSION_CODES.TIRAMISU) {
                pm.queryIntentActivities(launcherIntent, PackageManager.ResolveInfoFlags.of(0L))
            } else {
                @Suppress("DEPRECATION")
                pm.queryIntentActivities(launcherIntent, 0)
            }
        } catch (_: Throwable) {
            emptyList()
        }

        val seenPackages = HashSet<String>()
        val result = ArrayList<InstalledAppInfo>(resolveInfos.size)

        for (info in resolveInfos) {
            val activityInfo = info.activityInfo ?: continue
            val pkg = activityInfo.packageName ?: continue
            if (pkg == selfPkg || !seenPackages.add(pkg)) continue

            val appInfo = activityInfo.applicationInfo
            val label = try {
                info.loadLabel(pm)?.toString()?.trim().takeUnless { it.isNullOrEmpty() } ?: pkg
            } catch (_: Throwable) {
                pkg
            }

            val isGame = detectIsGame(appInfo, pkg)
            val packageMeta = try {
                if (Build.VERSION.SDK_INT >= Build.VERSION_CODES.TIRAMISU) {
                    pm.getPackageInfo(pkg, PackageManager.PackageInfoFlags.of(0L))
                } else {
                    @Suppress("DEPRECATION")
                    pm.getPackageInfo(pkg, 0)
                }
            } catch (_: Throwable) {
                null
            }

            val versionName = packageMeta?.versionName ?: "1.0"
            val installedAtMs = packageMeta?.firstInstallTime ?: 0L
            val apkSizeMb = try {
                val sourceDir = appInfo.sourceDir
                if (!sourceDir.isNullOrEmpty()) {
                    File(sourceDir).length() / (1024f * 1024f)
                } else {
                    0f
                }
            } catch (_: Throwable) {
                0f
            }

            val cachedIcon = iconCache.get(pkg) ?: run {
                val loaded = try {
                    drawableToImageBitmap(info.loadIcon(pm), 144)
                } catch (_: Throwable) {
                    null
                }
                if (loaded != null) iconCache.put(pkg, loaded)
                loaded
            }

            result.add(
                InstalledAppInfo(
                    packageName = pkg,
                    appLabel = label,
                    isDetectedGame = isGame,
                    versionName = versionName,
                    installedAtMs = installedAtMs,
                    apkSizeMb = apkSizeMb,
                    icon = cachedIcon
                )
            )
        }

        result.sortedWith(compareByDescending<InstalledAppInfo> { it.isDetectedGame }.thenBy { it.appLabel.lowercase() })
    }

    @Suppress("DEPRECATION")
    private fun detectIsGame(appInfo: ApplicationInfo, packageName: String): Boolean {
        if (Build.VERSION.SDK_INT >= Build.VERSION_CODES.O && appInfo.category == ApplicationInfo.CATEGORY_GAME) {
            return true
        }
        if ((appInfo.flags and ApplicationInfo.FLAG_IS_GAME) != 0) {
            return true
        }
        val lower = packageName.lowercase()
        return knownGameTokens.any { token -> lower.contains(token) }
    }

    private fun drawableToImageBitmap(drawable: Drawable, maxSizePx: Int): ImageBitmap {
        if (drawable is BitmapDrawable && drawable.bitmap != null) {
            val src = drawable.bitmap
            if (src.width <= maxSizePx && src.height <= maxSizePx) {
                return src.asImageBitmap()
            }
            val scaled = Bitmap.createScaledBitmap(src, maxSizePx, maxSizePx, true)
            return scaled.asImageBitmap()
        }
        val width = drawable.intrinsicWidth.takeIf { it > 0 }?.coerceAtMost(maxSizePx) ?: maxSizePx
        val height = drawable.intrinsicHeight.takeIf { it > 0 }?.coerceAtMost(maxSizePx) ?: maxSizePx
        val bitmap = Bitmap.createBitmap(width, height, Bitmap.Config.ARGB_8888)
        val canvas = Canvas(bitmap)
        drawable.setBounds(0, 0, canvas.width, canvas.height)
        drawable.draw(canvas)
        return bitmap.asImageBitmap()
    }
}
