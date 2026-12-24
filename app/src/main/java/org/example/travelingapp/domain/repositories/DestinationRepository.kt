package org.example.travelingapp.domain.repositories

import kotlinx.coroutines.flow.Flow
import org.example.travelingapp.domain.entities.Destination
import org.example.travelingapp.domain.entities.DestinationDraft

interface DestinationRepository {
    fun observeDestinations(): Flow<List<Destination>>
    suspend fun getLocalDestination(id: String): Destination?

    /** Null when the API does not have it or the device has newer changes. */
    suspend fun getRemoteDestination(id: String): Destination?
    suspend fun syncDestinations()
    suspend fun createDestination(draft: DestinationDraft)
    suspend fun updateDestination(id: String, draft: DestinationDraft)
    suspend fun deleteDestination(id: String)
}
