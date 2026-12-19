package com.example.data.repository

import android.app.Activity
import android.content.Context
import com.example.data.local.GameEntryEntity
import com.example.data.local.GameSessionEntity
import com.example.data.local.HubDao
import com.example.data.local.HubPreferencesStore
import com.example.data.local.NexusDatabase
import com.example.data.model.CoverTheme
import com.example.data.model.DeviceTelemetry
import com.example.data.model.GameCategory
import com.example.data.model.HubPreferences
import com.example.data.model.InstalledAppInfo
import com.example.data.model.PerformanceProfile
import com.example.data.system.AppScanner
import com.example.data.system.DeviceTelemetryProvider
import com.example.data.system.MemoryOptimizationResult
import kotlinx.coroutines.flow.Flow

class NexusRepository(context: Context) {

    private val appContext = context.applicationContext
    private val dao: HubDao = NexusDatabase.getInstance(appContext).hubDao()
    private val prefsStore = HubPreferencesStore(appContext)
    private val appScanner = AppScanner(appContext)
    val telemetryProvider = DeviceTelemetryProvider(appContext)

    val allEntries: Flow<List<GameEntryEntity>> = dao.observeAllEntries()
    val recentSessions: Flow<List<GameSessionEntity>> = dao.observeRecentSessions()
    val preferences: Flow<HubPreferences> = prefsStore.preferences

    suspend fun scanAndSyncInstalledApps(autoAddGames: Boolean, defaultProfileId: String): List<InstalledAppInfo> {
        val installed = appScanner.scanInstalledApps()
        val curatedThemes = CoverTheme.selectableArtwork

        val seedEntries = installed.mapIndexed { index, app ->
            val shouldAdd = app.isDetectedGame && autoAddGames
            GameEntryEntity(
                packageName = app.packageName,
                displayTitle = app.appLabel,
                isAddedToHub = shouldAdd,
                isFavorite = false,
                isHidden = false,
                isAutoDetectedGame = app.isDetectedGame,
                category = if (app.isDetectedGame) GameCategory.GAME.id else GameCategory.APP.id,
                profile = defaultProfileId,
                coverTheme = if (shouldAdd) curatedThemes[index % curatedThemes.size].id else CoverTheme.NONE.id,
                customCoverUri = null,
                muteOnLaunch = false,
                isHeroPinned = false,
                heroOrder = 999,
                totalPlaytimeMs = 0L,
                launchCount = 0,
                lastPlayedAtMs = 0L,
                installedAtMs = app.installedAtMs
            )
        }
        dao.insertEntriesIgnore(seedEntries)
        return installed
    }

    suspend fun ensureEntryExists(app: InstalledAppInfo, added: Boolean) {
        val existing = dao.getEntryByPackage(app.packageName)
        if (existing != null) {
            dao.updateEntry(existing.copy(isAddedToHub = added, isHidden = false))
        } else {
            dao.upsertEntry(
                GameEntryEntity(
                    packageName = app.packageName,
                    displayTitle = app.appLabel,
                    isAddedToHub = added,
                    isAutoDetectedGame = app.isDetectedGame,
                    category = if (app.isDetectedGame) GameCategory.GAME.id else GameCategory.APP.id,
                    installedAtMs = app.installedAtMs
                )
            )
        }
    }

    suspend fun toggleAddedToHub(packageName: String, appLabel: String, isDetectedGame: Boolean, installedAtMs: Long, targetAdded: Boolean) {
        val existing = dao.getEntryByPackage(packageName)
        if (existing != null) {
            dao.updateEntry(
                existing.copy(
                    isAddedToHub = targetAdded,
                    isHidden = if (targetAdded) false else existing.isHidden
                )
            )
        } else {
            dao.upsertEntry(
                GameEntryEntity(
                    packageName = packageName,
                    displayTitle = appLabel,
                    isAddedToHub = targetAdded,
                    isAutoDetectedGame = isDetectedGame,
                    category = if (isDetectedGame) GameCategory.GAME.id else GameCategory.APP.id,
                    installedAtMs = installedAtMs
                )
            )
        }
    }

    suspend fun toggleFavorite(packageName: String) {
        val existing = dao.getEntryByPackage(packageName) ?: return
        dao.updateEntry(existing.copy(isFavorite = !existing.isFavorite, isAddedToHub = true))
    }

    suspend fun setHidden(packageName: String, hidden: Boolean) {
        val existing = dao.getEntryByPackage(packageName) ?: return
        dao.updateEntry(existing.copy(isHidden = hidden))
    }

    suspend fun updateProfile(packageName: String, profile: PerformanceProfile) {
        val existing = dao.getEntryByPackage(packageName) ?: return
        dao.updateEntry(existing.copy(profile = profile.id))
    }

    suspend fun updateCategory(packageName: String, category: GameCategory) {
        val existing = dao.getEntryByPackage(packageName) ?: return
        dao.updateEntry(existing.copy(category = category.id))
    }

    suspend fun updateMuteOnLaunch(packageName: String, mute: Boolean) {
        val existing = dao.getEntryByPackage(packageName) ?: return
        dao.updateEntry(existing.copy(muteOnLaunch = mute))
    }

    suspend fun updateCoverTheme(packageName: String, coverTheme: CoverTheme) {
        val existing = dao.getEntryByPackage(packageName) ?: return
        dao.updateEntry(existing.copy(coverTheme = coverTheme.id, customCoverUri = null))
    }

    suspend fun updateCustomCoverUri(packageName: String, uri: String?) {
        val existing = dao.getEntryByPackage(packageName) ?: return
        dao.updateEntry(existing.copy(customCoverUri = uri))
    }

    suspend fun toggleHeroPin(packageName: String) {
        val existing = dao.getEntryByPackage(packageName) ?: return
        val nextPinned = !existing.isHeroPinned
        dao.updateEntry(
            existing.copy(
                isHeroPinned = nextPinned,
                isAddedToHub = true,
                heroOrder = if (nextPinned) (System.currentTimeMillis() / 1000L).toInt() else 999
            )
        )
    }

    suspend fun recordSession(
        packageName: String,
        appLabel: String,
        startedAtMs: Long,
        endedAtMs: Long,
        profileUsed: PerformanceProfile
    ) {
        val durationMs = (endedAtMs - startedAtMs).coerceAtLeast(1_000L)
        dao.recordSessionStats(packageName, durationMs, endedAtMs)
        dao.insertSession(
            GameSessionEntity(
                packageName = packageName,
                appLabel = appLabel,
                startedAtMs = startedAtMs,
                durationMs = durationMs,
                profileUsed = profileUsed.id
            )
        )
    }

    suspend fun restoreAllHidden() = dao.restoreAllHidden()

    suspend fun clearSessionHistory() {
        dao.clearAllSessions()
        dao.resetAllPlaytimeStats()
    }

    fun readTelemetry(activity: Activity? = null): DeviceTelemetry = telemetryProvider.readTelemetry(activity)

    suspend fun optimizeMemory(): MemoryOptimizationResult = telemetryProvider.performMemoryOptimization()

    // Preferences
    suspend fun setAccentPreset(id: String) = prefsStore.setAccentPreset(id)
    suspend fun setUseCompactGrid(enabled: Boolean) = prefsStore.setUseCompactGrid(enabled)
    suspend fun setShowHomeTelemetryStrip(enabled: Boolean) = prefsStore.setShowHomeTelemetryStrip(enabled)
    suspend fun setAutoDetectGames(enabled: Boolean) = prefsStore.setAutoDetectGames(enabled)
    suspend fun setMuteOnPerformanceLaunch(enabled: Boolean) = prefsStore.setMuteOnPerformanceLaunch(enabled)
    suspend fun setKeepScreenOn(enabled: Boolean) = prefsStore.setKeepScreenOn(enabled)
    suspend fun setDefaultProfile(profileId: String) = prefsStore.setDefaultProfile(profileId)
    suspend fun setBrightnessOverride(value: Float) = prefsStore.setBrightnessOverride(value)
}
