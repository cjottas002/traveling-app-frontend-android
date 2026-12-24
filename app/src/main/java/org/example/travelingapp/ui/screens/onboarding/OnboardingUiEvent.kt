package org.example.travelingapp.ui.screens.onboarding

sealed interface OnboardingUiEvent {
    data object Completed : OnboardingUiEvent
}
