package com.feragusper.maleta.search.presentation

import androidx.lifecycle.SavedStateHandle
import com.feragusper.maleta.destination.domain.Destination
import com.feragusper.maleta.outcome.domain.DomainError
import com.feragusper.maleta.outcome.domain.Outcome
import com.feragusper.maleta.search.domain.SearchDestinationsUseCase
import com.feragusper.maleta.search.domain.SearchQuery
import com.feragusper.maleta.testing.MainDispatcherRule
import com.feragusper.maleta.testing.collectInBackground
import io.mockk.coEvery
import io.mockk.coVerify
import io.mockk.mockk
import kotlinx.coroutines.CancellationException
import kotlinx.coroutines.ExperimentalCoroutinesApi
import kotlinx.coroutines.awaitCancellation
import kotlinx.coroutines.delay
import kotlinx.coroutines.flow.toList
import kotlinx.coroutines.launch
import kotlinx.coroutines.test.UnconfinedTestDispatcher
import kotlinx.coroutines.test.advanceUntilIdle
import kotlinx.coroutines.test.runCurrent
import kotlinx.coroutines.test.runTest
import org.junit.Assert.assertEquals
import org.junit.Assert.assertFalse
import org.junit.Assert.assertTrue
import org.junit.Rule
import org.junit.Test

@OptIn(ExperimentalCoroutinesApi::class)
class SearchViewModelTest {

    @get:Rule
    val mainDispatcherRule = MainDispatcherRule()

    private val madrid = destination(id = 1, name = "Madrid")
    private val barcelona = destination(id = 2, name = "Barcelona")

    private val searchDestinations = mockk<SearchDestinationsUseCase>()
    private val savedStateHandle = SavedStateHandle()
    private val viewModel by lazy { SearchViewModel(savedStateHandle, searchDestinations) }

    @Test
    fun `initial state is idle`() {
        assertEquals(SearchUiState("", SearchContent.Idle), viewModel.uiState.value)
    }

    @Test
    fun `text is shown exactly as typed, before the search starts`() = runTest {
        collectInBackground(viewModel.uiState)
        coEvery { searchDestinations(query("madrid")) } returns Outcome.Success(listOf(madrid))

        type(" Madrid ")
        runCurrent()

        assertEquals(SearchUiState(" Madrid ", SearchContent.Loading), viewModel.uiState.value)
    }

    @Test
    fun `found destinations are shown`() = runTest {
        collectInBackground(viewModel.uiState)
        coEvery { searchDestinations(query("madrid")) } returns Outcome.Success(listOf(madrid))

        type("madrid")
        advanceUntilIdle()

        assertEquals(
            SearchUiState("madrid", SearchContent.Results(listOf(madrid))),
            viewModel.uiState.value,
        )
    }

    @Test
    fun `no destinations found is an empty state`() = runTest {
        collectInBackground(viewModel.uiState)
        coEvery { searchDestinations(query("zzzz")) } returns Outcome.Success(emptyList())

        type("zzzz")
        advanceUntilIdle()

        assertEquals(SearchContent.Empty, viewModel.uiState.value.content)
    }

    @Test
    fun `failed search can be retried`() = runTest {
        collectInBackground(viewModel.uiState)
        coEvery { searchDestinations(query("madrid")) } returnsMany
            listOf(Outcome.Failure(DomainError.Network), Outcome.Success(listOf(madrid)))

        type("madrid")
        advanceUntilIdle()
        assertEquals(SearchContent.Error(DomainError.Network), viewModel.uiState.value.content)

        viewModel.onIntent(SearchIntent.RetryClicked)
        runCurrent()
        assertEquals(SearchUiState("madrid", SearchContent.Loading), viewModel.uiState.value)
        advanceUntilIdle()
        assertEquals(SearchContent.Results(listOf(madrid)), viewModel.uiState.value.content)
    }

    @Test
    fun `new search cancels the one in flight without waiting for the debounce`() = runTest {
        collectInBackground(viewModel.uiState)
        val cancellation = searchUntilCancelled("madrid")
        coEvery { searchDestinations(query("barcelona")) } returns
            Outcome.Success(listOf(barcelona))
        type("madrid")
        advanceUntilIdle()
        assertFalse(cancellation.happened)

        type("barcelona")
        runCurrent()

        assertTrue(cancellation.happened)
    }

    @Test
    fun `results of the previous query are never shown`() = runTest {
        coEvery { searchDestinations(query("madrid")) } coAnswers {
            delay(1_000)
            Outcome.Success(listOf(madrid))
        }
        coEvery { searchDestinations(query("barcelona")) } returns
            Outcome.Success(listOf(barcelona))
        val states = mutableListOf<SearchUiState>()
        backgroundScope.launch(UnconfinedTestDispatcher(testScheduler)) {
            viewModel.uiState.toList(states)
        }

        type("madrid")
        // The first response would arrive while the second search is still in its debounce.
        delay(1_200)
        type("barcelona")
        advanceUntilIdle()

        assertEquals(
            listOf(
                SearchUiState("", SearchContent.Idle),
                SearchUiState("madrid", SearchContent.Loading),
                SearchUiState("barcelona", SearchContent.Loading),
                SearchUiState("barcelona", SearchContent.Results(listOf(barcelona))),
            ),
            states,
        )
    }

    @Test
    fun `typing fast sends a single search`() = runTest {
        collectInBackground(viewModel.uiState)
        coEvery { searchDestinations(any()) } returns Outcome.Success(listOf(madrid))

        listOf("ma", "mad", "madr", "madri", "madrid").forEach { text ->
            type(text)
            delay(100)
        }
        advanceUntilIdle()

        coVerify(exactly = 1) { searchDestinations(any()) }
        coVerify(exactly = 1) { searchDestinations(query("madrid")) }
    }

    @Test
    fun `clearing the text cancels the search and goes back to idle`() = runTest {
        collectInBackground(viewModel.uiState)
        val cancellation = searchUntilCancelled("madrid")
        type("madrid")
        advanceUntilIdle()

        type("")
        advanceUntilIdle()

        assertTrue(cancellation.happened)
        assertEquals(SearchUiState("", SearchContent.Idle), viewModel.uiState.value)
    }

    @Test
    fun `text that is too short is not searched`() = runTest {
        collectInBackground(viewModel.uiState)
        type("m")
        advanceUntilIdle()

        assertEquals(SearchUiState("m", SearchContent.Idle), viewModel.uiState.value)
    }

    @Test
    fun `search is restored after the system kills the app`() = runTest {
        collectInBackground(viewModel.uiState)
        coEvery { searchDestinations(query("madrid")) } returns Outcome.Success(listOf(madrid))
        type("Madrid")
        advanceUntilIdle()

        val restored = SearchViewModel(savedStateHandle, searchDestinations)
        collectInBackground(restored.uiState)
        runCurrent()

        assertEquals(SearchUiState("Madrid", SearchContent.Loading), restored.uiState.value)
        advanceUntilIdle()
        assertEquals(SearchContent.Results(listOf(madrid)), restored.uiState.value.content)
    }

    @Test
    fun `coming back to the screen does not search again`() = runTest {
        coEvery { searchDestinations(query("madrid")) } returns Outcome.Success(listOf(madrid))
        val firstVisit = launch { viewModel.uiState.collect {} }
        type("madrid")
        advanceUntilIdle()

        firstVisit.cancel()
        delay(60_000)
        collectInBackground(viewModel.uiState)
        advanceUntilIdle()

        assertEquals(SearchContent.Results(listOf(madrid)), viewModel.uiState.value.content)
        coVerify(exactly = 1) { searchDestinations(any()) }
    }

    private class Cancellation(var happened: Boolean = false)

    private fun searchUntilCancelled(text: String): Cancellation {
        val cancellation = Cancellation()
        coEvery { searchDestinations(query(text)) } coAnswers {
            try {
                awaitCancellation()
            } catch (e: CancellationException) {
                cancellation.happened = true
                throw e
            }
        }
        return cancellation
    }

    private fun type(text: String) = viewModel.onIntent(SearchIntent.QueryChanged(text))

    private fun query(text: String) = checkNotNull(SearchQuery.from(text))

    private fun destination(id: Long, name: String) =
        Destination(id, name, region = null, country = "España", population = null, 0.0, 0.0)
}
