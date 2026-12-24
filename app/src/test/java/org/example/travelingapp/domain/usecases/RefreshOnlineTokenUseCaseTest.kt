package org.example.travelingapp.domain.usecases

import io.mockk.coEvery
import io.mockk.coVerify
import io.mockk.mockk
import kotlinx.coroutines.test.runTest
import org.example.travelingapp.domain.entities.Session
import org.example.travelingapp.domain.exceptions.OfflineSessionException
import org.example.travelingapp.domain.repositories.AuthRepository
import org.example.travelingapp.domain.repositories.SessionRepository
import org.junit.Assert.assertTrue
import org.junit.Before
import org.junit.Test

class RefreshOnlineTokenUseCaseTest {

    private val authRepository = mockk<AuthRepository>()
    private val sessionRepository = mockk<SessionRepository>(relaxed = true)
    private val refreshOnlineToken = RefreshOnlineTokenUseCase(authRepository, sessionRepository)

    @Before
    fun setUp() {
        coEvery { sessionRepository.fetchUsername() } returns "customer1"
    }

    @Test
    fun `replaces only the token of the session`() = runTest {
        coEvery { authRepository.renewSession() } returns Session("jwt", "customer1", "Customer")

        refreshOnlineToken()

        coVerify { sessionRepository.saveToken("jwt") }
        coVerify(exactly = 0) { sessionRepository.saveSession(any()) }
    }

    @Test
    fun `never stores the token of another user`() = runTest {
        coEvery { authRepository.renewSession() } returns Session("jwt", "admin", "Admin")

        refreshOnlineToken()

        coVerify(exactly = 0) { sessionRepository.saveToken(any()) }
    }

    @Test
    fun `keeps the token when there are no credentials to repeat the login`() = runTest {
        coEvery { authRepository.renewSession() } returns null

        val result = runCatching { refreshOnlineToken() }

        assertTrue(result.exceptionOrNull() is OfflineSessionException)
        coVerify(exactly = 0) { sessionRepository.saveToken(any()) }
    }
}
