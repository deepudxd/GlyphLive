package com.deepu.glyphlive.engine

import android.content.ComponentName
import android.content.Context
import android.util.Log
import com.nothing.ketchum.Glyph
import com.nothing.ketchum.GlyphMatrixManager
import kotlinx.coroutines.CoroutineScope
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.Job
import kotlinx.coroutines.delay
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.asStateFlow
import kotlinx.coroutines.isActive
import kotlinx.coroutines.launch

/**
 * GlyphRenderer — SDK lifecycle wrapper + throttled render loop.
 *
 * Responsibilities:
 * 1. Manage GlyphMatrixManager lifecycle (init → register → close → unInit)
 * 2. Run a coroutine-based render loop at ~30 FPS
 * 3. Push frames to hardware only when the matrix has changed (dirty flag)
 * 4. Expose connection state as StateFlow for UI binding
 *
 * IMPORTANT: setAppMatrixFrame() is NEVER called directly from touch events.
 * The render loop polls the MatrixEngine's dirty flag and pushes snapshots.
 */
class GlyphRenderer(
    private val context: Context,
    private val matrixEngine: MatrixEngine
) {
    companion object {
        private const val TAG = "GlyphRenderer"

        /** Target frame interval in milliseconds (~30 FPS). */
        private const val FRAME_INTERVAL_MS = 33L
    }

    /** The SDK manager instance. */
    private var glyphManager: GlyphMatrixManager? = null

    /** SDK callback for service connection events. */
    private var callback: GlyphMatrixManager.Callback? = null

    /** Whether the SDK service is connected and registered. */
    private val _isConnected = MutableStateFlow(false)
    val isConnected: StateFlow<Boolean> = _isConnected.asStateFlow()

    /** Actual frames pushed per second (for FPS counter). */
    private val _fps = MutableStateFlow(0)
    val fps: StateFlow<Int> = _fps.asStateFlow()

    /** The render loop job. */
    private var renderJob: Job? = null

    /** Coroutine scope for the render loop (IO dispatcher to avoid blocking UI). */
    private var renderScope: CoroutineScope? = null

    // ── Lifecycle Management ──

    /**
     * Initializes the Glyph SDK connection.
     * Call this in Activity.onCreate() or when the ViewModel starts.
     *
     * Flow: getInstance() → init(callback) → [onServiceConnected] → register(DEVICE_25111p)
     */
    fun init(scope: CoroutineScope) {
        renderScope = scope

        try {
            glyphManager = GlyphMatrixManager.getInstance(context.applicationContext)
            callback = object : GlyphMatrixManager.Callback {
                override fun onServiceConnected(componentName: ComponentName?) {
                    Log.i(TAG, "Glyph service connected: $componentName")
                    try {
                        // Register for Nothing Phone (4a) Pro
                        glyphManager?.register(Glyph.DEVICE_25111p)
                        _isConnected.value = true
                        Log.i(TAG, "Registered for DEVICE_25111p")

                        // Start the render loop
                        startRenderLoop()
                    } catch (e: Exception) {
                        Log.e(TAG, "Failed to register: ${e.message}", e)
                        _isConnected.value = false
                    }
                }

                override fun onServiceDisconnected(componentName: ComponentName?) {
                    Log.w(TAG, "Glyph service disconnected: $componentName")
                    _isConnected.value = false
                    stopRenderLoop()
                }
            }
            glyphManager?.init(callback)
            Log.i(TAG, "GlyphMatrixManager init() called")
        } catch (e: Exception) {
            // Gracefully handle non-Nothing devices (SDK not available)
            Log.e(TAG, "Glyph SDK not available: ${e.message}")
            _isConnected.value = false
        }
    }

    /**
     * Sends a single frame to the physical Glyph Matrix.
     * Called by the render loop — NEVER call this from UI thread directly.
     *
     * @param frame IntArray of size 169 (13×13), values 0–255
     */
    private fun sendFrame(frame: IntArray) {
        try {
            glyphManager?.setAppMatrixFrame(frame)
        } catch (e: Exception) {
            Log.e(TAG, "Failed to send frame: ${e.message}")
        }
    }

    /**
     * Starts the throttled render loop at ~30 FPS.
     *
     * The loop:
     * 1. Checks if the MatrixEngine has a dirty frame
     * 2. If dirty, takes a snapshot and sends it to hardware
     * 3. Sleeps for FRAME_INTERVAL_MS to maintain ~30 FPS cap
     * 4. Tracks actual FPS for the UI counter
     */
    private fun startRenderLoop() {
        stopRenderLoop() // Cancel any existing loop

        renderJob = renderScope?.launch(Dispatchers.IO) {
            Log.i(TAG, "Render loop started (~30 FPS)")

            var frameCount = 0
            var lastFpsTime = System.currentTimeMillis()

            while (isActive) {
                val frameStart = System.currentTimeMillis()

                // Only push when the matrix has actually changed
                if (matrixEngine.isDirty) {
                    val snapshot = matrixEngine.getSnapshot()
                    matrixEngine.clearDirty()
                    sendFrame(snapshot)
                    frameCount++
                }

                // Calculate FPS every second
                val now = System.currentTimeMillis()
                if (now - lastFpsTime >= 1000L) {
                    _fps.value = frameCount
                    frameCount = 0
                    lastFpsTime = now
                }

                // Maintain frame interval (~33ms for 30 FPS)
                val elapsed = System.currentTimeMillis() - frameStart
                val sleepTime = (FRAME_INTERVAL_MS - elapsed).coerceAtLeast(1L)
                delay(sleepTime)
            }

            Log.i(TAG, "Render loop stopped")
        }
    }

    /**
     * Stops the render loop.
     */
    private fun stopRenderLoop() {
        renderJob?.cancel()
        renderJob = null
    }

    /**
     * Closes the app matrix display and unbinds the SDK service.
     * Call this in Activity.onDestroy() or when the ViewModel is cleared.
     */
    fun close() {
        stopRenderLoop()
        try {
            glyphManager?.closeAppMatrix()
            Log.i(TAG, "closeAppMatrix() called")
        } catch (e: Exception) {
            Log.e(TAG, "closeAppMatrix failed: ${e.message}")
        }
        try {
            glyphManager?.unInit()
            Log.i(TAG, "unInit() called")
        } catch (e: Exception) {
            Log.e(TAG, "unInit failed: ${e.message}")
        }
        glyphManager = null
        callback = null
        _isConnected.value = false
    }
}
