package com.feragusper.maleta.detail.data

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
import java.time.LocalDate
import kotlin.time.Duration.Companion.milliseconds
import kotlin.time.Duration.Companion.minutes

class DefaultForecastRepositoryTest {

    private val ttl = 3.minutes
    private val london = destination(id = 1, latitude = 51.5, longitude = -0.1)
    private val madrid = destination(id = 2, latitude = 40.4, longitude = -3.7)
    private val londonForecast = forecast(minTemp = 4.7)
    private val madridForecast = forecast(minTemp = 1.2)

    private val api = mockk<ForecastApi>()
    private val clock = FakeClock()
    private val repository = DefaultForecastRepository(api, clock)

    @Test
    fun `same forecast within the ttl uses the network once`() = runTest {
        coEvery { api.getForecast(51.5, -0.1) } returns londonForecast

        val first = repository.getForecast(london)
        clock.advanceBy(ttl - 1.milliseconds)
        val second = repository.getForecast(london)

        assertEquals(Outcome.Success(londonForecast.toDomain()), first)
        assertEquals(first, second)
        coVerify(exactly = 1) { api.getForecast(any(), any()) }
    }

    @Test
    fun `expired forecast is fetched again from network`() = runTest {
        coEvery { api.getForecast(51.5, -0.1) } returnsMany listOf(londonForecast, madridForecast)

        repository.getForecast(london)
        clock.advanceBy(ttl)

        assertEquals(
            Outcome.Success(madridForecast.toDomain()),
            repository.getForecast(london),
        )
    }

    @Test
    fun `different destinations do not share a forecast`() = runTest {
        coEvery { api.getForecast(51.5, -0.1) } returns londonForecast
        coEvery { api.getForecast(40.4, -3.7) } returns madridForecast

        repository.getForecast(london)

        assertEquals(
            Outcome.Success(madridForecast.toDomain()),
            repository.getForecast(madrid),
        )
    }

    @Test
    fun `error is not cached`() = runTest {
        coEvery { api.getForecast(51.5, -0.1) } throws IOException() andThen londonForecast

        assertEquals(Outcome.Failure(DomainError.Network), repository.getForecast(london))
        assertEquals(
            Outcome.Success(londonForecast.toDomain()),
            repository.getForecast(london),
        )
    }

    private fun destination(id: Long, latitude: Double, longitude: Double) =
        Destination(id, "Destination $id", null, null, null, latitude, longitude)

    private fun forecast(minTemp: Double) = ForecastResponseDto(
        DailyDto(time = listOf(LocalDate.of(2026, 12, 22)), minTemp = listOf(minTemp)),
    )
}
