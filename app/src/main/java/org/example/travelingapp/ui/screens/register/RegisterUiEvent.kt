package org.example.travelingapp.ui.screens.register

import org.example.travelingapp.ui.model.UiMessage

sealed interface RegisterUiEvent {
    data object Registered : RegisterUiEvent
    data class Error(val message: UiMessage) : RegisterUiEvent
}
