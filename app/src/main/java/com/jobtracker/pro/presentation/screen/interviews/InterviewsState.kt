package com.jobtracker.pro.presentation.screen.interviews

import com.jobtracker.pro.domain.model.Interview

/**
 * Single state object for [InterviewsViewModel].
 */
data class InterviewsState(
    val upcomingInterviews: List<Interview> = emptyList(),
    val pastInterviews: List<Interview> = emptyList(),
    val isLoading: Boolean = true
)
