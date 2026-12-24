package org.example.travelingapp.data.repository

import kotlinx.coroutines.flow.Flow
import kotlinx.coroutines.flow.map
import org.example.travelingapp.data.local.daos.DestinationDao
import org.example.travelingapp.data.local.entities.DestinationEntity
import org.example.travelingapp.data.mapper.toCreateRequest
import org.example.travelingapp.data.mapper.toDomain
import org.example.travelingapp.data.mapper.toEntities
import org.example.travelingapp.data.mapper.toEntity
import org.example.travelingapp.data.mapper.toUpdateRequest
import org.example.travelingapp.data.remote.api.DestinationApi
import org.example.travelingapp.data.remote.dto.DestinationListResponse
import org.example.travelingapp.data.remote.dto.DestinationRequest
import org.example.travelingapp.data.remote.dto.toQueryMap
import org.example.travelingapp.data.sync.SyncManager
import org.example.travelingapp.domain.entities.Destination
import org.example.travelingapp.domain.entities.DestinationDraft
import org.example.travelingapp.domain.repositories.DestinationRepository
import org.example.travelingapp.domain.repositories.SessionRepository
import retrofit2.HttpException
import java.util.UUID
import javax.inject.Inject

/** Writes to the local database first and queues every change for the API. */
class OfflineFirstDestinationRepository @Inject constructor(
    private val api: DestinationApi,
    private val destinationDao: DestinationDao,
    private val sessionRepository: SessionRepository,
    private val syncManager: SyncManager,
) : DestinationRepository {

    override fun observeDestinations(): Flow<List<Destination>> =
        destinationDao.getAll().map { entities -> entities.map { it.toDomain() } }

    override suspend fun getLocalDestination(id: String): Destination? =
        destinationDao.getById(id)?.toDomain()

    override suspend fun getRemoteDestination(id: String): Destination? {
        val hasPendingChanges = id in syncManager.pendingEntityIds(ENTITY_TYPE)
        if (hasPendingChanges) return null

        val response = api.getDestinationById(bearerToken(), id).body() ?: return null
        return response.data?.takeIf { response.success }?.toDomain()
    }

    override suspend fun syncDestinations() {
        val destinations = fetchAllDestinations() ?: return
        destinationDao.replaceRemote(destinations, syncManager.pendingEntityIds(ENTITY_TYPE))
    }

    override suspend fun createDestination(draft: DestinationDraft) {
        val id = UUID.randomUUID().toString()
        destinationDao.insertAll(listOf(draft.toEntity(id, System.currentTimeMillis())))
        syncManager.enqueue("CREATE", ENTITY_TYPE, id, draft.toCreateRequest(id))
    }

    override suspend fun updateDestination(id: String, draft: DestinationDraft) {
        destinationDao.getById(id)?.let { existing ->
            val updated = draft.toEntity(id, System.currentTimeMillis())
                .copy(createdBy = existing.createdBy, createdAt = existing.createdAt)
            destinationDao.insertAll(listOf(updated))
        }
        syncManager.enqueue("UPDATE", ENTITY_TYPE, id, draft.toUpdateRequest(id))
    }

    override suspend fun deleteDestination(id: String) {
        destinationDao.deleteById(id)
        syncManager.enqueue("DELETE", ENTITY_TYPE, id)
    }

    /** Null when the API rejects the request. A failed page fails the whole sync, so nothing is stored halfway. */
    private suspend fun fetchAllDestinations(): List<DestinationEntity>? {
        val destinations = mutableListOf<DestinationEntity>()
        var pageIndex = 1
        do {
            val page = fetchPage(pageIndex++)
            if (!page.success) return null
            destinations += page.toEntities()
        } while (page.data.isNotEmpty() && destinations.size < page.count)
        return destinations
    }

    private suspend fun fetchPage(pageIndex: Int): DestinationListResponse {
        val request = DestinationRequest().apply {
            this.pageIndex = pageIndex
            pageSize = SYNC_PAGE_SIZE
            orderBy = "Id"
        }
        val response = api.getDestinations(bearerToken(), request.toQueryMap())
        return response.body() ?: throw HttpException(response)
    }

    private suspend fun bearerToken(): String = "Bearer ${sessionRepository.fetchToken().orEmpty()}"

    private companion object {
        const val ENTITY_TYPE = "Destination"
        const val SYNC_PAGE_SIZE = 50
    }
}
