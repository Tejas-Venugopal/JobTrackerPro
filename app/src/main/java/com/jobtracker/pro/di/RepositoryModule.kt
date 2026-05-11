package com.jobtracker.pro.di

import com.jobtracker.pro.data.repository.AuthRepositoryImpl
import com.jobtracker.pro.data.repository.ContactRepositoryImpl
import com.jobtracker.pro.data.repository.InterviewRepositoryImpl
import com.jobtracker.pro.data.repository.JobApplicationRepositoryImpl
import com.jobtracker.pro.domain.repository.AuthRepository
import com.jobtracker.pro.domain.repository.ContactRepository
import com.jobtracker.pro.domain.repository.InterviewRepository
import com.jobtracker.pro.domain.repository.JobApplicationRepository
import dagger.Binds
import dagger.Module
import dagger.hilt.InstallIn
import dagger.hilt.components.SingletonComponent
import javax.inject.Singleton

/**
 * Binds repository implementations to their domain-layer interfaces.
 */
@Module
@InstallIn(SingletonComponent::class)
abstract class RepositoryModule {

    @Binds
    @Singleton
    abstract fun bindJobApplicationRepository(
        impl: JobApplicationRepositoryImpl
    ): JobApplicationRepository

    @Binds
    @Singleton
    abstract fun bindInterviewRepository(
        impl: InterviewRepositoryImpl
    ): InterviewRepository

    @Binds
    @Singleton
    abstract fun bindContactRepository(
        impl: ContactRepositoryImpl
    ): ContactRepository

    @Binds
    @Singleton
    abstract fun bindAuthRepository(
        impl: AuthRepositoryImpl
    ): AuthRepository
}

