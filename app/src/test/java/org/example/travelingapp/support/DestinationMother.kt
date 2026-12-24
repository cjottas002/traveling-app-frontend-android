package org.example.travelingapp.support

import org.example.travelingapp.domain.entities.Destination
import org.example.travelingapp.domain.entities.DestinationDraft

object DestinationMother {
    fun destination(id: String = "d-1", name: String = "Atlas") = Destination(
        id = id,
        name = name,
        description = "Slow routes",
        country = "Morocco",
        imageUrl = "local:destination_alps",
        category = "mountain",
        createdBy = "admin",
        createdAt = 1L,
        updatedAt = 2L,
    )

    fun draft(name: String = "Atlas") = DestinationDraft(
        name = name,
        description = "Slow routes",
        country = "Morocco",
        imageUrl = "local:destination_alps",
        category = "mountain",
    )
}
