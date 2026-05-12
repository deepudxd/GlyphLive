package com.deepu.glyphlive.engine

import com.deepu.glyphlive.model.CanvasState.Companion.MATRIX_SIZE
import com.deepu.glyphlive.model.CanvasState.Companion.MATRIX_TOTAL
import kotlin.math.abs

/**
 * MatrixEngine — Pure in-memory state manager for the 13×13 pixel matrix.
 *
 * All operations are performed on a single IntArray. This class is designed
 * to be called from the UI thread (touch events) with minimal overhead.
 * The engine does NOT interact with the Glyph SDK — that's GlyphRenderer's job.
 *
 * Thread safety: This class is NOT thread-safe by itself. The ViewModel
 * serializes access through the main thread for touch events and provides
 * snapshot copies for the render loop.
 */
class MatrixEngine {

    /** The live matrix state. Index = y * 13 + x. Values: 0–255. */
    private val matrix = IntArray(MATRIX_TOTAL)

    /**
     * Dirty flag — set to true whenever the matrix is modified.
     * The render loop reads and resets this flag to determine
     * whether a new frame needs to be pushed to hardware.
     */
    @Volatile
    var isDirty: Boolean = false
        private set

    // ── Pixel Operations ──

    /**
     * Sets a single pixel at grid coordinate (x, y) to the given brightness.
     *
     * @param x Column index (0–12, left to right)
     * @param y Row index (0–12, top to bottom)
     * @param value Brightness value (0 = off, 255 = max)
     */
    fun setPixel(x: Int, y: Int, value: Int) {
        if (x !in 0 until MATRIX_SIZE || y !in 0 until MATRIX_SIZE) return
        val index = y * MATRIX_SIZE + x
        val clamped = value.coerceIn(0, 255)
        if (matrix[index] != clamped) {
            matrix[index] = clamped
            isDirty = true
        }
    }

    /**
     * Gets the brightness of a single pixel at grid coordinate (x, y).
     */
    fun getPixel(x: Int, y: Int): Int {
        if (x !in 0 until MATRIX_SIZE || y !in 0 until MATRIX_SIZE) return 0
        return matrix[y * MATRIX_SIZE + x]
    }

    /**
     * Draws a line from (x0, y0) to (x1, y1) using Bresenham's algorithm.
     * This fills the gap between consecutive touch samples for smooth strokes.
     *
     * @param x0 Start column
     * @param y0 Start row
     * @param x1 End column
     * @param y1 End row
     * @param value Brightness value to apply along the line
     */
    fun drawLine(x0: Int, y0: Int, x1: Int, y1: Int, value: Int) {
        var cx = x0
        var cy = y0
        val dx = abs(x1 - x0)
        val dy = -abs(y1 - y0)
        val sx = if (x0 < x1) 1 else -1
        val sy = if (y0 < y1) 1 else -1
        var error = dx + dy

        while (true) {
            setPixel(cx, cy, value)
            if (cx == x1 && cy == y1) break
            val e2 = 2 * error
            if (e2 >= dy) {
                if (cx == x1) break
                error += dy
                cx += sx
            }
            if (e2 <= dx) {
                if (cy == y1) break
                error += dx
                cy += sy
            }
        }
    }

    /**
     * Fills the entire matrix with the given value.
     *
     * @param value Brightness value (0 to clear, 255 to fill)
     */
    fun fill(value: Int) {
        val clamped = value.coerceIn(0, 255)
        matrix.fill(clamped)
        isDirty = true
    }

    /**
     * Clears the entire matrix (all pixels set to 0).
     */
    fun clearAll() {
        matrix.fill(0)
        isDirty = true
    }

    /**
     * Returns a defensive copy of the current matrix state.
     * Safe to pass to the Glyph SDK on a background thread.
     */
    fun getSnapshot(): IntArray {
        return matrix.copyOf()
    }

    /**
     * Restores a previously saved matrix snapshot.
     * Used by undo/redo to restore the matrix to a prior state.
     *
     * @param snapshot IntArray of size MATRIX_TOTAL to restore
     */
    fun restoreSnapshot(snapshot: IntArray) {
        snapshot.copyInto(matrix, endIndex = minOf(snapshot.size, MATRIX_TOTAL))
        isDirty = true
    }

    /**
     * Resets the dirty flag after a frame has been consumed.
     */
    fun clearDirty() {
        isDirty = false
    }
}
