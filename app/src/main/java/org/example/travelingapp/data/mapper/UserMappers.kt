package org.example.travelingapp.data.mapper

import org.example.travelingapp.data.remote.dto.UserListResponse
import org.example.travelingapp.data.local.entities.UserEntity

fun UserListResponse.toEntities(): List<UserEntity> =
    data.map { dto ->
        UserEntity(
            id       = dto.id ?: "",
            username = dto.username ?: "",
            email    = dto.email ?: "",
            updateAt = dto.updatedAt
        )
    }
