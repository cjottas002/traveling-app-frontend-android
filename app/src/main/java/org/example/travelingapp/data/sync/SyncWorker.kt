package org.example.travelingapp.data.sync

import android.content.Context
import android.util.Log
import androidx.hilt.work.HiltWorker
import androidx.work.CoroutineWorker
import androidx.work.WorkerParameters
import com.google.gson.Gson
import dagger.assisted.Assisted
import dagger.assisted.AssistedInject
import org.example.travelingapp.data.local.daos.PendingOperationDao
import org.example.travelingapp.data.remote.api.DestinationApi
import org.example.travelingapp.data.remote.dto.CreateDestinationRequest
import org.example.travelingapp.data.remote.dto.UpdateDestinationRequest
import org.example.travelingapp.domain.entities.Session
import org.example.travelingapp.domain.repositories.SessionRepository
import org.example.travelingapp.domain.usecases.RefreshOnlineTokenUseCase
import retrofit2.Response

/**
 * WorkManager worker that processes pending offline operations.
 * Runs when network is available. Processes the queue in FIFO order.
 *
 * If the session has no token of the API, gets one first with the credentials of the last login.
 * Each successful operation is removed from the queue.
 * If an operation fails, the worker retries later, unless the API will never accept it:
 * those are discarded so that they do not block the rest of the queue.
 */
@HiltWorker
class SyncWorker @AssistedInject constructor(
    @Assisted context: Context,
    @Assisted params: WorkerParameters,
    private val pendingOperationDao: PendingOperationDao,
    private val destinationApi: DestinationApi,
    private val sessionRepository: SessionRepository,
    private val refreshOnlineToken: RefreshOnlineTokenUseCase
) : CoroutineWorker(context, params) {

    private val gson = Gson()

    override suspend fun doWork(): Result {
        val bearer = ensureValidToken() ?: run {
            Log.w(TAG, "Could not obtain valid token, retrying later")
            return Result.retry()
        }

        val operations = pendingOperationDao.getAll()

        if (operations.isEmpty()) {
            Log.d(TAG, "No pending operations")
            return Result.success()
        }

        Log.d(TAG, "Processing ${operations.size} pending operations")

        for (op in operations) {
            val success = when (op.entityType) {
                "Destination" -> processDestinationOperation(op.operationType, op.entityId, op.payload, bearer)
                else -> {
                    Log.w(TAG, "Unknown entity type: ${op.entityType}")
                    true
                }
            }

            if (success) {
                pendingOperationDao.deleteById(op.id)
                Log.d(TAG, "Processed: ${op.operationType} ${op.entityType} ${op.entityId}")
            } else {
                Log.w(TAG, "Failed: ${op.operationType} ${op.entityType} ${op.entityId}, retrying later")
                return Result.retry()
            }
        }

        Log.d(TAG, "Queue processed")
        return Result.success()
    }

    private suspend fun ensureValidToken(): String? {
        if (!sessionRepository.hasOnlineSession()) {
            runCatching { refreshOnlineToken() }.onFailure { Log.w(TAG, "Token refresh failed: ${it.message}") }
        }
        return sessionRepository.fetchToken()?.takeIf { it != Session.OFFLINE_TOKEN }?.let { "Bearer $it" }
    }

    private suspend fun processDestinationOperation(
        operationType: String,
        entityId: String,
        payload: String,
        token: String
    ): Boolean {
        return try {
            when (operationType) {
                "CREATE" -> {
                    val request = gson.fromJson(payload, CreateDestinationRequest::class.java).copy(id = entityId)
                    destinationApi.createDestination(token, request).isSettled()
                }
                "UPDATE" -> {
                    val request = gson.fromJson(payload, UpdateDestinationRequest::class.java)
                    destinationApi.updateDestination(token, request).isSettled()
                }
                "DELETE" -> {
                    destinationApi.deleteDestination(token, entityId).isSettled()
                }
                else -> true
            }
        } catch (e: Exception) {
            Log.e(TAG, "Error processing operation: ${e.message}")
            false
        }
    }

    /** Whether the operation can leave the queue: it was accepted, or sending it again would not help. */
    private fun Response<*>.isSettled(): Boolean {
        if (isSuccessful) return true
        val isPermanentRejection = code() in 400..499 && code() !in RETRYABLE_CODES
        if (isPermanentRejection) Log.w(TAG, "Discarded: the API answered ${code()}")
        return isPermanentRejection
    }

    companion object {
        const val TAG = "SyncWorker"

        /** Session (401, 403) and transient (408, 429) errors that can succeed later. */
        private val RETRYABLE_CODES = setOf(401, 403, 408, 429)
        const val WORK_NAME = "sync_pending_operations"
    }
}
