package org.example.travelingapp.ui.screens.profile

import io.mockk.coVerify
import io.mockk.every
import io.mockk.mockk
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.flowOf
import kotlinx.coroutines.test.runTest
import org.example.travelingapp.domain.repositories.NetworkChecker
import org.example.travelingapp.domain.repositories.PendingOperationRepository
import org.example.travelingapp.domain.repositories.SessionRepository
import org.example.travelingapp.domain.usecases.LogoutUseCase
import org.example.travelingapp.support.MainDispatcherRule
import org.example.travelingapp.support.collectEmissions
import org.junit.Assert.assertEquals
import org.junit.Rule
import org.junit.Test

class ProfileViewModelTest {

    @get:Rule
    val mainDispatcherRule = MainDispatcherRule()

    private val networkChecker = mockk<NetworkChecker>()
    private val logout = mockk<LogoutUseCase>(relaxed = true)

    @Test
    fun `shows the session and the pending operations`() {
        every { networkChecker.observeConnection() } returns flowOf(true)

        val state = createViewModel(pending = 3).state.value

        assertEquals(ProfileUiState("admin", "Admin", pendingOperations = 3, isOnline = true), state)
        assertEquals(ProfileSyncState.Pending, state.syncState)
    }

    @Test
    fun `is synced when it is online and nothing is pending`() {
        every { networkChecker.observeConnection() } returns flowOf(true)

        assertEquals(ProfileSyncState.Synced, createViewModel(pending = 0).state.value.syncState)
    }

    @Test
    fun `follows the changes of the connection`() {
        val connection = MutableStateFlow(false)
        every { networkChecker.observeConnection() } returns connection
        val viewModel = createViewModel(pending = 0)
        assertEquals(ProfileSyncState.Offline, viewModel.state.value.syncState)

        connection.value = true

        assertEquals(ProfileSyncState.Synced, viewModel.state.value.syncState)
    }

    @Test
    fun `notifies once the session is closed`() = runTest {
        every { networkChecker.observeConnection() } returns flowOf(true)
        val viewModel = createViewModel(pending = 0)
        val events = collectEmissions(viewModel.events)

        viewModel.onLogout()

        assertEquals(listOf(ProfileUiEvent.LoggedOut), events)
        coVerify { logout() }
    }

    private fun createViewModel(pending: Int): ProfileViewModel {
        val sessionRepository = mockk<SessionRepository> {
            every { username } returns flowOf("admin")
            every { role } returns flowOf("Admin")
        }
        val pendingOperationRepository = mockk<PendingOperationRepository> {
            every { observePendingCount() } returns flowOf(pending)
        }
        return ProfileViewModel(sessionRepository, pendingOperationRepository, networkChecker, logout)
    }
}
