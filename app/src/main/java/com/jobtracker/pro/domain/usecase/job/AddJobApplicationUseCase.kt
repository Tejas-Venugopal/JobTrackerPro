package com.jobtracker.pro.domain.usecase.job

import com.jobtracker.pro.domain.model.JobApplication
import com.jobtracker.pro.domain.repository.JobApplicationRepository
import javax.inject.Inject

/**
 * Inserts a new job application and returns the generated row ID.
 */
class AddJobApplicationUseCase @Inject constructor(
    private val repository: JobApplicationRepository
) {
    suspend operator fun invoke(application: JobApplication): Long =
        repository.insert(
            application.copy(
                createdAtMillis = System.currentTimeMillis(),
                updatedAtMillis = System.currentTimeMillis()
            )
        )
}
