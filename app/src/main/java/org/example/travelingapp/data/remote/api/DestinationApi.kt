package org.example.travelingapp.data.remote.api

import org.example.travelingapp.data.remote.dto.CreateDestinationRequest
import org.example.travelingapp.data.remote.dto.UpdateDestinationRequest
import org.example.travelingapp.data.remote.dto.DestinationListResponse
import org.example.travelingapp.data.remote.dto.DestinationResponse
import retrofit2.Response
import retrofit2.http.Body
import retrofit2.http.DELETE
import retrofit2.http.GET
import retrofit2.http.POST
import retrofit2.http.PUT
import retrofit2.http.Path
import retrofit2.http.QueryMap

interface DestinationApi {

    @GET("api/Destination/List")
    suspend fun getDestinations(@QueryMap query: Map<String, String>): Response<DestinationListResponse>

    @GET("api/Destination/GetById/{id}")
    suspend fun getDestinationById(@Path("id") id: String): Response<DestinationResponse>

    @POST("api/Destination/Create")
    suspend fun createDestination(@Body request: CreateDestinationRequest): Response<DestinationResponse>

    @PUT("api/Destination/Update")
    suspend fun updateDestination(@Body request: UpdateDestinationRequest): Response<DestinationResponse>

    @DELETE("api/Destination/Delete/{id}")
    suspend fun deleteDestination(@Path("id") id: String): Response<DestinationResponse>
}
