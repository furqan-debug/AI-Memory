package com.axiora.app.data.local.dao

import androidx.room.Dao
import androidx.room.Insert
import androidx.room.OnConflictStrategy
import androidx.room.Query
import com.axiora.app.data.local.entity.*

@Dao
interface DocumentDao {
    @Insert(onConflict = OnConflictStrategy.REPLACE)
    suspend fun insert(entity: DocumentEntity)

    @Query("SELECT * FROM documents ORDER BY timestamp DESC")
    suspend fun getAll(): List<DocumentEntity>
}

@Dao
interface CompanyDao {
    @Insert(onConflict = OnConflictStrategy.REPLACE)
    suspend fun insert(entity: CompanyEntity)

    @Query("SELECT * FROM companies ORDER BY name ASC")
    suspend fun getAll(): List<CompanyEntity>
}

@Dao
interface CommitmentDao {
    @Insert(onConflict = OnConflictStrategy.REPLACE)
    suspend fun insert(entity: CommitmentEntity)

    @Query("SELECT * FROM commitments ORDER BY timestamp DESC")
    suspend fun getAll(): List<CommitmentEntity>
}

@Dao
interface ReminderDao {
    @Insert(onConflict = OnConflictStrategy.REPLACE)
    suspend fun insert(entity: ReminderEntity)

    @Query("SELECT * FROM reminders ORDER BY triggerTime ASC")
    suspend fun getAll(): List<ReminderEntity>
}

@Dao
interface LocationDao {
    @Insert(onConflict = OnConflictStrategy.REPLACE)
    suspend fun insert(entity: LocationEntity)

    @Query("SELECT * FROM locations ORDER BY name ASC")
    suspend fun getAll(): List<LocationEntity>
}
