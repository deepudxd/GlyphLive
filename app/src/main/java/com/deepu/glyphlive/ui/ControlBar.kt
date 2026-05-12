package com.deepu.glyphlive.ui

import androidx.compose.foundation.background
import androidx.compose.foundation.border
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.rounded.Brush
import androidx.compose.material.icons.rounded.Delete
import androidx.compose.material.icons.rounded.GridOn
import androidx.compose.material.icons.rounded.Redo
import androidx.compose.material.icons.rounded.Undo
import androidx.compose.material.icons.automirrored.rounded.Undo
import androidx.compose.material.icons.automirrored.rounded.Redo
import androidx.compose.material.icons.rounded.FormatColorReset
import androidx.compose.runtime.Composable
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.unit.dp
import com.deepu.glyphlive.model.DrawMode
import com.deepu.glyphlive.ui.components.GlyphSlider
import com.deepu.glyphlive.ui.components.GlyphToolButton
import com.deepu.glyphlive.ui.theme.NothingBorder
import com.deepu.glyphlive.ui.theme.NothingSurface

/**
 * ControlBar — Industrial toolbar with tool chips, undo/redo, and brightness slider.
 *
 * Layout:
 * ┌──────────────────────────────────────────────────────────┐
 * │  [BRSH] [ERSE] [FILL] [CLR]  ┃  [UNDO] [REDO]          │
 * │──────────────────────────────────────────────────────────│
 * │  ◉ BRIGHTNESS ─────────────────────────────── 255       │
 * └──────────────────────────────────────────────────────────┘
 */
@Composable
fun ControlBar(
    drawMode: DrawMode,
    brightness: Int,
    onBrushClick: () -> Unit,
    onEraseClick: () -> Unit,
    onClearClick: () -> Unit,
    onFillClick: () -> Unit,
    onBrightnessChange: (Int) -> Unit,
    canUndo: Boolean = false,
    canRedo: Boolean = false,
    onUndoClick: () -> Unit = {},
    onRedoClick: () -> Unit = {},
    modifier: Modifier = Modifier
) {
    Column(
        modifier = modifier
            .fillMaxWidth()
            .background(
                color = NothingSurface,
                shape = RoundedCornerShape(topStart = 16.dp, topEnd = 16.dp)
            )
            .border(
                width = 1.dp,
                color = NothingBorder,
                shape = RoundedCornerShape(topStart = 16.dp, topEnd = 16.dp)
            )
            .padding(horizontal = 16.dp, vertical = 12.dp),
        verticalArrangement = Arrangement.spacedBy(10.dp)
    ) {
        // ── Tool Buttons Row ──
        Row(
            modifier = Modifier.fillMaxWidth(),
            verticalAlignment = Alignment.CenterVertically
        ) {
            // Mode buttons (left group)
            Row(
                horizontalArrangement = Arrangement.spacedBy(6.dp)
            ) {
                GlyphToolButton(
                    label = "BRSH",
                    icon = Icons.Rounded.Brush,
                    isActive = drawMode == DrawMode.BRUSH,
                    onClick = onBrushClick
                )
                GlyphToolButton(
                    label = "ERSE",
                    icon = Icons.Rounded.FormatColorReset,
                    isActive = drawMode == DrawMode.ERASE,
                    onClick = onEraseClick
                )
                GlyphToolButton(
                    label = "FILL",
                    icon = Icons.Rounded.GridOn,
                    isActive = false,
                    onClick = onFillClick
                )
                GlyphToolButton(
                    label = "CLR",
                    icon = Icons.Rounded.Delete,
                    isActive = false,
                    onClick = onClearClick
                )
            }

            Spacer(modifier = Modifier.weight(1f))

            // Separator
            Box(
                modifier = Modifier
                    .width(1.dp)
                    .height(28.dp)
                    .background(NothingBorder)
            )

            Spacer(modifier = Modifier.width(8.dp))

            // Undo/Redo (right group)
            Row(
                horizontalArrangement = Arrangement.spacedBy(6.dp)
            ) {
                GlyphToolButton(
                    label = "UNDO",
                    icon = Icons.AutoMirrored.Rounded.Undo,
                    isActive = false,
                    enabled = canUndo,
                    onClick = onUndoClick
                )
                GlyphToolButton(
                    label = "REDO",
                    icon = Icons.AutoMirrored.Rounded.Redo,
                    isActive = false,
                    enabled = canRedo,
                    onClick = onRedoClick
                )
            }
        }

        // ── Thin separator ──
        Box(
            modifier = Modifier
                .fillMaxWidth()
                .height(1.dp)
                .background(NothingBorder)
        )

        // ── Brightness Slider ──
        GlyphSlider(
            value = brightness,
            onValueChange = onBrightnessChange
        )
    }
}
