package com.eventhub.app.viewmodel

import androidx.lifecycle.ViewModel
import com.eventhub.app.data.repository.EventHubRepository
import com.eventhub.app.domain.model.Booking
import com.eventhub.app.domain.model.DigitalTicket
import com.eventhub.app.domain.model.NotificationItem
import kotlinx.coroutines.flow.StateFlow

class BookingViewModel : ViewModel() {

    val userBookings: StateFlow<List<Booking>> = EventHubRepository.bookings
    val digitalTickets: StateFlow<List<DigitalTicket>> = EventHubRepository.digitalTickets
    val notifications: StateFlow<List<NotificationItem>> = EventHubRepository.notifications

    fun processMpesaBooking(
        eventId: String,
        ticketTypeId: String,
        quantity: Int,
        mpesaPhone: String
    ): Booking {
        return EventHubRepository.createBooking(
            eventId = eventId,
            ticketTypeId = ticketTypeId,
            quantity = quantity,
            mpesaPhone = mpesaPhone
        )
    }

    fun getDigitalTicketById(ticketId: String): DigitalTicket? {
        return digitalTickets.value.find { it.ticketId == ticketId }
    }
}
