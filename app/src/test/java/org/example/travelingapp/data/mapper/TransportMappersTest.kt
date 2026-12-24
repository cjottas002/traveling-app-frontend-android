package org.example.travelingapp.data.mapper

import org.example.travelingapp.data.local.entities.TransportEntity
import org.example.travelingapp.domain.entities.TransportMode
import org.junit.Assert.assertEquals
import org.junit.Test

class TransportMappersTest {

    @Test
    fun toTransport_mapsEntityIntoDomainModel() {
        val entity = TransportEntity(
            id = 1,
            name = "Bus",
            mode = TransportMode.Bus,
            price = "$10/day"
        )

        val transport = entity.toTransport()

        assertEquals("Bus", transport.name)
        assertEquals(TransportMode.Bus, transport.mode)
        assertEquals("$10/day", transport.price)
    }
}
