package com.axiora.app.core.database

import androidx.room.TypeConverter
import com.axiora.app.domain.model.ImportanceLevel
import com.axiora.app.domain.model.ProcessingStatus

class AppTypeConverters {
    @TypeConverter
    fun fromProcessingStatus(value: ProcessingStatus): String = value.name

    @TypeConverter
    fun toProcessingStatus(value: String): ProcessingStatus = ProcessingStatus.valueOf(value)

    @TypeConverter
    fun fromImportanceLevel(value: ImportanceLevel): String = value.name

    @TypeConverter
    fun toImportanceLevel(value: String): ImportanceLevel = ImportanceLevel.valueOf(value)
}
