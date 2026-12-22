package com.feragusper.maleta.search.data

import com.feragusper.maleta.cache.Clock
import com.feragusper.maleta.cache.TtlCache
import com.feragusper.maleta.destination.domain.Destination
import com.feragusper.maleta.network.apiCall
import com.feragusper.maleta.outcome.domain.Outcome
import com.feragusper.maleta.search.domain.SearchQuery
import com.feragusper.maleta.search.domain.SearchRepository
import javax.inject.Inject
import javax.inject.Singleton

/** A singleton, because it owns the cache of searches. */
@Singleton
internal class DefaultSearchRepository @Inject constructor(
    private val api: SearchApi,
    private val destinations: TtlCache<Long, Destination>,
    clock: Clock,
) : SearchRepository {

    private val searches = TtlCache<SearchQuery, List<Destination>>(clock)

    override suspend fun search(query: SearchQuery): Outcome<List<Destination>> {
        searches[query]?.let { return Outcome.Success(it) }

        val outcome = apiCall { api.search(query.value).toDomain() }
        if (outcome is Outcome.Success) {
            searches[query] = outcome.value
            // Opening a result does not need another request.
            outcome.value.forEach { destinations[it.id] = it }
        }
        return outcome
    }
}
