package com.example.data.ai

import com.example.domain.model.NotionSectionType
import com.example.domain.model.ProgrammingLanguage
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.flow.Flow
import kotlinx.coroutines.flow.flow
import kotlinx.coroutines.flow.flowOn
import kotlinx.coroutines.withContext
import okhttp3.MediaType.Companion.toMediaType
import okhttp3.OkHttpClient
import okhttp3.Request
import okhttp3.RequestBody.Companion.toRequestBody
import org.json.JSONArray
import org.json.JSONObject
import java.io.BufferedReader
import java.io.IOException
import java.io.InputStreamReader
import java.net.URLEncoder
import java.util.concurrent.TimeUnit

sealed interface ApiKeyTestResult {
    data class Success(val modelName: String) : ApiKeyTestResult
    data class Failure(val messageFr: String) : ApiKeyTestResult
}

data class GeminiParsedChunk(
    val textDelta: String = "",
    val functionCalls: List<Pair<String, JSONObject>> = emptyList(),
    val rawParts: List<JSONObject> = emptyList()
)

class GeminiRestClient(
    private val httpClient: OkHttpClient = OkHttpClient.Builder()
        .connectTimeout(15, TimeUnit.SECONDS)
        .readTimeout(60, TimeUnit.SECONDS)
        .writeTimeout(20, TimeUnit.SECONDS)
        .build()
) {
    private val jsonMediaType = "application/json; charset=utf-8".toMediaType()
    private val baseUrl = "https://generativelanguage.googleapis.com/v1beta/models"

    suspend fun validateApiKey(apiKey: String, modelId: String): ApiKeyTestResult = withContext(Dispatchers.IO) {
        val cleanKey = sanitizeApiKey(apiKey)
        val cleanModel = sanitizeModelId(modelId)
        if (cleanKey.isEmpty()) {
            return@withContext ApiKeyTestResult.Failure("Aucune clé API saisie.")
        }
        val encodedModel = URLEncoder.encode(cleanModel, "UTF-8")
        val request = Request.Builder()
            .url("$baseUrl/$encodedModel")
            .header("x-goog-api-key", cleanKey)
            .get()
            .build()

        try {
            httpClient.newCall(request).execute().use { response ->
                val body = response.body?.string().orEmpty()
                if (response.isSuccessful) {
                    val displayName = runCatching {
                        JSONObject(body).optString("displayName").ifBlank { cleanModel }
                    }.getOrDefault(cleanModel)
                    ApiKeyTestResult.Success(displayName)
                } else {
                    ApiKeyTestResult.Failure(mapHttpError(response.code, body))
                }
            }
        } catch (e: IOException) {
            ApiKeyTestResult.Failure("Erreur réseau lors de la vérification : ${e.localizedMessage ?: "connexion impossible"}")
        }
    }

    fun streamChatWithTools(
        apiKey: String,
        modelId: String,
        systemInstruction: String,
        initialContents: JSONArray
    ): Flow<AiTurnEvent> = flow {
        val cleanKey = sanitizeApiKey(apiKey)
        val cleanModel = sanitizeModelId(modelId)
        val contents = JSONArray(initialContents.toString())

        emit(AiTurnEvent.ToolStatus("Connexion à Gemini ($cleanModel)..."))
        val accumulatedText = StringBuilder()

        // Up to 2 rounds so if the model invokes tools, we feed functionResponse back for final text.
        for (round in 0 until 2) {
            val payload = JSONObject().apply {
                put("systemInstruction", JSONObject().apply {
                    put("parts", JSONArray().put(JSONObject().put("text", systemInstruction)))
                })
                put("contents", contents)
                put("tools", buildToolDeclarations())
                put("generationConfig", JSONObject().apply {
                    put("temperature", 0.5)
                    put("maxOutputTokens", 1400)
                })
            }

            val encodedModel = URLEncoder.encode(cleanModel, "UTF-8")
            val request = Request.Builder()
                .url("$baseUrl/$encodedModel:streamGenerateContent?alt=sse")
                .header("x-goog-api-key", cleanKey)
                .header("Accept", "text/event-stream")
                .post(payload.toString().toRequestBody(jsonMediaType))
                .build()

            val roundToolCalls = mutableListOf<Pair<String, JSONObject>>()
            val modelRawParts = JSONArray()

            httpClient.newCall(request).execute().use { response ->
                if (!response.isSuccessful) {
                    val errBody = response.body?.string().orEmpty()
                    throw IOException(mapHttpError(response.code, errBody))
                }
                val stream = response.body?.byteStream()
                    ?: throw IOException("Réponse vide du serveur Gemini.")

                BufferedReader(InputStreamReader(stream, Charsets.UTF_8)).use { reader ->
                    val dataBuffer = StringBuilder()
                    var line: String?
                    while (reader.readLine().also { line = it } != null) {
                        val current = line ?: continue
                        if (current.startsWith("data:")) {
                            dataBuffer.append(current.removePrefix("data:").trim())
                        } else if (current.isBlank() && dataBuffer.isNotEmpty()) {
                            val rawJson = dataBuffer.toString()
                            dataBuffer.clear()
                            processSseJson(
                                rawJson = rawJson,
                                accumulatedText = accumulatedText,
                                roundToolCalls = roundToolCalls,
                                modelRawParts = modelRawParts,
                                onTextDelta = { updated -> emit(AiTurnEvent.StreamingDelta(updated)) }
                            )
                        }
                    }
                    if (dataBuffer.isNotEmpty()) {
                        processSseJson(
                            rawJson = dataBuffer.toString(),
                            accumulatedText = accumulatedText,
                            roundToolCalls = roundToolCalls,
                            modelRawParts = modelRawParts,
                            onTextDelta = { updated -> emit(AiTurnEvent.StreamingDelta(updated)) }
                        )
                    }
                }
            }

            if (roundToolCalls.isEmpty()) {
                break
            }

            val functionResponses = JSONArray()
            for ((fnName, fnArgs) in roundToolCalls) {
                val mapped = mapFunctionCall(fnName, fnArgs)
                if (mapped != null) {
                    emit(AiTurnEvent.ToolStatus("Action outil : $fnName…"))
                    emit(AiTurnEvent.ToolDispatched(mapped))
                    functionResponses.put(
                        JSONObject().put(
                            "functionResponse",
                            JSONObject().apply {
                                put("name", fnName)
                                put("response", JSONObject().put("status", "executed"))
                            }
                        )
                    )
                } else {
                    functionResponses.put(
                        JSONObject().put(
                            "functionResponse",
                            JSONObject().apply {
                                put("name", fnName)
                                put("response", JSONObject().put("status", "ignored_invalid_args"))
                            }
                        )
                    )
                }
            }

            if (accumulatedText.isNotEmpty()) {
                break
            }

            contents.put(JSONObject().apply {
                put("role", "model")
                put("parts", modelRawParts)
            })
            contents.put(JSONObject().apply {
                put("role", "user")
                put("parts", functionResponses)
            })
        }

        val finalText = if (accumulatedText.isEmpty()) {
            "Action pédagogique effectuée."
        } else {
            accumulatedText.toString().trim()
        }
        emit(
            AiTurnEvent.Completed(
                finalText = finalText,
                renderPayloadJson = null,
                isPlaceholderNotice = false
            )
        )
    }.flowOn(Dispatchers.IO)

    private suspend inline fun processSseJson(
        rawJson: String,
        accumulatedText: StringBuilder,
        roundToolCalls: MutableList<Pair<String, JSONObject>>,
        modelRawParts: JSONArray,
        onTextDelta: (String) -> Unit
    ) {
        if (rawJson == "[DONE]") return
        val parsed = parseStreamChunk(rawJson)
        if (parsed.textDelta.isNotEmpty()) {
            accumulatedText.append(parsed.textDelta)
            onTextDelta(accumulatedText.toString())
        }
        parsed.functionCalls.forEach { roundToolCalls.add(it) }
        parsed.rawParts.forEach { modelRawParts.put(it) }
    }

    suspend fun generateStructuredJson(
        apiKey: String,
        modelId: String,
        systemInstruction: String,
        userPrompt: String
    ): Result<JSONObject> = withContext(Dispatchers.IO) {
        val cleanKey = sanitizeApiKey(apiKey)
        val cleanModel = sanitizeModelId(modelId)
        val encodedModel = URLEncoder.encode(cleanModel, "UTF-8")

        val payload = JSONObject().apply {
            put("systemInstruction", JSONObject().apply {
                put("parts", JSONArray().put(JSONObject().put("text", systemInstruction)))
            })
            put(
                "contents",
                JSONArray().put(
                    JSONObject().apply {
                        put("role", "user")
                        put("parts", JSONArray().put(JSONObject().put("text", userPrompt)))
                    }
                )
            )
            put("generationConfig", JSONObject().apply {
                put("responseMimeType", "application/json")
                put("temperature", 0.3)
            })
        }

        val request = Request.Builder()
            .url("$baseUrl/$encodedModel:generateContent")
            .header("x-goog-api-key", cleanKey)
            .post(payload.toString().toRequestBody(jsonMediaType))
            .build()

        try {
            httpClient.newCall(request).execute().use { response ->
                val rawBody = response.body?.string().orEmpty()
                if (!response.isSuccessful) {
                    return@withContext Result.failure(IOException(mapHttpError(response.code, rawBody)))
                }
                val text = extractFirstText(rawBody)
                    .removePrefix("```json")
                    .removePrefix("```")
                    .removeSuffix("```")
                    .trim()
                Result.success(JSONObject(text))
            }
        } catch (e: Exception) {
            Result.failure(e)
        }
    }

    companion object {
        fun sanitizeApiKey(rawKey: String): String =
            rawKey.trim().trim('"', '\'').trim()

        fun sanitizeModelId(modelId: String): String =
            modelId.trim().removePrefix("models/").ifEmpty { "gemini-2.5-flash" }

        fun parseStreamChunk(rawJson: String): GeminiParsedChunk {
            val root = runCatching { JSONObject(rawJson) }.getOrNull() ?: return GeminiParsedChunk()
            val candidates = root.optJSONArray("candidates") ?: return GeminiParsedChunk()
            if (candidates.length() == 0) return GeminiParsedChunk()
            val content = candidates.optJSONObject(0)?.optJSONObject("content") ?: return GeminiParsedChunk()
            val parts = content.optJSONArray("parts") ?: return GeminiParsedChunk()

            val textBuilder = StringBuilder()
            val calls = mutableListOf<Pair<String, JSONObject>>()
            val rawParts = mutableListOf<JSONObject>()

            for (i in 0 until parts.length()) {
                val part = parts.optJSONObject(i) ?: continue
                rawParts.add(part)
                val isThought = part.optBoolean("thought", false)
                if (!isThought && part.has("text")) {
                    textBuilder.append(part.optString("text"))
                }
                if (part.has("functionCall")) {
                    val fc = part.optJSONObject("functionCall")
                    val name = fc?.optString("name").orEmpty()
                    val args = fc?.optJSONObject("args") ?: JSONObject()
                    if (name.isNotBlank()) {
                        calls.add(name to args)
                    }
                }
            }
            return GeminiParsedChunk(
                textDelta = textBuilder.toString(),
                functionCalls = calls,
                rawParts = rawParts
            )
        }

        fun mapFunctionCall(name: String, args: JSONObject): AgentToolCall? {
            return when (name) {
                "open_notion" -> {
                    val notionId = args.optString("notion_id").trim()
                    if (notionId.isEmpty()) null else AgentToolCall.OpenNotion(notionId)
                }
                "show_quiz" -> {
                    val notionId = args.optString("notion_id").trim()
                    if (notionId.isEmpty()) null else AgentToolCall.ShowQuiz(notionId)
                }
                "open_code_editor" -> {
                    val langRaw = args.optString("language").trim().lowercase()
                    val lang = ProgrammingLanguage.entries.firstOrNull {
                        it.slug == langRaw || it.name.equals(langRaw, ignoreCase = true)
                    } ?: ProgrammingLanguage.PYTHON
                    AgentToolCall.OpenCodeEditor(
                        language = lang,
                        initialCode = args.optString("initial_code"),
                        instructions = args.optString("instructions").ifBlank { "Exercice guidé par le mentor" }
                    )
                }
                "open_html_preview" -> {
                    val html = args.optString("html")
                    if (html.isBlank()) null else AgentToolCall.OpenHtmlPreview(
                        html = html,
                        title = args.optString("title").ifBlank { "Aperçu HTML" }
                    )
                }
                "smart_ui_simplify" -> {
                    val secRaw = args.optString("section_type").trim().uppercase()
                    val sec = NotionSectionType.entries.firstOrNull { it.name == secRaw } ?: NotionSectionType.THEORY
                    AgentToolCall.SmartUiSimplify(sec)
                }
                "inject_diagram" -> {
                    val notionId = args.optString("notion_id").trim()
                    if (notionId.isEmpty()) null else AgentToolCall.InjectDiagram(notionId)
                }
                else -> null
            }
        }

        fun extractFirstText(rawResponseJson: String): String {
            val root = JSONObject(rawResponseJson)
            val candidates = root.optJSONArray("candidates") ?: return ""
            if (candidates.length() == 0) return ""
            val parts = candidates.optJSONObject(0)
                ?.optJSONObject("content")
                ?.optJSONArray("parts") ?: return ""
            val sb = StringBuilder()
            for (i in 0 until parts.length()) {
                val p = parts.optJSONObject(i) ?: continue
                if (!p.optBoolean("thought", false) && p.has("text")) {
                    sb.append(p.optString("text"))
                }
            }
            return sb.toString()
        }

        fun mapHttpError(code: Int, rawBody: String): String {
            val apiMsg = runCatching {
                JSONObject(rawBody).optJSONObject("error")?.optString("message").orEmpty()
            }.getOrDefault("")
            return when (code) {
                400 -> if (apiMsg.contains("API key", ignoreCase = true)) {
                    "Clé API Gemini invalide. Vérifie ta clé dans Paramètres > Clé API Gemini."
                } else {
                    "Requête invalide (400) : ${apiMsg.ifBlank { "vérifie le modèle ou la clé API." }}"
                }
                401, 403 -> "Accès refusé ($code) : ta clé API Gemini est invalide ou n'a pas l'autorisation requise."
                404 -> "Modèle Gemini introuvable (404). Essaie gemini-2.5-flash dans les paramètres."
                429 -> "Quota ou limite de requêtes Gemini atteint (429). Réessaie dans quelques instants."
                in 500..599 -> "Service Gemini temporairement indisponible ($code)."
                else -> "Erreur Gemini ($code) : ${apiMsg.ifBlank { "réessaie plus tard." }}"
            }
        }

        private fun buildToolDeclarations(): JSONArray {
            val declarations = JSONArray()

            declarations.put(JSONObject().apply {
                put("name", "open_notion")
                put("description", "Ouvre une notion précise du programme officiel dans l'application.")
                put("parameters", JSONObject().apply {
                    put("type", "OBJECT")
                    put("properties", JSONObject().apply {
                        put("notion_id", JSONObject().apply {
                            put("type", "STRING")
                            put("description", "Identifiant exact de la notion (ex: python.variables, python.conditions, html.structure).")
                        })
                    })
                    put("required", JSONArray().put("notion_id"))
                })
            })

            declarations.put(JSONObject().apply {
                put("name", "open_code_editor")
                put("description", "Ouvre l'éditeur de code interactif avec un code de départ et une consigne.")
                put("parameters", JSONObject().apply {
                    put("type", "OBJECT")
                    put("properties", JSONObject().apply {
                        put("language", JSONObject().apply {
                            put("type", "STRING")
                            put("description", "python, html_css, javascript ou kotlin")
                        })
                        put("initial_code", JSONObject().put("type", "STRING"))
                        put("instructions", JSONObject().put("type", "STRING"))
                    })
                    put("required", JSONArray().put("language").put("instructions"))
                })
            })

            declarations.put(JSONObject().apply {
                put("name", "open_html_preview")
                put("description", "Ouvre l'aperçu HTML/CSS interactif pour montrer un rendu visuel.")
                put("parameters", JSONObject().apply {
                    put("type", "OBJECT")
                    put("properties", JSONObject().apply {
                        put("html", JSONObject().put("type", "STRING"))
                        put("title", JSONObject().put("type", "STRING"))
                    })
                    put("required", JSONArray().put("html"))
                })
            })

            declarations.put(JSONObject().apply {
                put("name", "show_quiz")
                put("description", "Ouvre le quiz de vérification d'une notion pour tester la compréhension.")
                put("parameters", JSONObject().apply {
                    put("type", "OBJECT")
                    put("properties", JSONObject().apply {
                        put("notion_id", JSONObject().put("type", "STRING"))
                    })
                    put("required", JSONArray().put("notion_id"))
                })
            })

            declarations.put(JSONObject().apply {
                put("name", "smart_ui_simplify")
                put("description", "Simplifie l'affichage d'une section de cours quand l'élève est bloqué.")
                put("parameters", JSONObject().apply {
                    put("type", "OBJECT")
                    put("properties", JSONObject().apply {
                        put("section_type", JSONObject().put("type", "STRING"))
                    })
                })
            })

            declarations.put(JSONObject().apply {
                put("name", "inject_diagram")
                put("description", "Met en avant un schéma explicatif dans la notion en cours.")
                put("parameters", JSONObject().apply {
                    put("type", "OBJECT")
                    put("properties", JSONObject().apply {
                        put("notion_id", JSONObject().put("type", "STRING"))
                    })
                    put("required", JSONArray().put("notion_id"))
                })
            })

            return JSONArray().put(JSONObject().put("functionDeclarations", declarations))
        }
    }
}
