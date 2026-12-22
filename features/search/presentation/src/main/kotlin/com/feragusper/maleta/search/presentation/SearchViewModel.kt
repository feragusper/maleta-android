package com.feragusper.maleta.search.presentation

import androidx.lifecycle.SavedStateHandle
import androidx.lifecycle.ViewModel
import androidx.lifecycle.viewModelScope
import com.feragusper.maleta.destination.domain.Destination
import com.feragusper.maleta.outcome.domain.Outcome
import com.feragusper.maleta.search.domain.SearchDestinationsUseCase
import com.feragusper.maleta.search.domain.SearchQuery
import dagger.hilt.android.lifecycle.HiltViewModel
import kotlinx.coroutines.ExperimentalCoroutinesApi
import kotlinx.coroutines.delay
import kotlinx.coroutines.flow.MutableSharedFlow
import kotlinx.coroutines.flow.SharingStarted
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.map
import kotlinx.coroutines.flow.merge
import kotlinx.coroutines.flow.stateIn
import kotlinx.coroutines.flow.transformLatest
import javax.inject.Inject

@HiltViewModel
class SearchViewModel @Inject constructor(
    private val savedStateHandle: SavedStateHandle,
    private val searchDestinations: SearchDestinationsUseCase,
) : ViewModel() {

    // Survives the system killing the app in the background.
    private val text: StateFlow<String> = savedStateHandle.getStateFlow(TEXT_KEY, "")
    private val retries = MutableSharedFlow<Unit>(extraBufferCapacity = 1)

    /**
     * Every new text cancels the block of the previous one, wherever it is: waiting or searching.
     * The wait is inside the block because `debounce()` would let the previous search continue, and
     * show its results, until the new text gets through.
     */
    @OptIn(ExperimentalCoroutinesApi::class)
    val uiState: StateFlow<SearchUiState> =
        merge(text, retries.map { text.value })
            .transformLatest { text ->
                val query = SearchQuery.from(text)
                if (query == null) {
                    emit(SearchUiState(text, SearchContent.Idle))
                } else {
                    emit(SearchUiState(text, SearchContent.Loading))
                    delay(DEBOUNCE_MS)
                    emit(SearchUiState(text, searchDestinations(query).toContent()))
                }
            }
            // Stays active while the detail is open, so coming back does not search again.
            .stateIn(viewModelScope, SharingStarted.Lazily, SearchUiState())

    fun onIntent(intent: SearchIntent) {
        when (intent) {
            is SearchIntent.QueryChanged -> savedStateHandle[TEXT_KEY] = intent.text
            SearchIntent.RetryClicked -> retries.tryEmit(Unit)
        }
    }

    private fun Outcome<List<Destination>>.toContent(): SearchContent = when (this) {
        is Outcome.Success -> if (value.isEmpty()) SearchContent.Empty else SearchContent.Results(value)
        is Outcome.Failure -> SearchContent.Error(error)
    }

    private companion object {
        const val DEBOUNCE_MS = 300L
        const val TEXT_KEY = "text"
    }
}
