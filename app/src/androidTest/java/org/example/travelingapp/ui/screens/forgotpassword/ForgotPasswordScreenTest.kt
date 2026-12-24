package org.example.travelingapp.ui.screens.forgotpassword

import androidx.compose.ui.test.assertIsDisplayed
import androidx.compose.ui.test.assertIsNotEnabled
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
import org.junit.Before
import org.junit.Rule
import org.junit.Test

class ForgotPasswordScreenTest {

    @get:Rule
    val composeRule = createComposeRule()

    private val sentTitle = InstrumentationRegistry.getInstrumentation().targetContext
        .getString(R.string.forgot_password_sent_title)

    @Before
    fun setUp() = composeRule.setContent {
        TravelingAppTheme { ForgotPasswordScreen(onBack = {}) }
    }

    @Test
    fun submit_needsAnEmail() {
        composeRule.onNodeWithTag(AuthTestTags.FORGOT_PASSWORD_SUBMIT_BUTTON).assertIsNotEnabled()
    }

    @Test
    fun confirmation_disappearsWhenTheEmailChanges() {
        composeRule.onNodeWithTag(AuthTestTags.FORGOT_PASSWORD_EMAIL_FIELD).performTextInput("a@mail.com")
        composeRule.onNodeWithTag(AuthTestTags.FORGOT_PASSWORD_SUBMIT_BUTTON).performScrollTo().performClick()
        composeRule.onNodeWithText(sentTitle, ignoreCase = true).performScrollTo().assertIsDisplayed()

        composeRule.onNodeWithTag(AuthTestTags.FORGOT_PASSWORD_EMAIL_FIELD).performTextInput("b")

        composeRule.onNodeWithText(sentTitle, ignoreCase = true).assertDoesNotExist()
    }
}
