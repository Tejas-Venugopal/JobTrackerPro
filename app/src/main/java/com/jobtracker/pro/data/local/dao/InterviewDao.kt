package com.jobtracker.pro.data.local.dao

import androidx.room.Dao
import androidx.room.Delete
import androidx.room.Insert
import androidx.room.OnConflictStrategy
import androidx.room.Query
import androidx.room.Update
import com.jobtracker.pro.data.local.entity.InterviewEntity
import kotlinx.coroutines.flow.Flow

/**
 * Data-access object for [InterviewEntity].
 */
@Dao
interface InterviewDao {

    @Query("SELECT * FROM interviews WHERE application_id = :applicationId ORDER BY date_time_millis ASC")
    fun getInterviewsForApplication(applicationId: Long): Flow<List<InterviewEntity>>

    @Query("SELECT * FROM interviews WHERE date_time_millis > :now AND is_completed = 0 ORDER BY date_time_millis ASC")
    fun getUpcomingInterviews(now: Long = System.currentTimeMillis()): Flow<List<InterviewEntity>>

    @Query("SELECT * FROM interviews ORDER BY date_time_millis DESC")
    fun getAllInterviews(): Flow<List<InterviewEntity>>

    @Query("SELECT * FROM interviews WHERE id = :id")
    fun getInterviewById(id: Long): Flow<InterviewEntity?>

    @Insert(onConflict = OnConflictStrategy.REPLACE)
    suspend fun insert(entity: InterviewEntity): Long

    @Update
    suspend fun update(entity: InterviewEntity)

    @Delete
    suspend fun delete(entity: InterviewEntity)
}
