package org.example.travelingapp.ui.screens.profile

import io.mockk.every
import io.mockk.mockk
import kotlinx.coroutines.flow.flowOf
import org.example.travelingapp.domain.repositories.NetworkChecker
import org.example.travelingapp.domain.repositories.PendingOperationRepository
import org.example.travelingapp.domain.repositories.SessionRepository
import org.example.travelingapp.support.MainDispatcherRule
import org.junit.Assert.assertEquals
import org.junit.Rule
import org.junit.Test

class ProfileViewModelTest {

    @get:Rule
    val mainDispatcherRule = MainDispatcherRule()

    private val networkChecker = mockk<NetworkChecker>()

    @Test
    fun `shows the session and the pending operations`() {
        every { networkChecker.isInternetAvailable() } returns true

        val state = createViewModel(pending = 3).state.value

        assertEquals(ProfileUiState("admin", "Admin", pendingOperations = 3, isOnline = true), state)
        assertEquals(ProfileSyncState.Pending, state.syncState)
    }

    @Test
    fun `is synced when it is online and nothing is pending`() {
        every { networkChecker.isInternetAvailable() } returns true

        assertEquals(ProfileSyncState.Synced, createViewModel(pending = 0).state.value.syncState)
    }

    @Test
    fun `is offline when connectivity cannot be checked`() {
        every { networkChecker.isInternetAvailable() } throws SecurityException()

        assertEquals(ProfileSyncState.Offline, createViewModel(pending = 3).state.value.syncState)
    }

    private fun createViewModel(pending: Int): ProfileViewModel {
        val sessionRepository = mockk<SessionRepository> {
            every { username } returns flowOf("admin")
            every { role } returns flowOf("Admin")
        }
        val pendingOperationRepository = mockk<PendingOperationRepository> {
            every { observePendingCount() } returns flowOf(pending)
        }
        return ProfileViewModel(sessionRepository, pendingOperationRepository, networkChecker)
    }
}
