package org.example.travelingapp.ui.model

import android.content.Context
import androidx.annotation.StringRes
import org.example.travelingapp.domain.exceptions.RejectedOperationException

sealed interface UiMessage {
    data class Resource(@param:StringRes val resourceId: Int) : UiMessage

    /** Text already written for the user, such as the validation errors sent by the API. */
    data class Text(val value: String) : UiMessage

    fun resolve(context: Context): String = when (this) {
        is Resource -> context.getString(resourceId)
        is Text -> value
    }
}

fun Throwable.toUiMessage(@StringRes fallbackResourceId: Int): UiMessage {
    return if (this is RejectedOperationException && message.isNotBlank()) {
        UiMessage.Text(message)
    } else {
        UiMessage.Resource(fallbackResourceId)
    }
}
