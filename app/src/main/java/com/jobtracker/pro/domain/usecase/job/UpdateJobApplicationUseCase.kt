package com.jobtracker.pro.domain.usecase.job

import com.jobtracker.pro.domain.model.JobApplication
import com.jobtracker.pro.domain.repository.JobApplicationRepository
import javax.inject.Inject

/**
 * Updates an existing job application, refreshing the updated-at timestamp.
 */
class UpdateJobApplicationUseCase @Inject constructor(
    private val repository: JobApplicationRepository
) {
    suspend operator fun invoke(application: JobApplication) {
        repository.update(
            application.copy(updatedAtMillis = System.currentTimeMillis())
        )
    }
}
