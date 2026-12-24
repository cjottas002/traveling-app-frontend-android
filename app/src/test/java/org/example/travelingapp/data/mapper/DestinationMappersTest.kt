package org.example.travelingapp.data.mapper

import org.example.travelingapp.data.local.entities.DestinationEntity
import org.example.travelingapp.data.remote.dto.CreateDestinationRequest
import org.example.travelingapp.data.remote.dto.DestinationDto
import org.example.travelingapp.data.remote.dto.DestinationListResponse
import org.example.travelingapp.data.remote.dto.UpdateDestinationRequest
import org.example.travelingapp.support.DestinationMother
import org.junit.Assert.assertEquals
import org.junit.Test

class DestinationMappersTest {

    private val dto = DestinationDto(
        "d-1", "Atlas", "Slow routes", "Morocco", "local:destination_alps", "mountain", "admin", 1L, 2L
    )

    @Test
    fun `the destination of the API keeps its values in the domain`() {
        assertEquals(DestinationMother.destination(), dto.toDomain())
    }

    @Test
    fun `missing texts become empty`() {
        val response = DestinationListResponse().apply {
            data = listOf(DestinationDto(null, null, null, null, null, null, null, 1L, 2L))
        }

        assertEquals(listOf(DestinationEntity("", "", "", "", "", "", "", 1L, 2L)), response.toEntities())
    }

    @Test
    fun `a new destination is stored with the same creation and update date`() {
        val entity = DestinationMother.draft().toEntity(id = "d-1", timestamp = 9L)

        assertEquals(
            DestinationEntity("d-1", "Atlas", "Slow routes", "Morocco", "local:destination_alps", "mountain", "", 9L, 9L),
            entity
        )
    }

    @Test
    fun `requests carry the id and every editable field`() {
        val draft = DestinationMother.draft()

        assertEquals(
            CreateDestinationRequest("d-1", "Atlas", "Slow routes", "Morocco", "local:destination_alps", "mountain"),
            draft.toCreateRequest("d-1")
        )
        assertEquals(
            UpdateDestinationRequest("d-1", "Atlas", "Slow routes", "Morocco", "local:destination_alps", "mountain"),
            draft.toUpdateRequest("d-1")
        )
    }
}
