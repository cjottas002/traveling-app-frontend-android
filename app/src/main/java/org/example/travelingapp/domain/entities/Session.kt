package org.example.travelingapp.domain.entities

data class Session(
    val token: String,
    val username: String,
    val role: String? = null,
) {
    val isOffline: Boolean
        get() = token == OFFLINE_TOKEN

    companion object {
        /** Placeholder stored after an offline login, until the API issues a real token. */
        const val OFFLINE_TOKEN = "offline-session"
    }
}
