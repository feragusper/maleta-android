package com.feragusper.maleta.detail.data

import com.feragusper.maleta.detail.domain.DailyForecast
import kotlinx.serialization.SerialName
import kotlinx.serialization.Serializable
import java.time.LocalDate

@Serializable
internal data class ForecastResponseDto(
    val daily: DailyDto,
)

/** Parallel lists: the values at a given index belong to the day at the same index in [time]. */
@Serializable
internal data class DailyDto(
    val time: List<@Serializable(with = LocalDateSerializer::class) LocalDate>,
    @SerialName("temperature_2m_min") val minTemp: List<Double?> = emptyList(),
    @SerialName("temperature_2m_max") val maxTemp: List<Double?> = emptyList(),
    @SerialName("precipitation_probability_max") val rainProbability: List<Int?> = emptyList(),
    @SerialName("uv_index_max") val uvIndex: List<Double?> = emptyList(),
)

internal fun ForecastResponseDto.toDomain(): List<DailyForecast> =
    daily.time.mapIndexed { index, date ->
        DailyForecast(
            date = date,
            minTemp = daily.minTemp.getOrNull(index),
            maxTemp = daily.maxTemp.getOrNull(index),
            rainProbability = daily.rainProbability.getOrNull(index),
            uvIndex = daily.uvIndex.getOrNull(index),
        )
    }
