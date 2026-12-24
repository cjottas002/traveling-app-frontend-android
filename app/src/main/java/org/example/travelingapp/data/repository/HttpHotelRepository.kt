package org.example.travelingapp.data.repository

import org.example.travelingapp.data.mapper.toDomain
import org.example.travelingapp.data.remote.api.HotelApi
import org.example.travelingapp.data.remote.dto.HotelResponse
import org.example.travelingapp.domain.entities.Hotel
import org.example.travelingapp.domain.repositories.HotelRepository
import retrofit2.Response
import javax.inject.Inject

class HttpHotelRepository @Inject constructor(
    private val api: HotelApi,
) : HotelRepository {

    override suspend fun listHotels(): List<Hotel> {
        val response = fetchHotels()
        if (!response.isSuccessful) throw Exception("Error fetching hotels: ${response.code()}")
        val body = response.body() ?: throw Exception("Empty response")
        return body.results.orEmpty().map { it.toDomain() }
    }

    private suspend fun fetchHotels(): Response<HotelResponse> =
        try {
            api.getHotels()
        } catch (e: Exception) {
            throw Exception("Network error. Please try again.", e)
        }
}
