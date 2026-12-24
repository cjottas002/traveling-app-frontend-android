package org.example.travelingapp.data.sync

import android.content.Context
import androidx.work.Constraints
import androidx.work.ExistingWorkPolicy
import androidx.work.NetworkType
import androidx.work.OneTimeWorkRequestBuilder
import androidx.work.WorkManager
import com.google.gson.Gson
import dagger.hilt.android.qualifiers.ApplicationContext
import kotlinx.coroutines.flow.Flow
import org.example.travelingapp.data.local.daos.PendingOperationDao
import org.example.travelingapp.data.local.entities.PendingOperationEntity
import org.example.travelingapp.domain.repositories.PendingOperationRepository
import javax.inject.Inject
import javax.inject.Singleton

/**
 * Manages the offline operation queue and triggers WorkManager sync.
 *
 * Usage from any repository:
 *   syncManager.enqueue("CREATE", "Destination", id, request)
 *
 * WorkManager will process the queue when network is available.
 */
@Singleton
class SyncManager @Inject constructor(
    private val pendingOperationDao: PendingOperationDao,
    @param:ApplicationContext private val context: Context
) : PendingOperationRepository {
    private val gson = Gson()

    suspend fun enqueue(operationType: String, entityType: String, entityId: String, payload: Any? = null) {
        val json = if (payload != null) gson.toJson(payload) else "{}"

        pendingOperationDao.insert(
            PendingOperationEntity(
                operationType = operationType,
                entityType = entityType,
                entityId = entityId,
                payload = json
            )
        )

        triggerSync()
    }

    fun triggerSync() {
        val constraints = Constraints.Builder()
            .setRequiredNetworkType(NetworkType.CONNECTED)
            .build()

        val syncRequest = OneTimeWorkRequestBuilder<SyncWorker>()
            .setConstraints(constraints)
            .build()

        WorkManager.getInstance(context)
            .enqueueUniqueWork(
                SyncWorker.WORK_NAME,
                ExistingWorkPolicy.REPLACE,
                syncRequest
            )
    }

    /** Ids of the entities with changes the API has not received yet. */
    suspend fun pendingEntityIds(entityType: String): List<String> {
        return pendingOperationDao.getAll().filter { it.entityType == entityType }.map { it.entityId }.distinct()
    }

    override fun observePendingCount(): Flow<Int> {
        return pendingOperationDao.observeCount()
    }
}
