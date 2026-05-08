package com.jobtracker.pro.domain.model

/**
 * Core domain model representing a job application entry.
 */
data class JobApplication(
    val id: Long = 0L,
    val companyName: String,
    val roleTitle: String,
    val status: ApplicationStatus = ApplicationStatus.BOOKMARKED,
    val location: String = "",
    val salaryRange: String = "",
    val jobUrl: String = "",
    val notes: String = "",
    val appliedDateMillis: Long? = null,
    val createdAtMillis: Long = System.currentTimeMillis(),
    val updatedAtMillis: Long = System.currentTimeMillis()
)
