package com.deepu.glyphlive.ui.theme

import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.darkColorScheme
import androidx.compose.runtime.Composable
import androidx.compose.runtime.CompositionLocalProvider

// ══════════════════════════════════════════════════════════════
// GlyphLive — Theme Wrapper
//
// Wraps Material 3 dark scheme with extended GlyphDesignTokens.
// Provides both Material colors and custom industrial tokens.
// ══════════════════════════════════════════════════════════════

private val DarkColorScheme = darkColorScheme(
    primary = AccentWhite,
    onPrimary = NothingBlack,
    secondary = AccentGray,
    onSecondary = NothingBlack,
    tertiary = AccentDim,
    background = NothingBlack,
    onBackground = TextPrimary,
    surface = NothingSurface,
    onSurface = TextPrimary,
    surfaceVariant = NothingSurface2,
    onSurfaceVariant = TextSecondary,
    outline = NothingBorder,
    outlineVariant = NothingBorderMed,
    error = AccentGray,
    onError = NothingBlack
)

@Composable
fun GlyphLiveTheme(content: @Composable () -> Unit) {
    CompositionLocalProvider(
        LocalGlyphDesign provides GlyphDesignTokens()
    ) {
        MaterialTheme(
            colorScheme = DarkColorScheme,
            typography = GlyphTypography,
            content = content
        )
    }
}
