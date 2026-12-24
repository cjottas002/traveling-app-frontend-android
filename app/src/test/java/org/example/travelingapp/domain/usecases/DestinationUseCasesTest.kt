package org.example.travelingapp.domain.usecases

import io.mockk.coEvery
import io.mockk.coVerify
import io.mockk.mockk
import kotlinx.coroutines.test.runTest
import org.example.travelingapp.domain.exceptions.OfflineSessionException
import org.example.travelingapp.domain.repositories.DestinationRepository
import org.example.travelingapp.domain.repositories.SessionRepository
import org.example.travelingapp.support.DestinationMother
import org.junit.Assert.assertEquals
import org.junit.Assert.assertNull
import org.junit.Assert.assertTrue
import org.junit.Test

class DestinationUseCasesTest {

    private val destinationRepository = mockk<DestinationRepository>(relaxed = true)
    private val sessionRepository = mockk<SessionRepository>()
    private val draft = DestinationMother.draft()

    private val create = CreateDestinationUseCase(destinationRepository, sessionRepository)
    private val update = UpdateDestinationUseCase(destinationRepository, sessionRepository)
    private val delete = DeleteDestinationUseCase(destinationRepository, sessionRepository)
    private val getRemote = GetRemoteDestinationUseCase(destinationRepository, sessionRepository)

    @Test
    fun `changes reach the repository with an online session`() = runTest {
        coEvery { sessionRepository.hasOnlineSession() } returns true

        create(draft)
        update("d-1", draft)
        delete("d-1")

        coVerify { destinationRepository.createDestination(draft) }
        coVerify { destinationRepository.updateDestination("d-1", draft) }
        coVerify { destinationRepository.deleteDestination("d-1") }
    }

    @Test
    fun `changes are refused without an online session`() = runTest {
        coEvery { sessionRepository.hasOnlineSession() } returns false

        val results = listOf(
            runCatching { create(draft) },
            runCatching { update("d-1", draft) },
            runCatching { delete("d-1") },
        )

        assertTrue(results.all { it.exceptionOrNull() is OfflineSessionException })
        coVerify(exactly = 0) { destinationRepository.createDestination(any()) }
        coVerify(exactly = 0) { destinationRepository.updateDestination(any(), any()) }
        coVerify(exactly = 0) { destinationRepository.deleteDestination(any()) }
    }

    @Test
    fun `the remote destination is only requested with an online session`() = runTest {
        coEvery { destinationRepository.getRemoteDestination("d-1") } returns DestinationMother.destination()
        coEvery { sessionRepository.hasOnlineSession() } returnsMany listOf(false, true)

        assertNull(getRemote("d-1"))
        assertEquals(DestinationMother.destination(), getRemote("d-1"))
    }

    @Test
    fun `the local destination is available without an online session`() = runTest {
        coEvery { destinationRepository.getLocalDestination("d-1") } returns DestinationMother.destination()

        assertEquals(DestinationMother.destination(), GetLocalDestinationUseCase(destinationRepository)("d-1"))
    }
}
