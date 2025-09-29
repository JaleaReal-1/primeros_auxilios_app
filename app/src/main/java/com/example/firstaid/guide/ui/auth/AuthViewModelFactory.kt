package com.example.firstaid.guide.ui.auth

import android.app.Application
import androidx.lifecycle.ViewModel
import androidx.lifecycle.ViewModelProvider
import com.example.firstaid.guide.data.FirstAidDatabase

class AuthViewModelFactory(private val application: Application) : ViewModelProvider.Factory {
    @Suppress("UNCHECKED_CAST")
    override fun <T : ViewModel> create(modelClass: Class<T>): T {
        if (modelClass.isAssignableFrom(AuthViewModel::class.java)) {
            val database = FirstAidDatabase.getDatabase(application)
            return AuthViewModel(database) as T
        }
        throw IllegalArgumentException("Unknown ViewModel class")
    }
}