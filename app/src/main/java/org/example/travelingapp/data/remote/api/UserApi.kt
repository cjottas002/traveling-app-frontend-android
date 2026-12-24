package org.example.travelingapp.data.remote.api

import org.example.travelingapp.data.remote.dto.UserListResponse
import retrofit2.Response
import retrofit2.http.GET
import retrofit2.http.Header
import retrofit2.http.QueryMap

interface UserApi {

    @GET("api/user/list")
    suspend fun getAllUsers(
        @Header("Authorization") token: String,
        @QueryMap query: Map<String, String>
    ): Response<UserListResponse>
}
