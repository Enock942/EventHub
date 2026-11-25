package com.eventhub.app.ui.screens.customer

import androidx.compose.foundation.background
import androidx.compose.foundation.layout.*
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.foundation.text.KeyboardOptions
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.PhoneAndroid
import androidx.compose.material3.*
import androidx.compose.runtime.*
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.input.KeyboardType
import androidx.compose.ui.unit.dp
import com.eventhub.app.ui.components.EventHubTopAppBar
import com.eventhub.app.ui.components.PrimaryButton
import com.eventhub.app.ui.theme.PrimaryDeepPurple
import com.eventhub.app.ui.theme.SuccessGreen
import com.eventhub.app.utils.Formatters
import com.eventhub.app.viewmodel.AuthViewModel
import com.eventhub.app.viewmodel.BookingViewModel
import com.eventhub.app.viewmodel.EventViewModel
import kotlinx.coroutines.delay
import kotlinx.coroutines.launch

@Composable
fun MpesaPaymentScreen(
    eventId: String,
    ticketTypeId: String,
    quantity: Int,
    eventViewModel: EventViewModel,
    bookingViewModel: BookingViewModel,
    authViewModel: AuthViewModel,
    onPaymentSuccess: (bookingId: String) -> Unit,
    onNavigateBack: () -> Unit
) {
    val currentUser by authViewModel.currentUser.collectAsState()
    val event = remember(eventId) { eventViewModel.getEventById(eventId) }
    val ticketType = remember(eventId, ticketTypeId) {
        eventViewModel.getTicketTypesForEvent(eventId).find { it.ticketTypeId == ticketTypeId }
    }

    var phoneNumber by remember { mutableStateOf(currentUser?.phoneNumber ?: "0712345678") }
    var isProcessing by remember { mutableStateOf(false) }
    var statusText by remember { mutableStateOf("") }
    var errorMessage by remember { mutableStateOf<String?>(null) }
    val scope = rememberCoroutineScope()

    if (event == null || ticketType == null) return

    val totalAmount = ticketType.price * quantity

    Scaffold(
        topBar = {
            EventHubTopAppBar(
                title = "M-Pesa Express Payment",
                canNavigateBack = true,
                onNavigateBack = onNavigateBack
            )
        }
    ) { padding ->
        Column(
            modifier = Modifier
                .fillMaxSize()
                .padding(padding)
                .padding(24.dp),
            horizontalAlignment = Alignment.CenterHorizontally,
            verticalArrangement = Arrangement.SpaceBetween
        ) {
            Column(horizontalAlignment = Alignment.CenterHorizontally) {
                Box(
                    modifier = Modifier
                        .size(80.dp)
                        .background(SuccessGreen.copy(alpha = 0.15f), RoundedCornerShape(40.dp)),
                    contentAlignment = Alignment.Center
                ) {
                    Icon(
                        imageVector = Icons.Default.PhoneAndroid,
                        contentDescription = "M-Pesa",
                        tint = SuccessGreen,
                        modifier = Modifier.size(48.dp)
                    )
                }

                Spacer(modifier = Modifier.height(16.dp))

                Text(
                    text = "Pay with M-Pesa Express",
                    style = MaterialTheme.typography.headlineSmall,
                    fontWeight = FontWeight.Bold
                )

                Text(
                    text = "Amount: ${Formatters.formatCurrency(totalAmount)}",
                    style = MaterialTheme.typography.titleLarge,
                    color = PrimaryDeepPurple,
                    fontWeight = FontWeight.Bold
                )

                Spacer(modifier = Modifier.height(24.dp))

                Card(
                    modifier = Modifier.fillMaxWidth(),
                    colors = CardDefaults.cardColors(containerColor = MaterialTheme.colorScheme.surface)
                ) {
                    Column(modifier = Modifier.padding(16.dp)) {
                        Text(
                            text = "1. Enter your registered M-Pesa phone number.",
                            style = MaterialTheme.typography.bodyMedium
                        )
                        Spacer(modifier = Modifier.height(4.dp))
                        Text(
                            text = "2. Press 'Pay Now' to receive an STK Push prompt on your mobile phone.",
                            style = MaterialTheme.typography.bodyMedium
                        )
                        Spacer(modifier = Modifier.height(4.dp))
                        Text(
                            text = "3. Enter your M-Pesa PIN to complete payment.",
                            style = MaterialTheme.typography.bodyMedium
                        )
                    }
                }

                Spacer(modifier = Modifier.height(24.dp))

                OutlinedTextField(
                    value = phoneNumber,
                    onValueChange = { phoneNumber = it },
                    label = { Text("M-Pesa Phone Number") },
                    leadingIcon = { Text("🇰🇪 +254", modifier = Modifier.padding(start = 8.dp), fontWeight = FontWeight.Bold) },
                    modifier = Modifier.fillMaxWidth(),
                    keyboardOptions = KeyboardOptions(keyboardType = KeyboardType.Phone),
                    singleLine = true,
                    enabled = !isProcessing
                )

                if (errorMessage != null) {
                    Spacer(modifier = Modifier.height(8.dp))
                    Text(text = errorMessage!!, color = MaterialTheme.colorScheme.error)
                }

                if (isProcessing) {
                    Spacer(modifier = Modifier.height(24.dp))
                    CircularProgressIndicator(color = PrimaryDeepPurple)
                    Spacer(modifier = Modifier.height(12.dp))
                    Text(
                        text = statusText,
                        style = MaterialTheme.typography.bodyMedium,
                        fontWeight = FontWeight.Bold,
                        color = PrimaryDeepPurple
                    )
                }
            }

            PrimaryButton(
                text = if (isProcessing) "Processing..." else "Pay KES ${totalAmount.toInt()} Now",
                onClick = {
                    if (!Formatters.isValidKenyanPhone(phoneNumber)) {
                        errorMessage = "Invalid Kenyan phone number format"
                    } else {
                        errorMessage = null
                        isProcessing = true
                        scope.launch {
                            statusText = "Initiating Daraja STK Push..."
                            delay(1500)
                            statusText = "Waiting for customer PIN entry..."
                            delay(2000)
                            statusText = "Verifying Safaricom Callback..."
                            delay(1500)

                            val newBooking = bookingViewModel.processMpesaBooking(
                                eventId = eventId,
                                ticketTypeId = ticketTypeId,
                                quantity = quantity,
                                mpesaPhone = Formatters.formatPhoneNumber(phoneNumber)
                            )
                            onPaymentSuccess(newBooking.bookingId)
                        }
                    }
                },
                enabled = !isProcessing
            )
        }
    }
}
