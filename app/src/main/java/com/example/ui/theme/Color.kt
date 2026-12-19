package com.example.ui.theme

import androidx.compose.ui.graphics.Color

// Obsidian base hierarchy inspired by Epic Games Store & Samsung Gaming Hub
val VoidBlack = Color(0xFF0C0C0E)
val SurfaceObsidian = Color(0xFF131317)
val PanelObsidian = Color(0xFF16161C)
val CardGraphite = Color(0xFF1C1C23)
val CardElevated = Color(0xFF23232C)
val CardHoverSlate = Color(0xFF2B2B36)
val BorderHairline = Color(0xFF2F2F3C)
val BorderSubtle = Color(0xFF22222C)

// Text hierarchy
val TextPrimary = Color(0xFFF5F5F7)
val TextSecondary = Color(0xFFA6A6B6)
val TextTertiary = Color(0xFF6E6E80)

// Primary & semantic accents
val EpicCyan = Color(0xFF00A8FC)
val EpicCyanBright = Color(0xFF38BEFF)
val EpicCyanDim = Color(0xFF0A2E44)

val AccentAmber = Color(0xFFFFB020)
val AccentAmberDim = Color(0xFF3B2A0C)

val AccentEmerald = Color(0xFF20D68B)
val AccentEmeraldDim = Color(0xFF0B3524)

val AccentCoral = Color(0xFFFF4D6A)
val AccentCoralDim = Color(0xFF3E131D)

enum class AccentPreset(
    val id: String,
    val label: String,
    val primary: Color,
    val bright: Color,
    val container: Color
) {
    CYAN("cyan", "Cian", EpicCyan, EpicCyanBright, EpicCyanDim),
    AMBER("amber", "Ámbar", AccentAmber, Color(0xFFFFC857), AccentAmberDim),
    EMERALD("emerald", "Esmeralda", AccentEmerald, Color(0xFF4BE8A6), AccentEmeraldDim),
    CORAL("coral", "Carmesí", AccentCoral, Color(0xFFFF758C), AccentCoralDim);

    companion object {
        fun fromId(id: String): AccentPreset = entries.firstOrNull { it.id == id } ?: CYAN
    }
}
