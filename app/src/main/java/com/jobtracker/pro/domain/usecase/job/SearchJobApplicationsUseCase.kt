package com.jobtracker.pro.domain.usecase.job

import com.jobtracker.pro.domain.model.JobApplication
import com.jobtracker.pro.domain.repository.JobApplicationRepository
import kotlinx.coroutines.flow.Flow
import javax.inject.Inject

/**
 * Performs a full-text search across job applications using FTS.
 */
class SearchJobApplicationsUseCase @Inject constructor(
    private val repository: JobApplicationRepository
) {
    operator fun invoke(query: String): Flow<List<JobApplication>> =
        repository.searchApplications(query)
}
