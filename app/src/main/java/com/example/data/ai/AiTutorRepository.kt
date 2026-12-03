package com.example.data.ai

import com.example.domain.curriculum.CurriculumCatalog
import com.example.domain.engine.CodeExerciseValidator
import com.example.domain.engine.DecisionEngine
import com.example.domain.engine.DecisionIntent
import com.example.domain.engine.ProgressionEngine
import com.example.domain.model.ChatMessageRecord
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

data class AiSessionContext(
    val profile: UserLearningProfile?,
    val currentNotion: Notion?,
    val masteryMap: Map<String, NotionMasteryRecord>,
    val recentErrors: List<ErrorPatternRecord>,
    val recentMessages: List<ChatMessageRecord>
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
 * Single AI boundary for the entire application (AI Operating System).
 * When Firebase AI Logic is enabled, a FirebaseAiLogicRepository implementation
 * swaps in behind this interface without touching ViewModels or UI.
 */
interface AiTutorRepository {
    val isCloudAiConnected: Boolean

    fun streamMentorTurn(userPrompt: String, context: AiSessionContext): Flow<AiTurnEvent>

    suspend fun reviewCode(
        code: String,
        language: ProgrammingLanguage,
        notionId: String?,
        exercise: ExerciseSpec?
    ): AiCodeReviewResult

    suspend fun proposeGuidedProject(
        profile: UserLearningProfile?,
        masteryMap: Map<String, NotionMasteryRecord>
    ): UserProjectRecord
}

/**
 * Placeholder implementation used when Firebase setup is declined.
 * Returns clearly labeled sample mentor responses derived from validated local
 * curriculum & DecisionEngine, while never using direct REST keys or fake user data.
 */
class FirebaseRequiredPlaceholderAiRepository : AiTutorRepository {
    override val isCloudAiConnected: Boolean = false

    override fun streamMentorTurn(userPrompt: String, context: AiSessionContext): Flow<AiTurnEvent> = flow {
        val notion = context.currentNotion
        val mastery = notion?.let { ProgressionEngine.getMasteryLevel(it.id, context.masteryMap) } ?: MasteryLevel.UNSEEN
        val plan = DecisionEngine.decideForMessage(
            userMessage = userPrompt,
            currentNotion = notion,
            masteryLevel = mastery,
            recentErrors = context.recentErrors,
            profile = context.profile
        )

        emit(AiTurnEvent.ToolStatus("Analyse du contexte pédagogique..."))
        delay(120)

        val responseBuilder = StringBuilder()
        responseBuilder.append("[Réponse d'exemple — IA Gemini inactive sans Firebase]\n\n")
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
                        responseBuilder.append("J'ai également ajouté un schéma visuel (« ${diagram.title} ») pour clarifier la mécanique.")
                    }
                } else {
                    val recommended = ProgressionEngine.recommendNextNotion(context.profile, context.masteryMap)
                    responseBuilder.append("Je te propose de reprendre sur la notion **${recommended.title}** avec une approche progressive.")
                }
            }
            DecisionIntent.OPEN_QUIZ_CHECK -> {
                if (notion != null) {
                    emit(AiTurnEvent.ToolDispatched(AgentToolCall.ShowQuiz(notion.id)))
                    responseBuilder.append("J'ouvre la section Quiz de **${notion.title}** pour valider ta compréhension avant de débloquer la suite.")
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
                if (notion != null) {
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
        // Progressive reveal for smooth streaming UI feedback
        val words = fullText.split(" ")
        val acc = StringBuilder()
        for (i in words.indices) {
            if (i > 0) acc.append(" ")
            acc.append(words[i])
            if (i % 6 == 0 || i == words.lastIndex) {
                emit(AiTurnEvent.StreamingDelta(acc.toString()))
                delay(24)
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

    override suspend fun reviewCode(
        code: String,
        language: ProgrammingLanguage,
        notionId: String?,
        exercise: ExerciseSpec?
    ): AiCodeReviewResult {
        val result = if (exercise != null) {
            CodeExerciseValidator.validateExercise(code, exercise)
        } else {
            CodeExerciseValidator.runFreeCode(code, language)
        }

        val prefix = "[Analyse locale d'exemple — IA Gemini inactive sans Firebase]\n"
        val explanation = if (result.isValid) {
            "$prefix${result.diagnosticMessage}\n\nBon réflexe : vérifie toujours les cas limites et garde des noms explicites."
        } else {
            "$prefix${result.diagnosticMessage}"
        }

        return AiCodeReviewResult(
            isValid = result.isValid,
            consoleOutput = result.consoleOutput,
            explanationText = explanation,
            suggestedFixCode = if (!result.isValid) exercise?.solutionCode else null,
            detectedErrorType = result.detectedErrorType,
            highlightedLine = result.highlightedLine,
            isPlaceholderNotice = true
        )
    }

    override suspend fun proposeGuidedProject(
        profile: UserLearningProfile?,
        masteryMap: Map<String, NotionMasteryRecord>
    ): UserProjectRecord {
        val focusCourseId = profile?.focusLanguageId?.takeIf { it.isNotBlank() } ?: "python"
        val course = CurriculumCatalog.getCourse(focusCourseId) ?: CurriculumCatalog.courses.first()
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
                aiReviewNotes = "Projet proposé selon ton parcours HTML & CSS (aperçu local actif ; revue Gemini avancée requiert Firebase)."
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
                aiReviewNotes = "Projet proposé selon ton parcours JavaScript."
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
                aiReviewNotes = "Projet proposé selon ton parcours Kotlin."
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
                aiReviewNotes = "Projet proposé selon ton parcours Python."
            )
        }
    }

    private fun buildDiagramPayloadJson(title: String, description: String): String {
        val safeTitle = title.replace("\"", "'")
        val safeDesc = description.replace("\"", "'")
        return """{"type":"diagram","title":"$safeTitle","description":"$safeDesc"}"""
    }
}
