package org.example.travelingapp.ui.screens.profile

sealed interface ProfileUiEvent {
    data object LoggedOut : ProfileUiEvent
}
