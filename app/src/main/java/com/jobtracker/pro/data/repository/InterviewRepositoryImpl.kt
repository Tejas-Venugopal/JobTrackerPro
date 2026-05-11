package com.jobtracker.pro.data.repository

import com.google.firebase.auth.FirebaseAuth
import com.jobtracker.pro.data.local.dao.InterviewDao
import com.jobtracker.pro.data.mapper.toDomain
import com.jobtracker.pro.data.mapper.toEntity
import com.jobtracker.pro.data.remote.FirestoreDataSource
import com.jobtracker.pro.domain.model.Interview
import com.jobtracker.pro.domain.repository.InterviewRepository
import kotlinx.coroutines.CoroutineScope
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.SupervisorJob
import kotlinx.coroutines.flow.Flow
import kotlinx.coroutines.flow.map
import kotlinx.coroutines.launch
import javax.inject.Inject
import javax.inject.Singleton

/**
 * Room-first, Firestore-synced implementation of [InterviewRepository].
 */
@Singleton
class InterviewRepositoryImpl @Inject constructor(
    private val dao: InterviewDao,
    private val firestoreDataSource: FirestoreDataSource,
    private val firebaseAuth: FirebaseAuth
) : InterviewRepository {

    private val ioScope = CoroutineScope(SupervisorJob() + Dispatchers.IO)
    private val currentUid get() = firebaseAuth.currentUser?.uid

    override fun getInterviewsForApplication(applicationId: Long): Flow<List<Interview>> =
        dao.getInterviewsForApplication(applicationId).map { list -> list.map { it.toDomain() } }

    override fun getUpcomingInterviews(): Flow<List<Interview>> =
        dao.getUpcomingInterviews().map { list -> list.map { it.toDomain() } }

    override fun getAllInterviews(): Flow<List<Interview>> =
        dao.getAllInterviews().map { list -> list.map { it.toDomain() } }

    override fun getInterviewById(id: Long): Flow<Interview?> =
        dao.getInterviewById(id).map { it?.toDomain() }

    override suspend fun insert(interview: Interview): Long {
        val id = dao.insert(interview.toEntity())
        val saved = interview.copy(id = id)
        currentUid?.let { uid ->
            ioScope.launch {
                runCatching { firestoreDataSource.upsertInterview(uid, saved) }
            }
        }
        return id
    }

    override suspend fun update(interview: Interview) {
        dao.update(interview.toEntity())
        currentUid?.let { uid ->
            ioScope.launch {
                runCatching { firestoreDataSource.upsertInterview(uid, interview) }
            }
        }
    }

    override suspend fun delete(interview: Interview) {
        dao.delete(interview.toEntity())
        currentUid?.let { uid ->
            ioScope.launch {
                runCatching { firestoreDataSource.deleteInterview(uid, interview.id) }
            }
        }
    }

    override suspend fun syncFromFirestore(uid: String) {
        val remoteInterviews = firestoreDataSource.fetchAllInterviews(uid)
        remoteInterviews.forEach { interview -> dao.insert(interview.toEntity()) }
    }
}
