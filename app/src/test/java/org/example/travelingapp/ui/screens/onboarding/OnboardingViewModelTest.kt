package org.example.travelingapp.ui.screens.onboarding

import io.mockk.coVerify
import io.mockk.mockk
import kotlinx.coroutines.test.runTest
import org.example.travelingapp.domain.repositories.OnboardingRepository
import org.example.travelingapp.support.MainDispatcherRule
import org.example.travelingapp.support.collectEmissions
import org.junit.Assert.assertEquals
import org.junit.Rule
import org.junit.Test

class OnboardingViewModelTest {

    @get:Rule
    val mainDispatcherRule = MainDispatcherRule()

    @Test
    fun `complete remembers it and notifies`() = runTest {
        val repository = mockk<OnboardingRepository>(relaxed = true)
        val viewModel = OnboardingViewModel(repository)
        val events = collectEmissions(viewModel.events)

        viewModel.complete()

        coVerify { repository.complete() }
        assertEquals(listOf(OnboardingUiEvent.Completed), events)
    }
}
