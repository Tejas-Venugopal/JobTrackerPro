package com.jobtracker.pro.presentation.screen.dashboard

import com.jobtracker.pro.domain.model.Interview
import com.jobtracker.pro.domain.model.JobApplication
import com.jobtracker.pro.domain.usecase.job.ApplicationStats

/**
 * Single state object exposed by [DashboardViewModel].
 */
data class DashboardState(
    val stats: ApplicationStats = ApplicationStats(),
    val recentApplications: List<JobApplication> = emptyList(),
    val upcomingInterviews: List<Interview> = emptyList(),
    val isLoading: Boolean = true
)
