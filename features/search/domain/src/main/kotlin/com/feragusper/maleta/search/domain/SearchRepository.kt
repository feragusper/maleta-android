package com.feragusper.maleta.search.domain

import com.feragusper.maleta.destination.domain.Destination
import com.feragusper.maleta.outcome.domain.Outcome

interface SearchRepository {
    suspend fun search(query: SearchQuery): Outcome<List<Destination>>
}
