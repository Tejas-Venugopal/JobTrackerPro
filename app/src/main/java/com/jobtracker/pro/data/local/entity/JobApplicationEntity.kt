package com.jobtracker.pro.data.local.entity

import androidx.room.ColumnInfo
import androidx.room.Entity
import androidx.room.PrimaryKey

/**
 * Room entity for persisting job applications.
 */
@Entity(tableName = "job_applications")
data class JobApplicationEntity(
    @PrimaryKey(autoGenerate = true)
    val id: Long = 0L,

    @ColumnInfo(name = "company_name")
    val companyName: String,

    @ColumnInfo(name = "role_title")
    val roleTitle: String,

    @ColumnInfo(name = "status")
    val status: String,

    @ColumnInfo(name = "location")
    val location: String = "",

    @ColumnInfo(name = "salary_range")
    val salaryRange: String = "",

    @ColumnInfo(name = "job_url")
    val jobUrl: String = "",

    @ColumnInfo(name = "notes")
    val notes: String = "",

    @ColumnInfo(name = "applied_date_millis")
    val appliedDateMillis: Long? = null,

    @ColumnInfo(name = "created_at_millis")
    val createdAtMillis: Long = System.currentTimeMillis(),

    @ColumnInfo(name = "updated_at_millis")
    val updatedAtMillis: Long = System.currentTimeMillis()
)
