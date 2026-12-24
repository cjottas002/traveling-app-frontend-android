package org.example.travelingapp.data.repository

import kotlinx.coroutines.flow.Flow
import kotlinx.coroutines.flow.map
import org.example.travelingapp.data.local.daos.TransportDao
import org.example.travelingapp.data.mapper.toTransport
import org.example.travelingapp.domain.entities.Transport
import org.example.travelingapp.domain.repositories.TransportRepository
import javax.inject.Inject

class RoomTransportRepository @Inject constructor(
    private val transportDao: TransportDao,
) : TransportRepository {

    override fun observeTransports(): Flow<List<Transport>> =
        transportDao.getAllTransports().map { entities -> entities.map { it.toTransport() } }
}
