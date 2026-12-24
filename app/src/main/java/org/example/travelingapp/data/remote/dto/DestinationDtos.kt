package org.example.travelingapp.data.remote.dto

/** Also serialized as the payload of pending operations: renaming a field breaks the queued ones. */
data class CreateDestinationRequest(
    val id: String,
    val name: String,
    val description: String,
    val country: String,
    val imageUrl: String,
    val category: String,
)

/** Also serialized as the payload of pending operations: renaming a field breaks the queued ones. */
data class UpdateDestinationRequest(
    val id: String,
    val name: String,
    val description: String,
    val country: String,
    val imageUrl: String,
    val category: String,
)

data class DestinationDto(
    val id: String?,
    val name: String?,
    val description: String?,
    val country: String?,
    val imageUrl: String?,
    val category: String?,
    val createdBy: String?,
    val createdAt: Long,
    val updatedAt: Long,
) : ResponseDto()

class DestinationResponse : FrameworkResponse<DestinationDto>()

class DestinationListResponse : FrameworkListResponse<DestinationDto>()

class DestinationRequest : FrameworkRequest() {
    var category: String? = null
}
