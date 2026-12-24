package org.example.travelingapp.domain.exceptions

/** The API processed the request and rejected it; [message] is meant for the user. */
class RejectedOperationException(override val message: String) : Exception(message)
