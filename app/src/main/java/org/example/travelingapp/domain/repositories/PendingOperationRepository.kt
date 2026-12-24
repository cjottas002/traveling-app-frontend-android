package org.example.travelingapp.domain.repositories

import kotlinx.coroutines.flow.Flow

interface PendingOperationRepository {
    fun observePendingCount(): Flow<Int>
}
