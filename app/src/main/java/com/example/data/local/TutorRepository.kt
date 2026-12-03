package com.example.data.local

import com.example.domain.model.ChatMessageRecord
import com.example.domain.model.ChatSender
import com.example.domain.model.ErrorPatternRecord
import com.example.domain.model.LearningPace
import com.example.domain.model.LearningStyle
import com.example.domain.model.MasteryLevel
import com.example.domain.model.NoteRecord
import com.example.domain.model.NotionMasteryRecord
import com.example.domain.model.ProgrammingLanguage
import com.example.domain.model.ProjectStatus
import com.example.domain.model.UserLearningProfile
import com.example.domain.model.UserProjectRecord
import kotlinx.coroutines.flow.Flow
import kotlinx.coroutines.flow.map

class TutorRepository(
    private val dao: AetherDao,
    private val prefs: AppPreferences
) {
    val preferencesState: Flow<AppPreferencesState> = prefs.state

    val userProfile: Flow<UserLearningProfile?> = dao.observeUserProfile().map { entity ->
        entity?.let {
            UserLearningProfile(
                displayName = it.displayName,
                evaluatedLevel = it.evaluatedLevel,
                learningStyle = LearningStyle.entries.firstOrNull { s -> s.name == it.learningStyle } ?: LearningStyle.MIXED,
                preferredPace = LearningPace.entries.firstOrNull { p -> p.name == it.preferredPace } ?: LearningPace.MEDIUM,
                dailyGoalMinutes = it.dailyGoalMinutes,
                primaryGoal = it.primaryGoal,
                focusLanguageId = it.focusLanguageId,
                onboardingCompleted = it.onboardingCompleted,
                createdAtMillis = it.createdAtMillis
            )
        }
    }

    val masteryMap: Flow<Map<String, NotionMasteryRecord>> = dao.observeAllMastery().map { list ->
        list.associate { entity ->
            entity.notionId to NotionMasteryRecord(
                notionId = entity.notionId,
                masteryLevel = MasteryLevel.entries.firstOrNull { m -> m.name == entity.masteryLevel } ?: MasteryLevel.UNSEEN,
                successCount = entity.successCount,
                errorCount = entity.errorCount,
                lastPracticedAtMillis = entity.lastPracticedAtMillis,
                nextReviewAtMillis = entity.nextReviewAtMillis,
                evidence = entity.evidence,
                markedForReview = entity.markedForReview,
                isFavorite = entity.isFavorite
            )
        }
    }

    val errorPatterns: Flow<List<ErrorPatternRecord>> = dao.observeErrorPatterns().map { list ->
        list.map {
            ErrorPatternRecord(
                id = it.id,
                notionId = it.notionId,
                errorType = it.errorType,
                description = it.description,
                frequency = it.frequency,
                lastOccurredAtMillis = it.lastOccurredAtMillis,
                resolved = it.resolved
            )
        }
    }

    val projects: Flow<List<UserProjectRecord>> = dao.observeProjects().map { list ->
        list.map { entity ->
            val checklist = if (entity.checklistSerialized.isBlank()) {
                emptyList()
            } else {
                entity.checklistSerialized.split("\n|||\n")
            }
            val completed = entity.completedIndicesSerialized
                .split(",")
                .mapNotNull { it.trim().toIntOrNull() }
                .toSet()
            UserProjectRecord(
                id = entity.id,
                title = entity.title,
                description = entity.description,
                language = ProgrammingLanguage.entries.firstOrNull { it.slug == entity.languageSlug }
                    ?: ProgrammingLanguage.PYTHON,
                code = entity.code,
                checklistItems = checklist,
                completedChecklistIndices = completed,
                status = ProjectStatus.entries.firstOrNull { it.name == entity.status }
                    ?: ProjectStatus.IN_PROGRESS,
                aiReviewNotes = entity.aiReviewNotes,
                updatedAtMillis = entity.updatedAtMillis
            )
        }
    }

    val notes: Flow<List<NoteRecord>> = dao.observeAllNotes().map { list ->
        list.map {
            NoteRecord(
                id = it.id,
                notionId = it.notionId,
                content = it.content,
                updatedAtMillis = it.updatedAtMillis
            )
        }
    }

    val chatMessages: Flow<List<ChatMessageRecord>> = dao.observeChatMessages().map { list ->
        list.map {
            ChatMessageRecord(
                id = it.id,
                sender = ChatSender.entries.firstOrNull { s -> s.name == it.sender } ?: ChatSender.MENTOR,
                text = it.text,
                notionContextId = it.notionContextId,
                renderPayloadJson = it.renderPayloadJson,
                isPinned = it.isPinned,
                isPlaceholderNotice = it.isPlaceholderNotice,
                createdAtMillis = it.createdAtMillis
            )
        }
    }

    fun observeSnapshots(contextKey: String): Flow<List<CodeSnapshotEntity>> = dao.observeSnapshots(contextKey)

    suspend fun saveProfile(profile: UserLearningProfile) {
        dao.upsertUserProfile(
            UserProfileEntity(
                id = 1,
                displayName = profile.displayName.trim(),
                evaluatedLevel = profile.evaluatedLevel,
                learningStyle = profile.learningStyle.name,
                preferredPace = profile.preferredPace.name,
                dailyGoalMinutes = profile.dailyGoalMinutes,
                primaryGoal = profile.primaryGoal.trim(),
                focusLanguageId = profile.focusLanguageId,
                onboardingCompleted = profile.onboardingCompleted,
                createdAtMillis = if (profile.createdAtMillis == 0L) System.currentTimeMillis() else profile.createdAtMillis
            )
        )
    }

    suspend fun updateMastery(
        notionId: String,
        newLevel: MasteryLevel,
        evidence: String,
        isSuccess: Boolean
    ) {
        val now = System.currentTimeMillis()
        val existing = dao.getMasteryByNotion(notionId)
        val currentRank = MasteryLevel.entries.firstOrNull { it.name == existing?.masteryLevel }?.rank ?: 0
        val finalLevel = if (newLevel.rank >= currentRank) newLevel else MasteryLevel.entries.first { it.rank == currentRank }
        // Spaced repetition interval: 1 day for familiar, 3 days for competent, 7 days for mastered, 14 for expert
        val reviewDelayDays = when (finalLevel) {
            MasteryLevel.UNSEEN, MasteryLevel.SEEN -> 1L
            MasteryLevel.FAMILIAR -> 1L
            MasteryLevel.COMPETENT -> 3L
            MasteryLevel.MASTERED -> 7L
            MasteryLevel.EXPERT -> 14L
        }
        val nextReview = now + reviewDelayDays * 24L * 60L * 60L * 1000L
        dao.upsertMastery(
            NotionMasteryEntity(
                notionId = notionId,
                masteryLevel = finalLevel.name,
                successCount = (existing?.successCount ?: 0) + if (isSuccess) 1 else 0,
                errorCount = (existing?.errorCount ?: 0) + if (!isSuccess) 1 else 0,
                lastPracticedAtMillis = now,
                nextReviewAtMillis = nextReview,
                evidence = evidence,
                markedForReview = if (finalLevel.allowsProgression() && isSuccess) false else (existing?.markedForReview ?: false),
                isFavorite = existing?.isFavorite ?: false
            )
        )
        if (isSuccess && finalLevel.allowsProgression()) {
            dao.resolveErrorsForNotion(notionId)
        }
        val epochDay = now / (24L * 60L * 60L * 1000L)
        prefs.recordStudyActivity(minutesDelta = if (isSuccess) 5 else 2, epochDay = epochDay)
    }

    suspend fun toggleFavorite(notionId: String) {
        val existing = dao.getMasteryByNotion(notionId)
        dao.upsertMastery(
            NotionMasteryEntity(
                notionId = notionId,
                masteryLevel = existing?.masteryLevel ?: MasteryLevel.UNSEEN.name,
                successCount = existing?.successCount ?: 0,
                errorCount = existing?.errorCount ?: 0,
                lastPracticedAtMillis = existing?.lastPracticedAtMillis ?: 0L,
                nextReviewAtMillis = existing?.nextReviewAtMillis ?: 0L,
                evidence = existing?.evidence ?: "",
                markedForReview = existing?.markedForReview ?: false,
                isFavorite = !(existing?.isFavorite ?: false)
            )
        )
    }

    suspend fun toggleMarkedForReview(notionId: String) {
        val existing = dao.getMasteryByNotion(notionId)
        dao.upsertMastery(
            NotionMasteryEntity(
                notionId = notionId,
                masteryLevel = existing?.masteryLevel ?: MasteryLevel.UNSEEN.name,
                successCount = existing?.successCount ?: 0,
                errorCount = existing?.errorCount ?: 0,
                lastPracticedAtMillis = existing?.lastPracticedAtMillis ?: 0L,
                nextReviewAtMillis = existing?.nextReviewAtMillis ?: 0L,
                evidence = existing?.evidence ?: "",
                markedForReview = !(existing?.markedForReview ?: false),
                isFavorite = existing?.isFavorite ?: false
            )
        )
    }

    suspend fun recordErrorPattern(notionId: String, errorType: String, description: String) {
        val now = System.currentTimeMillis()
        val existing = dao.findErrorPattern(notionId, errorType)
        dao.upsertErrorPattern(
            ErrorPatternEntity(
                id = existing?.id ?: 0L,
                notionId = notionId,
                errorType = errorType,
                description = description,
                frequency = (existing?.frequency ?: 0) + 1,
                lastOccurredAtMillis = now,
                resolved = false
            )
        )
    }

    suspend fun saveProject(project: UserProjectRecord): Long {
        return dao.upsertProject(
            UserProjectEntity(
                id = project.id,
                title = project.title,
                description = project.description,
                languageSlug = project.language.slug,
                code = project.code,
                checklistSerialized = project.checklistItems.joinToString("\n|||\n"),
                completedIndicesSerialized = project.completedChecklistIndices.joinToString(","),
                status = project.status.name,
                aiReviewNotes = project.aiReviewNotes,
                updatedAtMillis = System.currentTimeMillis()
            )
        )
    }

    suspend fun deleteProject(id: Long) = dao.deleteProject(id)

    suspend fun saveNote(notionId: String, content: String, existingId: Long = 0L) {
        dao.upsertNote(
            NoteEntity(
                id = existingId,
                notionId = notionId,
                content = content,
                updatedAtMillis = System.currentTimeMillis()
            )
        )
    }

    suspend fun appendChatMessage(message: ChatMessageRecord): Long {
        return dao.insertChatMessage(
            ChatMessageEntity(
                id = message.id,
                sender = message.sender.name,
                text = message.text,
                notionContextId = message.notionContextId,
                renderPayloadJson = message.renderPayloadJson,
                isPinned = message.isPinned,
                isPlaceholderNotice = message.isPlaceholderNotice,
                createdAtMillis = if (message.createdAtMillis == 0L) System.currentTimeMillis() else message.createdAtMillis
            )
        )
    }

    suspend fun togglePinMessage(id: Long, currentlyPinned: Boolean) {
        dao.setChatMessagePinned(id, !currentlyPinned)
    }

    suspend fun saveCodeSnapshot(contextKey: String, language: ProgrammingLanguage, code: String) {
        dao.insertCodeSnapshot(
            CodeSnapshotEntity(
                contextKey = contextKey,
                languageSlug = language.slug,
                code = code,
                savedAtMillis = System.currentTimeMillis()
            )
        )
    }

    suspend fun saveLastPosition(notionId: String, sectionIndex: Int) {
        prefs.saveLastPosition(notionId, sectionIndex)
    }

    suspend fun setThemeMode(mode: com.example.ui.theme.ThemeMode) = prefs.setThemeMode(mode)
    suspend fun setFontScale(scale: Float) = prefs.setFontScaleMultiplier(scale)
    suspend fun setReducedMotion(enabled: Boolean) = prefs.setReducedMotion(enabled)
    suspend fun setFocusMode(enabled: Boolean) = prefs.setFocusMode(enabled)
    suspend fun setAiProactivityHigh(high: Boolean) = prefs.setAiProactivityHigh(high)
    suspend fun setGeminiApiKey(rawKey: String) = prefs.setGeminiApiKey(rawKey)
    suspend fun clearGeminiApiKey() = prefs.clearGeminiApiKey()
    suspend fun setGeminiModelId(modelId: String) = prefs.setGeminiModelId(modelId)

    suspend fun clearChatHistory() = dao.clearChatMessages()

    suspend fun resetAllUserData() {
        dao.clearUserProfile()
        dao.clearAllMastery()
        dao.clearErrorPatterns()
        dao.clearProjects()
        dao.clearNotes()
        dao.clearChatMessages()
        dao.clearCodeSnapshots()
        prefs.resetAll()
    }
}
