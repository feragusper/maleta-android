package com.feragusper.maleta.detail.domain

import com.feragusper.maleta.destination.domain.Destination
import com.feragusper.maleta.outcome.domain.DomainError
import com.feragusper.maleta.outcome.domain.Outcome
import io.mockk.coEvery
import io.mockk.coVerify
import io.mockk.mockk
import kotlinx.coroutines.test.runTest
import org.junit.Assert.assertEquals
import org.junit.Test
import java.time.LocalDate

class GetDestinationForecastUseCaseTest {

    private val destination = destination(id = 2643743)
    private val days = listOf(
        DailyForecast(
            date = LocalDate.of(2026, 12, 22),
            minTemp = 4.7,
            maxTemp = 8.5,
            rainProbability = 18,
            uvIndex = 0.25,
        ),
    )

    private val destinationRepository = mockk<DestinationRepository>()
    private val forecastRepository = mockk<ForecastRepository>()
    private val getDestinationForecast =
        GetDestinationForecastUseCase(destinationRepository, forecastRepository)

    @Test
    fun `destination and its forecast are combined`() = runTest {
        coEvery { destinationRepository.getById(destination.id) } returns Outcome.Success(destination)
        coEvery { forecastRepository.getForecast(destination) } returns Outcome.Success(days)

        assertEquals(
            Outcome.Success(DestinationForecast(destination, days)),
            getDestinationForecast(destination.id),
        )
    }

    @Test
    fun `destination error is propagated without requesting the forecast`() = runTest {
        coEvery { destinationRepository.getById(destination.id) } returns
            Outcome.Failure(DomainError.Server)

        assertEquals(Outcome.Failure(DomainError.Server), getDestinationForecast(destination.id))
        coVerify(exactly = 0) { forecastRepository.getForecast(any()) }
    }

    @Test
    fun `forecast error is propagated`() = runTest {
        coEvery { destinationRepository.getById(destination.id) } returns Outcome.Success(destination)
        coEvery { forecastRepository.getForecast(destination) } returns
            Outcome.Failure(DomainError.Network)

        assertEquals(Outcome.Failure(DomainError.Network), getDestinationForecast(destination.id))
    }
}

private fun destination(id: Long) = Destination(
    id = id,
    name = "Londres",
    region = "Inglaterra",
    country = "Reino Unido",
    population = null,
    latitude = 51.50853,
    longitude = -0.12574,
)
