package com.deepu.glyphlive.ui

import androidx.compose.animation.AnimatedContent
import androidx.compose.animation.fadeIn
import androidx.compose.animation.fadeOut
import androidx.compose.animation.togetherWith
import androidx.compose.foundation.background
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.collectAsState
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableIntStateOf
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import com.deepu.glyphlive.ui.components.GlyphBottomBar
import com.deepu.glyphlive.ui.components.MatrixPreviewCard
import com.deepu.glyphlive.ui.components.SectionHeader
import com.deepu.glyphlive.ui.components.StatusBar
import com.deepu.glyphlive.ui.theme.JetBrainsMono
import com.deepu.glyphlive.ui.theme.NothingBlack
import com.deepu.glyphlive.ui.theme.NothingBorder
import com.deepu.glyphlive.ui.theme.TextDim
import com.deepu.glyphlive.ui.theme.TextMuted
import com.deepu.glyphlive.viewmodel.CanvasViewModel

/**
 * CanvasScreen — Main screen composable with industrial layout.
 *
 * Layout:
 * ┌──────────────────────────────────┐
 * │ StatusBar                        │
 * ├──────────────────────────────────┤
 * │ MatrixPreviewCard                │
 * ├──────────────────────────────────┤
 * │ CANVAS header + coordinate       │
 * │ Interactive PixelGrid            │
 * ├──────────────────────────────────┤
 * │ ControlBar (toolbar)             │
 * ├──────────────────────────────────┤
 * │ GlyphBottomBar (tabs)            │
 * └──────────────────────────────────┘
 */
@Composable
fun CanvasScreen(
    viewModel: CanvasViewModel,
    modifier: Modifier = Modifier
) {
    val matrixSnapshot by viewModel.matrixSnapshot.collectAsState()
    val drawMode by viewModel.drawMode.collectAsState()
    val brightness by viewModel.brightness.collectAsState()
    val isConnected by viewModel.glyphRenderer.isConnected.collectAsState()
    val fps by viewModel.glyphRenderer.fps.collectAsState()
    val canUndo by viewModel.canUndo.collectAsState()
    val canRedo by viewModel.canRedo.collectAsState()
    val activePixelCount by viewModel.activePixelCount.collectAsState()

    // Local UI state
    var selectedTab by remember { mutableIntStateOf(0) }
    var currentCoord by remember { mutableStateOf<Pair<Int, Int>?>(null) }

    Column(
        modifier = modifier
            .fillMaxSize()
            .background(NothingBlack)
    ) {
        // ── 1. Status Bar ──
        StatusBar(
            isConnected = isConnected,
            fps = fps
        )

        // ── 2. Matrix Preview ──
        Spacer(modifier = Modifier.height(12.dp))

        MatrixPreviewCard(
            matrixState = matrixSnapshot,
            activePixelCount = activePixelCount,
            isConnected = isConnected
        )

        Spacer(modifier = Modifier.height(12.dp))

        // ── Thin separator ──
        Box(
            modifier = Modifier
                .fillMaxWidth()
                .padding(horizontal = 24.dp)
                .height(1.dp)
                .background(NothingBorder)
        )

        Spacer(modifier = Modifier.height(8.dp))

        // ── 3. Drawing Canvas ──
        Column(
            modifier = Modifier
                .fillMaxWidth()
                .padding(horizontal = 16.dp)
                .weight(1f),
            horizontalAlignment = Alignment.CenterHorizontally,
            verticalArrangement = Arrangement.Center
        ) {
            // Canvas header with coordinate readout
            SectionHeader(
                title = "CANVAS",
                trailingContent = {
                    AnimatedContent(
                        targetState = currentCoord,
                        transitionSpec = {
                            fadeIn() togetherWith fadeOut()
                        },
                        label = "coord"
                    ) { coord ->
                        Text(
                            text = coord?.let { "(${it.first},${it.second})" } ?: "",
                            fontFamily = JetBrainsMono,
                            fontSize = 10.sp,
                            fontWeight = FontWeight.Bold,
                            color = TextDim,
                            letterSpacing = 0.5.sp
                        )
                    }
                }
            )

            Spacer(modifier = Modifier.height(6.dp))

            // Main interactive grid
            PixelGrid(
                matrixState = matrixSnapshot,
                onCellTap = { x, y ->
                    viewModel.saveUndoState()
                    viewModel.onCellTouched(x, y)
                },
                onCellDrag = { fx, fy, tx, ty ->
                    viewModel.onCellDragged(fx, fy, tx, ty)
                },
                modifier = Modifier.fillMaxWidth(),
                isInteractive = true,
                onCoordinateChange = { x, y ->
                    currentCoord = Pair(x, y)
                }
            )
        }

        Spacer(modifier = Modifier.height(4.dp))

        // ── 4. Control Bar ──
        ControlBar(
            drawMode = drawMode,
            brightness = brightness,
            onBrushClick = { viewModel.setBrushMode() },
            onEraseClick = { viewModel.setEraseMode() },
            onClearClick = { viewModel.clearCanvas() },
            onFillClick = { viewModel.fillCanvas() },
            onBrightnessChange = { viewModel.setBrightness(it) },
            canUndo = canUndo,
            canRedo = canRedo,
            onUndoClick = { viewModel.undo() },
            onRedoClick = { viewModel.redo() }
        )

        // ── 5. Bottom Tab Bar ──
        GlyphBottomBar(
            selectedTab = selectedTab,
            onTabSelected = { selectedTab = it }
        )
    }
}
