package com.example.ui.theme

import androidx.compose.foundation.isSystemInDarkTheme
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
import androidx.compose.ui.graphics.lerp
import androidx.compose.ui.unit.dp
import com.example.core.AppPrefs

@Immutable
data class UchqunExtendedColors(
    val isDark: Boolean,
    val accent: Color,
    val accentSecondary: Color,
    val accentSoft: Color,
    val bgBase: Color,
    val glassSurface: Color,
    val glassStrong: Color,
    val glassRim: Color,
    val hairline: Color,
    val textPrimary: Color,
    val textMuted: Color,
    val bubbleMine: Color,
    val bubbleOther: Color,
    val bubbleMineText: Color,
    val bubbleOtherText: Color,
    val tickRead: Color,
    val tickSent: Color,
    val unreadBadge: Color,
    val unreadMuted: Color,
    val danger: Color,
    val success: Color,
    val warning: Color,
    val ghostGlow: Color
)

val LocalUchqunColors = staticCompositionLocalOf {
    UchqunExtendedColors(
        isDark = false,
        accent = Color(0xFF0C76EE),
        accentSecondary = Color(0xFF4CC9F0),
        accentSoft = Color(0x1F0C76EE),
        bgBase = UchqunPalette.LightBg,
        glassSurface = UchqunPalette.LightSurface,
        glassStrong = UchqunPalette.LightSurfaceStrong,
        glassRim = UchqunPalette.LightRim,
        hairline = UchqunPalette.LightOutline,
        textPrimary = UchqunPalette.LightText,
        textMuted = UchqunPalette.LightMuted,
        bubbleMine = UchqunPalette.LightBubbleMine,
        bubbleOther = UchqunPalette.LightBubbleOther,
        bubbleMineText = UchqunPalette.LightText,
        bubbleOtherText = UchqunPalette.LightText,
        tickRead = UchqunPalette.LightTickRead,
        tickSent = UchqunPalette.LightMuted,
        unreadBadge = UchqunPalette.LightUnread,
        unreadMuted = UchqunPalette.LightMutedBadge,
        danger = UchqunPalette.Danger,
        success = UchqunPalette.Success,
        warning = UchqunPalette.Warning,
        ghostGlow = UchqunPalette.GhostGlow
    )
}

val LocalAppPrefs = staticCompositionLocalOf { AppPrefs() }

private val UchqunShapes = Shapes(
    extraSmall = RoundedCornerShape(8.dp),
    small = RoundedCornerShape(12.dp),
    medium = RoundedCornerShape(18.dp),
    large = RoundedCornerShape(24.dp),
    extraLarge = RoundedCornerShape(30.dp)
)

@Composable
fun UchqunTheme(
    prefs: AppPrefs,
    content: @Composable () -> Unit
) {
    val systemDark = isSystemInDarkTheme()
    val isDark = when (prefs.themeMode) {
        "dark" -> true
        "light" -> false
        else -> systemDark
    }
    val preset = UchqunPalette.accentByHex(prefs.accentHex)
    val accent = if (isDark) preset.colorDark else preset.color

    val extended = if (isDark) {
        UchqunExtendedColors(
            isDark = true,
            accent = accent,
            accentSecondary = preset.auraSecondary,
            accentSoft = accent.copy(alpha = 0.2f),
            bgBase = UchqunPalette.DarkBg,
            glassSurface = UchqunPalette.DarkSurface,
            glassStrong = UchqunPalette.DarkSurfaceStrong,
            glassRim = UchqunPalette.DarkRim,
            hairline = UchqunPalette.DarkOutline,
            textPrimary = UchqunPalette.DarkText,
            textMuted = UchqunPalette.DarkMuted,
            bubbleMine = lerp(Color(0xFF16253E), accent, 0.34f),
            bubbleOther = UchqunPalette.DarkBubbleOther,
            bubbleMineText = Color(0xFFF8FAFC),
            bubbleOtherText = UchqunPalette.DarkText,
            tickRead = preset.colorDark,
            tickSent = UchqunPalette.DarkMuted,
            unreadBadge = accent,
            unreadMuted = UchqunPalette.DarkMutedBadge,
            danger = Color(0xFFF87171),
            success = Color(0xFF4ADE80),
            warning = Color(0xFFFBBF24),
            ghostGlow = Color(0xFF38BDF8)
        )
    } else {
        UchqunExtendedColors(
            isDark = false,
            accent = accent,
            accentSecondary = preset.auraSecondary,
            accentSoft = accent.copy(alpha = 0.14f),
            bgBase = UchqunPalette.LightBg,
            glassSurface = UchqunPalette.LightSurface,
            glassStrong = UchqunPalette.LightSurfaceStrong,
            glassRim = UchqunPalette.LightRim,
            hairline = UchqunPalette.LightOutline,
            textPrimary = UchqunPalette.LightText,
            textMuted = UchqunPalette.LightMuted,
            bubbleMine = lerp(Color(0xFFFFFFFF), accent, 0.18f),
            bubbleOther = UchqunPalette.LightBubbleOther,
            bubbleMineText = UchqunPalette.LightText,
            bubbleOtherText = UchqunPalette.LightText,
            tickRead = accent,
            tickSent = UchqunPalette.LightMuted,
            unreadBadge = accent,
            unreadMuted = UchqunPalette.LightMutedBadge,
            danger = UchqunPalette.Danger,
            success = UchqunPalette.Success,
            warning = UchqunPalette.Warning,
            ghostGlow = UchqunPalette.GhostGlow
        )
    }

    val colorScheme = if (isDark) {
        darkColorScheme(
            primary = accent,
            onPrimary = Color.White,
            primaryContainer = accent.copy(alpha = 0.25f),
            onPrimaryContainer = Color.White,
            secondary = preset.auraSecondary,
            onSecondary = Color(0xFF0A1220),
            background = extended.bgBase,
            onBackground = extended.textPrimary,
            surface = Color(0xFF10192B),
            onSurface = extended.textPrimary,
            surfaceVariant = Color(0xFF19243C),
            onSurfaceVariant = extended.textMuted,
            outline = extended.hairline,
            error = extended.danger
        )
    } else {
        lightColorScheme(
            primary = accent,
            onPrimary = Color.White,
            primaryContainer = accent.copy(alpha = 0.14f),
            onPrimaryContainer = accent,
            secondary = preset.auraSecondary,
            onSecondary = Color.White,
            background = extended.bgBase,
            onBackground = extended.textPrimary,
            surface = Color.White,
            onSurface = extended.textPrimary,
            surfaceVariant = Color(0xFFE7EFFA),
            onSurfaceVariant = extended.textMuted,
            outline = extended.hairline,
            error = extended.danger
        )
    }

    val typography = buildUchqunTypography(prefs.fontKey, prefs.fontSizeSp)

    CompositionLocalProvider(
        LocalUchqunColors provides extended,
        LocalAppPrefs provides prefs
    ) {
        MaterialTheme(
            colorScheme = colorScheme,
            typography = typography,
            shapes = UchqunShapes,
            content = content
        )
    }
}
