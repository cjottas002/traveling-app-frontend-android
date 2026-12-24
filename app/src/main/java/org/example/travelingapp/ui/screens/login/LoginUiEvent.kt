package org.example.travelingapp.ui.screens.login

import org.example.travelingapp.ui.model.UiMessage

sealed interface LoginUiEvent {
    data object LoggedIn : LoginUiEvent
    data class Error(val message: UiMessage) : LoginUiEvent
}
