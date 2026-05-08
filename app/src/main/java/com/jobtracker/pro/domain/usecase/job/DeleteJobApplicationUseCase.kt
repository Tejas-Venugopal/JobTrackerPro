package com.jobtracker.pro.domain.usecase.job

import com.jobtracker.pro.domain.model.JobApplication
import com.jobtracker.pro.domain.repository.JobApplicationRepository
import javax.inject.Inject

/**
 * Deletes a job application from the database.
 */
class DeleteJobApplicationUseCase @Inject constructor(
    private val repository: JobApplicationRepository
) {
    suspend operator fun invoke(application: JobApplication) =
        repository.delete(application)
}
