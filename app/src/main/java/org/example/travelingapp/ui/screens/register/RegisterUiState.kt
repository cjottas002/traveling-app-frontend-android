package org.example.travelingapp.ui.screens.register

import org.example.travelingapp.domain.entities.PasswordPolicy

data class RegisterUiState(
    val username: String = "admin",
    val password: String = "Admin123!",
    val confirmPassword: String = "",
    val acceptedTerms: Boolean = false,
) {
    val passwordsMatch: Boolean
        get() = password.isNotBlank() && password == confirmPassword

    val isPasswordAccepted: Boolean
        get() = PasswordPolicy.accepts(password)

    val canRegister: Boolean
        get() = username.isNotBlank() &&
            isPasswordAccepted &&
            password == confirmPassword &&
            acceptedTerms
}
