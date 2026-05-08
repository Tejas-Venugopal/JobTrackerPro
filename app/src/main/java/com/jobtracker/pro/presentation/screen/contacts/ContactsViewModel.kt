package com.jobtracker.pro.presentation.screen.contacts

import androidx.lifecycle.ViewModel
import androidx.lifecycle.viewModelScope
import com.jobtracker.pro.domain.model.Contact
import com.jobtracker.pro.domain.repository.ContactRepository
import com.jobtracker.pro.domain.usecase.contact.DeleteContactUseCase
import dagger.hilt.android.lifecycle.HiltViewModel
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.asStateFlow
import kotlinx.coroutines.flow.launchIn
import kotlinx.coroutines.flow.map
import kotlinx.coroutines.flow.onEach
import kotlinx.coroutines.launch
import javax.inject.Inject

/**
 * ViewModel for the Contacts screen.
 */
@HiltViewModel
class ContactsViewModel @Inject constructor(
    repository: ContactRepository,
    private val deleteContact: DeleteContactUseCase
) : ViewModel() {

    private val _state = MutableStateFlow(ContactsState())
    val state: StateFlow<ContactsState> = _state.asStateFlow()

    init {
        repository.getAllContacts()
            .map { contacts ->
                ContactsState(contacts = contacts, isLoading = false)
            }
            .onEach { _state.value = it }
            .launchIn(viewModelScope)
    }

    fun onDeleteContact(contact: Contact) {
        viewModelScope.launch {
            deleteContact(contact)
        }
    }
}
