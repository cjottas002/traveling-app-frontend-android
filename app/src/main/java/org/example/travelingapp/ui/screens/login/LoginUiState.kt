package org.example.travelingapp.ui.screens.login

data class LoginUiState(
    val username: String = "admin",
    val password: String = "Admin123!",
) {
    val canLogin: Boolean
        get() = username.isNotBlank() && password.isNotBlank()
}
