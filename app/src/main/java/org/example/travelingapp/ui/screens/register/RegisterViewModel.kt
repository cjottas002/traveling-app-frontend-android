package org.example.travelingapp.ui.screens.register

import androidx.annotation.StringRes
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
import org.example.travelingapp.domain.usecases.RegisterUseCase
import org.example.travelingapp.ui.model.UiMessage
import org.example.travelingapp.ui.model.toUiMessage
import javax.inject.Inject

@HiltViewModel
class RegisterViewModel @Inject constructor(
    private val register: RegisterUseCase,
) : ViewModel() {

    private val _state = MutableStateFlow(RegisterUiState())
    val state: StateFlow<RegisterUiState> = _state.asStateFlow()

    private val _events = MutableSharedFlow<RegisterUiEvent>(extraBufferCapacity = 1)
    val events: SharedFlow<RegisterUiEvent> = _events.asSharedFlow()

    fun onUsernameChange(value: String) = _state.update { it.copy(username = value) }
    fun onPasswordChange(value: String) = _state.update { it.copy(password = value) }
    fun onConfirmPasswordChange(value: String) = _state.update { it.copy(confirmPassword = value) }
    fun onTermsChange(accepted: Boolean) = _state.update { it.copy(acceptedTerms = accepted) }

    fun submit() {
        val current = _state.value
        validationError(current)?.let { error ->
            _events.tryEmit(RegisterUiEvent.Error(UiMessage.Resource(error)))
            return
        }

        viewModelScope.launch {
            runCatching { register(LoginCredentials(current.username, current.password)) }
                .onSuccess { _events.tryEmit(RegisterUiEvent.Registered) }
                .onFailure { _events.tryEmit(RegisterUiEvent.Error(it.toUiMessage(R.string.register_failed))) }
        }
    }

    @StringRes
    private fun validationError(state: RegisterUiState): Int? = when {
        state.username.isBlank() || state.password.isBlank() -> R.string.register_error_empty_fields
        state.password != state.confirmPassword -> R.string.register_error_passwords_dont_match
        else -> null
    }
}
