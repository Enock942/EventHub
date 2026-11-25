package com.eventhub.app.domain.model

enum class UserRole {
    CUSTOMER,
    ORGANIZER,
    ADMIN
}

enum class AccountStatus {
    ACTIVE,
    SUSPENDED,
    PENDING_VERIFICATION
}

data class User(
    val userId: String = "",
    val fullName: String = "",
    val email: String = "",
    val phoneNumber: String = "",
    val profileImage: String = "",
    val role: UserRole = UserRole.CUSTOMER,
    val createdAt: Long = System.currentTimeMillis(),
    val accountStatus: AccountStatus = AccountStatus.ACTIVE
)

enum class EventCategory(val displayName: String) {
    ALL("All"),
    TECH("Technology"),
    MUSIC("Music Concerts"),
    UNIVERSITY("University Events"),
    WORKSHOP("Workshops & Seminars"),
    SPORTS("Sports"),
    BUSINESS("Business & Networking"),
    FESTIVAL("Festivals"),
    COMMUNITY("Religious & Community")
}

enum class EventStatus {
    DRAFT,
    PENDING_APPROVAL,
    PUBLISHED,
    REJECTED,
    CANCELLED
}

data class Event(
    val eventId: String = "",
    val title: String = "",
    val description: String = "",
    val category: EventCategory = EventCategory.TECH,
    val posterUrl: String = "",
    val venue: String = "",
    val location: String = "Nairobi, Kenya",
    val startDate: String = "",
    val endDate: String = "",
    val organizerId: String = "",
    val organizerName: String = "EventHub Organizer",
    val minPrice: Double = 0.0,
    val isFeatured: Boolean = false,
    val status: EventStatus = EventStatus.PUBLISHED,
    val createdAt: Long = System.currentTimeMillis()
)

data class TicketType(
    val ticketTypeId: String = "",
    val eventId: String = "",
    val name: String = "",
    val description: String = "",
    val price: Double = 0.0,
    val totalQuantity: Int = 100,
    val availableQuantity: Int = 100
)

enum class BookingStatus {
    PENDING,
    CONFIRMED,
    CANCELLED,
    EXPIRED
}

enum class PaymentStatus {
    UNPAID,
    PENDING,
    PAID,
    FAILED
}

data class Booking(
    val bookingId: String = "",
    val userId: String = "",
    val eventId: String = "",
    val eventTitle: String = "",
    val eventVenue: String = "",
    val eventDate: String = "",
    val ticketTypeId: String = "",
    val ticketTypeName: String = "",
    val quantity: Int = 1,
    val totalAmount: Double = 0.0,
    val bookingStatus: BookingStatus = BookingStatus.CONFIRMED,
    val paymentStatus: PaymentStatus = PaymentStatus.PAID,
    val mpesaPhoneNumber: String = "",
    val createdAt: Long = System.currentTimeMillis()
)

data class Payment(
    val paymentId: String = "",
    val bookingId: String = "",
    val userId: String = "",
    val amount: Double = 0.0,
    val paymentMethod: String = "M-Pesa STK Push",
    val transactionReference: String = "",
    val checkoutRequestId: String = "",
    val paymentStatus: PaymentStatus = PaymentStatus.PAID,
    val createdAt: Long = System.currentTimeMillis()
)

enum class TicketStatus {
    VALID,
    USED,
    CANCELLED
}

data class DigitalTicket(
    val ticketId: String = "",
    val bookingId: String = "",
    val eventId: String = "",
    val eventTitle: String = "",
    val eventVenue: String = "",
    val eventDate: String = "",
    val ticketTypeName: String = "",
    val customerName: String = "",
    val userId: String = "",
    val qrToken: String = "",
    val ticketStatus: TicketStatus = TicketStatus.VALID,
    val issuedAt: Long = System.currentTimeMillis(),
    val checkedInAt: Long? = null
)

enum class NotificationType {
    BOOKING,
    PAYMENT,
    EVENT_REMINDER,
    SYSTEM
}

data class NotificationItem(
    val notificationId: String = "",
    val userId: String = "",
    val title: String = "",
    val message: String = "",
    val type: NotificationType = NotificationType.SYSTEM,
    val isRead: Boolean = false,
    val createdAt: Long = System.currentTimeMillis()
)
