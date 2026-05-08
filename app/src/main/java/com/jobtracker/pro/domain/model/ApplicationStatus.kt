package com.jobtracker.pro.domain.model

/**
 * Represents the lifecycle status of a job application.
 * Ordered to reflect typical progression through a hiring pipeline.
 */
enum class ApplicationStatus(val displayName: String) {
    BOOKMARKED("Bookmarked"),
    APPLIED("Applied"),
    PHONE_SCREEN("Phone Screen"),
    INTERVIEW("Interview"),
    OFFER("Offer"),
    ACCEPTED("Accepted"),
    REJECTED("Rejected"),
    WITHDRAWN("Withdrawn");

    companion object {
        /** Statuses considered "active" (not terminal). */
        val ACTIVE_STATUSES = listOf(BOOKMARKED, APPLIED, PHONE_SCREEN, INTERVIEW, OFFER)

        /** Statuses considered "terminal" (pipeline end). */
        val TERMINAL_STATUSES = listOf(ACCEPTED, REJECTED, WITHDRAWN)
    }
}
