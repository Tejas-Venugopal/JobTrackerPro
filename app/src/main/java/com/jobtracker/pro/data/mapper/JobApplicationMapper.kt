package com.jobtracker.pro.data.mapper

import com.jobtracker.pro.data.local.entity.JobApplicationEntity
import com.jobtracker.pro.domain.model.ApplicationStatus
import com.jobtracker.pro.domain.model.JobApplication

/**
 * Mapping extension functions between [JobApplicationEntity] and [JobApplication].
 */
fun JobApplicationEntity.toDomain(): JobApplication = JobApplication(
    id = id,
    companyName = companyName,
    roleTitle = roleTitle,
    status = ApplicationStatus.valueOf(status),
    location = location,
    salaryRange = salaryRange,
    jobUrl = jobUrl,
    notes = notes,
    appliedDateMillis = appliedDateMillis,
    createdAtMillis = createdAtMillis,
    updatedAtMillis = updatedAtMillis
)

fun JobApplication.toEntity(): JobApplicationEntity = JobApplicationEntity(
    id = id,
    companyName = companyName,
    roleTitle = roleTitle,
    status = status.name,
    location = location,
    salaryRange = salaryRange,
    jobUrl = jobUrl,
    notes = notes,
    appliedDateMillis = appliedDateMillis,
    createdAtMillis = createdAtMillis,
    updatedAtMillis = updatedAtMillis
)
