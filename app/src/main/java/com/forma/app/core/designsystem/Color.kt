package com.forma.app.core.designsystem

import androidx.compose.runtime.Immutable
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.luminance

// ========================================================
// 1. MONOCHROME MINIMALIST (BLACK & WHITE)
// ========================================================
val MonoLightBg = Color(0xFFF8F9FA)
val MonoLightSurface = Color(0xFFFFFFFF)
val MonoLightSurfaceVariant = Color(0xFFEEF0F2)
val MonoLightBorder = Color(0xFFE2E4E8)
val MonoLightAccent = Color(0xFF111111)
val MonoLightAccentMuted = Color(0xFFCBD0D6)
val MonoLightAccentSoft = Color(0xFFE9ECEF)
val MonoLightTextPrimary = Color(0xFF0A0A0A)
val MonoLightTextSecondary = Color(0xFF6B7280)
val MonoLightTextTertiary = Color(0xFF9CA3AF)
val MonoLightOnAccent = Color(0xFFFFFFFF)

val MonoDarkBg = Color(0xFF09090A) // Deep velvet carbon obsidian
val MonoDarkSurface = Color(0xFF131315) // Crisp matte card
val MonoDarkSurfaceVariant = Color(0xFF1C1C20) // Inner elevated glass layer
val MonoDarkBorder = Color(0xFF29292E) // Fine architectural hairline
val MonoDarkAccent = Color(0xFFEBEBE8) // Warm editorial chalk accent
val MonoDarkAccentMuted = Color(0xFF6E6E74)
val MonoDarkAccentSoft = Color(0xFF222226)
val MonoDarkTextPrimary = Color(0xFFF5F5F3)
val MonoDarkTextSecondary = Color(0xFFA1A1A8)
val MonoDarkTextTertiary = Color(0xFF6A6A72)
val MonoDarkOnAccent = Color(0xFF0C0C0E)

// ========================================================
// 3. MATCHA & OAT (#A8C686 SOFT CREAMY SAGE - MOSAIK HARMONY)
// ========================================================
val MatchaLightBg = Color(0xFFF6F7F1)
val MatchaLightSurface = Color(0xFFFFFFFF)
val MatchaLightSurfaceVariant = Color(0xFFECEFE4)
val MatchaLightBorder = Color(0xFFDCE2D1)
val MatchaLightAccent = Color(0xFFA8C686)
val MatchaLightAccentMuted = Color(0xFFD5E4C3)
val MatchaLightAccentSoft = Color(0xFFEDF3E4)
val MatchaLightTextPrimary = Color(0xFF161D13)
val MatchaLightTextSecondary = Color(0xFF566350)
val MatchaLightTextTertiary = Color(0xFF889481)
val MatchaLightOnAccent = Color(0xFF1A2416)

val MatchaDarkBg = Color(0xFF0B0D0C) // Silky obsidian slate
val MatchaDarkSurface = Color(0xFF141715) // Crisp matte graphite card
val MatchaDarkSurfaceVariant = Color(0xFF1D221E) // Soft elevated pill container
val MatchaDarkBorder = Color(0xFF28302A) // Clean hairline rim
val MatchaDarkAccent = Color(0xFFA8C686) // Signature luminous Matcha Oat
val MatchaDarkAccentMuted = Color(0xFF4F6B3A)
val MatchaDarkAccentSoft = Color(0xFF1E291A)
val MatchaDarkTextPrimary = Color(0xFFF4F6F1)
val MatchaDarkTextSecondary = Color(0xFF9CA898)
val MatchaDarkTextTertiary = Color(0xFF677264)
val MatchaDarkOnAccent = Color(0xFF0E140B)

// ========================================================
// 3. LAVENDER (SERENE PASTEL)
// ========================================================
val LavenderLightBg = Color(0xFFF8F6FA)
val LavenderLightSurface = Color(0xFFFFFFFF)
val LavenderLightSurfaceVariant = Color(0xFFEFEBF5)
val LavenderLightBorder = Color(0xFFE4DCED)
val LavenderLightAccent = Color(0xFF7C6BA1)
val LavenderLightAccentMuted = Color(0xFFE0D7F0)
val LavenderLightAccentSoft = Color(0xFFF0EBF9)
val LavenderLightTextPrimary = Color(0xFF241E30)
val LavenderLightTextSecondary = Color(0xFF706780)
val LavenderLightTextTertiary = Color(0xFFA096B0)
val LavenderLightOnAccent = Color(0xFFFFFFFF)

val LavenderDarkBg = Color(0xFF0B0B0F) // Midnight obsidian base
val LavenderDarkSurface = Color(0xFF14131B) // Elevated twilight card
val LavenderDarkSurfaceVariant = Color(0xFF1E1C28)
val LavenderDarkBorder = Color(0xFF2D2A3C)
val LavenderDarkAccent = Color(0xFFB8A7E8) // Luminous soft iris
val LavenderDarkAccentMuted = Color(0xFF5A4A88)
val LavenderDarkAccentSoft = Color(0xFF221E33)
val LavenderDarkTextPrimary = Color(0xFFF6F4FC)
val LavenderDarkTextSecondary = Color(0xFFA39CB8)
val LavenderDarkTextTertiary = Color(0xFF6D6682)
val LavenderDarkOnAccent = Color(0xFF100D18)

@Immutable
data class StructuredColorScheme(
    val background: Color,
    val surface: Color,
    val surfaceVariant: Color,
    val border: Color,
    val textPrimary: Color,
    val textSecondary: Color,
    val textTertiary: Color,
    val accent: Color,
    val accentMuted: Color,
    val accentSoft: Color,
    val onAccent: Color,
    val timelineLine: Color,
    val isDark: Boolean
) {
    /** High-contrast accent safe for small typography and thin strokes on light surfaces. */
    val readableAccent: Color
        get() = if (!isDark && accent.luminance() > 0.42f) Color(0xFF527038) else accent
}

// 1. Monochrome Schemes
val MonoLightColorScheme = StructuredColorScheme(
    background = MonoLightBg,
    surface = MonoLightSurface,
    surfaceVariant = MonoLightSurfaceVariant,
    border = MonoLightBorder,
    textPrimary = MonoLightTextPrimary,
    textSecondary = MonoLightTextSecondary,
    textTertiary = MonoLightTextTertiary,
    accent = MonoLightAccent,
    accentMuted = MonoLightAccentMuted,
    accentSoft = MonoLightAccentSoft,
    onAccent = MonoLightOnAccent,
    timelineLine = MonoLightBorder,
    isDark = false
)

val MonoDarkColorScheme = StructuredColorScheme(
    background = MonoDarkBg,
    surface = MonoDarkSurface,
    surfaceVariant = MonoDarkSurfaceVariant,
    border = MonoDarkBorder,
    textPrimary = MonoDarkTextPrimary,
    textSecondary = MonoDarkTextSecondary,
    textTertiary = MonoDarkTextTertiary,
    accent = MonoDarkAccent,
    accentMuted = MonoDarkAccentMuted,
    accentSoft = MonoDarkAccentSoft,
    onAccent = MonoDarkOnAccent, // Black on White
    timelineLine = MonoDarkBorder,
    isDark = true
)

// 3. Matcha Schemes (Default)
val MatchaLightColorScheme = StructuredColorScheme(
    background = MatchaLightBg,
    surface = MatchaLightSurface,
    surfaceVariant = MatchaLightSurfaceVariant,
    border = MatchaLightBorder,
    textPrimary = MatchaLightTextPrimary,
    textSecondary = MatchaLightTextSecondary,
    textTertiary = MatchaLightTextTertiary,
    accent = MatchaLightAccent,
    accentMuted = MatchaLightAccentMuted,
    accentSoft = MatchaLightAccentSoft,
    onAccent = MatchaLightOnAccent,
    timelineLine = MatchaLightBorder,
    isDark = false
)

val MatchaDarkColorScheme = StructuredColorScheme(
    background = MatchaDarkBg,
    surface = MatchaDarkSurface,
    surfaceVariant = MatchaDarkSurfaceVariant,
    border = MatchaDarkBorder,
    textPrimary = MatchaDarkTextPrimary,
    textSecondary = MatchaDarkTextSecondary,
    textTertiary = MatchaDarkTextTertiary,
    accent = MatchaDarkAccent,
    accentMuted = MatchaDarkAccentMuted,
    accentSoft = MatchaDarkAccentSoft,
    onAccent = MatchaDarkOnAccent,
    timelineLine = MatchaDarkBorder,
    isDark = true
)

// 3. Lavender Schemes
val LavenderLightColorScheme = StructuredColorScheme(
    background = LavenderLightBg,
    surface = LavenderLightSurface,
    surfaceVariant = LavenderLightSurfaceVariant,
    border = LavenderLightBorder,
    textPrimary = LavenderLightTextPrimary,
    textSecondary = LavenderLightTextSecondary,
    textTertiary = LavenderLightTextTertiary,
    accent = LavenderLightAccent,
    accentMuted = LavenderLightAccentMuted,
    accentSoft = LavenderLightAccentSoft,
    onAccent = LavenderLightOnAccent,
    timelineLine = LavenderLightBorder,
    isDark = false
)

val LavenderDarkColorScheme = StructuredColorScheme(
    background = LavenderDarkBg,
    surface = LavenderDarkSurface,
    surfaceVariant = LavenderDarkSurfaceVariant,
    border = LavenderDarkBorder,
    textPrimary = LavenderDarkTextPrimary,
    textSecondary = LavenderDarkTextSecondary,
    textTertiary = LavenderDarkTextTertiary,
    accent = LavenderDarkAccent,
    accentMuted = LavenderDarkAccentMuted,
    accentSoft = LavenderDarkAccentSoft,
    onAccent = LavenderDarkOnAccent,
    timelineLine = LavenderDarkBorder,
    isDark = true
)

// Aliases
typealias FormaColorScheme = StructuredColorScheme
typealias NotionColorScheme = StructuredColorScheme
val DefaultSageColors = MatchaLightColorScheme
val LightNotionColors = MatchaLightColorScheme
val DarkNotionColors = MatchaDarkColorScheme
val LightStructuredColors = MatchaLightColorScheme
val DarkStructuredColors = MatchaDarkColorScheme
val NotionAccent = MatchaLightAccent
val NotionAccentMuted = MatchaLightAccentMuted
val NotionWhite = Color(0xFFFFFFFF)
val StructuredAccentBlue = MatchaLightAccent
val StructuredAccentBlueMuted = MatchaLightAccentMuted
val ObsidianBlackBg = Color(0xFF0E140D)
val PureWhiteText = Color(0xFFFFFFFF)
val PureWhiteAccent = Color(0xFFFFFFFF)
val SilverSecondaryText = Color(0xFF9E9E9E)
val SubtleDarkBorder = MatchaDarkBorder
val CleanLightBg = MatchaLightBg
val CleanLightSurface = MatchaLightSurface
val CleanLightSurfaceVariant = MatchaLightSurfaceVariant
val CleanLightBorder = MatchaLightBorder
val DeepCharcoalLightText = MatchaLightTextPrimary
val SlateLightSecondaryText = MatchaLightTextSecondary
val ObsidianDeepBg = MatchaDarkBg
val TitaniumElevatedSurface = MatchaDarkSurface
val TitaniumCardSurface = MatchaDarkSurfaceVariant
val LuxuryBorder = MatchaDarkBorder
val TextBrilliantWhite = Color(0xFFFFFFFF)
val TextSilverSlate = MatchaDarkTextSecondary
val TextMutedGraphite = MatchaDarkTextTertiary
val LuxuryIceBlue = MatchaDarkAccent
val LuxuryIceBlueGlow = MatchaDarkAccentMuted

val BehanceCreamBg = MatchaLightBg
val BehanceCardWhite = Color(0xFFFFFFFF)
val BehanceCardElevated = Color(0xFFFAF9F6)
val BehanceBorder = MatchaLightBorder
val BehanceForestGreen = MatchaLightAccent
val BehanceForestGreenDark = Color(0xFF334A2C)
val BehanceForestGreenGlow = Color(0x334D6A42)
val BehanceSageTint = MatchaLightAccentSoft
val BehanceSageLight = MatchaLightSurfaceVariant
val BehanceAmberGold = MatchaLightAccent
val BehancePeachTint = MatchaLightSurfaceVariant
val BehanceTextPrimary = MatchaLightTextPrimary
val BehanceTextSecondary = MatchaLightTextSecondary
val BehanceTextTertiary = MatchaLightTextTertiary
