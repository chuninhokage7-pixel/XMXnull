package com.example.data.model

import androidx.annotation.DrawableRes
import androidx.compose.ui.graphics.ImageBitmap
import com.example.R

enum class PerformanceProfile(val id: String, val label: String, val shortLabel: String, val description: String) {
    ECO("eco", "Ahorro", "ECO", "Prioriza batería y baja temperatura"),
    BALANCED("balanced", "Equilibrado", "BAL", "Balance óptimo entre fluidez y consumo"),
    PERFORMANCE("performance", "Rendimiento", "MAX", "Máxima prioridad visual y enfoque total");

    companion object {
        fun fromId(id: String): PerformanceProfile = entries.firstOrNull { it.id == id } ?: BALANCED
    }
}

enum class GameCategory(val id: String, val label: String) {
    GAME("game", "Juego"),
    ACTION("action", "Acción"),
    RPG("rpg", "RPG"),
    RACING("racing", "Carreras"),
    STRATEGY("strategy", "Estrategia"),
    CASUAL("casual", "Casual"),
    APP("app", "App");

    companion object {
        fun fromId(id: String): GameCategory = entries.firstOrNull { it.id == id } ?: APP
    }
}

enum class CoverTheme(
    val id: String,
    val label: String,
    @DrawableRes val drawableRes: Int?
) {
    NONE("none", "Icono nativo", null),
    CYBER_DRIFT("cyber_drift", "Cyber Drift", R.drawable.img_hero_cyber_drift_1797703008043),
    VOID_PROTOCOL("void_protocol", "Void Protocol", R.drawable.img_cover_void_protocol_1797703008658),
    AETHER_CHRONICLES("aether_chronicles", "Aether", R.drawable.img_cover_aether_chronicles_1797703008442),
    STARFORGE_ARENA("starforge_arena", "Starforge", R.drawable.img_cover_starforge_arena_1797703009860);

    companion object {
        fun fromId(id: String): CoverTheme = entries.firstOrNull { it.id == id } ?: NONE
        val selectableArtwork: List<CoverTheme> = entries.filter { it.drawableRes != null }
    }
}

enum class LibraryFilter(val label: String) {
    ALL("Todos"),
    GAMES("Juegos"),
    FAVORITES("Favoritos"),
    HIDDEN("Ocultos")
}

enum class LibrarySort(val label: String) {
    RECENT("Recientes"),
    NAME("A–Z"),
    PLAYTIME("Más jugado"),
    INSTALLED("Instalación")
}

enum class HubTab(val label: String) {
    HOME("Inicio"),
    LIBRARY("Biblioteca"),
    BOOSTER("Booster"),
    SETTINGS("Ajustes")
}

data class InstalledAppInfo(
    val packageName: String,
    val appLabel: String,
    val isDetectedGame: Boolean,
    val versionName: String,
    val installedAtMs: Long,
    val apkSizeMb: Float,
    val icon: ImageBitmap?
)

data class HubGameItem(
    val packageName: String,
    val title: String,
    val isAddedToHub: Boolean,
    val isFavorite: Boolean,
    val isHidden: Boolean,
    val isDetectedGame: Boolean,
    val category: GameCategory,
    val profile: PerformanceProfile,
    val coverTheme: CoverTheme,
    val customCoverUri: String?,
    val muteOnLaunch: Boolean,
    val isHeroPinned: Boolean,
    val heroOrder: Int,
    val totalPlaytimeMs: Long,
    val launchCount: Int,
    val lastPlayedAtMs: Long,
    val installedAtMs: Long,
    val versionName: String,
    val apkSizeMb: Float,
    val icon: ImageBitmap?
)

data class HeroSlot(
    val slotIndex: Int,
    val title: String,
    val badge: String,
    val subtitle: String,
    @DrawableRes val fallbackArtworkRes: Int,
    val boundGame: HubGameItem?
)

data class DeviceTelemetry(
    val batteryPercent: Int = 0,
    val batteryTempCelsius: Float = 0f,
    val isCharging: Boolean = false,
    val ramUsedGb: Float = 0f,
    val ramTotalGb: Float = 0f,
    val ramFreeGb: Float = 0f,
    val ramUsedFraction: Float = 0f,
    val storageFreeGb: Float = 0f,
    val storageTotalGb: Float = 0f,
    val storageUsedFraction: Float = 0f,
    val refreshRateHz: Int = 60,
    val networkLabel: String = "Sin red",
    val isNetworkConnected: Boolean = false,
    val mediaVolumeFraction: Float = 0.5f,
    val isMediaMuted: Boolean = false,
    val isDndAccessGranted: Boolean = false,
    val isDndEnabled: Boolean = false,
    val updatedAtMs: Long = 0L
) {
    val thermalStatus: String
        get() = when {
            batteryTempCelsius <= 0f -> "Normal"
            batteryTempCelsius < 34f -> "Óptima"
            batteryTempCelsius < 39f -> "Templada"
            else -> "Alta"
        }
}

data class DailyPlaytimePoint(
    val dayLabel: String,
    val durationMs: Long,
    val isToday: Boolean
)

data class HubPreferences(
    val accentPresetId: String = "cyan",
    val useCompactGrid: Boolean = false,
    val showHomeTelemetryStrip: Boolean = true,
    val autoDetectGames: Boolean = true,
    val muteOnPerformanceLaunch: Boolean = false,
    val keepScreenOn: Boolean = false,
    val defaultProfileId: String = PerformanceProfile.BALANCED.id,
    val brightnessOverride: Float = -1f // -1 means system default
)

fun formatPlaytime(durationMs: Long): String {
    if (durationMs < 1_000L) return "0 min"
    val totalMinutes = durationMs / 60_000L
    if (totalMinutes < 1L) {
        val seconds = (durationMs / 1_000L).coerceAtLeast(1L)
        return "${seconds} s"
    }
    val hours = totalMinutes / 60L
    val minutes = totalMinutes % 60L
    return when {
        hours > 0L && minutes > 0L -> "${hours}h ${minutes}m"
        hours > 0L -> "${hours}h"
        else -> "$minutes min"
    }
}

fun formatPlaytimeSplit(durationMs: Long): Pair<String, String> {
    val totalSeconds = (durationMs / 1_000L).coerceAtLeast(0L)
    val hours = totalSeconds / 3600L
    val minutes = (totalSeconds % 3600L) / 60L
    return if (hours > 0L) {
        "${hours}h" to "${minutes.toString().padStart(2, '0')}m"
    } else if (minutes > 0L) {
        "$minutes" to "min"
    } else {
        "${totalSeconds}" to "seg"
    }
}

fun formatRelativeTime(timestampMs: Long): String {
    if (timestampMs <= 0L) return "Sin iniciar"
    val diffMs = (System.currentTimeMillis() - timestampMs).coerceAtLeast(0L)
    val minutes = diffMs / 60_000L
    val hours = minutes / 60L
    val days = hours / 24L
    return when {
        minutes < 1L -> "Ahora"
        minutes < 60L -> "Hace ${minutes}m"
        hours < 24L -> "Hace ${hours}h"
        days == 1L -> "Ayer"
        days < 7L -> "Hace ${days}d"
        else -> "Hace ${days / 7} sem"
    }
}
