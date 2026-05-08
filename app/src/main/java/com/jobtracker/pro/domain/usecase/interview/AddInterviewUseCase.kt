package com.jobtracker.pro.domain.usecase.interview

import com.jobtracker.pro.domain.model.Interview
import com.jobtracker.pro.domain.repository.InterviewRepository
import javax.inject.Inject

/**
 * Inserts a new interview and returns the generated row ID.
 */
class AddInterviewUseCase @Inject constructor(
    private val repository: InterviewRepository
) {
    suspend operator fun invoke(interview: Interview): Long =
        repository.insert(interview)
}
