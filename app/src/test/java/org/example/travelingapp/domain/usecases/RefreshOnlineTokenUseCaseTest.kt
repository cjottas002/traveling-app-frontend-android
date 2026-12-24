package org.example.travelingapp.domain.usecases

import io.mockk.coEvery
import io.mockk.coVerify
import io.mockk.mockk
import kotlinx.coroutines.test.runTest
import org.example.travelingapp.domain.entities.LoginCredentials
import org.example.travelingapp.domain.entities.Session
import org.example.travelingapp.domain.repositories.AuthRepository
import org.example.travelingapp.domain.repositories.SessionRepository
import org.junit.Assert.assertTrue
import org.junit.Test

class RefreshOnlineTokenUseCaseTest {

    private val authRepository = mockk<AuthRepository>()
    private val sessionRepository = mockk<SessionRepository>(relaxed = true)
    private val refreshOnlineToken = RefreshOnlineTokenUseCase(authRepository, sessionRepository)
    private val credentials = LoginCredentials("admin", "Admin123!")

    @Test
    fun `replaces only the token of the session`() = runTest {
        coEvery { authRepository.login(credentials) } returns Session("jwt", "admin", "Admin")

        refreshOnlineToken(credentials)

        coVerify { sessionRepository.saveToken("jwt") }
        coVerify(exactly = 0) { sessionRepository.saveSession(any()) }
    }

    @Test
    fun `keeps the token when the login fails`() = runTest {
        coEvery { authRepository.login(credentials) } throws RuntimeException("offline")

        val result = runCatching { refreshOnlineToken(credentials) }

        assertTrue(result.isFailure)
        coVerify(exactly = 0) { sessionRepository.saveToken(any()) }
    }
}
