package com.feragusper.maleta.detail.data

import com.feragusper.maleta.cache.TtlCache
import com.feragusper.maleta.destination.data.DestinationDto
import com.feragusper.maleta.destination.data.toDomain
import com.feragusper.maleta.destination.domain.Destination
import com.feragusper.maleta.outcome.domain.DomainError
import com.feragusper.maleta.outcome.domain.Outcome
import com.feragusper.maleta.testing.FakeClock
import io.mockk.coEvery
import io.mockk.coVerify
import io.mockk.mockk
import kotlinx.coroutines.test.runTest
import org.junit.Assert.assertEquals
import org.junit.Test
import java.io.IOException
import kotlin.time.Duration.Companion.minutes

class DefaultDestinationRepositoryTest {

    private val london = DestinationDto(2643743, "Londres", 51.50853, -0.12574)

    private val api = mockk<DestinationApi>()
    private val clock = FakeClock()
    private val destinations = TtlCache<Long, Destination>(clock)
    private val repository = DefaultDestinationRepository(api, destinations)

    @Test
    fun `destination found by a search is not requested again`() = runTest {
        destinations[london.id] = london.toDomain()

        assertEquals(Outcome.Success(london.toDomain()), repository.getById(london.id))
        coVerify(exactly = 0) { api.getById(any()) }
    }

    @Test
    fun `unknown destination is requested once`() = runTest {
        coEvery { api.getById(london.id) } returns london

        val first = repository.getById(london.id)
        val second = repository.getById(london.id)

        assertEquals(Outcome.Success(london.toDomain()), first)
        assertEquals(first, second)
        coVerify(exactly = 1) { api.getById(london.id) }
    }

    @Test
    fun `expired destination is requested by id`() = runTest {
        coEvery { api.getById(london.id) } returns london

        destinations[london.id] = london.toDomain()
        clock.advanceBy(3.minutes)
        repository.getById(london.id)

        coVerify(exactly = 1) { api.getById(london.id) }
    }

    @Test
    fun `destination error is not cached`() = runTest {
        coEvery { api.getById(london.id) } throws IOException() andThen london

        assertEquals(Outcome.Failure(DomainError.Network), repository.getById(london.id))
        assertEquals(Outcome.Success(london.toDomain()), repository.getById(london.id))
    }
}
