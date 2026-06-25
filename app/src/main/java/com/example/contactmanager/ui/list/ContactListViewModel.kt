package com.example.contactmanager.ui.list

import androidx.lifecycle.ViewModel
import androidx.lifecycle.viewModelScope
import com.example.contactmanager.data.Contact
import com.example.contactmanager.data.ContactGroup
import com.example.contactmanager.data.ContactRepository
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.SharingStarted
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.combine
import kotlinx.coroutines.flow.flatMapLatest
import kotlinx.coroutines.flow.stateIn
import kotlinx.coroutines.launch

data class ContactListUiState(
    val contacts: List<Contact> = emptyList(),
    val searchQuery: String = "",
    val selectedGroup: ContactGroup? = null,
    val contactToDelete: Contact? = null
)

@OptIn(kotlinx.coroutines.ExperimentalCoroutinesApi::class)
class ContactListViewModel(
    private val repository: ContactRepository
) : ViewModel() {

    private val searchQuery = MutableStateFlow("")
    private val selectedGroup = MutableStateFlow<ContactGroup?>(null)
    private val contactToDelete = MutableStateFlow<Contact?>(null)

    private val contacts = combine(searchQuery, selectedGroup) { query, group ->
        query to group
    }.flatMapLatest { (query, group) ->
        repository.getContacts(query, group)
    }

    val uiState: StateFlow<ContactListUiState> = combine(
        contacts,
        searchQuery,
        selectedGroup,
        contactToDelete
    ) { contactList, query, group, toDelete ->
        ContactListUiState(
            contacts = contactList,
            searchQuery = query,
            selectedGroup = group,
            contactToDelete = toDelete
        )
    }.stateIn(
        scope = viewModelScope,
        started = SharingStarted.WhileSubscribed(5000),
        initialValue = ContactListUiState()
    )

    fun onSearchQueryChange(query: String) {
        searchQuery.value = query
    }

    fun onGroupSelected(group: ContactGroup?) {
        selectedGroup.value = group
    }

    fun onDeleteClick(contact: Contact) {
        contactToDelete.value = contact
    }

    fun onDismissDeleteDialog() {
        contactToDelete.value = null
    }

    fun confirmDelete() {
        val contact = contactToDelete.value ?: return
        viewModelScope.launch {
            repository.deleteContact(contact)
            contactToDelete.value = null
        }
    }
}
