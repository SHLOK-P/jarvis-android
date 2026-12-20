package com.example.jarvis.data

import androidx.room.ColumnInfo
import androidx.room.Entity
import androidx.room.PrimaryKey

/**
 * Entity representing a single conversation message.
 * Stored in Room database for conversation history.
 */
@Entity(tableName = "conversation_messages")
data class ConversationMessage(

    /** Unique identifier for the message */
    @PrimaryKey(autoGenerate = true)
    var id: Int = 0,

    /** Role of the message sender (user or assistant) */
    @ColumnInfo(name = "role")
    var role: String = "user",

    /** The content/text of the message */
    @ColumnInfo(name = "content")
    var content: String = "",

    /** Timestamp when the message was created */
    @ColumnInfo(name = "timestamp")
    var timestamp: Long = System.currentTimeMillis(),

    /** Optional metadata (e.g., model name, latency, tokens used) */
    @ColumnInfo(name = "metadata")
    var metadata: String = ""
)