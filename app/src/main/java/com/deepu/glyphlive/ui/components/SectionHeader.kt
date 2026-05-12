package com.deepu.glyphlive.ui.components

import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.unit.sp
import com.deepu.glyphlive.ui.theme.JetBrainsMono
import com.deepu.glyphlive.ui.theme.TextMuted

// ══════════════════════════════════════════════════════════════
// SectionHeader — Industrial uppercase section label
//
//   MATRIX PREVIEW                        47 / 137 ACTIVE
//
// ══════════════════════════════════════════════════════════════

/**
 * Compact section header with monospace uppercase text
 * and optional trailing content slot.
 *
 * @param title          Section name (rendered uppercase)
 * @param trailingContent Optional composable at the right (counter, badge)
 */
@Composable
fun SectionHeader(
    title: String,
    modifier: Modifier = Modifier,
    trailingContent: @Composable (() -> Unit)? = null
) {
    Row(
        modifier = modifier.fillMaxWidth(),
        verticalAlignment = Alignment.CenterVertically,
        horizontalArrangement = Arrangement.SpaceBetween
    ) {
        Text(
            text = title.uppercase(),
            fontFamily = JetBrainsMono,
            fontSize = 10.sp,
            color = TextMuted,
            letterSpacing = 2.sp
        )
        trailingContent?.invoke()
    }
}
