package com.example.firstaid.guide.ui.auth

import androidx.lifecycle.ViewModel
import androidx.lifecycle.viewModelScope
import com.example.firstaid.guide.data.UserEntity
import com.example.firstaid.guide.data.FirstAidDatabase
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.launch

class AuthViewModel(private val db: FirstAidDatabase) : ViewModel() {

    private val _currentUser = MutableStateFlow<UserEntity?>(null)
    val currentUser: StateFlow<UserEntity?> = _currentUser

    private val _loginError = MutableStateFlow<String?>(null)
    val loginError: StateFlow<String?> = _loginError

    private val _registerSuccess = MutableStateFlow(false)
    val registerSuccess: StateFlow<Boolean> = _registerSuccess

    private val _isLoading = MutableStateFlow(false)
    val isLoading: StateFlow<Boolean> = _isLoading

    private val _registerError = MutableStateFlow<String?>(null)
    val registerError: StateFlow<String?> = _registerError

    // Cargar usuario si existe al iniciar
    init {
        loadCurrentUser()
    }

    private fun loadCurrentUser() {
        viewModelScope.launch {
            // Aquí puedes cargar el último usuario logeado si guardas su ID
            // Por ahora lo dejamos como null hasta que se haga login
        }
    }

    fun login(email: String, password: String) {
        viewModelScope.launch {
            _isLoading.value = true
            _loginError.value = null
            try {
                val user = db.userDao().login(email, password)
                if (user != null) {
                    _currentUser.value = user
                    _loginError.value = null
                } else {
                    _loginError.value = "Credenciales incorrectas"
                }
            } catch (e: Exception) {
                _loginError.value = "Error al iniciar sesión: ${e.message}"
            } finally {
                _isLoading.value = false
            }
        }
    }

    fun register(user: UserEntity) {
        viewModelScope.launch {
            _isLoading.value = true
            _loginError.value = null
            _registerError.value = null
            try {
                // Verificar si el email ya existe
                val existingUser = db.userDao().getUserByEmail(user.email)
                if (existingUser != null) {
                    _registerError.value = "El email ya está registrado"
                    return@launch
                }

                // Insertar nuevo usuario
                val userId = db.userDao().insert(user)

                // Obtener el usuario recién creado
                val newUser = db.userDao().getUserById(userId.toInt())

                if (newUser != null) {
                    _currentUser.value = newUser
                    _registerSuccess.value = true
                    _loginError.value = null
                    _registerError.value = null
                } else {
                    _registerError.value = "Error al crear el usuario"
                }

            } catch (e: Exception) {
                _registerError.value = "Error al registrar usuario: ${e.message}"
            } finally {
                _isLoading.value = false
            }
        }
    }

    fun clearErrors() {
        _loginError.value = null
        _registerError.value = null
    }

    fun clearRegisterSuccess() {
        _registerSuccess.value = false
    }

    fun logout() {
        _currentUser.value = null
    }

    fun clearRegisterError() {
        _registerError.value = null
    }
}