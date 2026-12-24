package org.example.travelingapp.domain.usecases

import org.example.travelingapp.domain.entities.Hotel
import org.example.travelingapp.domain.repositories.HotelRepository
import javax.inject.Inject

class ListHotelsUseCase @Inject constructor(
    private val repository: HotelRepository,
) {
    suspend operator fun invoke(): List<Hotel> = repository.listHotels()
}
