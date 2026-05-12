package com.deepu.glyphlive.ui.theme

import androidx.compose.ui.graphics.Color

// ══════════════════════════════════════════════════════════════
// GlyphLive — Industrial Monochrome Color System
// Inspired by NothingOS / Pauwma Glyph Matrix Editor
// ══════════════════════════════════════════════════════════════

// ── Surface Hierarchy (4 depth levels) ──

/** Pure black background. */
val NothingBlack = Color(0xFF000000)

/** Primary surface — cards and panels. */
val NothingSurface = Color(0xFF080808)

/** Elevated surface — toolbar, elevated panels. */
val NothingSurface2 = Color(0xFF0F0F0F)

/** Pressed / hover surface state. */
val NothingSurface3 = Color(0xFF161616)

// ── Border Hierarchy (3 intensity levels) ──

/** Subtle border — separators, inactive elements. */
val NothingBorder = Color(0xFF1A1A1A)

/** Medium border — focused elements, cards. */
val NothingBorderMed = Color(0xFF2A2A2A)

/** High-contrast border — active/selected elements. */
val NothingBorderHigh = Color(0xFF3A3A3A)

// ── LED System ──

/** Active LED — pure white. */
val LedActive = Color(0xFFFFFFFF)

/** Active LED glow halo — soft white for bloom effect. */
val LedActiveGlow = Color(0xFFE0E0E0)

/** Active LED core — bright white inner highlight. */
val LedCore = Color(0xFFFFFFFF)

/** Inactive LED — very dark, barely visible. */
val LedInactive = Color(0xFF0C0C0C)

/** Inactive LED border. */
val LedBorder = Color(0xFF181818)

/** LED hover/proximity highlight. */
val LedHover = Color(0xFF1E1E1E)

// ── Text System (4 levels) ──

/** Primary text — headings, active labels. */
val TextPrimary = Color(0xFFFFFFFF)

/** Secondary text — descriptions, inactive labels. */
val TextSecondary = Color(0xFF999999)

/** Muted text — hints, section headers. */
val TextMuted = Color(0xFF555555)

/** Dim text — decorative, coordinates. */
val TextDim = Color(0xFF333333)

// ── Accent (monochrome only) ──

val AccentWhite = Color(0xFFFFFFFF)
val AccentGray = Color(0xFF888888)
val AccentDim = Color(0xFF444444)

// ── Status ──

/** Connection live — the ONLY non-monochrome color in the entire app. */
val StatusLive = Color(0xFF4AFF4A)

/** Connection off / disabled. */
val StatusOff = Color(0xFF666666)

// ── Legacy aliases (kept for backward compat, mapped to new tokens) ──

val AccentGreen = AccentWhite
val AccentRed = AccentGray
val AccentAmber = AccentGray
val NothingSurfaceVariant = NothingSurface2
