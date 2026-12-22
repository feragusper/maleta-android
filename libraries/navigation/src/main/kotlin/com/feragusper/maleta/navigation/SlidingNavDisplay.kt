package com.feragusper.maleta.navigation

import androidx.compose.animation.AnimatedContentTransitionScope
import androidx.compose.animation.AnimatedContentTransitionScope.SlideDirection
import androidx.compose.animation.ContentTransform
import androidx.compose.animation.togetherWith
import androidx.compose.runtime.Composable
import androidx.lifecycle.viewmodel.navigation3.rememberViewModelStoreNavEntryDecorator
import androidx.navigation3.runtime.NavBackStack
import androidx.navigation3.runtime.NavEntry
import androidx.navigation3.runtime.NavKey
import androidx.navigation3.runtime.rememberSaveableStateHolderNavEntryDecorator
import androidx.navigation3.ui.NavDisplay

/** New screens come in from the end of the current one, and leave the same way. */
@Composable
fun SlidingNavDisplay(
    backStack: NavBackStack<NavKey>,
    entryProvider: (NavKey) -> NavEntry<NavKey>,
) {
    NavDisplay(
        backStack = backStack,
        onBack = { backStack.removeLastOrNull() },
        // Scopes saveable state and ViewModels to each back stack entry.
        entryDecorators = listOf(
            rememberSaveableStateHolderNavEntryDecorator(),
            rememberViewModelStoreNavEntryDecorator(),
        ),
        transitionSpec = { slideTowards(SlideDirection.Start) },
        popTransitionSpec = { slideTowards(SlideDirection.End) },
        predictivePopTransitionSpec = { slideTowards(SlideDirection.End) },
        entryProvider = entryProvider,
    )
}

private fun AnimatedContentTransitionScope<*>.slideTowards(direction: SlideDirection): ContentTransform =
    slideIntoContainer(direction) togetherWith slideOutOfContainer(direction)
