package com.example.jarvis.data

import androidx.room.Dao
import androidx.room.Insert
import androidx.room.OnConflictStrategy
import androidx.room.Query
import java.util.List

@Dao
interface ConversationMessageDao {

    /** Insert a message (replace if exists) */
    @Insert(onConflict = OnConflictStrategy.REPLACE)
    suspend fun insert(message: ConversationMessage)

    /** Insert multiple messages */
    @Insert(onConflict = OnConflictStrategy.REPLACE)
    suspend fun insertAll(vararg messages: ConversationMessage)

    /** Get all messages ordered by timestamp (oldest first) */
    @Query("SELECT * FROM conversation_messages ORDER BY timestamp ASC")
    fun getAll(): List<ConversationMessage>

    /** Get the last message */
    @Query("SELECT * FROM conversation_messages ORDER BY timestamp DESC LIMIT 1")
    fun getLast(): ConversationMessage?

    /** Delete all messages */
    @Query("DELETE FROM conversation_messages")
    suspend fun clearAll()

    /** Count all messages */
    @Query("SELECT COUNT(*) FROM conversation_messages")
    fun count(): Long

    /** Delete messages older than a certain time */
    @Query("DELETE FROM conversation_messages WHERE timestamp < :threshold")
    suspend fun deleteOlderThan(threshold: Long)
}