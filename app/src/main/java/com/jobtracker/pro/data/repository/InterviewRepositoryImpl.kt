package com.jobtracker.pro.data.repository

import com.jobtracker.pro.data.local.dao.InterviewDao
import com.jobtracker.pro.data.mapper.toDomain
import com.jobtracker.pro.data.mapper.toEntity
import com.jobtracker.pro.domain.model.Interview
import com.jobtracker.pro.domain.repository.InterviewRepository
import kotlinx.coroutines.flow.Flow
import kotlinx.coroutines.flow.map
import javax.inject.Inject
import javax.inject.Singleton

/**
 * Room-only (offline-first) implementation of [InterviewRepository].
 * Cloud sync is deferred to a future release.
 */
@Singleton
class InterviewRepositoryImpl @Inject constructor(
    private val dao: InterviewDao
) : InterviewRepository {

    override fun getInterviewsForApplication(applicationId: Long): Flow<List<Interview>> =
        dao.getInterviewsForApplication(applicationId).map { list -> list.map { it.toDomain() } }

    override fun getUpcomingInterviews(): Flow<List<Interview>> =
        dao.getUpcomingInterviews().map { list -> list.map { it.toDomain() } }

    override fun getAllInterviews(): Flow<List<Interview>> =
        dao.getAllInterviews().map { list -> list.map { it.toDomain() } }

    override fun getInterviewById(id: Long): Flow<Interview?> =
        dao.getInterviewById(id).map { it?.toDomain() }

    override suspend fun insert(interview: Interview): Long =
        dao.insert(interview.toEntity())

    override suspend fun update(interview: Interview) =
        dao.update(interview.toEntity())

    override suspend fun delete(interview: Interview) =
        dao.delete(interview.toEntity())
}
