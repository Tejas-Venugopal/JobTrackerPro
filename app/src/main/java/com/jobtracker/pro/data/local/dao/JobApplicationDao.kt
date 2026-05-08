package com.jobtracker.pro.data.local.dao

import androidx.room.Dao
import androidx.room.Delete
import androidx.room.Insert
import androidx.room.OnConflictStrategy
import androidx.room.Query
import androidx.room.Update
import com.jobtracker.pro.data.local.entity.JobApplicationEntity
import kotlinx.coroutines.flow.Flow

/**
 * Data-access object for [JobApplicationEntity] with FTS search support.
 */
@Dao
interface JobApplicationDao {

    @Query("SELECT * FROM job_applications ORDER BY updated_at_millis DESC")
    fun getAllApplications(): Flow<List<JobApplicationEntity>>

    @Query("SELECT * FROM job_applications WHERE id = :id")
    fun getApplicationById(id: Long): Flow<JobApplicationEntity?>

    @Query("SELECT * FROM job_applications WHERE status = :status ORDER BY updated_at_millis DESC")
    fun getApplicationsByStatus(status: String): Flow<List<JobApplicationEntity>>

    /**
     * Full-text search via the FTS4 virtual table.
     * Matches on company_name, role_title, and notes.
     */
    @Query(
        """
        SELECT job_applications.* FROM job_applications
        JOIN job_applications_fts ON job_applications.rowid = job_applications_fts.rowid
        WHERE job_applications_fts MATCH :query
        ORDER BY job_applications.updated_at_millis DESC
        """
    )
    fun searchApplications(query: String): Flow<List<JobApplicationEntity>>

    @Query("SELECT COUNT(*) FROM job_applications")
    fun getApplicationCount(): Flow<Int>

    @Query("SELECT COUNT(*) FROM job_applications WHERE status = :status")
    fun getCountByStatus(status: String): Flow<Int>

    @Insert(onConflict = OnConflictStrategy.REPLACE)
    suspend fun insert(entity: JobApplicationEntity): Long

    @Update
    suspend fun update(entity: JobApplicationEntity)

    @Delete
    suspend fun delete(entity: JobApplicationEntity)
}
