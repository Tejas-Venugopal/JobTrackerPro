package com.jobtracker.pro.data.repository

import com.jobtracker.pro.data.local.dao.JobApplicationDao
import com.jobtracker.pro.data.mapper.toDomain
import com.jobtracker.pro.data.mapper.toEntity
import com.jobtracker.pro.domain.model.ApplicationStatus
import com.jobtracker.pro.domain.model.JobApplication
import com.jobtracker.pro.domain.repository.JobApplicationRepository
import kotlinx.coroutines.flow.Flow
import kotlinx.coroutines.flow.map
import javax.inject.Inject
import javax.inject.Singleton

/**
 * Room-only (offline-first) implementation of [JobApplicationRepository].
 * Cloud sync is deferred to a future release.
 */
@Singleton
class JobApplicationRepositoryImpl @Inject constructor(
    private val dao: JobApplicationDao
) : JobApplicationRepository {

    override fun getAllApplications(): Flow<List<JobApplication>> =
        dao.getAllApplications().map { list -> list.map { it.toDomain() } }

    override fun getApplicationById(id: Long): Flow<JobApplication?> =
        dao.getApplicationById(id).map { it?.toDomain() }

    override fun getApplicationsByStatus(status: ApplicationStatus): Flow<List<JobApplication>> =
        dao.getApplicationsByStatus(status.name).map { list -> list.map { it.toDomain() } }

    override fun searchApplications(query: String): Flow<List<JobApplication>> =
        dao.searchApplications("$query*").map { list -> list.map { it.toDomain() } }

    override fun getApplicationCount(): Flow<Int> = dao.getApplicationCount()

    override fun getCountByStatus(status: ApplicationStatus): Flow<Int> =
        dao.getCountByStatus(status.name)

    override suspend fun insert(application: JobApplication): Long =
        dao.insert(application.toEntity())

    override suspend fun update(application: JobApplication) =
        dao.update(application.toEntity())

    override suspend fun delete(application: JobApplication) =
        dao.delete(application.toEntity())
}
