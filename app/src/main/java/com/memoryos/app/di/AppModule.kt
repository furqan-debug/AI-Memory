package com.memoryos.app.di

import android.content.Context
import androidx.room.Room
import com.memoryos.app.core.ai.llm.LLMProvider
import com.memoryos.app.core.ai.transcription.OfflineTranscriptionManager
import com.memoryos.app.core.ai.transcription.TranscriptionManager
import com.memoryos.app.core.audio.EnergyBasedVadEngine
import com.memoryos.app.core.audio.VadEngine
import com.memoryos.app.core.database.MemoryOsDatabase
import com.memoryos.app.core.embeddings.EmbeddingService
import com.memoryos.app.core.embeddings.HashingEmbeddingService
import com.memoryos.app.data.local.dao.AudioChunkDao
import com.memoryos.app.data.local.dao.ConversationSessionDao
import com.memoryos.app.data.local.dao.MemoryDao
import com.memoryos.app.data.local.dao.PersonDao
import com.memoryos.app.data.local.dao.RecapDao
import com.memoryos.app.data.local.dao.TagDao
import com.memoryos.app.data.local.dao.TaskDao
import com.memoryos.app.data.local.dao.TranscriptDao
import com.memoryos.app.data.repositories.MemoryRepositoryImpl
import com.memoryos.app.data.repositories.TaskRepositoryImpl
import com.memoryos.app.domain.repository.MemoryRepository
import com.memoryos.app.domain.repository.TaskRepository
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
    fun provideDatabase(@ApplicationContext context: Context): MemoryOsDatabase {
        return Room.databaseBuilder(
            context,
            MemoryOsDatabase::class.java,
            "memoryos.db",
        ).build()
    }

    @Provides fun provideAudioChunkDao(db: MemoryOsDatabase): AudioChunkDao = db.audioChunkDao()
    @Provides fun provideTranscriptDao(db: MemoryOsDatabase): TranscriptDao = db.transcriptDao()
    @Provides fun provideMemoryDao(db: MemoryOsDatabase): MemoryDao = db.memoryDao()
    @Provides fun providePersonDao(db: MemoryOsDatabase): PersonDao = db.personDao()
    @Provides fun provideTaskDao(db: MemoryOsDatabase): TaskDao = db.taskDao()
    @Provides fun provideTagDao(db: MemoryOsDatabase): TagDao = db.tagDao()
    @Provides fun provideConversationSessionDao(db: MemoryOsDatabase): ConversationSessionDao = db.conversationSessionDao()
    @Provides fun provideRecapDao(db: MemoryOsDatabase): RecapDao = db.recapDao()

    @Provides
    @Singleton
    fun provideEmbeddingService(
        @ApplicationContext context: Context
    ): EmbeddingService = com.memoryos.app.core.embeddings.OnnxEmbeddingService(context)

    @Provides
    @Singleton
    fun provideVadEngine(): VadEngine = EnergyBasedVadEngine()
}

@Module
@InstallIn(SingletonComponent::class)
abstract class BindModule {
    @Binds abstract fun bindMemoryRepository(impl: MemoryRepositoryImpl): MemoryRepository
    @Binds abstract fun bindTaskRepository(impl: TaskRepositoryImpl): TaskRepository
    @Binds abstract fun bindLlmProvider(impl: com.memoryos.app.core.ai.llm.OpenRouterProvider): LLMProvider
    @Binds abstract fun bindTranscriptionManager(impl: com.memoryos.app.core.ai.transcription.VoskTranscriptionManager): TranscriptionManager
}
