package org.example.travelingapp.domain.usecases

import io.mockk.coEvery
import io.mockk.coVerify
import io.mockk.coVerifyOrder
import io.mockk.mockk
import kotlinx.coroutines.test.runTest
import org.example.travelingapp.domain.entities.Session
import org.example.travelingapp.domain.repositories.AuthRepository
import org.example.travelingapp.domain.repositories.DestinationRepository
import org.example.travelingapp.domain.repositories.SessionRepository
import org.junit.Assert.assertTrue
import org.junit.Test

class SyncDestinationsUseCaseTest {

    private val authRepository = mockk<AuthRepository>()
    private val sessionRepository = mockk<SessionRepository>(relaxed = true)
    private val destinationRepository = mockk<DestinationRepository>(relaxed = true)
    private val syncDestinations = SyncDestinationsUseCase(
        destinationRepository, sessionRepository, RefreshOnlineTokenUseCase(authRepository, sessionRepository)
    )

    @Test
    fun `syncs with the current token when the session is online`() = runTest {
        coEvery { sessionRepository.hasOnlineSession() } returns true

        syncDestinations()

        coVerify(exactly = 0) { authRepository.renewSession() }
        coVerify { destinationRepository.syncDestinations() }
    }

    @Test
    fun `gets a token before syncing when the session is offline`() = runTest {
        coEvery { sessionRepository.hasOnlineSession() } returns false
        coEvery { authRepository.renewSession() } returns Session("jwt", "customer1")
        coEvery { sessionRepository.fetchUsername() } returns "customer1"

        syncDestinations()

        coVerifyOrder {
            sessionRepository.saveToken("jwt")
            destinationRepository.syncDestinations()
        }
    }

    @Test
    fun `does not sync when the token cannot be obtained`() = runTest {
        coEvery { sessionRepository.hasOnlineSession() } returns false
        coEvery { authRepository.renewSession() } throws RuntimeException("offline")

        val result = runCatching { syncDestinations() }

        assertTrue(result.isFailure)
        coVerify(exactly = 0) { destinationRepository.syncDestinations() }
    }
}
