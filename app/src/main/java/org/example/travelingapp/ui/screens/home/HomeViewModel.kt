package org.example.travelingapp.ui.screens.home

import android.util.Log
import androidx.lifecycle.ViewModel
import androidx.lifecycle.viewModelScope
import dagger.hilt.android.lifecycle.HiltViewModel
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.asStateFlow
import kotlinx.coroutines.flow.update
import kotlinx.coroutines.launch
import org.example.travelingapp.domain.repositories.SessionRepository
import org.example.travelingapp.domain.usecases.ObserveDestinationsUseCase
import org.example.travelingapp.domain.usecases.SyncDestinationsUseCase
import javax.inject.Inject

@HiltViewModel
class HomeViewModel @Inject constructor(
    private val observeDestinations: ObserveDestinationsUseCase,
    private val syncDestinations: SyncDestinationsUseCase,
    private val sessionRepository: SessionRepository,
) : ViewModel() {

    private val _state = MutableStateFlow(HomeUiState())
    val state: StateFlow<HomeUiState> = _state.asStateFlow()

    init {
        loadDestinations()
        loadUsername()
        sync()
    }

    fun refresh() {
        _state.update { it.copy(isLoading = true) }
        sync()
    }

    private fun loadDestinations() {
        viewModelScope.launch {
            observeDestinations().collect { destinations ->
                _state.update { it.copy(destinations = destinations) }
            }
        }
    }

    private fun loadUsername() {
        viewModelScope.launch {
            sessionRepository.username.collect { username ->
                _state.update { it.copy(username = username) }
            }
        }
    }

    private fun sync() {
        viewModelScope.launch {
            runCatching { syncDestinations() }
                .onFailure { Log.w(TAG, "Sync failed: ${it.message}") }
            _state.update { it.copy(isLoading = false) }
        }
    }

    private companion object {
        const val TAG = "HomeViewModel"
    }
}
