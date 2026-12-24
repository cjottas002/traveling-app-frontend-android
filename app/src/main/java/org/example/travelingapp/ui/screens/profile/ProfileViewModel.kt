package org.example.travelingapp.ui.screens.profile

import androidx.lifecycle.ViewModel
import androidx.lifecycle.viewModelScope
import dagger.hilt.android.lifecycle.HiltViewModel
import kotlinx.coroutines.flow.MutableSharedFlow
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.SharedFlow
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.asSharedFlow
import kotlinx.coroutines.flow.asStateFlow
import kotlinx.coroutines.flow.update
import kotlinx.coroutines.launch
import org.example.travelingapp.domain.repositories.NetworkChecker
import org.example.travelingapp.domain.repositories.PendingOperationRepository
import org.example.travelingapp.domain.repositories.SessionRepository
import org.example.travelingapp.domain.usecases.LogoutUseCase
import javax.inject.Inject

@HiltViewModel
class ProfileViewModel @Inject constructor(
    private val sessionRepository: SessionRepository,
    private val pendingOperationRepository: PendingOperationRepository,
    private val networkChecker: NetworkChecker,
    private val logout: LogoutUseCase,
) : ViewModel() {

    private val _state = MutableStateFlow(ProfileUiState())
    val state: StateFlow<ProfileUiState> = _state.asStateFlow()

    private val _events = MutableSharedFlow<ProfileUiEvent>(extraBufferCapacity = 1)
    val events: SharedFlow<ProfileUiEvent> = _events.asSharedFlow()

    init {
        observeSession()
        observePendingOperations()
        observeConnection()
    }

    fun onLogout() {
        viewModelScope.launch {
            logout()
            _events.tryEmit(ProfileUiEvent.LoggedOut)
        }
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

    private fun observeConnection() {
        viewModelScope.launch {
            networkChecker.observeConnection().collect { isOnline -> _state.update { it.copy(isOnline = isOnline) } }
        }
    }
}
