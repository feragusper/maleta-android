package com.feragusper.maleta.search.presentation

import com.feragusper.maleta.destination.domain.Destination
import com.feragusper.maleta.outcome.domain.DomainError

data class SearchUiState(
    val query: String = "",
    val content: SearchContent = SearchContent.Idle,
)

sealed interface SearchContent {
    data object Idle : SearchContent
    data object Loading : SearchContent
    data object Empty : SearchContent
    data class Results(val items: List<Destination>) : SearchContent
    data class Error(val error: DomainError) : SearchContent
}
