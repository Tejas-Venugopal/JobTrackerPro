package com.jobtracker.pro.presentation.screen.detail

import com.jobtracker.pro.domain.model.Contact
import com.jobtracker.pro.domain.model.Interview
import com.jobtracker.pro.domain.model.JobApplication

/**
 * Single state object for [ApplicationDetailViewModel].
 */
data class ApplicationDetailState(
    val application: JobApplication? = null,
    val interviews: List<Interview> = emptyList(),
    val contacts: List<Contact> = emptyList(),
    val isLoading: Boolean = true
)
