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
import androidx.compose.ui.test.performTouchInput
import androidx.compose.ui.test.swipeUp
import androidx.test.core.app.ApplicationProvider
import com.example.data.ai.AgentToolCall
import com.example.data.ai.GeminiRestClient
import com.example.data.local.ApiKeyCipher
import com.example.data.local.AppPreferencesState
import com.example.domain.model.ProgrammingLanguage
import com.example.ui.screens.OnboardingScreen
import com.example.ui.screens.ProfileSettingsScreen
import com.example.ui.theme.AetherTutorTheme
import com.example.ui.viewmodel.TutorUiState
import org.json.JSONObject
import org.junit.Assert.assertEquals
import org.junit.Assert.assertTrue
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
                    onFinishOnboarding = { _, _, _, _, _, _, _, _ -> }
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

    @Test
    fun profileSettingsScreen_savesAndClearsGeminiApiKey() {
        var savedKey = ""
        var cleared = false
        composeRule.setContent {
            AetherTutorTheme {
                ProfileSettingsScreen(
                    state = TutorUiState(
                        isLoading = false,
                        preferences = AppPreferencesState(geminiApiKey = "AIzaExistingKey9999")
                    ),
                    onSaveGeminiApiKey = { savedKey = it },
                    onClearGeminiApiKey = { cleared = true },
                    onTestGeminiApiKey = {},
                    onSelectGeminiModel = {},
                    onSetThemeMode = {},
                    onSetFontScale = {},
                    onSetReducedMotion = {},
                    onSetAiProactivity = {},
                    onClearChat = {},
                    onResetAllData = {}
                )
            }
        }

        composeRule.onNodeWithText("Active (AIza••••••••9999)").assertIsDisplayed()
        composeRule.onNodeWithTag("settings_api_key_input").performTextInput("AIzaTestKey123456")
        composeRule.onNodeWithTag("settings_list").performTouchInput {
            swipeUp(startY = height * 0.7f, endY = height * 0.35f)
        }
        composeRule.onNodeWithTag("settings_save_api_key_button").assertIsDisplayed()
        composeRule.onNodeWithTag("settings_save_api_key_button").assertIsEnabled()
        composeRule.onNodeWithTag("settings_save_api_key_button").performClick()
        assertEquals("AIzaTestKey123456", savedKey)

        composeRule.onNodeWithTag("settings_clear_api_key_button").assertIsDisplayed()
        composeRule.onNodeWithTag("settings_clear_api_key_button").performClick()
        assertTrue(cleared)
    }

    @Test
    fun apiKeyCipher_roundTripsValueSafely() {
        val original = "AIzaSyTestRoundTrip9988"
        val encrypted = ApiKeyCipher.encrypt(original)
        assertTrue(encrypted.isNotBlank() && encrypted != original)
        assertEquals(original, ApiKeyCipher.decrypt(encrypted))
    }

    @Test
    fun geminiRestClient_parsesStreamingChunksSkipsThoughtsAndMapsTools() {
        assertEquals("AIzaClean123", GeminiRestClient.sanitizeApiKey("  \"AIzaClean123\" \n"))

        val rawChunk = """
            {
              "candidates": [{
                "content": {
                  "parts": [
                    { "thought": true, "text": "Internal reasoning hidden from user." },
                    { "text": "Voici l'éditeur. " },
                    {
                      "functionCall": {
                        "name": "open_code_editor",
                        "args": {
                          "language": "python",
                          "initial_code": "print(1)",
                          "instructions": "Affiche 1"
                        }
                      }
                    }
                  ]
                }
              }]
            }
        """.trimIndent()

        val parsed = GeminiRestClient.parseStreamChunk(rawChunk)
        assertEquals("Voici l'éditeur. ", parsed.textDelta)
        assertEquals(1, parsed.functionCalls.size)

        val tool = GeminiRestClient.mapFunctionCall(parsed.functionCalls[0].first, parsed.functionCalls[0].second)
        assertTrue(tool is AgentToolCall.OpenCodeEditor)
        val editorTool = tool as AgentToolCall.OpenCodeEditor
        assertEquals(ProgrammingLanguage.PYTHON, editorTool.language)
        assertEquals("print(1)", editorTool.initialCode)

        val notionTool = GeminiRestClient.mapFunctionCall(
            "open_notion",
            JSONObject("""{"notion_id":"python.variables"}""")
        )
        assertEquals(AgentToolCall.OpenNotion("python.variables"), notionTool)
        assertTrue(GeminiRestClient.mapHttpError(403, "{}").contains("403"))
    }
}
