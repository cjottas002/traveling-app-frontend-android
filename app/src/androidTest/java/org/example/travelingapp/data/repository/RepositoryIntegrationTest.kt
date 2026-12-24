package org.example.travelingapp.data.repository

import androidx.room.Room
import androidx.test.ext.junit.runners.AndroidJUnit4
import androidx.test.platform.app.InstrumentationRegistry
import kotlinx.coroutines.flow.first
import kotlinx.coroutines.runBlocking
import org.example.travelingapp.data.local.AppDatabase
import org.example.travelingapp.data.local.entities.TransportEntity
import org.example.travelingapp.data.remote.api.AccountApi
import org.example.travelingapp.data.remote.dto.LoginDto
import org.example.travelingapp.data.remote.dto.LoginRequest
import org.example.travelingapp.data.remote.dto.LoginResponse
import org.example.travelingapp.data.remote.dto.RegisterRequest
import org.example.travelingapp.data.remote.dto.RegisterResponse
import org.example.travelingapp.domain.entities.LoginCredentials
import org.example.travelingapp.domain.entities.Session
import org.junit.After
import org.junit.Assert.assertEquals
import org.junit.Assert.assertNull
import org.junit.Assert.assertTrue
import org.junit.Before
import org.junit.Test
import org.junit.runner.RunWith
import retrofit2.Response

@RunWith(AndroidJUnit4::class)
class RepositoryIntegrationTest {

    private lateinit var database: AppDatabase
    private lateinit var transportRepository: RoomTransportRepository

    @Before
    fun setup() {
        val context = InstrumentationRegistry.getInstrumentation().targetContext
        database = Room.inMemoryDatabaseBuilder(context, AppDatabase::class.java).build()
        transportRepository = RoomTransportRepository(database.transportDao())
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
    fun authRepository_allowsOfflineLoginAfterTheFirstOnlineOne() = runBlocking {
        val credentials = LoginCredentials("john", "Pass1234")
        val repository = HttpAuthRepository(FakeAccountApi(), database.userDao())
        assertNull(repository.loginOffline(credentials))

        repository.login(credentials)

        assertEquals(Session(Session.OFFLINE_TOKEN, "john", "Customer"), repository.loginOffline(credentials))
    }

    private class FakeAccountApi : AccountApi {
        override suspend fun login(request: LoginRequest): Response<LoginResponse> =
            Response.success(LoginResponse(data = LoginDto("user-1", "jwt", "Customer")))

        override suspend fun register(request: RegisterRequest): Response<RegisterResponse> =
            Response.success(RegisterResponse())
    }
}
