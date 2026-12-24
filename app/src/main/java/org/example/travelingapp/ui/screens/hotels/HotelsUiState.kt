package org.example.travelingapp.ui.screens.hotels

import org.example.travelingapp.domain.entities.Hotel

data class HotelsUiState(
    val hotels: List<Hotel> = emptyList(),
    val isLoading: Boolean = true,
    val errorMessage: String? = null,
)
