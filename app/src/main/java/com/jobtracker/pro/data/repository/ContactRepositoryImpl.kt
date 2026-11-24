package com.jobtracker.pro.data.repository

import com.jobtracker.pro.data.local.dao.ContactDao
import com.jobtracker.pro.data.mapper.toDomain
import com.jobtracker.pro.data.mapper.toEntity
import com.jobtracker.pro.domain.model.Contact
import com.jobtracker.pro.domain.repository.ContactRepository
import kotlinx.coroutines.flow.Flow
import kotlinx.coroutines.flow.map
import javax.inject.Inject
import javax.inject.Singleton

/**
 * Room-only (offline-first) implementation of [ContactRepository].
 * Cloud sync is deferred to a future release.
 */
@Singleton
class ContactRepositoryImpl @Inject constructor(
    private val dao: ContactDao
) : ContactRepository {

    override fun getContactsForApplication(applicationId: Long): Flow<List<Contact>> =
        dao.getContactsForApplication(applicationId).map { list -> list.map { it.toDomain() } }

    override fun getAllContacts(): Flow<List<Contact>> =
        dao.getAllContacts().map { list -> list.map { it.toDomain() } }

    override suspend fun insert(contact: Contact): Long =
        dao.insert(contact.toEntity())

    override suspend fun update(contact: Contact) =
        dao.update(contact.toEntity())

    override suspend fun delete(contact: Contact) =
        dao.delete(contact.toEntity())
}
