package org.example.travelingapp.domain.usecases

import io.mockk.coEvery
import io.mockk.coVerify
import io.mockk.coVerifyOrder
import io.mockk.mockk
import kotlinx.coroutines.test.runTest
import org.example.travelingapp.domain.entities.LoginCredentials
import org.example.travelingapp.domain.entities.Session
import org.example.travelingapp.domain.exceptions.RejectedOperationException
import org.example.travelingapp.domain.repositories.AuthRepository
import org.example.travelingapp.domain.repositories.SessionRepository
import org.example.travelingapp.domain.repositories.UserRepository
import org.junit.Assert.assertEquals
import org.junit.Assert.assertTrue
import org.junit.Test

class LoginUseCaseTest {

    private val authRepository = mockk<AuthRepository>()
    private val sessionRepository = mockk<SessionRepository>(relaxed = true)
    private val userRepository = mockk<UserRepository>(relaxed = true)
    private val login = LoginUseCase(authRepository, sessionRepository, userRepository)
    private val credentials = LoginCredentials("admin", "Admin123!")

    @Test
    fun `uses the cached credentials without calling the API`() = runTest {
        val offline = Session(Session.OFFLINE_TOKEN, "admin", "Admin")
        coEvery { authRepository.loginOffline(credentials) } returns offline

        val session = login(credentials)

        assertEquals(offline, session)
        coVerify { sessionRepository.saveSession(offline) }
        coVerify(exactly = 0) { authRepository.login(any()) }
    }

    @Test
    fun `goes to the API when there are no valid cached credentials`() = runTest {
        val online = Session("jwt", "admin", "Admin")
        coEvery { authRepository.loginOffline(credentials) } returns null
        coEvery { authRepository.login(credentials) } returns online

        val session = login(credentials)

        assertEquals(online, session)
        coVerifyOrder {
            sessionRepository.saveSession(online)
            userRepository.syncUsers()
        }
    }

    @Test
    fun `does not store a session when the API rejects the credentials`() = runTest {
        coEvery { authRepository.loginOffline(credentials) } returns null
        coEvery { authRepository.login(credentials) } throws RejectedOperationException("Wrong")

        val result = runCatching { login(credentials) }

        assertTrue(result.exceptionOrNull() is RejectedOperationException)
        coVerify(exactly = 0) { sessionRepository.saveToken(any()) }
        coVerify(exactly = 0) { sessionRepository.saveSession(any()) }
    }
}
