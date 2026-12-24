package org.example.travelingapp.data.repository

import com.google.gson.Gson
import io.mockk.MockKMatcherScope
import io.mockk.coEvery
import io.mockk.coVerify
import io.mockk.coVerifyOrder
import io.mockk.every
import io.mockk.mockk
import io.mockk.slot
import kotlinx.coroutines.flow.first
import kotlinx.coroutines.flow.flowOf
import kotlinx.coroutines.test.runTest
import okhttp3.ResponseBody.Companion.toResponseBody
import org.example.travelingapp.data.local.daos.DestinationDao
import org.example.travelingapp.data.local.entities.DestinationEntity
import org.example.travelingapp.data.remote.api.DestinationApi
import org.example.travelingapp.data.remote.dto.CreateDestinationRequest
import org.example.travelingapp.data.remote.dto.DestinationDto
import org.example.travelingapp.data.remote.dto.DestinationListResponse
import org.example.travelingapp.data.remote.dto.DestinationResponse
import org.example.travelingapp.data.remote.dto.UpdateDestinationRequest
import org.example.travelingapp.data.sync.SyncManager
import org.example.travelingapp.domain.repositories.SessionRepository
import org.example.travelingapp.support.DestinationMother
import org.junit.Assert.assertEquals
import org.junit.Assert.assertNull
import org.junit.Assert.assertTrue
import org.junit.Before
import org.junit.Test
import retrofit2.HttpException
import retrofit2.Response

class OfflineFirstDestinationRepositoryTest {

    private val api = mockk<DestinationApi>()
    private val destinationDao = mockk<DestinationDao>(relaxed = true)
    private val sessionRepository = mockk<SessionRepository>()
    private val syncManager = mockk<SyncManager>(relaxed = true)
    private val repository = OfflineFirstDestinationRepository(api, destinationDao, sessionRepository, syncManager)

    private val entity = DestinationEntity(
        "d-1", "Atlas", "Slow routes", "Morocco", "local:destination_alps", "mountain", "admin", 1L, 2L
    )
    private val dto = DestinationDto(
        "d-1", "Atlas", "Slow routes", "Morocco", "local:destination_alps", "mountain", "admin", 1L, 2L
    )

    @Before
    fun setUp() {
        coEvery { sessionRepository.fetchToken() } returns "jwt"
    }

    @Test
    fun `observeDestinations maps the stored destinations`() = runTest {
        every { destinationDao.getAll() } returns flowOf(listOf(entity))

        assertEquals(listOf(DestinationMother.destination()), repository.observeDestinations().first())
    }

    @Test
    fun `getLocalDestination returns null when it is not stored`() = runTest {
        coEvery { destinationDao.getById("d-1") } returns null

        assertNull(repository.getLocalDestination("d-1"))
    }

    @Test
    fun `getRemoteDestination does not return data older than the pending changes`() = runTest {
        coEvery { syncManager.pendingEntityIds("Destination") } returns listOf("d-1")

        assertNull(repository.getRemoteDestination("d-1"))
        coVerify(exactly = 0) { api.getDestinationById(any(), any()) }
    }

    @Test
    fun `getRemoteDestination authenticates with the bearer token`() = runTest {
        coEvery { api.getDestinationById("Bearer jwt", "d-1") } returns
            Response.success(DestinationResponse().apply { data = dto })

        assertEquals(DestinationMother.destination(), repository.getRemoteDestination("d-1"))
    }

    @Test
    fun `getRemoteDestination returns null on HTTP errors`() = runTest {
        coEvery { api.getDestinationById(any(), any()) } returns Response.error(404, "".toResponseBody())

        assertNull(repository.getRemoteDestination("d-1"))
    }

    @Test
    fun `syncDestinations replaces the remote destinations except the ones with pending changes`() = runTest {
        coEvery { syncManager.pendingEntityIds("Destination") } returns listOf("d-9")
        coEvery { api.getDestinations("Bearer jwt", any()) } returns
            Response.success(DestinationListResponse().apply { data = listOf(dto) })

        repository.syncDestinations()

        coVerify { destinationDao.replaceRemote(listOf(entity), listOf("d-9")) }
    }

    @Test
    fun `syncDestinations stores the destinations of every page at once`() = runTest {
        coEvery { syncManager.pendingEntityIds("Destination") } returns emptyList()
        coEvery { api.getDestinations(any(), page(1)) } returns pageResponse("d-1", "d-2", total = 3)
        coEvery { api.getDestinations(any(), page(2)) } returns pageResponse("d-3", total = 3)

        repository.syncDestinations()

        val expected = listOf("d-1", "d-2", "d-3").map { entity.copy(id = it) }
        coVerify(exactly = 1) { destinationDao.replaceRemote(expected, emptyList()) }
        coVerify(exactly = 2) { api.getDestinations(any(), any()) }
    }

    @Test
    fun `syncDestinations stops when a page is empty although the total is higher`() = runTest {
        coEvery { syncManager.pendingEntityIds("Destination") } returns emptyList()
        coEvery { api.getDestinations(any(), page(1)) } returns pageResponse("d-1", total = 5)
        coEvery { api.getDestinations(any(), page(2)) } returns pageResponse(total = 5)

        repository.syncDestinations()

        coVerify { destinationDao.replaceRemote(listOf(entity), emptyList()) }
    }

    @Test
    fun `syncDestinations keeps the stored destinations when a later page fails`() = runTest {
        coEvery { api.getDestinations(any(), page(1)) } returns pageResponse("d-1", total = 2)
        coEvery { api.getDestinations(any(), page(2)) } returns Response.error(500, "".toResponseBody())

        val result = runCatching { repository.syncDestinations() }

        assertTrue(result.exceptionOrNull() is HttpException)
        coVerify(exactly = 0) { destinationDao.replaceRemote(any(), any()) }
    }

    @Test
    fun `syncDestinations keeps the stored destinations on HTTP errors`() = runTest {
        coEvery { api.getDestinations(any(), any()) } returns Response.error(500, "".toResponseBody())

        val result = runCatching { repository.syncDestinations() }

        assertTrue(result.exceptionOrNull() is HttpException)
        coVerify(exactly = 0) { destinationDao.deleteRemoteExcept(any()) }
        coVerify(exactly = 0) { destinationDao.replaceRemote(any(), any()) }
    }

    @Test
    fun `createDestination stores it and queues it with the same id`() = runTest {
        val stored = slot<List<DestinationEntity>>()
        coEvery { destinationDao.insertAll(capture(stored)) } returns Unit
        repository.createDestination(DestinationMother.draft())

        val created = stored.captured.single()
        val request = CreateDestinationRequest(
            created.id, "Atlas", "Slow routes", "Morocco", "local:destination_alps", "mountain"
        )
        assertEquals("Atlas", created.name)
        coVerify { syncManager.enqueue("CREATE", "Destination", created.id, request) }
    }

    @Test
    fun `updateDestination keeps the creation data and queues the change`() = runTest {
        val stored = slot<List<DestinationEntity>>()
        coEvery { destinationDao.getById("d-1") } returns entity
        coEvery { destinationDao.insertAll(capture(stored)) } returns Unit
        val request = UpdateDestinationRequest(
            "d-1", "Rif", "Slow routes", "Morocco", "local:destination_alps", "mountain"
        )

        repository.updateDestination("d-1", DestinationMother.draft(name = "Rif"))

        val updated = stored.captured.single()
        assertEquals(entity.copy(name = "Rif", updatedAt = updated.updatedAt), updated)
        coVerify { syncManager.enqueue("UPDATE", "Destination", "d-1", request) }
    }

    @Test
    fun `updateDestination only queues the change when it is not stored`() = runTest {
        coEvery { destinationDao.getById("d-1") } returns null

        repository.updateDestination("d-1", DestinationMother.draft())

        coVerify(exactly = 0) { destinationDao.insertAll(any()) }
        coVerify { syncManager.enqueue("UPDATE", "Destination", "d-1", any()) }
    }

    @Test
    fun `deleteDestination removes it and queues the deletion`() = runTest {
        repository.deleteDestination("d-1")

        coVerifyOrder {
            destinationDao.deleteById("d-1")
            syncManager.enqueue("DELETE", "Destination", "d-1", null)
        }
    }

    /** Pages need a fixed order; otherwise the API could repeat or skip destinations between them. */
    private fun MockKMatcherScope.page(index: Int) =
        match<Map<String, String>> { it["pageIndex"] == "$index" && it["orderBy"] == "Id" }

    private fun pageResponse(vararg ids: String, total: Int): Response<DestinationListResponse> = Response.success(
        Gson().fromJson("""{"count":$total}""", DestinationListResponse::class.java)
            .apply { data = ids.map { dto.copy(id = it) } }
    )
}
