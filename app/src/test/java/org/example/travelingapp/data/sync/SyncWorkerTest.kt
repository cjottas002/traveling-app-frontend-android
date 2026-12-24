package org.example.travelingapp.data.sync

import androidx.work.ListenableWorker.Result
import io.mockk.coEvery
import io.mockk.coVerify
import io.mockk.mockk
import kotlinx.coroutines.test.runTest
import okhttp3.ResponseBody.Companion.toResponseBody
import org.example.travelingapp.data.local.daos.PendingOperationDao
import org.example.travelingapp.data.local.entities.PendingOperationEntity
import org.example.travelingapp.data.remote.api.AccountApi
import org.example.travelingapp.data.remote.api.DestinationApi
import org.example.travelingapp.data.remote.dto.CreateDestinationRequest
import org.example.travelingapp.data.remote.dto.DestinationResponse
import org.example.travelingapp.data.remote.dto.UpdateDestinationRequest
import org.example.travelingapp.domain.repositories.SessionRepository
import org.junit.Assert.assertEquals
import org.junit.Before
import org.junit.Test
import retrofit2.Response

class SyncWorkerTest {

    private val pendingOperationDao = mockk<PendingOperationDao>(relaxed = true)
    private val destinationApi = mockk<DestinationApi>()
    private val accountApi = mockk<AccountApi>()
    private val sessionRepository = mockk<SessionRepository>()
    private val worker = SyncWorker(
        mockk(relaxed = true), mockk(relaxed = true), pendingOperationDao, destinationApi, accountApi, sessionRepository
    )

    @Before
    fun setUp() {
        coEvery { sessionRepository.fetchToken() } returns "jwt"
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
                "Bearer jwt", CreateDestinationRequest("Atlas", "", "Morocco", "", "mountain")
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
    fun `waits for the online token while the session is offline`() = runTest {
        coEvery { sessionRepository.fetchToken() } returns "offline-session"
        coEvery { sessionRepository.fetchUsername() } returns "admin"
        coEvery { accountApi.login(any()) } throws RuntimeException("401")

        assertEquals(Result.retry(), worker.doWork())
        coVerify(exactly = 0) { pendingOperationDao.getAll() }
    }

    private fun operation(id: Long, type: String, payload: String = "{}", entityType: String = "Destination") =
        PendingOperationEntity(id, type, entityType, "d-1", payload, createdAt = id)
}
