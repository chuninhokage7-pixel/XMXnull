package com.example.data.system

import android.app.Activity
import android.app.ActivityManager
import android.app.NotificationManager
import android.content.Context
import android.content.Intent
import android.content.IntentFilter
import android.media.AudioManager
import android.net.ConnectivityManager
import android.net.NetworkCapabilities
import android.net.Uri
import android.os.BatteryManager
import android.os.Build
import android.os.Environment
import android.os.StatFs
import android.provider.Settings
import android.view.WindowManager
import com.example.data.model.DeviceTelemetry
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.delay
import kotlinx.coroutines.withContext

data class MemoryOptimizationResult(
    val beforeFreeMb: Long,
    val afterFreeMb: Long,
    val freedMb: Long,
    val timestampMs: Long
)

class DeviceTelemetryProvider(private val context: Context) {

    private val activityManager = context.getSystemService(Context.ACTIVITY_SERVICE) as? ActivityManager
    private val audioManager = context.getSystemService(Context.AUDIO_SERVICE) as? AudioManager
    private val notificationManager = context.getSystemService(Context.NOTIFICATION_SERVICE) as? NotificationManager
    private val connectivityManager = context.getSystemService(Context.CONNECTIVITY_SERVICE) as? ConnectivityManager

    fun readTelemetry(activity: Activity? = null): DeviceTelemetry {
        // Battery & Temperature
        val batteryIntent = try {
            context.registerReceiver(null, IntentFilter(Intent.ACTION_BATTERY_CHANGED))
        } catch (_: Throwable) {
            null
        }
        val level = batteryIntent?.getIntExtra(BatteryManager.EXTRA_LEVEL, -1) ?: -1
        val scale = batteryIntent?.getIntExtra(BatteryManager.EXTRA_SCALE, 100) ?: 100
        val batteryPercent = if (level >= 0 && scale > 0) ((level * 100f) / scale).toInt().coerceIn(0, 100) else 0
        val rawTemp = batteryIntent?.getIntExtra(BatteryManager.EXTRA_TEMPERATURE, 0) ?: 0
        val batteryTempC = if (rawTemp > 0) rawTemp / 10f else 0f
        val status = batteryIntent?.getIntExtra(BatteryManager.EXTRA_STATUS, -1) ?: -1
        val isCharging = status == BatteryManager.BATTERY_STATUS_CHARGING || status == BatteryManager.BATTERY_STATUS_FULL

        // RAM
        val memInfo = ActivityManager.MemoryInfo()
        try {
            activityManager?.getMemoryInfo(memInfo)
        } catch (_: Throwable) {
        }
        val bytesPerGb = 1024f * 1024f * 1024f
        val totalRamGb = (memInfo.totalMem / bytesPerGb).coerceAtLeast(0.1f)
        val freeRamGb = (memInfo.availMem / bytesPerGb).coerceAtLeast(0f)
        val usedRamGb = (totalRamGb - freeRamGb).coerceAtLeast(0f)
        val ramFraction = (usedRamGb / totalRamGb).coerceIn(0f, 1f)

        // Internal Storage
        val (storageFreeGb, storageTotalGb, storageFraction) = readStorage()

        // Display Refresh Rate
        val refreshRateHz = readRefreshRate(activity)

        // Network
        val (networkLabel, isConnected) = readNetwork()

        // Media Volume
        val maxVol = audioManager?.getStreamMaxVolume(AudioManager.STREAM_MUSIC)?.coerceAtLeast(1) ?: 15
        val curVol = audioManager?.getStreamVolume(AudioManager.STREAM_MUSIC) ?: 0
        val volumeFraction = (curVol.toFloat() / maxVol.toFloat()).coerceIn(0f, 1f)
        val isMuted = curVol == 0

        // Do Not Disturb
        val dndGranted = notificationManager?.isNotificationPolicyAccessGranted ?: false
        val dndEnabled = if (dndGranted) {
            val filter = notificationManager?.currentInterruptionFilter
                ?: NotificationManager.INTERRUPTION_FILTER_ALL
            filter != NotificationManager.INTERRUPTION_FILTER_ALL
        } else {
            false
        }

        return DeviceTelemetry(
            batteryPercent = batteryPercent,
            batteryTempCelsius = batteryTempC,
            isCharging = isCharging,
            ramUsedGb = usedRamGb,
            ramTotalGb = totalRamGb,
            ramFreeGb = freeRamGb,
            ramUsedFraction = ramFraction,
            storageFreeGb = storageFreeGb,
            storageTotalGb = storageTotalGb,
            storageUsedFraction = storageFraction,
            refreshRateHz = refreshRateHz,
            networkLabel = networkLabel,
            isNetworkConnected = isConnected,
            mediaVolumeFraction = volumeFraction,
            isMediaMuted = isMuted,
            isDndAccessGranted = dndGranted,
            isDndEnabled = dndEnabled,
            updatedAtMs = System.currentTimeMillis()
        )
    }

    private fun readStorage(): Triple<Float, Float, Float> {
        return try {
            val stat = StatFs(Environment.getDataDirectory().path)
            val totalBytes = stat.blockCountLong * stat.blockSizeLong
            val freeBytes = stat.availableBlocksLong * stat.blockSizeLong
            val bytesPerGb = 1024f * 1024f * 1024f
            val totalGb = (totalBytes / bytesPerGb).coerceAtLeast(0.1f)
            val freeGb = (freeBytes / bytesPerGb).coerceAtLeast(0f)
            val usedFraction = ((totalGb - freeGb) / totalGb).coerceIn(0f, 1f)
            Triple(freeGb, totalGb, usedFraction)
        } catch (_: Throwable) {
            Triple(0f, 0f, 0f)
        }
    }

    @Suppress("DEPRECATION")
    private fun readRefreshRate(activity: Activity?): Int {
        return try {
            val display = if (Build.VERSION.SDK_INT >= Build.VERSION_CODES.R) {
                activity?.display
            } else {
                (context.getSystemService(Context.WINDOW_SERVICE) as? WindowManager)?.defaultDisplay
            }
            display?.mode?.refreshRate?.toInt()?.coerceIn(30, 240) ?: 60
        } catch (_: Throwable) {
            60
        }
    }

    private fun readNetwork(): Pair<String, Boolean> {
        return try {
            val network = connectivityManager?.activeNetwork ?: return "Sin red" to false
            val caps = connectivityManager.getNetworkCapabilities(network) ?: return "Sin red" to false
            when {
                caps.hasTransport(NetworkCapabilities.TRANSPORT_WIFI) -> "Wi-Fi" to true
                caps.hasTransport(NetworkCapabilities.TRANSPORT_ETHERNET) -> "Ethernet" to true
                caps.hasTransport(NetworkCapabilities.TRANSPORT_CELLULAR) -> "Datos" to true
                caps.hasTransport(NetworkCapabilities.TRANSPORT_VPN) -> "VPN" to true
                else -> "Conectado" to true
            }
        } catch (_: Throwable) {
            "Sin red" to false
        }
    }

    suspend fun performMemoryOptimization(): MemoryOptimizationResult = withContext(Dispatchers.Default) {
        val before = ActivityManager.MemoryInfo()
        activityManager?.getMemoryInfo(before)
        val beforeFreeMb = before.availMem / (1024L * 1024L)

        // Release app-local memory pressure safely
        Runtime.getRuntime().gc()
        delay(550L)

        val after = ActivityManager.MemoryInfo()
        activityManager?.getMemoryInfo(after)
        val afterFreeMb = after.availMem / (1024L * 1024L)

        MemoryOptimizationResult(
            beforeFreeMb = beforeFreeMb,
            afterFreeMb = afterFreeMb,
            freedMb = (afterFreeMb - beforeFreeMb).coerceAtLeast(0L),
            timestampMs = System.currentTimeMillis()
        )
    }

    fun setMediaVolumeFraction(fraction: Float) {
        val mgr = audioManager ?: return
        try {
            val maxVol = mgr.getStreamMaxVolume(AudioManager.STREAM_MUSIC).coerceAtLeast(1)
            val target = (fraction.coerceIn(0f, 1f) * maxVol).toInt().coerceIn(0, maxVol)
            mgr.setStreamVolume(AudioManager.STREAM_MUSIC, target, 0)
        } catch (_: Throwable) {
        }
    }

    private var lastNonZeroVolumeFraction: Float = 0.5f

    fun toggleMediaMute(): Boolean {
        val mgr = audioManager ?: return false
        return try {
            val maxVol = mgr.getStreamMaxVolume(AudioManager.STREAM_MUSIC).coerceAtLeast(1)
            val curVol = mgr.getStreamVolume(AudioManager.STREAM_MUSIC)
            if (curVol > 0) {
                lastNonZeroVolumeFraction = (curVol.toFloat() / maxVol.toFloat()).coerceAtLeast(0.2f)
                mgr.setStreamVolume(AudioManager.STREAM_MUSIC, 0, 0)
                true
            } else {
                val restore = (lastNonZeroVolumeFraction * maxVol).toInt().coerceIn(1, maxVol)
                mgr.setStreamVolume(AudioManager.STREAM_MUSIC, restore, 0)
                false
            }
        } catch (_: Throwable) {
            false
        }
    }

    /**
     * Toggles system Do Not Disturb mode.
     * Returns true if toggled directly, or false if the user needs to grant Notification Policy Access first.
     */
    fun toggleDnd(): Boolean {
        val nm = notificationManager ?: return false
        if (!nm.isNotificationPolicyAccessGranted) {
            openDndSettings()
            return false
        }
        return try {
            val current = nm.currentInterruptionFilter
            val next = if (current == NotificationManager.INTERRUPTION_FILTER_ALL) {
                NotificationManager.INTERRUPTION_FILTER_PRIORITY
            } else {
                NotificationManager.INTERRUPTION_FILTER_ALL
            }
            nm.setInterruptionFilter(next)
            true
        } catch (_: Throwable) {
            false
        }
    }

    fun openDndSettings() {
        try {
            val intent = Intent(Settings.ACTION_NOTIFICATION_POLICY_ACCESS_SETTINGS).apply {
                addFlags(Intent.FLAG_ACTIVITY_NEW_TASK)
            }
            context.startActivity(intent)
        } catch (_: Throwable) {
        }
    }

    fun openDisplaySettings() {
        try {
            val intent = Intent(Settings.ACTION_DISPLAY_SETTINGS).apply {
                addFlags(Intent.FLAG_ACTIVITY_NEW_TASK)
            }
            context.startActivity(intent)
        } catch (_: Throwable) {
        }
    }

    fun openAppDetails(packageName: String) {
        try {
            val intent = Intent(Settings.ACTION_APPLICATION_DETAILS_SETTINGS).apply {
                data = Uri.fromParts("package", packageName, null)
                addFlags(Intent.FLAG_ACTIVITY_NEW_TASK)
            }
            context.startActivity(intent)
        } catch (_: Throwable) {
        }
    }

    fun shareGame(title: String, packageName: String, playtimeFormatted: String) {
        try {
            val message = "Jugando $title en Nexus Hub · Tiempo registrado: $playtimeFormatted ($packageName)"
            val intent = Intent(Intent.ACTION_SEND).apply {
                type = "text/plain"
                putExtra(Intent.EXTRA_TEXT, message)
            }
            val chooser = Intent.createChooser(intent, "Compartir juego").apply {
                addFlags(Intent.FLAG_ACTIVITY_NEW_TASK)
            }
            context.startActivity(chooser)
        } catch (_: Throwable) {
        }
    }

    fun launchPackage(packageName: String): Boolean {
        return try {
            val intent = context.packageManager.getLaunchIntentForPackage(packageName)?.apply {
                addFlags(Intent.FLAG_ACTIVITY_NEW_TASK)
            } ?: return false
            context.startActivity(intent)
            true
        } catch (_: Throwable) {
            false
        }
    }
}
