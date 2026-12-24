package org.example.travelingapp.ui.screens.destinationdetail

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
import org.example.travelingapp.domain.entities.Destination
import org.example.travelingapp.domain.entities.DestinationDraft
import org.example.travelingapp.domain.exceptions.OfflineSessionException
import org.example.travelingapp.domain.usecases.DeleteDestinationUseCase
import org.example.travelingapp.domain.usecases.GetLocalDestinationUseCase
import org.example.travelingapp.domain.usecases.GetRemoteDestinationUseCase
import org.example.travelingapp.domain.usecases.UpdateDestinationUseCase
import org.example.travelingapp.ui.model.UiMessage
import org.example.travelingapp.ui.model.toUiMessage
import javax.inject.Inject

@HiltViewModel
class DestinationDetailViewModel @Inject constructor(
    private val getLocalDestination: GetLocalDestinationUseCase,
    private val getRemoteDestination: GetRemoteDestinationUseCase,
    private val updateDestination: UpdateDestinationUseCase,
    private val deleteDestination: DeleteDestinationUseCase,
) : ViewModel() {

    private val _state = MutableStateFlow(DestinationDetailUiState())
    val state: StateFlow<DestinationDetailUiState> = _state.asStateFlow()

    private val _events = MutableSharedFlow<DestinationDetailUiEvent>(extraBufferCapacity = 1)
    val events: SharedFlow<DestinationDetailUiEvent> = _events.asSharedFlow()

    private var destinationId: String? = null

    fun loadIfNeeded(id: String) {
        if (destinationId == id) return
        destinationId = id
        load(id)
    }

    fun onDraftChange(draft: DestinationDraft) = _state.update { it.copy(draft = draft) }

    fun startEdit() = _state.update { it.copy(isEditing = true) }

    fun cancelEdit() {
        _state.update { it.copy(isEditing = false) }
        destinationId?.let(::load)
    }

    fun save() {
        val id = destinationId ?: return
        val draft = _state.value.draft
        if (!draft.isValid) return
        viewModelScope.launch {
            runCatching { updateDestination(id, draft) }
                .onSuccess { _events.tryEmit(DestinationDetailUiEvent.Saved) }
                .onFailure { emitError(it, R.string.edit_destination_offline, R.string.edit_destination_error) }
        }
    }

    fun delete() {
        val id = destinationId ?: return
        viewModelScope.launch {
            runCatching { deleteDestination(id) }
                .onSuccess { _events.tryEmit(DestinationDetailUiEvent.Deleted) }
                .onFailure { emitError(it, R.string.delete_destination_offline, R.string.delete_destination_error) }
        }
    }

    /** Shows the stored destination at once and refreshes it from the API when possible. */
    private fun load(id: String) {
        _state.update { it.copy(isLoading = true) }
        viewModelScope.launch {
            getLocalDestination(id)?.let(::show)
            runCatching { getRemoteDestination(id) }.getOrNull()?.let(::show)
            _state.update { it.copy(isLoading = false) }
        }
    }

    /** Ignored while editing, so that a late answer of the API does not replace what the user is typing. */
    private fun show(destination: Destination) = _state.update {
        if (it.isEditing) return@update it
        it.copy(
            draft = DestinationDraft(
                name = destination.name,
                description = destination.description,
                country = destination.country,
                imageUrl = destination.imageUrl,
                category = destination.category,
            ),
        )
    }

    private fun emitError(error: Throwable, @StringRes offline: Int, @StringRes fallback: Int) {
        val message = if (error is OfflineSessionException) UiMessage.Resource(offline) else error.toUiMessage(fallback)
        _events.tryEmit(DestinationDetailUiEvent.Error(message))
    }
}
