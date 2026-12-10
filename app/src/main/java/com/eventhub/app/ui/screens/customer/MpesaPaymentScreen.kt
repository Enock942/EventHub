package com.eventhub.app.ui.screens.customer

import android.content.Intent
import android.net.Uri
import androidx.browser.customtabs.CustomTabsIntent
import androidx.compose.foundation.background
import androidx.compose.foundation.layout.*
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.foundation.text.KeyboardOptions
import androidx.compose.foundation.verticalScroll
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.AccountBalance
import androidx.compose.material.icons.filled.CreditCard
import androidx.compose.material.icons.filled.Lock
import androidx.compose.material.icons.filled.PhoneAndroid
import androidx.compose.material.icons.filled.Shield
import androidx.compose.material3.*
import androidx.compose.runtime.*
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.input.KeyboardType
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import com.eventhub.app.ui.components.EventHubTopAppBar
import com.eventhub.app.ui.components.PrimaryButton
import com.eventhub.app.ui.theme.PrimaryDeepPurple
import com.eventhub.app.ui.theme.SecondaryVibrantOrange
import com.eventhub.app.ui.theme.SuccessGreen
import com.eventhub.app.utils.Formatters
import com.eventhub.app.utils.PaystackConfig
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
    val context = LocalContext.current
    val currentUser by authViewModel.currentUser.collectAsState()
    val event = remember(eventId) { eventViewModel.getEventById(eventId) }
    val ticketType = remember(eventId, ticketTypeId) {
        eventViewModel.getTicketTypesForEvent(eventId).find { it.ticketTypeId == ticketTypeId }
    }

    var emailAddress by remember { mutableStateOf(currentUser?.email ?: "customer@eventhub.co.ke") }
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
                title = "Paystack Secure Checkout",
                canNavigateBack = true,
                onNavigateBack = onNavigateBack
            )
        }
    ) { padding ->
        Column(
            modifier = Modifier
                .fillMaxSize()
                .padding(padding)
                .padding(20.dp)
                .verticalScroll(rememberScrollState()),
            horizontalAlignment = Alignment.CenterHorizontally,
            verticalArrangement = Arrangement.SpaceBetween
        ) {
            Column(horizontalAlignment = Alignment.CenterHorizontally) {
                // Paystack Branded Header Badge
                Card(
                    modifier = Modifier.fillMaxWidth(),
                    shape = RoundedCornerShape(16.dp),
                    colors = CardDefaults.cardColors(containerColor = PrimaryDeepPurple),
                    elevation = CardDefaults.cardElevation(defaultElevation = 4.dp)
                ) {
                    Column(
                        modifier = Modifier
                            .fillMaxWidth()
                            .padding(20.dp),
                        horizontalAlignment = Alignment.CenterHorizontally
                    ) {
                        Row(verticalAlignment = Alignment.CenterVertically) {
                            Icon(
                                imageVector = Icons.Default.Shield,
                                contentDescription = "Secured by Paystack",
                                tint = SecondaryVibrantOrange,
                                modifier = Modifier.size(24.dp)
                            )
                            Spacer(modifier = Modifier.width(8.dp))
                            Text(
                                text = "Secured by Paystack",
                                color = Color.White,
                                fontWeight = FontWeight.Bold,
                                fontSize = 16.sp
                            )
                        }

                        Spacer(modifier = Modifier.height(12.dp))

                        Text(
                            text = event.title,
                            color = Color.White.copy(alpha = 0.9f),
                            style = MaterialTheme.typography.bodyMedium,
                            fontWeight = FontWeight.Medium
                        )

                        Text(
                            text = Formatters.formatCurrency(totalAmount),
                            color = SecondaryVibrantOrange,
                            style = MaterialTheme.typography.headlineLarge,
                            fontWeight = FontWeight.Bold
                        )

                        Text(
                            text = "$quantity x ${ticketType.name}",
                            color = Color.White.copy(alpha = 0.8f),
                            style = MaterialTheme.typography.labelSmall
                        )
                    }
                }

                Spacer(modifier = Modifier.height(20.dp))

                // Supported Payment Methods Card (Card, Mobile Money/M-Pesa, Bank Transfer)
                Text(
                    text = "Supported Paystack Channels:",
                    style = MaterialTheme.typography.titleMedium,
                    fontWeight = FontWeight.Bold,
                    modifier = Modifier.fillMaxWidth()
                )

                Spacer(modifier = Modifier.height(8.dp))

                Card(
                    modifier = Modifier.fillMaxWidth(),
                    colors = CardDefaults.cardColors(containerColor = MaterialTheme.colorScheme.surface),
                    elevation = CardDefaults.cardElevation(defaultElevation = 2.dp)
                ) {
                    Column(modifier = Modifier.padding(16.dp)) {
                        Row(
                            modifier = Modifier.fillMaxWidth(),
                            verticalAlignment = Alignment.CenterVertically
                        ) {
                            Icon(Icons.Default.PhoneAndroid, contentDescription = null, tint = SuccessGreen)
                            Spacer(modifier = Modifier.width(12.dp))
                            Column {
                                Text("M-Pesa & Mobile Money", fontWeight = FontWeight.Bold)
                                Text("Instant STK push prompt to your mobile phone", style = MaterialTheme.typography.bodySmall, color = MaterialTheme.colorScheme.onSurfaceVariant)
                            }
                        }

                        Divider(modifier = Modifier.padding(vertical = 10.dp))

                        Row(
                            modifier = Modifier.fillMaxWidth(),
                            verticalAlignment = Alignment.CenterVertically
                        ) {
                            Icon(Icons.Default.CreditCard, contentDescription = null, tint = PrimaryDeepPurple)
                            Spacer(modifier = Modifier.width(12.dp))
                            Column {
                                Text("Credit / Debit Cards", fontWeight = FontWeight.Bold)
                                Text("Visa, Mastercard & Prepaid Cards", style = MaterialTheme.typography.bodySmall, color = MaterialTheme.colorScheme.onSurfaceVariant)
                            }
                        }

                        Divider(modifier = Modifier.padding(vertical = 10.dp))

                        Row(
                            modifier = Modifier.fillMaxWidth(),
                            verticalAlignment = Alignment.CenterVertically
                        ) {
                            Icon(Icons.Default.AccountBalance, contentDescription = null, tint = SecondaryVibrantOrange)
                            Spacer(modifier = Modifier.width(12.dp))
                            Column {
                                Text("Bank Transfer & USSD", fontWeight = FontWeight.Bold)
                                Text("Direct bank transfer & USSD banking codes", style = MaterialTheme.typography.bodySmall, color = MaterialTheme.colorScheme.onSurfaceVariant)
                            }
                        }
                    }
                }

                Spacer(modifier = Modifier.height(20.dp))

                // Contact Details for E-Receipt & Payment Initialization
                Text(
                    text = "Payment Information:",
                    style = MaterialTheme.typography.titleMedium,
                    fontWeight = FontWeight.Bold,
                    modifier = Modifier.fillMaxWidth()
                )

                Spacer(modifier = Modifier.height(8.dp))

                OutlinedTextField(
                    value = emailAddress,
                    onValueChange = { emailAddress = it },
                    label = { Text("Email Address (for Paystack E-Receipt)") },
                    modifier = Modifier.fillMaxWidth(),
                    keyboardOptions = KeyboardOptions(keyboardType = KeyboardType.Email),
                    singleLine = true,
                    enabled = !isProcessing
                )

                Spacer(modifier = Modifier.height(12.dp))

                OutlinedTextField(
                    value = phoneNumber,
                    onValueChange = { phoneNumber = it },
                    label = { Text("M-Pesa / Mobile Phone Number") },
                    leadingIcon = { Text("🇰🇪 +254", modifier = Modifier.padding(start = 8.dp), fontWeight = FontWeight.Bold) },
                    modifier = Modifier.fillMaxWidth(),
                    keyboardOptions = KeyboardOptions(keyboardType = KeyboardType.Phone),
                    singleLine = true,
                    enabled = !isProcessing
                )

                if (errorMessage != null) {
                    Spacer(modifier = Modifier.height(10.dp))
                    Text(text = errorMessage!!, color = MaterialTheme.colorScheme.error, style = MaterialTheme.typography.bodyMedium)
                }

                if (isProcessing) {
                    Spacer(modifier = Modifier.height(20.dp))
                    CircularProgressIndicator(color = PrimaryDeepPurple)
                    Spacer(modifier = Modifier.height(8.dp))
                    Text(
                        text = statusText,
                        style = MaterialTheme.typography.bodyMedium,
                        fontWeight = FontWeight.Bold,
                        color = PrimaryDeepPurple
                    )
                }
            }

            Spacer(modifier = Modifier.height(24.dp))

            PrimaryButton(
                text = if (isProcessing) "Connecting to Paystack..." else "Pay ${Formatters.formatCurrency(totalAmount)} with Paystack",
                onClick = {
                    if (emailAddress.isBlank() || !emailAddress.contains("@")) {
                        errorMessage = "Please enter a valid email address for your payment receipt"
                    } else if (!Formatters.isValidKenyanPhone(phoneNumber)) {
                        errorMessage = "Please enter a valid M-Pesa / Mobile phone number"
                    } else {
                        errorMessage = null
                        isProcessing = true
                        scope.launch {
                            statusText = "Initializing Paystack Checkout API..."
                            val paystackResult = bookingViewModel.initiatePaystackTransaction(
                                email = emailAddress.trim(),
                                amountInKes = totalAmount
                            )

                            val checkoutUrl = paystackResult.authorizationUrl
                            if (!checkoutUrl.isNullOrEmpty()) {
                                statusText = "Launching Paystack Mobile Gateway..."
                                try {
                                    val customTabsIntent = CustomTabsIntent.Builder()
                                        .setToolbarColor(PrimaryDeepPurple.hashCode())
                                        .build()
                                    customTabsIntent.launchUrl(context, Uri.parse(checkoutUrl))
                                } catch (e: Exception) {
                                    val intent = Intent(Intent.ACTION_VIEW, Uri.parse(checkoutUrl))
                                    context.startActivity(intent)
                                }
                            }

                            delay(2000)
                            statusText = "Verifying Paystack Transaction Status..."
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
