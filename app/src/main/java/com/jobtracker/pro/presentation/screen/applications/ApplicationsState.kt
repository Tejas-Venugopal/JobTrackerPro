package com.jobtracker.pro.presentation.screen.applications

import com.jobtracker.pro.domain.model.ApplicationStatus
import com.jobtracker.pro.domain.model.JobApplication

/**
 * Single state object exposed by [ApplicationsViewModel].
 */
data class ApplicationsState(
    val applications: List<JobApplication> = emptyList(),
    val searchQuery: String = "",
    val isSearchActive: Boolean = false,
    val selectedFilter: ApplicationStatus? = null,
    val isLoading: Boolean = true
)
