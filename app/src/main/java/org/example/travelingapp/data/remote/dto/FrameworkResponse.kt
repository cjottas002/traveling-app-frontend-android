package org.example.travelingapp.data.remote.dto

import com.google.gson.annotations.SerializedName

open class ResponseDto

data class ValidationError(
    @SerializedName("memberNames") val fields: List<String>?,
    @SerializedName("errorMessage") val message: String?,
)

/** Body of the responses the API rejects with an HTTP error. */
data class ErrorResponse(val errors: List<ValidationError>?)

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
