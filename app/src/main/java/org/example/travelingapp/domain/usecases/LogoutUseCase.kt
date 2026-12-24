package org.example.travelingapp.domain.usecases

import org.example.travelingapp.domain.repositories.AuthRepository
import org.example.travelingapp.domain.repositories.SessionRepository
import javax.inject.Inject

/** Pending operations stay in the queue until a user who can send them logs in. */
class LogoutUseCase @Inject constructor(
    private val authRepository: AuthRepository,
    private val sessionRepository: SessionRepository,
) {
    suspend operator fun invoke() {
        authRepository.forgetLastLogin()
        sessionRepository.clearSession()
    }
}
