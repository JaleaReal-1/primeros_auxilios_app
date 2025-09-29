// Asegúrate de que tu ViewModelFactory acepte ContactRepository
package com.example.firstaid.guide.ui.auth

import androidx.lifecycle.ViewModel
import androidx.lifecycle.ViewModelProvider
import com.example.firstaid.guide.data.repository.ContactRepository
import com.example.firstaid.guide.ui.ContactViewModel

class ViewModelFactory(private val contactRepository: ContactRepository) : ViewModelProvider.Factory {
    override fun <T : ViewModel> create(modelClass: Class<T>): T {
        if (modelClass.isAssignableFrom(ContactViewModel::class.java)) {
            @Suppress("UNCHECKED_CAST")
            return ContactViewModel(contactRepository) as T
        }
        throw IllegalArgumentException("Unknown ViewModel class")
    }
}