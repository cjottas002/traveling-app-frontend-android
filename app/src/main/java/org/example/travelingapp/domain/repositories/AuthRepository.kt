package org.example.travelingapp.domain.repositories

import org.example.travelingapp.domain.entities.LoginCredentials
import org.example.travelingapp.domain.entities.Session

interface AuthRepository {
    suspend fun login(credentials: LoginCredentials): Session

    /** Validates against the credentials cached on the device; null when they are missing or do not match. */
    suspend fun loginOffline(credentials: LoginCredentials): Session?
    suspend fun register(credentials: LoginCredentials)
}
