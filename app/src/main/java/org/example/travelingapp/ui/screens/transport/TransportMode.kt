package org.example.travelingapp.ui.screens.transport

import androidx.annotation.StringRes
import org.example.travelingapp.R
import org.example.travelingapp.domain.entities.Transport

enum class TransportMode(@param:StringRes val labelRes: Int) {
    Flight(R.string.transport_filter_flights),
    Train(R.string.transport_filter_trains),
    Bus(R.string.transport_filter_buses)
}

fun Transport.mode(): TransportMode {
    val routeText = name.lowercase()
    return when {
        routeText.contains("train") || routeText.contains("tren") -> TransportMode.Train
        routeText.contains("bus") || routeText.contains("coach") -> TransportMode.Bus
        else -> TransportMode.Flight
    }
}
