package com.eventhub.app.ui.navigation

import androidx.compose.foundation.layout.padding
import androidx.compose.material3.Scaffold
import androidx.compose.runtime.Composable
import androidx.compose.runtime.collectAsState
import androidx.compose.runtime.getValue
import androidx.compose.ui.Modifier
import androidx.lifecycle.viewmodel.compose.viewModel
import androidx.navigation.NavHostController
import androidx.navigation.NavType
import androidx.navigation.compose.NavHost
import androidx.navigation.compose.composable
import androidx.navigation.compose.currentBackStackEntryAsState
import androidx.navigation.compose.rememberNavController
import androidx.navigation.navArgument
import com.eventhub.app.domain.model.UserRole
import com.eventhub.app.ui.components.EventHubBottomNavigation
import com.eventhub.app.ui.screens.admin.AdminDashboardScreen
import com.eventhub.app.ui.screens.admin.EventApprovalScreen
import com.eventhub.app.ui.screens.admin.PaymentMonitoringScreen
import com.eventhub.app.ui.screens.admin.UserManagementScreen
import com.eventhub.app.ui.screens.auth.ForgotPasswordScreen
import com.eventhub.app.ui.screens.auth.LoginScreen
import com.eventhub.app.ui.screens.auth.ProfileSetupScreen
import com.eventhub.app.ui.screens.auth.RegisterScreen
import com.eventhub.app.ui.screens.auth.SplashScreen
import com.eventhub.app.ui.screens.auth.WelcomeScreen
import com.eventhub.app.ui.screens.customer.BookingSummaryScreen
import com.eventhub.app.ui.screens.customer.CustomerProfileScreen
import com.eventhub.app.ui.screens.customer.DigitalTicketScreen
import com.eventhub.app.ui.screens.customer.EditProfileScreen
import com.eventhub.app.ui.screens.customer.EventDetailScreen
import com.eventhub.app.ui.screens.customer.ExploreScreen
import com.eventhub.app.ui.screens.customer.HomeScreen
import com.eventhub.app.ui.screens.customer.MpesaPaymentScreen
import com.eventhub.app.ui.screens.customer.MyBookingsScreen
import com.eventhub.app.ui.screens.customer.NotificationsScreen
import com.eventhub.app.ui.screens.customer.PaymentConfirmationScreen
import com.eventhub.app.ui.screens.customer.SearchScreen
import com.eventhub.app.ui.screens.customer.TicketSelectionScreen
import com.eventhub.app.ui.screens.organizer.CreateEventScreen
import com.eventhub.app.ui.screens.organizer.ManageEventsScreen
import com.eventhub.app.ui.screens.organizer.OrganizerDashboardScreen
import com.eventhub.app.ui.screens.organizer.QrVerificationScreen
import com.eventhub.app.viewmodel.AdminViewModel
import com.eventhub.app.viewmodel.AuthViewModel
import com.eventhub.app.viewmodel.BookingViewModel
import com.eventhub.app.viewmodel.EventViewModel
import com.eventhub.app.viewmodel.OrganizerViewModel

@Composable
fun EventHubNavGraph(
    navController: NavHostController = rememberNavController(),
    authViewModel: AuthViewModel = viewModel(),
    eventViewModel: EventViewModel = viewModel(),
    bookingViewModel: BookingViewModel = viewModel(),
    organizerViewModel: OrganizerViewModel = viewModel(),
    adminViewModel: AdminViewModel = viewModel()
) {
    val currentUser by authViewModel.currentUser.collectAsState()
    val navBackStackEntry by navController.currentBackStackEntryAsState()
    val currentRoute = navBackStackEntry?.destination?.route ?: Screen.Splash.route

    val userRole = currentUser?.role ?: UserRole.CUSTOMER

    val bottomNavRoutes = setOf(
        Screen.Home.route,
        Screen.Explore.route,
        Screen.MyBookings.route,
        Screen.Notifications.route,
        Screen.Profile.route,
        Screen.OrganizerDashboard.route,
        Screen.ManageEvents.route,
        Screen.AdminDashboard.route
    )

    val showBottomBar = currentRoute in bottomNavRoutes

    Scaffold(
        bottomBar = {
            if (showBottomBar) {
                EventHubBottomNavigation(
                    currentRoute = currentRoute,
                    userRole = userRole,
                    onNavigate = { targetRoute ->
                        navController.navigate(targetRoute) {
                            popUpTo(Screen.Home.route) { saveState = true }
                            launchSingleTop = true
                            restoreState = true
                        }
                    }
                )
            }
        }
    ) { innerPadding ->
        NavHost(
            navController = navController,
            startDestination = Screen.Splash.route,
            modifier = Modifier.padding(innerPadding)
        ) {
            // Splash & Auth Routes
            composable(Screen.Splash.route) {
                SplashScreen(
                    onSplashFinished = {
                        // Always route to Welcome/Login on launch so user authenticates with credentials
                        val destination = if (currentUser != null) {
                            when (currentUser?.role) {
                                UserRole.CUSTOMER -> Screen.Home.route
                                UserRole.ORGANIZER -> Screen.OrganizerDashboard.route
                                UserRole.ADMIN -> Screen.AdminDashboard.route
                                null -> Screen.Welcome.route
                            }
                        } else {
                            Screen.Welcome.route
                        }
                        navController.navigate(destination) {
                            popUpTo(Screen.Splash.route) { inclusive = true }
                        }
                    }
                )
            }

            composable(Screen.Welcome.route) {
                WelcomeScreen(
                    onNavigateToLogin = { navController.navigate(Screen.Login.route) },
                    onNavigateToRegister = { navController.navigate(Screen.Register.route) }
                )
            }

            composable(Screen.Login.route) {
                LoginScreen(
                    authViewModel = authViewModel,
                    onLoginSuccess = { role ->
                        val destination = when (role) {
                            UserRole.CUSTOMER -> Screen.Home.route
                            UserRole.ORGANIZER -> Screen.OrganizerDashboard.route
                            UserRole.ADMIN -> Screen.AdminDashboard.route
                        }
                        navController.navigate(destination) {
                            popUpTo(Screen.Welcome.route) { inclusive = true }
                        }
                    },
                    onNavigateToRegister = { navController.navigate(Screen.Register.route) },
                    onNavigateToForgotPassword = { navController.navigate(Screen.ForgotPassword.route) }
                )
            }

            composable(Screen.Register.route) {
                RegisterScreen(
                    authViewModel = authViewModel,
                    onRegisterSuccess = { role ->
                        val destination = when (role) {
                            UserRole.CUSTOMER -> Screen.Home.route
                            UserRole.ORGANIZER -> Screen.OrganizerDashboard.route
                            UserRole.ADMIN -> Screen.AdminDashboard.route
                        }
                        navController.navigate(destination) {
                            popUpTo(Screen.Welcome.route) { inclusive = true }
                        }
                    },
                    onNavigateToLogin = { navController.navigate(Screen.Login.route) }
                )
            }

            composable(Screen.ForgotPassword.route) {
                ForgotPasswordScreen(
                    onNavigateBack = { navController.popBackStack() }
                )
            }

            composable(Screen.ProfileSetup.route) {
                ProfileSetupScreen(
                    onComplete = { navController.navigate(Screen.Home.route) }
                )
            }

            // Customer Routes
            composable(Screen.Home.route) {
                HomeScreen(
                    eventViewModel = eventViewModel,
                    authViewModel = authViewModel,
                    onNavigateToEventDetail = { eventId ->
                        navController.navigate(Screen.EventDetail.createRoute(eventId))
                    },
                    onNavigateToSearch = { navController.navigate(Screen.Search.route) },
                    onNavigateToExplore = { navController.navigate(Screen.Explore.route) },
                    onNavigateToNotifications = { navController.navigate(Screen.Notifications.route) }
                )
            }

            composable(Screen.Explore.route) {
                ExploreScreen(
                    eventViewModel = eventViewModel,
                    onNavigateToEventDetail = { eventId ->
                        navController.navigate(Screen.EventDetail.createRoute(eventId))
                    }
                )
            }

            composable(Screen.Search.route) {
                SearchScreen(
                    eventViewModel = eventViewModel,
                    onNavigateToEventDetail = { eventId ->
                        navController.navigate(Screen.EventDetail.createRoute(eventId))
                    },
                    onNavigateBack = { navController.popBackStack() }
                )
            }

            composable(
                route = Screen.EventDetail.route,
                arguments = listOf(navArgument("eventId") { type = NavType.StringType })
            ) { backStackEntry ->
                val eventId = backStackEntry.arguments?.getString("eventId") ?: ""
                EventDetailScreen(
                    eventId = eventId,
                    eventViewModel = eventViewModel,
                    onNavigateToTicketSelection = { id ->
                        navController.navigate(Screen.TicketSelection.createRoute(id))
                    },
                    onNavigateBack = { navController.popBackStack() }
                )
            }

            composable(
                route = Screen.TicketSelection.route,
                arguments = listOf(navArgument("eventId") { type = NavType.StringType })
            ) { backStackEntry ->
                val eventId = backStackEntry.arguments?.getString("eventId") ?: ""
                TicketSelectionScreen(
                    eventId = eventId,
                    eventViewModel = eventViewModel,
                    onNavigateToBookingSummary = { id, tktId, qty ->
                        navController.navigate(Screen.BookingSummary.createRoute(id, tktId, qty))
                    },
                    onNavigateBack = { navController.popBackStack() }
                )
            }

            composable(
                route = Screen.BookingSummary.route,
                arguments = listOf(
                    navArgument("eventId") { type = NavType.StringType },
                    navArgument("ticketTypeId") { type = NavType.StringType },
                    navArgument("quantity") { type = NavType.IntType }
                )
            ) { backStackEntry ->
                val eventId = backStackEntry.arguments?.getString("eventId") ?: ""
                val ticketTypeId = backStackEntry.arguments?.getString("ticketTypeId") ?: ""
                val quantity = backStackEntry.arguments?.getInt("quantity") ?: 1
                BookingSummaryScreen(
                    eventId = eventId,
                    ticketTypeId = ticketTypeId,
                    quantity = quantity,
                    eventViewModel = eventViewModel,
                    onProceedToPayment = { id, tktId, qty ->
                        navController.navigate(Screen.MpesaPayment.createRoute(id, tktId, qty))
                    },
                    onNavigateBack = { navController.popBackStack() }
                )
            }

            composable(
                route = Screen.MpesaPayment.route,
                arguments = listOf(
                    navArgument("eventId") { type = NavType.StringType },
                    navArgument("ticketTypeId") { type = NavType.StringType },
                    navArgument("quantity") { type = NavType.IntType }
                )
            ) { backStackEntry ->
                val eventId = backStackEntry.arguments?.getString("eventId") ?: ""
                val ticketTypeId = backStackEntry.arguments?.getString("ticketTypeId") ?: ""
                val quantity = backStackEntry.arguments?.getInt("quantity") ?: 1
                MpesaPaymentScreen(
                    eventId = eventId,
                    ticketTypeId = ticketTypeId,
                    quantity = quantity,
                    eventViewModel = eventViewModel,
                    bookingViewModel = bookingViewModel,
                    authViewModel = authViewModel,
                    onPaymentSuccess = { bookingId ->
                        navController.navigate(Screen.PaymentConfirmation.createRoute(bookingId)) {
                            popUpTo(Screen.Home.route)
                        }
                    },
                    onNavigateBack = { navController.popBackStack() }
                )
            }

            composable(
                route = Screen.PaymentConfirmation.route,
                arguments = listOf(navArgument("bookingId") { type = NavType.StringType })
            ) { backStackEntry ->
                val bookingId = backStackEntry.arguments?.getString("bookingId") ?: ""
                PaymentConfirmationScreen(
                    bookingId = bookingId,
                    bookingViewModel = bookingViewModel,
                    onViewTickets = { navController.navigate(Screen.MyBookings.route) },
                    onGoToHome = { navController.navigate(Screen.Home.route) }
                )
            }

            composable(Screen.MyBookings.route) {
                MyBookingsScreen(
                    bookingViewModel = bookingViewModel,
                    onNavigateToDigitalTicket = { ticketId ->
                        navController.navigate(Screen.DigitalTicket.createRoute(ticketId))
                    }
                )
            }

            composable(
                route = Screen.DigitalTicket.route,
                arguments = listOf(navArgument("ticketId") { type = NavType.StringType })
            ) { backStackEntry ->
                val ticketId = backStackEntry.arguments?.getString("ticketId") ?: ""
                DigitalTicketScreen(
                    ticketId = ticketId,
                    bookingViewModel = bookingViewModel,
                    onNavigateBack = { navController.popBackStack() }
                )
            }

            composable(Screen.Notifications.route) {
                NotificationsScreen(bookingViewModel = bookingViewModel)
            }

            composable(Screen.Profile.route) {
                CustomerProfileScreen(
                    authViewModel = authViewModel,
                    onNavigateToEditProfile = { navController.navigate(Screen.EditProfile.route) },
                    onNavigateToTickets = { navController.navigate(Screen.MyBookings.route) },
                    onNavigateToNotifications = { navController.navigate(Screen.Notifications.route) },
                    onLogout = {
                        navController.navigate(Screen.Welcome.route) {
                            popUpTo(0) { inclusive = true }
                        }
                    }
                )
            }

            composable(Screen.EditProfile.route) {
                EditProfileScreen(
                    authViewModel = authViewModel,
                    onNavigateBack = { navController.popBackStack() }
                )
            }

            // Organizer Routes
            composable(Screen.OrganizerDashboard.route) {
                OrganizerDashboardScreen(
                    organizerViewModel = organizerViewModel,
                    onCreateEvent = { navController.navigate(Screen.CreateEvent.route) },
                    onManageEvents = { navController.navigate(Screen.ManageEvents.route) },
                    onQrScan = { navController.navigate(Screen.QrVerify.route) }
                )
            }

            composable(Screen.CreateEvent.route) {
                CreateEventScreen(
                    organizerViewModel = organizerViewModel,
                    onNavigateBack = { navController.popBackStack() }
                )
            }

            composable(Screen.ManageEvents.route) {
                ManageEventsScreen(
                    organizerViewModel = organizerViewModel,
                    onNavigateBack = { navController.popBackStack() }
                )
            }

            composable(Screen.QrVerify.route) {
                QrVerificationScreen(
                    organizerViewModel = organizerViewModel,
                    onNavigateBack = { navController.popBackStack() }
                )
            }

            // Admin Routes
            composable(Screen.AdminDashboard.route) {
                AdminDashboardScreen(
                    adminViewModel = adminViewModel,
                    onNavigateToApprovals = { navController.navigate(Screen.EventApprovals.route) },
                    onNavigateToUsers = { navController.navigate(Screen.UserManagement.route) },
                    onNavigateToPayments = { navController.navigate(Screen.PaymentMonitoring.route) }
                )
            }

            composable(Screen.EventApprovals.route) {
                EventApprovalScreen(
                    adminViewModel = adminViewModel,
                    onNavigateBack = { navController.popBackStack() }
                )
            }

            composable(Screen.UserManagement.route) {
                UserManagementScreen(
                    adminViewModel = adminViewModel,
                    onNavigateBack = { navController.popBackStack() }
                )
            }

            composable(Screen.PaymentMonitoring.route) {
                PaymentMonitoringScreen(
                    adminViewModel = adminViewModel,
                    onNavigateBack = { navController.popBackStack() }
                )
            }
        }
    }
}
