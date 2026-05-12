package com.deepu.glyphlive.ui.components

import androidx.compose.animation.core.RepeatMode
import androidx.compose.animation.core.animateFloat
import androidx.compose.animation.core.infiniteRepeatable
import androidx.compose.animation.core.rememberInfiniteTransition
import androidx.compose.animation.core.tween
import androidx.compose.foundation.border
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.draw.drawBehind
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import com.deepu.glyphlive.ui.PixelGrid
import com.deepu.glyphlive.ui.theme.JetBrainsMono
import com.deepu.glyphlive.ui.theme.NothingBorder
import com.deepu.glyphlive.ui.theme.TextDim

@Composable
fun MatrixPreviewCard(
    matrixState: IntArray,
    activePixelCount: Int,
    isConnected: Boolean,
    modifier: Modifier = Modifier
) {
    val infiniteTransition = rememberInfiniteTransition(label = "ambientGlow")
    val glowAlpha by infiniteTransition.animateFloat(
        initialValue = 0.02f,
        targetValue = 0.06f,
        animationSpec = infiniteRepeatable(
            animation = tween(3000),
            repeatMode = RepeatMode.Reverse
        ),
        label = "glowAlpha"
    )

    Column(
        modifier = modifier.fillMaxWidth(),
        horizontalAlignment = Alignment.CenterHorizontally
    ) {
        SectionHeader(
            title = "MATRIX PREVIEW",
            modifier = Modifier.padding(horizontal = 24.dp),
            trailingContent = {
                Text(
                    text = "$activePixelCount / 137 ACTIVE",
                    fontFamily = JetBrainsMono,
                    fontSize = 9.sp,
                    color = TextDim,
                    letterSpacing = 1.sp
                )
            }
        )

        Spacer(modifier = Modifier.height(8.dp))

        Box(
            modifier = Modifier
                .fillMaxWidth(0.40f)
                .then(
                    if (isConnected) {
                        Modifier.drawBehind {
                            drawCircle(
                                color = Color.White.copy(alpha = glowAlpha),
                                radius = size.width * 0.55f
                            )
                        }
                    } else Modifier
                ),
            contentAlignment = Alignment.Center
        ) {
            Box(
                modifier = Modifier
                    .fillMaxWidth()
                    .clip(CircleShape)
                    .border(1.dp, NothingBorder, CircleShape)
                    .padding(2.dp)
            ) {
                PixelGrid(
                    matrixState = matrixState,
                    onCellTap = { _, _ -> },
                    onCellDrag = { _, _, _, _ -> },
                    modifier = Modifier.fillMaxWidth(),
                    isInteractive = false
                )
            }
        }
    }
}
