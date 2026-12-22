package com.wifilens.app.ui.theme

import android.app.Activity
import androidx.compose.foundation.isSystemInDarkTheme
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.darkColorScheme
import androidx.compose.material3.lightColorScheme
import androidx.compose.runtime.Composable
import androidx.compose.runtime.CompositionLocalProvider
import androidx.compose.runtime.SideEffect
import androidx.compose.runtime.staticCompositionLocalOf
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.platform.LocalView
import androidx.core.view.WindowCompat
import com.wifilens.app.data.wifi.ThemeMode

data class GlassColors(
    val isDark: Boolean,
    val backgroundTop: Color,
    val backgroundBottom: Color,
    val cardSurface: Color,
    val cardSurfaceElevated: Color,
    val cardBorder: Color,
    val specularHighlight: Color,
    val textPrimary: Color,
    val textSecondary: Color,
    val textTertiary: Color,
    val accent: Color,
    val accentSoft: Color,
    val divider: Color
)

private val DarkGlassColors = GlassColors(
    isDark = true,
    backgroundTop = DarkBackground,
    backgroundBottom = DarkBackgroundAlt,
    cardSurface = DarkGlassSurface,
    cardSurfaceElevated = DarkGlassSurfaceElevated,
    cardBorder = DarkGlassBorder,
    specularHighlight = DarkGlassHighlight,
    textPrimary = DarkTextPrimary,
    textSecondary = DarkTextSecondary,
    textTertiary = DarkTextTertiary,
    accent = ElectricBlue,
    accentSoft = Color(0x240A84FF),
    divider = Color(0x1FFFFFFF)
)

private val LightGlassColors = GlassColors(
    isDark = false,
    backgroundTop = LightBackground,
    backgroundBottom = LightBackgroundAlt,
    cardSurface = LightGlassSurface,
    cardSurfaceElevated = LightGlassSurfaceElevated,
    cardBorder = LightGlassBorder,
    specularHighlight = LightGlassHighlight,
    textPrimary = LightTextPrimary,
    textSecondary = LightTextSecondary,
    textTertiary = LightTextTertiary,
    accent = ElectricBlueLight,
    accentSoft = Color(0x1A0071E3),
    divider = Color(0x140F172A)
)

val LocalGlassColors = staticCompositionLocalOf { LightGlassColors }

private val DarkColorScheme = darkColorScheme(
    primary = ElectricBlue,
    onPrimary = Color.White,
    secondary = IceCyan,
    onSecondary = DarkBackground,
    background = DarkBackground,
    onBackground = DarkTextPrimary,
    surface = DarkGlassSurface,
    onSurface = DarkTextPrimary,
    surfaceVariant = DarkGlassSurfaceElevated,
    onSurfaceVariant = DarkTextSecondary,
    outline = DarkGlassBorder,
    error = SignalVeryWeak
)

private val LightColorScheme = lightColorScheme(
    primary = ElectricBlueLight,
    onPrimary = Color.White,
    secondary = ElectricBlue,
    onSecondary = Color.White,
    background = LightBackground,
    onBackground = LightTextPrimary,
    surface = LightGlassSurface,
    onSurface = LightTextPrimary,
    surfaceVariant = LightGlassSurfaceElevated,
    onSurfaceVariant = LightTextSecondary,
    outline = LightGlassBorder,
    error = SignalVeryWeak
)

@Composable
fun WiFiLensTheme(
    themeMode: ThemeMode = ThemeMode.SYSTEM,
    content: @Composable () -> Unit
) {
    val isDark = when (themeMode) {
        ThemeMode.LIGHT -> false
        ThemeMode.DARK -> true
        ThemeMode.SYSTEM -> isSystemInDarkTheme()
    }
    val glassColors = if (isDark) DarkGlassColors else LightGlassColors
    val colorScheme = if (isDark) DarkColorScheme else LightColorScheme

    val view = LocalView.current
    if (!view.isInEditMode) {
        SideEffect {
            val window = (view.context as? Activity)?.window
            if (window != null) {
                WindowCompat.getInsetsController(window, view).apply {
                    isAppearanceLightStatusBars = !isDark
                    isAppearanceLightNavigationBars = !isDark
                }
            }
        }
    }

    CompositionLocalProvider(LocalGlassColors provides glassColors) {
        MaterialTheme(
            colorScheme = colorScheme,
            typography = WiFiLensTypography,
            shapes = WiFiLensShapes,
            content = content
        )
    }
}
