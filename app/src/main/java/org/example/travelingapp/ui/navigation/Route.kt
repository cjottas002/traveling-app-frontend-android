package org.example.travelingapp.ui.navigation

import kotlinx.serialization.Serializable

@Serializable
sealed interface Route {

    @Serializable
    data object Splash : Route

    @Serializable
    data object Onboarding : Route

    @Serializable
    data object Login : Route

    @Serializable
    data object Register : Route

    @Serializable
    data object ForgotPassword : Route

    @Serializable
    data object Home : Route

    @Serializable
    data object RentCar : Route

    @Serializable
    data class DestinationDetail(val destinationId: String) : Route

    @Serializable
    data object CreateDestination : Route
}
