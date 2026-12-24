package org.example.travelingapp.domain.repositories

import kotlinx.coroutines.flow.Flow

interface NetworkChecker {
    /** Emits the current state and every change. */
    fun observeConnection(): Flow<Boolean>
}
