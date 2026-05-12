package com.deepu.glyphlive.ui.components

import androidx.compose.foundation.Canvas
import androidx.compose.foundation.gestures.detectHorizontalDragGestures
import androidx.compose.foundation.gestures.detectTapGestures
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.rounded.LightMode
import androidx.compose.material3.Icon
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableFloatStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.geometry.CornerRadius
import androidx.compose.ui.geometry.Offset
import androidx.compose.ui.geometry.Size
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.drawscope.Stroke
import androidx.compose.ui.hapticfeedback.HapticFeedbackType
import androidx.compose.ui.input.pointer.pointerInput
import androidx.compose.ui.platform.LocalHapticFeedback
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import com.deepu.glyphlive.ui.theme.JetBrainsMono
import com.deepu.glyphlive.ui.theme.NothingBorder
import com.deepu.glyphlive.ui.theme.NothingSurface2
import com.deepu.glyphlive.ui.theme.TextDim
import com.deepu.glyphlive.ui.theme.TextMuted
import com.deepu.glyphlive.ui.theme.TextPrimary

// ══════════════════════════════════════════════════════════════
// GlyphSlider — Custom industrial brightness slider
//
// Thin track (2dp) with rounded ends, white thumb with glow,
// monospace value readout. Replaces Material Slider.
// ══════════════════════════════════════════════════════════════

/**
 * Custom brightness slider with industrial monochrome aesthetic.
 *
 * @param value       Current value (0–255)
 * @param onValueChange Callback when value changes
 * @param valueRange  Range (default 1f..255f)
 */
@Composable
fun GlyphSlider(
    value: Int,
    onValueChange: (Int) -> Unit,
    modifier: Modifier = Modifier,
    valueRange: ClosedFloatingPointRange<Float> = 1f..255f
) {
    val haptic = LocalHapticFeedback.current

    Row(
        modifier = modifier.fillMaxWidth(),
        verticalAlignment = Alignment.CenterVertically,
        horizontalArrangement = Arrangement.spacedBy(10.dp)
    ) {
        // Brightness icon
        Icon(
            imageVector = Icons.Rounded.LightMode,
            contentDescription = "Brightness",
            modifier = Modifier.size(14.dp),
            tint = TextMuted
        )

        Text(
            text = "BRIGHTNESS",
            fontFamily = JetBrainsMono,
            fontSize = 9.sp,
            color = TextMuted,
            letterSpacing = 1.5.sp
        )

        // Custom slider track
        Box(
            modifier = Modifier
                .weight(1f)
                .height(24.dp)
        ) {
            var dragFraction by remember(value) {
                mutableFloatStateOf(
                    ((value - valueRange.start) / (valueRange.endInclusive - valueRange.start))
                        .coerceIn(0f, 1f)
                )
            }

            Canvas(
                modifier = Modifier
                    .fillMaxWidth()
                    .height(24.dp)
                    .pointerInput(Unit) {
                        detectTapGestures { offset ->
                            val fraction = (offset.x / size.width).coerceIn(0f, 1f)
                            dragFraction = fraction
                            val newValue = (valueRange.start + fraction * (valueRange.endInclusive - valueRange.start)).toInt()
                            onValueChange(newValue.coerceIn(valueRange.start.toInt(), valueRange.endInclusive.toInt()))
                            haptic.performHapticFeedback(HapticFeedbackType.TextHandleMove)
                        }
                    }
                    .pointerInput(Unit) {
                        detectHorizontalDragGestures { change, _ ->
                            change.consume()
                            val fraction = (change.position.x / size.width).coerceIn(0f, 1f)
                            dragFraction = fraction
                            val newValue = (valueRange.start + fraction * (valueRange.endInclusive - valueRange.start)).toInt()
                            onValueChange(newValue.coerceIn(valueRange.start.toInt(), valueRange.endInclusive.toInt()))
                        }
                    }
            ) {
                val trackHeight = 2.dp.toPx()
                val thumbRadius = 6.dp.toPx()
                val glowRadius = 10.dp.toPx()
                val trackY = size.height / 2f
                val trackStartX = thumbRadius
                val trackEndX = size.width - thumbRadius
                val trackWidth = trackEndX - trackStartX
                val thumbX = trackStartX + dragFraction * trackWidth

                // Inactive track
                drawRoundRect(
                    color = NothingSurface2,
                    topLeft = Offset(trackStartX, trackY - trackHeight / 2f),
                    size = Size(trackWidth, trackHeight),
                    cornerRadius = CornerRadius(trackHeight / 2f)
                )

                // Active track
                drawRoundRect(
                    color = NothingBorder,
                    topLeft = Offset(trackStartX, trackY - trackHeight / 2f),
                    size = Size(dragFraction * trackWidth, trackHeight),
                    cornerRadius = CornerRadius(trackHeight / 2f)
                )

                // Thumb glow
                drawCircle(
                    color = Color.White.copy(alpha = 0.08f),
                    radius = glowRadius,
                    center = Offset(thumbX, trackY)
                )

                // Thumb
                drawCircle(
                    color = Color.White,
                    radius = thumbRadius,
                    center = Offset(thumbX, trackY)
                )

                // Thumb border
                drawCircle(
                    color = Color.White.copy(alpha = 0.3f),
                    radius = thumbRadius + 1f,
                    center = Offset(thumbX, trackY),
                    style = Stroke(width = 1f)
                )
            }
        }

        // Value readout
        Text(
            text = "$value",
            fontFamily = JetBrainsMono,
            fontSize = 11.sp,
            fontWeight = FontWeight.Bold,
            color = TextDim,
            letterSpacing = 0.5.sp,
            modifier = Modifier.padding(start = 4.dp)
        )
    }
}
