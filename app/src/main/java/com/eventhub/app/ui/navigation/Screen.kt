package com.eventhub.app.ui.navigation

sealed class Screen(val route: String) {
    // Auth Screens
    object Splash : Screen("splash")
    object Welcome : Screen("welcome")
    object Login : Screen("login")
    object Register : Screen("register")
    object ForgotPassword : Screen("forgot_password")
    object ProfileSetup : Screen("profile_setup")

    // Customer Screens
    object Home : Screen("home")
    object Explore : Screen("explore")
    object Search : Screen("search")
    object Categories : Screen("categories")
    object EventDetail : Screen("event_detail/{eventId}") {
        fun createRoute(eventId: String) = "event_detail/$eventId"
    }
    object TicketSelection : Screen("ticket_selection/{eventId}") {
        fun createRoute(eventId: String) = "ticket_selection/$eventId"
    }
    object BookingSummary : Screen("booking_summary/{eventId}/{ticketTypeId}/{quantity}") {
        fun createRoute(eventId: String, ticketTypeId: String, quantity: Int) =
            "booking_summary/$eventId/$ticketTypeId/$quantity"
    }
    object MpesaPayment : Screen("mpesa_payment/{eventId}/{ticketTypeId}/{quantity}") {
        fun createRoute(eventId: String, ticketTypeId: String, quantity: Int) =
            "mpesa_payment/$eventId/$ticketTypeId/$quantity"
    }
    object PaymentConfirmation : Screen("payment_confirmation/{bookingId}") {
        fun createRoute(bookingId: String) = "payment_confirmation/$bookingId"
    }
    object MyBookings : Screen("my_tickets")
    object DigitalTicket : Screen("digital_ticket/{ticketId}") {
        fun createRoute(ticketId: String) = "digital_ticket/$ticketId"
    }
    object QrTicket : Screen("qr_ticket/{ticketId}") {
        fun createRoute(ticketId: String) = "qr_ticket/$ticketId"
    }
    object Notifications : Screen("notifications")
    object Profile : Screen("profile")
    object EditProfile : Screen("edit_profile")

    // Organizer Screens
    object OrganizerDashboard : Screen("organizer_dashboard")
    object CreateEvent : Screen("create_event")
    object EditEvent : Screen("edit_event/{eventId}") {
        fun createRoute(eventId: String) = "edit_event/$eventId"
    }
    object ManageEvents : Screen("manage_events")
    object QrVerify : Screen("qr_verify")
    object SalesAnalytics : Screen("sales_analytics")

    // Admin Screens
    object AdminDashboard : Screen("admin_dashboard")
    object UserManagement : Screen("user_management")
    object EventApprovals : Screen("event_approvals")
    object PaymentMonitoring : Screen("payment_monitoring")
}
