package com.jobtracker.pro.domain.usecase.contact

import com.jobtracker.pro.domain.model.Contact
import com.jobtracker.pro.domain.repository.ContactRepository
import kotlinx.coroutines.flow.Flow
import javax.inject.Inject

/**
 * Retrieves all contacts for a given job application.
 */
class GetContactsForApplicationUseCase @Inject constructor(
    private val repository: ContactRepository
) {
    operator fun invoke(applicationId: Long): Flow<List<Contact>> =
        repository.getContactsForApplication(applicationId)
}
