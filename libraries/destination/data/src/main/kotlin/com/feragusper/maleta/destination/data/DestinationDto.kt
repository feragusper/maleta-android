package com.feragusper.maleta.destination.data

import com.feragusper.maleta.destination.domain.Destination
import kotlinx.serialization.SerialName
import kotlinx.serialization.Serializable

/** The API omits empty fields, so everything that may be missing has a default value. */
@Serializable
data class DestinationDto(
    val id: Long,
    val name: String,
    val latitude: Double,
    val longitude: Double,
    @SerialName("admin1") val region: String? = null,
    val country: String? = null,
    val population: Long? = null,
)

fun DestinationDto.toDomain() = Destination(
    id = id,
    name = name,
    region = region,
    country = country,
    population = population,
    latitude = latitude,
    longitude = longitude,
)
