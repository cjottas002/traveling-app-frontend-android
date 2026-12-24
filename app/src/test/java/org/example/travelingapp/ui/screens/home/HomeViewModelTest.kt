package org.example.travelingapp.ui.screens.home

import io.mockk.coEvery
import io.mockk.coVerify
import io.mockk.every
import io.mockk.mockk
import kotlinx.coroutines.CompletableDeferred
import kotlinx.coroutines.flow.flowOf
import org.example.travelingapp.domain.repositories.SessionRepository
import org.example.travelingapp.domain.usecases.ObserveDestinationsUseCase
import org.example.travelingapp.domain.usecases.SyncDestinationsUseCase
import org.example.travelingapp.support.DestinationMother
import org.example.travelingapp.support.MainDispatcherRule
import org.junit.Assert.assertEquals
import org.junit.Assert.assertFalse
import org.junit.Assert.assertTrue
import org.junit.Before
import org.junit.Rule
import org.junit.Test

class HomeViewModelTest {

    @get:Rule
    val mainDispatcherRule = MainDispatcherRule()

    private val observeDestinations = mockk<ObserveDestinationsUseCase>()
    private val syncDestinations = mockk<SyncDestinationsUseCase>(relaxed = true)
    private val sessionRepository = mockk<SessionRepository>()

    @Before
    fun setUp() {
        every { observeDestinations() } returns flowOf(listOf(DestinationMother.destination()))
        every { sessionRepository.username } returns flowOf("admin")
    }

    @Test
    fun `shows the stored destinations while it syncs`() {
        val pendingSync = CompletableDeferred<Unit>()
        coEvery { syncDestinations() } coAnswers { pendingSync.await() }

        val viewModel = createViewModel()

        assertEquals(listOf(DestinationMother.destination()), viewModel.state.value.destinations)
        assertEquals("admin", viewModel.state.value.username)
        assertTrue(viewModel.state.value.isLoading)
        pendingSync.complete(Unit)
        assertFalse(viewModel.state.value.isLoading)
    }

    @Test
    fun `keeps the stored destinations when the sync fails`() {
        coEvery { syncDestinations() } throws RuntimeException("offline")

        val viewModel = createViewModel()

        assertEquals(1, viewModel.state.value.destinations.size)
        assertFalse(viewModel.state.value.isLoading)
    }

    @Test
    fun `refresh syncs again`() {
        createViewModel().refresh()

        coVerify(exactly = 2) { syncDestinations() }
    }

    private fun createViewModel() = HomeViewModel(observeDestinations, syncDestinations, sessionRepository)
}
