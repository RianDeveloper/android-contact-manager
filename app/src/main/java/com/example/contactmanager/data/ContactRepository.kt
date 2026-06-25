package com.example.contactmanager.data

import kotlinx.coroutines.flow.Flow

class ContactRepository(private val contactDao: ContactDao) {

    fun getContacts(searchQuery: String, selectedGroup: ContactGroup?): Flow<List<Contact>> {
        val query = searchQuery.trim()
        val groupFilter = selectedGroup?.name ?: ""
        return contactDao.getContacts(query, groupFilter)
    }

    suspend fun getContactById(id: Long): Contact? = contactDao.getContactById(id)

    suspend fun insertContact(contact: Contact): Long = contactDao.insert(contact)

    suspend fun updateContact(contact: Contact) = contactDao.update(contact)

    suspend fun deleteContact(contact: Contact) = contactDao.delete(contact)
}
