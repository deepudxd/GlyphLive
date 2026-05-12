package com.deepu.glyphlive.ui.components

import androidx.compose.animation.AnimatedContent
import androidx.compose.animation.AnimatedVisibility
import androidx.compose.animation.animateColorAsState
import androidx.compose.animation.core.RepeatMode
import androidx.compose.animation.core.animateFloat
import androidx.compose.animation.core.infiniteRepeatable
import androidx.compose.animation.core.rememberInfiniteTransition
import androidx.compose.animation.core.tween
import androidx.compose.animation.fadeIn
import androidx.compose.animation.fadeOut
import androidx.compose.animation.togetherWith
import androidx.compose.foundation.background
import androidx.compose.foundation.border
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.alpha
import androidx.compose.ui.draw.clip
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import com.deepu.glyphlive.ui.theme.JetBrainsMono
import com.deepu.glyphlive.ui.theme.NothingBorder
import com.deepu.glyphlive.ui.theme.NothingSurface
import com.deepu.glyphlive.ui.theme.StatusLive
import com.deepu.glyphlive.ui.theme.StatusOff
import com.deepu.glyphlive.ui.theme.TextDim
import com.deepu.glyphlive.ui.theme.TextMuted
import com.deepu.glyphlive.ui.theme.TextPrimary

// ══════════════════════════════════════════════════════════════
// StatusBar — Compact industrial top bar
//
// ┌──────────────────────────────────────────────────────────┐
// │ GLYPHLIVE    [PHONE (4a) PRO]    ● LIVE   30fps         │
// └──────────────────────────────────────────────────────────┘
// ══════════════════════════════════════════════════════════════

/**
 * Compact top status bar with app identity, device badge,
 * connection status, and FPS counter.
 *
 * Height: 48dp. Background: NothingSurface with bottom border.
 */
@Composable
fun StatusBar(
    isConnected: Boolean,
    fps: Int,
    modifier: Modifier = Modifier
) {
    Row(
        modifier = modifier
            .fillMaxWidth()
            .height(48.dp)
            .background(NothingSurface)
            .border(width = 1.dp, color = NothingBorder, shape = RoundedCornerShape(0.dp))
            .padding(horizontal = 16.dp),
        verticalAlignment = Alignment.CenterVertically,
        horizontalArrangement = Arrangement.SpaceBetween
    ) {
        // ── Left: App identity ──
        Text(
            text = "GLYPHLIVE",
            fontFamily = JetBrainsMono,
            fontWeight = FontWeight.Bold,
            fontSize = 14.sp,
            letterSpacing = 2.sp,
            color = TextPrimary
        )

        // ── Center: Device badge ──
        DeviceChip()

        // ── Right: Status indicators ──
        Row(
            verticalAlignment = Alignment.CenterVertically,
            horizontalArrangement = Arrangement.spacedBy(10.dp)
        ) {
            ConnectionBadge(isConnected = isConnected)

            // FPS counter
            AnimatedVisibility(
                visible = fps > 0,
                enter = fadeIn(tween(300)),
                exit = fadeOut(tween(300))
            ) {
                Text(
                    text = "${fps}fps",
                    fontFamily = JetBrainsMono,
                    fontSize = 10.sp,
                    color = TextDim,
                    letterSpacing = 0.5.sp
                )
            }
        }
    }
}

/**
 * Device identification chip — "PHONE (4a) PRO"
 */
@Composable
private fun DeviceChip(modifier: Modifier = Modifier) {
    Text(
        text = "PHONE (4a) PRO",
        modifier = modifier
            .border(
                width = 1.dp,
                color = NothingBorder,
                shape = RoundedCornerShape(4.dp)
            )
            .padding(horizontal = 8.dp, vertical = 3.dp),
        fontFamily = JetBrainsMono,
        fontSize = 9.sp,
        color = TextMuted,
        letterSpacing = 1.sp
    )
}

/**
 * Animated connection status badge.
 * Pulsing green dot when connected, static gray when disconnected.
 */
@Composable
private fun ConnectionBadge(
    isConnected: Boolean,
    modifier: Modifier = Modifier
) {
    val dotColor by animateColorAsState(
        targetValue = if (isConnected) StatusLive else StatusOff,
        animationSpec = tween(500),
        label = "dotColor"
    )
    val labelColor by animateColorAsState(
        targetValue = if (isConnected) StatusLive else TextMuted,
        animationSpec = tween(500),
        label = "labelColor"
    )

    // Pulse animation for connected state
    val infiniteTransition = rememberInfiniteTransition(label = "pulse")
    val pulseAlpha by infiniteTransition.animateFloat(
        initialValue = 1f,
        targetValue = 0.3f,
        animationSpec = infiniteRepeatable(
            animation = tween(1000),
            repeatMode = RepeatMode.Reverse
        ),
        label = "pulseAlpha"
    )

    Row(
        modifier = modifier,
        verticalAlignment = Alignment.CenterVertically,
        horizontalArrangement = Arrangement.spacedBy(4.dp)
    ) {
        Box(
            modifier = Modifier
                .size(6.dp)
                .alpha(if (isConnected) pulseAlpha else 1f)
                .clip(CircleShape)
                .background(dotColor)
        )
        Text(
            text = if (isConnected) "LIVE" else "OFF",
            fontFamily = JetBrainsMono,
            fontSize = 9.sp,
            fontWeight = FontWeight.Bold,
            color = labelColor,
            letterSpacing = 1.sp
        )
    }
}
