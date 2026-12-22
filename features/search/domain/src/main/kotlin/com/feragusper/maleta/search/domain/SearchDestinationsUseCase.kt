package com.feragusper.maleta.search.domain

import com.feragusper.maleta.destination.domain.Destination
import com.feragusper.maleta.outcome.domain.Outcome
import com.feragusper.maleta.outcome.domain.map
import javax.inject.Inject

class SearchDestinationsUseCase @Inject constructor(
    private val repository: SearchRepository,
) {

    suspend operator fun invoke(query: SearchQuery): Outcome<List<Destination>> =
        repository.search(query).map { it.withoutDuplicates() }

    /**
     * Destinations with the same name, region and country look identical to the user, so only the
     * most populated one is kept. An unknown population ranks lowest, and ties keep the first one.
     */
    private fun List<Destination>.withoutDuplicates(): List<Destination> =
        groupBy { Triple(it.name, it.region, it.country) }
            .values
            .map { duplicates -> duplicates.maxBy { it.population ?: UNKNOWN_POPULATION } }

    private companion object {
        const val UNKNOWN_POPULATION = -1L
    }
}
