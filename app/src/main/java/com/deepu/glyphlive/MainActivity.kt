package com.deepu.glyphlive

import android.os.Bundle
import androidx.activity.ComponentActivity
import androidx.activity.compose.setContent
import androidx.activity.enableEdgeToEdge
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.padding
import androidx.compose.material3.Scaffold
import androidx.compose.ui.Modifier
import androidx.lifecycle.viewmodel.compose.viewModel
import com.deepu.glyphlive.ui.CanvasScreen
import com.deepu.glyphlive.ui.theme.GlyphLiveTheme
import com.deepu.glyphlive.viewmodel.CanvasViewModel

/**
 * MainActivity — Entry point for the GlyphLive app.
 *
 * Sets up:
 * - Edge-to-edge rendering
 * - GlyphLive Compose theme
 * - CanvasViewModel (auto-inits Glyph SDK in its init block)
 * - CanvasScreen as the root composable
 *
 * Lifecycle:
 * - ViewModel.init → GlyphRenderer.init() → SDK connects → render loop starts
 * - ViewModel.onCleared → GlyphRenderer.close() → SDK disconnects cleanly
 */
class MainActivity : ComponentActivity() {

    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        enableEdgeToEdge()

        setContent {
            GlyphLiveTheme {
                val viewModel: CanvasViewModel = viewModel()

                Scaffold(
                    modifier = Modifier.fillMaxSize()
                ) { innerPadding ->
                    CanvasScreen(
                        viewModel = viewModel,
                        modifier = Modifier.padding(innerPadding)
                    )
                }
            }
        }
    }
}
