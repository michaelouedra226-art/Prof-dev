package com.example.domain.model

enum class MasteryLevel(val labelFr: String, val rank: Int) {
    UNSEEN("Non commencé", 0),
    SEEN("Vu", 1),
    FAMILIAR("Familiarisé", 2),
    COMPETENT("Compétent", 3),
    MASTERED("Maîtrisé", 4),
    EXPERT("Expert", 5);

    fun allowsProgression(): Boolean = rank >= COMPETENT.rank
}

enum class LearningStyle(val labelFr: String, val descriptionFr: String) {
    VISUAL("Visuel", "Schémas, diagrammes et visualisations d'abord"),
    PRACTICAL("Par la pratique", "Beaucoup de code et de micro-exercices"),
    THEORETICAL("Détaillé", "Explications approfondies et analogies"),
    MIXED("Adaptatif", "Équilibre dynamique piloté par le mentor")
}

enum class LearningPace(val labelFr: String) {
    SLOW("Posé"),
    MEDIUM("Régulier"),
    FAST("Intensif")
}

enum class ProgrammingLanguage(val displayName: String, val slug: String, val extension: String) {
    PYTHON("Python", "python", "py"),
    HTML_CSS("HTML & CSS", "html", "html"),
    JAVASCRIPT("JavaScript", "javascript", "js"),
    KOTLIN("Kotlin", "kotlin", "kt")
}

enum class NotionSectionType(val titleFr: String) {
    INTRODUCTION("Introduction"),
    THEORY("Théorie"),
    EXAMPLES("Exemples"),
    DEMONSTRATION("Démonstration"),
    EXERCISE("Exercice pratique"),
    QUIZ("Quiz de compréhension"),
    COMMON_MISTAKES("Erreurs fréquentes"),
    BEST_PRACTICES("Bonnes pratiques"),
    SUMMARY("Résumé"),
    REVISION("Révision")
}

data class CodeExample(
    val title: String,
    val explanation: String,
    val language: ProgrammingLanguage,
    val code: String,
    val expectedOutput: String = ""
)

data class ExerciseSpec(
    val id: String,
    val title: String,
    val statement: String,
    val language: ProgrammingLanguage,
    val starterCode: String,
    val hints: List<String>,
    val solutionCode: String,
    val requiredPatterns: List<String>,
    val forbiddenPatterns: List<String> = emptyList(),
    val expectedConsoleSnippet: String = ""
)

enum class QuizType {
    SINGLE_CHOICE,
    CODE_PREDICTION
}

data class QuizQuestionSpec(
    val id: String,
    val type: QuizType,
    val prompt: String,
    val codeSnippet: String? = null,
    val options: List<String>,
    val correctIndex: Int,
    val explanationFr: String
)

data class DiagramSpec(
    val title: String,
    val mermaidCode: String,
    val nodes: List<DiagramNode>,
    val altDescription: String
)

data class DiagramNode(
    val id: String,
    val label: String,
    val subLabel: String = "",
    val isHighlighted: Boolean = false
)

data class NotionSection(
    val type: NotionSectionType,
    val headline: String,
    val bodyMarkdown: String,
    val simplifiedMarkdown: String? = null,
    val examples: List<CodeExample> = emptyList(),
    val diagram: DiagramSpec? = null,
    val htmlDemo: String? = null,
    val exercise: ExerciseSpec? = null,
    val quiz: List<QuizQuestionSpec> = emptyList(),
    val bulletPoints: List<String> = emptyList()
)

data class Notion(
    val id: String,
    val courseId: String,
    val title: String,
    val description: String,
    val prerequisites: List<String>,
    val estimatedMinutes: Int,
    val orderIndex: Int,
    val difficultyLabel: String,
    val language: ProgrammingLanguage,
    val sections: List<NotionSection>
)

data class Course(
    val id: String,
    val title: String,
    val subtitle: String,
    val language: ProgrammingLanguage,
    val difficultyRange: String,
    val orderIndex: Int
)

data class UserLearningProfile(
    val displayName: String = "",
    val evaluatedLevel: String = "",
    val learningStyle: LearningStyle = LearningStyle.MIXED,
    val preferredPace: LearningPace = LearningPace.MEDIUM,
    val dailyGoalMinutes: Int = 30,
    val primaryGoal: String = "",
    val focusLanguageId: String = "",
    val onboardingCompleted: Boolean = false,
    val createdAtMillis: Long = 0L
)

data class NotionMasteryRecord(
    val notionId: String,
    val masteryLevel: MasteryLevel = MasteryLevel.UNSEEN,
    val successCount: Int = 0,
    val errorCount: Int = 0,
    val lastPracticedAtMillis: Long = 0L,
    val nextReviewAtMillis: Long = 0L,
    val evidence: String = "",
    val markedForReview: Boolean = false,
    val isFavorite: Boolean = false
)

data class ErrorPatternRecord(
    val id: Long = 0,
    val notionId: String,
    val errorType: String,
    val description: String,
    val frequency: Int = 1,
    val lastOccurredAtMillis: Long = 0L,
    val resolved: Boolean = false
)

enum class ProjectStatus(val labelFr: String) {
    NOT_STARTED("À démarrer"),
    IN_PROGRESS("En cours"),
    COMPLETED("Terminé")
}

data class UserProjectRecord(
    val id: Long = 0,
    val title: String,
    val description: String,
    val language: ProgrammingLanguage,
    val code: String,
    val checklistItems: List<String>,
    val completedChecklistIndices: Set<Int>,
    val status: ProjectStatus,
    val aiReviewNotes: String = "",
    val updatedAtMillis: Long = 0L
)

data class NoteRecord(
    val id: Long = 0,
    val notionId: String,
    val content: String,
    val updatedAtMillis: Long = 0L
)

enum class ChatSender {
    USER, MENTOR
}

data class ChatMessageRecord(
    val id: Long = 0,
    val sender: ChatSender,
    val text: String,
    val notionContextId: String? = null,
    val renderPayloadJson: String? = null,
    val isPinned: Boolean = false,
    val isPlaceholderNotice: Boolean = false,
    val createdAtMillis: Long = 0L
)
