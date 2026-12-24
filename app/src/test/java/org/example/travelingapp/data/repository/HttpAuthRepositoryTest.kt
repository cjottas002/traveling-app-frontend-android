package org.example.travelingapp.data.repository

import io.mockk.coEvery
import io.mockk.mockk
import io.mockk.slot
import kotlinx.coroutines.test.runTest
import okhttp3.ResponseBody.Companion.toResponseBody
import org.example.travelingapp.data.local.PasswordHasher
import org.example.travelingapp.data.local.daos.UserDao
import org.example.travelingapp.data.local.entities.UserEntity
import org.example.travelingapp.data.remote.api.AccountApi
import org.example.travelingapp.data.remote.dto.LoginDto
import org.example.travelingapp.data.remote.dto.LoginRequest
import org.example.travelingapp.data.remote.dto.LoginResponse
import org.example.travelingapp.data.remote.dto.RegisterDto
import org.example.travelingapp.data.remote.dto.RegisterResponse
import org.example.travelingapp.data.remote.dto.ValidationError
import org.example.travelingapp.domain.entities.LoginCredentials
import org.example.travelingapp.domain.entities.Session
import org.example.travelingapp.domain.exceptions.RejectedOperationException
import org.junit.Assert.assertEquals
import org.junit.Assert.assertNull
import org.junit.Assert.assertTrue
import org.junit.Test
import retrofit2.HttpException
import retrofit2.Response

class HttpAuthRepositoryTest {

    private val api = mockk<AccountApi>()
    private val userDao = mockk<UserDao>(relaxed = true)
    private val repository = HttpAuthRepository(api, userDao)
    private val credentials = LoginCredentials("admin", "Admin123!")

    @Test
    fun `login returns the session and caches the password hash and the role`() = runTest {
        val updated = slot<UserEntity>()
        coEvery { api.login(LoginRequest("admin", "Admin123!")) } returns
            Response.success(LoginResponse(data = LoginDto("1", "jwt", "Admin")))
        coEvery { userDao.getUserByUsername("admin") } returns user()
        coEvery { userDao.insert(capture(updated)) } returns Unit

        val session = repository.login(credentials)

        assertEquals(Session(token = "jwt", username = "admin", role = "Admin"), session)
        assertTrue(PasswordHasher.verify("Admin123!", updated.captured.passwordHash!!))
        assertEquals("Admin", updated.captured.role)
    }

    @Test
    fun `the first login on the device already allows the offline one`() = runTest {
        val stored = slot<UserEntity>()
        coEvery { api.login(any()) } returns Response.success(LoginResponse(data = LoginDto("9", "jwt", "Customer")))
        coEvery { userDao.getUserByUsername("admin") } returns null
        coEvery { userDao.insert(capture(stored)) } returns Unit
        repository.login(credentials)
        coEvery { userDao.getUserByUsername("admin") } returns stored.captured

        val session = repository.loginOffline(credentials)

        assertEquals("9", stored.captured.id)
        assertEquals(Session(token = "offline-session", username = "admin", role = "Customer"), session)
    }

    @Test
    fun `renewSession repeats the last login`() = runTest {
        coEvery { userDao.getUserByUsername("admin") } returns user(passwordHash = PasswordHasher.hash("Admin123!"))
        coEvery { api.login(LoginRequest("admin", "Admin123!")) } returns
            Response.success(LoginResponse(data = LoginDto("1", "jwt", "Admin")))
        repository.loginOffline(credentials)

        assertEquals("jwt", repository.renewSession()?.token)
    }

    @Test
    fun `renewSession has nothing to repeat after logging out`() = runTest {
        coEvery { userDao.getUserByUsername("admin") } returns user(passwordHash = PasswordHasher.hash("Admin123!"))
        repository.loginOffline(credentials)

        repository.forgetLastLogin()

        assertNull(repository.renewSession())
    }

    @Test
    fun `renewSession has nothing to repeat after a rejected login`() = runTest {
        coEvery { api.login(any()) } returns Response.error(401, errorBody("Wrong"))
        runCatching { repository.login(credentials) }

        assertNull(repository.renewSession())
    }

    @Test
    fun `login rejects with the messages sent by the API`() = runTest {
        val errors = listOf(ValidationError(listOf("username"), "Unknown"), ValidationError(listOf("password"), "Wrong"))
        coEvery { api.login(any()) } returns Response.success(LoginResponse(errors = errors))

        val error = runCatching { repository.login(credentials) }.exceptionOrNull()

        assertTrue(error is RejectedOperationException)
        assertEquals("Unknown\nWrong", error?.message)
    }

    @Test
    fun `login shows the reason sent with the HTTP error`() = runTest {
        coEvery { api.login(any()) } returns Response.error(401, errorBody("Usuario/Contraseña invalida"))

        val error = runCatching { repository.login(credentials) }.exceptionOrNull()

        assertTrue(error is RejectedOperationException)
        assertEquals("Usuario/Contraseña invalida", error?.message)
    }

    @Test
    fun `register shows the reason sent with the HTTP error`() = runTest {
        coEvery { api.register(any()) } returns Response.error(400, errorBody("El Usuario ya está registrado"))

        val error = runCatching { repository.register(credentials) }.exceptionOrNull()

        assertEquals("El Usuario ya está registrado", error?.message)
    }

    @Test
    fun `register fails when the HTTP error has another format`() = runTest {
        val problemDetails = """{"title":"Bad request","errors":{"username":["Required"]}}"""
        coEvery { api.register(any()) } returns Response.error(400, problemDetails.toResponseBody())

        val error = runCatching { repository.register(credentials) }.exceptionOrNull()

        assertTrue(error is HttpException)
    }

    @Test
    fun `login fails when the API answers with an HTTP error`() = runTest {
        coEvery { api.login(any()) } returns Response.error(401, "".toResponseBody())

        val error = runCatching { repository.login(credentials) }.exceptionOrNull()

        assertTrue(error is HttpException)
    }

    @Test
    fun `loginOffline returns an offline session when the cached password matches`() = runTest {
        coEvery { userDao.getUserByUsername("admin") } returns
            user(passwordHash = PasswordHasher.hash("Admin123!"), role = "Admin")

        val session = repository.loginOffline(credentials)

        assertEquals(Session(token = "offline-session", username = "admin", role = "Admin"), session)
    }

    @Test
    fun `loginOffline returns null when the user is not cached`() = runTest {
        coEvery { userDao.getUserByUsername("admin") } returns null

        assertNull(repository.loginOffline(credentials))
    }

    @Test
    fun `loginOffline returns null when the user has no cached password`() = runTest {
        coEvery { userDao.getUserByUsername("admin") } returns user()

        assertNull(repository.loginOffline(credentials))
    }

    @Test
    fun `loginOffline returns null when the password does not match`() = runTest {
        coEvery { userDao.getUserByUsername("admin") } returns user(passwordHash = PasswordHasher.hash("Other"))

        assertNull(repository.loginOffline(credentials))
    }

    @Test
    fun `register finishes when the API confirms it`() = runTest {
        coEvery { api.register(any()) } returns Response.success(RegisterResponse(data = RegisterDto(true)))

        val result = runCatching { repository.register(credentials) }

        assertTrue(result.isSuccess)
    }

    @Test
    fun `register rejects when the API does not confirm it`() = runTest {
        coEvery { api.register(any()) } returns Response.success(RegisterResponse(data = RegisterDto(false)))

        val error = runCatching { repository.register(credentials) }.exceptionOrNull()

        assertTrue(error is RejectedOperationException)
    }

    private fun errorBody(message: String) =
        """{"data":null,"count":0,"errors":[{"memberNames":["x"],"errorMessage":"$message"}],"success":false}"""
            .toResponseBody()

    private fun user(passwordHash: String? = null, role: String? = null) =
        UserEntity("1", "admin", "admin@test.com", 0, passwordHash, role)
}
