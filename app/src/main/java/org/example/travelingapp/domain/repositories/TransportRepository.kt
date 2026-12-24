package org.example.travelingapp.domain.repositories

import kotlinx.coroutines.flow.Flow
import org.example.travelingapp.domain.entities.Transport

interface TransportRepository {
    fun observeTransports(): Flow<List<Transport>>
}
