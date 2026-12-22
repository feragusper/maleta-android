package com.feragusper.maleta.detail.domain

import com.feragusper.maleta.destination.domain.Destination

data class DestinationForecast(
    val destination: Destination,
    val days: List<DailyForecast>,
)
