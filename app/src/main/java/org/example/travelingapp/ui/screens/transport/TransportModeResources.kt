package org.example.travelingapp.ui.screens.transport

import androidx.annotation.DrawableRes
import androidx.annotation.StringRes
import org.example.travelingapp.R
import org.example.travelingapp.domain.entities.TransportMode

@get:StringRes
val TransportMode.labelRes: Int
    get() = when (this) {
        TransportMode.Flight -> R.string.transport_filter_flights
        TransportMode.Train -> R.string.transport_filter_trains
        TransportMode.Bus -> R.string.transport_filter_buses
    }

@get:DrawableRes
val TransportMode.iconRes: Int
    get() = when (this) {
        TransportMode.Flight -> R.drawable.pestania1_airplain
        TransportMode.Train -> R.drawable.ic_transport_train
        TransportMode.Bus -> R.drawable.pestania1_bus
    }
