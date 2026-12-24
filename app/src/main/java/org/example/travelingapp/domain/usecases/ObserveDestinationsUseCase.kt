package org.example.travelingapp.domain.usecases

import kotlinx.coroutines.flow.Flow
import org.example.travelingapp.domain.entities.Destination
import org.example.travelingapp.domain.repositories.DestinationRepository
import javax.inject.Inject

class ObserveDestinationsUseCase @Inject constructor(
    private val repository: DestinationRepository,
) {
    operator fun invoke(): Flow<List<Destination>> = repository.observeDestinations()
}
