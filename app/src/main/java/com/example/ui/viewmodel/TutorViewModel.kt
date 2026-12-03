package com.example.ui.viewmodel

import android.app.Application
import androidx.lifecycle.AndroidViewModel
import androidx.lifecycle.viewModelScope
import com.example.data.ai.AgentToolCall
import com.example.data.ai.AiCodeReviewResult
import com.example.data.ai.AiSessionContext
import com.example.data.ai.AiTurnEvent
import com.example.data.ai.AiTutorRepository
import com.example.data.ai.ApiKeyTestResult
import com.example.data.ai.GeminiRestClient
import com.example.data.ai.HybridAiTutorRepository
import com.example.data.local.AetherDatabase
import com.example.data.local.AppPreferences
import com.example.data.local.AppPreferencesState
import com.example.data.local.CodeSnapshotEntity
import com.example.data.local.TutorRepository
import com.example.domain.curriculum.CurriculumCatalog
import com.example.domain.engine.CodeExerciseValidator
import com.example.domain.engine.ProgressionEngine
import com.example.domain.engine.ProgressionGateResult
import com.example.domain.model.ChatMessageRecord
import com.example.domain.model.ChatSender
import com.example.domain.model.ErrorPatternRecord
import com.example.domain.model.ExerciseSpec
import com.example.domain.model.LearningPace
import com.example.domain.model.LearningStyle
import com.example.domain.model.MasteryLevel
import com.example.domain.model.NoteRecord
import com.example.domain.model.Notion
import com.example.domain.model.NotionMasteryRecord
import com.example.domain.model.NotionSectionType
import com.example.domain.model.ProgrammingLanguage
import com.example.domain.model.ProjectStatus
import com.example.domain.model.QuizQuestionSpec
import com.example.domain.model.UserLearningProfile
import com.example.domain.model.UserProjectRecord
import com.example.ui.render.SmartUiState
import com.example.ui.theme.ThemeMode
import kotlinx.coroutines.CancellationException
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.SharingStarted
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.combine
import kotlinx.coroutines.flow.stateIn
import kotlinx.coroutines.flow.update
import kotlinx.coroutines.launch

enum class MainDestination(val route: String, val labelFr: String) {
    HOME("home", "Aujourd'hui"),
    PATHS("paths", "Parcours"),
    PROJECTS("projects", "Projets"),
    CHAT("chat", "Mentor"),
    PROFILE("profile", "Paramètres")
}

sealed interface ApiKeyTestUiState {
    data object Idle : ApiKeyTestUiState
    data object Testing : ApiKeyTestUiState
    data class Success(val message: String) : ApiKeyTestUiState
    data class Error(val message: String) : ApiKeyTestUiState
}

data class CodeLabState(
    val isOpen: Boolean = false,
    val language: ProgrammingLanguage = ProgrammingLanguage.PYTHON,
    val code: String = "",
    val instructions: String = "",
    val consoleOutput: String = "",
    val reviewFeedback: String = "",
    val highlightedLine: Int? = null,
    val isValid: Boolean? = null,
    val contextKey: String = "standalone"
)

data class QuizAttemptFeedback(
    val selectedIndex: Int,
    val isCorrect: Boolean,
    val explanation: String
)

data class TutorUiState(
    val isLoading: Boolean = true,
    val profile: UserLearningProfile? = null,
    val preferences: AppPreferencesState = AppPreferencesState(),
    val masteryMap: Map<String, NotionMasteryRecord> = emptyMap(),
    val errorPatterns: List<ErrorPatternRecord> = emptyList(),
    val projects: List<UserProjectRecord> = emptyList(),
    val notes: List<NoteRecord> = emptyList(),
    val chatMessages: List<ChatMessageRecord> = emptyList(),
    val recommendedNotion: Notion = CurriculumCatalog.allNotions.first(),
    val globalMasteryRatio: Float = 0f,
    val activeNotionId: String? = null,
    val smartUiState: SmartUiState = SmartUiState(),
    val exerciseCodeById: Map<String, String> = emptyMap(),
    val exerciseReviewById: Map<String, AiCodeReviewResult> = emptyMap(),
    val revealedHintCountById: Map<String, Int> = emptyMap(),
    val quizFeedbackById: Map<String, QuizAttemptFeedback> = emptyMap(),
    val codeLab: CodeLabState = CodeLabState(),
    val streamingChatText: String? = null,
    val chatStatusText: String? = null,
    val bannerMessage: String? = null,
    val isCloudAiConnected: Boolean = false,
    val isProjectGenerating: Boolean = false,
    val isCodeReviewLoading: Boolean = false,
    val apiKeyTestState: ApiKeyTestUiState = ApiKeyTestUiState.Idle,
    val shouldNavigateToChat: Boolean = false,
    val activeSnapshots: List<CodeSnapshotEntity> = emptyList()
)

class TutorViewModel @JvmOverloads constructor(
    application: Application,
    private val repository: TutorRepository = TutorRepository(
        dao = AetherDatabase.getInstance(application).aetherDao(),
        prefs = AppPreferences(application)
    ),
    private val aiRepository: AiTutorRepository = HybridAiTutorRepository()
) : AndroidViewModel(application) {

    private data class EphemeralState(
        val activeNotionId: String? = null,
        val smartUiState: SmartUiState = SmartUiState(),
        val exerciseCodeById: Map<String, String> = emptyMap(),
        val exerciseReviewById: Map<String, AiCodeReviewResult> = emptyMap(),
        val revealedHintCountById: Map<String, Int> = emptyMap(),
        val quizFeedbackById: Map<String, QuizAttemptFeedback> = emptyMap(),
        val codeLab: CodeLabState = CodeLabState(),
        val streamingChatText: String? = null,
        val chatStatusText: String? = null,
        val bannerMessage: String? = null,
        val isProjectGenerating: Boolean = false,
        val isCodeReviewLoading: Boolean = false,
        val apiKeyTestState: ApiKeyTestUiState = ApiKeyTestUiState.Idle,
        val shouldNavigateToChat: Boolean = false
    )

    private val ephemeral = MutableStateFlow(EphemeralState())

    private val persistedFlow = combine(
        repository.userProfile,
        repository.preferencesState,
        repository.masteryMap,
        repository.errorPatterns,
        repository.projects
    ) { profile, prefs, mastery, errors, projects ->
        PersistedPart1(profile, prefs, mastery, errors, projects)
    }

    private val persistedFlow2 = combine(
        repository.notes,
        repository.chatMessages
    ) { notes, chat ->
        PersistedPart2(notes, chat)
    }

    val uiState: StateFlow<TutorUiState> = combine(
        persistedFlow,
        persistedFlow2,
        ephemeral
    ) { p1, p2, eph ->
        val recommended = ProgressionEngine.recommendNextNotion(p1.profile, p1.mastery)
        val ratio = ProgressionEngine.computeGlobalMasteryRatio(p1.mastery)
        TutorUiState(
            isLoading = false,
            profile = p1.profile,
            preferences = p1.prefs,
            masteryMap = p1.mastery,
            errorPatterns = p1.errors,
            projects = p1.projects,
            notes = p2.notes,
            chatMessages = p2.chat,
            recommendedNotion = recommended,
            globalMasteryRatio = ratio,
            activeNotionId = eph.activeNotionId,
            smartUiState = eph.smartUiState,
            exerciseCodeById = eph.exerciseCodeById,
            exerciseReviewById = eph.exerciseReviewById,
            revealedHintCountById = eph.revealedHintCountById,
            quizFeedbackById = eph.quizFeedbackById,
            codeLab = eph.codeLab,
            streamingChatText = eph.streamingChatText,
            chatStatusText = eph.chatStatusText,
            bannerMessage = eph.bannerMessage,
            isCloudAiConnected = p1.prefs.hasGeminiApiKey,
            isProjectGenerating = eph.isProjectGenerating,
            isCodeReviewLoading = eph.isCodeReviewLoading,
            apiKeyTestState = eph.apiKeyTestState,
            shouldNavigateToChat = eph.shouldNavigateToChat
        )
    }.stateIn(
        scope = viewModelScope,
        started = SharingStarted.WhileSubscribed(5000),
        initialValue = TutorUiState(isLoading = true)
    )

    private data class PersistedPart1(
        val profile: UserLearningProfile?,
        val prefs: AppPreferencesState,
        val mastery: Map<String, NotionMasteryRecord>,
        val errors: List<ErrorPatternRecord>,
        val projects: List<UserProjectRecord>
    )

    private data class PersistedPart2(
        val notes: List<NoteRecord>,
        val chat: List<ChatMessageRecord>
    )

    fun completeOnboarding(
        displayName: String,
        primaryGoal: String,
        focusCourseId: String,
        learningStyle: LearningStyle,
        pace: LearningPace,
        dailyGoalMinutes: Int,
        diagnosticScore: Int,
        geminiApiKey: String = ""
    ) {
        viewModelScope.launch {
            val evaluatedLevel = when (diagnosticScore) {
                0 -> "Débutant complet"
                1 -> "Bases partielles"
                else -> "Initié motivé"
            }
            val profile = UserLearningProfile(
                displayName = displayName.trim(),
                evaluatedLevel = evaluatedLevel,
                learningStyle = learningStyle,
                preferredPace = pace,
                dailyGoalMinutes = dailyGoalMinutes,
                primaryGoal = primaryGoal.trim(),
                focusLanguageId = focusCourseId,
                onboardingCompleted = true
            )
            repository.saveProfile(profile)
            val cleanKey = GeminiRestClient.sanitizeApiKey(geminiApiKey)
            if (cleanKey.isNotEmpty()) {
                repository.setGeminiApiKey(cleanKey)
            }
            val starterNotion = CurriculumCatalog.notionsForCourse(focusCourseId).firstOrNull()
                ?: CurriculumCatalog.allNotions.first()
            repository.saveLastPosition(starterNotion.id, 0)
        }
    }

    fun saveGeminiApiKey(rawKey: String) {
        val cleanKey = GeminiRestClient.sanitizeApiKey(rawKey)
        viewModelScope.launch {
            repository.setGeminiApiKey(cleanKey)
            ephemeral.update {
                it.copy(
                    apiKeyTestState = if (cleanKey.isNotEmpty()) {
                        ApiKeyTestUiState.Success("Clé API enregistrée localement. Tu peux la tester ci-dessous.")
                    } else {
                        ApiKeyTestUiState.Idle
                    },
                    bannerMessage = if (cleanKey.isNotEmpty()) {
                        "Clé API Gemini enregistrée."
                    } else {
                        "Clé API Gemini supprimée."
                    }
                )
            }
        }
    }

    fun clearGeminiApiKey() {
        viewModelScope.launch {
            repository.clearGeminiApiKey()
            ephemeral.update {
                it.copy(
                    apiKeyTestState = ApiKeyTestUiState.Idle,
                    bannerMessage = "Clé API supprimée. Mode local actif."
                )
            }
        }
    }

    fun setGeminiModelId(modelId: String) {
        val cleanModel = GeminiRestClient.sanitizeModelId(modelId)
        viewModelScope.launch {
            repository.setGeminiModelId(cleanModel)
            ephemeral.update { it.copy(apiKeyTestState = ApiKeyTestUiState.Idle) }
        }
    }

    fun testAndSaveGeminiApiKey(candidateKey: String) {
        val prefs = uiState.value.preferences
        val cleanCandidate = GeminiRestClient.sanitizeApiKey(candidateKey)
        val keyToTest = cleanCandidate.ifEmpty { prefs.geminiApiKey }
        if (keyToTest.isEmpty()) {
            ephemeral.update {
                it.copy(apiKeyTestState = ApiKeyTestUiState.Error("Saisis d'abord ta clé API Gemini."))
            }
            return
        }
        viewModelScope.launch {
            ephemeral.update { it.copy(apiKeyTestState = ApiKeyTestUiState.Testing) }
            when (val result = aiRepository.testApiKey(keyToTest, prefs.geminiModelId)) {
                is ApiKeyTestResult.Success -> {
                    if (cleanCandidate.isNotEmpty()) {
                        repository.setGeminiApiKey(keyToTest)
                    }
                    ephemeral.update {
                        it.copy(
                            apiKeyTestState = ApiKeyTestUiState.Success(
                                "Connexion validée (${result.modelName}) — clé prête."
                            )
                        )
                    }
                }
                is ApiKeyTestResult.Failure -> {
                    ephemeral.update {
                        it.copy(apiKeyTestState = ApiKeyTestUiState.Error(result.messageFr))
                    }
                }
            }
        }
    }

    fun openNotion(notionId: String): Boolean {
        val currentState = uiState.value
        val gate = ProgressionEngine.checkGate(notionId, currentState.masteryMap)
        return when (gate) {
            ProgressionGateResult.Allowed -> {
                ephemeral.update {
                    it.copy(
                        activeNotionId = notionId,
                        smartUiState = if (it.activeNotionId == notionId) it.smartUiState else SmartUiState(),
                        bannerMessage = null
                    )
                }
                viewModelScope.launch {
                    val existing = currentState.masteryMap[notionId]
                    if (existing == null || existing.masteryLevel == MasteryLevel.UNSEEN) {
                        repository.updateMastery(
                            notionId = notionId,
                            newLevel = MasteryLevel.SEEN,
                            evidence = "Ouverture de la notion",
                            isSuccess = true
                        )
                    }
                    repository.saveLastPosition(notionId, 0)
                }
                true
            }
            is ProgressionGateResult.BlockedByPrerequisites -> {
                val prereqTitles = gate.missingPrerequisites.joinToString(", ") { it.title }
                ephemeral.update {
                    it.copy(
                        bannerMessage = "Maîtrise d'abord : $prereqTitles (niveau Compétent requis avant d'avancer)."
                    )
                }
                false
            }
        }
    }

    fun closeNotion() {
        ephemeral.update {
            it.copy(
                activeNotionId = null,
                smartUiState = SmartUiState()
            )
        }
    }

    fun updateExerciseCode(exerciseId: String, code: String) {
        ephemeral.update {
            it.copy(exerciseCodeById = it.exerciseCodeById + (exerciseId to code))
        }
    }

    fun revealNextHint(exercise: ExerciseSpec) {
        ephemeral.update { state ->
            val current = state.revealedHintCountById[exercise.id] ?: 0
            val next = (current + 1).coerceAtMost(exercise.hints.size)
            state.copy(revealedHintCountById = state.revealedHintCountById + (exercise.id to next))
        }
    }

    fun submitExercise(notionId: String, exercise: ExerciseSpec) {
        val code = ephemeral.value.exerciseCodeById[exercise.id] ?: exercise.starterCode
        val prefs = uiState.value.preferences
        viewModelScope.launch {
            ephemeral.update { it.copy(isCodeReviewLoading = true) }
            try {
                repository.saveCodeSnapshot("exercise_${exercise.id}", exercise.language, code)
                val review = aiRepository.reviewCode(
                    code = code,
                    language = exercise.language,
                    notionId = notionId,
                    exercise = exercise,
                    apiKey = prefs.geminiApiKey,
                    modelId = prefs.geminiModelId
                )
                ephemeral.update {
                    it.copy(exerciseReviewById = it.exerciseReviewById + (exercise.id to review))
                }
                if (review.isValid) {
                    val allQuizCorrect = checkNotionQuizPassed(notionId)
                    val targetLevel = if (allQuizCorrect) MasteryLevel.MASTERED else MasteryLevel.COMPETENT
                    repository.updateMastery(
                        notionId = notionId,
                        newLevel = targetLevel,
                        evidence = "Exercice ${exercise.title} validé",
                        isSuccess = true
                    )
                    ephemeral.update {
                        it.copy(
                            bannerMessage = "Exercice validé ! Niveau atteint : ${targetLevel.labelFr}."
                        )
                    }
                } else {
                    repository.recordErrorPattern(
                        notionId = notionId,
                        errorType = review.detectedErrorType ?: "exercise_error",
                        description = review.explanationText.take(180)
                    )
                    repository.updateMastery(
                        notionId = notionId,
                        newLevel = MasteryLevel.FAMILIAR,
                        evidence = "Tentative exercice ${exercise.title}",
                        isSuccess = false
                    )
                }
            } finally {
                ephemeral.update { it.copy(isCodeReviewLoading = false) }
            }
        }
    }

    fun submitQuizAnswer(notionId: String, question: QuizQuestionSpec, selectedIndex: Int) {
        val isCorrect = selectedIndex == question.correctIndex
        ephemeral.update { state ->
            state.copy(
                quizFeedbackById = state.quizFeedbackById + (
                    question.id to QuizAttemptFeedback(
                        selectedIndex = selectedIndex,
                        isCorrect = isCorrect,
                        explanation = question.explanationFr
                    )
                )
            )
        }
        viewModelScope.launch {
            if (isCorrect) {
                val exPassed = checkNotionExercisePassed(notionId)
                val newLevel = if (exPassed) MasteryLevel.MASTERED else MasteryLevel.COMPETENT
                repository.updateMastery(
                    notionId = notionId,
                    newLevel = newLevel,
                    evidence = "Quiz validé (${question.id})",
                    isSuccess = true
                )
            } else {
                repository.recordErrorPattern(
                    notionId = notionId,
                    errorType = "quiz_misconception_${question.id}",
                    description = question.prompt
                )
                repository.updateMastery(
                    notionId = notionId,
                    newLevel = MasteryLevel.FAMILIAR,
                    evidence = "Erreur quiz (${question.id})",
                    isSuccess = false
                )
            }
        }
    }

    private fun checkNotionQuizPassed(notionId: String): Boolean {
        val notion = CurriculumCatalog.getNotion(notionId) ?: return false
        val questions = notion.sections.flatMap { it.quiz }
        if (questions.isEmpty()) return true
        return questions.all { ephemeral.value.quizFeedbackById[it.id]?.isCorrect == true }
    }

    private fun checkNotionExercisePassed(notionId: String): Boolean {
        val notion = CurriculumCatalog.getNotion(notionId) ?: return false
        val exercises = notion.sections.mapNotNull { it.exercise }
        if (exercises.isEmpty()) return true
        return exercises.all { ephemeral.value.exerciseReviewById[it.id]?.isValid == true }
    }

    fun triggerSmartUiSimplify(notionId: String) {
        val notion = CurriculumCatalog.getNotion(notionId) ?: return
        val hasDiagram = notion.sections.any { it.diagram != null }
        ephemeral.update { state ->
            state.copy(
                smartUiState = state.smartUiState.copy(
                    simplifiedSections = setOf(NotionSectionType.INTRODUCTION, NotionSectionType.THEORY),
                    injectedDiagrams = if (hasDiagram) setOf(NotionSectionType.THEORY) else emptySet(),
                    highlightedSection = NotionSectionType.EXERCISE,
                    lastChangeReason = "Théorie simplifiée et schéma mis en avant pour faciliter la compréhension."
                )
            )
        }
    }

    fun resetSmartUi() {
        ephemeral.update { it.copy(smartUiState = SmartUiState()) }
    }

    fun openCodeLab(language: ProgrammingLanguage, initialCode: String = "", instructions: String = "") {
        ephemeral.update {
            it.copy(
                codeLab = CodeLabState(
                    isOpen = true,
                    language = language,
                    code = initialCode,
                    instructions = instructions
                )
            )
        }
    }

    fun closeCodeLab() {
        ephemeral.update { it.copy(codeLab = it.codeLab.copy(isOpen = false)) }
    }

    fun updateCodeLabCode(code: String) {
        ephemeral.update { it.copy(codeLab = it.codeLab.copy(code = code)) }
    }

    fun updateCodeLabLanguage(language: ProgrammingLanguage) {
        ephemeral.update { it.copy(codeLab = it.codeLab.copy(language = language)) }
    }

    fun runCodeLab() {
        val lab = ephemeral.value.codeLab
        val result = CodeExerciseValidator.runFreeCode(lab.code, lab.language)
        viewModelScope.launch {
            repository.saveCodeSnapshot(lab.contextKey, lab.language, lab.code)
        }
        ephemeral.update {
            it.copy(
                codeLab = lab.copy(
                    consoleOutput = result.consoleOutput,
                    reviewFeedback = result.diagnosticMessage,
                    highlightedLine = result.highlightedLine,
                    isValid = result.isValid
                )
            )
        }
    }

    fun reviewCodeLabWithMentor() {
        val lab = ephemeral.value.codeLab
        val prefs = uiState.value.preferences
        viewModelScope.launch {
            ephemeral.update { it.copy(isCodeReviewLoading = true) }
            try {
                val review = aiRepository.reviewCode(
                    code = lab.code,
                    language = lab.language,
                    notionId = ephemeral.value.activeNotionId,
                    exercise = null,
                    apiKey = prefs.geminiApiKey,
                    modelId = prefs.geminiModelId
                )
                ephemeral.update {
                    it.copy(
                        codeLab = lab.copy(
                            consoleOutput = review.consoleOutput,
                            reviewFeedback = review.explanationText,
                            highlightedLine = review.highlightedLine,
                            isValid = review.isValid
                        )
                    )
                }
            } finally {
                ephemeral.update { it.copy(isCodeReviewLoading = false) }
            }
        }
    }

    fun sendChatMessage(prompt: String) {
        val trimmed = prompt.trim()
        if (trimmed.isEmpty()) return

        val snapshotState = uiState.value
        val activeNotion = (snapshotState.activeNotionId ?: snapshotState.preferences.lastActiveNotionId)
            ?.let { CurriculumCatalog.getNotion(it) }
            ?: snapshotState.recommendedNotion

        viewModelScope.launch {
            repository.appendChatMessage(
                ChatMessageRecord(
                    sender = ChatSender.USER,
                    text = trimmed,
                    notionContextId = activeNotion.id
                )
            )
            try {
                val context = AiSessionContext(
                    profile = snapshotState.profile,
                    currentNotion = activeNotion,
                    masteryMap = snapshotState.masteryMap,
                    recentErrors = snapshotState.errorPatterns,
                    recentMessages = snapshotState.chatMessages.takeLast(8),
                    apiKey = snapshotState.preferences.geminiApiKey,
                    modelId = snapshotState.preferences.geminiModelId
                )
                aiRepository.streamMentorTurn(trimmed, context).collect { event ->
                    when (event) {
                        is AiTurnEvent.ToolStatus -> {
                            ephemeral.update { it.copy(chatStatusText = event.statusMessage) }
                        }
                        is AiTurnEvent.StreamingDelta -> {
                            ephemeral.update {
                                it.copy(
                                    chatStatusText = null,
                                    streamingChatText = event.accumulatedText
                                )
                            }
                        }
                        is AiTurnEvent.ToolDispatched -> {
                            handleAgentToolCall(event.toolCall)
                        }
                        is AiTurnEvent.Completed -> {
                            ephemeral.update { it.copy(streamingChatText = null, chatStatusText = null) }
                            repository.appendChatMessage(
                                ChatMessageRecord(
                                    sender = ChatSender.MENTOR,
                                    text = event.finalText,
                                    notionContextId = activeNotion.id,
                                    renderPayloadJson = event.renderPayloadJson,
                                    isPlaceholderNotice = event.isPlaceholderNotice
                                )
                            )
                        }
                    }
                }
            } catch (e: CancellationException) {
                throw e
            } catch (e: Exception) {
                ephemeral.update {
                    it.copy(
                        streamingChatText = null,
                        chatStatusText = null,
                        bannerMessage = e.localizedMessage ?: "Erreur lors de l'interaction avec Gemini."
                    )
                }
            }
        }
    }

    private fun handleAgentToolCall(toolCall: AgentToolCall) {
        when (toolCall) {
            is AgentToolCall.OpenNotion -> openNotion(toolCall.notionId)
            is AgentToolCall.OpenCodeEditor -> openCodeLab(
                language = toolCall.language,
                initialCode = toolCall.initialCode,
                instructions = toolCall.instructions
            )
            is AgentToolCall.OpenHtmlPreview -> openCodeLab(
                language = ProgrammingLanguage.HTML_CSS,
                initialCode = toolCall.html,
                instructions = toolCall.title
            )
            is AgentToolCall.ShowQuiz -> {
                openNotion(toolCall.notionId)
                ephemeral.update {
                    it.copy(
                        smartUiState = it.smartUiState.copy(
                            highlightedSection = NotionSectionType.QUIZ,
                            lastChangeReason = "Quiz de vérification mis en avant par le mentor."
                        )
                    )
                }
            }
            is AgentToolCall.SmartUiSimplify -> {
                val targetId = ephemeral.value.activeNotionId ?: uiState.value.preferences.lastActiveNotionId
                if (targetId != null) {
                    triggerSmartUiSimplify(targetId)
                }
            }
            is AgentToolCall.InjectDiagram -> {
                ephemeral.update {
                    it.copy(
                        smartUiState = it.smartUiState.copy(
                            injectedDiagrams = it.smartUiState.injectedDiagrams + NotionSectionType.THEORY
                        )
                    )
                }
            }
        }
    }

    fun proposeProject() {
        viewModelScope.launch {
            val state = uiState.value
            ephemeral.update { it.copy(isProjectGenerating = true) }
            try {
                val proposal = aiRepository.proposeGuidedProject(
                    profile = state.profile,
                    masteryMap = state.masteryMap,
                    apiKey = state.preferences.geminiApiKey,
                    modelId = state.preferences.geminiModelId
                )
                repository.saveProject(proposal)
            } catch (e: CancellationException) {
                throw e
            } catch (e: Exception) {
                ephemeral.update {
                    it.copy(bannerMessage = e.localizedMessage ?: "Impossible de générer le projet via Gemini.")
                }
            } finally {
                ephemeral.update { it.copy(isProjectGenerating = false) }
            }
        }
    }

    fun updateProjectCode(project: UserProjectRecord, newCode: String) {
        viewModelScope.launch {
            val newStatus = if (project.status == ProjectStatus.NOT_STARTED) ProjectStatus.IN_PROGRESS else project.status
            repository.saveProject(project.copy(code = newCode, status = newStatus))
        }
    }

    fun toggleProjectChecklist(project: UserProjectRecord, index: Int) {
        viewModelScope.launch {
            val nextSet = project.completedChecklistIndices.toMutableSet()
            if (!nextSet.add(index)) nextSet.remove(index)
            val allDone = project.checklistItems.isNotEmpty() && nextSet.size == project.checklistItems.size
            val nextStatus = when {
                allDone -> ProjectStatus.COMPLETED
                nextSet.isNotEmpty() -> ProjectStatus.IN_PROGRESS
                else -> project.status
            }
            repository.saveProject(project.copy(completedChecklistIndices = nextSet, status = nextStatus))
        }
    }

    fun reviewProject(project: UserProjectRecord) {
        val prefs = uiState.value.preferences
        viewModelScope.launch {
            ephemeral.update { it.copy(isCodeReviewLoading = true) }
            try {
                val review = aiRepository.reviewCode(
                    code = project.code,
                    language = project.language,
                    notionId = null,
                    exercise = null,
                    apiKey = prefs.geminiApiKey,
                    modelId = prefs.geminiModelId
                )
                repository.saveProject(project.copy(aiReviewNotes = review.explanationText))
            } finally {
                ephemeral.update { it.copy(isCodeReviewLoading = false) }
            }
        }
    }

    fun deleteProject(id: Long) {
        viewModelScope.launch { repository.deleteProject(id) }
    }

    fun saveNoteForNotion(notionId: String, content: String, existingId: Long = 0L) {
        viewModelScope.launch { repository.saveNote(notionId, content, existingId) }
    }

    fun toggleFavorite(notionId: String) {
        viewModelScope.launch { repository.toggleFavorite(notionId) }
    }

    fun toggleMarkedForReview(notionId: String) {
        viewModelScope.launch { repository.toggleMarkedForReview(notionId) }
    }

    fun togglePinChatMessage(id: Long, currentlyPinned: Boolean) {
        viewModelScope.launch { repository.togglePinMessage(id, currentlyPinned) }
    }

    fun clearBanner() {
        ephemeral.update { it.copy(bannerMessage = null) }
    }

    fun setThemeMode(mode: ThemeMode) {
        viewModelScope.launch { repository.setThemeMode(mode) }
    }

    fun setFontScale(scale: Float) {
        viewModelScope.launch { repository.setFontScale(scale) }
    }

    fun setReducedMotion(enabled: Boolean) {
        viewModelScope.launch { repository.setReducedMotion(enabled) }
    }

    fun setFocusMode(enabled: Boolean) {
        viewModelScope.launch { repository.setFocusMode(enabled) }
    }

    fun setAiProactivityHigh(high: Boolean) {
        viewModelScope.launch { repository.setAiProactivityHigh(high) }
    }

    fun clearChatHistory() {
        viewModelScope.launch { repository.clearChatHistory() }
    }

    fun resetAllData() {
        viewModelScope.launch {
            repository.resetAllUserData()
            ephemeral.value = EphemeralState()
        }
    }
}
