package org.example.travelingapp.domain.exceptions

/** The operation needs a token issued by the API and the current session has none. */
class OfflineSessionException : Exception("Online session required")
