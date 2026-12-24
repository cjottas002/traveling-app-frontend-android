package org.example.travelingapp.data.mapper

import org.example.travelingapp.data.local.entities.DestinationEntity
import org.example.travelingapp.data.remote.dto.CreateDestinationRequest
import org.example.travelingapp.data.remote.dto.DestinationDto
import org.example.travelingapp.data.remote.dto.DestinationListResponse
import org.example.travelingapp.data.remote.dto.UpdateDestinationRequest
import org.example.travelingapp.domain.entities.Destination
import org.example.travelingapp.domain.entities.DestinationDraft

fun DestinationListResponse.toEntities(): List<DestinationEntity> = data.map { it.toEntity() }

fun DestinationDto.toDomain(): Destination = toEntity().toDomain()

fun DestinationDto.toEntity(): DestinationEntity =
    DestinationEntity(
        id = id.orEmpty(),
        name = name.orEmpty(),
        description = description.orEmpty(),
        country = country.orEmpty(),
        imageUrl = imageUrl.orEmpty(),
        category = category.orEmpty(),
        createdBy = createdBy.orEmpty(),
        createdAt = createdAt,
        updatedAt = updatedAt,
    )

fun DestinationEntity.toDomain(): Destination =
    Destination(
        id = id,
        name = name,
        description = description,
        country = country,
        imageUrl = imageUrl,
        category = category,
        createdBy = createdBy,
        createdAt = createdAt,
        updatedAt = updatedAt,
    )

fun DestinationDraft.toEntity(id: String, timestamp: Long): DestinationEntity =
    DestinationEntity(
        id = id,
        name = name,
        description = description,
        country = country,
        imageUrl = imageUrl,
        category = category,
        createdBy = "",
        createdAt = timestamp,
        updatedAt = timestamp,
    )

fun DestinationDraft.toCreateRequest(id: String): CreateDestinationRequest =
    CreateDestinationRequest(
        id = id,
        name = name,
        description = description,
        country = country,
        imageUrl = imageUrl,
        category = category,
    )

fun DestinationDraft.toUpdateRequest(id: String): UpdateDestinationRequest =
    UpdateDestinationRequest(
        id = id,
        name = name,
        description = description,
        country = country,
        imageUrl = imageUrl,
        category = category,
    )
