package com.deepu.glyphlive.viewmodel

import android.app.Application
import android.util.Log
import androidx.lifecycle.AndroidViewModel
import androidx.lifecycle.viewModelScope
import com.deepu.glyphlive.engine.GlyphRenderer
import com.deepu.glyphlive.engine.MatrixEngine
import com.deepu.glyphlive.model.CanvasState.Companion.MATRIX_TOTAL
import com.deepu.glyphlive.model.DrawMode
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.delay
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.asStateFlow
import kotlinx.coroutines.isActive
import kotlinx.coroutines.launch

/**
 * CanvasViewModel — MVVM coordinator for the interactive drawing canvas.
 *
 * Responsibilities:
 * - Owns MatrixEngine (pixel state) and GlyphRenderer (SDK bridge)
 * - Exposes all UI state as StateFlows for reactive Compose binding
 * - Handles touch events from PixelGrid → MatrixEngine
 * - Manages undo/redo history (max 50 states)
 * - Tracks active pixel count for UI display
 * - Runs a UI snapshot loop at ~30 FPS
 * - Manages Glyph SDK lifecycle tied to ViewModel scope
 */
class CanvasViewModel(application: Application) : AndroidViewModel(application) {

    companion object {
        private const val TAG = "CanvasViewModel"
        private const val UI_SNAPSHOT_INTERVAL_MS = 33L
        private const val MAX_UNDO_HISTORY = 50
    }

    // ── Engine Layer ──

    val matrixEngine = MatrixEngine()
    val glyphRenderer = GlyphRenderer(application.applicationContext, matrixEngine)

    // ── UI State Flows ──

    private val _drawMode = MutableStateFlow(DrawMode.BRUSH)
    val drawMode: StateFlow<DrawMode> = _drawMode.asStateFlow()

    private val _brightness = MutableStateFlow(255)
    val brightness: StateFlow<Int> = _brightness.asStateFlow()

    private val _matrixSnapshot = MutableStateFlow(IntArray(MATRIX_TOTAL))
    val matrixSnapshot: StateFlow<IntArray> = _matrixSnapshot.asStateFlow()

    // ── Undo/Redo ──

    private val undoStack = mutableListOf<IntArray>()
    private val redoStack = mutableListOf<IntArray>()

    private val _canUndo = MutableStateFlow(false)
    val canUndo: StateFlow<Boolean> = _canUndo.asStateFlow()

    private val _canRedo = MutableStateFlow(false)
    val canRedo: StateFlow<Boolean> = _canRedo.asStateFlow()

    // ── Active Pixel Count ──

    private val _activePixelCount = MutableStateFlow(0)
    val activePixelCount: StateFlow<Int> = _activePixelCount.asStateFlow()

    // ── Initialization ──

    init {
        Log.i(TAG, "CanvasViewModel created")
        glyphRenderer.init(viewModelScope)
        startSnapshotLoop()
    }

    private fun startSnapshotLoop() {
        viewModelScope.launch(Dispatchers.Default) {
            while (isActive) {
                val snapshot = matrixEngine.getSnapshot()
                _matrixSnapshot.value = snapshot
                // Count active pixels
                _activePixelCount.value = snapshot.count { it > 0 }
                delay(UI_SNAPSHOT_INTERVAL_MS)
            }
        }
    }

    // ── Undo/Redo Operations ──

    /**
     * Saves the current matrix state to the undo stack.
     * Call this BEFORE making draw changes (on drag start / tap).
     */
    fun saveUndoState() {
        val snapshot = matrixEngine.getSnapshot()
        undoStack.add(snapshot)
        if (undoStack.size > MAX_UNDO_HISTORY) {
            undoStack.removeAt(0)
        }
        // Clear redo stack on new action
        redoStack.clear()
        updateUndoRedoState()
    }

    /**
     * Restores the previous matrix state from undo stack.
     */
    fun undo() {
        if (undoStack.isEmpty()) return
        // Save current to redo
        redoStack.add(matrixEngine.getSnapshot())
        // Restore previous
        val previous = undoStack.removeAt(undoStack.lastIndex)
        matrixEngine.restoreSnapshot(previous)
        updateUndoRedoState()
    }

    /**
     * Restores the next matrix state from redo stack.
     */
    fun redo() {
        if (redoStack.isEmpty()) return
        // Save current to undo
        undoStack.add(matrixEngine.getSnapshot())
        // Restore next
        val next = redoStack.removeAt(redoStack.lastIndex)
        matrixEngine.restoreSnapshot(next)
        updateUndoRedoState()
    }

    private fun updateUndoRedoState() {
        _canUndo.value = undoStack.isNotEmpty()
        _canRedo.value = redoStack.isNotEmpty()
    }

    // ── Touch Event Handlers ──

    fun onCellTouched(x: Int, y: Int) {
        val value = when (_drawMode.value) {
            DrawMode.BRUSH -> _brightness.value
            DrawMode.ERASE -> 0
        }
        matrixEngine.setPixel(x, y, value)
    }

    fun onCellDragged(fromX: Int, fromY: Int, toX: Int, toY: Int) {
        val value = when (_drawMode.value) {
            DrawMode.BRUSH -> _brightness.value
            DrawMode.ERASE -> 0
        }
        matrixEngine.drawLine(fromX, fromY, toX, toY, value)
    }

    // ── Mode & Settings ──

    fun setBrushMode() {
        _drawMode.value = DrawMode.BRUSH
    }

    fun setEraseMode() {
        _drawMode.value = DrawMode.ERASE
    }

    fun toggleDrawMode() {
        _drawMode.value = when (_drawMode.value) {
            DrawMode.BRUSH -> DrawMode.ERASE
            DrawMode.ERASE -> DrawMode.BRUSH
        }
    }

    fun setBrightness(value: Int) {
        _brightness.value = value.coerceIn(0, 255)
    }

    // ── Canvas Actions ──

    fun clearCanvas() {
        saveUndoState()
        viewModelScope.launch(Dispatchers.Default) {
            val snapshot = matrixEngine.getSnapshot()
            val hasContent = snapshot.any { it > 0 }

            if (hasContent) {
                repeat(8) { step ->
                    val factor = 1.0f - ((step + 1) / 8.0f)
                    for (i in snapshot.indices) {
                        if (snapshot[i] > 0) {
                            val faded = (snapshot[i] * factor).toInt().coerceAtLeast(0)
                            val x = i % 13
                            val y = i / 13
                            matrixEngine.setPixel(x, y, faded)
                        }
                    }
                    delay(30L)
                }
            }
            matrixEngine.clearAll()
        }
    }

    fun fillCanvas() {
        saveUndoState()
        matrixEngine.fill(_brightness.value)
    }

    // ── Lifecycle ──

    override fun onCleared() {
        super.onCleared()
        Log.i(TAG, "CanvasViewModel cleared — closing Glyph SDK")
        glyphRenderer.close()
    }
}
