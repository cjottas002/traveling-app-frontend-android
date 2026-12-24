package org.example.travelingapp.domain.entities

import org.junit.Assert.assertFalse
import org.junit.Assert.assertTrue
import org.junit.Test

class PasswordPolicyTest {

    @Test
    fun `accepts eight characters with upper case, lower case and a number`() {
        assertTrue(PasswordPolicy.accepts("Admin123"))
    }

    @Test
    fun `rejects passwords the API would reject`() {
        listOf("Admin12", "admin123", "ADMIN123", "Administrador").forEach { password ->
            assertFalse(password, PasswordPolicy.accepts(password))
        }
    }
}
