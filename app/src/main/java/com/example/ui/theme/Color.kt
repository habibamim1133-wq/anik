package com.example.ui.theme

import androidx.compose.ui.graphics.Color

// Core Obsidian Dark Palette
val ObsidianBg = Color(0xFF0B0D12)
val ObsidianSurface = Color(0xFF141821)
val ObsidianCard = Color(0xFF1A1F2B)
val ObsidianElevated = Color(0xFF222836)
val ObsidianBorder = Color(0xFF2B3244)

// Signature Accents (Ember Orange + Hunter Gold)
val EmberOrange = Color(0xFFF27B43)
val EmberOrangeDark = Color(0xFFC95A27)
val EmberGlow = Color(0xFFFF9A62)

val HunterGold = Color(0xFFEAB308)
val HunterGoldSoft = Color(0xFFFDE047)
val HunterGoldDeep = Color(0xFFB45309)

// Status & Semantic Accents
val StatusEmerald = Color(0xFF22C55E)
val StatusCyan = Color(0xFF38BDF8)
val StatusCrimson = Color(0xFFEF4444)
val StatusViolet = Color(0xFF8B5CF6)

// Typography Hierarchy
val TextIvory = Color(0xFFF4F6FA)
val TextSteel = Color(0xFF94A3B8)
val TextDim = Color(0xFF64748B)

// Rank-specific Aura Tints
fun rankColor(rank: String): Color = when (rank.uppercase()) {
    "E" -> Color(0xFF94A3B8)
    "D" -> Color(0xFF38BDF8)
    "C" -> Color(0xFF22C55E)
    "B" -> Color(0xFFF27B43)
    "A" -> Color(0xFFEF4444)
    "S" -> Color(0xFFF59E0B)
    "SS" -> Color(0xFFFDE047)
    else -> EmberOrange
}
