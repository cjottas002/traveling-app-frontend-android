package org.example.travelingapp.data.repository

import kotlinx.coroutines.flow.Flow
import kotlinx.coroutines.flow.map
import org.example.travelingapp.data.local.daos.DestinationDao
import org.example.travelingapp.data.mapper.toCreateRequest
import org.example.travelingapp.data.mapper.toDomain
import org.example.travelingapp.data.mapper.toEntities
import org.example.travelingapp.data.mapper.toEntity
import org.example.travelingapp.data.mapper.toUpdateRequest
import org.example.travelingapp.data.remote.api.DestinationApi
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
        val response = api.getDestinationById(bearerToken(), id).body() ?: return null
        return response.data?.takeIf { response.success }?.toDomain()
    }

    override suspend fun syncDestinations() {
        val response = api.getDestinations(bearerToken(), DestinationRequest().toQueryMap())
        val body = response.body() ?: throw HttpException(response)
        if (!body.success) return

        destinationDao.replaceRemote(body.toEntities(), syncManager.pendingEntityIds(ENTITY_TYPE))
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

    private suspend fun bearerToken(): String = "Bearer ${sessionRepository.fetchToken().orEmpty()}"

    private companion object {
        const val ENTITY_TYPE = "Destination"
    }
}
