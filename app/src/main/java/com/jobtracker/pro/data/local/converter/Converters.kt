package com.jobtracker.pro.data.local.converter

import androidx.room.TypeConverter
import com.jobtracker.pro.domain.model.ApplicationStatus

/**
 * Room type converters for enum serialisation.
 */
class Converters {

    @TypeConverter
    fun fromApplicationStatus(status: ApplicationStatus): String = status.name

    @TypeConverter
    fun toApplicationStatus(value: String): ApplicationStatus =
        ApplicationStatus.valueOf(value)
}
