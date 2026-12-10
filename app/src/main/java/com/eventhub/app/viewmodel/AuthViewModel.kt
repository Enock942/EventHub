package com.eventhub.app.viewmodel

import android.net.Uri
import androidx.lifecycle.ViewModel
import androidx.lifecycle.viewModelScope
import com.eventhub.app.data.repository.EventHubRepository
import com.eventhub.app.domain.model.User
import com.eventhub.app.domain.model.UserRole
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.asStateFlow
import kotlinx.coroutines.launch

class AuthViewModel : ViewModel() {

    val currentUser: StateFlow<User?> = EventHubRepository.currentUser

    private val _isLoading = MutableStateFlow(false)
    val isLoading: StateFlow<Boolean> = _isLoading.asStateFlow()

    private val _errorMessage = MutableStateFlow<String?>(null)
    val errorMessage: StateFlow<String?> = _errorMessage.asStateFlow()

    fun clearError() {
        _errorMessage.value = null
    }

    fun login(email: String, password: String, onResult: (Boolean, UserRole?) -> Unit) {
        if (email.isBlank() || password.isBlank()) {
            _errorMessage.value = "Email and password cannot be empty"
            onResult(false, null)
            return
        }

        _isLoading.value = true
        _errorMessage.value = null

        viewModelScope.launch {
            val result = EventHubRepository.login(email.trim(), password)
            _isLoading.value = false
            if (result.isSuccess) {
                val user = result.getOrNull()
                onResult(true, user?.role)
            } else {
                val exception = result.exceptionOrNull()
                _errorMessage.value = exception?.localizedMessage ?: "Invalid email or password"
                onResult(false, null)
            }
        }
    }

    fun register(
        fullName: String,
        email: String,
        phone: String,
        password: String,
        role: UserRole,
        onResult: (Boolean, UserRole?) -> Unit
    ) {
        if (fullName.isBlank() || email.isBlank() || phone.isBlank() || password.isBlank()) {
            _errorMessage.value = "All fields are required"
            onResult(false, null)
            return
        }

        _isLoading.value = true
        _errorMessage.value = null

        viewModelScope.launch {
            val result = EventHubRepository.register(
                fullName = fullName.trim(),
                email = email.trim(),
                phone = phone.trim(),
                password = password,
                role = role
            )
            _isLoading.value = false
            if (result.isSuccess) {
                val user = result.getOrNull()
                onResult(true, user?.role)
            } else {
                _errorMessage.value = result.exceptionOrNull()?.localizedMessage ?: "Registration failed"
                onResult(false, null)
            }
        }
    }

    fun sendPasswordReset(email: String, onResult: (Boolean) -> Unit) {
        if (email.isBlank()) {
            _errorMessage.value = "Please enter your email address"
            onResult(false)
            return
        }

        _isLoading.value = true
        _errorMessage.value = null

        viewModelScope.launch {
            val result = EventHubRepository.sendPasswordReset(email.trim())
            _isLoading.value = false
            if (result.isSuccess) {
                onResult(true)
            } else {
                _errorMessage.value = result.exceptionOrNull()?.localizedMessage ?: "Failed to send reset email"
                onResult(false)
            }
        }
    }

    fun updateProfile(fullName: String, phone: String, photoUri: Uri?, onResult: (Boolean) -> Unit) {
        _isLoading.value = true
        _errorMessage.value = null

        viewModelScope.launch {
            val result = EventHubRepository.updateUserProfile(fullName, phone, photoUri)
            _isLoading.value = false
            if (result.isSuccess) {
                onResult(true)
            } else {
                _errorMessage.value = result.exceptionOrNull()?.localizedMessage ?: "Profile update failed"
                onResult(false)
            }
        }
    }

    fun switchRole(role: UserRole) {
        EventHubRepository.switchUserRole(role)
    }

    fun logout() {
        EventHubRepository.logout()
    }
}
