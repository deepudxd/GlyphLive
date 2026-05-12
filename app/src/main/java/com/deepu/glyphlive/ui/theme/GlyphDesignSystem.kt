package com.deepu.glyphlive.ui.theme

import androidx.compose.runtime.staticCompositionLocalOf
import androidx.compose.ui.unit.Dp
import androidx.compose.ui.unit.dp

// ══════════════════════════════════════════════════════════════
// GlyphLive — Custom Design Token Provider
//
// Provides semantic dimensions, animation durations, and shape
// presets beyond what Material 3 offers. Accessed via
// LocalGlyphDesign.current throughout the Compose tree.
// ══════════════════════════════════════════════════════════════

/**
 * Centralized design tokens for the GlyphLive industrial UI.
 *
 * All dimension values follow a 4dp grid system.
 */
data class GlyphDesignTokens(
    // ── Dimensions ──
    val gridGap: Dp = 1.5.dp,
    val panelPadding: Dp = 16.dp,
    val toolbarHeight: Dp = 56.dp,
    val statusBarHeight: Dp = 48.dp,

    // ── Corner Radii ──
    val buttonCorner: Dp = 8.dp,
    val cardCorner: Dp = 12.dp,
    val panelCorner: Dp = 16.dp,
    val chipCorner: Dp = 20.dp,

    // ── Spacing ──
    val spacingXs: Dp = 4.dp,
    val spacingSm: Dp = 8.dp,
    val spacingMd: Dp = 12.dp,
    val spacingLg: Dp = 16.dp,
    val spacingXl: Dp = 24.dp,

    // ── Animation Durations (ms) ──
    val animFast: Int = 150,
    val animMedium: Int = 300,
    val animSlow: Int = 500,

    // ── Grid ──
    val previewScale: Float = 0.35f,
    val gridBorderWidth: Dp = 1.dp,
    val ledCornerFraction: Float = 0.2f
)

/**
 * CompositionLocal providing GlyphDesignTokens throughout the tree.
 *
 * Usage: `val design = LocalGlyphDesign.current`
 */
val LocalGlyphDesign = staticCompositionLocalOf { GlyphDesignTokens() }
