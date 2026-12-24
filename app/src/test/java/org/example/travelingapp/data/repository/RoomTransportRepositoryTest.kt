package org.example.travelingapp.data.repository

import kotlinx.coroutines.flow.Flow
import kotlinx.coroutines.flow.first
import kotlinx.coroutines.flow.flowOf
import kotlinx.coroutines.runBlocking
import org.example.travelingapp.data.local.daos.TransportDao
import org.example.travelingapp.data.local.entities.TransportEntity
import org.example.travelingapp.domain.entities.Transport
import org.example.travelingapp.domain.entities.TransportMode
import org.junit.Assert.assertEquals
import org.junit.Test

class RoomTransportRepositoryTest {

    @Test
    fun observeTransports_returnsMappedDomainModels() = runBlocking {
        val entities = listOf(
            TransportEntity(name = "Bus", mode = TransportMode.Bus, price = "10"),
            TransportEntity(name = "Train", mode = TransportMode.Train, price = "20")
        )
        val expected = listOf(
            Transport(name = "Bus", mode = TransportMode.Bus, price = "10"),
            Transport(name = "Train", mode = TransportMode.Train, price = "20")
        )
        val dao = FakeTransportDao(flow = flowOf(entities))
        val repository = RoomTransportRepository(dao)

        val result = repository.observeTransports().first()

        assertEquals(expected, result)
    }

    private class FakeTransportDao(
        val flow: Flow<List<TransportEntity>>
    ) : TransportDao {
        override fun getAllTransports(): Flow<List<TransportEntity>> = flow
    }
}
