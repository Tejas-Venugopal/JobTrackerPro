package com.jobtracker.pro.domain.model

/**
 * Domain model representing a recruiter or hiring-manager contact
 * associated with one or more [JobApplication]s.
 */
data class Contact(
    val id: Long = 0L,
    val applicationId: Long,
    val name: String,
    val role: String = "",          // e.g. "Recruiter", "Hiring Manager"
    val email: String = "",
    val phone: String = "",
    val linkedInUrl: String = "",
    val notes: String = "",
    val createdAtMillis: Long = System.currentTimeMillis()
)
