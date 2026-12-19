package com.example.ui.screens

import androidx.compose.foundation.background
import androidx.compose.foundation.border
import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.PaddingValues
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.items
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.rounded.Bolt
import androidx.compose.material.icons.rounded.BrightnessMedium
import androidx.compose.material.icons.rounded.DoNotDisturbOff
import androidx.compose.material.icons.rounded.DoNotDisturbOn
import androidx.compose.material.icons.rounded.History
import androidx.compose.material.icons.rounded.Refresh
import androidx.compose.material.icons.rounded.ScreenLockPortrait
import androidx.compose.material.icons.rounded.SettingsBrightness
import androidx.compose.material.icons.rounded.Speed
import androidx.compose.material.icons.rounded.ViewSidebar
import androidx.compose.material.icons.rounded.VolumeOff
import androidx.compose.material.icons.rounded.VolumeUp
import androidx.compose.material.icons.rounded.Wifi
import androidx.compose.material3.Button
import androidx.compose.material3.ButtonDefaults
import androidx.compose.material3.CircularProgressIndicator
import androidx.compose.material3.Icon
import androidx.compose.material3.IconButton
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Slider
import androidx.compose.material3.SliderDefaults
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.graphics.Brush
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.vector.ImageVector
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.unit.dp
import com.example.data.local.GameSessionEntity
import com.example.data.model.DeviceTelemetry
import com.example.data.model.HubPreferences
import com.example.data.model.PerformanceProfile
import com.example.data.model.formatPlaytime
import com.example.data.model.formatRelativeTime
import com.example.data.system.MemoryOptimizationResult
import com.example.ui.components.ProfileBadgeChip
import com.example.ui.components.SectionHeader
import com.example.ui.components.TelemetryRingGauge
import com.example.ui.components.thermalAccentColor
import com.example.ui.theme.AccentAmber
import com.example.ui.theme.AccentCoral
import com.example.ui.theme.AccentEmerald
import com.example.ui.theme.BorderHairline
import com.example.ui.theme.CardElevated
import com.example.ui.theme.CardGraphite
import com.example.ui.theme.TextPrimary
import com.example.ui.theme.TextSecondary
import com.example.ui.theme.TextTertiary
import com.example.ui.theme.VoidBlack
import java.util.Locale

@Composable
fun BoosterScreen(
    telemetry: DeviceTelemetry,
    preferences: HubPreferences,
    sessions: List<GameSessionEntity>,
    totalPlaytimeMs: Long,
    isOptimizing: Boolean,
    lastOptimizationResult: MemoryOptimizationResult?,
    showSidePanelButton: Boolean,
    onRefreshTelemetry: () -> Unit,
    onOptimizeMemory: () -> Unit,
    onToggleDnd: () -> Unit,
    onToggleMute: () -> Unit,
    onSetVolume: (Float) -> Unit,
    onToggleKeepScreenOn: (Boolean) -> Unit,
    onBrightnessChange: (Float) -> Unit,
    onOpenDisplaySettings: () -> Unit,
    onOpenSidePanel: () -> Unit,
    modifier: Modifier = Modifier
) {
    val accent = MaterialTheme.colorScheme.primary

    LazyColumn(
        modifier = modifier
            .fillMaxSize()
            .background(VoidBlack),
        contentPadding = PaddingValues(start = 16.dp, end = 16.dp, top = 10.dp, bottom = 104.dp),
        verticalArrangement = Arrangement.spacedBy(18.dp)
    ) {
        // Header
        item {
            Row(
                modifier = Modifier.fillMaxWidth(),
                verticalAlignment = Alignment.CenterVertically,
                horizontalArrangement = Arrangement.SpaceBetween
            ) {
                Column {
                    Text(
                        text = "GAME BOOSTER",
                        style = MaterialTheme.typography.headlineLarge,
                        color = TextPrimary
                    )
                    Text(
                        text = "Telemetría real y optimización en vivo",
                        style = MaterialTheme.typography.labelSmall,
                        color = accent
                    )
                }
                Row {
                    IconButton(onClick = onRefreshTelemetry) {
                        Icon(
                            imageVector = Icons.Rounded.Refresh,
                            contentDescription = "Actualizar telemetría",
                            tint = TextPrimary
                        )
                    }
                    if (showSidePanelButton) {
                        IconButton(onClick = onOpenSidePanel) {
                            Icon(
                                imageVector = Icons.Rounded.ViewSidebar,
                                contentDescription = "Abrir panel lateral",
                                tint = accent
                            )
                        }
                    }
                }
            }
        }

        // Real Hardware Telemetry Ring Gauges Card
        item {
            Column(
                modifier = Modifier
                    .fillMaxWidth()
                    .clip(RoundedCornerShape(14.dp))
                    .background(
                        Brush.verticalGradient(
                            colors = listOf(accent.copy(alpha = 0.12f), CardGraphite)
                        )
                    )
                    .border(1.dp, BorderHairline, RoundedCornerShape(14.dp))
                    .padding(16.dp),
                verticalArrangement = Arrangement.spacedBy(16.dp)
            ) {
                Row(
                    modifier = Modifier.fillMaxWidth(),
                    horizontalArrangement = Arrangement.SpaceEvenly
                ) {
                    TelemetryRingGauge(
                        progress = telemetry.ramUsedFraction,
                        label = "RAM Usada",
                        valueText = "${(telemetry.ramUsedFraction * 100).toInt()}%",
                        sublabel = String.format(Locale.getDefault(), "%.1fG libre", telemetry.ramFreeGb),
                        accentColor = if (telemetry.ramUsedFraction > 0.85f) AccentCoral else accent
                    )
                    TelemetryRingGauge(
                        progress = telemetry.batteryPercent / 100f,
                        label = if (telemetry.isCharging) "Cargando" else "Batería",
                        valueText = "${telemetry.batteryPercent}%",
                        sublabel = if (telemetry.batteryTempCelsius > 0f) {
                            String.format(Locale.getDefault(), "%.1f°C", telemetry.batteryTempCelsius)
                        } else "Normal",
                        accentColor = thermalAccentColor(telemetry.batteryTempCelsius)
                    )
                    TelemetryRingGauge(
                        progress = telemetry.storageUsedFraction,
                        label = "Espacio",
                        valueText = String.format(Locale.getDefault(), "%.0fG", telemetry.storageFreeGb),
                        sublabel = "disponible",
                        accentColor = AccentEmerald
                    )
                }

                // Network & Refresh info bar
                Row(
                    modifier = Modifier
                        .fillMaxWidth()
                        .clip(RoundedCornerShape(8.dp))
                        .background(Color.Black.copy(alpha = 0.25f))
                        .padding(horizontal = 12.dp, vertical = 8.dp),
                    horizontalArrangement = Arrangement.SpaceBetween,
                    verticalAlignment = Alignment.CenterVertically
                ) {
                    Row(
                        verticalAlignment = Alignment.CenterVertically,
                        horizontalArrangement = Arrangement.spacedBy(6.dp)
                    ) {
                        Icon(
                            imageVector = Icons.Rounded.Wifi,
                            contentDescription = "Red",
                            tint = if (telemetry.isNetworkConnected) AccentEmerald else AccentCoral,
                            modifier = Modifier.size(16.dp)
                        )
                        Text(
                            text = telemetry.networkLabel,
                            style = MaterialTheme.typography.labelMedium,
                            color = TextPrimary
                        )
                    }
                    Row(
                        verticalAlignment = Alignment.CenterVertically,
                        horizontalArrangement = Arrangement.spacedBy(6.dp)
                    ) {
                        Icon(
                            imageVector = Icons.Rounded.Speed,
                            contentDescription = "Tasa de refresco",
                            tint = accent,
                            modifier = Modifier.size(16.dp)
                        )
                        Text(
                            text = "${telemetry.refreshRateHz} Hz",
                            style = MaterialTheme.typography.labelMedium,
                            color = TextPrimary
                        )
                    }
                    Text(
                        text = "Jugado: ${formatPlaytime(totalPlaytimeMs)}",
                        style = MaterialTheme.typography.labelSmall,
                        color = TextSecondary
                    )
                }

                Button(
                    onClick = onOptimizeMemory,
                    enabled = !isOptimizing,
                    shape = RoundedCornerShape(10.dp),
                    colors = ButtonDefaults.buttonColors(
                        containerColor = accent,
                        contentColor = Color(0xFF050A10)
                    ),
                    modifier = Modifier
                        .fillMaxWidth()
                        .height(50.dp)
                        .testTag("booster_optimize_button")
                ) {
                    if (isOptimizing) {
                        CircularProgressIndicator(
                            modifier = Modifier.size(18.dp),
                            strokeWidth = 2.dp,
                            color = Color(0xFF050A10)
                        )
                        Spacer(modifier = Modifier.width(8.dp))
                        Text("LIBERANDO MEMORIA…", style = MaterialTheme.typography.labelLarge)
                    } else {
                        Icon(Icons.Rounded.Bolt, contentDescription = null, modifier = Modifier.size(20.dp))
                        Spacer(modifier = Modifier.width(6.dp))
                        Text("OPTIMIZAR MEMORIA AHORA", style = MaterialTheme.typography.labelLarge)
                    }
                }

                if (lastOptimizationResult != null) {
                    Text(
                        text = if (lastOptimizationResult.freedMb > 0L) {
                            "Optimización completada: +${lastOptimizationResult.freedMb} MB liberados (${lastOptimizationResult.afterFreeMb} MB libres)"
                        } else {
                            "Memoria en estado óptimo: ${lastOptimizationResult.afterFreeMb} MB disponibles"
                        },
                        style = MaterialTheme.typography.bodySmall,
                        color = AccentEmerald
                    )
                }
            }
        }

        // Quick Controls Grid
        item {
            Column(verticalArrangement = Arrangement.spacedBy(10.dp)) {
                SectionHeader(title = "CONTROLES RÁPIDOS")
                Row(
                    modifier = Modifier.fillMaxWidth(),
                    horizontalArrangement = Arrangement.spacedBy(10.dp)
                ) {
                    BoosterControlTile(
                        icon = if (telemetry.isDndEnabled) Icons.Rounded.DoNotDisturbOn else Icons.Rounded.DoNotDisturbOff,
                        title = "No molestar",
                        subtitle = when {
                            telemetry.isDndEnabled -> "Activo"
                            telemetry.isDndAccessGranted -> "Desactivado"
                            else -> "Toca para activar"
                        },
                        active = telemetry.isDndEnabled,
                        activeColor = AccentCoral,
                        onClick = onToggleDnd,
                        modifier = Modifier.weight(1f)
                    )
                    BoosterControlTile(
                        icon = if (telemetry.isMediaMuted) Icons.Rounded.VolumeOff else Icons.Rounded.VolumeUp,
                        title = "Silenciar juegos",
                        subtitle = if (telemetry.isMediaMuted) "Audio silenciado" else "${(telemetry.mediaVolumeFraction * 100).toInt()}% vol.",
                        active = telemetry.isMediaMuted,
                        activeColor = AccentAmber,
                        onClick = onToggleMute,
                        modifier = Modifier.weight(1f)
                    )
                }
                Row(
                    modifier = Modifier.fillMaxWidth(),
                    horizontalArrangement = Arrangement.spacedBy(10.dp)
                ) {
                    BoosterControlTile(
                        icon = Icons.Rounded.ScreenLockPortrait,
                        title = "Mantener activa",
                        subtitle = if (preferences.keepScreenOn) "Pantalla siempre ON" else "Tiempo del sistema",
                        active = preferences.keepScreenOn,
                        activeColor = accent,
                        onClick = { onToggleKeepScreenOn(!preferences.keepScreenOn) },
                        modifier = Modifier.weight(1f)
                    )
                    BoosterControlTile(
                        icon = Icons.Rounded.SettingsBrightness,
                        title = "Pantalla del sistema",
                        subtitle = "Ajustes de brillo y Hz",
                        active = false,
                        activeColor = accent,
                        onClick = onOpenDisplaySettings,
                        modifier = Modifier.weight(1f)
                    )
                }
            }
        }

        // Sliders Card
        item {
            Column(
                modifier = Modifier
                    .fillMaxWidth()
                    .clip(RoundedCornerShape(12.dp))
                    .background(CardGraphite)
                    .border(1.dp, BorderHairline, RoundedCornerShape(12.dp))
                    .padding(14.dp),
                verticalArrangement = Arrangement.spacedBy(8.dp)
            ) {
                Row(
                    modifier = Modifier.fillMaxWidth(),
                    horizontalArrangement = Arrangement.SpaceBetween,
                    verticalAlignment = Alignment.CenterVertically
                ) {
                    Row(verticalAlignment = Alignment.CenterVertically) {
                        Icon(Icons.Rounded.VolumeUp, contentDescription = null, tint = accent, modifier = Modifier.size(18.dp))
                        Spacer(modifier = Modifier.width(8.dp))
                        Text("Volumen multimedia", style = MaterialTheme.typography.titleSmall, color = TextPrimary)
                    }
                    Text("${(telemetry.mediaVolumeFraction * 100).toInt()}%", style = MaterialTheme.typography.labelMedium, color = accent)
                }
                Slider(
                    value = telemetry.mediaVolumeFraction,
                    onValueChange = onSetVolume,
                    colors = SliderDefaults.colors(
                        thumbColor = accent,
                        activeTrackColor = accent,
                        inactiveTrackColor = CardElevated
                    )
                )

                val curBright = if (preferences.brightnessOverride in 0.05f..1f) preferences.brightnessOverride else 0.6f
                Row(
                    modifier = Modifier.fillMaxWidth(),
                    horizontalArrangement = Arrangement.SpaceBetween,
                    verticalAlignment = Alignment.CenterVertically
                ) {
                    Row(verticalAlignment = Alignment.CenterVertically) {
                        Icon(Icons.Rounded.BrightnessMedium, contentDescription = null, tint = AccentAmber, modifier = Modifier.size(18.dp))
                        Spacer(modifier = Modifier.width(8.dp))
                        Text("Brillo en el Hub", style = MaterialTheme.typography.titleSmall, color = TextPrimary)
                    }
                    Text(
                        text = if (preferences.brightnessOverride < 0f) "Auto" else "${(curBright * 100).toInt()}%",
                        style = MaterialTheme.typography.labelMedium,
                        color = AccentAmber
                    )
                }
                Slider(
                    value = curBright,
                    valueRange = 0.1f..1f,
                    onValueChange = onBrightnessChange,
                    colors = SliderDefaults.colors(
                        thumbColor = AccentAmber,
                        activeTrackColor = AccentAmber,
                        inactiveTrackColor = CardElevated
                    )
                )
            }
        }

        // Session History
        item {
            SectionHeader(title = "HISTORIAL DE SESIONES")
        }

        if (sessions.isEmpty()) {
            item {
                Row(
                    modifier = Modifier
                        .fillMaxWidth()
                        .clip(RoundedCornerShape(12.dp))
                        .background(CardGraphite)
                        .border(1.dp, BorderHairline, RoundedCornerShape(12.dp))
                        .padding(16.dp),
                    verticalAlignment = Alignment.CenterVertically,
                    horizontalArrangement = Arrangement.spacedBy(12.dp)
                ) {
                    Icon(Icons.Rounded.History, contentDescription = null, tint = TextTertiary, modifier = Modifier.size(28.dp))
                    Column {
                        Text("Sin sesiones registradas aún", style = MaterialTheme.typography.titleSmall, color = TextPrimary)
                        Text(
                            "Al lanzar un juego desde Nexus Hub, el tiempo jugado aparecerá aquí automáticamente.",
                            style = MaterialTheme.typography.bodySmall,
                            color = TextSecondary
                        )
                    }
                }
            }
        } else {
            items(sessions.take(20), key = { it.id }) { session ->
                Row(
                    modifier = Modifier
                        .fillMaxWidth()
                        .clip(RoundedCornerShape(10.dp))
                        .background(CardGraphite)
                        .border(1.dp, BorderHairline.copy(alpha = 0.7f), RoundedCornerShape(10.dp))
                        .padding(12.dp),
                    verticalAlignment = Alignment.CenterVertically,
                    horizontalArrangement = Arrangement.SpaceBetween
                ) {
                    Column(modifier = Modifier.weight(1f), verticalArrangement = Arrangement.spacedBy(2.dp)) {
                        Text(
                            text = session.appLabel,
                            style = MaterialTheme.typography.titleSmall,
                            color = TextPrimary,
                            maxLines = 1,
                            overflow = TextOverflow.Ellipsis
                        )
                        Text(
                            text = formatRelativeTime(session.startedAtMs),
                            style = MaterialTheme.typography.bodySmall,
                            color = TextTertiary
                        )
                    }
                    Row(
                        verticalAlignment = Alignment.CenterVertically,
                        horizontalArrangement = Arrangement.spacedBy(8.dp)
                    ) {
                        ProfileBadgeChip(profile = PerformanceProfile.fromId(session.profileUsed))
                        Text(
                            text = formatPlaytime(session.durationMs),
                            style = MaterialTheme.typography.labelMedium,
                            color = AccentEmerald
                        )
                    }
                }
            }
        }
    }
}

@Composable
private fun BoosterControlTile(
    icon: ImageVector,
    title: String,
    subtitle: String,
    active: Boolean,
    activeColor: Color,
    onClick: () -> Unit,
    modifier: Modifier = Modifier
) {
    Column(
        modifier = modifier
            .clip(RoundedCornerShape(12.dp))
            .background(if (active) activeColor.copy(alpha = 0.16f) else CardGraphite)
            .border(
                width = 1.dp,
                color = if (active) activeColor else BorderHairline,
                shape = RoundedCornerShape(12.dp)
            )
            .clickable(onClick = onClick)
            .padding(14.dp),
        verticalArrangement = Arrangement.spacedBy(8.dp)
    ) {
        Icon(
            imageVector = icon,
            contentDescription = title,
            tint = if (active) activeColor else TextSecondary,
            modifier = Modifier.size(24.dp)
        )
        Column(verticalArrangement = Arrangement.spacedBy(2.dp)) {
            Text(
                text = title,
                style = MaterialTheme.typography.titleSmall.copy(fontWeight = FontWeight.SemiBold),
                color = TextPrimary,
                maxLines = 1,
                overflow = TextOverflow.Ellipsis
            )
            Text(
                text = subtitle,
                style = MaterialTheme.typography.bodySmall,
                color = if (active) activeColor else TextSecondary,
                maxLines = 1,
                overflow = TextOverflow.Ellipsis
            )
        }
    }
}
