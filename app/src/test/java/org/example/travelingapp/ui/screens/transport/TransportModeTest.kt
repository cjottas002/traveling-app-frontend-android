package org.example.travelingapp.ui.screens.transport

import org.example.travelingapp.domain.entities.Transport
import org.junit.Assert.assertEquals
import org.junit.Test

class TransportModeTest {

    @Test
    fun `the name decides the mode in both languages`() {
        assertEquals(TransportMode.Train, modeOf("Train Rabat -> Fes"))
        assertEquals(TransportMode.Train, modeOf("Tren Rabat -> Fez"))
        assertEquals(TransportMode.Bus, modeOf("BUS Fes -> Chefchaouen"))
        assertEquals(TransportMode.Bus, modeOf("Coach Fes -> Chefchaouen"))
    }

    @Test
    fun `anything else is a flight`() {
        assertEquals(TransportMode.Flight, modeOf("Flight Madrid -> Marrakech"))
        assertEquals(TransportMode.Flight, modeOf("Madrid -> Marrakech"))
    }

    private fun modeOf(name: String) = Transport(name = name, imageRes = 0, price = "").mode()
}
