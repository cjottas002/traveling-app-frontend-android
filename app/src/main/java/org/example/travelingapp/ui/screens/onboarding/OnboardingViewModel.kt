package org.example.travelingapp.ui.screens.onboarding

import androidx.lifecycle.ViewModel
import androidx.lifecycle.viewModelScope
import dagger.hilt.android.lifecycle.HiltViewModel
import kotlinx.coroutines.flow.MutableSharedFlow
import kotlinx.coroutines.flow.SharedFlow
import kotlinx.coroutines.flow.asSharedFlow
import kotlinx.coroutines.launch
import org.example.travelingapp.domain.repositories.OnboardingRepository
import javax.inject.Inject

@HiltViewModel
class OnboardingViewModel @Inject constructor(
    private val onboardingRepository: OnboardingRepository,
) : ViewModel() {

    private val _events = MutableSharedFlow<OnboardingUiEvent>(extraBufferCapacity = 1)
    val events: SharedFlow<OnboardingUiEvent> = _events.asSharedFlow()

    fun complete() {
        viewModelScope.launch {
            onboardingRepository.complete()
            _events.tryEmit(OnboardingUiEvent.Completed)
        }
    }
}
