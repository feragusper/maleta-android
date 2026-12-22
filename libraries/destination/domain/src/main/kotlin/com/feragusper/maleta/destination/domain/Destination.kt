package com.feragusper.maleta.destination.domain

data class Destination(
    val id: Long,
    val name: String,
    val region: String?,
    val country: String?,
    val population: Long?,
    val latitude: Double,
    val longitude: Double,
)

/** Region and country, or `null` when both are unknown. */
val Destination.location: String?
    get() = listOfNotNull(region, country).joinToString().ifEmpty { null }
