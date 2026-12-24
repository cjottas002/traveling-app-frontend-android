package org.example.travelingapp.domain.usecases

import kotlinx.coroutines.flow.Flow
import org.example.travelingapp.domain.entities.Transport
import org.example.travelingapp.domain.repositories.TransportRepository
import javax.inject.Inject

class ObserveTransportsUseCase @Inject constructor(
    private val repository: TransportRepository,
) {
    operator fun invoke(): Flow<List<Transport>> = repository.observeTransports()
}
