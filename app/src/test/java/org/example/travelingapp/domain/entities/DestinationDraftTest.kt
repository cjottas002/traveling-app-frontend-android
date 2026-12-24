package org.example.travelingapp.domain.entities

import org.example.travelingapp.support.DestinationMother
import org.junit.Assert.assertFalse
import org.junit.Assert.assertTrue
import org.junit.Test

class DestinationDraftTest {

    private val draft = DestinationMother.draft()

    @Test
    fun `accepts the longest texts the API stores`() {
        val longest = draft.copy(
            name = "a".repeat(200),
            country = "a".repeat(100),
            description = "a".repeat(2000),
            imageUrl = "a".repeat(500),
        )

        assertTrue(longest.isValid)
        assertTrue(draft.copy(description = "", imageUrl = "").isValid)
    }

    @Test
    fun `rejects what the API would reject`() {
        val invalid = listOf(
            draft.copy(name = " "),
            draft.copy(name = "a".repeat(201)),
            draft.copy(country = ""),
            draft.copy(country = "a".repeat(101)),
            draft.copy(category = ""),
            draft.copy(category = "space"),
            draft.copy(description = "a".repeat(2001)),
            draft.copy(imageUrl = "a".repeat(501)),
        )

        invalid.forEach { assertFalse("$it", it.isValid) }
    }
}
