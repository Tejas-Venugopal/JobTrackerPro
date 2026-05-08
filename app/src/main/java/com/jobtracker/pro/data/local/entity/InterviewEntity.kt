package com.jobtracker.pro.data.local.entity

import androidx.room.ColumnInfo
import androidx.room.Entity
import androidx.room.ForeignKey
import androidx.room.Index
import androidx.room.PrimaryKey

/**
 * Room entity for persisting interviews with a foreign key
 * referencing [JobApplicationEntity].
 */
@Entity(
    tableName = "interviews",
    foreignKeys = [
        ForeignKey(
            entity = JobApplicationEntity::class,
            parentColumns = ["id"],
            childColumns = ["application_id"],
            onDelete = ForeignKey.CASCADE
        )
    ],
    indices = [Index("application_id")]
)
data class InterviewEntity(
    @PrimaryKey(autoGenerate = true)
    val id: Long = 0L,

    @ColumnInfo(name = "application_id")
    val applicationId: Long,

    @ColumnInfo(name = "type")
    val type: String = "",

    @ColumnInfo(name = "date_time_millis")
    val dateTimeMillis: Long,

    @ColumnInfo(name = "duration_minutes")
    val durationMinutes: Int = 60,

    @ColumnInfo(name = "location")
    val location: String = "",

    @ColumnInfo(name = "interviewer_name")
    val interviewerName: String = "",

    @ColumnInfo(name = "notes")
    val notes: String = "",

    @ColumnInfo(name = "is_completed")
    val isCompleted: Boolean = false,

    @ColumnInfo(name = "created_at_millis")
    val createdAtMillis: Long = System.currentTimeMillis()
)
