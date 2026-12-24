package org.example.travelingapp.data.remote.api

import org.example.travelingapp.data.remote.dto.HotelResponse
import retrofit2.Response
import retrofit2.http.GET

interface HotelApi {
    @GET("listHotels")
    suspend fun getHotels(): Response<HotelResponse>
}
