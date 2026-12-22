package com.feragusper.maleta.detail.data

import com.feragusper.maleta.cache.TtlCache
import com.feragusper.maleta.destination.data.toDomain
import com.feragusper.maleta.destination.domain.Destination
import com.feragusper.maleta.detail.domain.DestinationRepository
import com.feragusper.maleta.network.apiCall
import com.feragusper.maleta.outcome.domain.Outcome
import javax.inject.Inject

internal class DefaultDestinationRepository @Inject constructor(
    private val api: DestinationApi,
    private val destinations: TtlCache<Long, Destination>,
) : DestinationRepository {

    override suspend fun getById(id: Long): Outcome<Destination> {
        destinations[id]?.let { return Outcome.Success(it) }

        val outcome = apiCall { api.getById(id).toDomain() }
        if (outcome is Outcome.Success) {
            destinations[id] = outcome.value
        }
        return outcome
    }
}
