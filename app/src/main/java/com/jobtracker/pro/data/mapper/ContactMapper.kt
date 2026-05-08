package com.jobtracker.pro.data.mapper

import com.jobtracker.pro.data.local.entity.ContactEntity
import com.jobtracker.pro.domain.model.Contact

/**
 * Mapping extension functions between [ContactEntity] and [Contact].
 */
fun ContactEntity.toDomain(): Contact = Contact(
    id = id,
    applicationId = applicationId,
    name = name,
    role = role,
    email = email,
    phone = phone,
    linkedInUrl = linkedInUrl,
    notes = notes,
    createdAtMillis = createdAtMillis
)

fun Contact.toEntity(): ContactEntity = ContactEntity(
    id = id,
    applicationId = applicationId,
    name = name,
    role = role,
    email = email,
    phone = phone,
    linkedInUrl = linkedInUrl,
    notes = notes,
    createdAtMillis = createdAtMillis
)
