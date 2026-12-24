package org.example.travelingapp.domain.usecases

import org.example.travelingapp.domain.exceptions.OfflineSessionException
import org.example.travelingapp.domain.repositories.DestinationRepository
import org.example.travelingapp.domain.repositories.SessionRepository
import javax.inject.Inject

class DeleteDestinationUseCase @Inject constructor(
    private val destinationRepository: DestinationRepository,
    private val sessionRepository: SessionRepository,
) {
    suspend operator fun invoke(id: String) {
        if (!sessionRepository.hasOnlineSession()) throw OfflineSessionException()
        destinationRepository.deleteDestination(id)
    }
}
