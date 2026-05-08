package com.jobtracker.pro.domain.usecase.job

import com.jobtracker.pro.domain.model.JobApplication
import com.jobtracker.pro.domain.repository.JobApplicationRepository
import kotlinx.coroutines.flow.Flow
import javax.inject.Inject

/**
 * Retrieves a single job application by its unique ID.
 */
class GetJobApplicationByIdUseCase @Inject constructor(
    private val repository: JobApplicationRepository
) {
    operator fun invoke(id: Long): Flow<JobApplication?> =
        repository.getApplicationById(id)
}
