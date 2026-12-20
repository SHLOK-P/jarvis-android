package com.example.jarvis.data

import android.content.Context
import androidx.room.Database
import androidx.room.Room
import androidx.room.RoomDatabase
import com.example.jarvis.data.ConversationMessage

@Database(entities = [ConversationMessage::class], version = 1, exportSchemas = false)
abstract class JarvisRoomDatabase : RoomDatabase() {

    /** DAO for accessing conversation messages */
    abstract fun conversationMessageDao(): ConversationMessageDao

    /** Singleton database instance */
    @Volatile
    private var INSTANCE: JarvisRoomDatabase? = null

    fun getInstance(context: Context): JarvisRoomDatabase {
        synchronized(this) {
            INSTANCE ?: run {
                INSTANCE = Room.databaseBuilder(
                    context.applicationContext,
                    JarvisRoomDatabase::class.java,
                    "jarvis_database"
                ).build()
            }
            return INSTANCE!!
        }
    }

    /** Close the database instance */
    fun closeInstance() {
        INSTANCE?.close()
        INSTANCE = null
    }
}