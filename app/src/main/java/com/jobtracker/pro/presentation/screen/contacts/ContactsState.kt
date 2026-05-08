package com.jobtracker.pro.presentation.screen.contacts

import com.jobtracker.pro.domain.model.Contact

/**
 * Single state object for [ContactsViewModel].
 */
data class ContactsState(
    val contacts: List<Contact> = emptyList(),
    val isLoading: Boolean = true
)
