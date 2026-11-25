package com.eventhub.app.data.repository

import com.eventhub.app.domain.model.*
import kotlinx.coroutines.flow.Flow
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.asStateFlow
import kotlinx.coroutines.flow.map
import java.util.UUID

object EventHubRepository {

    // Current logged-in user state
    private val _currentUser = MutableStateFlow<User?>(
        User(
            userId = "usr_001",
            fullName = "Alex Mwangi",
            email = "alex.mwangi@eventhub.co.ke",
            phoneNumber = "+254712345678",
            profileImage = "https://picsum.photos/seed/alex/200",
            role = UserRole.CUSTOMER,
            accountStatus = AccountStatus.ACTIVE
        )
    )
    val currentUser = _currentUser.asStateFlow()

    // Users Database Mock
    private val _users = MutableStateFlow<List<User>>(
        listOf(
            User("usr_001", "Alex Mwangi", "alex.mwangi@eventhub.co.ke", "+254712345678", role = UserRole.CUSTOMER),
            User("usr_002", "Jane Wanjiku", "jane.org@eventhub.co.ke", "+254722998877", role = UserRole.ORGANIZER),
            User("usr_003", "Admin Controller", "admin@eventhub.co.ke", "+254700000000", role = UserRole.ADMIN)
        )
    )
    val users = _users.asStateFlow()

    // Events Database Mock (Kenyan Events)
    private val _events = MutableStateFlow<List<Event>>(
        listOf(
            Event(
                eventId = "evt_001",
                title = "Nairobi Tech Summit 2025",
                description = "The premier developer & startup convention in East Africa. Featuring keynote speakers from Google, Safaricom, and Flutterwave.",
                category = EventCategory.TECH,
                posterUrl = "https://picsum.photos/seed/techsummit/600/400",
                venue = "KICC, Nairobi",
                location = "Nairobi CBD",
                startDate = "Fri, 15 Aug 2025 • 09:00 AM",
                endDate = "Sat, 16 Aug 2025 • 05:00 PM",
                organizerId = "usr_002",
                organizerName = "Tech Events Kenya",
                minPrice = 2500.0,
                isFeatured = true,
                status = EventStatus.PUBLISHED
            ),
            Event(
                eventId = "evt_002",
                title = "SolFest Kenya Concert",
                description = "Experience Sauti Sol and top African artists live at Uhuru Gardens. Food trucks, VIP lounge, and non-stop music.",
                category = EventCategory.MUSIC,
                posterUrl = "https://picsum.photos/seed/solfest/600/400",
                venue = "Uhuru Gardens, Langata",
                location = "Nairobi",
                startDate = "Sat, 20 Sep 2025 • 04:00 PM",
                endDate = "Sun, 21 Sep 2025 • 04:00 AM",
                organizerId = "usr_002",
                organizerName = "Sol Generation Ltd",
                minPrice = 3500.0,
                isFeatured = true,
                status = EventStatus.PUBLISHED
            ),
            Event(
                eventId = "evt_003",
                title = "Safari Sevens Rugby 2025",
                description = "East Africa's biggest international rugby tournament. Cheer on Shujaa against top global teams.",
                category = EventCategory.SPORTS,
                posterUrl = "https://picsum.photos/seed/rugby/600/400",
                venue = "RFUEA Grounds, Ngong Road",
                location = "Nairobi",
                startDate = "Sat, 11 Oct 2025 • 08:00 AM",
                endDate = "Sun, 12 Oct 2025 • 07:00 PM",
                organizerId = "usr_002",
                organizerName = "Kenya Rugby Union",
                minPrice = 1000.0,
                isFeatured = true,
                status = EventStatus.PUBLISHED
            ),
            Event(
                eventId = "evt_004",
                title = "AI & Data Science Workshop",
                description = "Hands-on masterclass building LLM applications and AI agents with Kotlin and Python.",
                category = EventCategory.WORKSHOP,
                posterUrl = "https://picsum.photos/seed/aiworkshop/600/400",
                venue = "iHub Nairobi, Kilimani",
                location = "Nairobi",
                startDate = "Wed, 05 Nov 2025 • 02:00 PM",
                endDate = "Wed, 05 Nov 2025 • 06:00 PM",
                organizerId = "usr_002",
                organizerName = "AI Kenya Network",
                minPrice = 1500.0,
                isFeatured = false,
                status = EventStatus.PUBLISHED
            ),
            Event(
                eventId = "evt_005",
                title = "Strathmore Annual Career Fair",
                description = "Connect with top recruiters, corporate leaders, and tech giants. Open to students and professionals.",
                category = EventCategory.UNIVERSITY,
                posterUrl = "https://picsum.photos/seed/careerfair/600/400",
                venue = "Strathmore Business School",
                location = "Madaraka, Nairobi",
                startDate = "Thu, 20 Nov 2025 • 09:00 AM",
                endDate = "Fri, 21 Nov 2025 • 04:00 PM",
                organizerId = "usr_002",
                organizerName = "Strathmore University",
                minPrice = 0.0,
                isFeatured = false,
                status = EventStatus.PUBLISHED
            )
        )
    )
    val events = _events.asStateFlow()

    // Ticket Types Mock
    private val _ticketTypes = MutableStateFlow<Map<String, List<TicketType>>>(
        mapOf(
            "evt_001" to listOf(
                TicketType("tkt_101", "evt_001", "Regular Pass", "Access to main tracks & exhibition area", 2500.0, 500, 480),
                TicketType("tkt_102", "evt_001", "VIP Pass", "Reserved front seating, lunch, and networking dinner", 6500.0, 100, 85)
            ),
            "evt_002" to listOf(
                TicketType("tkt_201", "evt_002", "Die Hard Regular", "General entry ticket", 3500.0, 1000, 920),
                TicketType("tkt_202", "evt_002", "VIP Lounge", "VIP lounge access + 2 complimentary drinks", 8500.0, 200, 150)
            ),
            "evt_003" to listOf(
                TicketType("tkt_301", "evt_003", "Daily Pass", "Single day entry to stadium", 1000.0, 2000, 1800),
                TicketType("tkt_302", "evt_003", "Season Pass", "Full weekend pass (Saturday & Sunday)", 1800.0, 1000, 850)
            ),
            "evt_004" to listOf(
                TicketType("tkt_401", "evt_004", "Standard Ticket", "Includes workshop materials and certificate", 1500.0, 50, 40)
            ),
            "evt_005" to listOf(
                TicketType("tkt_501", "evt_005", "Free Entry Pass", "Complimentary entry for registered attendees", 0.0, 500, 320)
            )
        )
    )

    // Bookings Mock
    private val _bookings = MutableStateFlow<List<Booking>>(
        listOf(
            Booking(
                bookingId = "bkg_701",
                userId = "usr_001",
                eventId = "evt_001",
                eventTitle = "Nairobi Tech Summit 2025",
                eventVenue = "KICC, Nairobi",
                eventDate = "Fri, 15 Aug 2025 • 09:00 AM",
                ticketTypeId = "tkt_101",
                ticketTypeName = "Regular Pass",
                quantity = 2,
                totalAmount = 5000.0,
                bookingStatus = BookingStatus.CONFIRMED,
                paymentStatus = PaymentStatus.PAID,
                mpesaPhoneNumber = "+254712345678"
            )
        )
    )
    val bookings = _bookings.asStateFlow()

    // Digital Tickets Mock
    private val _digitalTickets = MutableStateFlow<List<DigitalTicket>>(
        listOf(
            DigitalTicket(
                ticketId = "tkt_dig_001",
                bookingId = "bkg_701",
                eventId = "evt_001",
                eventTitle = "Nairobi Tech Summit 2025",
                eventVenue = "KICC, Nairobi",
                eventDate = "Fri, 15 Aug 2025 • 09:00 AM",
                ticketTypeName = "Regular Pass",
                customerName = "Alex Mwangi",
                userId = "usr_001",
                qrToken = "EVENTHUB-EVT001-BKG701-TKT01",
                ticketStatus = TicketStatus.VALID
            )
        )
    )
    val digitalTickets = _digitalTickets.asStateFlow()

    // Notifications Mock
    private val _notifications = MutableStateFlow<List<NotificationItem>>(
        listOf(
            NotificationItem(
                notificationId = "ntf_001",
                userId = "usr_001",
                title = "Booking Confirmed! 🎉",
                message = "Your tickets for Nairobi Tech Summit 2025 have been confirmed. View your QR code in My Tickets.",
                type = NotificationType.BOOKING
            ),
            NotificationItem(
                notificationId = "ntf_002",
                userId = "usr_001",
                title = "Payment Successful",
                message = "M-Pesa payment of KES 5,000 for Nairobi Tech Summit was successful. Ref: QKJ99887766.",
                type = NotificationType.PAYMENT
            )
        )
    )
    val notifications = _notifications.asStateFlow()

    // Actions
    fun getEventById(eventId: String): Event? {
        return _events.value.find { it.eventId == eventId }
    }

    fun getTicketTypesForEvent(eventId: String): List<TicketType> {
        return _ticketTypes.value[eventId] ?: emptyList()
    }

    fun login(email: String, role: UserRole): Boolean {
        val existing = _users.value.find { it.email.equals(email, ignoreCase = true) }
        val user = existing ?: User(
            userId = "usr_" + System.currentTimeMillis().toString().takeLast(5),
            fullName = email.substringBefore("@").replace(".", " ").capitalize(),
            email = email,
            phoneNumber = "+254712345678",
            role = role
        )
        _currentUser.value = user
        return true
    }

    fun switchUserRole(role: UserRole) {
        _currentUser.value = _currentUser.value?.copy(role = role)
    }

    fun createBooking(
        eventId: String,
        ticketTypeId: String,
        quantity: Int,
        mpesaPhone: String
    ): Booking {
        val event = getEventById(eventId) ?: throw IllegalArgumentException("Event not found")
        val ticketType = getTicketTypesForEvent(eventId).find { it.ticketTypeId == ticketTypeId }
            ?: throw IllegalArgumentException("Ticket type not found")

        val total = ticketType.price * quantity
        val bkgId = "bkg_" + UUID.randomUUID().toString().take(8)

        val newBooking = Booking(
            bookingId = bkgId,
            userId = _currentUser.value?.userId ?: "usr_guest",
            eventId = eventId,
            eventTitle = event.title,
            eventVenue = event.venue,
            eventDate = event.startDate,
            ticketTypeId = ticketTypeId,
            ticketTypeName = ticketType.name,
            quantity = quantity,
            totalAmount = total,
            bookingStatus = BookingStatus.CONFIRMED,
            paymentStatus = PaymentStatus.PAID,
            mpesaPhoneNumber = mpesaPhone
        )

        // Add to bookings list
        _bookings.value = _bookings.value + newBooking

        // Generate Digital Tickets
        val newDigitalTickets = (1..quantity).map { idx ->
            val qrToken = "EVENTHUB-${event.eventId.uppercase()}-${bkgId.uppercase()}-$idx"
            DigitalTicket(
                ticketId = "dtkt_" + UUID.randomUUID().toString().take(8),
                bookingId = bkgId,
                eventId = eventId,
                eventTitle = event.title,
                eventVenue = event.venue,
                eventDate = event.startDate,
                ticketTypeName = ticketType.name,
                customerName = _currentUser.value?.fullName ?: "Customer",
                userId = _currentUser.value?.userId ?: "usr_guest",
                qrToken = qrToken,
                ticketStatus = TicketStatus.VALID
            )
        }
        _digitalTickets.value = _digitalTickets.value + newDigitalTickets

        // Add Notification
        val newNtf = NotificationItem(
            notificationId = "ntf_" + UUID.randomUUID().toString().take(6),
            userId = _currentUser.value?.userId ?: "usr_guest",
            title = "Booking Successful! 🎟️",
            message = "Booked $quantity x ${ticketType.name} for ${event.title}. Total: KES $total",
            type = NotificationType.BOOKING
        )
        _notifications.value = listOf(newNtf) + _notifications.value

        return newBooking
    }

    fun createEvent(event: Event, tickets: List<TicketType>) {
        val updatedEvents = listOf(event) + _events.value
        _events.value = updatedEvents
        val updatedMap = _ticketTypes.value.toMutableMap()
        updatedMap[event.eventId] = tickets
        _ticketTypes.value = updatedMap
    }

    fun approveEvent(eventId: String) {
        _events.value = _events.value.map {
            if (it.eventId == eventId) it.copy(status = EventStatus.PUBLISHED) else it
        }
    }

    fun rejectEvent(eventId: String) {
        _events.value = _events.value.map {
            if (it.eventId == eventId) it.copy(status = EventStatus.REJECTED) else it
        }
    }

    fun verifyQrToken(token: String): DigitalTicket? {
        val ticket = _digitalTickets.value.find { it.qrToken.equals(token.trim(), ignoreCase = true) }
        if (ticket != null && ticket.ticketStatus == TicketStatus.VALID) {
            // Mark checked in
            _digitalTickets.value = _digitalTickets.value.map {
                if (it.ticketId == ticket.ticketId) {
                    it.copy(ticketStatus = TicketStatus.USED, checkedInAt = System.currentTimeMillis())
                } else it
            }
        }
        return ticket
    }
}
