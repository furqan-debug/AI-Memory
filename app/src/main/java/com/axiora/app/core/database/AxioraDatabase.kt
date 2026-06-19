package com.axiora.app.core.database

import androidx.room.Database
import androidx.room.RoomDatabase
import androidx.room.TypeConverters
import com.axiora.app.data.local.dao.AudioChunkDao
import com.axiora.app.data.local.dao.ConversationSessionDao
import com.axiora.app.data.local.dao.MemoryDao
import com.axiora.app.data.local.dao.PersonDao
import com.axiora.app.data.local.dao.RecapDao
import com.axiora.app.data.local.dao.TagDao
import com.axiora.app.data.local.dao.TaskDao
import com.axiora.app.data.local.dao.TranscriptDao
import com.axiora.app.data.local.entity.AudioChunkEntity
import com.axiora.app.data.local.entity.ConversationSessionEntity
import com.axiora.app.data.local.entity.DailyRecapEntity
import com.axiora.app.data.local.entity.MemoryEntity
import com.axiora.app.data.local.entity.PersonEntity
import com.axiora.app.data.local.entity.TagEntity
import com.axiora.app.data.local.dao.*
import com.axiora.app.data.local.entity.*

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
        ProjectEntity::class,
        MeetingEntity::class,
        MemoryLinkEntity::class,
        DocumentEntity::class,
        CompanyEntity::class,
        CommitmentEntity::class,
        ReminderEntity::class,
        LocationEntity::class,
        ActionRecordEntity::class,
        com.axiora.app.data.local.entity.MemoryFtsEntity::class
    ],
    version = 3,
    exportSchema = false
)
@TypeConverters(AppTypeConverters::class)
abstract class AxioraDatabase : RoomDatabase() {
    abstract fun audioChunkDao(): AudioChunkDao
    abstract fun transcriptDao(): TranscriptDao
    abstract fun memoryDao(): MemoryDao
    abstract fun personDao(): PersonDao
    abstract fun taskDao(): TaskDao
    abstract fun tagDao(): TagDao
    abstract fun conversationSessionDao(): ConversationSessionDao
    abstract fun recapDao(): RecapDao
    abstract fun projectDao(): ProjectDao
    abstract fun meetingDao(): MeetingDao
    abstract fun memoryLinkDao(): MemoryLinkDao
    abstract fun actionRecordDao(): ActionRecordDao
    abstract fun documentDao(): DocumentDao
    abstract fun companyDao(): CompanyDao
    abstract fun commitmentDao(): CommitmentDao
    abstract fun reminderDao(): ReminderDao
    abstract fun locationDao(): LocationDao

    companion object {
        val MIGRATION_2_3 = object : androidx.room.migration.Migration(2, 3) {
            override fun migrate(database: androidx.sqlite.db.SupportSQLiteDatabase) {
                // Documents
                database.execSQL("CREATE TABLE IF NOT EXISTS `documents` (`id` TEXT NOT NULL, `title` TEXT NOT NULL, `filePath` TEXT, `uri` TEXT, `summary` TEXT, `timestamp` INTEGER NOT NULL, PRIMARY KEY(`id`))")
                // Companies
                database.execSQL("CREATE TABLE IF NOT EXISTS `companies` (`id` TEXT NOT NULL, `name` TEXT NOT NULL, `industry` TEXT, `website` TEXT, PRIMARY KEY(`id`))")
                // Commitments
                database.execSQL("CREATE TABLE IF NOT EXISTS `commitments` (`id` TEXT NOT NULL, `description` TEXT NOT NULL, `promisedToId` TEXT, `dueDate` INTEGER, `isFulfilled` INTEGER NOT NULL, `timestamp` INTEGER NOT NULL, PRIMARY KEY(`id`))")
                // Reminders
                database.execSQL("CREATE TABLE IF NOT EXISTS `reminders` (`id` TEXT NOT NULL, `text` TEXT NOT NULL, `triggerTime` INTEGER NOT NULL, `isFired` INTEGER NOT NULL, `creationTime` INTEGER NOT NULL, PRIMARY KEY(`id`))")
                // Locations
                database.execSQL("CREATE TABLE IF NOT EXISTS `locations` (`id` TEXT NOT NULL, `name` TEXT NOT NULL, `address` TEXT, `latitude` REAL, `longitude` REAL, PRIMARY KEY(`id`))")
                // Action Records
                database.execSQL("CREATE TABLE IF NOT EXISTS `action_records` (`id` TEXT NOT NULL, `userCommand` TEXT NOT NULL, `normalizedCommand` TEXT NOT NULL, `executionPlanJson` TEXT NOT NULL, `skillsUsed` TEXT NOT NULL, `toolsUsed` TEXT NOT NULL, `status` TEXT NOT NULL, `resultMessage` TEXT NOT NULL, `timestamp` INTEGER NOT NULL, `latencyMs` INTEGER NOT NULL, PRIMARY KEY(`id`))")
            }
        }
    }
}
