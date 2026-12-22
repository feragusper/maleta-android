package com.feragusper.maleta.detail.data

import com.feragusper.maleta.cache.Clock
import com.feragusper.maleta.cache.TtlCache
import com.feragusper.maleta.destination.domain.Destination
import com.feragusper.maleta.detail.domain.DailyForecast
import com.feragusper.maleta.detail.domain.ForecastRepository
import com.feragusper.maleta.network.apiCall
import com.feragusper.maleta.outcome.domain.Outcome
import javax.inject.Inject
import javax.inject.Singleton

/** A singleton, because it owns the cache of forecasts. */
@Singleton
internal class DefaultForecastRepository @Inject constructor(
    private val api: ForecastApi,
    clock: Clock,
) : ForecastRepository {

    private val forecasts = TtlCache<Long, List<DailyForecast>>(clock)

    override suspend fun getForecast(destination: Destination): Outcome<List<DailyForecast>> {
        forecasts[destination.id]?.let { return Outcome.Success(it) }

        val outcome = apiCall {
            api.getForecast(destination.latitude, destination.longitude).toDomain()
        }
        if (outcome is Outcome.Success) {
            forecasts[destination.id] = outcome.value
        }
        return outcome
    }
}
