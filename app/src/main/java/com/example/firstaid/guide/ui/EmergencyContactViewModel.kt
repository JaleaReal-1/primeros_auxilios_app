package com.example.firstaid.guide.ui.emergency

import android.app.Application
import android.content.Context
import androidx.lifecycle.AndroidViewModel
import androidx.lifecycle.viewModelScope
import com.example.firstaid.guide.data.local.entity.EmergencyContact
import com.example.firstaid.guide.data.repository.EmergencyContactRepository
import kotlinx.coroutines.flow.SharingStarted
import kotlinx.coroutines.flow.stateIn
import kotlinx.coroutines.launch

class EmergencyContactViewModel(
    application: Application,
    private val repository: EmergencyContactRepository
) : AndroidViewModel(application) {

    val contacts = repository.getAll().stateIn(
        scope = viewModelScope,
        started = SharingStarted.Lazily,
        initialValue = emptyList()
    )

    fun insertContact(name: String, phone: String, onResult: (Boolean) -> Unit) {
        viewModelScope.launch {
            val ok = repository.insertIfBelowLimit(EmergencyContact(name = name, phone = phone))
            onResult(ok)
        }
    }

    fun deleteContact(contact: EmergencyContact) {
        viewModelScope.launch { repository.delete(contact) }
    }

    fun sendEmergencyAlert(context: Context) {
        viewModelScope.launch {
            val location = LocationUtils.getCurrentLocation(context)
            val locationLink = location?.let {
                "https://maps.google.com/?q=${it.latitude},${it.longitude}"
            } ?: "Ubicación no disponible"

            val message = "🚨 Estoy en una emergencia, comunícate conmigo.\n$locationLink"

            contacts.value.forEach { contact ->
                WhatsAppUtils.sendMessage(context, contact.phone, message)
            }
        }
    }
}
