package org.example.travelingapp.ui.screens.destinationdetail

import org.example.travelingapp.ui.model.UiMessage

sealed interface DestinationDetailUiEvent {
    data object Saved : DestinationDetailUiEvent
    data object Deleted : DestinationDetailUiEvent
    data class Error(val message: UiMessage) : DestinationDetailUiEvent
}
