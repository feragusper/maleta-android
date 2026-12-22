package com.feragusper.maleta.detail.presentation

import com.feragusper.maleta.detail.domain.DestinationForecast
import com.feragusper.maleta.outcome.domain.DomainError

sealed interface DetailUiState {
    data object Loading : DetailUiState
    data class Ready(val forecast: DestinationForecast) : DetailUiState
    data class Error(val error: DomainError) : DetailUiState
}
