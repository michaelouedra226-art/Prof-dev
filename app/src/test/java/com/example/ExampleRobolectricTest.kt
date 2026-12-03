package com.example

import android.content.Context
import androidx.compose.ui.test.assertIsDisplayed
import androidx.compose.ui.test.assertIsEnabled
import androidx.compose.ui.test.assertIsNotEnabled
import androidx.compose.ui.test.junit4.createComposeRule
import androidx.compose.ui.test.onNodeWithTag
import androidx.compose.ui.test.onNodeWithText
import androidx.compose.ui.test.performClick
import androidx.compose.ui.test.performScrollTo
import androidx.compose.ui.test.performTextInput
import androidx.test.core.app.ApplicationProvider
import com.example.ui.screens.OnboardingScreen
import com.example.ui.theme.AetherTutorTheme
import org.junit.Assert.assertEquals
import org.junit.Rule
import org.junit.Test
import org.junit.runner.RunWith
import org.robolectric.RobolectricTestRunner
import org.robolectric.annotation.Config

@RunWith(RobolectricTestRunner::class)
@Config(sdk = [36])
class ExampleRobolectricTest {

    @get:Rule
    val composeRule = createComposeRule()

    @Test
    fun readStringFromContext_returnsAetherTutor() {
        val context = ApplicationProvider.getApplicationContext<Context>()
        val appName = context.getString(R.string.app_name)
        assertEquals("Aether Tutor", appName)
    }

    @Test
    fun onboardingScreen_validatesNameAndAdvancesToStep2() {
        composeRule.setContent {
            AetherTutorTheme {
                OnboardingScreen(
                    isCloudAiConnected = false,
                    onFinishOnboarding = { _, _, _, _, _, _, _ -> }
                )
            }
        }
        composeRule.onNodeWithTag("onboarding_name_input").assertIsDisplayed()
        composeRule.onNodeWithTag("onboarding_goal_input").assertIsDisplayed()
        composeRule.onNodeWithTag("onboarding_next_0").assertExists()
        composeRule.onNodeWithTag("onboarding_next_0").assertIsNotEnabled()

        composeRule.onNodeWithTag("onboarding_name_input").performTextInput("Amina")
        composeRule.onNodeWithTag("onboarding_next_0").assertIsEnabled()
        composeRule.onNodeWithTag("onboarding_next_0").performScrollTo()
        composeRule.onNodeWithTag("onboarding_next_0").performClick()

        composeRule.onNodeWithText("Parlons de ta façon d'apprendre").assertIsDisplayed()
    }
}
