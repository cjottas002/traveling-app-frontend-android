package org.example.travelingapp.ui.screens.hotels

import io.mockk.coEvery
import io.mockk.mockk
import org.example.travelingapp.domain.entities.Hotel
import org.example.travelingapp.domain.usecases.ListHotelsUseCase
import org.example.travelingapp.support.MainDispatcherRule
import org.junit.Assert.assertEquals
import org.junit.Rule
import org.junit.Test

class HotelsViewModelTest {

    @get:Rule
    val mainDispatcherRule = MainDispatcherRule()

    private val listHotels = mockk<ListHotelsUseCase>()
    private val hotel = mockk<Hotel>()

    @Test
    fun `shows the hotels`() {
        coEvery { listHotels() } returns listOf(hotel)

        val viewModel = HotelsViewModel(listHotels)

        assertEquals(HotelsUiState(hotels = listOf(hotel), isLoading = false), viewModel.state.value)
    }

    @Test
    fun `shows the error and recovers when it loads again`() {
        coEvery { listHotels() } throws Exception("Network error") andThen listOf(hotel)

        val viewModel = HotelsViewModel(listHotels)
        assertEquals(HotelsUiState(isLoading = false, errorMessage = "Network error"), viewModel.state.value)
        viewModel.loadHotels()

        assertEquals(HotelsUiState(hotels = listOf(hotel), isLoading = false), viewModel.state.value)
    }
}
