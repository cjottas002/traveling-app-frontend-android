package org.example.travelingapp.domain.repositories

import kotlinx.coroutines.flow.Flow

interface OnboardingRepository {
    val isCompleted: Flow<Boolean>

    suspend fun complete()
}
