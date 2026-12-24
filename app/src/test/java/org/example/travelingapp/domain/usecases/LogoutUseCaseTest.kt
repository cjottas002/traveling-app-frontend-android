package org.example.travelingapp.domain.usecases

import io.mockk.coVerify
import io.mockk.mockk
import io.mockk.verify
import kotlinx.coroutines.test.runTest
import org.example.travelingapp.domain.repositories.AuthRepository
import org.example.travelingapp.domain.repositories.SessionRepository
import org.junit.Test

class LogoutUseCaseTest {

    private val authRepository = mockk<AuthRepository>(relaxed = true)
    private val sessionRepository = mockk<SessionRepository>(relaxed = true)

    @Test
    fun `leaves neither the session nor the credentials to renew it`() = runTest {
        LogoutUseCase(authRepository, sessionRepository)()

        verify { authRepository.forgetLastLogin() }
        coVerify { sessionRepository.clearSession() }
    }
}
