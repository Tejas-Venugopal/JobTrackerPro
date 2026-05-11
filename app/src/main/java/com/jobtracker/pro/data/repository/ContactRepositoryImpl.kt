package com.jobtracker.pro.data.repository

import com.google.firebase.auth.FirebaseAuth
import com.jobtracker.pro.data.local.dao.ContactDao
import com.jobtracker.pro.data.mapper.toDomain
import com.jobtracker.pro.data.mapper.toEntity
import com.jobtracker.pro.data.remote.FirestoreDataSource
import com.jobtracker.pro.domain.model.Contact
import com.jobtracker.pro.domain.repository.ContactRepository
import kotlinx.coroutines.CoroutineScope
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.SupervisorJob
import kotlinx.coroutines.flow.Flow
import kotlinx.coroutines.flow.map
import kotlinx.coroutines.launch
import javax.inject.Inject
import javax.inject.Singleton

/**
 * Room-first, Firestore-synced implementation of [ContactRepository].
 */
@Singleton
class ContactRepositoryImpl @Inject constructor(
    private val dao: ContactDao,
    private val firestoreDataSource: FirestoreDataSource,
    private val firebaseAuth: FirebaseAuth
) : ContactRepository {

    private val ioScope = CoroutineScope(SupervisorJob() + Dispatchers.IO)
    private val currentUid get() = firebaseAuth.currentUser?.uid

    override fun getContactsForApplication(applicationId: Long): Flow<List<Contact>> =
        dao.getContactsForApplication(applicationId).map { list -> list.map { it.toDomain() } }

    override fun getAllContacts(): Flow<List<Contact>> =
        dao.getAllContacts().map { list -> list.map { it.toDomain() } }

    override suspend fun insert(contact: Contact): Long {
        val id = dao.insert(contact.toEntity())
        val saved = contact.copy(id = id)
        currentUid?.let { uid ->
            ioScope.launch {
                runCatching { firestoreDataSource.upsertContact(uid, saved) }
            }
        }
        return id
    }

    override suspend fun update(contact: Contact) {
        dao.update(contact.toEntity())
        currentUid?.let { uid ->
            ioScope.launch {
                runCatching { firestoreDataSource.upsertContact(uid, contact) }
            }
        }
    }

    override suspend fun delete(contact: Contact) {
        dao.delete(contact.toEntity())
        currentUid?.let { uid ->
            ioScope.launch {
                runCatching { firestoreDataSource.deleteContact(uid, contact.id) }
            }
        }
    }

    override suspend fun syncFromFirestore(uid: String) {
        val remoteContacts = firestoreDataSource.fetchAllContacts(uid)
        remoteContacts.forEach { contact -> dao.insert(contact.toEntity()) }
    }
}
