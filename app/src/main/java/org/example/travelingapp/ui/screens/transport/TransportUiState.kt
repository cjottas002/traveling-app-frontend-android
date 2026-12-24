package org.example.travelingapp.ui.screens.transport

import org.example.travelingapp.domain.entities.Transport

data class TransportUiState(
    val transports: List<Transport> = emptyList(),
)
