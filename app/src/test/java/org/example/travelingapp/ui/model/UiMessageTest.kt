package org.example.travelingapp.ui.model

import android.content.Context
import io.mockk.every
import io.mockk.mockk
import org.example.travelingapp.domain.exceptions.RejectedOperationException
import org.junit.Assert.assertEquals
import org.junit.Test

class UiMessageTest {

    private val context = mockk<Context> { every { getString(7) } returns "Translated" }

    @Test
    fun `resolves resources with the context and texts as they are`() {
        assertEquals("Translated", UiMessage.Resource(7).resolve(context))
        assertEquals("From the API", UiMessage.Text("From the API").resolve(context))
    }

    @Test
    fun `shows the reason given by the API`() {
        assertEquals(UiMessage.Text("Taken"), RejectedOperationException("Taken").toUiMessage(7))
    }

    @Test
    fun `uses the fallback when there is no reason for the user`() {
        assertEquals(UiMessage.Resource(7), RejectedOperationException("").toUiMessage(7))
        assertEquals(UiMessage.Resource(7), RuntimeException("java.net.SocketException").toUiMessage(7))
    }
}
