package org.example.travelingapp.domain.usecases

import org.example.travelingapp.domain.entities.LoginCredentials
import org.example.travelingapp.domain.repositories.DestinationRepository
import org.example.travelingapp.domain.repositories.SessionRepository
import javax.inject.Inject

class SyncDestinationsUseCase @Inject constructor(
    private val destinationRepository: DestinationRepository,
    private val sessionRepository: SessionRepository,
    private val refreshOnlineToken: RefreshOnlineTokenUseCase,
) {
    suspend operator fun invoke() {
        if (!sessionRepository.hasOnlineSession()) refreshOnlineToken(developmentCredentials)
        destinationRepository.syncDestinations()
    }

    private companion object {
        // TODO: remove the seed account and require the user's own session before going to production.
        val developmentCredentials = LoginCredentials(username = "admin", password = "Admin123!")
    }
}
