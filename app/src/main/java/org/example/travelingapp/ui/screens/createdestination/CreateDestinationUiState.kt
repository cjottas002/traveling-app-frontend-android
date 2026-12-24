package org.example.travelingapp.ui.screens.createdestination

import org.example.travelingapp.domain.entities.DestinationDraft

data class CreateDestinationUiState(
    val draft: DestinationDraft = DestinationDraft(),
    val isSaving: Boolean = false,
) {
    val canCreate: Boolean
        get() = draft.isValid && !isSaving
}
