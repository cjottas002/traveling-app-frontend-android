package org.example.travelingapp.ui.screens.profile

data class ProfileUiState(
    val username: String? = null,
    val role: String? = null,
    val pendingOperations: Int = 0,
    val isOnline: Boolean = true,
) {
    val syncState: ProfileSyncState
        get() = when {
            !isOnline -> ProfileSyncState.Offline
            pendingOperations > 0 -> ProfileSyncState.Pending
            else -> ProfileSyncState.Synced
        }
}
