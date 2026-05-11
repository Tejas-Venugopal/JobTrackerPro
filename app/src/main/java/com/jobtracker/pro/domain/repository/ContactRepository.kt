package com.jobtracker.pro.domain.repository

import com.jobtracker.pro.domain.model.Contact
import kotlinx.coroutines.flow.Flow

/**
 * Contract for contact data access.
 */
interface ContactRepository {

    fun getContactsForApplication(applicationId: Long): Flow<List<Contact>>

    fun getAllContacts(): Flow<List<Contact>>

    suspend fun insert(contact: Contact): Long

    suspend fun update(contact: Contact)

    suspend fun delete(contact: Contact)

    /** Fetches all contacts for [uid] from Firestore and upserts into Room. */
    suspend fun syncFromFirestore(uid: String)
}
