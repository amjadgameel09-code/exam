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
import androidx.compose.ui.platform.LocalLayoutDirection
import androidx.compose.ui.unit.LayoutDirection
import androidx.compose.ui.unit.dp

@Immutable
data class MiqyasExtraColors(
    val border: Color,
    val topHighlight: Color,
    val surfaceElevated: Color,
    val glassSurface: Color,
    val glassBorder: Color,
    val quranText: Color,
    val textSecondary: Color,
    val textMuted: Color,
    val primarySoft: Color,
    val primaryDeep: Color,
    val accent: Color,
    val accentSoft: Color,
    val warning: Color,
    val warningSoft: Color,
    val danger: Color,
    val dangerSoft: Color,
    val ambientGlow: Color,
    val isDark: Boolean,
    val palette: AppColorTheme
)

val LocalMiqyasColors = staticCompositionLocalOf {
    MiqyasExtraColors(
        border = DarkBorder,
        topHighlight = DarkTopHighlight,
        surfaceElevated = DarkSurfaceElevated,
        glassSurface = DarkGlassSurface,
        glassBorder = DarkGlassBorder,
        quranText = DarkQuranIvory,
        textSecondary = DarkTextSecondary,
        textMuted = DarkTextMuted,
        primarySoft = AppColorTheme.ROYAL_EMERALD.darkPrimary.copy(alpha = 0.12f),
        primaryDeep = AppColorTheme.ROYAL_EMERALD.darkPrimaryDeep,
        accent = AppColorTheme.ROYAL_EMERALD.darkAccent,
        accentSoft = AppColorTheme.ROYAL_EMERALD.darkAccent.copy(alpha = 0.08f),
        warning = DarkWarning,
        warningSoft = DarkWarning.copy(alpha = 0.09f),
        danger = DarkDanger,
        dangerSoft = DarkDanger.copy(alpha = 0.11f),
        ambientGlow = AppColorTheme.ROYAL_EMERALD.darkPrimary.copy(alpha = 0.07f),
        isDark = true,
        palette = AppColorTheme.ROYAL_EMERALD
    )
}

private val MiqyasShapes = Shapes(
    small = RoundedCornerShape(10.dp),
    medium = RoundedCornerShape(16.dp),
    large = RoundedCornerShape(20.dp),
    extraLarge = RoundedCornerShape(28.dp)
)

@Composable
fun MiqyasTheme(
    darkTheme: Boolean = true,
    palette: AppColorTheme = AppColorTheme.ROYAL_EMERALD,
    content: @Composable () -> Unit
) {
    val colorScheme = if (darkTheme) {
        darkColorScheme(
            primary = palette.darkPrimary,
            onPrimary = palette.darkOnPrimary,
            primaryContainer = palette.darkPrimary.copy(alpha = 0.13f),
            onPrimaryContainer = palette.darkPrimary,
            secondary = palette.darkAccent,
            onSecondary = DarkBackground,
            secondaryContainer = DarkSurfaceElevated,
            onSecondaryContainer = palette.darkAccent,
            background = DarkBackground,
            onBackground = DarkTextPrimary,
            surface = DarkSurface,
            onSurface = DarkTextPrimary,
            surfaceVariant = DarkSurfaceElevated,
            onSurfaceVariant = DarkTextSecondary,
            outline = DarkBorder,
            outlineVariant = DarkBorder,
            error = DarkDanger,
            onError = DarkTextPrimary,
            errorContainer = DarkDangerContainer,
            onErrorContainer = Color(0xFFFECACA)
        )
    } else {
        lightColorScheme(
            primary = palette.lightPrimary,
            onPrimary = palette.lightOnPrimary,
            primaryContainer = palette.lightPrimary.copy(alpha = 0.10f),
            onPrimaryContainer = palette.lightPrimary,
            secondary = palette.lightAccent,
            onSecondary = LightSurface,
            secondaryContainer = LightSurfaceElevated,
            onSecondaryContainer = palette.lightAccent,
            background = LightBackground,
            onBackground = LightTextPrimary,
            surface = LightSurface,
            onSurface = LightTextPrimary,
            surfaceVariant = LightSurfaceElevated,
            onSurfaceVariant = LightTextSecondary,
            outline = LightBorder,
            outlineVariant = LightBorder,
            error = LightDanger,
            onError = LightSurface,
            errorContainer = LightDangerContainer,
            onErrorContainer = Color(0xFF991B1B)
        )
    }

    val extraColors = if (darkTheme) {
        MiqyasExtraColors(
            border = DarkBorder,
            topHighlight = DarkTopHighlight,
            surfaceElevated = DarkSurfaceElevated,
            glassSurface = DarkGlassSurface,
            glassBorder = DarkGlassBorder,
            quranText = DarkQuranIvory,
            textSecondary = DarkTextSecondary,
            textMuted = DarkTextMuted,
            primarySoft = palette.darkPrimary.copy(alpha = 0.12f),
            primaryDeep = palette.darkPrimaryDeep,
            accent = palette.darkAccent,
            accentSoft = palette.darkAccent.copy(alpha = 0.08f),
            warning = DarkWarning,
            warningSoft = DarkWarning.copy(alpha = 0.09f),
            danger = DarkDanger,
            dangerSoft = DarkDanger.copy(alpha = 0.11f),
            ambientGlow = palette.darkPrimary.copy(alpha = 0.07f),
            isDark = true,
            palette = palette
        )
    } else {
        MiqyasExtraColors(
            border = LightBorder,
            topHighlight = LightTopHighlight,
            surfaceElevated = LightSurfaceElevated,
            glassSurface = LightGlassSurface,
            glassBorder = LightGlassBorder,
            quranText = LightQuranInk,
            textSecondary = LightTextSecondary,
            textMuted = LightTextMuted,
            primarySoft = palette.lightPrimary.copy(alpha = 0.10f),
            primaryDeep = palette.lightPrimaryDeep,
            accent = palette.lightAccent,
            accentSoft = palette.lightAccent.copy(alpha = 0.08f),
            warning = LightWarning,
            warningSoft = LightWarning.copy(alpha = 0.09f),
            danger = LightDanger,
            dangerSoft = LightDanger.copy(alpha = 0.10f),
            ambientGlow = palette.lightPrimary.copy(alpha = 0.05f),
            isDark = false,
            palette = palette
        )
    }

    CompositionLocalProvider(
        LocalLayoutDirection provides LayoutDirection.Rtl,
        LocalMiqyasColors provides extraColors
    ) {
        MaterialTheme(
            colorScheme = colorScheme,
            typography = MiqyasTypography,
            shapes = MiqyasShapes,
            content = content
        )
    }
}
