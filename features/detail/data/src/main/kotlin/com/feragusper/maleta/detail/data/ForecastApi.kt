package com.feragusper.maleta.detail.data

import retrofit2.http.GET
import retrofit2.http.Query

internal const val FORECAST_BASE_URL = "https://api.open-meteo.com/"

private const val DAILY_VARIABLES =
    "temperature_2m_max,temperature_2m_min,precipitation_probability_max,uv_index_max"

/** https://open-meteo.com/en/docs */
internal interface ForecastApi {

    @GET("v1/forecast?daily=$DAILY_VARIABLES&timezone=auto&forecast_days=7")
    suspend fun getForecast(
        @Query("latitude") latitude: Double,
        @Query("longitude") longitude: Double,
    ): ForecastResponseDto
}
