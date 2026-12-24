package org.example.travelingapp.ui.navigation

import androidx.lifecycle.ViewModel
import androidx.lifecycle.viewModelScope
import dagger.hilt.android.lifecycle.HiltViewModel
import kotlinx.coroutines.flow.SharingStarted
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.combine
import kotlinx.coroutines.flow.stateIn
import org.example.travelingapp.domain.repositories.OnboardingRepository
import org.example.travelingapp.domain.repositories.SessionRepository
import javax.inject.Inject

@HiltViewModel
class AppStateViewModel @Inject constructor(
    onboardingRepository: OnboardingRepository,
    sessionRepository: SessionRepository,
) : ViewModel() {

    val state: StateFlow<AppUiState> = combine(
        onboardingRepository.isCompleted,
        sessionRepository.role,
    ) { isOnboardingCompleted, role ->
        AppUiState(
            isOnboardingCompleted = isOnboardingCompleted,
            isAdmin = role.equals(ADMIN_ROLE, ignoreCase = true),
        )
    }.stateIn(viewModelScope, SharingStarted.Eagerly, AppUiState())

    private companion object {
        const val ADMIN_ROLE = "Admin"
    }
}
