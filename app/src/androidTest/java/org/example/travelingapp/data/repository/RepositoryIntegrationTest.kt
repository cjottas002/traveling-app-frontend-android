package org.example.travelingapp.data.repository

import androidx.room.Room
import androidx.test.ext.junit.runners.AndroidJUnit4
import androidx.test.platform.app.InstrumentationRegistry
import kotlinx.coroutines.flow.Flow
import kotlinx.coroutines.flow.first
import kotlinx.coroutines.flow.flowOf
import kotlinx.coroutines.runBlocking
import org.example.travelingapp.data.remote.dto.UserListResponse
import org.example.travelingapp.data.remote.dto.UserDto
import org.example.travelingapp.data.local.AppDatabase
import org.example.travelingapp.data.local.entities.TransportEntity
import org.example.travelingapp.data.remote.api.UserApi
import org.example.travelingapp.domain.entities.Session
import org.example.travelingapp.domain.repositories.SessionRepository
import org.junit.After
import org.junit.Assert.assertEquals
import org.junit.Assert.assertTrue
import org.junit.Before
import org.junit.Test
import org.junit.runner.RunWith
import retrofit2.Response

@RunWith(AndroidJUnit4::class)
class RepositoryIntegrationTest {

    private lateinit var database: AppDatabase
    private lateinit var transportRepository: RoomTransportRepository
    private lateinit var userRepository: HttpUserRepository
    private lateinit var fakeUserApi: FakeUserApi

    @Before
    fun setup() {
        val context = InstrumentationRegistry.getInstrumentation().targetContext
        database = Room.inMemoryDatabaseBuilder(context, AppDatabase::class.java).build()
        fakeUserApi = FakeUserApi()
        transportRepository = RoomTransportRepository(database.transportDao())
        userRepository = HttpUserRepository(fakeUserApi, database.userDao(), FakeSessionRepository())
    }

    @After
    fun tearDown() {
        database.close()
    }

    @Test
    fun transportRepository_readsItemsStoredInDao() = runBlocking {
        database.transportDao().insertAll(
            listOf(
                TransportEntity(name = "Bus", imageRes = 1, price = "\$10/day"),
                TransportEntity(name = "Car", imageRes = 2, price = "\$50/day")
            )
        )

        val result = transportRepository.observeTransports().first()

        assertEquals(2, result.size)
        assertTrue(result.any { it.name == "Bus" })
        assertTrue(result.any { it.name == "Car" })
    }

    @Test
    fun userRepository_syncsAndPersistsUsers() = runBlocking {
        userRepository.syncUsers()

        val stored = database.userDao().getAllUsers().first()

        assertEquals("Bearer token-1", fakeUserApi.receivedToken)
        assertEquals("1", fakeUserApi.receivedQuery["pageIndex"])
        assertEquals("10", fakeUserApi.receivedQuery["pageSize"])
        assertEquals("user-1", stored.single().id)
        assertEquals("John", stored.single().username)
    }

    private class FakeSessionRepository : SessionRepository {
        override val username: Flow<String?> = flowOf("john")
        override val role: Flow<String?> = flowOf(null)
        override suspend fun fetchToken(): String = "token-1"
        override suspend fun fetchUsername(): String = "john"
        override suspend fun hasOnlineSession(): Boolean = true
        override suspend fun saveToken(token: String) = Unit
        override suspend fun saveSession(session: Session) = Unit
        override suspend fun clearSession() = Unit
    }

    private class FakeUserApi : UserApi {
        var receivedToken: String? = null
        var receivedQuery: Map<String, String> = emptyMap()

        override suspend fun getAllUsers(
            token: String,
            query: Map<String, String>
        ): Response<UserListResponse> {
            receivedToken = token
            receivedQuery = query
            return Response.success(
                UserListResponse().apply {
                    data = listOf(
                        UserDto(
                            id = "user-1",
                            username = "John",
                            email = "john@mail.com",
                            updatedAt = 12L
                        )
                    )
                }
            )
        }
    }
}
