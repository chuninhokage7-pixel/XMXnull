package com.example.ui.viewmodel

import android.app.Activity
import android.app.Application
import androidx.lifecycle.AndroidViewModel
import androidx.lifecycle.viewModelScope
import com.example.R
import com.example.data.local.GameEntryEntity
import com.example.data.local.GameSessionEntity
import com.example.data.model.CoverTheme
import com.example.data.model.DailyPlaytimePoint
import com.example.data.model.DeviceTelemetry
import com.example.data.model.GameCategory
import com.example.data.model.HeroSlot
import com.example.data.model.HubGameItem
import com.example.data.model.HubPreferences
import com.example.data.model.HubTab
import com.example.data.model.InstalledAppInfo
import com.example.data.model.LibraryFilter
import com.example.data.model.LibrarySort
import com.example.data.model.PerformanceProfile
import com.example.data.model.formatPlaytime
import com.example.data.repository.NexusRepository
import com.example.data.system.MemoryOptimizationResult
import kotlinx.coroutines.delay
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.SharingStarted
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.combine
import kotlinx.coroutines.flow.first
import kotlinx.coroutines.flow.stateIn
import kotlinx.coroutines.flow.update
import kotlinx.coroutines.launch
import java.util.Calendar

data class ActiveSessionTracker(
    val packageName: String,
    val appLabel: String,
    val startedAtMs: Long,
    val profile: PerformanceProfile
)

data class HubUiState(
    val isScanning: Boolean = true,
    val currentTab: HubTab = HubTab.HOME,
    val selectedGamePackage: String? = null,
    val isSidePanelOpen: Boolean = false,
    val isAddAppsSheetOpen: Boolean = false,
    val addAppsQuery: String = "",
    val heroAssignSlotIndex: Int? = null,
    val searchQuery: String = "",
    val libraryFilter: LibraryFilter = LibraryFilter.ALL,
    val librarySort: LibrarySort = LibrarySort.RECENT,
    val hubGames: List<HubGameItem> = emptyList(),
    val allInstalledApps: List<HubGameItem> = emptyList(),
    val recentGames: List<HubGameItem> = emptyList(),
    val favoriteGames: List<HubGameItem> = emptyList(),
    val heroSlots: List<HeroSlot> = emptyList(),
    val sessions: List<GameSessionEntity> = emptyList(),
    val weeklyPlaytime: List<DailyPlaytimePoint> = emptyList(),
    val totalPlaytimeMs: Long = 0L,
    val todayPlaytimeMs: Long = 0L,
    val totalSessionsCount: Int = 0,
    val telemetry: DeviceTelemetry = DeviceTelemetry(),
    val preferences: HubPreferences = HubPreferences(),
    val isOptimizing: Boolean = false,
    val lastOptimizationResult: MemoryOptimizationResult? = null,
    val statusBannerMessage: String? = null
)

private data class LocalNavState(
    val isScanning: Boolean = true,
    val currentTab: HubTab = HubTab.HOME,
    val selectedGamePackage: String? = null,
    val isSidePanelOpen: Boolean = false,
    val isAddAppsSheetOpen: Boolean = false,
    val addAppsQuery: String = "",
    val heroAssignSlotIndex: Int? = null,
    val searchQuery: String = "",
    val libraryFilter: LibraryFilter = LibraryFilter.ALL,
    val librarySort: LibrarySort = LibrarySort.RECENT,
    val isOptimizing: Boolean = false,
    val lastOptimizationResult: MemoryOptimizationResult? = null,
    val statusBannerMessage: String? = null
)

class NexusHubViewModel(application: Application) : AndroidViewModel(application) {

    private val repository = NexusRepository(application)
    private val installedAppsFlow = MutableStateFlow<List<InstalledAppInfo>>(emptyList())
    private val telemetryFlow = MutableStateFlow(repository.readTelemetry())
    private val navStateFlow = MutableStateFlow(LocalNavState())
    private var pendingLaunchSession: ActiveSessionTracker? = null
    private var currentActivityRef: Activity? = null

    init {
        refreshInstalledApps()
        startTelemetryTicker()
    }

    private val combinedDataFlow = combine(
        repository.allEntries,
        repository.recentSessions,
        repository.preferences,
        installedAppsFlow,
        telemetryFlow
    ) { entries, sessions, prefs, installed, telemetry ->
        DataBundle(entries, sessions, prefs, installed, telemetry)
    }

    private data class DataBundle(
        val entries: List<GameEntryEntity>,
        val sessions: List<GameSessionEntity>,
        val prefs: HubPreferences,
        val installed: List<InstalledAppInfo>,
        val telemetry: DeviceTelemetry
    )

    val uiState: StateFlow<HubUiState> = combine(combinedDataFlow, navStateFlow) { bundle, nav ->
        val entryMap = bundle.entries.associateBy { it.packageName }

        val mergedAll = bundle.installed.map { app ->
            val e = entryMap[app.packageName]
            HubGameItem(
                packageName = app.packageName,
                title = e?.displayTitle ?: app.appLabel,
                isAddedToHub = e?.isAddedToHub ?: false,
                isFavorite = e?.isFavorite ?: false,
                isHidden = e?.isHidden ?: false,
                isDetectedGame = app.isDetectedGame,
                category = e?.let { GameCategory.fromId(it.category) }
                    ?: if (app.isDetectedGame) GameCategory.GAME else GameCategory.APP,
                profile = e?.let { PerformanceProfile.fromId(it.profile) }
                    ?: PerformanceProfile.fromId(bundle.prefs.defaultProfileId),
                coverTheme = e?.let { CoverTheme.fromId(it.coverTheme) } ?: CoverTheme.NONE,
                customCoverUri = e?.customCoverUri,
                muteOnLaunch = e?.muteOnLaunch ?: false,
                isHeroPinned = e?.isHeroPinned ?: false,
                heroOrder = e?.heroOrder ?: 999,
                totalPlaytimeMs = e?.totalPlaytimeMs ?: 0L,
                launchCount = e?.launchCount ?: 0,
                lastPlayedAtMs = e?.lastPlayedAtMs ?: 0L,
                installedAtMs = app.installedAtMs,
                versionName = app.versionName,
                apkSizeMb = app.apkSizeMb,
                icon = app.icon
            )
        }

        val hubGames = mergedAll.filter { it.isAddedToHub && !it.isHidden }
        val favoriteGames = hubGames.filter { it.isFavorite }
        val recentGames = hubGames
            .filter { it.lastPlayedAtMs > 0L }
            .sortedByDescending { it.lastPlayedAtMs }
            .ifEmpty { hubGames.take(4) }

        val heroSlots = buildHeroSlots(hubGames, mergedAll)
        val totalPlaytimeMs = bundle.entries.sumOf { it.totalPlaytimeMs }
        val weeklyPoints = buildWeeklyPlaytime(bundle.sessions)
        val todayPlaytimeMs = weeklyPoints.lastOrNull()?.durationMs ?: 0L
        val totalSessionsCount = bundle.entries.sumOf { it.launchCount }

        HubUiState(
            isScanning = nav.isScanning,
            currentTab = nav.currentTab,
            selectedGamePackage = nav.selectedGamePackage,
            isSidePanelOpen = nav.isSidePanelOpen,
            isAddAppsSheetOpen = nav.isAddAppsSheetOpen,
            addAppsQuery = nav.addAppsQuery,
            heroAssignSlotIndex = nav.heroAssignSlotIndex,
            searchQuery = nav.searchQuery,
            libraryFilter = nav.libraryFilter,
            librarySort = nav.librarySort,
            hubGames = hubGames,
            allInstalledApps = mergedAll,
            recentGames = recentGames,
            favoriteGames = favoriteGames,
            heroSlots = heroSlots,
            sessions = bundle.sessions,
            weeklyPlaytime = weeklyPoints,
            totalPlaytimeMs = totalPlaytimeMs,
            todayPlaytimeMs = todayPlaytimeMs,
            totalSessionsCount = totalSessionsCount,
            telemetry = bundle.telemetry,
            preferences = bundle.prefs,
            isOptimizing = nav.isOptimizing,
            lastOptimizationResult = nav.lastOptimizationResult,
            statusBannerMessage = nav.statusBannerMessage
        )
    }.stateIn(
        scope = viewModelScope,
        started = SharingStarted.WhileSubscribed(5_000L),
        initialValue = HubUiState()
    )

    private fun buildHeroSlots(hubGames: List<HubGameItem>, allApps: List<HubGameItem>): List<HeroSlot> {
        val defaultBanners = listOf(
            Triple("PORTADA PRINCIPAL", "Toca para asignar tu juego destacado y lanzarlo al instante", R.drawable.img_hero_cyber_drift_1797703008043),
            Triple("DESTACADO", "Configura perfil Rendimiento y portada personalizada", R.drawable.img_cover_void_protocol_1797703008658),
            Triple("COLECCIÓN", "Agrupa tus títulos favoritos en un solo centro de mando", R.drawable.img_cover_aether_chronicles_1797703008442)
        )

        val pinned = hubGames.filter { it.isHeroPinned }.sortedByDescending { it.heroOrder }
        val pool = (pinned + hubGames.filter { !it.isHeroPinned }
            .sortedWith(compareByDescending<HubGameItem> { it.lastPlayedAtMs }.thenByDescending { it.totalPlaytimeMs }))
            .distinctBy { it.packageName }

        return defaultBanners.mapIndexed { idx, (badge, defaultSubtitle, fallbackRes) ->
            val bound = pool.getOrNull(idx)
            val title = bound?.title ?: when (idx) {
                0 -> "TU CENTRO DE JUEGO"
                1 -> "MODO RENDIMIENTO"
                else -> "BIBLIOTECA NEXUS"
            }
            val subtitle = if (bound != null) {
                val playtimeText = if (bound.totalPlaytimeMs > 0L) formatPlaytime(bound.totalPlaytimeMs) else "Listo para jugar"
                "${bound.category.label} · Perfil ${bound.profile.label} · $playtimeText"
            } else {
                if (allApps.isNotEmpty()) "$defaultSubtitle (${allApps.size} apps detectadas)" else defaultSubtitle
            }
            HeroSlot(
                slotIndex = idx,
                title = title,
                badge = if (bound?.isFavorite == true) "FAVORITO" else badge,
                subtitle = subtitle,
                fallbackArtworkRes = fallbackRes,
                boundGame = bound
            )
        }
    }

    private fun buildWeeklyPlaytime(sessions: List<GameSessionEntity>): List<DailyPlaytimePoint> {
        val dayLabels = arrayOf("D", "L", "M", "X", "J", "V", "S")
        val cal = Calendar.getInstance().apply {
            set(Calendar.HOUR_OF_DAY, 0)
            set(Calendar.MINUTE, 0)
            set(Calendar.SECOND, 0)
            set(Calendar.MILLISECOND, 0)
        }

        val todayStart = cal.timeInMillis
        val dayDurationMs = 86_400_000L
        val totals = LongArray(7)

        for (session in sessions) {
            val daysAgo = ((todayStart + dayDurationMs - 1L - session.startedAtMs) / dayDurationMs).toInt()
            if (daysAgo in 0..6) {
                val index = 6 - daysAgo
                totals[index] += session.durationMs
            }
        }

        return (0..6).map { i ->
            val dayCal = Calendar.getInstance().apply {
                timeInMillis = todayStart - ((6 - i) * dayDurationMs)
            }
            val dow = (dayCal.get(Calendar.DAY_OF_WEEK) - 1).coerceIn(0, 6)
            DailyPlaytimePoint(
                dayLabel = dayLabels[dow],
                durationMs = totals[i],
                isToday = i == 6
            )
        }
    }

    private fun startTelemetryTicker() {
        viewModelScope.launch {
            while (true) {
                telemetryFlow.value = repository.readTelemetry(currentActivityRef)
                delay(4_000L)
            }
        }
    }

    fun attachActivity(activity: Activity?) {
        currentActivityRef = activity
        refreshTelemetry()
    }

    fun refreshTelemetry() {
        telemetryFlow.value = repository.readTelemetry(currentActivityRef)
    }

    fun onHostResumed() {
        refreshTelemetry()
        val tracker = pendingLaunchSession ?: return
        pendingLaunchSession = null
        val endedAt = System.currentTimeMillis()
        if (endedAt - tracker.startedAtMs >= 1_500L) {
            viewModelScope.launch {
                repository.recordSession(
                    packageName = tracker.packageName,
                    appLabel = tracker.appLabel,
                    startedAtMs = tracker.startedAtMs,
                    endedAtMs = endedAt,
                    profileUsed = tracker.profile
                )
            }
        }
    }

    fun refreshInstalledApps() {
        viewModelScope.launch {
            navStateFlow.update { it.copy(isScanning = true) }
            val prefs = repository.preferences.first()
            val apps = repository.scanAndSyncInstalledApps(
                autoAddGames = prefs.autoDetectGames,
                defaultProfileId = prefs.defaultProfileId
            )
            installedAppsFlow.value = apps
            navStateFlow.update { it.copy(isScanning = false) }
        }
    }

    // Navigation & overlays
    fun selectTab(tab: HubTab) {
        navStateFlow.update { it.copy(currentTab = tab, selectedGamePackage = null) }
    }

    fun openGameDetail(packageName: String) {
        navStateFlow.update { it.copy(selectedGamePackage = packageName, isSidePanelOpen = false) }
    }

    fun closeGameDetail() {
        navStateFlow.update { it.copy(selectedGamePackage = null) }
    }

    fun setSidePanelOpen(open: Boolean) {
        if (open) refreshTelemetry()
        navStateFlow.update { it.copy(isSidePanelOpen = open) }
    }

    fun setAddAppsSheetOpen(open: Boolean) {
        navStateFlow.update { it.copy(isAddAppsSheetOpen = open, addAppsQuery = if (!open) "" else it.addAppsQuery) }
    }

    fun setAddAppsQuery(query: String) {
        navStateFlow.update { it.copy(addAppsQuery = query) }
    }

    fun setHeroAssignSlot(slotIndex: Int?) {
        navStateFlow.update { it.copy(heroAssignSlotIndex = slotIndex) }
    }

    fun setSearchQuery(query: String) {
        navStateFlow.update { it.copy(searchQuery = query) }
    }

    fun setLibraryFilter(filter: LibraryFilter) {
        navStateFlow.update { it.copy(libraryFilter = filter) }
    }

    fun setLibrarySort(sort: LibrarySort) {
        navStateFlow.update { it.copy(librarySort = sort) }
    }

    fun clearStatusBanner() {
        navStateFlow.update { it.copy(statusBannerMessage = null) }
    }

    private fun showBanner(message: String) {
        navStateFlow.update { it.copy(statusBannerMessage = message) }
    }

    // Launch game & track session
    fun launchGame(game: HubGameItem) {
        val prefs = uiState.value.preferences
        val shouldMute = game.muteOnLaunch ||
            (prefs.muteOnPerformanceLaunch && game.profile == PerformanceProfile.PERFORMANCE)

        if (shouldMute && !telemetryFlow.value.isMediaMuted) {
            repository.telemetryProvider.setMediaVolumeFraction(0f)
            refreshTelemetry()
        }

        val launched = repository.telemetryProvider.launchPackage(game.packageName)
        if (launched) {
            pendingLaunchSession = ActiveSessionTracker(
                packageName = game.packageName,
                appLabel = game.title,
                startedAtMs = System.currentTimeMillis(),
                profile = game.profile
            )
            viewModelScope.launch {
                repository.toggleAddedToHub(
                    packageName = game.packageName,
                    appLabel = game.title,
                    isDetectedGame = game.isDetectedGame,
                    installedAtMs = game.installedAtMs,
                    targetAdded = true
                )
            }
            showBanner("Iniciando ${game.title} · Perfil ${game.profile.label}")
        } else {
            showBanner("No se pudo abrir ${game.title}")
        }
    }

    // Library mutations
    fun toggleAppInHub(app: HubGameItem) {
        viewModelScope.launch {
            val nextAdded = !app.isAddedToHub
            repository.toggleAddedToHub(
                packageName = app.packageName,
                appLabel = app.title,
                isDetectedGame = app.isDetectedGame,
                installedAtMs = app.installedAtMs,
                targetAdded = nextAdded
            )
            showBanner(if (nextAdded) "${app.title} añadido al Hub" else "${app.title} quitado del Hub")
        }
    }

    fun assignGameToHero(app: HubGameItem) {
        viewModelScope.launch {
            repository.toggleAddedToHub(
                packageName = app.packageName,
                appLabel = app.title,
                isDetectedGame = app.isDetectedGame,
                installedAtMs = app.installedAtMs,
                targetAdded = true
            )
            if (!app.isHeroPinned) {
                repository.toggleHeroPin(app.packageName)
            }
            navStateFlow.update { it.copy(heroAssignSlotIndex = null) }
            showBanner("${app.title} fijado en portada")
        }
    }

    fun toggleFavorite(packageName: String) {
        viewModelScope.launch { repository.toggleFavorite(packageName) }
    }

    fun toggleHeroPin(packageName: String) {
        viewModelScope.launch { repository.toggleHeroPin(packageName) }
    }

    fun setHidden(packageName: String, hidden: Boolean) {
        viewModelScope.launch {
            repository.setHidden(packageName, hidden)
            if (hidden) {
                navStateFlow.update { it.copy(selectedGamePackage = null) }
                showBanner("App oculta de la biblioteca")
            }
        }
    }

    fun updateGameProfile(packageName: String, profile: PerformanceProfile) {
        viewModelScope.launch { repository.updateProfile(packageName, profile) }
    }

    fun updateGameCategory(packageName: String, category: GameCategory) {
        viewModelScope.launch { repository.updateCategory(packageName, category) }
    }

    fun updateGameMuteOnLaunch(packageName: String, mute: Boolean) {
        viewModelScope.launch { repository.updateMuteOnLaunch(packageName, mute) }
    }

    fun updateGameCoverTheme(packageName: String, theme: CoverTheme) {
        viewModelScope.launch { repository.updateCoverTheme(packageName, theme) }
    }

    fun updateGameCustomCoverUri(packageName: String, uri: String?) {
        viewModelScope.launch { repository.updateCustomCoverUri(packageName, uri) }
    }

    // System optimization actions
    fun optimizeMemory() {
        if (navStateFlow.value.isOptimizing) return
        viewModelScope.launch {
            navStateFlow.update { it.copy(isOptimizing = true) }
            val result = repository.optimizeMemory()
            refreshTelemetry()
            val msg = if (result.freedMb > 0L) {
                "Memoria optimizada: +${result.freedMb} MB disponibles"
            } else {
                "Memoria verificada: ${result.afterFreeMb} MB libres"
            }
            navStateFlow.update {
                it.copy(
                    isOptimizing = false,
                    lastOptimizationResult = result,
                    statusBannerMessage = msg
                )
            }
        }
    }

    fun toggleMute() {
        val nowMuted = repository.telemetryProvider.toggleMediaMute()
        refreshTelemetry()
        showBanner(if (nowMuted) "Audio multimedia silenciado" else "Audio multimedia activo")
    }

    fun setMediaVolume(fraction: Float) {
        repository.telemetryProvider.setMediaVolumeFraction(fraction)
        refreshTelemetry()
    }

    fun toggleDnd() {
        val toggledDirectly = repository.telemetryProvider.toggleDnd()
        refreshTelemetry()
        if (!toggledDirectly) {
            showBanner("Activa el acceso a No molestar en Ajustes")
        }
    }

    fun openDisplaySettings() = repository.telemetryProvider.openDisplaySettings()
    fun openAppInfo(packageName: String) = repository.telemetryProvider.openAppDetails(packageName)
    fun shareGame(game: HubGameItem) = repository.telemetryProvider.shareGame(
        title = game.title,
        packageName = game.packageName,
        playtimeFormatted = formatPlaytime(game.totalPlaytimeMs)
    )

    // Data & Preferences
    fun restoreAllHidden() {
        viewModelScope.launch {
            repository.restoreAllHidden()
            showBanner("Apps ocultas restauradas")
        }
    }

    fun clearSessionHistory() {
        viewModelScope.launch {
            repository.clearSessionHistory()
            showBanner("Historial de sesiones limpiado")
        }
    }

    fun setAccentPreset(id: String) {
        viewModelScope.launch { repository.setAccentPreset(id) }
    }

    fun setUseCompactGrid(enabled: Boolean) {
        viewModelScope.launch { repository.setUseCompactGrid(enabled) }
    }

    fun setShowHomeTelemetryStrip(enabled: Boolean) {
        viewModelScope.launch { repository.setShowHomeTelemetryStrip(enabled) }
    }

    fun setAutoDetectGames(enabled: Boolean) {
        viewModelScope.launch { repository.setAutoDetectGames(enabled) }
    }

    fun setMuteOnPerformanceLaunch(enabled: Boolean) {
        viewModelScope.launch { repository.setMuteOnPerformanceLaunch(enabled) }
    }

    fun setKeepScreenOn(enabled: Boolean) {
        viewModelScope.launch { repository.setKeepScreenOn(enabled) }
    }

    fun setDefaultProfile(profile: PerformanceProfile) {
        viewModelScope.launch { repository.setDefaultProfile(profile.id) }
    }

    fun setBrightnessOverride(value: Float) {
        viewModelScope.launch { repository.setBrightnessOverride(value) }
    }
}
