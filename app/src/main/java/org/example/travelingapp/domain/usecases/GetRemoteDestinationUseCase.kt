package org.example.travelingapp.domain.usecases

import org.example.travelingapp.domain.entities.Destination
import org.example.travelingapp.domain.repositories.DestinationRepository
import org.example.travelingapp.domain.repositories.SessionRepository
import javax.inject.Inject

/** Returns null without calling the API when there is no online session. */
class GetRemoteDestinationUseCase @Inject constructor(
    private val destinationRepository: DestinationRepository,
    private val sessionRepository: SessionRepository,
) {
    suspend operator fun invoke(id: String): Destination? {
        if (!sessionRepository.hasOnlineSession()) return null
        return destinationRepository.getRemoteDestination(id)
    }
}
