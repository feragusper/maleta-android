package com.feragusper.maleta.search.data

import retrofit2.http.GET
import retrofit2.http.Query

/** https://open-meteo.com/en/docs/geocoding-api */
internal interface SearchApi {

    @GET("v1/search?count=20&language=es&format=json")
    suspend fun search(@Query("name") name: String): SearchResponseDto
}
