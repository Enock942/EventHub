package com.eventhub.app.viewmodel

import androidx.lifecycle.ViewModel
import com.eventhub.app.data.repository.EventHubRepository
import com.eventhub.app.domain.model.User
import com.eventhub.app.domain.model.UserRole
import kotlinx.coroutines.flow.StateFlow

class AuthViewModel : ViewModel() {
    val currentUser: StateFlow<User?> = EventHubRepository.currentUser

    fun login(email: String, role: UserRole): Boolean {
        return EventHubRepository.login(email, role)
    }

    fun switchRole(role: UserRole) {
        EventHubRepository.switchUserRole(role)
    }
}
