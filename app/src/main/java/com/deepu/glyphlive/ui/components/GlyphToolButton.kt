package com.deepu.glyphlive.ui.components

import androidx.compose.animation.animateColorAsState
import androidx.compose.animation.core.animateFloatAsState
import androidx.compose.animation.core.tween
import androidx.compose.foundation.background
import androidx.compose.foundation.border
import androidx.compose.foundation.clickable
import androidx.compose.foundation.interaction.MutableInteractionSource
import androidx.compose.foundation.interaction.collectIsPressedAsState
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material3.Icon
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.remember
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.graphicsLayer
import androidx.compose.ui.graphics.vector.ImageVector
import androidx.compose.ui.hapticfeedback.HapticFeedbackType
import androidx.compose.ui.platform.LocalHapticFeedback
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import com.deepu.glyphlive.ui.theme.JetBrainsMono
import com.deepu.glyphlive.ui.theme.NothingBlack
import com.deepu.glyphlive.ui.theme.NothingBorder
import com.deepu.glyphlive.ui.theme.NothingBorderHigh
import com.deepu.glyphlive.ui.theme.TextMuted
import com.deepu.glyphlive.ui.theme.TextPrimary

// ══════════════════════════════════════════════════════════════
// GlyphToolButton — Compact industrial tool chip
//
// Inactive: transparent + subtle border
// Active:   white fill + black text + border glow
// Press:    0.95x scale + haptic
// ══════════════════════════════════════════════════════════════

/**
 * Compact tool button for the drawing toolbar.
 *
 * @param label    Short uppercase label (e.g. "BRSH", "ERSE")
 * @param icon     Material icon to display
 * @param isActive Whether this tool is currently selected
 * @param enabled  Whether the button is interactive
 * @param onClick  Click handler
 */
@Composable
fun GlyphToolButton(
    label: String,
    icon: ImageVector,
    isActive: Boolean,
    enabled: Boolean = true,
    onClick: () -> Unit,
    modifier: Modifier = Modifier
) {
    val haptic = LocalHapticFeedback.current
    val interactionSource = remember { MutableInteractionSource() }
    val isPressed by interactionSource.collectIsPressedAsState()

    // ── Animations ──
    val scale by animateFloatAsState(
        targetValue = if (isPressed) 0.93f else 1f,
        animationSpec = tween(100),
        label = "scale"
    )
    val bgColor by animateColorAsState(
        targetValue = when {
            isActive -> TextPrimary
            isPressed -> Color(0xFF1A1A1A)
            else -> Color.Transparent
        },
        animationSpec = tween(150),
        label = "bg"
    )
    val contentColor by animateColorAsState(
        targetValue = when {
            !enabled -> TextMuted.copy(alpha = 0.4f)
            isActive -> NothingBlack
            else -> TextMuted
        },
        animationSpec = tween(150),
        label = "content"
    )
    val borderColor by animateColorAsState(
        targetValue = when {
            isActive -> NothingBorderHigh
            isPressed -> NothingBorderHigh
            else -> NothingBorder
        },
        animationSpec = tween(150),
        label = "border"
    )

    Row(
        modifier = modifier
            .graphicsLayer {
                scaleX = scale
                scaleY = scale
            }
            .clip(RoundedCornerShape(8.dp))
            .clickable(
                interactionSource = interactionSource,
                indication = null,
                enabled = enabled
            ) {
                haptic.performHapticFeedback(HapticFeedbackType.LongPress)
                onClick()
            }
            .background(bgColor, RoundedCornerShape(8.dp))
            .border(1.dp, borderColor, RoundedCornerShape(8.dp))
            .padding(horizontal = 12.dp, vertical = 8.dp),
        verticalAlignment = Alignment.CenterVertically,
        horizontalArrangement = Arrangement.spacedBy(5.dp)
    ) {
        Icon(
            imageVector = icon,
            contentDescription = label,
            modifier = Modifier.size(16.dp),
            tint = contentColor
        )
        Text(
            text = label,
            fontFamily = JetBrainsMono,
            fontSize = 10.sp,
            fontWeight = if (isActive) FontWeight.Bold else FontWeight.Normal,
            color = contentColor,
            letterSpacing = 1.sp
        )
    }
}
