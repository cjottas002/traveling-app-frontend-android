package org.example.travelingapp.ui.screens.createdestination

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
import org.example.travelingapp.domain.entities.DestinationDraft
import org.example.travelingapp.domain.exceptions.OfflineSessionException
import org.example.travelingapp.domain.usecases.CreateDestinationUseCase
import org.example.travelingapp.ui.model.UiMessage
import org.example.travelingapp.ui.model.toUiMessage
import javax.inject.Inject

@HiltViewModel
class CreateDestinationViewModel @Inject constructor(
    private val createDestination: CreateDestinationUseCase,
) : ViewModel() {

    private val _state = MutableStateFlow(CreateDestinationUiState())
    val state: StateFlow<CreateDestinationUiState> = _state.asStateFlow()

    private val _events = MutableSharedFlow<CreateDestinationUiEvent>(extraBufferCapacity = 1)
    val events: SharedFlow<CreateDestinationUiEvent> = _events.asSharedFlow()

    fun onDraftChange(draft: DestinationDraft) = _state.update { it.copy(draft = draft) }

    fun submit() {
        val current = _state.value
        if (current.isSaving) return

        _state.update { it.copy(isSaving = true) }
        viewModelScope.launch {
            runCatching { createDestination(current.draft) }
                .onSuccess { _events.tryEmit(CreateDestinationUiEvent.Created) }
                .onFailure { _events.tryEmit(CreateDestinationUiEvent.Error(errorMessage(it))) }
            _state.update { it.copy(isSaving = false) }
        }
    }

    private fun errorMessage(error: Throwable): UiMessage = when (error) {
        is OfflineSessionException -> UiMessage.Resource(R.string.create_destination_offline)
        else -> error.toUiMessage(R.string.create_destination_error)
    }
}
