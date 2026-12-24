package org.example.travelingapp.ui.screens.createdestination

import org.example.travelingapp.ui.model.UiMessage

sealed interface CreateDestinationUiEvent {
    data object Created : CreateDestinationUiEvent
    data class Error(val message: UiMessage) : CreateDestinationUiEvent
}
