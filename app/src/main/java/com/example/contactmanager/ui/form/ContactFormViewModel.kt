package com.example.contactmanager.ui.form

import androidx.lifecycle.ViewModel
import androidx.lifecycle.viewModelScope
import com.example.contactmanager.data.Contact
import com.example.contactmanager.data.ContactGroup
import com.example.contactmanager.data.ContactRepository
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.asStateFlow
import kotlinx.coroutines.flow.update
import kotlinx.coroutines.launch

data class ContactFormUiState(
    val name: String = "",
    val phone: String = "",
    val email: String = "",
    val address: String = "",
    val group: ContactGroup = ContactGroup.OTHER,
    val isEditMode: Boolean = false,
    val isLoading: Boolean = true,
    val nameError: String? = null,
    val phoneError: String? = null,
    val emailError: String? = null,
    val isSaved: Boolean = false
)

class ContactFormViewModel(
    private val repository: ContactRepository,
    private val contactId: Long
) : ViewModel() {

    private val _uiState = MutableStateFlow(ContactFormUiState())
    val uiState: StateFlow<ContactFormUiState> = _uiState.asStateFlow()

    init {
        if (contactId > 0) {
            loadContact()
        } else {
            _uiState.update { it.copy(isLoading = false) }
        }
    }

    private fun loadContact() {
        viewModelScope.launch {
            val contact = repository.getContactById(contactId)
            if (contact != null) {
                _uiState.update {
                    it.copy(
                        name = contact.name,
                        phone = contact.phone,
                        email = contact.email,
                        address = contact.address,
                        group = contact.group,
                        isEditMode = true,
                        isLoading = false
                    )
                }
            } else {
                _uiState.update { it.copy(isLoading = false) }
            }
        }
    }

    fun onNameChange(value: String) {
        _uiState.update { it.copy(name = value, nameError = null) }
    }

    fun onPhoneChange(value: String) {
        _uiState.update { it.copy(phone = value, phoneError = null) }
    }

    fun onEmailChange(value: String) {
        _uiState.update { it.copy(email = value, emailError = null) }
    }

    fun onAddressChange(value: String) {
        _uiState.update { it.copy(address = value) }
    }

    fun onGroupChange(group: ContactGroup) {
        _uiState.update { it.copy(group = group) }
    }

    fun saveContact() {
        val state = _uiState.value
        var hasError = false

        val nameError = if (state.name.isBlank()) "Введите имя" else null
        val phoneError = if (state.phone.isBlank()) "Введите номер телефона" else null
        val emailError = if (state.email.isNotBlank() && !isValidEmail(state.email)) {
            "Некорректный email"
        } else {
            null
        }

        if (nameError != null || phoneError != null || emailError != null) {
            hasError = true
            _uiState.update {
                it.copy(
                    nameError = nameError,
                    phoneError = phoneError,
                    emailError = emailError
                )
            }
        }

        if (hasError) return

        viewModelScope.launch {
            val contact = Contact(
                id = if (contactId > 0) contactId else 0,
                name = state.name.trim(),
                phone = state.phone.trim(),
                email = state.email.trim(),
                address = state.address.trim(),
                group = state.group
            )

            if (state.isEditMode) {
                repository.updateContact(contact)
            } else {
                repository.insertContact(contact)
            }
            _uiState.update { it.copy(isSaved = true) }
        }
    }

    private fun isValidEmail(email: String): Boolean {
        return android.util.Patterns.EMAIL_ADDRESS.matcher(email).matches()
    }
}
