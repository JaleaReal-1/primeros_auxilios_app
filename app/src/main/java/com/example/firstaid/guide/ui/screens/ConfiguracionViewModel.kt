package com.example.firstaid.guide.ui.screens

import android.app.Application
import androidx.lifecycle.AndroidViewModel
import androidx.lifecycle.viewModelScope
import com.example.firstaid.guide.data.settings.AppSettings
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.first
import kotlinx.coroutines.flow.stateIn
import kotlinx.coroutines.launch

class ConfiguracionViewModel(application: Application) : AndroidViewModel(application) {
    private val settings = AppSettings.getInstance(application)

    val isDarkTheme = settings.isDarkThemeFlow.stateIn(
        scope = viewModelScope,
        started = kotlinx.coroutines.flow.SharingStarted.Eagerly,
        initialValue = false
    )

    val language = settings.languageFlow.stateIn(
        scope = viewModelScope,
        started = kotlinx.coroutines.flow.SharingStarted.Eagerly,
        initialValue = "system"
    )

    private val _showDialog = MutableStateFlow("")
    val showDialog: StateFlow<String> = _showDialog

    fun toggleDarkTheme() {
        viewModelScope.launch {
            settings.toggleDarkTheme(isDarkTheme.value)
        }
    }

    fun setLanguage(lang: String) {
        viewModelScope.launch { settings.setLanguage(lang) }
    }

    fun showDialog(type: String) { _showDialog.value = type }
    fun hideDialog() { _showDialog.value = "" }
}