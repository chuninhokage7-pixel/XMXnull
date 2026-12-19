package com.example.ui.components

import androidx.compose.foundation.Canvas
import androidx.compose.foundation.background
import androidx.compose.foundation.border
import androidx.compose.foundation.clickable
import androidx.compose.foundation.interaction.MutableInteractionSource
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.PaddingValues
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.WindowInsets
import androidx.compose.foundation.layout.fillMaxHeight
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.navigationBars
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.statusBars
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.layout.windowInsetsPadding
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.foundation.verticalScroll
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.rounded.Add
import androidx.compose.material.icons.rounded.BatteryChargingFull
import androidx.compose.material.icons.rounded.BatteryStd
import androidx.compose.material.icons.rounded.Bolt
import androidx.compose.material.icons.rounded.BrightnessMedium
import androidx.compose.material.icons.rounded.Close
import androidx.compose.material.icons.rounded.DoNotDisturbOff
import androidx.compose.material.icons.rounded.DoNotDisturbOn
import androidx.compose.material.icons.rounded.GraphicEq
import androidx.compose.material.icons.rounded.Memory
import androidx.compose.material.icons.rounded.PlayArrow
import androidx.compose.material.icons.rounded.Schedule
import androidx.compose.material.icons.rounded.ScreenLockPortrait
import androidx.compose.material.icons.rounded.SettingsBrightness
import androidx.compose.material.icons.rounded.Speed
import androidx.compose.material.icons.rounded.Storage
import androidx.compose.material.icons.rounded.Thermostat
import androidx.compose.material.icons.rounded.Tune
import androidx.compose.material.icons.rounded.VolumeOff
import androidx.compose.material.icons.rounded.VolumeUp
import androidx.compose.material3.Button
import androidx.compose.material3.ButtonDefaults
import androidx.compose.material3.CircularProgressIndicator
import androidx.compose.material3.HorizontalDivider
import androidx.compose.material3.Icon
import androidx.compose.material3.IconButton
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Slider
import androidx.compose.material3.SliderDefaults
import androidx.compose.material3.Surface
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.remember
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.geometry.CornerRadius
import androidx.compose.ui.geometry.Offset
import androidx.compose.ui.geometry.Size
import androidx.compose.ui.graphics.Brush
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.vector.ImageVector
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.semantics.Role
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import com.example.data.model.DailyPlaytimePoint
import com.example.data.model.DeviceTelemetry
import com.example.data.model.HubGameItem
import com.example.data.model.HubPreferences
import com.example.data.model.PerformanceProfile
import com.example.data.model.formatPlaytime
import com.example.data.model.formatPlaytimeSplit
import com.example.data.model.formatRelativeTime
import com.example.data.system.MemoryOptimizationResult
import com.example.ui.theme.AccentAmber
import com.example.ui.theme.AccentCoral
import com.example.ui.theme.AccentEmerald
import com.example.ui.theme.BorderHairline
import com.example.ui.theme.CardElevated
import com.example.ui.theme.CardGraphite
import com.example.ui.theme.PanelObsidian
import com.example.ui.theme.TextPrimary
import com.example.ui.theme.TextSecondary
import com.example.ui.theme.TextTertiary
import java.text.SimpleDateFormat
import java.util.Date
import java.util.Locale

/**
 * Samsung Gaming Hub–style edge handle docked on the right border so the user can slide open
 * the quick panel from any screen with one tap.
 */
@Composable
fun SidePanelEdgeHandle(
    onClick: () -> Unit,
    modifier: Modifier = Modifier
) {
    val accent = MaterialTheme.colorScheme.primary
    Box(
        modifier = modifier
            .width(48.dp)
            .height(92.dp)
            .clickable(
                interactionSource = remember { MutableInteractionSource() },
                indication = null,
                role = Role.Button,
                onClick = onClick
            )
            .testTag("side_panel_edge_handle"),
        contentAlignment = Alignment.CenterEnd
    ) {
        Box(
            modifier = Modifier
                .width(8.dp)
                .height(64.dp)
                .clip(RoundedCornerShape(topStart = 8.dp, bottomStart = 8.dp))
                .background(
                    Brush.verticalGradient(
                        listOf(accent.copy(alpha = 0.85f), accent.copy(alpha = 0.35f))
                    )
                )
                .border(
                    width = 1.dp,
                    color = accent.copy(alpha = 0.9f),
                    shape = RoundedCornerShape(topStart = 8.dp, bottomStart = 8.dp)
                )
        )
    }
}

/**
 * Samsung Gaming Hub–inspired side panel featuring:
 * 1) Total playtime KPI + 7-day activity mini chart
 * 2) Recent quick-launch game shortcuts
 * 3) Real device optimization tools (RAM, temp, storage, mode selector, DND, mute, brightness)
 */
@Composable
fun GamingSidePanel(
    totalPlaytimeMs: Long,
    todayPlaytimeMs: Long,
    totalSessionsCount: Int,
    weeklyPlaytime: List<DailyPlaytimePoint>,
    recentGames: List<HubGameItem>,
    telemetry: DeviceTelemetry,
    preferences: HubPreferences,
    isOptimizing: Boolean,
    lastOptimizationResult: MemoryOptimizationResult?,
    isPersistentDocked: Boolean,
    onClose: () -> Unit,
    onLaunchGame: (HubGameItem) -> Unit,
    onOpenGameDetail: (String) -> Unit,
    onOpenAddApps: () -> Unit,
    onOptimizeMemory: () -> Unit,
    onSelectDefaultProfile: (PerformanceProfile) -> Unit,
    onToggleMute: () -> Unit,
    onSetVolume: (Float) -> Unit,
    onToggleDnd: () -> Unit,
    onToggleKeepScreenOn: (Boolean) -> Unit,
    onBrightnessChange: (Float) -> Unit,
    onOpenDisplaySettings: () -> Unit,
    modifier: Modifier = Modifier
) {
    val accent = MaterialTheme.colorScheme.primary
    val timeText = remember(telemetry.updatedAtMs) {
        SimpleDateFormat("HH:mm", Locale.getDefault()).format(Date())
    }
    val (majorVal, minorVal) = formatPlaytimeSplit(totalPlaytimeMs)
    val defaultProfile = PerformanceProfile.fromId(preferences.defaultProfileId)

    Surface(
        modifier = modifier
            .fillMaxHeight()
            .then(if (isPersistentDocked) Modifier.width(320.dp) else Modifier.width(316.dp)),
        color = PanelObsidian.copy(alpha = if (isPersistentDocked) 1f else 0.97f),
        tonalElevation = 8.dp
    ) {
        Row(modifier = Modifier.fillMaxSize()) {
            // Crisp vertical edge accent border inspired by Samsung Gaming Hub side panel
            Box(
                modifier = Modifier
                    .width(2.dp)
                    .fillMaxHeight()
                    .background(
                        Brush.verticalGradient(
                            colors = listOf(
                                accent.copy(alpha = 0.85f),
                                accent.copy(alpha = 0.25f),
                                BorderHairline
                            )
                        )
                    )
            )

            Column(
                modifier = Modifier
                    .weight(1f)
                    .fillMaxHeight()
                    .windowInsetsPadding(WindowInsets.statusBars)
                    .windowInsetsPadding(WindowInsets.navigationBars)
                    .verticalScroll(rememberScrollState())
                    .padding(horizontal = 16.dp, vertical = 14.dp),
                verticalArrangement = Arrangement.spacedBy(16.dp)
            ) {
                // Header
                Row(
                    modifier = Modifier.fillMaxWidth(),
                    verticalAlignment = Alignment.CenterVertically,
                    horizontalArrangement = Arrangement.SpaceBetween
                ) {
                    Row(verticalAlignment = Alignment.CenterVertically) {
                        NexusBrandMark(modifier = Modifier.size(22.dp))
                        Spacer(modifier = Modifier.width(8.dp))
                        Column {
                            Text(
                                text = "PANEL RÁPIDO",
                                style = MaterialTheme.typography.headlineSmall.copy(fontSize = 17.sp),
                                color = TextPrimary
                            )
                            Row(
                                verticalAlignment = Alignment.CenterVertically,
                                horizontalArrangement = Arrangement.spacedBy(6.dp)
                            ) {
                                Text(
                                    text = timeText,
                                    style = MaterialTheme.typography.labelSmall,
                                    color = accent
                                )
                                Text(
                                    text = "·",
                                    style = MaterialTheme.typography.labelSmall,
                                    color = TextTertiary
                                )
                                Icon(
                                    imageVector = if (telemetry.isCharging) {
                                        Icons.Rounded.BatteryChargingFull
                                    } else {
                                        Icons.Rounded.BatteryStd
                                    },
                                    contentDescription = "Batería",
                                    tint = if (telemetry.isCharging) AccentEmerald else TextSecondary,
                                    modifier = Modifier.size(12.dp)
                                )
                                Text(
                                    text = "${telemetry.batteryPercent}%",
                                    style = MaterialTheme.typography.labelSmall,
                                    color = TextSecondary
                                )
                            }
                        }
                    }

                    if (!isPersistentDocked) {
                        IconButton(
                            onClick = onClose,
                            modifier = Modifier.testTag("side_panel_close_button")
                        ) {
                            Icon(
                                imageVector = Icons.Rounded.Close,
                                contentDescription = "Cerrar panel lateral",
                                tint = TextSecondary,
                                modifier = Modifier.size(22.dp)
                            )
                        }
                    }
                }

                // 1. TOTAL PLAYTIME CARD + 7-DAY MINI CHART
                Column(
                    modifier = Modifier
                        .fillMaxWidth()
                        .clip(RoundedCornerShape(12.dp))
                        .background(
                            Brush.linearGradient(
                                colors = listOf(
                                    accent.copy(alpha = 0.16f),
                                    CardGraphite
                                )
                            )
                        )
                        .border(1.dp, accent.copy(alpha = 0.28f), RoundedCornerShape(12.dp))
                        .padding(14.dp)
                        .testTag("side_panel_playtime_card"),
                    verticalArrangement = Arrangement.spacedBy(10.dp)
                ) {
                    Row(
                        modifier = Modifier.fillMaxWidth(),
                        horizontalArrangement = Arrangement.SpaceBetween,
                        verticalAlignment = Alignment.CenterVertically
                    ) {
                        Row(verticalAlignment = Alignment.CenterVertically) {
                            Icon(
                                imageVector = Icons.Rounded.Schedule,
                                contentDescription = null,
                                tint = accent,
                                modifier = Modifier.size(14.dp)
                            )
                            Spacer(modifier = Modifier.width(6.dp))
                            Text(
                                text = "TIEMPO TOTAL DE JUEGO",
                                style = MaterialTheme.typography.labelSmall,
                                color = accent
                            )
                        }
                        Box(
                            modifier = Modifier
                                .clip(RoundedCornerShape(4.dp))
                                .background(Color.Black.copy(alpha = 0.3f))
                                .padding(horizontal = 6.dp, vertical = 2.dp)
                        ) {
                            Text(
                                text = "$totalSessionsCount ses.",
                                style = MaterialTheme.typography.labelSmall,
                                color = TextSecondary
                            )
                        }
                    }

                    Row(
                        modifier = Modifier.fillMaxWidth(),
                        horizontalArrangement = Arrangement.SpaceBetween,
                        verticalAlignment = Alignment.Bottom
                    ) {
                        Row(verticalAlignment = Alignment.Bottom) {
                            Text(
                                text = majorVal,
                                style = MaterialTheme.typography.displayMedium.copy(
                                    fontSize = 36.sp,
                                    lineHeight = 36.sp
                                ),
                                color = TextPrimary
                            )
                            Spacer(modifier = Modifier.width(4.dp))
                            Text(
                                text = minorVal,
                                style = MaterialTheme.typography.titleMedium,
                                color = TextSecondary,
                                modifier = Modifier.padding(bottom = 5.dp)
                            )
                        }
                        Column(horizontalAlignment = Alignment.End) {
                            Text(
                                text = "HOY",
                                style = MaterialTheme.typography.labelSmall,
                                color = TextTertiary
                            )
                            Text(
                                text = formatPlaytime(todayPlaytimeMs),
                                style = MaterialTheme.typography.labelMedium,
                                color = AccentEmerald
                            )
                        }
                    }

                    // 7-day mini activity bar chart
                    WeeklyPlaytimeMiniChart(
                        points = weeklyPlaytime,
                        accentColor = accent,
                        modifier = Modifier
                            .fillMaxWidth()
                            .height(54.dp)
                    )
                }

                // 2. RECENT SHORTCUTS
                Column(verticalArrangement = Arrangement.spacedBy(8.dp)) {
                    Row(
                        modifier = Modifier.fillMaxWidth(),
                        verticalAlignment = Alignment.CenterVertically,
                        horizontalArrangement = Arrangement.SpaceBetween
                    ) {
                        Text(
                            text = "ACCESOS RECIENTES",
                            style = MaterialTheme.typography.labelSmall,
                            color = TextSecondary
                        )
                        Text(
                            text = "AÑADIR",
                            style = MaterialTheme.typography.labelSmall,
                            color = accent,
                            modifier = Modifier
                                .clip(RoundedCornerShape(4.dp))
                                .clickable(onClick = onOpenAddApps)
                                .padding(horizontal = 6.dp, vertical = 4.dp)
                        )
                    }

                    if (recentGames.isEmpty()) {
                        Row(
                            modifier = Modifier
                                .fillMaxWidth()
                                .clip(RoundedCornerShape(10.dp))
                                .background(CardGraphite)
                                .border(1.dp, BorderHairline, RoundedCornerShape(10.dp))
                                .clickable(onClick = onOpenAddApps)
                                .padding(12.dp),
                            verticalAlignment = Alignment.CenterVertically
                        ) {
                            Box(
                                modifier = Modifier
                                    .size(38.dp)
                                    .clip(RoundedCornerShape(8.dp))
                                    .background(accent.copy(alpha = 0.16f)),
                                contentAlignment = Alignment.Center
                            ) {
                                Icon(
                                    imageVector = Icons.Rounded.Add,
                                    contentDescription = "Añadir app",
                                    tint = accent,
                                    modifier = Modifier.size(20.dp)
                                )
                            }
                            Spacer(modifier = Modifier.width(12.dp))
                            Column(modifier = Modifier.weight(1f)) {
                                Text(
                                    text = "Agrega tus juegos",
                                    style = MaterialTheme.typography.titleSmall,
                                    color = TextPrimary
                                )
                                Text(
                                    text = "Toca para crear accesos directos",
                                    style = MaterialTheme.typography.bodySmall,
                                    color = TextSecondary
                                )
                            }
                        }
                    } else {
                        recentGames.take(4).forEach { game ->
                            SidePanelShortcutRow(
                                game = game,
                                onLaunch = { onLaunchGame(game) },
                                onOpenDetail = { onOpenGameDetail(game.packageName) }
                            )
                        }
                    }
                }

                HorizontalDivider(color = BorderHairline.copy(alpha = 0.7f))

                // 3. SYSTEM OPTIMIZATION TOOLS
                Column(verticalArrangement = Arrangement.spacedBy(10.dp)) {
                    Row(
                        modifier = Modifier.fillMaxWidth(),
                        verticalAlignment = Alignment.CenterVertically,
                        horizontalArrangement = Arrangement.SpaceBetween
                    ) {
                        Text(
                            text = "OPTIMIZACIÓN DEL SISTEMA",
                            style = MaterialTheme.typography.labelSmall,
                            color = TextSecondary
                        )
                        Box(
                            modifier = Modifier
                                .clip(RoundedCornerShape(4.dp))
                                .background(CardElevated)
                                .padding(horizontal = 6.dp, vertical = 2.dp)
                        ) {
                            Text(
                                text = "${telemetry.refreshRateHz} Hz",
                                style = MaterialTheme.typography.labelSmall,
                                color = accent
                            )
                        }
                    }

                    // Live compact resource bars
                    Row(
                        modifier = Modifier.fillMaxWidth(),
                        horizontalArrangement = Arrangement.spacedBy(8.dp)
                    ) {
                        MiniMetricTile(
                            icon = Icons.Rounded.Memory,
                            label = "RAM",
                            value = "${(telemetry.ramUsedFraction * 100).toInt()}%",
                            subValue = String.format(Locale.getDefault(), "%.1f GB", telemetry.ramFreeGb),
                            progress = telemetry.ramUsedFraction,
                            accentColor = if (telemetry.ramUsedFraction > 0.85f) AccentCoral else accent,
                            modifier = Modifier.weight(1f)
                        )
                        MiniMetricTile(
                            icon = Icons.Rounded.Thermostat,
                            label = "TEMP",
                            value = if (telemetry.batteryTempCelsius > 0f) {
                                String.format(Locale.getDefault(), "%.0f°C", telemetry.batteryTempCelsius)
                            } else {
                                "OK"
                            },
                            subValue = telemetry.thermalStatus,
                            progress = ((telemetry.batteryTempCelsius - 20f) / 30f).coerceIn(0.1f, 1f),
                            accentColor = thermalAccentColor(telemetry.batteryTempCelsius),
                            modifier = Modifier.weight(1f)
                        )
                        MiniMetricTile(
                            icon = Icons.Rounded.Storage,
                            label = "ESPACIO",
                            value = String.format(Locale.getDefault(), "%.0f GB", telemetry.storageFreeGb),
                            subValue = "libre",
                            progress = telemetry.storageUsedFraction,
                            accentColor = AccentEmerald,
                            modifier = Modifier.weight(1f)
                        )
                    }

                    // Optimize RAM action button
                    Button(
                        onClick = onOptimizeMemory,
                        enabled = !isOptimizing,
                        modifier = Modifier
                            .fillMaxWidth()
                            .height(48.dp)
                            .testTag("side_panel_optimize_button"),
                        shape = RoundedCornerShape(8.dp),
                        colors = ButtonDefaults.buttonColors(
                            containerColor = accent,
                            contentColor = Color(0xFF050A10)
                        ),
                        contentPadding = PaddingValues(horizontal = 14.dp)
                    ) {
                        if (isOptimizing) {
                            CircularProgressIndicator(
                                modifier = Modifier.size(18.dp),
                                strokeWidth = 2.dp,
                                color = Color(0xFF050A10)
                            )
                            Spacer(modifier = Modifier.width(8.dp))
                            Text(
                                text = "OPTIMIZANDO…",
                                style = MaterialTheme.typography.labelLarge
                            )
                        } else {
                            Icon(
                                imageVector = Icons.Rounded.Bolt,
                                contentDescription = null,
                                modifier = Modifier.size(18.dp)
                            )
                            Spacer(modifier = Modifier.width(6.dp))
                            Text(
                                text = "OPTIMIZAR MEMORIA",
                                style = MaterialTheme.typography.labelLarge
                            )
                        }
                    }

                    if (lastOptimizationResult != null) {
                        val optText = if (lastOptimizationResult.freedMb > 0L) {
                            "Último ajuste: +${lastOptimizationResult.freedMb} MB liberados · ${lastOptimizationResult.afterFreeMb} MB libres"
                        } else {
                            "Memoria estable · ${lastOptimizationResult.afterFreeMb} MB disponibles"
                        }
                        Text(
                            text = optText,
                            style = MaterialTheme.typography.bodySmall,
                            color = AccentEmerald,
                            maxLines = 2
                        )
                    }

                    // Performance Mode Selector (Eco / Balanced / Max)
                    Row(
                        modifier = Modifier
                            .fillMaxWidth()
                            .clip(RoundedCornerShape(8.dp))
                            .background(CardGraphite)
                            .border(1.dp, BorderHairline, RoundedCornerShape(8.dp))
                            .padding(3.dp),
                        horizontalArrangement = Arrangement.spacedBy(3.dp)
                    ) {
                        PerformanceProfile.entries.forEach { profile ->
                            val isSelected = profile == defaultProfile
                            val pColor = profileAccentColor(profile)
                            Box(
                                modifier = Modifier
                                    .weight(1f)
                                    .height(48.dp)
                                    .clip(RoundedCornerShape(6.dp))
                                    .background(if (isSelected) pColor.copy(alpha = 0.22f) else Color.Transparent)
                                    .border(
                                        width = if (isSelected) 1.dp else 0.dp,
                                        color = if (isSelected) pColor else Color.Transparent,
                                        shape = RoundedCornerShape(6.dp)
                                    )
                                    .clickable { onSelectDefaultProfile(profile) }
                                    .testTag("panel_profile_${profile.id}"),
                                contentAlignment = Alignment.Center
                            ) {
                                Column(horizontalAlignment = Alignment.CenterHorizontally) {
                                    Icon(
                                        imageVector = when (profile) {
                                            PerformanceProfile.ECO -> Icons.Rounded.GraphicEq
                                            PerformanceProfile.BALANCED -> Icons.Rounded.Tune
                                            PerformanceProfile.PERFORMANCE -> Icons.Rounded.Speed
                                        },
                                        contentDescription = profile.label,
                                        tint = if (isSelected) pColor else TextSecondary,
                                        modifier = Modifier.size(16.dp)
                                    )
                                    Text(
                                        text = profile.shortLabel,
                                        style = MaterialTheme.typography.labelSmall,
                                        color = if (isSelected) pColor else TextSecondary,
                                        fontWeight = if (isSelected) FontWeight.Bold else FontWeight.Medium
                                    )
                                }
                            }
                        }
                    }

                    // Quick Toggles 2x2
                    Row(
                        modifier = Modifier.fillMaxWidth(),
                        horizontalArrangement = Arrangement.spacedBy(8.dp)
                    ) {
                        SidePanelQuickToggle(
                            icon = if (telemetry.isDndEnabled) Icons.Rounded.DoNotDisturbOn else Icons.Rounded.DoNotDisturbOff,
                            label = "No molestar",
                            active = telemetry.isDndEnabled,
                            activeColor = AccentCoral,
                            onClick = onToggleDnd,
                            modifier = Modifier
                                .weight(1f)
                                .testTag("panel_toggle_dnd")
                        )
                        SidePanelQuickToggle(
                            icon = if (telemetry.isMediaMuted) Icons.Rounded.VolumeOff else Icons.Rounded.VolumeUp,
                            label = if (telemetry.isMediaMuted) "Silenciado" else "Audio activo",
                            active = telemetry.isMediaMuted,
                            activeColor = AccentAmber,
                            onClick = onToggleMute,
                            modifier = Modifier
                                .weight(1f)
                                .testTag("panel_toggle_mute")
                        )
                    }
                    Row(
                        modifier = Modifier.fillMaxWidth(),
                        horizontalArrangement = Arrangement.spacedBy(8.dp)
                    ) {
                        SidePanelQuickToggle(
                            icon = Icons.Rounded.ScreenLockPortrait,
                            label = "Pantalla activa",
                            active = preferences.keepScreenOn,
                            activeColor = accent,
                            onClick = { onToggleKeepScreenOn(!preferences.keepScreenOn) },
                            modifier = Modifier
                                .weight(1f)
                                .testTag("panel_toggle_awake")
                        )
                        SidePanelQuickToggle(
                            icon = Icons.Rounded.SettingsBrightness,
                            label = "Pantalla sist.",
                            active = false,
                            activeColor = accent,
                            onClick = onOpenDisplaySettings,
                            modifier = Modifier
                                .weight(1f)
                                .testTag("panel_open_display")
                        )
                    }

                    // Compact Volume & Brightness sliders
                    Column(
                        modifier = Modifier
                            .fillMaxWidth()
                            .clip(RoundedCornerShape(10.dp))
                            .background(CardGraphite)
                            .border(1.dp, BorderHairline, RoundedCornerShape(10.dp))
                            .padding(horizontal = 12.dp, vertical = 10.dp),
                        verticalArrangement = Arrangement.spacedBy(4.dp)
                    ) {
                        Row(
                            verticalAlignment = Alignment.CenterVertically,
                            modifier = Modifier.fillMaxWidth()
                        ) {
                            Icon(
                                imageVector = if (telemetry.isMediaMuted) Icons.Rounded.VolumeOff else Icons.Rounded.VolumeUp,
                                contentDescription = "Volumen",
                                tint = TextSecondary,
                                modifier = Modifier.size(16.dp)
                            )
                            Spacer(modifier = Modifier.width(8.dp))
                            Slider(
                                value = telemetry.mediaVolumeFraction,
                                onValueChange = onSetVolume,
                                modifier = Modifier.weight(1f),
                                colors = SliderDefaults.colors(
                                    thumbColor = accent,
                                    activeTrackColor = accent,
                                    inactiveTrackColor = CardElevated
                                )
                            )
                            Text(
                                text = "${(telemetry.mediaVolumeFraction * 100).toInt()}%",
                                style = MaterialTheme.typography.labelSmall,
                                color = TextSecondary,
                                modifier = Modifier.width(34.dp)
                            )
                        }

                        val currentBrightness = if (preferences.brightnessOverride in 0.05f..1f) {
                            preferences.brightnessOverride
                        } else {
                            0.6f
                        }
                        Row(
                            verticalAlignment = Alignment.CenterVertically,
                            modifier = Modifier.fillMaxWidth()
                        ) {
                            Icon(
                                imageVector = Icons.Rounded.BrightnessMedium,
                                contentDescription = "Brillo",
                                tint = TextSecondary,
                                modifier = Modifier.size(16.dp)
                            )
                            Spacer(modifier = Modifier.width(8.dp))
                            Slider(
                                value = currentBrightness,
                                valueRange = 0.1f..1f,
                                onValueChange = onBrightnessChange,
                                modifier = Modifier.weight(1f),
                                colors = SliderDefaults.colors(
                                    thumbColor = AccentAmber,
                                    activeTrackColor = AccentAmber,
                                    inactiveTrackColor = CardElevated
                                )
                            )
                            Text(
                                text = if (preferences.brightnessOverride < 0f) "Auto" else "${(currentBrightness * 100).toInt()}%",
                                style = MaterialTheme.typography.labelSmall,
                                color = TextSecondary,
                                modifier = Modifier.width(34.dp)
                            )
                        }
                    }
                }
            }
        }
    }
}

@Composable
private fun WeeklyPlaytimeMiniChart(
    points: List<DailyPlaytimePoint>,
    accentColor: Color,
    modifier: Modifier = Modifier
) {
    val maxDuration = remember(points) {
        (points.maxOfOrNull { it.durationMs } ?: 0L).coerceAtLeast(60_000L)
    }

    Column(modifier = modifier) {
        Canvas(
            modifier = Modifier
                .fillMaxWidth()
                .weight(1f)
        ) {
            if (points.isEmpty()) return@Canvas
            val count = points.size
            val slotW = size.width / count
            val barW = slotW * 0.56f
            val minBarH = 6f

            points.forEachIndexed { idx, pt ->
                val ratio = (pt.durationMs.toFloat() / maxDuration.toFloat()).coerceIn(0f, 1f)
                val barH = if (pt.durationMs > 0L) (size.height * ratio).coerceAtLeast(minBarH * 2f) else minBarH
                val x = idx * slotW + (slotW - barW) / 2f
                val y = size.height - barH
                drawRoundRect(
                    color = when {
                        pt.isToday && pt.durationMs > 0L -> accentColor
                        pt.durationMs > 0L -> accentColor.copy(alpha = 0.55f)
                        else -> Color.White.copy(alpha = 0.10f)
                    },
                    topLeft = Offset(x, y),
                    size = Size(barW, barH),
                    cornerRadius = CornerRadius(4f, 4f)
                )
            }
        }
        Spacer(modifier = Modifier.height(4.dp))
        Row(
            modifier = Modifier.fillMaxWidth(),
            horizontalArrangement = Arrangement.SpaceAround
        ) {
            points.forEach { pt ->
                Text(
                    text = pt.dayLabel,
                    style = MaterialTheme.typography.labelSmall,
                    color = if (pt.isToday) accentColor else TextTertiary,
                    fontWeight = if (pt.isToday) FontWeight.Bold else FontWeight.Normal
                )
            }
        }
    }
}

@Composable
private fun SidePanelShortcutRow(
    game: HubGameItem,
    onLaunch: () -> Unit,
    onOpenDetail: () -> Unit
) {
    val accent = MaterialTheme.colorScheme.primary
    Row(
        modifier = Modifier
            .fillMaxWidth()
            .clip(RoundedCornerShape(10.dp))
            .background(CardGraphite)
            .border(1.dp, BorderHairline.copy(alpha = 0.8f), RoundedCornerShape(10.dp))
            .clickable(onClick = onOpenDetail)
            .padding(start = 8.dp, top = 6.dp, bottom = 6.dp, end = 4.dp),
        verticalAlignment = Alignment.CenterVertically
    ) {
        AppIconThumbnail(
            icon = game.icon,
            contentDescription = game.title,
            size = 38.dp,
            cornerRadius = 8.dp
        )
        Spacer(modifier = Modifier.width(10.dp))
        Column(modifier = Modifier.weight(1f)) {
            Text(
                text = game.title,
                style = MaterialTheme.typography.titleSmall,
                color = TextPrimary,
                maxLines = 1,
                overflow = TextOverflow.Ellipsis
            )
            Text(
                text = if (game.lastPlayedAtMs > 0L) {
                    "${formatPlaytime(game.totalPlaytimeMs)} · ${formatRelativeTime(game.lastPlayedAtMs)}"
                } else {
                    "${game.category.label} · ${game.profile.label}"
                },
                style = MaterialTheme.typography.bodySmall,
                color = TextSecondary,
                maxLines = 1,
                overflow = TextOverflow.Ellipsis
            )
        }
        IconButton(onClick = onLaunch) {
            Box(
                modifier = Modifier
                    .size(30.dp)
                    .clip(CircleShape)
                    .background(accent.copy(alpha = 0.2f)),
                contentAlignment = Alignment.Center
            ) {
                Icon(
                    imageVector = Icons.Rounded.PlayArrow,
                    contentDescription = "Jugar ${game.title}",
                    tint = accent,
                    modifier = Modifier.size(18.dp)
                )
            }
        }
    }
}

@Composable
private fun MiniMetricTile(
    icon: ImageVector,
    label: String,
    value: String,
    subValue: String,
    progress: Float,
    accentColor: Color,
    modifier: Modifier = Modifier
) {
    Column(
        modifier = modifier
            .clip(RoundedCornerShape(8.dp))
            .background(CardGraphite)
            .border(1.dp, BorderHairline.copy(alpha = 0.7f), RoundedCornerShape(8.dp))
            .padding(8.dp),
        verticalArrangement = Arrangement.spacedBy(4.dp)
    ) {
        Row(
            verticalAlignment = Alignment.CenterVertically,
            horizontalArrangement = Arrangement.spacedBy(4.dp)
        ) {
            Icon(
                imageVector = icon,
                contentDescription = label,
                tint = accentColor,
                modifier = Modifier.size(12.dp)
            )
            Text(
                text = label,
                style = MaterialTheme.typography.labelSmall.copy(fontSize = 9.sp),
                color = TextTertiary,
                maxLines = 1
            )
        }
        Text(
            text = value,
            style = MaterialTheme.typography.titleSmall.copy(fontWeight = FontWeight.Bold),
            color = TextPrimary,
            maxLines = 1
        )
        Text(
            text = subValue,
            style = MaterialTheme.typography.labelSmall.copy(fontSize = 9.sp),
            color = TextSecondary,
            maxLines = 1
        )
        Box(
            modifier = Modifier
                .fillMaxWidth()
                .height(3.dp)
                .clip(RoundedCornerShape(2.dp))
                .background(Color.White.copy(alpha = 0.08f))
        ) {
            Box(
                modifier = Modifier
                    .fillMaxWidth(progress.coerceIn(0.05f, 1f))
                    .fillMaxHeight()
                    .clip(RoundedCornerShape(2.dp))
                    .background(accentColor)
            )
        }
    }
}

@Composable
private fun SidePanelQuickToggle(
    icon: ImageVector,
    label: String,
    active: Boolean,
    activeColor: Color,
    onClick: () -> Unit,
    modifier: Modifier = Modifier
) {
    Row(
        modifier = modifier
            .height(50.dp)
            .clip(RoundedCornerShape(8.dp))
            .background(if (active) activeColor.copy(alpha = 0.18f) else CardGraphite)
            .border(
                width = 1.dp,
                color = if (active) activeColor.copy(alpha = 0.7f) else BorderHairline,
                shape = RoundedCornerShape(8.dp)
            )
            .clickable(onClick = onClick)
            .padding(horizontal = 10.dp),
        verticalAlignment = Alignment.CenterVertically,
        horizontalArrangement = Arrangement.spacedBy(8.dp)
    ) {
        Icon(
            imageVector = icon,
            contentDescription = label,
            tint = if (active) activeColor else TextSecondary,
            modifier = Modifier.size(18.dp)
        )
        Text(
            text = label,
            style = MaterialTheme.typography.bodySmall.copy(fontWeight = FontWeight.SemiBold),
            color = if (active) TextPrimary else TextSecondary,
            maxLines = 1,
            overflow = TextOverflow.Ellipsis
        )
    }
}
