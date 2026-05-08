package com.jobtracker.pro.domain.usecase.interview

import com.jobtracker.pro.domain.model.Interview
import com.jobtracker.pro.domain.repository.InterviewRepository
import javax.inject.Inject

/**
 * Deletes an interview from the database.
 */
class DeleteInterviewUseCase @Inject constructor(
    private val repository: InterviewRepository
) {
    suspend operator fun invoke(interview: Interview) =
        repository.delete(interview)
}
