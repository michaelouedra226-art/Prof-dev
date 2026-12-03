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
import com.example.data.ai.AiSessionContext
import com.example.data.ai.AiTurnEvent
import com.example.data.ai.GeminiRestClient
import com.example.data.ai.HybridAiTutorRepository
import com.example.data.local.ApiKeyCipher
import com.example.data.local.AppPreferencesState
import com.example.domain.curriculum.CurriculumCatalog
import com.example.domain.model.ChatMessageRecord
import com.example.domain.model.ChatSender
import com.example.domain.model.ProgrammingLanguage
import com.example.domain.model.UserLearningProfile
import com.example.ui.screens.OnboardingScreen
import com.example.ui.screens.ProfileSettingsScreen
import com.example.ui.theme.AetherTutorTheme
import com.example.ui.viewmodel.TutorUiState
import kotlinx.coroutines.CoroutineScope
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.SupervisorJob
import kotlinx.coroutines.cancel
import kotlinx.coroutines.launch
import okhttp3.MediaType.Companion.toMediaType
import okhttp3.OkHttpClient
import okhttp3.Protocol
import okhttp3.Response
import okhttp3.ResponseBody.Companion.toResponseBody
import okio.Buffer
import org.json.JSONObject
import org.junit.Assert.assertEquals
import org.junit.Assert.assertNull
import org.junit.Assert.assertTrue
import org.robolectric.shadows.ShadowLooper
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

    @Test
    fun streamMentorTurn_collectedOnMainDispatcher_noFlowInvariantViolationAndUsesPythonTraining() {
        var capturedRequestJson = ""
        val ssePayload = buildString {
            appendLine("""data: {"candidates":[{"content":{"parts":[{"text":"Explication "}]}}]}""")
            appendLine()
            appendLine("""data: {"candidates":[{"content":{"parts":[{"text":"claire."}]}}]}""")
            appendLine()
        }

        val fakeClient = OkHttpClient.Builder()
            .addInterceptor { chain ->
                val req = chain.request()
                val buf = Buffer()
                req.body?.writeTo(buf)
                capturedRequestJson = buf.readUtf8()
                Response.Builder()
                    .request(req)
                    .protocol(Protocol.HTTP_1_1)
                    .code(200)
                    .message("OK")
                    .body(ssePayload.toResponseBody("text/event-stream".toMediaType()))
                    .build()
            }
            .build()

        val repo = HybridAiTutorRepository(GeminiRestClient(fakeClient))
        val events = mutableListOf<AiTurnEvent>()
        var failure: Throwable? = null
        var finished = false
        val scope = CoroutineScope(SupervisorJob() + Dispatchers.Main.immediate)

        try {
            scope.launch {
                try {
                    repo.streamMentorTurn(
                        userPrompt = "Je n'ai pas compris, explique autrement",
                        context = AiSessionContext(
                            profile = UserLearningProfile(
                                displayName = "Amina",
                                focusLanguageId = "python",
                                onboardingCompleted = true
                            ),
                            currentNotion = CurriculumCatalog.getNotion("python.lists"),
                            masteryMap = emptyMap(),
                            recentErrors = emptyList(),
                            recentMessages = listOf(
                                ChatMessageRecord(sender = ChatSender.USER, text = "Message précédent sans réponse"),
                                ChatMessageRecord(sender = ChatSender.USER, text = "Autre tentative")
                            ),
                            apiKey = "AIzaFakeTestKeyForUnitTest",
                            modelId = "gemini-2.5-flash"
                        )
                    ).collect { events.add(it) }
                } catch (t: Throwable) {
                    failure = t
                } finally {
                    finished = true
                }
            }

            val deadline = System.currentTimeMillis() + 5_000L
            while (!finished && System.currentTimeMillis() < deadline) {
                ShadowLooper.idleMainLooper()
                Thread.sleep(20)
            }
        } finally {
            scope.cancel()
        }

        assertTrue("Collection should finish promptly", finished)
        assertNull("Unexpected error during Flow collection: ${failure?.message}", failure)
        assertTrue(events.any { it is AiTurnEvent.ToolStatus })
        assertTrue(events.any { it is AiTurnEvent.StreamingDelta })
        val completed = events.filterIsInstance<AiTurnEvent.Completed>().single()
        assertEquals("Explication claire.", completed.finalText)

        // Verify Python textbook context was injected & consecutive user messages were cleanly merged
        assertTrue(capturedRequestJson.contains("Think Python"))
        assertTrue(capturedRequestJson.contains("Python for Everybody"))
        assertTrue(capturedRequestJson.contains("OpenStax"))
        val payloadObj = JSONObject(capturedRequestJson)
        val contents = payloadObj.getJSONArray("contents")
        assertEquals(1, contents.length())
        assertEquals("user", contents.getJSONObject(0).getString("role"))
    }
}
