package com.feragusper.maleta.detail.presentation

import com.feragusper.maleta.destination.domain.Destination
import com.feragusper.maleta.detail.domain.DestinationForecast
import com.feragusper.maleta.detail.domain.GetDestinationForecastUseCase
import com.feragusper.maleta.outcome.domain.DomainError
import com.feragusper.maleta.outcome.domain.Outcome
import com.feragusper.maleta.testing.MainDispatcherRule
import com.feragusper.maleta.testing.collectInBackground
import io.mockk.coEvery
import io.mockk.mockk
import kotlinx.coroutines.ExperimentalCoroutinesApi
import kotlinx.coroutines.delay
import kotlinx.coroutines.test.advanceUntilIdle
import kotlinx.coroutines.test.runCurrent
import kotlinx.coroutines.test.runTest
import org.junit.Assert.assertEquals
import org.junit.Rule
import org.junit.Test

@OptIn(ExperimentalCoroutinesApi::class)
class DetailViewModelTest {

    @get:Rule
    val mainDispatcherRule = MainDispatcherRule()

    private val forecast = DestinationForecast(
        destination = Destination(ID, "Londres", "Inglaterra", "Reino Unido", null, 51.5, -0.1),
        days = emptyList(),
    )

    private val getDestinationForecast = mockk<GetDestinationForecastUseCase>()
    private val viewModel by lazy { DetailViewModel(ID, getDestinationForecast) }

    @Test
    fun `forecast is loaded when the screen opens`() = runTest {
        coEvery { getDestinationForecast(ID) } returns Outcome.Success(forecast)

        collectInBackground(viewModel.uiState)
        assertEquals(DetailUiState.Loading, viewModel.uiState.value)
        advanceUntilIdle()
        assertEquals(DetailUiState.Ready(forecast), viewModel.uiState.value)
    }

    @Test
    fun `error is shown`() = runTest {
        coEvery { getDestinationForecast(ID) } returns Outcome.Failure(DomainError.Server)

        collectInBackground(viewModel.uiState)
        advanceUntilIdle()

        assertEquals(DetailUiState.Error(DomainError.Server), viewModel.uiState.value)
    }

    @Test
    fun `retry loads the forecast again`() = runTest {
        coEvery { getDestinationForecast(ID) } returns
            Outcome.Failure(DomainError.Network)
        collectInBackground(viewModel.uiState)
        advanceUntilIdle()

        coEvery { getDestinationForecast(ID) } coAnswers {
            delay(100)
            Outcome.Success(forecast)
        }
        viewModel.onIntent(DetailIntent.RetryClicked)
        runCurrent()

        assertEquals(DetailUiState.Loading, viewModel.uiState.value)
        advanceUntilIdle()
        assertEquals(DetailUiState.Ready(forecast), viewModel.uiState.value)
    }

    private companion object {
        const val ID = 2643743L
    }
}
