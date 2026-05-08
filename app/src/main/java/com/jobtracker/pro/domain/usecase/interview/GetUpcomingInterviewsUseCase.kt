package com.jobtracker.pro.domain.usecase.interview

import com.jobtracker.pro.domain.model.Interview
import com.jobtracker.pro.domain.repository.InterviewRepository
import kotlinx.coroutines.flow.Flow
import javax.inject.Inject

/**
 * Retrieves all interviews whose date is in the future, ordered soonest-first.
 */
class GetUpcomingInterviewsUseCase @Inject constructor(
    private val repository: InterviewRepository
) {
    operator fun invoke(): Flow<List<Interview>> =
        repository.getUpcomingInterviews()
}
