package com.example.ui.theme

import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Shapes
import androidx.compose.material3.darkColorScheme
import androidx.compose.material3.lightColorScheme
import androidx.compose.runtime.Composable
import androidx.compose.runtime.CompositionLocalProvider
import androidx.compose.runtime.Immutable
import androidx.compose.runtime.staticCompositionLocalOf
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.unit.dp

@Immutable
data class LzPalette(
    val isDark: Boolean,
    val glassSurface: Color,
    val glassSurfaceStrong: Color,
    val glassBorder: Color,
    val textPrimary: Color,
    val textSecondary: Color,
    val subtleChip: Color,
    val scrim: Color
)

val LocalLzPalette = staticCompositionLocalOf {
    LzPalette(
        isDark = true,
        glassSurface = DarkGlass,
        glassSurfaceStrong = Color(0xCC161328),
        glassBorder = DarkGlassBorder,
        textPrimary = DarkTextPrimary,
        textSecondary = DarkTextSecondary,
        subtleChip = Color(0x28FFFFFF),
        scrim = Color(0xAA06050E)
    )
}

private val LzDarkColorScheme = darkColorScheme(
    primary = NeonLavender,
    onPrimary = Color(0xFF140D2A),
    primaryContainer = Color(0xFF33265A),
    onPrimaryContainer = Color(0xFFEBE4FF),
    secondary = NeonPink,
    onSecondary = Color(0xFF2E081C),
    secondaryContainer = Color(0xFF4A1B35),
    onSecondaryContainer = Color(0xFFFFDCEB),
    tertiary = NeonMint,
    onTertiary = Color(0xFF042619),
    background = DarkBg,
    onBackground = DarkTextPrimary,
    surface = DarkSurface,
    onSurface = DarkTextPrimary,
    surfaceVariant = DarkSurfaceElevated,
    onSurfaceVariant = DarkTextSecondary,
    outline = Color(0x38FFFFFF),
    outlineVariant = Color(0x20FFFFFF)
)

private val LzLightColorScheme = lightColorScheme(
    primary = Color(0xFF7B57E8),
    onPrimary = Color.White,
    primaryContainer = Color(0xFFECE6FF),
    onPrimaryContainer = Color(0xFF28125E),
    secondary = Color(0xFFE04890),
    onSecondary = Color.White,
    secondaryContainer = Color(0xFFFFE3F0),
    onSecondaryContainer = Color(0xFF450B26),
    tertiary = Color(0xFF1EA87A),
    onTertiary = Color.White,
    background = LightBg,
    onBackground = LightTextPrimary,
    surface = LightSurface,
    onSurface = LightTextPrimary,
    surfaceVariant = LightSurfaceElevated,
    onSurfaceVariant = LightTextSecondary,
    outline = Color(0x336C5AD6),
    outlineVariant = Color(0x1C6C5AD6)
)

val LzShapes = Shapes(
    small = RoundedCornerShape(12.dp),
    medium = RoundedCornerShape(18.dp),
    large = RoundedCornerShape(24.dp),
    extraLarge = RoundedCornerShape(32.dp)
)

@Composable
fun LzMusicTheme(
    darkTheme: Boolean = true,
    content: @Composable () -> Unit
) {
    val colorScheme = if (darkTheme) LzDarkColorScheme else LzLightColorScheme
    val palette = if (darkTheme) {
        LzPalette(
            isDark = true,
            glassSurface = Color(0x66161329),
            glassSurfaceStrong = Color(0xD9120F22),
            glassBorder = Color(0x38FFFFFF),
            textPrimary = DarkTextPrimary,
            textSecondary = DarkTextSecondary,
            subtleChip = Color(0x26FFFFFF),
            scrim = Color(0xB806050E)
        )
    } else {
        LzPalette(
            isDark = false,
            glassSurface = Color(0xBAFFFFFF),
            glassSurfaceStrong = Color(0xEBFFFFFF),
            glassBorder = Color(0x387B57E8),
            textPrimary = LightTextPrimary,
            textSecondary = LightTextSecondary,
            subtleChip = Color(0x186C5AD6),
            scrim = Color(0x88241C42)
        )
    }

    CompositionLocalProvider(LocalLzPalette provides palette) {
        MaterialTheme(
            colorScheme = colorScheme,
            typography = LzTypography,
            shapes = LzShapes,
            content = content
        )
    }
}
