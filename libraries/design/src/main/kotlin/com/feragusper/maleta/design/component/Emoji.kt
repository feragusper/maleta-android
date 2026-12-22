package com.feragusper.maleta.design.component

import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.ui.Modifier
import androidx.compose.ui.platform.LocalDensity
import androidx.compose.ui.semantics.clearAndSetSemantics
import androidx.compose.ui.unit.Dp

/** Decorative: screen readers skip it, and it keeps its [size] when the user enlarges the text. */
@Composable
fun Emoji(emoji: String, size: Dp, modifier: Modifier = Modifier) {
    val textSize = with(LocalDensity.current) { size.toSp() }
    Text(
        text = emoji,
        modifier = modifier.clearAndSetSemantics {},
        fontSize = textSize,
        lineHeight = textSize * 1.2f,
    )
}
