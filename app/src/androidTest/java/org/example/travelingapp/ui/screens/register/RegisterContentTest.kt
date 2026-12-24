package org.example.travelingapp.ui.screens.register

import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.setValue
import androidx.compose.ui.test.assertIsDisplayed
import androidx.compose.ui.test.assertIsEnabled
import androidx.compose.ui.test.assertIsNotEnabled
import androidx.compose.ui.test.isToggleable
import androidx.compose.ui.test.junit4.v2.createComposeRule
import androidx.compose.ui.test.onNodeWithTag
import androidx.compose.ui.test.onNodeWithText
import androidx.compose.ui.test.performClick
import androidx.compose.ui.test.performScrollTo
import androidx.compose.ui.test.performTextInput
import androidx.test.platform.app.InstrumentationRegistry
import org.example.travelingapp.R
import org.example.travelingapp.ui.testtags.AuthTestTags
import org.example.travelingapp.ui.theme.TravelingAppTheme
import org.junit.Assert.assertEquals
import org.junit.Before
import org.junit.Rule
import org.junit.Test

class RegisterContentTest {

    @get:Rule
    val composeRule = createComposeRule()

    private val mismatch = InstrumentationRegistry.getInstrumentation().targetContext
        .getString(R.string.passwords_dont_match)
    private var state by mutableStateOf(RegisterUiState(username = "", password = ""))
    private var registrations = 0

    @Before
    fun setUp() = composeRule.setContent {
        TravelingAppTheme {
            RegisterContent(
                state = state,
                onBackClicked = {},
                onUsernameChanged = { state = state.copy(username = it) },
                onPasswordChanged = { state = state.copy(password = it) },
                onConfirmPasswordChanged = { state = state.copy(confirmPassword = it) },
                onTermsChanged = { state = state.copy(acceptedTerms = it) },
                onRegisterClicked = { registrations++ },
                onNavigateToLogin = {}
            )
        }
    }

    @Test
    fun submit_isEnabledWhenTheFormIsCompleteAndTermsAreAccepted() {
        fillForm(confirmPassword = "Pass123!")
        composeRule.onNodeWithText(mismatch).assertDoesNotExist()
        composeRule.onNodeWithTag(AuthTestTags.REGISTER_SUBMIT_BUTTON).assertIsNotEnabled()

        composeRule.onNode(isToggleable()).performScrollTo().performClick()

        composeRule.onNodeWithTag(AuthTestTags.REGISTER_SUBMIT_BUTTON).assertIsEnabled()
            .performScrollTo().performClick()
        composeRule.runOnIdle { assertEquals(1, registrations) }
    }

    @Test
    fun differentPasswords_showAWarning() {
        fillForm(confirmPassword = "Other")

        composeRule.onNodeWithText(mismatch).performScrollTo().assertIsDisplayed()
    }

    private fun fillForm(confirmPassword: String) {
        composeRule.onNodeWithTag(AuthTestTags.REGISTER_NAME_FIELD).performTextInput("user")
        composeRule.onNodeWithTag(AuthTestTags.REGISTER_PASSWORD_FIELD).performTextInput("Pass123!")
        composeRule.onNodeWithTag(AuthTestTags.REGISTER_CONFIRM_PASSWORD_FIELD).performTextInput(confirmPassword)
    }
}
