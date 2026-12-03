package com.example.domain.engine

import com.example.domain.curriculum.CurriculumCatalog
import com.example.domain.model.MasteryLevel
import com.example.domain.model.Notion
import com.example.domain.model.NotionMasteryRecord
import com.example.domain.model.UserLearningProfile

sealed class ProgressionGateResult {
    data object Allowed : ProgressionGateResult()
    data class BlockedByPrerequisites(val missingPrerequisites: List<Notion>) : ProgressionGateResult()
}

object ProgressionEngine {

    fun getMasteryLevel(notionId: String, masteryMap: Map<String, NotionMasteryRecord>): MasteryLevel {
        return masteryMap[notionId]?.masteryLevel ?: MasteryLevel.UNSEEN
    }

    fun isNotionUnlocked(notion: Notion, masteryMap: Map<String, NotionMasteryRecord>): Boolean {
        if (notion.prerequisites.isEmpty()) return true
        return notion.prerequisites.all { prereqId ->
            getMasteryLevel(prereqId, masteryMap).allowsProgression()
        }
    }

    fun checkGate(notionId: String, masteryMap: Map<String, NotionMasteryRecord>): ProgressionGateResult {
        val notion = CurriculumCatalog.getNotion(notionId) ?: return ProgressionGateResult.Allowed
        val missing = notion.prerequisites.mapNotNull { prereqId ->
            val level = getMasteryLevel(prereqId, masteryMap)
            if (!level.allowsProgression()) CurriculumCatalog.getNotion(prereqId) else null
        }
        return if (missing.isEmpty()) {
            ProgressionGateResult.Allowed
        } else {
            ProgressionGateResult.BlockedByPrerequisites(missing)
        }
    }

    fun canAdvanceFromNotion(notionId: String, masteryMap: Map<String, NotionMasteryRecord>): Boolean {
        return getMasteryLevel(notionId, masteryMap).allowsProgression()
    }

    /**
     * Recommends the next optimal notion based on:
     * 1. Due spaced-repetition or marked-for-review notions
     * 2. Active unlocked notions in the user's focus course
     * 3. Next unlocked unmastered notion across all courses
     */
    fun recommendNextNotion(
        profile: UserLearningProfile?,
        masteryMap: Map<String, NotionMasteryRecord>,
        nowMillis: Long = System.currentTimeMillis()
    ): Notion {
        val allNotions = CurriculumCatalog.allNotions
        // 1. Marked for review or spaced repetition due
        val reviewCandidate = allNotions.firstOrNull { notion ->
            val record = masteryMap[notion.id]
            record != null && (
                record.markedForReview ||
                    (record.masteryLevel.allowsProgression() && record.nextReviewAtMillis in 1 until nowMillis)
                )
        }
        if (reviewCandidate != null) return reviewCandidate

        val focusCourseId = profile?.focusLanguageId?.takeIf { it.isNotBlank() }

        // 2. Unlocked & not yet competent in focus course
        if (focusCourseId != null) {
            val focusCandidate = CurriculumCatalog.notionsForCourse(focusCourseId).firstOrNull { notion ->
                isNotionUnlocked(notion, masteryMap) && !getMasteryLevel(notion.id, masteryMap).allowsProgression()
            }
            if (focusCandidate != null) return focusCandidate
        }

        // 3. Any unlocked & not yet competent notion
        val anyUnlocked = allNotions.firstOrNull { notion ->
            isNotionUnlocked(notion, masteryMap) && !getMasteryLevel(notion.id, masteryMap).allowsProgression()
        }
        return anyUnlocked ?: allNotions.first()
    }

    fun computeGlobalMasteryRatio(masteryMap: Map<String, NotionMasteryRecord>): Float {
        val total = CurriculumCatalog.allNotions.size
        if (total == 0) return 0f
        val masteredCount = CurriculumCatalog.allNotions.count { notion ->
            getMasteryLevel(notion.id, masteryMap).allowsProgression()
        }
        return masteredCount.toFloat() / total.toFloat()
    }
}
