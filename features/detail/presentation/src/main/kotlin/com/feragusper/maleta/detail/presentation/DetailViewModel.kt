package com.feragusper.maleta.detail.presentation

import androidx.lifecycle.ViewModel
import androidx.lifecycle.viewModelScope
import com.feragusper.maleta.detail.domain.DestinationForecast
import com.feragusper.maleta.detail.domain.GetDestinationForecastUseCase
import com.feragusper.maleta.detail.domain.GetPackingListUseCase
import com.feragusper.maleta.outcome.domain.Outcome
import dagger.assisted.Assisted
import dagger.assisted.AssistedFactory
import dagger.assisted.AssistedInject
import dagger.hilt.android.lifecycle.HiltViewModel
import kotlinx.coroutines.ExperimentalCoroutinesApi
import kotlinx.coroutines.flow.MutableSharedFlow
import kotlinx.coroutines.flow.SharingStarted
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.onStart
import kotlinx.coroutines.flow.stateIn
import kotlinx.coroutines.flow.transformLatest

@HiltViewModel(assistedFactory = DetailViewModel.Factory::class)
class DetailViewModel @AssistedInject constructor(
    @Assisted private val destinationId: Long,
    private val getDestinationForecast: GetDestinationForecastUseCase,
    private val getPackingList: GetPackingListUseCase,
) : ViewModel() {

    private val retries = MutableSharedFlow<Unit>(extraBufferCapacity = 1)

    @OptIn(ExperimentalCoroutinesApi::class)
    val uiState: StateFlow<DetailUiState> =
        retries
            .onStart { emit(Unit) }
            .transformLatest {
                emit(DetailUiState.Loading)
                emit(getDestinationForecast(destinationId).toUiState())
            }
            .stateIn(viewModelScope, SharingStarted.Lazily, DetailUiState.Loading)

    fun onIntent(intent: DetailIntent) {
        when (intent) {
            DetailIntent.RetryClicked -> retries.tryEmit(Unit)
        }
    }

    private fun Outcome<DestinationForecast>.toUiState(): DetailUiState = when (this) {
        is Outcome.Success -> DetailUiState.Ready(
            forecast = value,
            packingList = getPackingList(value.days),
        )
        is Outcome.Failure -> DetailUiState.Error(error)
    }

    @AssistedFactory
    interface Factory {
        fun create(destinationId: Long): DetailViewModel
    }
}
