package com.example.firstaid.guide.ui

import android.app.Application
import com.example.firstaid.guide.data.FirstAidDatabase
import com.example.firstaid.guide.data.repository.ContactRepository

class ContactApp : Application() {
    val database by lazy { FirstAidDatabase.getDatabase(this) }
    val repository by lazy { ContactRepository(database.contactDao()) }
}