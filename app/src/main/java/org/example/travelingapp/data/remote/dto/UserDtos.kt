package org.example.travelingapp.data.remote.dto

class UserRequest : FrameworkRequest()

data class UserDto(
    val id: String?,
    val username: String?,
    val email: String?,
    val updatedAt: Long,
) : ResponseDto()

class UserListResponse : FrameworkListResponse<UserDto>()
