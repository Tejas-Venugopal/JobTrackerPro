package com.jobtracker.pro.domain.usecase.job

import com.jobtracker.pro.domain.model.JobApplication
import com.jobtracker.pro.domain.repository.JobApplicationRepository
import kotlinx.coroutines.flow.Flow
import javax.inject.Inject

/**
 * Retrieves all job applications ordered by most recently updated.
 */
class GetJobApplicationsUseCase @Inject constructor(
    private val repository: JobApplicationRepository
) {
    operator fun invoke(): Flow<List<JobApplication>> =
        repository.getAllApplications()
}
