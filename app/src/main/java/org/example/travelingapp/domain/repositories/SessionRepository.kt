package org.example.travelingapp.domain.repositories

import kotlinx.coroutines.flow.Flow
import org.example.travelingapp.domain.entities.Session

interface SessionRepository {
    val username: Flow<String?>
    val role: Flow<String?>

    suspend fun fetchToken(): String?
    suspend fun fetchUsername(): String?
    suspend fun hasOnlineSession(): Boolean
    suspend fun saveToken(token: String)
    suspend fun saveSession(session: Session)
    suspend fun clearSession()
}
