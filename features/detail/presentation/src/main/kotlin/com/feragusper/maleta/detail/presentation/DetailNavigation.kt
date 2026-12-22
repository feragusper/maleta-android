package com.feragusper.maleta.detail.presentation

import androidx.hilt.lifecycle.viewmodel.compose.hiltViewModel
import androidx.lifecycle.compose.dropUnlessResumed
import androidx.navigation3.runtime.EntryProviderScope
import androidx.navigation3.runtime.NavKey
import kotlinx.serialization.Serializable

@Serializable
data class DetailKey(val id: Long) : NavKey

fun EntryProviderScope<NavKey>.detailEntry(onBack: () -> Unit) {
    entry<DetailKey> { key ->
        DetailScreen(
            viewModel = hiltViewModel<DetailViewModel, DetailViewModel.Factory>(
                creationCallback = { factory -> factory.create(key.id) },
            ),
            // Ignores a second tap while the screen is closing.
            onBack = dropUnlessResumed(block = onBack),
        )
    }
}
