package org.example.travelingapp.ui.screens.register

import io.mockk.coEvery
import io.mockk.coVerify
import io.mockk.mockk
import kotlinx.coroutines.test.runTest
import org.example.travelingapp.R
import org.example.travelingapp.domain.entities.LoginCredentials
import org.example.travelingapp.domain.exceptions.RejectedOperationException
import org.example.travelingapp.domain.usecases.RegisterUseCase
import org.example.travelingapp.support.MainDispatcherRule
import org.example.travelingapp.support.collectEmissions
import org.example.travelingapp.ui.model.UiMessage
import org.junit.Assert.assertEquals
import org.junit.Assert.assertFalse
import org.junit.Assert.assertTrue
import org.junit.Rule
import org.junit.Test

class RegisterViewModelTest {

    @get:Rule
    val mainDispatcherRule = MainDispatcherRule()

    private val register = mockk<RegisterUseCase>(relaxed = true)
    private val viewModel = RegisterViewModel(register)

    @Test
    fun `canRegister is true when all conditions are met`() {
        fillForm()

        assertTrue(viewModel.state.value.canRegister)
        assertTrue(viewModel.state.value.passwordsMatch)
    }

    @Test
    fun `canRegister is false when terms are not accepted`() {
        fillForm(terms = false)

        assertFalse(viewModel.state.value.canRegister)
    }

    @Test
    fun `canRegister is false when passwords do not match`() {
        fillForm(confirm = "different")

        assertFalse(viewModel.state.value.canRegister)
        assertFalse(viewModel.state.value.passwordsMatch)
    }

    @Test
    fun `canRegister is false when the API would reject the password`() {
        fillForm(password = "password1", confirm = "password1")

        assertFalse(viewModel.state.value.canRegister)
    }

    @Test
    fun `submit reports blank fields`() = runTest {
        val events = collectEmissions(viewModel.events)
        fillForm(username = "")

        viewModel.submit()

        assertEquals(listOf(error(R.string.register_error_empty_fields)), events)
    }

    @Test
    fun `submit reports passwords that do not match`() = runTest {
        val events = collectEmissions(viewModel.events)
        fillForm(confirm = "Different!")

        viewModel.submit()

        assertEquals(listOf(error(R.string.register_error_passwords_dont_match)), events)
        coVerify(exactly = 0) { register(any()) }
    }

    @Test
    fun `submit registers the user`() = runTest {
        val events = collectEmissions(viewModel.events)
        fillForm()

        viewModel.submit()

        assertEquals(listOf(RegisterUiEvent.Registered), events)
        coVerify { register(LoginCredentials("user", "Pass123!")) }
    }

    @Test
    fun `submit shows the message of the API when it rejects the user`() = runTest {
        val events = collectEmissions(viewModel.events)
        coEvery { register(any()) } throws RejectedOperationException("Already registered")
        fillForm()

        viewModel.submit()

        assertEquals(listOf(RegisterUiEvent.Error(UiMessage.Text("Already registered"))), events)
    }

    @Test
    fun `submit shows the generic message when the connection fails`() = runTest {
        val events = collectEmissions(viewModel.events)
        coEvery { register(any()) } throws RuntimeException("timeout")
        fillForm()

        viewModel.submit()

        assertEquals(listOf(error(R.string.register_failed)), events)
    }

    private fun fillForm(
        username: String = "user",
        password: String = "Pass123!",
        confirm: String = "Pass123!",
        terms: Boolean = true,
    ) {
        viewModel.onUsernameChange(username)
        viewModel.onPasswordChange(password)
        viewModel.onConfirmPasswordChange(confirm)
        viewModel.onTermsChange(terms)
    }

    private fun error(resourceId: Int) = RegisterUiEvent.Error(UiMessage.Resource(resourceId))
}
