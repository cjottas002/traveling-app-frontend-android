package org.example.travelingapp.domain.usecases

import org.example.travelingapp.domain.entities.LoginCredentials
import org.example.travelingapp.domain.repositories.AuthRepository
import javax.inject.Inject

class RegisterUseCase @Inject constructor(
    private val authRepository: AuthRepository,
) {
    suspend operator fun invoke(credentials: LoginCredentials) = authRepository.register(credentials)
}
