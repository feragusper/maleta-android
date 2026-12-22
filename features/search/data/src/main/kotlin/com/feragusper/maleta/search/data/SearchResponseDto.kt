package com.feragusper.maleta.search.data

import com.feragusper.maleta.destination.data.DestinationDto
import com.feragusper.maleta.destination.data.toDomain
import com.feragusper.maleta.destination.domain.Destination
import kotlinx.serialization.Serializable

/** The API omits [results] when nothing matches. */
@Serializable
internal data class SearchResponseDto(
    val results: List<DestinationDto> = emptyList(),
)

internal fun SearchResponseDto.toDomain(): List<Destination> = results.map { it.toDomain() }
