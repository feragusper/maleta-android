package com.feragusper.maleta.detail.data

import com.feragusper.maleta.detail.domain.DailyForecast
import com.feragusper.maleta.network.ApiJson
import com.feragusper.maleta.testing.fixture
import org.junit.Assert.assertEquals
import org.junit.Test
import java.time.LocalDate

class ForecastResponseDtoTest {

    @Test
    fun `parallel lists become one entry per day`() {
        val days = daysIn("forecast_londres.json")

        assertEquals(7, days.size)
        assertEquals(
            DailyForecast(
                date = LocalDate.of(2026, 12, 26),
                minTemp = 6.3,
                maxTemp = 12.3,
                rainProbability = 78,
                uvIndex = 0.9,
            ),
            days[4],
        )
    }

    @Test
    fun `null values are kept as missing data`() {
        assertEquals(
            DailyForecast(
                date = LocalDate.of(2027, 1, 6),
                minTemp = null,
                maxTemp = null,
                rainProbability = null,
                uvIndex = 0.6,
            ),
            daysIn("forecast_with_nulls.json").last(),
        )
    }

    @Test
    fun `lists shorter than the number of days are missing data`() {
        val today = LocalDate.of(2026, 12, 22)
        val response = ForecastResponseDto(
            DailyDto(time = listOf(today, today.plusDays(1)), minTemp = listOf(4.7)),
        )

        assertEquals(
            listOf(
                DailyForecast(today, 4.7, null, null, null),
                DailyForecast(today.plusDays(1), null, null, null, null),
            ),
            response.toDomain(),
        )
    }

    private fun daysIn(fixture: String) =
        ApiJson.decodeFromString<ForecastResponseDto>(fixture(fixture)).toDomain()
}
