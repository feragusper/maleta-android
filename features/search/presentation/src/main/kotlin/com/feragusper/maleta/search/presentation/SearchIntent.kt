package com.feragusper.maleta.search.presentation

sealed interface SearchIntent {
    data class QueryChanged(val text: String) : SearchIntent
    data object RetryClicked : SearchIntent
}
