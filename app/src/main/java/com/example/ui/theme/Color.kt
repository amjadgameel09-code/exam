package com.example.ui.theme

import androidx.compose.ui.graphics.Color

enum class AppColorTheme(
    val id: String,
    val arabicName: String,
    val shortName: String,
    val darkPrimary: Color,
    val darkPrimaryDeep: Color,
    val darkOnPrimary: Color,
    val darkAccent: Color,
    val lightPrimary: Color,
    val lightPrimaryDeep: Color,
    val lightOnPrimary: Color,
    val lightAccent: Color
) {
    ROYAL_EMERALD(
        id = "ROYAL_EMERALD",
        arabicName = "الزمرد الملكي",
        shortName = "زمرد",
        darkPrimary = Color(0xFF10B981),
        darkPrimaryDeep = Color(0xFF059669),
        darkOnPrimary = Color(0xFF031F16),
        darkAccent = Color(0xFFD9B462),
        lightPrimary = Color(0xFF059669),
        lightPrimaryDeep = Color(0xFF047857),
        lightOnPrimary = Color(0xFFFFFFFF),
        lightAccent = Color(0xFFB8923E)
    ),
    ROYAL_SAPPHIRE(
        id = "ROYAL_SAPPHIRE",
        arabicName = "الياقوت الأزرق",
        shortName = "ياقوت",
        darkPrimary = Color(0xFF3B82F6),
        darkPrimaryDeep = Color(0xFF2563EB),
        darkOnPrimary = Color(0xFF06152E),
        darkAccent = Color(0xFFD9B462),
        lightPrimary = Color(0xFF2563EB),
        lightPrimaryDeep = Color(0xFF1D4ED8),
        lightOnPrimary = Color(0xFFFFFFFF),
        lightAccent = Color(0xFFB8923E)
    ),
    OBSIDIAN_AMBER(
        id = "OBSIDIAN_AMBER",
        arabicName = "العنبر الذهبي",
        shortName = "عنبر",
        darkPrimary = Color(0xFFD9B462),
        darkPrimaryDeep = Color(0xFFB8923E),
        darkOnPrimary = Color(0xFF1A1203),
        darkAccent = Color(0xFF10B981),
        lightPrimary = Color(0xFFB8923E),
        lightPrimaryDeep = Color(0xFF967328),
        lightOnPrimary = Color(0xFFFFFFFF),
        lightAccent = Color(0xFF059669)
    ),
    MODERN_INDIGO(
        id = "MODERN_INDIGO",
        arabicName = "النيلي العصري",
        shortName = "نيلي",
        darkPrimary = Color(0xFF6366F1),
        darkPrimaryDeep = Color(0xFF4F46E5),
        darkOnPrimary = Color(0xFFFFFFFF),
        darkAccent = Color(0xFFD9B462),
        lightPrimary = Color(0xFF4F46E5),
        lightPrimaryDeep = Color(0xFF4338CA),
        lightOnPrimary = Color(0xFFFFFFFF),
        lightAccent = Color(0xFFB8923E)
    );

    companion object {
        fun fromId(id: String?): AppColorTheme =
            entries.firstOrNull { it.id == id } ?: ROYAL_EMERALD
    }
}

// Luxury Minimalist Dark Editorial Depth System
val DarkBackground = Color(0xFF06080C)
val DarkSurface = Color(0xFF0E1219)
val DarkSurfaceElevated = Color(0xFF151B26)
val DarkBorder = Color(0x0DFFFFFF)        // rgba(255, 255, 255, 0.05)
val DarkTopHighlight = Color(0x0FFFFFFF)  // inset top sheen rgba(255, 255, 255, 0.06)
val DarkGlassSurface = Color(0xD10E1219)  // rgba(14, 18, 25, 0.82)
val DarkGlassBorder = Color(0x14FFFFFF)   // rgba(255, 255, 255, 0.08)
val DarkTextPrimary = Color(0xFFF4F7FA)
val DarkQuranIvory = Color(0xFFFAF8F5)    // Warm readable ivory for Quranic script
val DarkTextSecondary = Color(0xFF8492A6)
val DarkTextMuted = Color(0xFF526071)
val DarkDanger = Color(0xFFE55353)
val DarkDangerContainer = Color(0xFF261114)
val DarkWarning = Color(0xFFD9B462)

// Refined Editorial Light Mode Canvas
val LightBackground = Color(0xFFF6F7F9)
val LightSurface = Color(0xFFFFFFFF)
val LightSurfaceElevated = Color(0xFFEDF1F5)
val LightBorder = Color(0x100E1219)       // rgba(14, 18, 25, 0.06)
val LightTopHighlight = Color(0x14FFFFFF)
val LightGlassSurface = Color(0xEBFFFFFF)
val LightGlassBorder = Color(0x140E1219)
val LightTextPrimary = Color(0xFF0C1017)
val LightQuranInk = Color(0xFF14181F)
val LightTextSecondary = Color(0xFF566375)
val LightTextMuted = Color(0xFF8C98A9)
val LightDanger = Color(0xFFDC2626)
val LightDangerContainer = Color(0xFFFEE2E2)
val LightWarning = Color(0xFFB8923E)
