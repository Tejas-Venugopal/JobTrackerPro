package com.jobtracker.pro.data.repository

import com.google.firebase.auth.FirebaseAuth
import com.jobtracker.pro.data.local.dao.JobApplicationDao
import com.jobtracker.pro.data.mapper.toDomain
import com.jobtracker.pro.data.mapper.toEntity
import com.jobtracker.pro.data.remote.FirestoreDataSource
import com.jobtracker.pro.domain.model.ApplicationStatus
import com.jobtracker.pro.domain.model.JobApplication
import com.jobtracker.pro.domain.repository.JobApplicationRepository
import kotlinx.coroutines.CoroutineScope
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.SupervisorJob
import kotlinx.coroutines.flow.Flow
import kotlinx.coroutines.flow.map
import kotlinx.coroutines.launch
import javax.inject.Inject
import javax.inject.Singleton

/**
 * Room-first, Firestore-synced implementation of [JobApplicationRepository].
 *
 * Reads always come from Room (reactive [Flow]).
 * Writes go to Room first (awaited), then Firestore (fire-and-forget on IO scope).
 * [syncFromFirestore] pulls Firestore data on login and upserts into Room.
 */
@Singleton
class JobApplicationRepositoryImpl @Inject constructor(
    private val dao: JobApplicationDao,
    private val firestoreDataSource: FirestoreDataSource,
    private val firebaseAuth: FirebaseAuth
) : JobApplicationRepository {

    private val ioScope = CoroutineScope(SupervisorJob() + Dispatchers.IO)

    private val currentUid get() = firebaseAuth.currentUser?.uid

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

    override suspend fun insert(application: JobApplication): Long {
        val id = dao.insert(application.toEntity())
        val saved = application.copy(id = id)
        currentUid?.let { uid ->
            ioScope.launch {
                runCatching { firestoreDataSource.upsertApplication(uid, saved) }
            }
        }
        return id
    }

    override suspend fun update(application: JobApplication) {
        dao.update(application.toEntity())
        currentUid?.let { uid ->
            ioScope.launch {
                runCatching { firestoreDataSource.upsertApplication(uid, application) }
            }
        }
    }

    override suspend fun delete(application: JobApplication) {
        dao.delete(application.toEntity())
        currentUid?.let { uid ->
            ioScope.launch {
                runCatching { firestoreDataSource.deleteApplication(uid, application.id) }
            }
        }
    }

    override suspend fun syncFromFirestore(uid: String) {
        val remoteApps = firestoreDataSource.fetchAllApplications(uid)
        remoteApps.forEach { app -> dao.insert(app.toEntity()) }
    }
}
