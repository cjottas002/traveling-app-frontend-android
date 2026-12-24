package org.example.travelingapp.ui.screens.home

import org.example.travelingapp.domain.entities.Destination

data class HomeUiState(
    val destinations: List<Destination> = emptyList(),
    val isLoading: Boolean = true,
    val username: String? = null,
)
