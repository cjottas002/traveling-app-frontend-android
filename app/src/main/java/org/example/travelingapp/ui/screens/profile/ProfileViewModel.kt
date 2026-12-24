package org.example.travelingapp.ui.screens.profile

import androidx.lifecycle.ViewModel
import androidx.lifecycle.viewModelScope
import dagger.hilt.android.lifecycle.HiltViewModel
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.asStateFlow
import kotlinx.coroutines.flow.update
import kotlinx.coroutines.launch
import org.example.travelingapp.domain.repositories.NetworkChecker
import org.example.travelingapp.domain.repositories.PendingOperationRepository
import org.example.travelingapp.domain.repositories.SessionRepository
import javax.inject.Inject

@HiltViewModel
class ProfileViewModel @Inject constructor(
    private val sessionRepository: SessionRepository,
    private val pendingOperationRepository: PendingOperationRepository,
    private val networkChecker: NetworkChecker,
) : ViewModel() {

    private val _state = MutableStateFlow(ProfileUiState())
    val state: StateFlow<ProfileUiState> = _state.asStateFlow()

    init {
        observeSession()
        observePendingOperations()
        refreshConnectivity()
    }

    private fun observeSession() {
        viewModelScope.launch {
            sessionRepository.username.collect { username -> _state.update { it.copy(username = username) } }
        }
        viewModelScope.launch {
            sessionRepository.role.collect { role -> _state.update { it.copy(role = role) } }
        }
    }

    private fun observePendingOperations() {
        viewModelScope.launch {
            pendingOperationRepository.observePendingCount().collect { count ->
                _state.update { it.copy(pendingOperations = count) }
            }
        }
    }

    private fun refreshConnectivity() {
        val isOnline = runCatching { networkChecker.isInternetAvailable() }.getOrDefault(false)
        _state.update { it.copy(isOnline = isOnline) }
    }
}
