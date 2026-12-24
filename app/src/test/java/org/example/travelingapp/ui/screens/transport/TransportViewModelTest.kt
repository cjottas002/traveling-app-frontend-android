package org.example.travelingapp.ui.screens.transport

import io.mockk.every
import io.mockk.mockk
import kotlinx.coroutines.flow.flowOf
import org.example.travelingapp.domain.entities.Transport
import org.example.travelingapp.domain.entities.TransportMode
import org.example.travelingapp.domain.usecases.ObserveTransportsUseCase
import org.example.travelingapp.support.MainDispatcherRule
import org.junit.Assert.assertEquals
import org.junit.Rule
import org.junit.Test

class TransportViewModelTest {

    @get:Rule
    val mainDispatcherRule = MainDispatcherRule()

    @Test
    fun `shows the stored transports`() {
        val transports = listOf(Transport("Bus", TransportMode.Bus, "10"))
        val observeTransports = mockk<ObserveTransportsUseCase>()
        every { observeTransports() } returns flowOf(transports)

        val viewModel = TransportViewModel(observeTransports)

        assertEquals(transports, viewModel.state.value.transports)
    }
}
