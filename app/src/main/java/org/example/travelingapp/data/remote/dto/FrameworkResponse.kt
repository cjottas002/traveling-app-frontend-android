package org.example.travelingapp.data.remote.dto

open class ResponseDto

data class ValidationError(
    val fields: List<String>,
    val message: String,
)

/** Common envelope of the API responses. */
open class FrameworkResponse<TResponseDto : ResponseDto>(
    var data: TResponseDto? = null,
    val count: Int = 0,
    val errors: List<ValidationError> = emptyList(),
    val success: Boolean = errors.isEmpty(),
)

open class FrameworkListResponse<TResponseDto : ResponseDto>(
    var data: List<TResponseDto> = emptyList(),
    val count: Int = 0,
    val errors: List<ValidationError> = emptyList(),
    val success: Boolean = errors.isEmpty(),
)
