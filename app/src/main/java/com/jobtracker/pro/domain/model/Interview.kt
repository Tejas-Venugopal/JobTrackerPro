package com.jobtracker.pro.domain.model

/**
 * Domain model representing a scheduled interview tied to a [JobApplication].
 */
data class Interview(
    val id: Long = 0L,
    val applicationId: Long,
    val type: String = "",          // e.g. "Phone", "On-site", "Technical", "Behavioral"
    val dateTimeMillis: Long,
    val durationMinutes: Int = 60,
    val location: String = "",      // Physical address or video link
    val interviewerName: String = "",
    val notes: String = "",
    val isCompleted: Boolean = false,
    val createdAtMillis: Long = System.currentTimeMillis()
)
