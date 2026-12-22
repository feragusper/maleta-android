package com.feragusper.maleta.search.presentation

import androidx.hilt.lifecycle.viewmodel.compose.hiltViewModel
import androidx.navigation3.runtime.EntryProviderScope
import androidx.navigation3.runtime.NavKey
import kotlinx.serialization.Serializable

@Serializable
data object SearchKey : NavKey

fun EntryProviderScope<NavKey>.searchEntry(onDestinationClick: (id: Long) -> Unit) {
    entry<SearchKey> {
        SearchScreen(
            viewModel = hiltViewModel<SearchViewModel>(),
            onDestinationClick = onDestinationClick,
        )
    }
}
