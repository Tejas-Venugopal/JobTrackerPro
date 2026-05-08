package com.jobtracker.pro.presentation.screen.addedit

import com.jobtracker.pro.domain.model.ApplicationStatus

/**
 * Single state object for [AddEditApplicationViewModel].
 */
data class AddEditApplicationState(
    val companyName: String = "",
    val roleTitle: String = "",
    val status: ApplicationStatus = ApplicationStatus.BOOKMARKED,
    val location: String = "",
    val salaryRange: String = "",
    val jobUrl: String = "",
    val notes: String = "",
    val isEditing: Boolean = false,
    val isSaving: Boolean = false,
    val isSaved: Boolean = false,
    val errorMessage: String? = null
)
