package com.example.firstaid.guide.data.repository

import com.example.firstaid.guide.data.local.dao.ContactDao
import com.example.firstaid.guide.data.local.entity.Contact
import kotlinx.coroutines.flow.Flow

class ContactRepository(private val contactDao: ContactDao) {
    val allContacts: Flow<List<Contact>> = contactDao.getAllContacts()

    suspend fun insert(contact: Contact): Long {
        return contactDao.insert(contact)
    }

    suspend fun update(contact: Contact) {
        contactDao.update(contact)
    }

    suspend fun delete(contact: Contact) {
        contactDao.delete(contact)
    }

    fun getContactById(id: Int): Flow<Contact?> {
        return contactDao.getContactById(id)
    }
}