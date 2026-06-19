package com.memoryos.app.core.database

import androidx.room.Database
import androidx.room.RoomDatabase
import androidx.room.TypeConverters
import com.memoryos.app.data.local.dao.AudioChunkDao
import com.memoryos.app.data.local.dao.ConversationSessionDao
import com.memoryos.app.data.local.dao.MemoryDao
import com.memoryos.app.data.local.dao.PersonDao
import com.memoryos.app.data.local.dao.RecapDao
import com.memoryos.app.data.local.dao.TagDao
import com.memoryos.app.data.local.dao.TaskDao
import com.memoryos.app.data.local.dao.TranscriptDao
import com.memoryos.app.data.local.entity.AudioChunkEntity
import com.memoryos.app.data.local.entity.ConversationSessionEntity
import com.memoryos.app.data.local.entity.DailyRecapEntity
import com.memoryos.app.data.local.entity.MemoryEntity
import com.memoryos.app.data.local.entity.PersonEntity
import com.memoryos.app.data.local.entity.TagEntity
import com.memoryos.app.data.local.entity.TaskEntity
import com.memoryos.app.data.local.entity.TranscriptEntity

@Database(
    entities = [
        AudioChunkEntity::class,
        TranscriptEntity::class,
        MemoryEntity::class,
        PersonEntity::class,
        TaskEntity::class,
        TagEntity::class,
        ConversationSessionEntity::class,
        DailyRecapEntity::class,
        com.memoryos.app.data.local.entity.MemoryFtsEntity::class
    ],
    version = 1,
    exportSchema = false
)
@TypeConverters(AppTypeConverters::class)
abstract class MemoryOsDatabase : RoomDatabase() {
    abstract fun audioChunkDao(): AudioChunkDao
    abstract fun transcriptDao(): TranscriptDao
    abstract fun memoryDao(): MemoryDao
    abstract fun personDao(): PersonDao
    abstract fun taskDao(): TaskDao
    abstract fun tagDao(): TagDao
    abstract fun conversationSessionDao(): ConversationSessionDao
    abstract fun recapDao(): RecapDao
}
