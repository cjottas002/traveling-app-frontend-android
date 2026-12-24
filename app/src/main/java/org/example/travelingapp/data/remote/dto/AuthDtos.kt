package org.example.travelingapp.data.remote.dto

data class LoginRequest(val username: String, val password: String)

data class RegisterRequest(val username: String, val password: String)

data class LoginDto(
    val userId: String,
    val token: String?,
    val role: String? = null,
) : ResponseDto()

data class RegisterDto(val isRegistered: Boolean) : ResponseDto()

class LoginResponse(
    data: LoginDto? = null,
    count: Int = 0,
    errors: List<ValidationError> = emptyList(),
) : FrameworkResponse<LoginDto>(data = data, count = count, errors = errors)

class RegisterResponse(
    data: RegisterDto? = null,
    count: Int = 0,
    errors: List<ValidationError> = emptyList(),
) : FrameworkResponse<RegisterDto>(data = data, count = count, errors = errors)
