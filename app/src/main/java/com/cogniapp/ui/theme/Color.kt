package com.cogniapp.ui.theme

import androidx.compose.runtime.Immutable
import androidx.compose.runtime.staticCompositionLocalOf
import androidx.compose.ui.graphics.Color

/**
 * Editorial Neo-Brutalist semantic color tokens shared identically with iOS `CogniColors.swift`.
 * Informed by Material 3 semantic color roles, Apple HIG contrast guidelines, and restrained
 * Neo-Brutalist Compose/SwiftUI surface framing (zero external UI library dependencies).
 */
// Light Mode Editorial Tokens
val EditorialCanvas = Color(0xFFF7F5F0)         // Canvas (#F7F5F0)
val EditorialSurface = Color(0xFFFFFFFF)        // Surface (#FFFFFF)
val EditorialSubtle = Color(0xFFEFECE6)         // Subtle (#EFECE6)
val EditorialInk = Color(0xFF18181B)            // Ink / Border (#18181B)
val EditorialInkSecondary = Color(0xFF52525B)   // Secondary ink
val EditorialInkMuted = Color(0xFF71717A)       // Muted metadata ink

val EditorialAccent = Color(0xFF1D4ED8)         // Accent Cobalt (#1D4ED8)
val EditorialAccentTint = Color(0xFFE8EFFE)     // Soft accent tint for selected state
val EditorialCompletedBg = Color(0xFFDCFCE7)    // Completed bg (#DCFCE7)
val EditorialCompletedInk = Color(0xFF15803D)   // Completed ink (#15803D)
val EditorialBestBg = Color(0xFFFEF3C7)         // Best / Timer bg (#FEF3C7)
val EditorialBestInk = Color(0xFFB45309)        // Best / Timer ink (#B45309)
val EditorialErrorBg = Color(0xFFFEE2E2)        // Error bg (#FEE2E2)
val EditorialErrorInk = Color(0xFFB91C1C)       // Error ink (#B91C1C)

// Dark Mode Editorial Tokens
val EditorialDarkCanvas = Color(0xFF111315)     // Dark Canvas (#111315)
val EditorialDarkSurface = Color(0xFF1A1D21)    // Dark Surface (#1A1D21)
val EditorialDarkSubtle = Color(0xFF23272D)     // Dark Subtle (#23272D)
val EditorialDarkInk = Color(0xFFE5E7EB)        // Dark Ink / Border (#E5E7EB)
val EditorialDarkInkSecondary = Color(0xFFA1A1AA)
val EditorialDarkInkMuted = Color(0xFF8C929C)

val EditorialDarkAccent = Color(0xFF60A5FA)     // Dark Accent (#60A5FA)
val EditorialDarkAccentTint = Color(0xFF1E2B3D) // Soft dark accent tint
val EditorialDarkCompletedBg = Color(0xFF132A1E)// Dark Completed bg (#132A1E)
val EditorialDarkCompletedInk = Color(0xFF4ADE80)// Dark Completed ink (#4ADE80)
val EditorialDarkBestBg = Color(0xFF2C2211)     // Dark Best / Timer bg (#2C2211)
val EditorialDarkBestInk = Color(0xFFFBBF24)    // Dark Best / Timer ink (#FBBF24)
val EditorialDarkErrorBg = Color(0xFF2D1418)    // Dark Error bg (#2D1418)
val EditorialDarkErrorInk = Color(0xFFF87171)   // Dark Error ink (#F87171)

// Backward-compatible aliases mapped cleanly to Editorial Neo-Brutalist tokens
val BrutalistCream = EditorialCanvas
val BrutalistWhite = EditorialSurface
val BrutalistInk = EditorialInk
val BrutalistYellow = EditorialBestBg
val BrutalistDarkInk = EditorialDarkInk
val WarmCanvas = EditorialCanvas
val CardWhite = EditorialSurface
val WarmBorder = EditorialInk
val CrispDarkInk = EditorialInk
val SlateInkDark = EditorialInk
val SlateInkSecondary = EditorialInkSecondary
val SlateInkMuted = EditorialInkMuted
val CharcoalSlateCanvas = EditorialDarkCanvas
val SlateCardElevated = EditorialDarkSurface
val SlateCardBorder = EditorialDarkInk
val DarkInkPrimary = EditorialDarkInk
val DarkInkSecondary = EditorialDarkInkSecondary
val DarkInkMuted = EditorialDarkInkMuted

@Immutable
data class CogniColors(
    val isDark: Boolean = false,
    val background: Color = EditorialCanvas,
    val surface: Color = EditorialSurface,
    val cardBorder: Color = EditorialInk,
    val clueCardSurface: Color = EditorialSurface,
    val revealCardSurface: Color = EditorialCompletedBg,
    val revealCardBorder: Color = EditorialInk,
    val primaryInk: Color = EditorialInk,
    val secondaryInk: Color = EditorialInkSecondary,
    val mutedInk: Color = EditorialInkMuted,
    val primaryAction: Color = EditorialAccent,
    val primaryActionText: Color = EditorialSurface,
    val optionButtonDefaultBg: Color = EditorialSurface,
    val optionButtonDefaultBorder: Color = EditorialInk,
    val optionButtonDefaultText: Color = EditorialInk,
    val selectedOptionBg: Color = EditorialAccentTint,
    val selectedOptionBorder: Color = EditorialAccent,
    val selectedOptionText: Color = EditorialInk,
    val badgeBg: Color = EditorialSubtle,
    val badgeBorder: Color = EditorialInk,
    val badgeText: Color = EditorialInkSecondary,
    val unmatchedBg: Color = EditorialErrorBg,
    val unmatchedBorder: Color = EditorialErrorInk,
    val unmatchedText: Color = EditorialErrorInk,
    val accentSky: Color = EditorialAccent,
    val accentTeal: Color = EditorialCompletedInk,
    val accentAmber: Color = EditorialBestBg,
    val accentCoral: Color = EditorialBestInk
)

fun lightCogniColors() = CogniColors(
    isDark = false,
    background = EditorialCanvas,
    surface = EditorialSurface,
    cardBorder = EditorialInk,
    clueCardSurface = EditorialSurface,
    revealCardSurface = EditorialCompletedBg,
    revealCardBorder = EditorialInk,
    primaryInk = EditorialInk,
    secondaryInk = EditorialInkSecondary,
    mutedInk = EditorialInkMuted,
    primaryAction = EditorialAccent,
    primaryActionText = EditorialSurface,
    optionButtonDefaultBg = EditorialSurface,
    optionButtonDefaultBorder = EditorialInk,
    optionButtonDefaultText = EditorialInk,
    selectedOptionBg = EditorialAccentTint,
    selectedOptionBorder = EditorialAccent,
    selectedOptionText = EditorialInk,
    badgeBg = EditorialSubtle,
    badgeBorder = EditorialInk,
    badgeText = EditorialInkSecondary,
    unmatchedBg = EditorialErrorBg,
    unmatchedBorder = EditorialErrorInk,
    unmatchedText = EditorialErrorInk,
    accentSky = EditorialAccent,
    accentTeal = EditorialCompletedInk,
    accentAmber = EditorialBestBg,
    accentCoral = EditorialBestInk
)

fun darkCogniColors() = CogniColors(
    isDark = true,
    background = EditorialDarkCanvas,
    surface = EditorialDarkSurface,
    cardBorder = EditorialDarkInk,
    clueCardSurface = EditorialDarkSurface,
    revealCardSurface = EditorialDarkCompletedBg,
    revealCardBorder = EditorialDarkInk,
    primaryInk = EditorialDarkInk,
    secondaryInk = EditorialDarkInkSecondary,
    mutedInk = EditorialDarkInkMuted,
    primaryAction = EditorialDarkAccent,
    primaryActionText = EditorialDarkCanvas,
    optionButtonDefaultBg = EditorialDarkSurface,
    optionButtonDefaultBorder = EditorialDarkInk,
    optionButtonDefaultText = EditorialDarkInk,
    selectedOptionBg = EditorialDarkAccentTint,
    selectedOptionBorder = EditorialDarkAccent,
    selectedOptionText = EditorialDarkInk,
    badgeBg = EditorialDarkSubtle,
    badgeBorder = EditorialDarkInk,
    badgeText = EditorialDarkInkSecondary,
    unmatchedBg = EditorialDarkErrorBg,
    unmatchedBorder = EditorialDarkErrorInk,
    unmatchedText = EditorialDarkErrorInk,
    accentSky = EditorialDarkAccent,
    accentTeal = EditorialDarkCompletedInk,
    accentAmber = EditorialDarkBestBg,
    accentCoral = EditorialDarkBestInk
)

val LocalCogniColors = staticCompositionLocalOf { lightCogniColors() }
