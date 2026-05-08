package com.jobtracker.pro.di

import android.content.Context
import androidx.room.Room
import com.jobtracker.pro.data.local.JobTrackerDatabase
import com.jobtracker.pro.data.local.dao.ContactDao
import com.jobtracker.pro.data.local.dao.InterviewDao
import com.jobtracker.pro.data.local.dao.JobApplicationDao
import dagger.Module
import dagger.Provides
import dagger.hilt.InstallIn
import dagger.hilt.android.qualifiers.ApplicationContext
import dagger.hilt.components.SingletonComponent
import javax.inject.Singleton

/**
 * Provides Room database and DAO singletons.
 */
@Module
@InstallIn(SingletonComponent::class)
object DatabaseModule {

    @Provides
    @Singleton
    fun provideDatabase(
        @ApplicationContext context: Context
    ): JobTrackerDatabase = Room.databaseBuilder(
        context,
        JobTrackerDatabase::class.java,
        JobTrackerDatabase.DATABASE_NAME
    ).build()

    @Provides
    fun provideJobApplicationDao(db: JobTrackerDatabase): JobApplicationDao =
        db.jobApplicationDao()

    @Provides
    fun provideInterviewDao(db: JobTrackerDatabase): InterviewDao =
        db.interviewDao()

    @Provides
    fun provideContactDao(db: JobTrackerDatabase): ContactDao =
        db.contactDao()
}
