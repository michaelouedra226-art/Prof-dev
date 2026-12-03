package com.example.data.ai

import com.example.data.local.DEFAULT_GEMINI_MODEL
import com.example.domain.curriculum.CurriculumCatalog
import com.example.domain.curriculum.PythonKnowledgeBase
import com.example.domain.engine.CodeExerciseValidator
import com.example.domain.engine.DecisionEngine
import com.example.domain.engine.DecisionIntent
import com.example.domain.engine.ProgressionEngine
import com.example.domain.model.ChatMessageRecord
import com.example.domain.model.ChatSender
import com.example.domain.model.ErrorPatternRecord
import com.example.domain.model.ExerciseSpec
import com.example.domain.model.MasteryLevel
import com.example.domain.model.Notion
import com.example.domain.model.NotionMasteryRecord
import com.example.domain.model.NotionSectionType
import com.example.domain.model.ProgrammingLanguage
import com.example.domain.model.ProjectStatus
import com.example.domain.model.UserLearningProfile
import com.example.domain.model.UserProjectRecord
import kotlinx.coroutines.delay
import kotlinx.coroutines.flow.Flow
import kotlinx.coroutines.flow.flow
import org.json.JSONArray
import org.json.JSONObject

data class AiSessionContext(
    val profile: UserLearningProfile?,
    val currentNotion: Notion?,
    val masteryMap: Map<String, NotionMasteryRecord>,
    val recentErrors: List<ErrorPatternRecord>,
    val recentMessages: List<ChatMessageRecord>,
    val apiKey: String = "",
    val modelId: String = DEFAULT_GEMINI_MODEL
)

sealed interface AgentToolCall {
    data class OpenNotion(val notionId: String, val section: NotionSectionType? = null) : AgentToolCall
    data class OpenCodeEditor(
        val language: ProgrammingLanguage,
        val initialCode: String,
        val instructions: String
    ) : AgentToolCall
    data class OpenHtmlPreview(val html: String, val title: String) : AgentToolCall
    data class ShowQuiz(val notionId: String) : AgentToolCall
    data class SmartUiSimplify(val targetSection: NotionSectionType) : AgentToolCall
    data class InjectDiagram(val notionId: String) : AgentToolCall
}

sealed interface AiTurnEvent {
    data class ToolStatus(val statusMessage: String) : AiTurnEvent
    data class StreamingDelta(val accumulatedText: String) : AiTurnEvent
    data class ToolDispatched(val toolCall: AgentToolCall) : AiTurnEvent
    data class Completed(
        val finalText: String,
        val renderPayloadJson: String? = null,
        val isPlaceholderNotice: Boolean = false
    ) : AiTurnEvent
}

data class AiCodeReviewResult(
    val isValid: Boolean,
    val consoleOutput: String,
    val explanationText: String,
    val suggestedFixCode: String?,
    val detectedErrorType: String?,
    val highlightedLine: Int?,
    val isPlaceholderNotice: Boolean
)

/**
 * Single AI boundary for the entire application.
 * Routes dynamically to live Gemini REST API when the user provides their API key in Settings,
 * or to the deterministic local pedagogical engine when no API key is configured.
 */
interface AiTutorRepository {
    fun streamMentorTurn(userPrompt: String, context: AiSessionContext): Flow<AiTurnEvent>

    suspend fun reviewCode(
        code: String,
        language: ProgrammingLanguage,
        notionId: String?,
        exercise: ExerciseSpec?,
        apiKey: String = "",
        modelId: String = DEFAULT_GEMINI_MODEL
    ): AiCodeReviewResult

    suspend fun proposeGuidedProject(
        profile: UserLearningProfile?,
        masteryMap: Map<String, NotionMasteryRecord>,
        apiKey: String = "",
        modelId: String = DEFAULT_GEMINI_MODEL
    ): UserProjectRecord

    suspend fun testApiKey(apiKey: String, modelId: String): ApiKeyTestResult
}

class HybridAiTutorRepository(
    private val geminiClient: GeminiRestClient = GeminiRestClient()
) : AiTutorRepository {

    override suspend fun testApiKey(apiKey: String, modelId: String): ApiKeyTestResult {
        return geminiClient.validateApiKey(apiKey, modelId)
    }

    override fun streamMentorTurn(userPrompt: String, context: AiSessionContext): Flow<AiTurnEvent> {
        val cleanKey = context.apiKey.trim()
        if (cleanKey.isNotEmpty()) {
            val systemInstruction = buildMentorSystemInstruction(userPrompt, context)
            val contents = buildChatContents(userPrompt, context.recentMessages)
            return geminiClient.streamChatWithTools(
                apiKey = cleanKey,
                modelId = context.modelId,
                systemInstruction = systemInstruction,
                initialContents = contents
            )
        }

        // Deterministic local fallback when no user API key has been configured yet
        return streamLocalFallbackTurn(userPrompt, context)
    }

    override suspend fun reviewCode(
        code: String,
        language: ProgrammingLanguage,
        notionId: String?,
        exercise: ExerciseSpec?,
        apiKey: String,
        modelId: String
    ): AiCodeReviewResult {
        val localResult = if (exercise != null) {
            CodeExerciseValidator.validateExercise(code, exercise)
        } else {
            CodeExerciseValidator.runFreeCode(code, language)
        }

        val cleanKey = apiKey.trim()
        if (cleanKey.isEmpty()) {
            val textbookHint = if (!localResult.isValid && language == ProgrammingLanguage.PYTHON) {
                "\n\n" + PythonKnowledgeBase.formatOfflineTutorExplanation(
                    query = "${localResult.detectedErrorType.orEmpty()} ${localResult.diagnosticMessage} $code",
                    notionId = notionId
                )
            } else {
                ""
            }
            val explanation = if (localResult.isValid) {
                "[Mode local sans clé API]\n${localResult.diagnosticMessage}\n\nBon réflexe : vérifie toujours les cas limites, le nommage snake_case et l'absence d'effets de bord involontaires."
            } else {
                "[Mode local sans clé API]\n${localResult.diagnosticMessage}$textbookHint"
            }
            return AiCodeReviewResult(
                isValid = localResult.isValid,
                consoleOutput = localResult.consoleOutput,
                explanationText = explanation,
                suggestedFixCode = if (!localResult.isValid) exercise?.solutionCode else null,
                detectedErrorType = localResult.detectedErrorType,
                highlightedLine = localResult.highlightedLine,
                isPlaceholderNotice = true
            )
        }

        val pythonGuidance = if (language == ProgrammingLanguage.PYTHON) {
            "\n\n" + PythonKnowledgeBase.formatContextForGemini(
                query = "$code ${exercise?.statement.orEmpty()} ${localResult.diagnosticMessage}",
                notionId = notionId
            )
        } else {
            ""
        }

        val systemInstruction = """
            Tu es un mentor de programmation bienveillant et exigeant en français.
            Analyse le code soumis par l'apprenant. Ne donne pas toute la solution d'emblée si une piste suffit, sauf si le code est déjà juste.
            $pythonGuidance
            Réponds UNIQUEMENT en JSON valide avec les champs :
            {
              "is_valid": boolean,
              "explanation_fr": string,
              "error_type": string or null,
              "highlighted_line": number or null
            }
        """.trimIndent()

        val prompt = buildString {
            appendLine("Langage : ${language.displayName}")
            if (exercise != null) {
                appendLine("Exercice : ${exercise.title}")
                appendLine("Consigne : ${exercise.statement}")
            }
            appendLine("Résultat du validateur statique local : isValid=${localResult.isValid}, diagnostic=${localResult.diagnosticMessage}")
            appendLine("Code de l'apprenant :")
            appendLine("```")
            appendLine(code)
            appendLine("```")
        }

        val aiResponse = geminiClient.generateStructuredJson(cleanKey, modelId, systemInstruction, prompt)
        return aiResponse.fold(
            onSuccess = { json ->
                val aiValid = if (exercise != null) {
                    localResult.isValid && json.optBoolean("is_valid", localResult.isValid)
                } else {
                    json.optBoolean("is_valid", localResult.isValid)
                }
                val explanation = json.optString("explanation_fr").ifBlank { localResult.diagnosticMessage }
                val line = if (json.has("highlighted_line") && !json.isNull("highlighted_line")) {
                    json.optInt("highlighted_line").takeIf { it > 0 }
                } else {
                    localResult.highlightedLine
                }
                val errType = json.optString("error_type").takeIf { it.isNotBlank() && it != "null" }
                    ?: localResult.detectedErrorType

                AiCodeReviewResult(
                    isValid = aiValid,
                    consoleOutput = localResult.consoleOutput,
                    explanationText = explanation,
                    suggestedFixCode = if (!aiValid) exercise?.solutionCode else null,
                    detectedErrorType = errType,
                    highlightedLine = line,
                    isPlaceholderNotice = false
                )
            },
            onFailure = { err ->
                AiCodeReviewResult(
                    isValid = localResult.isValid,
                    consoleOutput = localResult.consoleOutput,
                    explanationText = "${localResult.diagnosticMessage}\n\n[Revue Gemini indisponible : ${err.localizedMessage ?: "erreur réseau"}]",
                    suggestedFixCode = if (!localResult.isValid) exercise?.solutionCode else null,
                    detectedErrorType = localResult.detectedErrorType,
                    highlightedLine = localResult.highlightedLine,
                    isPlaceholderNotice = false
                )
            }
        )
    }

    override suspend fun proposeGuidedProject(
        profile: UserLearningProfile?,
        masteryMap: Map<String, NotionMasteryRecord>,
        apiKey: String,
        modelId: String
    ): UserProjectRecord {
        val cleanKey = apiKey.trim()
        val focusCourseId = profile?.focusLanguageId?.takeIf { it.isNotBlank() } ?: "python"
        val course = CurriculumCatalog.getCourse(focusCourseId) ?: CurriculumCatalog.courses.first()

        if (cleanKey.isNotEmpty()) {
            val masteredTitles = CurriculumCatalog.allNotions
                .filter { ProgressionEngine.getMasteryLevel(it.id, masteryMap).allowsProgression() }
                .joinToString(", ") { it.title }
                .ifBlank { "Aucune notion encore validée (niveau débutant)" }

            val pythonProjectNotes = if (course.language == ProgrammingLanguage.PYTHON) {
                "\nAppuie-toi sur la pédagogie Python (Think Python 2e, Python for Everybody, OpenStax) : noms snake_case, docstrings, gestion propre des entrées/collections (ex. histogrammes .get(), try/except, compréhensions ou classes selon le niveau)."
            } else {
                ""
            }

            val systemInstruction = """
                Tu crées un mini-projet pratique et réaliste en français pour un élève développeur.$pythonProjectNotes
                Réponds UNIQUEMENT en JSON valide :
                {
                  "title": string,
                  "description": string,
                  "starter_code": string,
                  "checklist_items": [string, string, string],
                  "mentor_notes": string
                }
            """.trimIndent()

            val prompt = """
                Langage cible : ${course.language.displayName} (${course.language.slug})
                Élève : ${profile?.displayName ?: "Apprenant"}, niveau ${profile?.evaluatedLevel ?: "Débutant"}, objectif : ${profile?.primaryGoal ?: "Progresser"}
                Notions déjà maîtrisées : $masteredTitles
                Propose un mini-projet adapté à son niveau exact avec 3 étapes de checklist claires et un code de départ propre.
            """.trimIndent()

            val json = geminiClient.generateStructuredJson(cleanKey, modelId, systemInstruction, prompt)
                .getOrThrow()

            val checklistArray = json.optJSONArray("checklist_items") ?: JSONArray()
            val checklist = buildList {
                for (i in 0 until checklistArray.length()) {
                    val item = checklistArray.optString(i).trim()
                    if (item.isNotEmpty()) add(item)
                }
            }.ifEmpty {
                listOf("Lire la structure de départ", "Compléter la logique demandée", "Tester et relire le code")
            }

            return UserProjectRecord(
                title = json.optString("title").ifBlank { "Mini-projet ${course.language.displayName}" },
                description = json.optString("description").ifBlank { "Projet personnalisé généré par ton mentor." },
                language = course.language,
                code = json.optString("starter_code"),
                checklistItems = checklist,
                completedChecklistIndices = emptySet(),
                status = ProjectStatus.NOT_STARTED,
                aiReviewNotes = json.optString("mentor_notes").ifBlank { "Projet personnalisé créé selon ta progression." }
            )
        }

        // Local curriculum fallback when no API key is set
        return when (course.language) {
            ProgrammingLanguage.HTML_CSS -> UserProjectRecord(
                title = "Carte de visite interactive",
                description = "Construis une carte de profil sémantique HTML5 + Flexbox avec bouton d'action et espacements maîtrisés.",
                language = ProgrammingLanguage.HTML_CSS,
                code = "<main style='font-family:sans-serif;padding:20px;border-radius:16px;background:#FFF0E6;'>\n  <h1>Mon Profil</h1>\n  <p>Développeur en progression.</p>\n</main>",
                checklistItems = listOf(
                    "Structurer avec <main>, <h1> et <p>",
                    "Ajouter du padding et des coins arrondis",
                    "Vérifier l'aperçu HTML en direct"
                ),
                completedChecklistIndices = emptySet(),
                status = ProjectStatus.NOT_STARTED,
                aiReviewNotes = "Projet hors-ligne basé sur le parcours HTML & CSS. Ajoute ta clé API Gemini dans Profil pour des projets sur mesure."
            )
            ProgrammingLanguage.JAVASCRIPT -> UserProjectRecord(
                title = "Calculateur de budget ES6",
                description = "Utilise const, les fonctions fléchées et template literals pour calculer un reste à vivre.",
                language = ProgrammingLanguage.JAVASCRIPT,
                code = "const revenu = 1800;\nconst charges = 950;\nconst disponible = (r, c) => r - c;\nconsole.log(`Reste : \${disponible(revenu, charges)} €`);",
                checklistItems = listOf(
                    "Déclarer les montants avec const",
                    "Écrire une fonction fléchée de calcul",
                    "Afficher le résultat formaté dans la console"
                ),
                completedChecklistIndices = emptySet(),
                status = ProjectStatus.NOT_STARTED,
                aiReviewNotes = "Projet hors-ligne basé sur le parcours JavaScript."
            )
            ProgrammingLanguage.KOTLIN -> UserProjectRecord(
                title = "Modèle de tâche Null-Safe",
                description = "Crée une data class Kotlin et protège les champs optionnels avec ?:.",
                language = ProgrammingLanguage.KOTLIN,
                code = "val titre: String = \"Apprendre Kotlin\"\nval note: String? = null\nprintln(note ?: \"Sans note\")",
                checklistItems = listOf(
                    "Utiliser val pour les propriétés immuables",
                    "Gérer un champ nullable avec ?:",
                    "Tester l'affichage dans la console"
                ),
                completedChecklistIndices = emptySet(),
                status = ProjectStatus.NOT_STARTED,
                aiReviewNotes = "Projet hors-ligne basé sur le parcours Kotlin."
            )
            ProgrammingLanguage.PYTHON -> UserProjectRecord(
                title = "Gestionnaire de progression Python",
                description = "Combine variables, conditions et fonctions pour évaluer une série d'exercices.",
                language = ProgrammingLanguage.PYTHON,
                code = "score = 16\ndef evaluer(note):\n    if note >= 14:\n        return \"Maîtrisé\"\n    return \"À consolider\"\n\nprint(evaluer(score))",
                checklistItems = listOf(
                    "Déclarer une variable de score",
                    "Créer une fonction avec return",
                    "Gérer le branchement conditionnel if"
                ),
                completedChecklistIndices = emptySet(),
                status = ProjectStatus.NOT_STARTED,
                aiReviewNotes = "Projet hors-ligne basé sur le parcours Python."
            )
        }
    }

    private fun streamLocalFallbackTurn(userPrompt: String, context: AiSessionContext): Flow<AiTurnEvent> = flow {
        val notion = context.currentNotion
        val mastery = notion?.let { ProgressionEngine.getMasteryLevel(it.id, context.masteryMap) } ?: MasteryLevel.UNSEEN
        val plan = DecisionEngine.decideForMessage(
            userMessage = userPrompt,
            currentNotion = notion,
            masteryLevel = mastery,
            recentErrors = context.recentErrors,
            profile = context.profile
        )

        emit(AiTurnEvent.ToolStatus("Analyse locale du contexte pédagogique..."))
        delay(100)

        val responseBuilder = StringBuilder()
        responseBuilder.append("[Mode local — ajoute ta clé API Gemini dans Profil pour l'IA en direct]\n\n")
        responseBuilder.append(plan.mentorIntroMessage).append("\n\n")

        var renderJson: String? = null

        when (plan.intent) {
            DecisionIntent.SIMPLIFY_AND_VISUALIZE -> {
                if (notion != null) {
                    emit(AiTurnEvent.ToolDispatched(AgentToolCall.SmartUiSimplify(NotionSectionType.THEORY)))
                    val simplified = notion.sections.firstOrNull { it.type == NotionSectionType.THEORY }?.simplifiedMarkdown
                        ?: notion.sections.firstOrNull { it.type == NotionSectionType.INTRODUCTION }?.simplifiedMarkdown
                        ?: notion.description
                    responseBuilder.append("Version simplifiée pour **${notion.title}** :\n$simplified\n\n")
                    val diagram = notion.sections.mapNotNull { it.diagram }.firstOrNull()
                    if (diagram != null) {
                        emit(AiTurnEvent.ToolDispatched(AgentToolCall.InjectDiagram(notion.id)))
                        renderJson = buildDiagramPayloadJson(diagram.title, diagram.altDescription)
                        responseBuilder.append("J'ai également mis en avant le schéma visuel (« ${diagram.title} »).")
                    }
                } else {
                    val recommended = ProgressionEngine.recommendNextNotion(context.profile, context.masteryMap)
                    responseBuilder.append("Je te propose de reprendre sur la notion **${recommended.title}** étape par étape.")
                }
            }
            DecisionIntent.OPEN_QUIZ_CHECK -> {
                if (notion != null) {
                    emit(AiTurnEvent.ToolDispatched(AgentToolCall.ShowQuiz(notion.id)))
                    responseBuilder.append("J'ouvre la section Quiz de **${notion.title}** pour valider ta compréhension.")
                }
            }
            DecisionIntent.OPEN_CODE_PRACTICE, DecisionIntent.SLOW_DOWN_AND_SUPPORT, DecisionIntent.ACCELERATE_WITH_CHALLENGE -> {
                val targetNotion = notion ?: ProgressionEngine.recommendNextNotion(context.profile, context.masteryMap)
                val exercise = targetNotion.sections.mapNotNull { it.exercise }.firstOrNull()
                if (exercise != null) {
                    emit(
                        AiTurnEvent.ToolDispatched(
                            AgentToolCall.OpenCodeEditor(
                                language = exercise.language,
                                initialCode = exercise.starterCode,
                                instructions = exercise.statement
                            )
                        )
                    )
                    responseBuilder.append("J'ai ouvert l'éditeur avec l'exercice « ${exercise.title} ».\nConsigne : ${exercise.statement}")
                }
            }
            DecisionIntent.UNLOCK_OR_GUIDE -> {
                val nextNotion = ProgressionEngine.recommendNextNotion(context.profile, context.masteryMap)
                emit(AiTurnEvent.ToolDispatched(AgentToolCall.OpenNotion(nextNotion.id)))
                responseBuilder.append("Voici la prochaine étape recommandée dans ton parcours : **${nextNotion.title}**.")
            }
            DecisionIntent.ANSWER_QUESTION -> {
                val wantsPython = isPythonContext(userPrompt, context)
                if (wantsPython) {
                    val kbAnswer = PythonKnowledgeBase.formatOfflineTutorExplanation(
                        query = userPrompt,
                        notionId = notion?.id,
                        recentErrors = context.recentErrors
                    )
                    responseBuilder.append(kbAnswer)
                } else if (notion != null) {
                    val theory = notion.sections.firstOrNull { it.type == NotionSectionType.THEORY }?.bodyMarkdown
                    val mistakes = notion.sections.firstOrNull { it.type == NotionSectionType.COMMON_MISTAKES }?.bulletPoints?.firstOrNull()
                    responseBuilder.append("Sur **${notion.title}** :\n")
                    if (!theory.isNullOrBlank()) {
                        responseBuilder.append(theory.take(260))
                        if (theory.length > 260) responseBuilder.append("…")
                    }
                    if (!mistakes.isNullOrBlank()) {
                        responseBuilder.append("\n\nPoint de vigilance : $mistakes")
                    }
                } else {
                    val firstCourse = CurriculumCatalog.courses.first()
                    responseBuilder.append("Pose-moi une question précise sur Python, HTML/CSS, JavaScript ou Kotlin, ou ouvre une notion dans **${firstCourse.title}**.")
                }
            }
        }

        val fullText = responseBuilder.toString()
        val words = fullText.split(" ")
        val acc = StringBuilder()
        for (i in words.indices) {
            if (i > 0) acc.append(" ")
            acc.append(words[i])
            if (i % 6 == 0 || i == words.lastIndex) {
                emit(AiTurnEvent.StreamingDelta(acc.toString()))
                delay(20)
            }
        }

        emit(
            AiTurnEvent.Completed(
                finalText = fullText,
                renderPayloadJson = renderJson,
                isPlaceholderNotice = true
            )
        )
    }

    private fun isPythonContext(userPrompt: String, context: AiSessionContext): Boolean {
        val p = userPrompt.lowercase()
        val explicitOther = p.contains("html") || p.contains("css") || p.contains("flexbox") ||
            p.contains("javascript") || p.contains("kotlin")
        if (explicitOther) return false
        return context.currentNotion?.language == ProgrammingLanguage.PYTHON ||
            context.profile?.focusLanguageId == "python" ||
            p.contains("python") || p.contains("def ") || p.contains("tuple") ||
            p.contains("dict") || p.contains("regex") || p.contains("pandas") ||
            p.contains("numpy") || p.contains("except") || p.contains("f-string")
    }

    private fun buildMentorSystemInstruction(userPrompt: String, context: AiSessionContext): String {
        val profile = context.profile
        val catalogSummary = CurriculumCatalog.allNotions.joinToString("\n") { n ->
            val level = ProgressionEngine.getMasteryLevel(n.id, context.masteryMap)
            "- ${n.id} (${n.title}, ${n.language.displayName}) : ${level.labelFr}"
        }
        val activeErrors = context.recentErrors.filter { !it.resolved }
            .joinToString("\n") { "- ${it.notionId} (${it.frequency}x) : ${it.description}" }
            .ifBlank { "Aucun blocage actif." }
        val activeNotionText = context.currentNotion?.let { n ->
            val theory = n.sections.firstOrNull { it.type == NotionSectionType.THEORY }?.bodyMarkdown.orEmpty()
            "Notion active : ${n.id} — ${n.title}\nRésumé théorique : ${theory.take(500)}"
        } ?: "Aucune notion ouverte actuellement."

        val pythonKnowledgeSection = if (isPythonContext(userPrompt, context)) {
            "\n\n" + PythonKnowledgeBase.formatContextForGemini(
                query = userPrompt,
                notionId = context.currentNotion?.id,
                recentErrors = context.recentErrors
            )
        } else {
            ""
        }

        return """
            Tu es Aether, un professeur personnel d'informatique exigeant, structuré et bienveillant. Tu réponds toujours en français clair et concis.
            Pédagogie stricte : enseigne étape par étape, vérifie la compréhension avec un quiz ou un exercice, ne passe jamais à la notion suivante si les prérequis ne sont pas au moins au niveau Compétent.
            Lorsque c'est pertinent (ouvrir une notion, lancer un exercice dans l'éditeur, simplifier une section, afficher un quiz ou un aperçu HTML), utilise les outils déclarés (Function Calling).

            Profil de l'élève :
            - Prénom : ${profile?.displayName ?: "Apprenant"}
            - Niveau : ${profile?.evaluatedLevel ?: "Débutant"}
            - Style préféré : ${profile?.learningStyle?.labelFr ?: "Mixte"}
            - Rythme : ${profile?.preferredPace?.labelFr ?: "Moyen"}
            - Objectif : ${profile?.primaryGoal ?: "Apprendre à programmer"}

            $activeNotionText

            Progression du programme officiel :
            $catalogSummary

            Erreurs récentes à surveiller :
            $activeErrors$pythonKnowledgeSection
        """.trimIndent()
    }

    private fun buildChatContents(userPrompt: String, recentMessages: List<ChatMessageRecord>): JSONArray {
        // Merge consecutive same-role messages so Gemini always receives cleanly alternating user/model turns
        val mergedTurns = mutableListOf<Pair<String, StringBuilder>>()

        fun appendTurn(role: String, text: String) {
            val clean = text.trim()
            if (clean.isEmpty()) return
            if (mergedTurns.isEmpty() && role == "model") {
                return
            }
            val last = mergedTurns.lastOrNull()
            if (last != null && last.first == role) {
                last.second.append("\n\n").append(clean)
            } else {
                mergedTurns.add(role to StringBuilder(clean))
            }
        }

        recentMessages.takeLast(6).forEach { msg ->
            val role = if (msg.sender == ChatSender.USER) "user" else "model"
            appendTurn(role, msg.text)
        }
        appendTurn("user", userPrompt)

        val contents = JSONArray()
        mergedTurns.forEach { (role, sb) ->
            contents.put(
                JSONObject().apply {
                    put("role", role)
                    put("parts", JSONArray().put(JSONObject().put("text", sb.toString())))
                }
            )
        }
        return contents
    }

    private fun buildDiagramPayloadJson(title: String, description: String): String {
        val safeTitle = title.replace("\"", "'")
        val safeDesc = description.replace("\"", "'")
        return """{"type":"diagram","title":"$safeTitle","description":"$safeDesc"}"""
    }
}
