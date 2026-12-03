package com.example.data.local

import androidx.room.Dao
import androidx.room.Insert
import androidx.room.OnConflictStrategy
import androidx.room.Query
import kotlinx.coroutines.flow.Flow

@Dao
interface AetherDao {
    // User Profile
    @Query("SELECT * FROM user_profile WHERE id = 1")
    fun observeUserProfile(): Flow<UserProfileEntity?>

    @Insert(onConflict = OnConflictStrategy.REPLACE)
    suspend fun upsertUserProfile(profile: UserProfileEntity)

    @Query("DELETE FROM user_profile")
    suspend fun clearUserProfile()

    // Mastery
    @Query("SELECT * FROM notion_mastery")
    fun observeAllMastery(): Flow<List<NotionMasteryEntity>>

    @Query("SELECT * FROM notion_mastery WHERE notionId = :notionId")
    suspend fun getMasteryByNotion(notionId: String): NotionMasteryEntity?

    @Insert(onConflict = OnConflictStrategy.REPLACE)
    suspend fun upsertMastery(entity: NotionMasteryEntity)

    @Query("DELETE FROM notion_mastery")
    suspend fun clearAllMastery()

    // Error Patterns
    @Query("SELECT * FROM error_patterns ORDER BY lastOccurredAtMillis DESC")
    fun observeErrorPatterns(): Flow<List<ErrorPatternEntity>>

    @Query("SELECT * FROM error_patterns WHERE notionId = :notionId AND errorType = :errorType LIMIT 1")
    suspend fun findErrorPattern(notionId: String, errorType: String): ErrorPatternEntity?

    @Insert(onConflict = OnConflictStrategy.REPLACE)
    suspend fun upsertErrorPattern(entity: ErrorPatternEntity)

    @Query("UPDATE error_patterns SET resolved = 1 WHERE notionId = :notionId")
    suspend fun resolveErrorsForNotion(notionId: String)

    @Query("DELETE FROM error_patterns")
    suspend fun clearErrorPatterns()

    // Projects
    @Query("SELECT * FROM user_projects ORDER BY updatedAtMillis DESC")
    fun observeProjects(): Flow<List<UserProjectEntity>>

    @Insert(onConflict = OnConflictStrategy.REPLACE)
    suspend fun upsertProject(entity: UserProjectEntity): Long

    @Query("DELETE FROM user_projects WHERE id = :id")
    suspend fun deleteProject(id: Long)

    @Query("DELETE FROM user_projects")
    suspend fun clearProjects()

    // Notes
    @Query("SELECT * FROM notion_notes ORDER BY updatedAtMillis DESC")
    fun observeAllNotes(): Flow<List<NoteEntity>>

    @Query("SELECT * FROM notion_notes WHERE notionId = :notionId LIMIT 1")
    fun observeNoteForNotion(notionId: String): Flow<NoteEntity?>

    @Insert(onConflict = OnConflictStrategy.REPLACE)
    suspend fun upsertNote(entity: NoteEntity)

    @Query("DELETE FROM notion_notes")
    suspend fun clearNotes()

    // Chat Messages
    @Query("SELECT * FROM chat_messages ORDER BY createdAtMillis ASC, id ASC")
    fun observeChatMessages(): Flow<List<ChatMessageEntity>>

    @Insert(onConflict = OnConflictStrategy.REPLACE)
    suspend fun insertChatMessage(entity: ChatMessageEntity): Long

    @Query("UPDATE chat_messages SET isPinned = :pinned WHERE id = :id")
    suspend fun setChatMessagePinned(id: Long, pinned: Boolean)

    @Query("DELETE FROM chat_messages")
    suspend fun clearChatMessages()

    // Code Snapshots
    @Query("SELECT * FROM code_snapshots WHERE contextKey = :contextKey ORDER BY savedAtMillis DESC LIMIT 10")
    fun observeSnapshots(contextKey: String): Flow<List<CodeSnapshotEntity>>

    @Insert(onConflict = OnConflictStrategy.REPLACE)
    suspend fun insertCodeSnapshot(entity: CodeSnapshotEntity)

    @Query("DELETE FROM code_snapshots")
    suspend fun clearCodeSnapshots()
}
