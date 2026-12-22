package com.feragusper.maleta

import androidx.compose.runtime.Composable
import androidx.navigation3.runtime.entryProvider
import androidx.navigation3.runtime.rememberNavBackStack
import com.feragusper.maleta.detail.presentation.DetailKey
import com.feragusper.maleta.detail.presentation.detailEntry
import com.feragusper.maleta.navigation.SlidingNavDisplay
import com.feragusper.maleta.search.presentation.SearchKey
import com.feragusper.maleta.search.presentation.searchEntry

@Composable
fun MaletaNavDisplay() {
    val backStack = rememberNavBackStack(SearchKey)

    SlidingNavDisplay(
        backStack = backStack,
        entryProvider = entryProvider {
            searchEntry(
                onDestinationClick = { id ->
                    // Ignores a second tap while the detail is opening.
                    if (backStack.lastOrNull() == SearchKey) backStack.add(DetailKey(id))
                },
            )
            detailEntry(onBack = { backStack.removeLastOrNull() })
        },
    )
}
