package org.example.travelingapp.data.local

import org.junit.Assert.assertFalse
import org.junit.Assert.assertNotEquals
import org.junit.Assert.assertTrue
import org.junit.Test

class PasswordHasherTest {

    @Test
    fun `verify accepts only the password that was hashed`() {
        val stored = PasswordHasher.hash("Admin123!")

        assertTrue(PasswordHasher.verify("Admin123!", stored))
        assertFalse(PasswordHasher.verify("admin123!", stored))
    }

    @Test
    fun `hash does not contain the password and changes every time`() {
        val first = PasswordHasher.hash("Admin123!")
        val second = PasswordHasher.hash("Admin123!")

        assertNotEquals(first, second)
        assertFalse(first.contains("Admin123!"))
    }

    @Test
    fun `verify rejects stored values with another format`() {
        assertFalse(PasswordHasher.verify("Admin123!", "Admin123!"))
        assertFalse(PasswordHasher.verify("Admin123!", "many:c2FsdA==:aGFzaA=="))
    }
}
