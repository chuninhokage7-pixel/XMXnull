package com.example

import android.graphics.Color as AndroidColor
import android.os.Bundle
import android.view.WindowManager
import androidx.activity.ComponentActivity
import androidx.activity.SystemBarStyle
import androidx.activity.compose.BackHandler
import androidx.activity.compose.setContent
import androidx.activity.enableEdgeToEdge
import androidx.compose.animation.AnimatedVisibility
import androidx.compose.animation.Crossfade
import androidx.compose.animation.fadeIn
import androidx.compose.animation.fadeOut
import androidx.compose.animation.slideInHorizontally
import androidx.compose.animation.slideOutHorizontally
import androidx.compose.foundation.background
import androidx.compose.foundation.border
import androidx.compose.foundation.clickable
import androidx.compose.foundation.interaction.MutableInteractionSource
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.BoxWithConstraints
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.WindowInsets
import androidx.compose.foundation.layout.fillMaxHeight
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.navigationBars
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.statusBars
import androidx.compose.foundation.layout.windowInsetsPadding
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.outlined.Home
import androidx.compose.material.icons.outlined.Settings
import androidx.compose.material.icons.outlined.Speed
import androidx.compose.material.icons.outlined.VideoLibrary
import androidx.compose.material.icons.rounded.Home
import androidx.compose.material.icons.rounded.Settings
import androidx.compose.material.icons.rounded.Speed
import androidx.compose.material.icons.rounded.VideoLibrary
import androidx.compose.material3.Icon
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.NavigationBar
import androidx.compose.material3.NavigationBarItem
import androidx.compose.material3.NavigationBarItemDefaults
import androidx.compose.material3.NavigationRail
import androidx.compose.material3.NavigationRailItem
import androidx.compose.material3.NavigationRailItemDefaults
import androidx.compose.material3.Scaffold
import androidx.compose.material3.Snackbar
import androidx.compose.material3.SnackbarHost
import androidx.compose.material3.SnackbarHostState
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.DisposableEffect
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.getValue
import androidx.compose.runtime.remember
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.unit.dp
import androidx.lifecycle.Lifecycle
import androidx.lifecycle.LifecycleEventObserver
import androidx.lifecycle.compose.LocalLifecycleOwner
import androidx.lifecycle.compose.collectAsStateWithLifecycle
import androidx.lifecycle.viewmodel.compose.viewModel
import com.example.data.model.HubTab
import com.example.ui.components.AddAppsBottomSheet
import com.example.ui.components.GamingSidePanel
import com.example.ui.components.NexusBrandMark
import com.example.ui.components.SidePanelEdgeHandle
import com.example.ui.screens.BoosterScreen
import com.example.ui.screens.GameDetailScreen
import com.example.ui.screens.HomeScreen
import com.example.ui.screens.LibraryScreen
import com.example.ui.screens.SettingsScreen
import com.example.ui.theme.AccentPreset
import com.example.ui.theme.BorderHairline
import com.example.ui.theme.CardElevated
import com.example.ui.theme.MyApplicationTheme
import com.example.ui.theme.SurfaceObsidian
import com.example.ui.theme.TextPrimary
import com.example.ui.theme.TextSecondary
import com.example.ui.theme.VoidBlack
import com.example.ui.viewmodel.HubUiState
import com.example.ui.viewmodel.NexusHubViewModel

class MainActivity : ComponentActivity() {
    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        enableEdgeToEdge(
            statusBarStyle = SystemBarStyle.dark(AndroidColor.TRANSPARENT),
            navigationBarStyle = SystemBarStyle.dark(AndroidColor.TRANSPARENT)
        )
        setContent {
            val viewModel: NexusHubViewModel = viewModel()
            val state by viewModel.uiState.collectAsStateWithLifecycle()
            val accentPreset = AccentPreset.fromId(state.preferences.accentPresetId)

            // Attach activity reference for Display refresh rate & window flags
            DisposableEffect(this) {
                viewModel.attachActivity(this@MainActivity)
                onDispose { viewModel.attachActivity(null) }
            }

            // Track game session durations when returning to Nexus Hub
            val lifecycleOwner = LocalLifecycleOwner.current
            DisposableEffect(lifecycleOwner) {
                val observer = LifecycleEventObserver { _, event ->
                    if (event == Lifecycle.Event.ON_RESUME) {
                        viewModel.onHostResumed()
                    }
                }
                lifecycleOwner.lifecycle.addObserver(observer)
                onDispose { lifecycleOwner.lifecycle.removeObserver(observer) }
            }

            // Apply Keep Screen On flag dynamically
            LaunchedEffect(state.preferences.keepScreenOn) {
                if (state.preferences.keepScreenOn) {
                    window.addFlags(WindowManager.LayoutParams.FLAG_KEEP_SCREEN_ON)
                } else {
                    window.clearFlags(WindowManager.LayoutParams.FLAG_KEEP_SCREEN_ON)
                }
            }

            // Apply Hub brightness override dynamically
            LaunchedEffect(state.preferences.brightnessOverride) {
                val lp = window.attributes
                lp.screenBrightness = if (state.preferences.brightnessOverride in 0.05f..1f) {
                    state.preferences.brightnessOverride
                } else {
                    WindowManager.LayoutParams.BRIGHTNESS_OVERRIDE_NONE
                }
                window.attributes = lp
            }

            MyApplicationTheme(accentPreset = accentPreset) {
                NexusHubRoot(
                    state = state,
                    viewModel = viewModel
                )
            }
        }
    }
}

@Composable
private fun NexusHubRoot(
    state: HubUiState,
    viewModel: NexusHubViewModel
) {
    val snackbarHostState = remember { SnackbarHostState() }

    LaunchedEffect(state.statusBannerMessage) {
        val msg = state.statusBannerMessage ?: return@LaunchedEffect
        snackbarHostState.showSnackbar(msg)
        viewModel.clearStatusBanner()
    }

    val selectedGame = remember(state.selectedGamePackage, state.allInstalledApps) {
        val pkg = state.selectedGamePackage ?: return@remember null
        state.allInstalledApps.firstOrNull { it.packageName == pkg }
    }

    BoxWithConstraints(
        modifier = Modifier
            .fillMaxSize()
            .background(VoidBlack)
    ) {
        val isExpanded = maxWidth >= 840.dp

        // Back closes side panel overlay if open on compact screens
        if (!isExpanded && state.isSidePanelOpen) {
            BackHandler { viewModel.setSidePanelOpen(false) }
        }

        val navContent: @Composable (Modifier) -> Unit = { contentModifier ->
            Box(modifier = contentModifier.fillMaxSize()) {
                Scaffold(
                    containerColor = VoidBlack,
                    contentWindowInsets = WindowInsets.statusBars,
                    snackbarHost = {
                        SnackbarHost(
                            hostState = snackbarHostState,
                            modifier = Modifier.padding(bottom = 12.dp)
                        ) { data ->
                            Snackbar(
                                snackbarData = data,
                                containerColor = CardElevated,
                                contentColor = TextPrimary,
                                shape = RoundedCornerShape(10.dp),
                                modifier = Modifier.border(
                                    1.dp,
                                    MaterialTheme.colorScheme.primary.copy(alpha = 0.5f),
                                    RoundedCornerShape(10.dp)
                                )
                            )
                        }
                    },
                    bottomBar = {
                        if (!isExpanded && selectedGame == null) {
                            NexusBottomNavigationBar(
                                currentTab = state.currentTab,
                                onSelectTab = viewModel::selectTab
                            )
                        }
                    }
                ) { innerPadding ->
                    Box(
                        modifier = Modifier
                            .fillMaxSize()
                            .padding(innerPadding)
                    ) {
                        if (selectedGame != null) {
                            GameDetailScreen(
                                game = selectedGame,
                                onBack = viewModel::closeGameDetail,
                                onLaunch = { viewModel.launchGame(selectedGame) },
                                onToggleFavorite = { viewModel.toggleFavorite(selectedGame.packageName) },
                                onToggleHeroPin = { viewModel.toggleHeroPin(selectedGame.packageName) },
                                onSelectProfile = { viewModel.updateGameProfile(selectedGame.packageName, it) },
                                onSelectCategory = { viewModel.updateGameCategory(selectedGame.packageName, it) },
                                onToggleMuteOnLaunch = { viewModel.updateGameMuteOnLaunch(selectedGame.packageName, it) },
                                onSelectCoverTheme = { viewModel.updateGameCoverTheme(selectedGame.packageName, it) },
                                onSelectCustomCoverUri = { viewModel.updateGameCustomCoverUri(selectedGame.packageName, it) },
                                onToggleHidden = { viewModel.setHidden(selectedGame.packageName, it) },
                                onOpenAppInfo = { viewModel.openAppInfo(selectedGame.packageName) },
                                onShare = { viewModel.shareGame(selectedGame) }
                            )
                        } else {
                            Crossfade(
                                targetState = state.currentTab,
                                label = "hub_tab_crossfade"
                            ) { tab ->
                                when (tab) {
                                    HubTab.HOME -> HomeScreen(
                                        heroSlots = state.heroSlots,
                                        recentGames = state.recentGames,
                                        hubGames = state.hubGames,
                                        totalPlaytimeMs = state.totalPlaytimeMs,
                                        telemetry = state.telemetry,
                                        showTelemetryStrip = state.preferences.showHomeTelemetryStrip,
                                        showSidePanelButton = !isExpanded,
                                        onOpenSidePanel = { viewModel.setSidePanelOpen(true) },
                                        onOpenSearch = { viewModel.selectTab(HubTab.LIBRARY) },
                                        onOpenAddApps = { viewModel.setAddAppsSheetOpen(true) },
                                        onAssignHeroSlot = { viewModel.setHeroAssignSlot(it) },
                                        onOpenLibrary = { viewModel.selectTab(HubTab.LIBRARY) },
                                        onOpenBooster = { viewModel.selectTab(HubTab.BOOSTER) },
                                        onLaunchGame = viewModel::launchGame,
                                        onOpenGameDetail = viewModel::openGameDetail,
                                        onToggleFavorite = viewModel::toggleFavorite,
                                        onToggleDnd = viewModel::toggleDnd,
                                        onToggleMute = viewModel::toggleMute
                                    )

                                    HubTab.LIBRARY -> LibraryScreen(
                                        allInstalledApps = state.allInstalledApps,
                                        searchQuery = state.searchQuery,
                                        filter = state.libraryFilter,
                                        sort = state.librarySort,
                                        useCompactList = state.preferences.useCompactGrid,
                                        showSidePanelButton = !isExpanded,
                                        onSearchChange = viewModel::setSearchQuery,
                                        onFilterChange = viewModel::setLibraryFilter,
                                        onSortChange = viewModel::setLibrarySort,
                                        onToggleViewMode = viewModel::setUseCompactGrid,
                                        onOpenAddApps = { viewModel.setAddAppsSheetOpen(true) },
                                        onOpenSidePanel = { viewModel.setSidePanelOpen(true) },
                                        onLaunchGame = viewModel::launchGame,
                                        onOpenGameDetail = viewModel::openGameDetail,
                                        onRestoreHidden = viewModel::restoreAllHidden
                                    )

                                    HubTab.BOOSTER -> BoosterScreen(
                                        telemetry = state.telemetry,
                                        preferences = state.preferences,
                                        sessions = state.sessions,
                                        totalPlaytimeMs = state.totalPlaytimeMs,
                                        isOptimizing = state.isOptimizing,
                                        lastOptimizationResult = state.lastOptimizationResult,
                                        showSidePanelButton = !isExpanded,
                                        onRefreshTelemetry = viewModel::refreshTelemetry,
                                        onOptimizeMemory = viewModel::optimizeMemory,
                                        onToggleDnd = viewModel::toggleDnd,
                                        onToggleMute = viewModel::toggleMute,
                                        onSetVolume = viewModel::setMediaVolume,
                                        onToggleKeepScreenOn = viewModel::setKeepScreenOn,
                                        onBrightnessChange = viewModel::setBrightnessOverride,
                                        onOpenDisplaySettings = viewModel::openDisplaySettings,
                                        onOpenSidePanel = { viewModel.setSidePanelOpen(true) }
                                    )

                                    HubTab.SETTINGS -> SettingsScreen(
                                        preferences = state.preferences,
                                        installedCount = state.allInstalledApps.size,
                                        hubCount = state.hubGames.size,
                                        onSelectAccent = viewModel::setAccentPreset,
                                        onToggleCompactGrid = viewModel::setUseCompactGrid,
                                        onToggleShowTelemetry = viewModel::setShowHomeTelemetryStrip,
                                        onToggleAutoDetect = viewModel::setAutoDetectGames,
                                        onToggleMuteOnPerf = viewModel::setMuteOnPerformanceLaunch,
                                        onToggleKeepScreenOn = viewModel::setKeepScreenOn,
                                        onRescanApps = viewModel::refreshInstalledApps,
                                        onRestoreHidden = viewModel::restoreAllHidden,
                                        onClearHistory = viewModel::clearSessionHistory
                                    )
                                }
                            }
                        }
                    }
                }

                // Samsung Gaming Hub–style persistent edge handle on compact screens
                if (!isExpanded && !state.isSidePanelOpen) {
                    SidePanelEdgeHandle(
                        onClick = { viewModel.setSidePanelOpen(true) },
                        modifier = Modifier
                            .align(Alignment.CenterEnd)
                            .padding(bottom = 24.dp)
                    )
                }
            }
        }

        if (isExpanded) {
            // Canonical tablet/foldable layout: Left NavigationRail + Main Stage + Right Docked Side Panel
            Row(modifier = Modifier.fillMaxSize()) {
                NexusNavigationRail(
                    currentTab = state.currentTab,
                    onSelectTab = viewModel::selectTab
                )
                navContent(Modifier.weight(1f))
                GamingSidePanel(
                    totalPlaytimeMs = state.totalPlaytimeMs,
                    todayPlaytimeMs = state.todayPlaytimeMs,
                    totalSessionsCount = state.totalSessionsCount,
                    weeklyPlaytime = state.weeklyPlaytime,
                    recentGames = state.recentGames,
                    telemetry = state.telemetry,
                    preferences = state.preferences,
                    isOptimizing = state.isOptimizing,
                    lastOptimizationResult = state.lastOptimizationResult,
                    isPersistentDocked = true,
                    onClose = {},
                    onLaunchGame = viewModel::launchGame,
                    onOpenGameDetail = viewModel::openGameDetail,
                    onOpenAddApps = { viewModel.setAddAppsSheetOpen(true) },
                    onOptimizeMemory = viewModel::optimizeMemory,
                    onSelectDefaultProfile = viewModel::setDefaultProfile,
                    onToggleMute = viewModel::toggleMute,
                    onSetVolume = viewModel::setMediaVolume,
                    onToggleDnd = viewModel::toggleDnd,
                    onToggleKeepScreenOn = viewModel::setKeepScreenOn,
                    onBrightnessChange = viewModel::setBrightnessOverride,
                    onOpenDisplaySettings = viewModel::openDisplaySettings
                )
            }
        } else {
            // Handheld layout with sliding Samsung Gaming Hub side panel overlay
            navContent(Modifier.fillMaxSize())

            AnimatedVisibility(
                visible = state.isSidePanelOpen,
                enter = fadeIn(),
                exit = fadeOut()
            ) {
                Box(
                    modifier = Modifier
                        .fillMaxSize()
                        .background(Color.Black.copy(alpha = 0.62f))
                        .clickable(
                            interactionSource = remember { MutableInteractionSource() },
                            indication = null,
                            onClick = { viewModel.setSidePanelOpen(false) }
                        )
                )
            }

            AnimatedVisibility(
                visible = state.isSidePanelOpen,
                enter = slideInHorizontally(initialOffsetX = { it }),
                exit = slideOutHorizontally(targetOffsetX = { it }),
                modifier = Modifier.align(Alignment.CenterEnd)
            ) {
                GamingSidePanel(
                    totalPlaytimeMs = state.totalPlaytimeMs,
                    todayPlaytimeMs = state.todayPlaytimeMs,
                    totalSessionsCount = state.totalSessionsCount,
                    weeklyPlaytime = state.weeklyPlaytime,
                    recentGames = state.recentGames,
                    telemetry = state.telemetry,
                    preferences = state.preferences,
                    isOptimizing = state.isOptimizing,
                    lastOptimizationResult = state.lastOptimizationResult,
                    isPersistentDocked = false,
                    onClose = { viewModel.setSidePanelOpen(false) },
                    onLaunchGame = { game ->
                        viewModel.setSidePanelOpen(false)
                        viewModel.launchGame(game)
                    },
                    onOpenGameDetail = viewModel::openGameDetail,
                    onOpenAddApps = {
                        viewModel.setSidePanelOpen(false)
                        viewModel.setAddAppsSheetOpen(true)
                    },
                    onOptimizeMemory = viewModel::optimizeMemory,
                    onSelectDefaultProfile = viewModel::setDefaultProfile,
                    onToggleMute = viewModel::toggleMute,
                    onSetVolume = viewModel::setMediaVolume,
                    onToggleDnd = viewModel::toggleDnd,
                    onToggleKeepScreenOn = viewModel::setKeepScreenOn,
                    onBrightnessChange = viewModel::setBrightnessOverride,
                    onOpenDisplaySettings = viewModel::openDisplaySettings
                )
            }
        }

        // Modal Bottom Sheet: Add apps to Hub OR Assign Hero slot
        if (state.isAddAppsSheetOpen || state.heroAssignSlotIndex != null) {
            val isHeroMode = state.heroAssignSlotIndex != null
            AddAppsBottomSheet(
                title = if (isHeroMode) "Asignar a portada" else "Añadir apps al Hub",
                subtitle = if (isHeroMode) {
                    "Elige una app o juego instalado para destacarlo en el carrusel principal."
                } else {
                    "Marca las apps o juegos que quieres lanzar desde Nexus Hub."
                },
                apps = state.allInstalledApps,
                query = state.addAppsQuery,
                isHeroAssignMode = isHeroMode,
                onQueryChange = viewModel::setAddAppsQuery,
                onDismiss = {
                    viewModel.setAddAppsSheetOpen(false)
                    viewModel.setHeroAssignSlot(null)
                },
                onSelectApp = { app ->
                    if (isHeroMode) {
                        viewModel.assignGameToHero(app)
                    } else {
                        viewModel.toggleAppInHub(app)
                    }
                }
            )
        }
    }
}

@Composable
private fun NexusBottomNavigationBar(
    currentTab: HubTab,
    onSelectTab: (HubTab) -> Unit
) {
    val accent = MaterialTheme.colorScheme.primary
    NavigationBar(
        containerColor = SurfaceObsidian,
        contentColor = TextPrimary,
        tonalElevation = 0.dp,
        windowInsets = WindowInsets.navigationBars,
        modifier = Modifier.border(width = 1.dp, color = BorderHairline.copy(alpha = 0.6f))
    ) {
        HubTab.entries.forEach { tab ->
            val selected = tab == currentTab
            val icon = when (tab) {
                HubTab.HOME -> if (selected) Icons.Rounded.Home else Icons.Outlined.Home
                HubTab.LIBRARY -> if (selected) Icons.Rounded.VideoLibrary else Icons.Outlined.VideoLibrary
                HubTab.BOOSTER -> if (selected) Icons.Rounded.Speed else Icons.Outlined.Speed
                HubTab.SETTINGS -> if (selected) Icons.Rounded.Settings else Icons.Outlined.Settings
            }
            NavigationBarItem(
                selected = selected,
                onClick = { onSelectTab(tab) },
                icon = {
                    Icon(
                        imageVector = icon,
                        contentDescription = tab.label,
                        modifier = Modifier.size(22.dp)
                    )
                },
                label = {
                    Text(
                        text = tab.label,
                        style = MaterialTheme.typography.labelSmall,
                        maxLines = 1
                    )
                },
                colors = NavigationBarItemDefaults.colors(
                    selectedIconColor = accent,
                    selectedTextColor = accent,
                    indicatorColor = accent.copy(alpha = 0.16f),
                    unselectedIconColor = TextSecondary,
                    unselectedTextColor = TextSecondary
                ),
                modifier = Modifier.testTag("nav_tab_${tab.name.lowercase()}")
            )
        }
    }
}

@Composable
private fun NexusNavigationRail(
    currentTab: HubTab,
    onSelectTab: (HubTab) -> Unit
) {
    val accent = MaterialTheme.colorScheme.primary
    NavigationRail(
        containerColor = SurfaceObsidian,
        contentColor = TextPrimary,
        windowInsets = WindowInsets.statusBars,
        modifier = Modifier
            .fillMaxHeight()
            .border(width = 1.dp, color = BorderHairline.copy(alpha = 0.6f))
    ) {
        Spacer(modifier = Modifier.height(14.dp))
        NexusBrandMark(modifier = Modifier.size(30.dp))
        Spacer(modifier = Modifier.height(24.dp))
        HubTab.entries.forEach { tab ->
            val selected = tab == currentTab
            val icon = when (tab) {
                HubTab.HOME -> if (selected) Icons.Rounded.Home else Icons.Outlined.Home
                HubTab.LIBRARY -> if (selected) Icons.Rounded.VideoLibrary else Icons.Outlined.VideoLibrary
                HubTab.BOOSTER -> if (selected) Icons.Rounded.Speed else Icons.Outlined.Speed
                HubTab.SETTINGS -> if (selected) Icons.Rounded.Settings else Icons.Outlined.Settings
            }
            NavigationRailItem(
                selected = selected,
                onClick = { onSelectTab(tab) },
                icon = { Icon(imageVector = icon, contentDescription = tab.label) },
                label = { Text(text = tab.label, style = MaterialTheme.typography.labelSmall) },
                colors = NavigationRailItemDefaults.colors(
                    selectedIconColor = accent,
                    selectedTextColor = accent,
                    indicatorColor = accent.copy(alpha = 0.16f),
                    unselectedIconColor = TextSecondary,
                    unselectedTextColor = TextSecondary
                )
            )
        }
    }
}
