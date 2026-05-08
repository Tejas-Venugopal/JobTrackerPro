package com.jobtracker.pro.data.mapper

import com.jobtracker.pro.data.local.entity.InterviewEntity
import com.jobtracker.pro.domain.model.Interview

/**
 * Mapping extension functions between [InterviewEntity] and [Interview].
 */
fun InterviewEntity.toDomain(): Interview = Interview(
    id = id,
    applicationId = applicationId,
    type = type,
    dateTimeMillis = dateTimeMillis,
    durationMinutes = durationMinutes,
    location = location,
    interviewerName = interviewerName,
    notes = notes,
    isCompleted = isCompleted,
    createdAtMillis = createdAtMillis
)

fun Interview.toEntity(): InterviewEntity = InterviewEntity(
    id = id,
    applicationId = applicationId,
    type = type,
    dateTimeMillis = dateTimeMillis,
    durationMinutes = durationMinutes,
    location = location,
    interviewerName = interviewerName,
    notes = notes,
    isCompleted = isCompleted,
    createdAtMillis = createdAtMillis
)
