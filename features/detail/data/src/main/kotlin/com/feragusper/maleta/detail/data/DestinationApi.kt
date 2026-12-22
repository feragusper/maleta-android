package com.feragusper.maleta.detail.data

import com.feragusper.maleta.destination.data.DestinationDto
import retrofit2.http.GET
import retrofit2.http.Query

/** https://open-meteo.com/en/docs/geocoding-api */
internal interface DestinationApi {

    @GET("v1/get?language=es&format=json")
    suspend fun getById(@Query("id") id: Long): DestinationDto
}
