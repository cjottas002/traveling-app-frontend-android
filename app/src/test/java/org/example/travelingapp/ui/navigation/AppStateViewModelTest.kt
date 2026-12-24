package org.example.travelingapp.ui.navigation

import io.mockk.every
import io.mockk.mockk
import kotlinx.coroutines.flow.flowOf
import org.example.travelingapp.domain.repositories.OnboardingRepository
import org.example.travelingapp.domain.repositories.SessionRepository
import org.example.travelingapp.support.MainDispatcherRule
import org.junit.Assert.assertEquals
import org.junit.Rule
import org.junit.Test

class AppStateViewModelTest {

    @get:Rule
    val mainDispatcherRule = MainDispatcherRule()

    @Test
    fun `recognises the administrator role ignoring case`() {
        assertEquals(AppUiState(isOnboardingCompleted = true, isAdmin = true), stateFor(true, "admin"))
        assertEquals(AppUiState(isOnboardingCompleted = true, isAdmin = false), stateFor(true, "Customer"))
        assertEquals(AppUiState(isOnboardingCompleted = false, isAdmin = false), stateFor(false, null))
    }

    private fun stateFor(completed: Boolean, currentRole: String?): AppUiState {
        val onboardingRepository = mockk<OnboardingRepository> { every { isCompleted } returns flowOf(completed) }
        val sessionRepository = mockk<SessionRepository> { every { role } returns flowOf(currentRole) }
        return AppStateViewModel(onboardingRepository, sessionRepository).state.value
    }
}
