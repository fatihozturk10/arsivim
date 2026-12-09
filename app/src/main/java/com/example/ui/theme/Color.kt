package com.example.ui.theme

import androidx.compose.ui.graphics.Color

// --- BRAND & ACCENT TOKENS ---
val ElectricViolet = Color(0xFF7C5CFF)
val ElectricVioletBright = Color(0xFFA28BFF)
val ElectricVioletDeep = Color(0xFF5B3CE0)

// --- DARK THEME SURFACE TOKENS (Tinted Obsidian, never pure #000) ---
val DarkBackground = Color(0xFF0B0B10)
val DarkSurface = Color(0xFF13131C)
val DarkSurfaceElevated = Color(0xFF1B1B28)
val DarkSurfaceVariant = Color(0xFF232334)
val DarkGlassSurface = Color(0xCC14141F)
val DarkBorderSubtle = Color(0x1FFFFFFF)
val DarkTextPrimary = Color(0xFFF5F5FA)
val DarkTextSecondary = Color(0xFFA0A0B8)
val DarkTextTertiary = Color(0xFF6B6B82)

// --- LIGHT THEME SURFACE TOKENS ---
val LightBackground = Color(0xFFF4F4FA)
val LightSurface = Color(0xFFFFFFFF)
val LightSurfaceElevated = Color(0xFFEBEBF5)
val LightSurfaceVariant = Color(0xFFE0E0EE)
val LightGlassSurface = Color(0xDCFFFFFF)
val LightBorderSubtle = Color(0x1A11111A)
val LightTextPrimary = Color(0xFF10101A)
val LightTextSecondary = Color(0xFF56566E)
val LightTextTertiary = Color(0xFF84849C)

// --- SEMANTIC STATUS TOKENS ---
val StatusCompleted = Color(0xFF22C55E)   // İzledim / Bitirdim = Yeşil
val StatusInProgress = Color(0xFFF97316)  // Devam ediyor = Turuncu
val StatusWishlist = Color(0xFF3B82F6)    // İstek listesi = Mavi
val StatusDropped = Color(0xFFEF4444)     // Bıraktım = Kırmızı

// --- CLASSIC TIER LIST PALETTE ---
val TierSColor = Color(0xFFFF4D5E)        // S = Kırmızı
val TierAColor = Color(0xFFFF914D)        // A = Turuncu
val TierBColor = Color(0xFFFACC15)        // B = Sarı
val TierCColor = Color(0xFF22C55E)        // C = Yeşil
val TierDColor = Color(0xFF3B82F6)        // D = Mavi

val StarGold = Color(0xFFFFC947)

fun parseHexColor(hex: String, fallback: Color = ElectricViolet): Color {
    return try {
        val clean = hex.removePrefix("#")
        val colorInt = clean.toLong(16)
        when (clean.length) {
            6 -> Color(0xFF000000 or colorInt)
            8 -> Color(colorInt)
            else -> fallback
        }
    } catch (_: Exception) {
        fallback
    }
}
