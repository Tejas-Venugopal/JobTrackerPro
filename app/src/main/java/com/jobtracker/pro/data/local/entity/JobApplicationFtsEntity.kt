package com.jobtracker.pro.data.local.entity

import androidx.room.Entity
import androidx.room.Fts4

/**
 * FTS4 virtual table mirroring [JobApplicationEntity] for full-text search
 * across company name, role title, and notes.
 *
 * Room requires a separate @Fts4 entity that references the content table.
 */
@Fts4(contentEntity = JobApplicationEntity::class)
@Entity(tableName = "job_applications_fts")
data class JobApplicationFtsEntity(
    val companyName: String,
    val roleTitle: String,
    val notes: String
)
