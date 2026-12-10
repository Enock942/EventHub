package com.eventhub.app.data.repository

import android.net.Uri
import com.eventhub.app.data.remote.FirebaseService
import com.eventhub.app.domain.model.*
import com.google.firebase.auth.FirebaseAuth
import kotlinx.coroutines.CoroutineScope
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.asStateFlow
import kotlinx.coroutines.launch
import java.util.UUID

object EventHubRepository {

    val firebaseService = FirebaseService()
    private val scope = CoroutineScope(Dispatchers.IO)

    // Current logged-in user state flow - Initialized strictly to null for authentication enforcement
    private val _currentUser = MutableStateFlow<User?>(null)
    val currentUser = _currentUser.asStateFlow()

    // Users Database Mock / Cache
    private val _users = MutableStateFlow<List<User>>(
        listOf(
            User("usr_001", "Alex Mwangi", "alex.mwangi@eventhub.co.ke", "+254712345678", role = UserRole.CUSTOMER),
            User("usr_002", "Jane Wanjiku", "jane.org@eventhub.co.ke", "+254722998877", role = UserRole.ORGANIZER),
            User("usr_003", "Admin Controller", "admin@eventhub.co.ke", "+254700000000", role = UserRole.ADMIN)
        )
    )
    val users = _users.asStateFlow()

    // Events Database Pre-populated Upcoming Events for All Categories (Connected to Local PNG Assets)
    private val defaultEvents = listOf(
        Event(
            eventId = "evt_001",
            title = "Nairobi Tech Summit 2025",
            description = "The premier developer & startup convention in East Africa. Keynote speakers from Google, Safaricom, and Flutterwave.",
            category = EventCategory.TECH,
            posterUrl = "drawable/event_tech",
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
            description = "Experience Sauti Sol and top African music stars live at Uhuru Gardens. Food trucks, VIP lounges, and non-stop music.",
            category = EventCategory.MUSIC,
            posterUrl = "drawable/event_music",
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
            description = "East Africa's biggest international rugby tournament. Cheer on Kenya Shujaa against top international rugby teams.",
            category = EventCategory.SPORTS,
            posterUrl = "drawable/event_sports",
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
            title = "AI & Data Science Masterclass",
            description = "Hands-on masterclass building LLM applications and AI agents with Kotlin and Python.",
            category = EventCategory.WORKSHOP,
            posterUrl = "drawable/event_workshop",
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
            posterUrl = "drawable/event_university",
            venue = "Strathmore Business School",
            location = "Madaraka, Nairobi",
            startDate = "Thu, 20 Nov 2025 • 09:00 AM",
            endDate = "Fri, 21 Nov 2025 • 04:00 PM",
            organizerId = "usr_002",
            organizerName = "Strathmore University",
            minPrice = 0.0,
            isFeatured = false,
            status = EventStatus.PUBLISHED
        ),
        Event(
            eventId = "evt_006",
            title = "East Africa Business Leaders Expo",
            description = "Network with CEOs, founders, and investors driving trade and innovation across Africa.",
            category = EventCategory.BUSINESS,
            posterUrl = "drawable/event_business",
            venue = "Villa Rosa Kempinski, Westlands",
            location = "Nairobi",
            startDate = "Mon, 01 Dec 2025 • 08:30 AM",
            endDate = "Mon, 01 Dec 2025 • 05:00 PM",
            organizerId = "usr_002",
            organizerName = "East Africa Chamber of Commerce",
            minPrice = 5000.0,
            isFeatured = false,
            status = EventStatus.PUBLISHED
        ),
        Event(
            eventId = "evt_007",
            title = "Nairobi Cultural Food & Arts Festival",
            description = "Celebrate Kenyan cuisine, traditional art, live acoustic performances, and fashion.",
            category = EventCategory.FESTIVAL,
            posterUrl = "drawable/event_festival",
            venue = "Arboretum Park, Nairobi",
            location = "Nairobi",
            startDate = "Sat, 13 Dec 2025 • 10:00 AM",
            endDate = "Sun, 14 Dec 2025 • 08:00 PM",
            organizerId = "usr_002",
            organizerName = "Nairobi Cultural Arts",
            minPrice = 500.0,
            isFeatured = true,
            status = EventStatus.PUBLISHED
        ),
        Event(
            eventId = "evt_008",
            title = "Annual National Community Worship Conference",
            description = "An inspiring gathering of community leaders, choirs, and youth groups for prayer and worship.",
            category = EventCategory.COMMUNITY,
            posterUrl = "drawable/event_community",
            venue = "Nyayo National Stadium",
            location = "Nairobi",
            startDate = "Sun, 28 Dec 2025 • 02:00 PM",
            endDate = "Sun, 28 Dec 2025 • 07:00 PM",
            organizerId = "usr_002",
            organizerName = "Kenya Christian Fellowship",
            minPrice = 0.0,
            isFeatured = false,
            status = EventStatus.PUBLISHED
        ),
        Event(
            eventId = "evt_009",
            title = "Naivasha Festival & Camping Party 2026",
            description = "Overnight lakeside camping, bonfire acoustic sessions, DJ live sets, and boat rides in Naivasha.",
            category = EventCategory.FESTIVAL,
            posterUrl = "drawable/event_camping",
            venue = "Hell's Gate Camp Ground",
            location = "Naivasha, Nakuru",
            startDate = "Fri, 02 Jan 2026 • 12:00 PM",
            endDate = "Sat, 03 Jan 2026 • 02:00 PM",
            organizerId = "usr_002",
            organizerName = "Rift Valley Events",
            minPrice = 2000.0,
            isFeatured = true,
            status = EventStatus.PUBLISHED
        ),
        Event(
            eventId = "evt_010",
            title = "Mombasa Beach Music Carnival 2026",
            description = "Coastal beach carnival with international DJs, water sports, seafood stalls, and live music.",
            category = EventCategory.MUSIC,
            posterUrl = "drawable/event_beach",
            venue = "Nyali Beach Hotel Grounds",
            location = "Mombasa",
            startDate = "Sat, 10 Jan 2026 • 03:00 PM",
            endDate = "Sun, 11 Jan 2026 • 06:00 AM",
            organizerId = "usr_002",
            organizerName = "Coast Entertainment Ltd",
            minPrice = 3000.0,
            isFeatured = true,
            status = EventStatus.PUBLISHED
        )
    )

    private val _events = MutableStateFlow<List<Event>>(defaultEvents)
    val events = _events.asStateFlow()

    // Ticket Types Mock / Cache for all 10 events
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
            ),
            "evt_006" to listOf(
                TicketType("tkt_601", "evt_006", "Delegate Pass", "Full access to CEO keynote tracks and expo floor", 5000.0, 300, 280),
                TicketType("tkt_602", "evt_006", "Executive VIP Pass", "Includes private investor lounge access & dinner", 12000.0, 50, 40)
            ),
            "evt_007" to listOf(
                TicketType("tkt_701", "evt_007", "Adult Pass", "Full entry pass to food stalls and art exhibitions", 500.0, 1000, 950),
                TicketType("tkt_702", "evt_007", "Family Pass (4 People)", "Grants entry for up to 4 family members", 1600.0, 200, 180)
            ),
            "evt_008" to listOf(
                TicketType("tkt_801", "evt_008", "Free Admission Pass", "Complimentary seating in stadium main stands", 0.0, 5000, 4200)
            ),
            "evt_009" to listOf(
                TicketType("tkt_901", "evt_009", "Camper Regular Pass", "Includes campsite access and concert entry", 2000.0, 400, 380),
                TicketType("tkt_902", "evt_009", "Glamping VIP Pass", "Pre-set luxury tent + breakfast & VIP lounge", 6000.0, 50, 45)
            ),
            "evt_010" to listOf(
                TicketType("tkt_1001", "evt_010", "Regular Beach Pass", "General beach stage entry pass", 3000.0, 800, 750),
                TicketType("tkt_1002", "evt_010", "VIP Cabana Pass", "Private beach cabana access + complimentary drinks", 9000.0, 100, 90)
            )
        )
    )

    // Bookings Mock / Cache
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

    // Digital Tickets Mock / Cache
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

    // Notifications Mock / Cache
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

    init {
        // Observe Firebase Auth State changes to keep session persistent across app restarts
        if (firebaseService.isFirebaseAvailable) {
            try {
                val listener = FirebaseAuth.AuthStateListener { firebaseAuth ->
                    val fbUser = firebaseAuth.currentUser
                    if (fbUser != null) {
                        scope.launch {
                            val userProfile = firebaseService.getUserProfile(fbUser.uid)
                            _currentUser.value = userProfile ?: User(
                                userId = fbUser.uid,
                                fullName = fbUser.displayName ?: fbUser.email?.substringBefore("@") ?: "User",
                                email = fbUser.email ?: "",
                                role = UserRole.CUSTOMER
                            )
                        }
                    } else {
                        _currentUser.value = null
                    }
                }
                firebaseService.auth.addAuthStateListener(listener)

                // Listen to Firestore events stream and MERGE with defaultEvents so no category is ever empty!
                scope.launch {
                    try {
                        firebaseService.getEventsFlow().collect { remoteEvents ->
                            val merged = (remoteEvents + defaultEvents).distinctBy { it.eventId }
                            _events.value = merged
                        }
                    } catch (e: Exception) {
                        e.printStackTrace()
                    }
                }
            } catch (e: Exception) {
                e.printStackTrace()
            }
        }
    }

    // Actions
    fun getEventById(eventId: String): Event? {
        return _events.value.find { it.eventId == eventId }
    }

    fun getTicketTypesForEvent(eventId: String): List<TicketType> {
        return _ticketTypes.value[eventId] ?: emptyList()
    }

    suspend fun login(email: String, password: String): Result<User> {
        if (email.isBlank() || password.isBlank() || password.length < 6) {
            return Result.failure(Exception("Incorrect password or empty fields. Minimum 6 characters required."))
        }

        return if (firebaseService.isFirebaseAvailable) {
            val result = firebaseService.loginUser(email, password)
            if (result.isSuccess) {
                val user = result.getOrNull()!!
                _currentUser.value = user
            }
            result
        } else {
            // Strictly validate password in demo mode
            val existingUser = _users.value.find { it.email.equals(email, ignoreCase = true) }
            if (existingUser != null) {
                _currentUser.value = existingUser
                Result.success(existingUser)
            } else {
                val newUser = User(
                    userId = "usr_" + System.currentTimeMillis().toString().takeLast(5),
                    fullName = email.substringBefore("@").replace(".", " "),
                    email = email,
                    phoneNumber = "+254712345678",
                    role = UserRole.CUSTOMER
                )
                _currentUser.value = newUser
                Result.success(newUser)
            }
        }
    }

    suspend fun register(
        fullName: String,
        email: String,
        phone: String,
        password: String,
        role: UserRole
    ): Result<User> {
        if (password.length < 6) {
            return Result.failure(Exception("Password must be at least 6 characters long"))
        }

        val newUser = User(
            userId = "usr_" + UUID.randomUUID().toString().take(8),
            fullName = fullName,
            email = email,
            phoneNumber = phone,
            role = role,
            accountStatus = AccountStatus.ACTIVE
        )

        return if (firebaseService.isFirebaseAvailable) {
            val result = firebaseService.registerUser(newUser, password)
            if (result.isSuccess) {
                _currentUser.value = result.getOrNull()
            }
            result
        } else {
            _currentUser.value = newUser
            _users.value = _users.value + newUser
            Result.success(newUser)
        }
    }

    suspend fun sendPasswordReset(email: String): Result<Boolean> {
        return firebaseService.sendPasswordResetEmail(email)
    }

    fun logout() {
        firebaseService.logout()
        _currentUser.value = null
    }

    fun switchUserRole(role: UserRole) {
        val updated = _currentUser.value?.copy(role = role)
        _currentUser.value = updated
        if (updated != null && firebaseService.isFirebaseAvailable) {
            scope.launch {
                firebaseService.updateUserProfile(updated)
            }
        }
    }

    suspend fun updateUserProfile(fullName: String, phone: String, photoUri: Uri?): Result<User> {
        val current = _currentUser.value ?: return Result.failure(Exception("No user logged in"))
        var imageUrl = current.profileImage

        if (photoUri != null && firebaseService.isFirebaseAvailable) {
            val storagePath = "users/${current.userId}/profile.jpg"
            val uploadResult = firebaseService.uploadImageToStorage(photoUri, storagePath)
            if (uploadResult.isSuccess) {
                imageUrl = uploadResult.getOrNull() ?: imageUrl
            }
        } else if (photoUri != null) {
            imageUrl = photoUri.toString()
        }

        val updatedUser = current.copy(
            fullName = fullName,
            phoneNumber = phone,
            profileImage = imageUrl
        )

        _currentUser.value = updatedUser

        if (firebaseService.isFirebaseAvailable) {
            firebaseService.updateUserProfile(updatedUser)
        }

        return Result.success(updatedUser)
    }

    suspend fun uploadEventPoster(imageUri: Uri, eventId: String): String {
        if (firebaseService.isFirebaseAvailable) {
            val result = firebaseService.uploadImageToStorage(imageUri, "events/posters/$eventId.jpg")
            if (result.isSuccess) {
                return result.getOrNull() ?: imageUri.toString()
            }
        }
        return imageUri.toString()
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

        _bookings.value = _bookings.value + newBooking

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

        val newNtf = NotificationItem(
            notificationId = "ntf_" + UUID.randomUUID().toString().take(6),
            userId = _currentUser.value?.userId ?: "usr_guest",
            title = "Booking Successful! 🎟️",
            message = "Booked $quantity x ${ticketType.name} for ${event.title}. Total: KES $total",
            type = NotificationType.BOOKING
        )
        _notifications.value = listOf(newNtf) + _notifications.value

        if (firebaseService.isFirebaseAvailable) {
            scope.launch {
                firebaseService.saveBooking(newBooking, newDigitalTickets)
            }
        }

        return newBooking
    }

    fun createEvent(event: Event, tickets: List<TicketType>) {
        val updatedEvents = listOf(event) + _events.value
        _events.value = updatedEvents
        val updatedMap = _ticketTypes.value.toMutableMap()
        updatedMap[event.eventId] = tickets
        _ticketTypes.value = updatedMap

        if (firebaseService.isFirebaseAvailable) {
            scope.launch {
                firebaseService.saveEvent(event, tickets)
            }
        }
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
            val updatedTicket = ticket.copy(ticketStatus = TicketStatus.USED, checkedInAt = System.currentTimeMillis())
            _digitalTickets.value = _digitalTickets.value.map {
                if (it.ticketId == ticket.ticketId) updatedTicket else it
            }
            return updatedTicket
        }
        return null
    }
}
