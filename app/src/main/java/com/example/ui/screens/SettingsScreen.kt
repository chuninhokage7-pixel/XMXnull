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
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.rounded.Check
import androidx.compose.material.icons.rounded.DeleteSweep
import androidx.compose.material.icons.rounded.Refresh
import androidx.compose.material.icons.rounded.RestoreFromTrash
import androidx.compose.material.icons.rounded.Shield
import androidx.compose.material3.AlertDialog
import androidx.compose.material3.ButtonDefaults
import androidx.compose.material3.Icon
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Switch
import androidx.compose.material3.SwitchDefaults
import androidx.compose.material3.Text
import androidx.compose.material3.TextButton
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.vector.ImageVector
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import com.example.data.model.HubPreferences
import com.example.ui.components.SectionHeader
import com.example.ui.theme.AccentCoral
import com.example.ui.theme.AccentPreset
import com.example.ui.theme.BorderHairline
import com.example.ui.theme.CardGraphite
import com.example.ui.theme.PanelObsidian
import com.example.ui.theme.TextPrimary
import com.example.ui.theme.TextSecondary
import com.example.ui.theme.TextTertiary
import com.example.ui.theme.VoidBlack

@Composable
fun SettingsScreen(
    preferences: HubPreferences,
    installedCount: Int,
    hubCount: Int,
    onSelectAccent: (String) -> Unit,
    onToggleCompactGrid: (Boolean) -> Unit,
    onToggleShowTelemetry: (Boolean) -> Unit,
    onToggleAutoDetect: (Boolean) -> Unit,
    onToggleMuteOnPerf: (Boolean) -> Unit,
    onToggleKeepScreenOn: (Boolean) -> Unit,
    onRescanApps: () -> Unit,
    onRestoreHidden: () -> Unit,
    onClearHistory: () -> Unit,
    modifier: Modifier = Modifier
) {
    val accent = MaterialTheme.colorScheme.primary
    var confirmClearHistory by remember { mutableStateOf(false) }

    if (confirmClearHistory) {
        AlertDialog(
            onDismissRequest = { confirmClearHistory = false },
            containerColor = PanelObsidian,
            title = { Text("Limpiar historial", color = TextPrimary) },
            text = {
                Text(
                    "Se borrarán todos los registros de sesiones y el tiempo acumulado de juego en este dispositivo.",
                    color = TextSecondary
                )
            },
            confirmButton = {
                TextButton(
                    onClick = {
                        confirmClearHistory = false
                        onClearHistory()
                    },
                    colors = ButtonDefaults.textButtonColors(contentColor = AccentCoral)
                ) {
                    Text("LIMPIAR")
                }
            },
            dismissButton = {
                TextButton(onClick = { confirmClearHistory = false }) {
                    Text("CANCELAR", color = TextSecondary)
                }
            }
        )
    }

    LazyColumn(
        modifier = modifier
            .fillMaxSize()
            .background(VoidBlack),
        contentPadding = PaddingValues(start = 16.dp, end = 16.dp, top = 10.dp, bottom = 104.dp),
        verticalArrangement = Arrangement.spacedBy(18.dp)
    ) {
        item {
            Column {
                Text(
                    text = "AJUSTES",
                    style = MaterialTheme.typography.headlineLarge,
                    color = TextPrimary
                )
                Text(
                    text = "$hubCount en biblioteca · $installedCount apps detectadas",
                    style = MaterialTheme.typography.labelSmall,
                    color = TextSecondary
                )
            }
        }

        // Accent color selector
        item {
            Column(verticalArrangement = Arrangement.spacedBy(10.dp)) {
                SectionHeader(title = "COLOR DE ACENTO")
                Row(
                    modifier = Modifier.fillMaxWidth(),
                    horizontalArrangement = Arrangement.spacedBy(10.dp)
                ) {
                    AccentPreset.entries.forEach { preset ->
                        val selected = preset.id == preferences.accentPresetId
                        Column(
                            modifier = Modifier
                                .weight(1f)
                                .clip(RoundedCornerShape(10.dp))
                                .background(if (selected) preset.primary.copy(alpha = 0.16f) else CardGraphite)
                                .border(
                                    width = if (selected) 1.5.dp else 1.dp,
                                    color = if (selected) preset.primary else BorderHairline,
                                    shape = RoundedCornerShape(10.dp)
                                )
                                .clickable { onSelectAccent(preset.id) }
                                .padding(vertical = 12.dp),
                            horizontalAlignment = Alignment.CenterHorizontally,
                            verticalArrangement = Arrangement.spacedBy(6.dp)
                        ) {
                            Box(
                                modifier = Modifier
                                    .size(28.dp)
                                    .clip(CircleShape)
                                    .background(preset.primary),
                                contentAlignment = Alignment.Center
                            ) {
                                if (selected) {
                                    Icon(
                                        imageVector = Icons.Rounded.Check,
                                        contentDescription = "Seleccionado",
                                        tint = Color(0xFF050A10),
                                        modifier = Modifier.size(16.dp)
                                    )
                                }
                            }
                            Text(
                                text = preset.label,
                                style = MaterialTheme.typography.labelSmall,
                                color = if (selected) TextPrimary else TextSecondary
                            )
                        }
                    }
                }
            }
        }

        // Interface & Behavior Toggles
        item {
            Column(verticalArrangement = Arrangement.spacedBy(10.dp)) {
                SectionHeader(title = "INTERFAZ Y COMPORTAMIENTO")
                SettingsToggleRow(
                    title = "Barra de telemetría en Inicio",
                    subtitle = "Muestra RAM, temperatura y Hz bajo la portada",
                    checked = preferences.showHomeTelemetryStrip,
                    onCheckedChange = onToggleShowTelemetry
                )
                SettingsToggleRow(
                    title = "Biblioteca en vista lista",
                    subtitle = "Alterna entre pósters 3:4 y filas compactas",
                    checked = preferences.useCompactGrid,
                    onCheckedChange = onToggleCompactGrid
                )
                SettingsToggleRow(
                    title = "Auto-detectar juegos",
                    subtitle = "Añade automáticamente apps marcadas como juego",
                    checked = preferences.autoDetectGames,
                    onCheckedChange = onToggleAutoDetect
                )
                SettingsToggleRow(
                    title = "Silenciar en modo Rendimiento",
                    subtitle = "Baja el volumen al lanzar juegos en perfil MAX",
                    checked = preferences.muteOnPerformanceLaunch,
                    onCheckedChange = onToggleMuteOnPerf
                )
                SettingsToggleRow(
                    title = "Mantener pantalla encendida",
                    subtitle = "Evita el apagado mientras navegas por el Hub",
                    checked = preferences.keepScreenOn,
                    onCheckedChange = onToggleKeepScreenOn
                )
            }
        }

        // Data Management Actions
        item {
            Column(verticalArrangement = Arrangement.spacedBy(10.dp)) {
                SectionHeader(title = "GESTIÓN LOCAL")
                SettingsActionRow(
                    icon = Icons.Rounded.Refresh,
                    title = "Volver a escanear apps",
                    subtitle = "Actualiza el listado de juegos instalados",
                    accentColor = accent,
                    onClick = onRescanApps
                )
                SettingsActionRow(
                    icon = Icons.Rounded.RestoreFromTrash,
                    title = "Restaurar apps ocultas",
                    subtitle = "Vuelve a mostrar todos los títulos ocultos",
                    accentColor = accent,
                    onClick = onRestoreHidden
                )
                SettingsActionRow(
                    icon = Icons.Rounded.DeleteSweep,
                    title = "Limpiar historial de sesiones",
                    subtitle = "Reinicia el contador de tiempo de juego",
                    accentColor = AccentCoral,
                    onClick = { confirmClearHistory = true }
                )
            }
        }

        // Privacy Footer
        item {
            Row(
                modifier = Modifier
                    .fillMaxWidth()
                    .clip(RoundedCornerShape(12.dp))
                    .background(CardGraphite)
                    .border(1.dp, BorderHairline, RoundedCornerShape(12.dp))
                    .padding(14.dp),
                verticalAlignment = Alignment.CenterVertically
            ) {
                Icon(
                    imageVector = Icons.Rounded.Shield,
                    contentDescription = null,
                    tint = accent,
                    modifier = Modifier.size(22.dp)
                )
                Spacer(modifier = Modifier.width(12.dp))
                Column {
                    Text(
                        text = "Nexus Hub · v1.0",
                        style = MaterialTheme.typography.titleSmall.copy(fontWeight = FontWeight.SemiBold),
                        color = TextPrimary
                    )
                    Text(
                        text = "Privacidad local: tu biblioteca, tiempos de juego y perfiles se guardan únicamente en este dispositivo.",
                        style = MaterialTheme.typography.bodySmall,
                        color = TextTertiary
                    )
                }
            }
        }
    }
}

@Composable
private fun SettingsToggleRow(
    title: String,
    subtitle: String,
    checked: Boolean,
    onCheckedChange: (Boolean) -> Unit
) {
    Row(
        modifier = Modifier
            .fillMaxWidth()
            .clip(RoundedCornerShape(10.dp))
            .background(CardGraphite)
            .border(1.dp, BorderHairline, RoundedCornerShape(10.dp))
            .clickable { onCheckedChange(!checked) }
            .padding(horizontal = 14.dp, vertical = 12.dp),
        verticalAlignment = Alignment.CenterVertically,
        horizontalArrangement = Arrangement.SpaceBetween
    ) {
        Column(modifier = Modifier.weight(1f), verticalArrangement = Arrangement.spacedBy(2.dp)) {
            Text(title, style = MaterialTheme.typography.titleSmall, color = TextPrimary)
            Text(subtitle, style = MaterialTheme.typography.bodySmall, color = TextSecondary)
        }
        Spacer(modifier = Modifier.width(12.dp))
        Switch(
            checked = checked,
            onCheckedChange = onCheckedChange,
            colors = SwitchDefaults.colors(checkedTrackColor = MaterialTheme.colorScheme.primary)
        )
    }
}

@Composable
private fun SettingsActionRow(
    icon: ImageVector,
    title: String,
    subtitle: String,
    accentColor: Color,
    onClick: () -> Unit
) {
    Row(
        modifier = Modifier
            .fillMaxWidth()
            .clip(RoundedCornerShape(10.dp))
            .background(CardGraphite)
            .border(1.dp, BorderHairline, RoundedCornerShape(10.dp))
            .clickable(onClick = onClick)
            .padding(horizontal = 14.dp, vertical = 14.dp),
        verticalAlignment = Alignment.CenterVertically
    ) {
        Icon(icon, contentDescription = null, tint = accentColor, modifier = Modifier.size(22.dp))
        Spacer(modifier = Modifier.width(14.dp))
        Column(modifier = Modifier.weight(1f), verticalArrangement = Arrangement.spacedBy(2.dp)) {
            Text(title, style = MaterialTheme.typography.titleSmall, color = TextPrimary)
            Text(subtitle, style = MaterialTheme.typography.bodySmall, color = TextSecondary)
        }
    }
}
