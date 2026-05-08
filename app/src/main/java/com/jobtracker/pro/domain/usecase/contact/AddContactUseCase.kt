package com.jobtracker.pro.domain.usecase.contact

import com.jobtracker.pro.domain.model.Contact
import com.jobtracker.pro.domain.repository.ContactRepository
import javax.inject.Inject

/**
 * Inserts a new contact and returns the generated row ID.
 */
class AddContactUseCase @Inject constructor(
    private val repository: ContactRepository
) {
    suspend operator fun invoke(contact: Contact): Long =
        repository.insert(contact)
}
