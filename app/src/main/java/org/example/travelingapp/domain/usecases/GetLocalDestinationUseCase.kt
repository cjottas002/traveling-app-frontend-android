package org.example.travelingapp.domain.usecases

import org.example.travelingapp.domain.entities.Destination
import org.example.travelingapp.domain.repositories.DestinationRepository
import javax.inject.Inject

class GetLocalDestinationUseCase @Inject constructor(
    private val repository: DestinationRepository,
) {
    suspend operator fun invoke(id: String): Destination? = repository.getLocalDestination(id)
}
