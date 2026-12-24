package org.example.travelingapp.ui.screens.login

import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.setValue
import androidx.compose.ui.test.assertIsEnabled
import androidx.compose.ui.test.assertIsNotEnabled
import androidx.compose.ui.test.junit4.v2.createComposeRule
import androidx.compose.ui.test.onNodeWithTag
import androidx.compose.ui.test.performClick
import androidx.compose.ui.test.performScrollTo
import androidx.compose.ui.test.performTextInput
import org.example.travelingapp.ui.testtags.AuthTestTags
import org.example.travelingapp.ui.theme.TravelingAppTheme
import org.junit.Assert.assertEquals
import org.junit.Before
import org.junit.Rule
import org.junit.Test

class LoginContentTest {

    @get:Rule
    val composeRule = createComposeRule()

    private var state by mutableStateOf(LoginUiState(username = "", password = ""))
    private var logins = 0
    private var registrations = 0

    @Before
    fun setUp() = composeRule.setContent {
        TravelingAppTheme {
            LoginContent(
                state = state,
                onUsernameChanged = { state = state.copy(username = it) },
                onPasswordChanged = { state = state.copy(password = it) },
                onLoginClicked = { logins++ },
                onForgotPasswordClicked = {},
                onCreateAccountClicked = { registrations++ }
            )
        }
    }

    @Test
    fun submit_isEnabledOnlyWithBothFields() {
        composeRule.onNodeWithTag(AuthTestTags.LOGIN_SUBMIT_BUTTON).assertIsNotEnabled()

        composeRule.onNodeWithTag(AuthTestTags.LOGIN_USERNAME_FIELD).performTextInput("admin")
        composeRule.onNodeWithTag(AuthTestTags.LOGIN_SUBMIT_BUTTON).assertIsNotEnabled()

        composeRule.onNodeWithTag(AuthTestTags.LOGIN_PASSWORD_FIELD).performTextInput("Admin123!")
        composeRule.onNodeWithTag(AuthTestTags.LOGIN_SUBMIT_BUTTON).assertIsEnabled()
            .performScrollTo().performClick()

        composeRule.runOnIdle {
            assertEquals(LoginUiState("admin", "Admin123!"), state)
            assertEquals(1, logins)
        }
    }

    @Test
    fun createAccount_opensTheRegistration() {
        composeRule.onNodeWithTag(AuthTestTags.LOGIN_CREATE_ACCOUNT_ACTION).performScrollTo().performClick()

        composeRule.runOnIdle { assertEquals(1, registrations) }
    }
}
