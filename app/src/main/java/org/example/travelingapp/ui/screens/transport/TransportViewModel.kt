package org.example.travelingapp.ui.screens.transport

import androidx.lifecycle.ViewModel
import androidx.lifecycle.viewModelScope
import dagger.hilt.android.lifecycle.HiltViewModel
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.asStateFlow
import kotlinx.coroutines.flow.update
import kotlinx.coroutines.launch
import org.example.travelingapp.domain.usecases.ObserveTransportsUseCase
import javax.inject.Inject

@HiltViewModel
class TransportViewModel @Inject constructor(
    private val observeTransports: ObserveTransportsUseCase,
) : ViewModel() {

    private val _state = MutableStateFlow(TransportUiState())
    val state: StateFlow<TransportUiState> = _state.asStateFlow()

    init {
        viewModelScope.launch {
            observeTransports().collect { transports ->
                _state.update { it.copy(transports = transports) }
            }
        }
    }
}
