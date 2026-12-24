package org.example.travelingapp.domain.usecases

import org.example.travelingapp.domain.entities.LoginCredentials
import org.example.travelingapp.domain.repositories.AuthRepository
import org.example.travelingapp.domain.repositories.SessionRepository
import javax.inject.Inject

/** Replaces the offline token with one issued by the API. */
class RefreshOnlineTokenUseCase @Inject constructor(
    private val authRepository: AuthRepository,
    private val sessionRepository: SessionRepository,
) {
    suspend operator fun invoke(credentials: LoginCredentials) {
        val session = authRepository.login(credentials)
        sessionRepository.saveToken(session.token)
    }
}
