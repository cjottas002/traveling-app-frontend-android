package org.example.travelingapp.domain.entities

/** The rules the API applies to the password of a new user. */
object PasswordPolicy {
    private const val MIN_LENGTH = 8

    fun accepts(password: String): Boolean =
        password.length >= MIN_LENGTH &&
            password.any { it in 'A'..'Z' } &&
            password.any { it in 'a'..'z' } &&
            password.any { it in '0'..'9' }
}
