package org.example.travelingapp.data.remote.dto

import com.google.gson.Gson
import org.junit.Assert.assertEquals
import org.junit.Assert.assertFalse
import org.junit.Assert.assertNull
import org.junit.Assert.assertTrue
import org.junit.Test

class FrameworkResponseTest {

    private val gson = Gson()

    @Test
    fun `success depends on the errors when the API does not send it`() {
        assertTrue(LoginResponse(data = LoginDto("u-1", "jwt")).success)
        assertFalse(LoginResponse(errors = listOf(ValidationError(listOf("Password"), "Wrong"))).success)
    }

    @Test
    fun `reads the errors with the names used by the API`() {
        val json = """
            {"data":null,"count":0,"errors":[{"memberNames":["Username"],"errorMessage":"Taken"}],"success":false}
        """

        val response = gson.fromJson(json, RegisterResponse::class.java)

        assertFalse(response.success)
        assertNull(response.data)
        assertEquals(listOf(ValidationError(listOf("Username"), "Taken")), response.errors)
    }

    @Test
    fun `an empty body is an empty and successful list`() {
        val response = gson.fromJson("{}", DestinationListResponse::class.java)

        assertTrue(response.success)
        assertTrue(response.data.isEmpty())
        assertEquals(0, response.count)
    }
}
