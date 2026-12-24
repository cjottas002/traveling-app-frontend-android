package org.example.travelingapp.ui.screens.register

data class RegisterUiState(
    val username: String = "admin",
    val password: String = "Admin123!",
    val confirmPassword: String = "",
    val acceptedTerms: Boolean = false,
) {
    val passwordsMatch: Boolean
        get() = password.isNotBlank() && password == confirmPassword

    val canRegister: Boolean
        get() = username.isNotBlank() &&
            password.length >= MIN_PASSWORD_LENGTH &&
            password == confirmPassword &&
            acceptedTerms

    private companion object {
        const val MIN_PASSWORD_LENGTH = 6
    }
}
