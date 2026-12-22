package com.feragusper.maleta.detail.domain

import com.feragusper.maleta.outcome.domain.Outcome
import com.feragusper.maleta.outcome.domain.flatMap
import com.feragusper.maleta.outcome.domain.map
import javax.inject.Inject

class GetDestinationForecastUseCase @Inject constructor(
    private val destinationRepository: DestinationRepository,
    private val forecastRepository: ForecastRepository,
) {

    suspend operator fun invoke(id: Long): Outcome<DestinationForecast> =
        destinationRepository.getById(id).flatMap { destination ->
            forecastRepository.getForecast(destination)
                .map { days -> DestinationForecast(destination, days) }
        }
}
