package com.feragusper.maleta.design.component

import androidx.compose.animation.AnimatedContent
import androidx.compose.animation.ExitTransition
import androidx.compose.animation.fadeIn
import androidx.compose.animation.slideInVertically
import androidx.compose.animation.togetherWith
import androidx.compose.runtime.Composable
import androidx.compose.ui.Modifier

/**
 * Animates the change from one type of state to another, such as from loading to results.
 *
 * Only the new content is animated. The old one goes away at once, so outdated results are not
 * visible during the transition.
 */
@Composable
fun <T : Any> StatusTransition(
    state: T,
    modifier: Modifier = Modifier,
    content: @Composable (T) -> Unit,
) {
    AnimatedContent(
        targetState = state,
        modifier = modifier,
        transitionSpec = {
            fadeIn() + slideInVertically { height -> height / 12 } togetherWith ExitTransition.None
        },
        contentKey = { it::class },
    ) { content(it) }
}
