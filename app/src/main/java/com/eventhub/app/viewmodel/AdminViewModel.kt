package com.eventhub.app.viewmodel

import androidx.lifecycle.ViewModel
import com.eventhub.app.data.repository.EventHubRepository
import com.eventhub.app.domain.model.Event
import com.eventhub.app.domain.model.User
import kotlinx.coroutines.flow.StateFlow

class AdminViewModel : ViewModel() {

    val allUsers: StateFlow<List<User>> = EventHubRepository.users
    val allEvents: StateFlow<List<Event>> = EventHubRepository.events
    val allBookings = EventHubRepository.bookings

    fun approveEvent(eventId: String) {
        EventHubRepository.approveEvent(eventId)
    }

    fun rejectEvent(eventId: String) {
        EventHubRepository.rejectEvent(eventId)
    }
}
