package com.example.firstaid.guide.data.repository

import com.example.firstaid.guide.data.local.dao.EmergencyContactDao
import com.example.firstaid.guide.data.local.entity.EmergencyContact
import kotlinx.coroutines.flow.first

class EmergencyContactRepository(private val dao: EmergencyContactDao) {

    fun getAll() = dao.getAll()

    suspend fun insertIfBelowLimit(contact: EmergencyContact): Boolean {
        val current = dao.getAll().first()
        return if (current.size < 3) {
            dao.insert(contact)
            true
        } else {
            false
        }
    }

    suspend fun delete(contact: EmergencyContact) {
        dao.delete(contact)
    }
}
