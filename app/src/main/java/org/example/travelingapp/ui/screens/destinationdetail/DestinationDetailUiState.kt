package org.example.travelingapp.ui.screens.destinationdetail

import org.example.travelingapp.domain.entities.DestinationDraft

data class DestinationDetailUiState(
    val draft: DestinationDraft = DestinationDraft(),
    val isEditing: Boolean = false,
    val isLoading: Boolean = false,
) {
    val hasDestination: Boolean
        get() = draft.name.isNotBlank() || draft.description.isNotBlank() || draft.country.isNotBlank()

    val canSave: Boolean
        get() = draft.isValid
}
