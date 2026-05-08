package com.jobtracker.pro.domain.usecase.job

import com.jobtracker.pro.domain.model.ApplicationStatus
import com.jobtracker.pro.domain.repository.JobApplicationRepository
import kotlinx.coroutines.flow.Flow
import kotlinx.coroutines.flow.combine
import javax.inject.Inject

/**
 * Aggregated statistics for the dashboard.
 */
data class ApplicationStats(
    val total: Int = 0,
    val applied: Int = 0,
    val interviewing: Int = 0,
    val offers: Int = 0,
    val rejected: Int = 0
)

/**
 * Computes aggregated application statistics for the dashboard.
 */
class GetApplicationStatsUseCase @Inject constructor(
    private val repository: JobApplicationRepository
) {
    operator fun invoke(): Flow<ApplicationStats> = combine(
        repository.getApplicationCount(),
        repository.getCountByStatus(ApplicationStatus.APPLIED),
        repository.getCountByStatus(ApplicationStatus.INTERVIEW),
        repository.getCountByStatus(ApplicationStatus.OFFER),
        repository.getCountByStatus(ApplicationStatus.REJECTED)
    ) { total, applied, interviewing, offers, rejected ->
        ApplicationStats(
            total = total,
            applied = applied,
            interviewing = interviewing,
            offers = offers,
            rejected = rejected
        )
    }
}
