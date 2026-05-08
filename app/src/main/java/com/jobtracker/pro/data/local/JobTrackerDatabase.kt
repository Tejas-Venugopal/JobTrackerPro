package com.jobtracker.pro.data.local

import androidx.room.Database
import androidx.room.RoomDatabase
import androidx.room.TypeConverters
import com.jobtracker.pro.data.local.converter.Converters
import com.jobtracker.pro.data.local.dao.ContactDao
import com.jobtracker.pro.data.local.dao.InterviewDao
import com.jobtracker.pro.data.local.dao.JobApplicationDao
import com.jobtracker.pro.data.local.entity.ContactEntity
import com.jobtracker.pro.data.local.entity.InterviewEntity
import com.jobtracker.pro.data.local.entity.JobApplicationEntity
import com.jobtracker.pro.data.local.entity.JobApplicationFtsEntity

/**
 * Room database for JobTracker Pro.
 * Contains the main content tables plus an FTS virtual table for search.
 */
@Database(
    entities = [
        JobApplicationEntity::class,
        JobApplicationFtsEntity::class,
        InterviewEntity::class,
        ContactEntity::class
    ],
    version = 1,
    exportSchema = true
)
@TypeConverters(Converters::class)
abstract class JobTrackerDatabase : RoomDatabase() {

    abstract fun jobApplicationDao(): JobApplicationDao
    abstract fun interviewDao(): InterviewDao
    abstract fun contactDao(): ContactDao

    companion object {
        const val DATABASE_NAME = "job_tracker.db"
    }
}
