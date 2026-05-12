package com.deepu.glyphlive.ui

import androidx.compose.foundation.Canvas
import androidx.compose.foundation.background
import androidx.compose.foundation.gestures.detectDragGestures
import androidx.compose.foundation.gestures.detectTapGestures
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.aspectRatio
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableIntStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.geometry.CornerRadius
import androidx.compose.ui.geometry.Offset
import androidx.compose.ui.geometry.Size
import androidx.compose.ui.graphics.BlendMode
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.drawscope.DrawScope
import androidx.compose.ui.graphics.drawscope.Stroke
import androidx.compose.ui.hapticfeedback.HapticFeedbackType
import androidx.compose.ui.input.pointer.pointerInput
import androidx.compose.ui.platform.LocalHapticFeedback
import androidx.compose.ui.unit.dp
import com.deepu.glyphlive.model.CanvasState.Companion.MATRIX_SIZE
import com.deepu.glyphlive.ui.theme.LedActive
import com.deepu.glyphlive.ui.theme.LedBorder
import com.deepu.glyphlive.ui.theme.LedCore
import com.deepu.glyphlive.ui.theme.LedInactive

/**
 * Circular mask for the Nothing Phone (4a) Pro Glyph Matrix.
 * Extracted from 25111_spec.svg — exact physical LED layout.
 */
private val CIRCULAR_MASK = booleanArrayOf(
    // Row 0: cols 4-8
    false, false, false, false, true,  true,  true,  true,  true,  false, false, false, false,
    // Row 1: cols 2-10
    false, false, true,  true,  true,  true,  true,  true,  true,  true,  true,  false, false,
    // Row 2: cols 1-11
    false, true,  true,  true,  true,  true,  true,  true,  true,  true,  true,  true,  false,
    // Row 3: cols 1-11
    false, true,  true,  true,  true,  true,  true,  true,  true,  true,  true,  true,  false,
    // Row 4-8: all active
    true,  true,  true,  true,  true,  true,  true,  true,  true,  true,  true,  true,  true,
    true,  true,  true,  true,  true,  true,  true,  true,  true,  true,  true,  true,  true,
    true,  true,  true,  true,  true,  true,  true,  true,  true,  true,  true,  true,  true,
    true,  true,  true,  true,  true,  true,  true,  true,  true,  true,  true,  true,  true,
    true,  true,  true,  true,  true,  true,  true,  true,  true,  true,  true,  true,  true,
    // Row 9: cols 1-11
    false, true,  true,  true,  true,  true,  true,  true,  true,  true,  true,  true,  false,
    // Row 10: cols 1-11
    false, true,  true,  true,  true,  true,  true,  true,  true,  true,  true,  true,  false,
    // Row 11: cols 2-10
    false, false, true,  true,  true,  true,  true,  true,  true,  true,  true,  false, false,
    // Row 12: cols 4-8
    false, false, false, false, true,  true,  true,  true,  true,  false, false, false, false
)

private fun isInMask(x: Int, y: Int): Boolean {
    if (x !in 0 until MATRIX_SIZE || y !in 0 until MATRIX_SIZE) return false
    return CIRCULAR_MASK[y * MATRIX_SIZE + x]
}

/**
 * PixelGrid — Circular 13×13 LED matrix drawing surface.
 *
 * Enhanced visuals:
 * - 3-layer LED glow (bloom → diffusion → core)
 * - Haptic feedback on cell tap
 * - Realistic LED appearance
 * - Coordinate tracking via onCoordinateChange
 */
@Composable
fun PixelGrid(
    matrixState: IntArray,
    onCellTap: (x: Int, y: Int) -> Unit,
    onCellDrag: (fromX: Int, fromY: Int, toX: Int, toY: Int) -> Unit,
    modifier: Modifier = Modifier,
    isInteractive: Boolean = true,
    onCoordinateChange: ((x: Int, y: Int) -> Unit)? = null
) {
    val haptic = LocalHapticFeedback.current
    var lastDragX by remember { mutableIntStateOf(-1) }
    var lastDragY by remember { mutableIntStateOf(-1) }

    Box(
        modifier = modifier
            .fillMaxWidth()
            .aspectRatio(1f)
            .clip(CircleShape)
            .background(Color(0xFF030303))
            .padding(4.dp)
    ) {
        Canvas(
            modifier = Modifier
                .fillMaxWidth()
                .aspectRatio(1f)
                .then(
                    if (isInteractive) {
                        Modifier
                            .pointerInput(Unit) {
                                detectTapGestures { offset ->
                                    val cellSize = size.width.toFloat() / MATRIX_SIZE
                                    val x = (offset.x / cellSize).toInt()
                                        .coerceIn(0, MATRIX_SIZE - 1)
                                    val y = (offset.y / cellSize).toInt()
                                        .coerceIn(0, MATRIX_SIZE - 1)
                                    if (isInMask(x, y)) {
                                        haptic.performHapticFeedback(
                                            HapticFeedbackType.LongPress
                                        )
                                        onCoordinateChange?.invoke(x, y)
                                        onCellTap(x, y)
                                    }
                                }
                            }
                            .pointerInput(Unit) {
                                detectDragGestures(
                                    onDragStart = { offset ->
                                        val cellSize = size.width.toFloat() / MATRIX_SIZE
                                        val x = (offset.x / cellSize).toInt()
                                            .coerceIn(0, MATRIX_SIZE - 1)
                                        val y = (offset.y / cellSize).toInt()
                                            .coerceIn(0, MATRIX_SIZE - 1)
                                        lastDragX = x
                                        lastDragY = y
                                        if (isInMask(x, y)) {
                                            haptic.performHapticFeedback(
                                                HapticFeedbackType.LongPress
                                            )
                                            onCoordinateChange?.invoke(x, y)
                                            onCellTap(x, y)
                                        }
                                    },
                                    onDrag = { change, _ ->
                                        change.consume()
                                        val cellSize = size.width.toFloat() / MATRIX_SIZE
                                        val x = (change.position.x / cellSize).toInt()
                                            .coerceIn(0, MATRIX_SIZE - 1)
                                        val y = (change.position.y / cellSize).toInt()
                                            .coerceIn(0, MATRIX_SIZE - 1)
                                        if (x != lastDragX || y != lastDragY) {
                                            if (isInMask(x, y)) {
                                                onCoordinateChange?.invoke(x, y)
                                                onCellDrag(lastDragX, lastDragY, x, y)
                                            }
                                            lastDragX = x
                                            lastDragY = y
                                        }
                                    },
                                    onDragEnd = {
                                        lastDragX = -1
                                        lastDragY = -1
                                    },
                                    onDragCancel = {
                                        lastDragX = -1
                                        lastDragY = -1
                                    }
                                )
                            }
                    } else Modifier
                )
        ) {
            drawCircularGrid(matrixState)
        }
    }
}

/**
 * Draws the 13×13 circular LED grid with enhanced 3-layer glow.
 *
 * Active LED layers:
 * 1. Outer bloom — soft radial glow (BlendMode.Screen)
 * 2. Mid diffusion — brightness-mapped rounded rect
 * 3. Inner core — bright white highlight
 *
 * Inactive LED:
 * - Dark rounded rect with subtle border stroke
 */
private fun DrawScope.drawCircularGrid(matrixState: IntArray) {
    val gridSize = MATRIX_SIZE
    val cellPadding = 1.5f
    val totalPadding = cellPadding * (gridSize + 1)
    val cellSize = (size.width - totalPadding) / gridSize
    val cornerRadius = cellSize * 0.22f

    for (y in 0 until gridSize) {
        for (x in 0 until gridSize) {
            if (!isInMask(x, y)) continue

            val index = y * gridSize + x
            val brightness = if (index < matrixState.size) matrixState[index] else 0

            val left = cellPadding + x * (cellSize + cellPadding)
            val top = cellPadding + y * (cellSize + cellPadding)
            val cellOffset = Offset(left, top)
            val cellSizeObj = Size(cellSize, cellSize)
            val center = Offset(left + cellSize / 2f, top + cellSize / 2f)

            if (brightness > 0) {
                val alpha = brightness / 255f

                // Layer 1: Outer bloom
                drawCircle(
                    color = LedActive.copy(alpha = alpha * 0.15f),
                    radius = cellSize * 0.9f,
                    center = center,
                    blendMode = BlendMode.Screen
                )

                // Layer 2: Mid diffusion
                drawRoundRect(
                    color = LedCore.copy(alpha = alpha * 0.7f),
                    topLeft = cellOffset,
                    size = cellSizeObj,
                    cornerRadius = CornerRadius(cornerRadius)
                )

                // Layer 3: Inner core
                val coreInset = cellSize * 0.18f
                drawRoundRect(
                    color = Color.White.copy(alpha = alpha * 0.55f),
                    topLeft = Offset(left + coreInset, top + coreInset),
                    size = Size(cellSize - coreInset * 2, cellSize - coreInset * 2),
                    cornerRadius = CornerRadius(cornerRadius * 0.5f)
                )
            } else {
                // Inactive LED background
                drawRoundRect(
                    color = LedInactive,
                    topLeft = cellOffset,
                    size = cellSizeObj,
                    cornerRadius = CornerRadius(cornerRadius)
                )

                // Inactive LED border
                drawRoundRect(
                    color = LedBorder,
                    topLeft = cellOffset,
                    size = cellSizeObj,
                    cornerRadius = CornerRadius(cornerRadius),
                    style = Stroke(width = 0.5f)
                )
            }
        }
    }
}
