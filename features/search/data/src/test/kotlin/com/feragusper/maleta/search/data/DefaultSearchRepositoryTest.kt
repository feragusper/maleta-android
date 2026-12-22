package com.feragusper.maleta.search.data

import com.feragusper.maleta.cache.TtlCache
import com.feragusper.maleta.destination.data.DestinationDto
import com.feragusper.maleta.destination.data.toDomain
import com.feragusper.maleta.destination.domain.Destination
import com.feragusper.maleta.outcome.domain.DomainError
import com.feragusper.maleta.outcome.domain.Outcome
import com.feragusper.maleta.search.domain.SearchQuery
import com.feragusper.maleta.testing.FakeClock
import io.mockk.coEvery
import io.mockk.coVerify
import io.mockk.mockk
import kotlinx.coroutines.ExperimentalCoroutinesApi
import kotlinx.coroutines.awaitCancellation
import kotlinx.coroutines.cancelAndJoin
import kotlinx.coroutines.launch
import kotlinx.coroutines.test.runCurrent
import kotlinx.coroutines.test.runTest
import org.junit.Assert.assertEquals
import org.junit.Assert.assertNull
import org.junit.Test
import java.io.IOException
import kotlin.time.Duration.Companion.milliseconds
import kotlin.time.Duration.Companion.minutes

@OptIn(ExperimentalCoroutinesApi::class)
class DefaultSearchRepositoryTest {

    private val ttl = 3.minutes
    private val londres = query("londres")
    private val london = DestinationDto(2643743, "Londres", 51.50853, -0.12574)
    private val madrid = DestinationDto(3117735, "Madrid", 40.4165, -3.70256)

    private val api = mockk<SearchApi>()
    private val clock = FakeClock()
    private val destinations = TtlCache<Long, Destination>(clock)
    private val repository = DefaultSearchRepository(api, destinations, clock)

    @Test
    fun `same search within the ttl uses the network once`() = runTest {
        coEvery { api.search("londres") } returns SearchResponseDto(listOf(london))

        val first = repository.search(londres)
        clock.advanceBy(ttl - 1.milliseconds)
        val second = repository.search(londres)

        assertEquals(Outcome.Success(listOf(london.toDomain())), first)
        assertEquals(first, second)
        coVerify(exactly = 1) { api.search("londres") }
    }

    @Test
    fun `equivalent searches share an entry`() = runTest {
        coEvery { api.search("londres") } returns SearchResponseDto(listOf(london))

        repository.search(query("Londres"))
        repository.search(query(" londres "))

        coVerify(exactly = 1) { api.search("londres") }
    }

    @Test
    fun `expired entry is fetched again from network and updated`() = runTest {
        coEvery { api.search("londres") } returnsMany
            listOf(SearchResponseDto(listOf(london)), SearchResponseDto(listOf(madrid)))

        repository.search(londres)
        clock.advanceBy(ttl)
        val refreshed = repository.search(londres)
        val cached = repository.search(londres)

        assertEquals(Outcome.Success(listOf(madrid.toDomain())), refreshed)
        assertEquals(refreshed, cached)
        coVerify(exactly = 2) { api.search("londres") }
    }

    @Test
    fun `expired entry is not returned when the network fails`() = runTest {
        coEvery { api.search("londres") } returns SearchResponseDto(listOf(london)) andThenThrows
            IOException()

        repository.search(londres)
        clock.advanceBy(ttl)

        assertEquals(Outcome.Failure(DomainError.Network), repository.search(londres))
    }

    @Test
    fun `different searches do not share an entry`() = runTest {
        coEvery { api.search("londres") } returns SearchResponseDto(listOf(london))
        coEvery { api.search("madrid") } returns SearchResponseDto(listOf(madrid))

        repository.search(londres)

        assertEquals(
            Outcome.Success(listOf(madrid.toDomain())),
            repository.search(query("madrid")),
        )
    }

    @Test
    fun `empty result is cached`() = runTest {
        coEvery { api.search("londres") } returns SearchResponseDto()

        repository.search(londres)

        assertEquals(Outcome.Success(emptyList<Destination>()), repository.search(londres))
        coVerify(exactly = 1) { api.search("londres") }
    }

    @Test
    fun `least recently used search is requested again after 50 newer ones`() = runTest {
        coEvery { api.search(any()) } returns SearchResponseDto()

        repository.search(londres)
        repeat(50) { repository.search(query("city $it")) }
        repository.search(query("city 0"))
        repository.search(londres)

        coVerify(exactly = 1) { api.search("city 0") }
        coVerify(exactly = 2) { api.search("londres") }
    }

    @Test
    fun `error is not cached`() = runTest {
        coEvery { api.search("londres") } throws IOException() andThen
            SearchResponseDto(listOf(london))

        assertEquals(Outcome.Failure(DomainError.Network), repository.search(londres))
        assertEquals(Outcome.Success(listOf(london.toDomain())), repository.search(londres))
    }

    @Test
    fun `cancelled search returns nothing and is not cached`() = runTest {
        coEvery { api.search("londres") } coAnswers { awaitCancellation() } andThen
            SearchResponseDto(listOf(london))
        var cancelledOutcome: Outcome<List<Destination>>? = null

        val search = launch { cancelledOutcome = repository.search(londres) }
        runCurrent()
        search.cancelAndJoin()

        assertNull("CancellationException was swallowed", cancelledOutcome)
        assertEquals(Outcome.Success(listOf(london.toDomain())), repository.search(londres))
        coVerify(exactly = 2) { api.search("londres") }
    }

    @Test
    fun `found destinations are cached by id`() = runTest {
        coEvery { api.search("londres") } returns SearchResponseDto(listOf(london))

        repository.search(londres)

        assertEquals(london.toDomain(), destinations[london.id])
    }

    private fun query(text: String) = checkNotNull(SearchQuery.from(text))
}
