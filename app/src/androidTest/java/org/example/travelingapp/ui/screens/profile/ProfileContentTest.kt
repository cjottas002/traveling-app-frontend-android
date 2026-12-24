package org.example.travelingapp.ui.screens.profile

import androidx.compose.ui.test.hasScrollAction
import androidx.compose.ui.test.hasText
import androidx.compose.ui.test.junit4.createComposeRule
import androidx.compose.ui.test.onNodeWithText
import androidx.compose.ui.test.performClick
import androidx.compose.ui.test.performScrollToNode
import androidx.test.platform.app.InstrumentationRegistry
import org.example.travelingapp.R
import org.example.travelingapp.ui.theme.TravelingAppTheme
import org.junit.Assert.assertEquals
import org.junit.Rule
import org.junit.Test

class ProfileContentTest {

    @get:Rule
    val composeRule = createComposeRule()

    @Test
    fun logoutButton_closesTheSession() {
        val label = InstrumentationRegistry.getInstrumentation().targetContext.getString(R.string.profile_logout)
        var logouts = 0
        composeRule.setContent {
            TravelingAppTheme { ProfileContent(state = ProfileUiState(username = "admin"), onLogout = { logouts++ }) }
        }

        composeRule.onNode(hasScrollAction()).performScrollToNode(hasText(label))
        composeRule.onNodeWithText(label).performClick()

        composeRule.runOnIdle { assertEquals(1, logouts) }
    }
}
