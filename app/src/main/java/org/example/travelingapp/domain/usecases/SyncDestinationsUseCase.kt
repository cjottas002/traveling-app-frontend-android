package org.example.travelingapp.domain.usecases

import org.example.travelingapp.domain.repositories.DestinationRepository
import org.example.travelingapp.domain.repositories.SessionRepository
import javax.inject.Inject

class SyncDestinationsUseCase @Inject constructor(
    private val destinationRepository: DestinationRepository,
    private val sessionRepository: SessionRepository,
    private val refreshOnlineToken: RefreshOnlineTokenUseCase,
) {
    suspend operator fun invoke() {
        if (!sessionRepository.hasOnlineSession()) refreshOnlineToken()
        destinationRepository.syncDestinations()
    }
}
