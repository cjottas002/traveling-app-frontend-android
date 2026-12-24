package org.example.travelingapp.ui.screens.login

import io.mockk.coEvery
import io.mockk.coVerify
import io.mockk.mockk
import kotlinx.coroutines.test.runTest
import org.example.travelingapp.R
import org.example.travelingapp.domain.entities.LoginCredentials
import org.example.travelingapp.domain.entities.Session
import org.example.travelingapp.domain.exceptions.RejectedOperationException
import org.example.travelingapp.domain.usecases.LoginUseCase
import org.example.travelingapp.support.MainDispatcherRule
import org.example.travelingapp.support.collectEmissions
import org.example.travelingapp.ui.model.UiMessage
import org.junit.Assert.assertEquals
import org.junit.Assert.assertFalse
import org.junit.Assert.assertTrue
import org.junit.Rule
import org.junit.Test

class LoginViewModelTest {

    @get:Rule
    val mainDispatcherRule = MainDispatcherRule()

    private val login = mockk<LoginUseCase>()
    private val viewModel = LoginViewModel(login)
    private val credentials = LoginCredentials("admin", "Admin123!")

    @Test
    fun `username and password have development defaults`() {
        assertEquals(LoginUiState("admin", "Admin123!"), viewModel.state.value)
        assertTrue(viewModel.state.value.canLogin)
    }

    @Test
    fun `canLogin is true when both fields are not blank`() {
        viewModel.onUsernameChange("user")
        viewModel.onPasswordChange("pass")

        assertEquals(LoginUiState("user", "pass"), viewModel.state.value)
        assertTrue(viewModel.state.value.canLogin)
    }

    @Test
    fun `canLogin is false when username is blank`() {
        viewModel.onUsernameChange("")

        assertFalse(viewModel.state.value.canLogin)
    }

    @Test
    fun `canLogin is false when password is blank`() {
        viewModel.onPasswordChange("")

        assertFalse(viewModel.state.value.canLogin)
    }

    @Test
    fun `submit reports an error and does not log in when fields are blank`() = runTest {
        val events = collectEmissions(viewModel.events)
        viewModel.onUsernameChange("")

        viewModel.submit()

        assertEquals(listOf(error(R.string.register_error_empty_fields)), events)
        coVerify(exactly = 0) { login(any()) }
    }

    @Test
    fun `submit logs in with the typed credentials`() = runTest {
        val events = collectEmissions(viewModel.events)
        coEvery { login(credentials) } returns Session("jwt", "admin")

        viewModel.submit()

        assertEquals(listOf(LoginUiEvent.LoggedIn), events)
    }

    @Test
    fun `submit shows the generic message when the connection fails`() = runTest {
        val events = collectEmissions(viewModel.events)
        coEvery { login(credentials) } throws RuntimeException("Network error")

        viewModel.submit()

        assertEquals(listOf(error(R.string.login_failed)), events)
    }

    @Test
    fun `submit shows the message of the API when it rejects the credentials`() = runTest {
        val events = collectEmissions(viewModel.events)
        coEvery { login(credentials) } throws RejectedOperationException("Wrong password")

        viewModel.submit()

        assertEquals(listOf(LoginUiEvent.Error(UiMessage.Text("Wrong password"))), events)
    }

    private fun error(resourceId: Int) = LoginUiEvent.Error(UiMessage.Resource(resourceId))
}
