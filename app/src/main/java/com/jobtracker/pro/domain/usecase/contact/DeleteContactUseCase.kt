package com.jobtracker.pro.domain.usecase.contact

import com.jobtracker.pro.domain.model.Contact
import com.jobtracker.pro.domain.repository.ContactRepository
import javax.inject.Inject

/**
 * Deletes a contact from the database.
 */
class DeleteContactUseCase @Inject constructor(
    private val repository: ContactRepository
) {
    suspend operator fun invoke(contact: Contact) =
        repository.delete(contact)
}
