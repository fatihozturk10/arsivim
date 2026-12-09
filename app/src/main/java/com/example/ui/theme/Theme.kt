package com.example.ui.theme

import android.app.Activity
import androidx.compose.foundation.isSystemInDarkTheme
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Shapes
import androidx.compose.material3.darkColorScheme
import androidx.compose.material3.lightColorScheme
import androidx.compose.runtime.Composable
import androidx.compose.runtime.CompositionLocalProvider
import androidx.compose.runtime.Immutable
import androidx.compose.runtime.SideEffect
import androidx.compose.runtime.staticCompositionLocalOf
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.platform.LocalView
import androidx.compose.ui.unit.dp
import androidx.core.view.WindowCompat
import com.example.data.ThemePreference

@Immutable
data class ArsivimExtendedColors(
    val isDark: Boolean,
    val glassSurface: Color,
    val elevatedSurface: Color,
    val borderSubtle: Color,
    val textTertiary: Color,
    val accentBright: Color,
    val statusCompleted: Color = StatusCompleted,
    val statusInProgress: Color = StatusInProgress,
    val statusWishlist: Color = StatusWishlist,
    val statusDropped: Color = StatusDropped,
    val starGold: Color = StarGold
)

val LocalArsivimColors = staticCompositionLocalOf {
    ArsivimExtendedColors(
        isDark = true,
        glassSurface = DarkGlassSurface,
        elevatedSurface = DarkSurfaceElevated,
        borderSubtle = DarkBorderSubtle,
        textTertiary = DarkTextTertiary,
        accentBright = ElectricVioletBright
    )
}

private val ArsivimDarkColorScheme = darkColorScheme(
    primary = ElectricViolet,
    onPrimary = Color.White,
    primaryContainer = Color(0xFF281F4D),
    onPrimaryContainer = ElectricVioletBright,
    secondary = ElectricVioletBright,
    onSecondary = Color(0xFF140D2E),
    secondaryContainer = DarkSurfaceVariant,
    onSecondaryContainer = DarkTextPrimary,
    tertiary = StarGold,
    onTertiary = Color(0xFF211800),
    background = DarkBackground,
    onBackground = DarkTextPrimary,
    surface = DarkSurface,
    onSurface = DarkTextPrimary,
    surfaceVariant = DarkSurfaceVariant,
    onSurfaceVariant = DarkTextSecondary,
    outline = DarkBorderSubtle,
    outlineVariant = Color(0xFF2B2B3F),
    error = StatusDropped,
    onError = Color.White
)

private val ArsivimLightColorScheme = lightColorScheme(
    primary = ElectricViolet,
    onPrimary = Color.White,
    primaryContainer = Color(0xFFEBE6FF),
    onPrimaryContainer = ElectricVioletDeep,
    secondary = ElectricVioletDeep,
    onSecondary = Color.White,
    secondaryContainer = LightSurfaceVariant,
    onSecondaryContainer = LightTextPrimary,
    tertiary = Color(0xFFD99400),
    onTertiary = Color.White,
    background = LightBackground,
    onBackground = LightTextPrimary,
    surface = LightSurface,
    onSurface = LightTextPrimary,
    surfaceVariant = LightSurfaceVariant,
    onSurfaceVariant = LightTextSecondary,
    outline = LightBorderSubtle,
    outlineVariant = Color(0xFFD4D4E4),
    error = StatusDropped,
    onError = Color.White
)

val ArsivimShapes = Shapes(
    extraSmall = RoundedCornerShape(8.dp),
    small = RoundedCornerShape(12.dp),   // Poster corners = 12dp
    medium = RoundedCornerShape(16.dp),  // Card corners = 16dp
    large = RoundedCornerShape(20.dp),
    extraLarge = RoundedCornerShape(28.dp)
)

@Composable
fun ArsivimTheme(
    themePreference: ThemePreference = ThemePreference.DARK,
    content: @Composable () -> Unit
) {
    val darkTheme = when (themePreference) {
        ThemePreference.DARK -> true
        ThemePreference.LIGHT -> false
        ThemePreference.SYSTEM -> isSystemInDarkTheme()
    }

    val colorScheme = if (darkTheme) ArsivimDarkColorScheme else ArsivimLightColorScheme
    val extendedColors = if (darkTheme) {
        ArsivimExtendedColors(
            isDark = true,
            glassSurface = DarkGlassSurface,
            elevatedSurface = DarkSurfaceElevated,
            borderSubtle = DarkBorderSubtle,
            textTertiary = DarkTextTertiary,
            accentBright = ElectricVioletBright
        )
    } else {
        ArsivimExtendedColors(
            isDark = false,
            glassSurface = LightGlassSurface,
            elevatedSurface = LightSurfaceElevated,
            borderSubtle = LightBorderSubtle,
            textTertiary = LightTextTertiary,
            accentBright = ElectricVioletDeep
        )
    }

    val view = LocalView.current
    if (!view.isInEditMode) {
        SideEffect {
            val window = (view.context as? Activity)?.window
            if (window != null) {
                WindowCompat.getInsetsController(window, view).isAppearanceLightStatusBars = !darkTheme
                WindowCompat.getInsetsController(window, view).isAppearanceLightNavigationBars = !darkTheme
            }
        }
    }

    CompositionLocalProvider(LocalArsivimColors provides extendedColors) {
        MaterialTheme(
            colorScheme = colorScheme,
            typography = ArsivimTypography,
            shapes = ArsivimShapes,
            content = content
        )
    }
}
