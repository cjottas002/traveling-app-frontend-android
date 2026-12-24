package org.example.travelingapp.data.sync

import androidx.work.ListenableWorker.Result
import io.mockk.coEvery
import io.mockk.coVerify
import io.mockk.mockk
import kotlinx.coroutines.test.runTest
import okhttp3.ResponseBody.Companion.toResponseBody
import org.example.travelingapp.data.local.daos.PendingOperationDao
import org.example.travelingapp.data.local.entities.PendingOperationEntity
import org.example.travelingapp.data.remote.api.DestinationApi
import org.example.travelingapp.data.remote.dto.CreateDestinationRequest
import org.example.travelingapp.data.remote.dto.DestinationResponse
import org.example.travelingapp.data.remote.dto.UpdateDestinationRequest
import org.example.travelingapp.domain.exceptions.OfflineSessionException
import org.example.travelingapp.domain.repositories.SessionRepository
import org.example.travelingapp.domain.usecases.RefreshOnlineTokenUseCase
import org.junit.Assert.assertEquals
import org.junit.Before
import org.junit.Test
import retrofit2.Response

class SyncWorkerTest {

    private val pendingOperationDao = mockk<PendingOperationDao>(relaxed = true)
    private val destinationApi = mockk<DestinationApi>()
    private val refreshOnlineToken = mockk<RefreshOnlineTokenUseCase>(relaxed = true)
    private val sessionRepository = mockk<SessionRepository>()
    private val worker = SyncWorker(
        mockk(relaxed = true), mockk(relaxed = true), pendingOperationDao, destinationApi, sessionRepository, refreshOnlineToken
    )

    @Before
    fun setUp() {
        coEvery { sessionRepository.fetchToken() } returns "jwt"
        coEvery { sessionRepository.hasOnlineSession() } returns true
    }

    @Test
    fun `sends the queued operations and removes them`() = runTest {
        val fields = """"name":"Atlas","description":"","country":"Morocco","imageUrl":"","category":"mountain""""
        coEvery { pendingOperationDao.getAll() } returns listOf(
            operation(1, "CREATE", "{$fields}"),
            operation(2, "UPDATE", """{"id":"d-1",$fields}"""),
            operation(3, "DELETE"),
        )
        coEvery {
            destinationApi.createDestination(
                "Bearer jwt", CreateDestinationRequest("d-1", "Atlas", "", "Morocco", "", "mountain")
            )
        } returns Response.success(DestinationResponse())
        coEvery {
            destinationApi.updateDestination(
                "Bearer jwt", UpdateDestinationRequest("d-1", "Atlas", "", "Morocco", "", "mountain")
            )
        } returns Response.success(DestinationResponse())
        coEvery { destinationApi.deleteDestination("Bearer jwt", "d-1") } returns Response.success(DestinationResponse())

        val result = worker.doWork()

        assertEquals(Result.success(), result)
        listOf(1L, 2L, 3L).forEach { id -> coVerify { pendingOperationDao.deleteById(id) } }
    }

    @Test
    fun `succeeds when the queue is empty`() = runTest {
        coEvery { pendingOperationDao.getAll() } returns emptyList()

        assertEquals(Result.success(), worker.doWork())
    }

    @Test
    fun `retries and keeps the operation when the API rejects it`() = runTest {
        coEvery { pendingOperationDao.getAll() } returns listOf(operation(1, "DELETE"), operation(2, "DELETE"))
        coEvery { destinationApi.deleteDestination(any(), any()) } returns Response.error(500, "".toResponseBody())

        val result = worker.doWork()

        assertEquals(Result.retry(), result)
        coVerify(exactly = 0) { pendingOperationDao.deleteById(any()) }
        coVerify(exactly = 1) { destinationApi.deleteDestination(any(), any()) }
    }

    @Test
    fun `discards operations the API will never accept and goes on with the queue`() = runTest {
        coEvery { pendingOperationDao.getAll() } returns listOf(
            operation(1, "DELETE"),
            operation(2, "UPDATE", """{"id":"d-1","name":"","description":"","country":"","imageUrl":"","category":""}"""),
            operation(3, "DELETE", entityId = "d-3"),
        )
        coEvery { destinationApi.deleteDestination(any(), "d-1") } returns Response.error(404, "".toResponseBody())
        coEvery { destinationApi.updateDestination(any(), any()) } returns Response.error(400, "".toResponseBody())
        coEvery { destinationApi.deleteDestination(any(), "d-3") } returns Response.success(DestinationResponse())

        val result = worker.doWork()

        assertEquals(Result.success(), result)
        listOf(1L, 2L, 3L).forEach { id -> coVerify { pendingOperationDao.deleteById(id) } }
    }

    @Test
    fun `keeps operations rejected because of the session`() = runTest {
        coEvery { pendingOperationDao.getAll() } returns listOf(operation(1, "DELETE"))

        listOf(401, 403, 408, 429).forEach { code ->
            coEvery { destinationApi.deleteDestination(any(), any()) } returns Response.error(code, "".toResponseBody())
            assertEquals(Result.retry(), worker.doWork())
        }

        coVerify(exactly = 0) { pendingOperationDao.deleteById(any()) }
    }

    @Test
    fun `retries when the connection fails`() = runTest {
        coEvery { pendingOperationDao.getAll() } returns listOf(operation(1, "DELETE"))
        coEvery { destinationApi.deleteDestination(any(), any()) } throws RuntimeException("timeout")

        assertEquals(Result.retry(), worker.doWork())
    }

    @Test
    fun `discards operations of unknown entities`() = runTest {
        coEvery { pendingOperationDao.getAll() } returns listOf(operation(1, "CREATE", entityType = "Other"))

        assertEquals(Result.success(), worker.doWork())
        coVerify { pendingOperationDao.deleteById(1) }
    }

    @Test
    fun `gets a token before sending when the session is offline`() = runTest {
        coEvery { sessionRepository.hasOnlineSession() } returns false
        coEvery { sessionRepository.fetchToken() } returns "offline-session"
        coEvery { refreshOnlineToken() } coAnswers { coEvery { sessionRepository.fetchToken() } returns "new" }
        coEvery { pendingOperationDao.getAll() } returns listOf(operation(1, "DELETE"))
        coEvery { destinationApi.deleteDestination("Bearer new", "d-1") } returns Response.success(DestinationResponse())

        assertEquals(Result.success(), worker.doWork())
    }

    @Test
    fun `keeps the queue when the token cannot be obtained`() = runTest {
        coEvery { sessionRepository.hasOnlineSession() } returns false
        coEvery { sessionRepository.fetchToken() } returns "offline-session"
        coEvery { refreshOnlineToken() } throws OfflineSessionException()

        assertEquals(Result.retry(), worker.doWork())
        coVerify(exactly = 0) { pendingOperationDao.getAll() }
    }

    private fun operation(id: Long, type: String, payload: String = "{}",
        entityType: String = "Destination", entityId: String = "d-1") =
        PendingOperationEntity(id, type, entityType, entityId, payload, createdAt = id)
}
