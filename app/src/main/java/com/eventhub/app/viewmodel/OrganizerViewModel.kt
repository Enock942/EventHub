package com.eventhub.app.viewmodel

import android.net.Uri
import androidx.lifecycle.ViewModel
import com.eventhub.app.data.repository.EventHubRepository
import com.eventhub.app.domain.model.DigitalTicket
import com.eventhub.app.domain.model.Event
import com.eventhub.app.domain.model.TicketType
import kotlinx.coroutines.flow.StateFlow

class OrganizerViewModel : ViewModel() {

    val events: StateFlow<List<Event>> = EventHubRepository.events
    val bookings = EventHubRepository.bookings

    suspend fun uploadEventPoster(imageUri: Uri, eventId: String): String {
        return EventHubRepository.uploadEventPoster(imageUri, eventId)
    }

    fun createEvent(event: Event, tickets: List<TicketType>) {
        EventHubRepository.createEvent(event, tickets)
    }

    fun verifyTicketQr(token: String): DigitalTicket? {
        return EventHubRepository.verifyQrToken(token)
    }
}
