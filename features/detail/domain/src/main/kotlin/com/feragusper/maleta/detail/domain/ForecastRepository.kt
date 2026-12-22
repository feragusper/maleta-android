package com.feragusper.maleta.detail.domain

import com.feragusper.maleta.destination.domain.Destination
import com.feragusper.maleta.outcome.domain.Outcome

interface ForecastRepository {
    suspend fun getForecast(destination: Destination): Outcome<List<DailyForecast>>
}
