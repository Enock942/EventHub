package com.eventhub.app.viewmodel

import androidx.lifecycle.ViewModel
import androidx.lifecycle.viewModelScope
import com.eventhub.app.data.remote.MpesaService
import com.eventhub.app.data.remote.MpesaStkResult
import com.eventhub.app.data.remote.PaystackService
import com.eventhub.app.data.remote.PaystackTransactionResult
import com.eventhub.app.data.repository.EventHubRepository
import com.eventhub.app.domain.model.Booking
import com.eventhub.app.domain.model.DigitalTicket
import com.eventhub.app.domain.model.NotificationItem
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.launch

class BookingViewModel : ViewModel() {

    val userBookings: StateFlow<List<Booking>> = EventHubRepository.bookings
    val digitalTickets: StateFlow<List<DigitalTicket>> = EventHubRepository.digitalTickets
    val notifications: StateFlow<List<NotificationItem>> = EventHubRepository.notifications

    private val mpesaService = MpesaService()
    private val paystackService = PaystackService()

    suspend fun initiateMpesaStkPush(
        phoneNumber: String,
        amount: Double,
        accountRef: String
    ): MpesaStkResult {
        return mpesaService.initiateStkPush(phoneNumber, amount, accountRef)
    }

    suspend fun initiatePaystackTransaction(
        email: String,
        amountInKes: Double
    ): PaystackTransactionResult {
        return paystackService.initializeTransaction(email, amountInKes)
    }

    fun processMpesaBooking(
        eventId: String,
        ticketTypeId: String,
        quantity: Int,
        mpesaPhone: String
    ): Booking {
        val event = EventHubRepository.getEventById(eventId)
        val ticketType = EventHubRepository.getTicketTypesForEvent(eventId).find { it.ticketTypeId == ticketTypeId }
        val amount = (ticketType?.price ?: 0.0) * quantity

        viewModelScope.launch {
            mpesaService.initiateStkPush(
                phoneNumber = mpesaPhone,
                amount = amount,
                accountRef = "EVTHUB-$eventId"
            )
        }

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
