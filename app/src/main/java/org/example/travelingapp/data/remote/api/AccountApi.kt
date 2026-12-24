package org.example.travelingapp.data.remote.api


import org.example.travelingapp.data.remote.dto.LoginRequest
import org.example.travelingapp.data.remote.dto.RegisterRequest
import org.example.travelingapp.data.remote.dto.LoginResponse
import org.example.travelingapp.data.remote.dto.RegisterResponse
import retrofit2.Response
import retrofit2.http.Body
import retrofit2.http.POST

interface AccountApi {
    @POST("api/account/login")
    suspend fun login(@Body request: LoginRequest): Response<LoginResponse>

    @POST("api/account/register")
    suspend fun register(@Body request: RegisterRequest): Response<RegisterResponse>
}
