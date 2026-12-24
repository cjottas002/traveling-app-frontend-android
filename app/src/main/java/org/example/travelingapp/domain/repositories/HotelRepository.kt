package org.example.travelingapp.domain.repositories

import org.example.travelingapp.domain.entities.Hotel

interface HotelRepository {
    suspend fun listHotels(): List<Hotel>
}
