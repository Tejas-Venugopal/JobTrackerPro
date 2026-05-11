package com.jobtracker.pro.domain.repository

import com.jobtracker.pro.domain.model.Interview
import kotlinx.coroutines.flow.Flow

/**
 * Contract for interview data access.
 */
interface InterviewRepository {

    fun getInterviewsForApplication(applicationId: Long): Flow<List<Interview>>

    fun getUpcomingInterviews(): Flow<List<Interview>>

    fun getAllInterviews(): Flow<List<Interview>>

    fun getInterviewById(id: Long): Flow<Interview?>

    suspend fun insert(interview: Interview): Long

    suspend fun update(interview: Interview)

    suspend fun delete(interview: Interview)

    /** Fetches all interviews for [uid] from Firestore and upserts into Room. */
    suspend fun syncFromFirestore(uid: String)
}
