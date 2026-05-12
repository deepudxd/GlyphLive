package com.deepu.glyphlive.model

/**
 * Drawing mode for the canvas.
 *
 * BRUSH  — sets pixels to the current brightness level
 * ERASE  — sets pixels to 0 (off)
 */
enum class DrawMode {
    BRUSH,
    ERASE
}

/**
 * Represents the complete state of the drawing canvas.
 *
 * @property matrix    Flat IntArray of size MATRIX_SIZE^2 (169 for 13×13).
 *                     Index = y * MATRIX_SIZE + x.
 *                     Values: 0 (off) to 255 (fully lit).
 * @property drawMode  Current drawing mode (brush or erase).
 * @property brightness Current brush brightness (0–255).
 */
data class CanvasState(
    val matrix: IntArray = IntArray(MATRIX_TOTAL),
    val drawMode: DrawMode = DrawMode.BRUSH,
    val brightness: Int = 255
) {
    companion object {
        /** Number of rows/columns in the Glyph Matrix (13 for Phone 4a Pro). */
        const val MATRIX_SIZE = 13

        /** Total number of pixels in the matrix (169). */
        const val MATRIX_TOTAL = MATRIX_SIZE * MATRIX_SIZE
    }

    override fun equals(other: Any?): Boolean {
        if (this === other) return true
        if (other !is CanvasState) return false
        return matrix.contentEquals(other.matrix) &&
                drawMode == other.drawMode &&
                brightness == other.brightness
    }

    override fun hashCode(): Int {
        var result = matrix.contentHashCode()
        result = 31 * result + drawMode.hashCode()
        result = 31 * result + brightness
        return result
    }
}
