package org.example.travelingapp.domain.usecases

import org.example.travelingapp.domain.entities.LoginCredentials
import org.example.travelingapp.domain.entities.Session
import org.example.travelingapp.domain.repositories.AuthRepository
import org.example.travelingapp.domain.repositories.SessionRepository
import org.example.travelingapp.domain.repositories.UserRepository
import javax.inject.Inject

/** Tries the credentials cached on the device first and goes to the API only when they do not work. */
class LoginUseCase @Inject constructor(
    private val authRepository: AuthRepository,
    private val sessionRepository: SessionRepository,
    private val userRepository: UserRepository,
) {
    suspend operator fun invoke(credentials: LoginCredentials): Session =
        loginOffline(credentials) ?: loginOnline(credentials)

    private suspend fun loginOffline(credentials: LoginCredentials): Session? =
        authRepository.loginOffline(credentials)?.also { sessionRepository.saveSession(it) }

    private suspend fun loginOnline(credentials: LoginCredentials): Session {
        val session = authRepository.login(credentials)
        sessionRepository.saveSession(session)
        userRepository.syncUsers()
        return session
    }
}
