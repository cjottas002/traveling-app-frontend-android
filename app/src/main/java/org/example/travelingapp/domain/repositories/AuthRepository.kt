package org.example.travelingapp.domain.repositories

import org.example.travelingapp.domain.entities.LoginCredentials
import org.example.travelingapp.domain.entities.Session

interface AuthRepository {
    suspend fun login(credentials: LoginCredentials): Session

    /** Validates against the credentials cached on the device; null when they are missing or do not match. */
    suspend fun loginOffline(credentials: LoginCredentials): Session?
    /** Logs in to the API with the credentials of the last login; null when the app has restarted since then. */
    suspend fun renewSession(): Session?

    /** From then on, [renewSession] has nothing to renew. Offline login still works. */
    fun forgetLastLogin()

    suspend fun register(credentials: LoginCredentials)
}
