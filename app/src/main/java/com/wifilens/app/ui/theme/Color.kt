package com.wifilens.app.ui.theme

import androidx.compose.ui.graphics.Color
import com.wifilens.app.data.wifi.SignalQuality

// Official WiFi Lens Brand Palette
val BrandCyan = Color(0xFF35D8CE)
val BrandBlue = Color(0xFF438CF4)
val ElectricBlue = Color(0xFF438CF4)
val ElectricBlueLight = Color(0xFF438CF4)
val IceCyan = Color(0xFF35D8CE)
val SoftBlueTint = Color(0x1F438CF4)

// Primary Light Palette (White Frosted Liquid Glass)
val LightBackground = Color(0xFFF2F5F9)
val LightBackgroundAlt = Color(0xFFE9EFF6)
val LightGlassSurface = Color(0xD8FFFFFF)
val LightGlassSurfaceElevated = Color(0xECFFFFFF)
val LightGlassBorder = Color(0xD9FFFFFF)
val LightGlassHighlight = Color(0xFFFFFFFF)
val LightTextPrimary = Color(0xFF172B42)
val LightTextSecondary = Color(0xFF718096)
val LightTextTertiary = Color(0xFF94A3B8)

// Secondary Dark Palette (Slate Navy Glass)
val DarkBackground = Color(0xFF0B1220)
val DarkBackgroundAlt = Color(0xFF111B2E)
val DarkGlassSurface = Color(0xC8152033)
val DarkGlassSurfaceElevated = Color(0xDC1C2A42)
val DarkGlassBorder = Color(0x26FFFFFF)
val DarkGlassHighlight = Color(0x1AFFFFFF)
val DarkTextPrimary = Color(0xFFF2F5F9)
val DarkTextSecondary = Color(0xFFA0AEC0)
val DarkTextTertiary = Color(0xFF6B7C93)

// Semantic Signal Colors
val SignalExcellent = Color(0xFF16C47F)
val SignalGood = Color(0xFF35D8CE)
val SignalFair = Color(0xFF438CF4)
val SignalWeak = Color(0xFFF59E0B)
val SignalVeryWeak = Color(0xFFEF4444)
val SignalNeutral = Color(0xFF94A3B8)

// Band Colors
val Band24Color = Color(0xFF438CF4)
val Band5Color = Color(0xFF35D8CE)
val Band6Color = Color(0xFF7C3AED)

fun SignalQuality.color(): Color = when (this) {
    SignalQuality.EXCELLENT -> SignalExcellent
    SignalQuality.GOOD -> SignalGood
    SignalQuality.FAIR -> SignalFair
    SignalQuality.WEAK -> SignalWeak
    SignalQuality.VERY_WEAK -> SignalVeryWeak
    SignalQuality.UNAVAILABLE -> SignalNeutral
}
