package org.example.travelingapp.data.mapper

import org.example.travelingapp.data.remote.dto.UserListResponse
import org.example.travelingapp.data.remote.dto.UserDto
import org.junit.Assert.assertEquals
import org.junit.Test

class UserMappersTest {

    @Test
    fun toEntities_mapsNullFieldsUsingFallbacks() {
        val response = UserListResponse().apply {
            data = listOf(
                UserDto(
                    id = null,
                    username = null,
                    email = null,
                    updatedAt = 42L
                )
            )
        }

        val entities = response.toEntities()

        assertEquals(1, entities.size)
        assertEquals("", entities[0].id)
        assertEquals("", entities[0].username)
        assertEquals("", entities[0].email)
        assertEquals(42L, entities[0].updateAt)
    }
}
