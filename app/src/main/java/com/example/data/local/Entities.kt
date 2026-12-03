package com.example.data.local

import androidx.room.Entity
import androidx.room.PrimaryKey

@Entity(tableName = "user_profile")
data class UserProfileEntity(
    @PrimaryKey val id: Int = 1,
    val displayName: String,
    val evaluatedLevel: String,
    val learningStyle: String,
    val preferredPace: String,
    val dailyGoalMinutes: Int,
    val primaryGoal: String,
    val focusLanguageId: String,
    val onboardingCompleted: Boolean,
    val createdAtMillis: Long
)

@Entity(tableName = "notion_mastery")
data class NotionMasteryEntity(
    @PrimaryKey val notionId: String,
    val masteryLevel: String,
    val successCount: Int,
    val errorCount: Int,
    val lastPracticedAtMillis: Long,
    val nextReviewAtMillis: Long,
    val evidence: String,
    val markedForReview: Boolean,
    val isFavorite: Boolean
)

@Entity(tableName = "error_patterns")
data class ErrorPatternEntity(
    @PrimaryKey(autoGenerate = true) val id: Long = 0,
    val notionId: String,
    val errorType: String,
    val description: String,
    val frequency: Int,
    val lastOccurredAtMillis: Long,
    val resolved: Boolean
)

@Entity(tableName = "user_projects")
data class UserProjectEntity(
    @PrimaryKey(autoGenerate = true) val id: Long = 0,
    val title: String,
    val description: String,
    val languageSlug: String,
    val code: String,
    val checklistSerialized: String,
    val completedIndicesSerialized: String,
    val status: String,
    val aiReviewNotes: String,
    val updatedAtMillis: Long
)

@Entity(tableName = "notion_notes")
data class NoteEntity(
    @PrimaryKey(autoGenerate = true) val id: Long = 0,
    val notionId: String,
    val content: String,
    val updatedAtMillis: Long
)

@Entity(tableName = "chat_messages")
data class ChatMessageEntity(
    @PrimaryKey(autoGenerate = true) val id: Long = 0,
    val sender: String,
    val text: String,
    val notionContextId: String?,
    val renderPayloadJson: String?,
    val isPinned: Boolean,
    val isPlaceholderNotice: Boolean,
    val createdAtMillis: Long
)

@Entity(tableName = "code_snapshots")
data class CodeSnapshotEntity(
    @PrimaryKey(autoGenerate = true) val id: Long = 0,
    val contextKey: String,
    val languageSlug: String,
    val code: String,
    val savedAtMillis: Long
)
