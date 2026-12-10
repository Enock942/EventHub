package com.eventhub.app

import com.eventhub.app.data.repository.EventHubRepository
import com.eventhub.app.domain.model.EventCategory
import com.eventhub.app.domain.model.TicketStatus
import com.eventhub.app.utils.Formatters
import org.junit.Assert.*
import org.junit.Test

class EventHubTest {

    @Test
    fun testCurrencyFormatting() {
        val formatted = Formatters.formatCurrency(2500.0)
        assertTrue(formatted.contains("KES"))
        assertTrue(formatted.contains("2,500"))
    }

    @Test
    fun testKenyanPhoneValidation() {
        assertTrue(Formatters.isValidKenyanPhone("0712345678"))
        assertTrue(Formatters.isValidKenyanPhone("254712345678"))
        assertTrue(Formatters.isValidKenyanPhone("+254712345678"))
        assertFalse(Formatters.isValidKenyanPhone("12345"))
    }

    @Test
    fun testEventRepositorySampleData() {
        val events = EventHubRepository.events.value
        assertNotNull(events)
        assertTrue(events.isNotEmpty())
        val techEvent = events.find { it.category == EventCategory.TECH }
        assertNotNull(techEvent)
    }

    @Test
    fun testBookingCreationAndQrTokenGeneration() {
        val initialBookings = EventHubRepository.bookings.value.size
        val booking = EventHubRepository.createBooking(
            eventId = "evt_001",
            ticketTypeId = "tkt_101",
            quantity = 2,
            mpesaPhone = "+254712345678"
        )
        assertNotNull(booking)
        assertEquals(2, booking.quantity)
        assertEquals(5000.0, booking.totalAmount, 0.01)

        val updatedBookings = EventHubRepository.bookings.value.size
        assertEquals(initialBookings + 1, updatedBookings)

        val tickets = EventHubRepository.digitalTickets.value.filter { it.bookingId == booking.bookingId }
        assertEquals(2, tickets.size)
        assertTrue(tickets.all { it.qrToken.startsWith("EVENTHUB-") })
    }

    @Test
    fun testQrVerificationLogic() {
        val booking = EventHubRepository.createBooking(
            eventId = "evt_001",
            ticketTypeId = "tkt_101",
            quantity = 1,
            mpesaPhone = "+254712345678"
        )
        val ticket = EventHubRepository.digitalTickets.value.find { it.bookingId == booking.bookingId }
        assertNotNull(ticket)

        val verified = EventHubRepository.verifyQrToken(ticket!!.qrToken)
        assertNotNull(verified)
        assertEquals(TicketStatus.USED, verified!!.ticketStatus)

        val reVerified = EventHubRepository.verifyQrToken(ticket.qrToken)
        assertNull(reVerified)
    }
}
