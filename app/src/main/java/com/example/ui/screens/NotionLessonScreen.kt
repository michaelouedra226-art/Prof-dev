package com.example.ui.screens

import androidx.activity.compose.BackHandler
import androidx.compose.animation.AnimatedVisibility
import androidx.compose.foundation.BorderStroke
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.PaddingValues
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.WindowInsets
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.safeDrawing
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.layout.widthIn
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.items
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.automirrored.outlined.ArrowBack
import androidx.compose.material.icons.outlined.AutoAwesome
import androidx.compose.material.icons.outlined.Bookmark
import androidx.compose.material.icons.outlined.BookmarkBorder
import androidx.compose.material.icons.outlined.CheckCircle
import androidx.compose.material.icons.outlined.EditNote
import androidx.compose.material.icons.outlined.ErrorOutline
import androidx.compose.material.icons.outlined.Lightbulb
import androidx.compose.material.icons.outlined.Psychology
import androidx.compose.material.icons.outlined.Refresh
import androidx.compose.material.icons.outlined.Undo
import androidx.compose.material.icons.outlined.VisibilityOff
import androidx.compose.material3.AlertDialog
import androidx.compose.material3.ExperimentalMaterial3Api
import androidx.compose.material3.Icon
import androidx.compose.material3.IconButton
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.ModalBottomSheet
import androidx.compose.material3.OutlinedTextField
import androidx.compose.material3.Scaffold
import androidx.compose.material3.Surface
import androidx.compose.material3.Text
import androidx.compose.material3.TextButton
import androidx.compose.material3.TopAppBar
import androidx.compose.material3.TopAppBarDefaults
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.saveable.rememberSaveable
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import com.example.domain.curriculum.CurriculumCatalog
import com.example.domain.engine.ProgressionEngine
import com.example.domain.model.ExerciseSpec
import com.example.domain.model.Notion
import com.example.domain.model.NotionSection
import com.example.domain.model.NotionSectionType
import com.example.domain.model.ProgrammingLanguage
import com.example.domain.model.QuizQuestionSpec
import com.example.ui.components.AetherButton
import com.example.ui.components.AetherButtonVariant
import com.example.ui.components.AiApiKeyNoticeBanner
import com.example.ui.components.InteractiveCodeEditorCard
import com.example.ui.components.MasteryBadge
import com.example.ui.render.CodeBlockCard
import com.example.ui.render.DiagramFlowCard
import com.example.ui.render.SandboxedHtmlPreviewCard
import com.example.ui.theme.JetBrainsMonoFontFamily
import com.example.ui.theme.LocalAetherColors
import com.example.ui.viewmodel.QuizAttemptFeedback
import com.example.ui.viewmodel.TutorUiState

@OptIn(ExperimentalMaterial3Api::class)
@Composable
fun NotionLessonScreen(
    notion: Notion,
    state: TutorUiState,
    onBack: () -> Unit,
    onOpenApiSettings: () -> Unit = {},
    onToggleFavorite: () -> Unit,
    onToggleReview: () -> Unit,
    onToggleFocusMode: () -> Unit,
    onSimplifyWithSmartUi: () -> Unit,
    onUndoSmartUi: () -> Unit,
    onOpenInCodeLab: (ProgrammingLanguage, String, String) -> Unit,
    onUpdateExerciseCode: (String, String) -> Unit,
    onRevealHint: (ExerciseSpec) -> Unit,
    onSubmitExercise: (ExerciseSpec) -> Unit,
    onSubmitQuiz: (QuizQuestionSpec, Int) -> Unit,
    onSaveNote: (String, Long) -> Unit,
    onAskMentorAboutNotion: () -> Unit
) {
    BackHandler(onBack = onBack)

    val extended = LocalAetherColors.current
    val mastery = ProgressionEngine.getMasteryLevel(notion.id, state.masteryMap)
    val masteryRecord = state.masteryMap[notion.id]
    val existingNote = state.notes.firstOrNull { it.notionId == notion.id }
    var showNotesSheet by rememberSaveable { mutableStateOf(false) }
    var solutionDialogExercise by remember { mutableStateOf<ExerciseSpec?>(null) }
    var revealedSolutionIds by rememberSaveable { mutableStateOf(emptySet<String>()) }

    val focusMode = state.preferences.focusModeEnabled
    val smartUi = state.smartUiState

    Scaffold(
        contentWindowInsets = WindowInsets.safeDrawing,
        topBar = {
            TopAppBar(
                title = {
                    Column {
                        Text(
                            text = notion.title,
                            style = MaterialTheme.typography.titleMedium,
                            maxLines = 1
                        )
                        Text(
                            text = "${notion.language.displayName} • ~${notion.estimatedMinutes} min",
                            style = MaterialTheme.typography.labelSmall,
                            color = MaterialTheme.colorScheme.onSurfaceVariant
                        )
                    }
                },
                navigationIcon = {
                    IconButton(onClick = onBack) {
                        Icon(
                            imageVector = Icons.AutoMirrored.Outlined.ArrowBack,
                            contentDescription = "Retour"
                        )
                    }
                },
                actions = {
                    IconButton(onClick = onToggleFocusMode) {
                        Icon(
                            imageVector = Icons.Outlined.VisibilityOff,
                            contentDescription = if (focusMode) "Quitter mode focus" else "Activer mode focus",
                            tint = if (focusMode) MaterialTheme.colorScheme.primary else MaterialTheme.colorScheme.onSurfaceVariant
                        )
                    }
                    if (!focusMode) {
                        IconButton(onClick = { showNotesSheet = true }) {
                            Icon(
                                imageVector = Icons.Outlined.EditNote,
                                contentDescription = "Notes personnelles"
                            )
                        }
                        IconButton(onClick = onToggleReview) {
                            Icon(
                                imageVector = Icons.Outlined.Refresh,
                                contentDescription = "Marquer à revoir",
                                tint = if (masteryRecord?.markedForReview == true) MaterialTheme.colorScheme.primary else MaterialTheme.colorScheme.onSurfaceVariant
                            )
                        }
                        IconButton(onClick = onToggleFavorite) {
                            Icon(
                                imageVector = if (masteryRecord?.isFavorite == true) Icons.Outlined.Bookmark else Icons.Outlined.BookmarkBorder,
                                contentDescription = "Favori",
                                tint = if (masteryRecord?.isFavorite == true) MaterialTheme.colorScheme.primary else MaterialTheme.colorScheme.onSurfaceVariant
                            )
                        }
                    }
                },
                colors = TopAppBarDefaults.topAppBarColors(
                    containerColor = MaterialTheme.colorScheme.background
                )
            )
        }
    ) { innerPadding ->
        Box(
            modifier = Modifier
                .fillMaxSize()
                .padding(innerPadding),
            contentAlignment = Alignment.TopCenter
        ) {
            LazyColumn(
                modifier = Modifier
                    .fillMaxSize()
                    .widthIn(max = 680.dp),
                contentPadding = PaddingValues(horizontal = 20.dp, vertical = 16.dp),
                verticalArrangement = Arrangement.spacedBy(20.dp)
            ) {
                if (!state.isCloudAiConnected && !focusMode) {
                    item { AiApiKeyNoticeBanner(onOpenSettings = onOpenApiSettings) }
                }

                // Header + Mastery + Smart UI Trigger ("Je n'ai pas compris")
                item {
                    Column {
                        Row(
                            modifier = Modifier.fillMaxWidth(),
                            horizontalArrangement = Arrangement.SpaceBetween,
                            verticalAlignment = Alignment.CenterVertically
                        ) {
                            MasteryBadge(level = mastery, isUnlocked = true)
                            if (notion.prerequisites.isNotEmpty()) {
                                val prereqLabels = notion.prerequisites.mapNotNull { CurriculumCatalog.getNotion(it)?.title }
                                Text(
                                    text = "Prérequis validés : ${prereqLabels.joinToString(", ")}",
                                    style = MaterialTheme.typography.labelSmall,
                                    color = extended.success
                                )
                            }
                        }
                        Spacer(modifier = Modifier.height(14.dp))
                        Row(
                            modifier = Modifier.fillMaxWidth(),
                            horizontalArrangement = Arrangement.spacedBy(10.dp)
                        ) {
                            AetherButton(
                                label = "Je n'ai pas compris",
                                onClick = onSimplifyWithSmartUi,
                                variant = AetherButtonVariant.SECONDARY,
                                icon = Icons.Outlined.Psychology,
                                modifier = Modifier.weight(1f),
                                testTag = "smart_ui_simplify_button"
                            )
                            AetherButton(
                                label = "Aide du mentor",
                                onClick = onAskMentorAboutNotion,
                                variant = AetherButtonVariant.GHOST,
                                icon = Icons.Outlined.AutoAwesome,
                                modifier = Modifier.weight(1f),
                                testTag = "lesson_ask_mentor_button"
                            )
                        }
                    }
                }

                // Smart UI Undo Banner (SMART_UI.md: always leave a way back!)
                if (smartUi.hasActiveAdaptations) {
                    item {
                        Surface(
                            shape = MaterialTheme.shapes.small,
                            color = extended.orangeLight,
                            border = BorderStroke(1.dp, MaterialTheme.colorScheme.primary.copy(alpha = 0.4f)),
                            modifier = Modifier.fillMaxWidth()
                        ) {
                            Row(
                                modifier = Modifier.padding(12.dp),
                                verticalAlignment = Alignment.CenterVertically,
                                horizontalArrangement = Arrangement.SpaceBetween
                            ) {
                                Text(
                                    text = smartUi.lastChangeReason ?: "Vue adaptée par le mentor.",
                                    style = MaterialTheme.typography.bodyMedium,
                                    color = MaterialTheme.colorScheme.onSurface,
                                    modifier = Modifier.weight(1f)
                                )
                                TextButton(
                                    onClick = onUndoSmartUi,
                                    modifier = Modifier.testTag("smart_ui_undo_button")
                                ) {
                                    Icon(
                                        imageVector = Icons.Outlined.Undo,
                                        contentDescription = null,
                                        modifier = Modifier.size(16.dp)
                                    )
                                    Spacer(modifier = Modifier.width(4.dp))
                                    Text("Vue complète")
                                }
                            }
                        }
                    }
                }

                // 10 Pedagogical Sections
                val visibleSections = notion.sections.filter { it.type !in smartUi.hiddenSections }
                items(visibleSections, key = { it.type.name }) { section ->
                    val isSimplified = section.type in smartUi.simplifiedSections
                    val isHighlighted = section.type == smartUi.highlightedSection

                    NotionSectionBlock(
                        section = section,
                        isSimplified = isSimplified,
                        isHighlighted = isHighlighted,
                        exerciseCode = section.exercise?.let { ex ->
                            state.exerciseCodeById[ex.id] ?: ex.starterCode
                        } ?: "",
                        exerciseReview = section.exercise?.let { state.exerciseReviewById[it.id] },
                        revealedHintCount = section.exercise?.let { state.revealedHintCountById[it.id] ?: 0 } ?: 0,
                        isSolutionRevealed = section.exercise?.let { it.id in revealedSolutionIds } ?: false,
                        quizFeedbackById = state.quizFeedbackById,
                        onTryExample = { code ->
                            onOpenInCodeLab(notion.language, code, "Exemple : ${notion.title}")
                        },
                        onExerciseCodeChange = { ex, newCode -> onUpdateExerciseCode(ex.id, newCode) },
                        onRunExercise = onSubmitExercise,
                        onRevealHint = onRevealHint,
                        onRequestSolution = { ex -> solutionDialogExercise = ex },
                        onSubmitQuiz = onSubmitQuiz
                    )
                }

                // Progression Gate Summary Card at bottom
                item {
                    val canAdvance = mastery.allowsProgression()
                    Surface(
                        shape = MaterialTheme.shapes.medium,
                        color = if (canAdvance) extended.successContainer else MaterialTheme.colorScheme.surfaceVariant,
                        border = BorderStroke(
                            1.dp,
                            if (canAdvance) extended.success.copy(alpha = 0.4f) else extended.subtleBorder
                        ),
                        modifier = Modifier.fillMaxWidth()
                    ) {
                        Column(modifier = Modifier.padding(18.dp)) {
                            Text(
                                text = if (canAdvance) {
                                    "Maîtrise validée (${mastery.labelFr}) !"
                                } else {
                                    "Progression verrouillée jusqu'à maîtrise"
                                },
                                style = MaterialTheme.typography.titleMedium,
                                color = if (canAdvance) extended.success else MaterialTheme.colorScheme.onSurface
                            )
                            Spacer(modifier = Modifier.height(6.dp))
                            Text(
                                text = if (canAdvance) {
                                    "Tu peux continuer vers la notion suivante dans ton parcours."
                                } else {
                                    "Réussis l'exercice pratique ou le quiz de compréhension ci-dessus pour prouver ta maîtrise et débloquer la suite."
                                },
                                style = MaterialTheme.typography.bodyMedium,
                                color = MaterialTheme.colorScheme.onSurfaceVariant
                            )
                            if (canAdvance) {
                                Spacer(modifier = Modifier.height(12.dp))
                                AetherButton(
                                    label = "Retour au parcours",
                                    onClick = onBack,
                                    modifier = Modifier.fillMaxWidth()
                                )
                            }
                        }
                    }
                }

                item { Spacer(modifier = Modifier.height(48.dp)) }
            }
        }
    }

    // Confirmation dialog before revealing solution (COMPONENT_LIBRARY.md: SolutionReveal)
    solutionDialogExercise?.let { ex ->
        AlertDialog(
            onDismissRequest = { solutionDialogExercise = null },
            title = { Text("Afficher la solution ?") },
            text = { Text("As-tu bien essayé avec les indices ? Comprendre par toi-même ancre beaucoup mieux la notion.") },
            confirmButton = {
                TextButton(
                    onClick = {
                        revealedSolutionIds = revealedSolutionIds + ex.id
                        solutionDialogExercise = null
                    }
                ) {
                    Text("Afficher")
                }
            },
            dismissButton = {
                TextButton(onClick = { solutionDialogExercise = null }) {
                    Text("Continuer à chercher")
                }
            }
        )
    }

    // Personal Notes BottomSheet (MICRO_FEATURES.md)
    if (showNotesSheet) {
        var noteText by remember(existingNote?.id) { mutableStateOf(existingNote?.content ?: "") }
        ModalBottomSheet(onDismissRequest = { showNotesSheet = false }) {
            Column(
                modifier = Modifier
                    .fillMaxWidth()
                    .padding(horizontal = 20.dp, vertical = 12.dp)
            ) {
                Text(
                    text = "Mes notes — ${notion.title}",
                    style = MaterialTheme.typography.titleLarge
                )
                Spacer(modifier = Modifier.height(12.dp))
                OutlinedTextField(
                    value = noteText,
                    onValueChange = { noteText = it },
                    label = { Text("Notes personnelles") },
                    placeholder = { Text("Résume la notion avec tes mots…") },
                    minLines = 4,
                    modifier = Modifier.fillMaxWidth()
                )
                Spacer(modifier = Modifier.height(14.dp))
                AetherButton(
                    label = "Enregistrer la note",
                    onClick = {
                        onSaveNote(noteText, existingNote?.id ?: 0L)
                        showNotesSheet = false
                    },
                    modifier = Modifier.fillMaxWidth()
                )
                Spacer(modifier = Modifier.height(24.dp))
            }
        }
    }
}

@Composable
private fun NotionSectionBlock(
    section: NotionSection,
    isSimplified: Boolean,
    isHighlighted: Boolean,
    exerciseCode: String,
    exerciseReview: com.example.data.ai.AiCodeReviewResult?,
    revealedHintCount: Int,
    isSolutionRevealed: Boolean,
    quizFeedbackById: Map<String, QuizAttemptFeedback>,
    onTryExample: (String) -> Unit,
    onExerciseCodeChange: (ExerciseSpec, String) -> Unit,
    onRunExercise: (ExerciseSpec) -> Unit,
    onRevealHint: (ExerciseSpec) -> Unit,
    onRequestSolution: (ExerciseSpec) -> Unit,
    onSubmitQuiz: (QuizQuestionSpec, Int) -> Unit
) {
    val extended = LocalAetherColors.current
    Surface(
        shape = MaterialTheme.shapes.medium,
        color = MaterialTheme.colorScheme.surface,
        border = BorderStroke(
            width = if (isHighlighted) 1.5.dp else 1.dp,
            color = if (isHighlighted) MaterialTheme.colorScheme.primary else extended.subtleBorder
        ),
        modifier = Modifier.fillMaxWidth()
    ) {
        Column(modifier = Modifier.padding(18.dp)) {
            Text(
                text = section.type.titleFr.uppercase(),
                style = MaterialTheme.typography.labelSmall,
                color = MaterialTheme.colorScheme.primary
            )
            Spacer(modifier = Modifier.height(4.dp))
            Text(
                text = section.headline,
                style = MaterialTheme.typography.titleLarge,
                color = MaterialTheme.colorScheme.onSurface
            )
            Spacer(modifier = Modifier.height(10.dp))

            val displayedBody = if (isSimplified && !section.simplifiedMarkdown.isNullOrBlank()) {
                section.simplifiedMarkdown
            } else {
                section.bodyMarkdown
            }
            Text(
                text = displayedBody,
                style = MaterialTheme.typography.bodyLarge,
                color = MaterialTheme.colorScheme.onSurface
            )

            if (section.bulletPoints.isNotEmpty()) {
                Spacer(modifier = Modifier.height(10.dp))
                section.bulletPoints.forEach { bullet ->
                    Row(modifier = Modifier.padding(vertical = 4.dp)) {
                        Text(
                            text = "•",
                            color = if (section.type == NotionSectionType.COMMON_MISTAKES) extended.warning else MaterialTheme.colorScheme.primary,
                            fontWeight = FontWeight.Bold,
                            modifier = Modifier.padding(end = 8.dp)
                        )
                        Text(
                            text = bullet,
                            style = MaterialTheme.typography.bodyMedium,
                            color = MaterialTheme.colorScheme.onSurface
                        )
                    }
                }
            }

            section.diagram?.let { diagram ->
                Spacer(modifier = Modifier.height(14.dp))
                DiagramFlowCard(diagram = diagram)
            }

            section.htmlDemo?.let { html ->
                Spacer(modifier = Modifier.height(14.dp))
                SandboxedHtmlPreviewCard(
                    title = "Rendu HTML/CSS en direct",
                    htmlBody = html
                )
            }

            section.examples.forEach { example ->
                Spacer(modifier = Modifier.height(14.dp))
                CodeBlockCard(
                    example = example,
                    onTryInEditor = { onTryExample(example.code) }
                )
            }

            section.exercise?.let { exercise ->
                Spacer(modifier = Modifier.height(14.dp))
                Surface(
                    shape = MaterialTheme.shapes.small,
                    color = MaterialTheme.colorScheme.surfaceVariant,
                    modifier = Modifier.fillMaxWidth()
                ) {
                    Column(modifier = Modifier.padding(14.dp)) {
                        Text(
                            text = exercise.title,
                            style = MaterialTheme.typography.titleMedium
                        )
                        Spacer(modifier = Modifier.height(4.dp))
                        Text(
                            text = exercise.statement,
                            style = MaterialTheme.typography.bodyMedium
                        )
                    }
                }
                Spacer(modifier = Modifier.height(12.dp))
                InteractiveCodeEditorCard(
                    code = exerciseCode,
                    onCodeChange = { onExerciseCodeChange(exercise, it) },
                    languageLabel = exercise.language.displayName,
                    highlightedLine = exerciseReview?.highlightedLine,
                    onRun = { onRunExercise(exercise) },
                    onAskMentorReview = { onRunExercise(exercise) },
                    editorTestTag = "exercise_editor_${exercise.id}",
                    runButtonTestTag = "exercise_run_${exercise.id}"
                )

                // Hints & Solution Reveal
                Spacer(modifier = Modifier.height(10.dp))
                Row(
                    modifier = Modifier.fillMaxWidth(),
                    horizontalArrangement = Arrangement.spacedBy(8.dp)
                ) {
                    if (revealedHintCount < exercise.hints.size) {
                        AetherButton(
                            label = "Indice (${revealedHintCount + 1}/${exercise.hints.size})",
                            onClick = { onRevealHint(exercise) },
                            variant = AetherButtonVariant.GHOST,
                            icon = Icons.Outlined.Lightbulb
                        )
                    }
                    if (!isSolutionRevealed && exerciseReview != null && !exerciseReview.isValid) {
                        AetherButton(
                            label = "Voir la solution",
                            onClick = { onRequestSolution(exercise) },
                            variant = AetherButtonVariant.GHOST
                        )
                    }
                }

                for (i in 0 until revealedHintCount.coerceAtMost(exercise.hints.size)) {
                    Spacer(modifier = Modifier.height(6.dp))
                    Surface(
                        shape = MaterialTheme.shapes.small,
                        color = extended.warningContainer,
                        modifier = Modifier.fillMaxWidth()
                    ) {
                        Text(
                            text = "Indice ${i + 1} : ${exercise.hints[i]}",
                            style = MaterialTheme.typography.bodyMedium,
                            modifier = Modifier.padding(12.dp)
                        )
                    }
                }

                AnimatedVisibility(visible = isSolutionRevealed) {
                    Surface(
                        shape = MaterialTheme.shapes.small,
                        color = extended.codeBackground,
                        modifier = Modifier
                            .fillMaxWidth()
                            .padding(top = 8.dp)
                    ) {
                        Text(
                            text = exercise.solutionCode,
                            fontFamily = JetBrainsMonoFontFamily,
                            style = MaterialTheme.typography.bodyMedium,
                            color = MaterialTheme.colorScheme.onPrimary,
                            modifier = Modifier.padding(12.dp)
                        )
                    }
                }

                exerciseReview?.let { rev ->
                    Spacer(modifier = Modifier.height(10.dp))
                    Surface(
                        shape = MaterialTheme.shapes.small,
                        color = if (rev.isValid) extended.successContainer else extended.errorContainer,
                        modifier = Modifier.fillMaxWidth()
                    ) {
                        Column(modifier = Modifier.padding(14.dp)) {
                            Row(verticalAlignment = Alignment.CenterVertically) {
                                Icon(
                                    imageVector = if (rev.isValid) Icons.Outlined.CheckCircle else Icons.Outlined.ErrorOutline,
                                    contentDescription = null,
                                    tint = if (rev.isValid) extended.success else extended.error,
                                    modifier = Modifier.size(18.dp)
                                )
                                Spacer(modifier = Modifier.width(8.dp))
                                Text(
                                    text = if (rev.isValid) "Exercice réussi" else "À ajuster",
                                    style = MaterialTheme.typography.titleMedium,
                                    color = if (rev.isValid) extended.success else extended.error
                                )
                            }
                            if (rev.consoleOutput.isNotBlank()) {
                                Spacer(modifier = Modifier.height(6.dp))
                                Text(
                                    text = "Console :\n${rev.consoleOutput}",
                                    fontFamily = JetBrainsMonoFontFamily,
                                    style = MaterialTheme.typography.bodyMedium
                                )
                            }
                            Spacer(modifier = Modifier.height(6.dp))
                            Text(
                                text = rev.explanationText,
                                style = MaterialTheme.typography.bodyMedium
                            )
                        }
                    }
                }
            }

            if (section.quiz.isNotEmpty()) {
                section.quiz.forEach { q ->
                    Spacer(modifier = Modifier.height(14.dp))
                    QuizQuestionBlock(
                        question = q,
                        feedback = quizFeedbackById[q.id],
                        onSelect = { idx -> onSubmitQuiz(q, idx) }
                    )
                }
            }
        }
    }
}

@Composable
private fun QuizQuestionBlock(
    question: QuizQuestionSpec,
    feedback: QuizAttemptFeedback?,
    onSelect: (Int) -> Unit
) {
    val extended = LocalAetherColors.current
    Column(modifier = Modifier.fillMaxWidth()) {
        Text(
            text = question.prompt,
            style = MaterialTheme.typography.titleMedium
        )
        question.codeSnippet?.let { snippet ->
            Spacer(modifier = Modifier.height(8.dp))
            Surface(
                shape = MaterialTheme.shapes.small,
                color = extended.codeBackground,
                modifier = Modifier.fillMaxWidth()
            ) {
                Text(
                    text = snippet,
                    fontFamily = JetBrainsMonoFontFamily,
                    style = MaterialTheme.typography.bodyMedium,
                    color = com.example.ui.theme.CodeText,
                    modifier = Modifier.padding(12.dp)
                )
            }
        }
        Spacer(modifier = Modifier.height(10.dp))
        question.options.forEachIndexed { idx, option ->
            val isChosen = feedback?.selectedIndex == idx
            val borderColor = when {
                isChosen && feedback?.isCorrect == true -> extended.success
                isChosen && feedback?.isCorrect == false -> extended.error
                else -> extended.subtleBorder
            }
            val bgColor = when {
                isChosen && feedback?.isCorrect == true -> extended.successContainer
                isChosen && feedback?.isCorrect == false -> extended.errorContainer
                else -> MaterialTheme.colorScheme.surface
            }
            Surface(
                onClick = { onSelect(idx) },
                shape = MaterialTheme.shapes.small,
                color = bgColor,
                border = BorderStroke(1.dp, borderColor),
                modifier = Modifier
                    .fillMaxWidth()
                    .padding(vertical = 4.dp)
                    .testTag("quiz_option_${question.id}_$idx")
            ) {
                Text(
                    text = option,
                    style = MaterialTheme.typography.bodyMedium,
                    modifier = Modifier.padding(14.dp)
                )
            }
        }
        feedback?.let { fb ->
            Spacer(modifier = Modifier.height(8.dp))
            Text(
                text = (if (fb.isCorrect) "Exact ! " else "Pas tout à fait : ") + fb.explanation,
                style = MaterialTheme.typography.bodyMedium,
                color = if (fb.isCorrect) extended.success else extended.error
            )
        }
    }
}
