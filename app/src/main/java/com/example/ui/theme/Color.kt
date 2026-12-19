package com.example.ui.theme

import androidx.compose.ui.graphics.Color

data class AccentPreset(
    val hex: String,
    val nameUz: String,
    val color: Color,
    val colorDark: Color,
    val softTint: Color,
    val auraSecondary: Color
)

object UchqunPalette {
    val Accents = listOf(
        AccentPreset(
            hex = "#0C76EE",
            nameUz = "Uchqun",
            color = Color(0xFF0C76EE),
            colorDark = Color(0xFF3E9BFF),
            softTint = Color(0x1F0C76EE),
            auraSecondary = Color(0xFF4CC9F0)
        ),
        AccentPreset(
            hex = "#4B4DED",
            nameUz = "Indigo",
            color = Color(0xFF4B4DED),
            colorDark = Color(0xFF7B80FF),
            softTint = Color(0x1F4B4DED),
            auraSecondary = Color(0xFF9B5DE5)
        ),
        AccentPreset(
            hex = "#16A34A",
            nameUz = "Zumrad",
            color = Color(0xFF16A34A),
            colorDark = Color(0xFF34D399),
            softTint = Color(0x1F16A34A),
            auraSecondary = Color(0xFF2DD4BF)
        ),
        AccentPreset(
            hex = "#8B5CF6",
            nameUz = "Binafsha",
            color = Color(0xFF8B5CF6),
            colorDark = Color(0xFFA78BFA),
            softTint = Color(0x1F8B5CF6),
            auraSecondary = Color(0xFFF472B6)
        ),
        AccentPreset(
            hex = "#E11D48",
            nameUz = "Atirgul",
            color = Color(0xFFE11D48),
            colorDark = Color(0xFFFB7185),
            softTint = Color(0x1FE11D48),
            auraSecondary = Color(0xFFFB923C)
        ),
        AccentPreset(
            hex = "#EA580C",
            nameUz = "Kahrabo",
            color = Color(0xFFEA580C),
            colorDark = Color(0xFFFB923C),
            softTint = Color(0x1FEA580C),
            auraSecondary = Color(0xFFFACC15)
        )
    )

    fun accentByHex(hex: String): AccentPreset =
        Accents.firstOrNull { it.hex.equals(hex, ignoreCase = true) } ?: Accents.first()

    // Light liquid glass tokens
    val LightBg = Color(0xFFF2F6FC)
    val LightSurface = Color(0xC9FFFFFF)
    val LightSurfaceStrong = Color(0xECFFFFFF)
    val LightRim = Color(0xCCFFFFFF)
    val LightOutline = Color(0x1814213D)
    val LightText = Color(0xFF0E172A)
    val LightMuted = Color(0xFF64748B)
    val LightBubbleOther = Color(0xEBFFFFFF)
    val LightBubbleMine = Color(0xFFDCF0FF)
    val LightTickRead = Color(0xFF0C76EE)
    val LightUnread = Color(0xFF0C76EE)
    val LightMutedBadge = Color(0xFF94A3B8)

    // Dark liquid glass tokens
    val DarkBg = Color(0xFF070C17)
    val DarkSurface = Color(0x9E141E33)
    val DarkSurfaceStrong = Color(0xCC162138)
    val DarkRim = Color(0x28FFFFFF)
    val DarkOutline = Color(0x24FFFFFF)
    val DarkText = Color(0xFFF1F5F9)
    val DarkMuted = Color(0xFF94A3B8)
    val DarkBubbleOther = Color(0xD91A253D)
    val DarkBubbleMine = Color(0xFF1A3A63)
    val DarkTickRead = Color(0xFF56B2FF)
    val DarkUnread = Color(0xFF3E9BFF)
    val DarkMutedBadge = Color(0xFF475569)

    // Status & utility
    val Success = Color(0xFF16A34A)
    val Warning = Color(0xFFF59E0B)
    val Danger = Color(0xFFEF4444)
    val GhostGlow = Color(0xFF38BDF8)

    // Vibrant Telegram-like avatar gradients
    val AvatarPairs = listOf(
        Color(0xFF0C76EE) to Color(0xFF38BDF8),
        Color(0xFF8B5CF6) to Color(0xFFEC4899),
        Color(0xFF10B981) to Color(0xFF06B6D4),
        Color(0xFFF97316) to Color(0xFFFACC15),
        Color(0xFFEF4444) to Color(0xFFF472B6),
        Color(0xFF6366F1) to Color(0xFF22D3EE),
        Color(0xFF14B8A6) to Color(0xFF84CC16)
    )
}
