package org.example.travelingapp.ui.screens.hotels

import androidx.lifecycle.ViewModel
import androidx.lifecycle.viewModelScope
import dagger.hilt.android.lifecycle.HiltViewModel
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.asStateFlow
import kotlinx.coroutines.flow.update
import kotlinx.coroutines.launch
import org.example.travelingapp.domain.usecases.ListHotelsUseCase
import javax.inject.Inject

@HiltViewModel
class HotelsViewModel @Inject constructor(
    private val listHotels: ListHotelsUseCase,
) : ViewModel() {

    private val _state = MutableStateFlow(HotelsUiState())
    val state: StateFlow<HotelsUiState> = _state.asStateFlow()

    init {
        loadHotels()
    }

    fun loadHotels() {
        _state.update { it.copy(isLoading = true) }
        viewModelScope.launch {
            runCatching { listHotels() }
                .onSuccess { hotels -> _state.value = HotelsUiState(hotels = hotels, isLoading = false) }
                .onFailure { _state.value = HotelsUiState(isLoading = false, errorMessage = it.message) }
        }
    }
}
