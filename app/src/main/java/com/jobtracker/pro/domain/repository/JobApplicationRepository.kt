package com.jobtracker.pro.domain.repository

import com.jobtracker.pro.domain.model.ApplicationStatus
import com.jobtracker.pro.domain.model.JobApplication
import kotlinx.coroutines.flow.Flow

/**
 * Contract for job-application data access.
 * All reads return [Flow] for reactive, offline-first behaviour.
 */
interface JobApplicationRepository {

    fun getAllApplications(): Flow<List<JobApplication>>

    fun getApplicationById(id: Long): Flow<JobApplication?>

    fun getApplicationsByStatus(status: ApplicationStatus): Flow<List<JobApplication>>

    fun searchApplications(query: String): Flow<List<JobApplication>>

    fun getApplicationCount(): Flow<Int>

    fun getCountByStatus(status: ApplicationStatus): Flow<Int>

    suspend fun insert(application: JobApplication): Long

    suspend fun update(application: JobApplication)

    suspend fun delete(application: JobApplication)

    /** Fetches all applications for [uid] from Firestore and upserts into Room. */
    suspend fun syncFromFirestore(uid: String)
}
