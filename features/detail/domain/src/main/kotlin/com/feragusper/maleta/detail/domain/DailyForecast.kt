package com.feragusper.maleta.detail.domain

import java.time.LocalDate

/** Temperatures are in °C and [rainProbability] is a percentage. Missing data is `null`. */
data class DailyForecast(
    val date: LocalDate,
    val minTemp: Double?,
    val maxTemp: Double?,
    val rainProbability: Int?,
    val uvIndex: Double?,
)
