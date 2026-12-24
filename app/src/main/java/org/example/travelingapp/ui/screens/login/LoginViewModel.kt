package org.example.travelingapp.ui.screens.login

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
import org.example.travelingapp.R
import org.example.travelingapp.domain.entities.LoginCredentials
import org.example.travelingapp.domain.entities.Session
import org.example.travelingapp.domain.usecases.LoginUseCase
import org.example.travelingapp.domain.usecases.RefreshOnlineTokenUseCase
import org.example.travelingapp.ui.model.UiMessage
import org.example.travelingapp.ui.model.toUiMessage
import javax.inject.Inject

@HiltViewModel
class LoginViewModel @Inject constructor(
    private val login: LoginUseCase,
    private val refreshOnlineToken: RefreshOnlineTokenUseCase,
) : ViewModel() {

    private val _state = MutableStateFlow(LoginUiState())
    val state: StateFlow<LoginUiState> = _state.asStateFlow()

    private val _events = MutableSharedFlow<LoginUiEvent>(extraBufferCapacity = 1)
    val events: SharedFlow<LoginUiEvent> = _events.asSharedFlow()

    fun onUsernameChange(value: String) = _state.update { it.copy(username = value) }
    fun onPasswordChange(value: String) = _state.update { it.copy(password = value) }

    fun submit() {
        val current = _state.value
        if (!current.canLogin) {
            _events.tryEmit(LoginUiEvent.Error(UiMessage.Resource(R.string.register_error_empty_fields)))
            return
        }

        val credentials = LoginCredentials(current.username, current.password)
        viewModelScope.launch {
            runCatching { login(credentials) }
                .onSuccess { session -> onLoggedIn(session, credentials) }
                .onFailure { _events.tryEmit(LoginUiEvent.Error(it.toUiMessage(R.string.login_failed))) }
        }
    }

    /** An offline login lets the user in at once and gets the API token in the background. */
    private suspend fun onLoggedIn(session: Session, credentials: LoginCredentials) {
        _events.tryEmit(LoginUiEvent.LoggedIn)
        if (session.isOffline) runCatching { refreshOnlineToken(credentials) }
    }
}
