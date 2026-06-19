package com.axiora.app.di

import android.content.Context
import androidx.room.Room
import com.axiora.app.core.ai.llm.LLMProvider
import com.axiora.app.core.ai.transcription.OfflineTranscriptionManager
import com.axiora.app.core.ai.transcription.TranscriptionManager
import com.axiora.app.core.audio.EnergyBasedVadEngine
import com.axiora.app.core.audio.VadEngine
import com.axiora.app.core.database.AxioraDatabase
import com.axiora.app.core.embeddings.EmbeddingService
import com.axiora.app.core.embeddings.HashingEmbeddingService
import com.axiora.app.data.local.dao.AudioChunkDao
import com.axiora.app.data.local.dao.ConversationSessionDao
import com.axiora.app.data.local.dao.MemoryDao
import com.axiora.app.data.local.dao.PersonDao
import com.axiora.app.data.local.dao.RecapDao
import com.axiora.app.data.local.dao.TagDao
import com.axiora.app.data.local.dao.TaskDao
import com.axiora.app.data.local.dao.TranscriptDao
import com.axiora.app.data.repositories.MemoryRepositoryImpl
import com.axiora.app.data.repositories.TaskRepositoryImpl
import com.axiora.app.domain.repository.MemoryRepository
import com.axiora.app.domain.repository.TaskRepository
import dagger.Binds
import dagger.Module
import dagger.Provides
import dagger.hilt.InstallIn
import dagger.hilt.android.qualifiers.ApplicationContext
import dagger.hilt.components.SingletonComponent
import javax.inject.Singleton

@Module
@InstallIn(SingletonComponent::class)
object DatabaseModule {
    @Provides
    @Singleton
    fun provideDatabase(@ApplicationContext context: Context): AxioraDatabase {
        return Room.databaseBuilder(
            context,
            AxioraDatabase::class.java,
            "axiora.db",
        ).addMigrations(AxioraDatabase.MIGRATION_2_3)
         .fallbackToDestructiveMigration()
         .build()
    }

    @Provides fun provideAudioChunkDao(db: AxioraDatabase): AudioChunkDao = db.audioChunkDao()
    @Provides fun provideTranscriptDao(db: AxioraDatabase): TranscriptDao = db.transcriptDao()
    @Provides fun provideMemoryDao(db: AxioraDatabase): MemoryDao = db.memoryDao()
    @Provides fun providePersonDao(db: AxioraDatabase): PersonDao = db.personDao()
    @Provides fun provideTaskDao(db: AxioraDatabase): TaskDao = db.taskDao()
    @Provides fun provideTagDao(db: AxioraDatabase): TagDao = db.tagDao()
    @Provides fun provideConversationSessionDao(db: AxioraDatabase): ConversationSessionDao = db.conversationSessionDao()
    @Provides fun provideRecapDao(db: AxioraDatabase): RecapDao = db.recapDao()
    @Provides fun provideProjectDao(db: AxioraDatabase): com.axiora.app.data.local.dao.ProjectDao = db.projectDao()
    @Provides fun provideMeetingDao(db: AxioraDatabase): com.axiora.app.data.local.dao.MeetingDao = db.meetingDao()
    @Provides fun provideMemoryLinkDao(db: AxioraDatabase): com.axiora.app.data.local.dao.MemoryLinkDao = db.memoryLinkDao()
    @Provides fun provideActionRecordDao(db: AxioraDatabase): com.axiora.app.data.local.dao.ActionRecordDao = db.actionRecordDao()
    @Provides fun provideDocumentDao(db: AxioraDatabase): com.axiora.app.data.local.dao.DocumentDao = db.documentDao()
    @Provides fun provideCompanyDao(db: AxioraDatabase): com.axiora.app.data.local.dao.CompanyDao = db.companyDao()
    @Provides fun provideCommitmentDao(db: AxioraDatabase): com.axiora.app.data.local.dao.CommitmentDao = db.commitmentDao()
    @Provides fun provideReminderDao(db: AxioraDatabase): com.axiora.app.data.local.dao.ReminderDao = db.reminderDao()
    @Provides fun provideLocationDao(db: AxioraDatabase): com.axiora.app.data.local.dao.LocationDao = db.locationDao()

    @Provides
    @Singleton
    fun provideEmbeddingService(
        @ApplicationContext context: Context
    ): EmbeddingService = com.axiora.app.core.embeddings.OnnxEmbeddingService(context)

    @Provides
    @Singleton
    fun provideVadEngine(): VadEngine = EnergyBasedVadEngine()
}

@Module
@InstallIn(SingletonComponent::class)
abstract class BindModule {
    @Binds abstract fun bindMemoryRepository(impl: MemoryRepositoryImpl): MemoryRepository
    @Binds abstract fun bindTaskRepository(impl: TaskRepositoryImpl): TaskRepository
    @Binds abstract fun bindLlmProvider(impl: com.axiora.app.core.ai.llm.OpenRouterProvider): LLMProvider
    @Binds abstract fun bindTranscriptionManager(impl: com.axiora.app.core.ai.transcription.WhisperTranscriptionManager): TranscriptionManager
    @Binds abstract fun bindLanguageEngine(impl: com.axiora.app.core.engine.LanguageEngineImpl): com.axiora.app.core.engine.LanguageEngine
    @Binds abstract fun bindIntentEngine(impl: com.axiora.app.core.engine.HybridIntentEngine): com.axiora.app.core.engine.IntentEngine
    @Binds abstract fun bindContextEngine(impl: com.axiora.app.core.engine.ContextEngineImpl): com.axiora.app.core.engine.ContextEngine
    @Binds abstract fun bindPlannerEngine(impl: com.axiora.app.core.engine.PlannerEngineImpl): com.axiora.app.core.engine.PlannerEngine
}

@Module
@InstallIn(SingletonComponent::class)
abstract class SkillModule {
    @Binds
    @dagger.multibindings.IntoSet
    abstract fun bindCallContactSkill(impl: com.axiora.app.core.skills.CallContactSkill): com.axiora.app.core.skills.Skill

    @Binds
    @dagger.multibindings.IntoSet
    abstract fun bindScheduleMeetingSkill(impl: com.axiora.app.core.skills.ScheduleMeetingSkill): com.axiora.app.core.skills.Skill

    @Binds
    @dagger.multibindings.IntoSet
    abstract fun bindSendMessageSkill(impl: com.axiora.app.core.skills.SendMessageSkill): com.axiora.app.core.skills.Skill

    @Binds
    @dagger.multibindings.IntoSet
    abstract fun bindConversationalMemorySkill(impl: com.axiora.app.core.skills.ConversationalMemorySkill): com.axiora.app.core.skills.Skill

    @Binds
    @dagger.multibindings.IntoSet
    abstract fun bindCreateTaskSkill(impl: com.axiora.app.core.skills.CreateTaskSkill): com.axiora.app.core.skills.Skill

    @Binds
    @dagger.multibindings.IntoSet
    abstract fun bindCreateReminderSkill(impl: com.axiora.app.core.skills.CreateReminderSkill): com.axiora.app.core.skills.Skill
}
