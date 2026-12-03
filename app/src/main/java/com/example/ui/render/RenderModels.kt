package com.example.ui.render

import com.example.domain.model.CodeExample
import com.example.domain.model.DiagramSpec
import com.example.domain.model.ExerciseSpec
import com.example.domain.model.NotionSectionType
import com.example.domain.model.QuizQuestionSpec

/**
 * Render Tree nodes interpreted by the Render Engine (RENDER_ENGINE.md).
 */
sealed interface RenderNode {
    data class MarkdownNode(val text: String, val isSimplified: Boolean = false) : RenderNode
    data class CodeBlockNode(val example: CodeExample) : RenderNode
    data class DiagramNodeBlock(val diagram: DiagramSpec) : RenderNode
    data class HtmlPreviewNode(val title: String, val html: String) : RenderNode
    data class BulletListNode(val items: List<String>, val isWarning: Boolean = false) : RenderNode
    data class ExerciseLaunchNode(val exercise: ExerciseSpec) : RenderNode
    data class QuizNode(val questions: List<QuizQuestionSpec>) : RenderNode
}

/**
 * Smart UI state for a Notion screen (SMART_UI.md).
 * Tracks AI-triggered mutations while always preserving an Undo/Reset door.
 */
data class SmartUiState(
    val simplifiedSections: Set<NotionSectionType> = emptySet(),
    val hiddenSections: Set<NotionSectionType> = emptySet(),
    val injectedDiagrams: Set<NotionSectionType> = emptySet(),
    val highlightedSection: NotionSectionType? = null,
    val lastChangeReason: String? = null
) {
    val hasActiveAdaptations: Boolean
        get() = simplifiedSections.isNotEmpty() ||
            hiddenSections.isNotEmpty() ||
            injectedDiagrams.isNotEmpty() ||
            highlightedSection != null
}
