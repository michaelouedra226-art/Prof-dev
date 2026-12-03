package com.example.domain.engine

import com.example.domain.model.ErrorPatternRecord
import com.example.domain.model.LearningPace
import com.example.domain.model.LearningStyle
import com.example.domain.model.MasteryLevel
import com.example.domain.model.Notion
import com.example.domain.model.UserLearningProfile

enum class DecisionIntent {
    SIMPLIFY_AND_VISUALIZE,
    OPEN_QUIZ_CHECK,
    OPEN_CODE_PRACTICE,
    SLOW_DOWN_AND_SUPPORT,
    ACCELERATE_WITH_CHALLENGE,
    UNLOCK_OR_GUIDE,
    ANSWER_QUESTION
}

data class DecisionPlan(
    val intent: DecisionIntent,
    val shouldSimplifyTheory: Boolean = false,
    val shouldInjectDiagram: Boolean = false,
    val shouldOpenQuiz: Boolean = false,
    val shouldOpenEditor: Boolean = false,
    val mentorIntroMessage: String
)

object DecisionEngine {

    fun decideForMessage(
        userMessage: String,
        currentNotion: Notion?,
        masteryLevel: MasteryLevel,
        recentErrors: List<ErrorPatternRecord>,
        profile: UserLearningProfile?
    ): DecisionPlan {
        val normalized = userMessage.lowercase()

        // 1. Frustration / confusion / "je n'ai pas compris"
        if (normalized.contains("pas compris") ||
            normalized.contains("comprends pas") ||
            normalized.contains("perdu") ||
            normalized.contains("bloqué") ||
            normalized.contains("autrement") ||
            normalized.contains("schéma")
        ) {
            return DecisionPlan(
                intent = DecisionIntent.SIMPLIFY_AND_VISUALIZE,
                shouldSimplifyTheory = true,
                shouldInjectDiagram = true,
                mentorIntroMessage = "Pas de souci, on reprend ça sous un angle plus simple avec un schéma clair."
            )
        }

        // 2. Repeated errors -> slow down and scaffold
        val notionErrors = currentNotion?.let { n -> recentErrors.filter { it.notionId == n.id && !it.resolved } }.orEmpty()
        if (notionErrors.sumOf { it.frequency } >= 3) {
            return DecisionPlan(
                intent = DecisionIntent.SLOW_DOWN_AND_SUPPORT,
                shouldSimplifyTheory = true,
                shouldOpenEditor = true,
                mentorIntroMessage = "Je remarque quelques hésitations répétées sur cette notion. On va la consolider étape par étape dans l'éditeur."
            )
        }

        // 3. User asks to advance or verify understanding
        if (normalized.contains("quiz") || normalized.contains("j'ai compris") || normalized.contains("suivant") || normalized.contains("tester")) {
            return if (!masteryLevel.allowsProgression() && currentNotion != null) {
                DecisionPlan(
                    intent = DecisionIntent.OPEN_QUIZ_CHECK,
                    shouldOpenQuiz = true,
                    mentorIntroMessage = "Avant de passer à la suite, vérifions ta maîtrise réelle avec un rapide contrôle."
                )
            } else {
                DecisionPlan(
                    intent = DecisionIntent.UNLOCK_OR_GUIDE,
                    mentorIntroMessage = "Ta maîtrise est validée ! Je peux t'ouvrir la notion suivante dès que tu veux."
                )
            }
        }

        // 4. User wants to code / practice
        if (normalized.contains("coder") || normalized.contains("exercice") || normalized.contains("essayer") || normalized.contains("éditeur")) {
            return DecisionPlan(
                intent = DecisionIntent.OPEN_CODE_PRACTICE,
                shouldOpenEditor = true,
                mentorIntroMessage = "Parfait, passons directement à la pratique dans l'éditeur."
            )
        }

        // 5. Fast learner or visual learner tailoring
        if (profile?.preferredPace == LearningPace.FAST && masteryLevel.rank >= MasteryLevel.FAMILIAR.rank) {
            return DecisionPlan(
                intent = DecisionIntent.ACCELERATE_WITH_CHALLENGE,
                shouldOpenEditor = true,
                mentorIntroMessage = "Tu progresses vite : voici un défi pratique pour valider ta maîtrise."
            )
        }

        return DecisionPlan(
            intent = DecisionIntent.ANSWER_QUESTION,
            shouldInjectDiagram = profile?.learningStyle == LearningStyle.VISUAL,
            mentorIntroMessage = "Voici une explication ciblée adaptée à ton contexte actuel."
        )
    }
}
