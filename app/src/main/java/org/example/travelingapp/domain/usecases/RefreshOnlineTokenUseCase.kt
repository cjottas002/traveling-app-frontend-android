package org.example.travelingapp.domain.usecases

import org.example.travelingapp.domain.exceptions.OfflineSessionException
import org.example.travelingapp.domain.repositories.AuthRepository
import org.example.travelingapp.domain.repositories.SessionRepository
import javax.inject.Inject

/** Replaces an offline or expired token with a new one issued by the API to the same user. */
class RefreshOnlineTokenUseCase @Inject constructor(
    private val authRepository: AuthRepository,
    private val sessionRepository: SessionRepository,
) {
    suspend operator fun invoke() {
        val session = authRepository.renewSession() ?: throw OfflineSessionException()
        // Another user may have logged in while the API was answering.
        if (session.username == sessionRepository.fetchUsername()) sessionRepository.saveToken(session.token)
    }
}
