package com.feragusper.maleta.detail.domain

import com.feragusper.maleta.destination.domain.Destination
import com.feragusper.maleta.outcome.domain.Outcome

interface DestinationRepository {
    suspend fun getById(id: Long): Outcome<Destination>
}
