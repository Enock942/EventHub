package com.eventhub.app.ui.screens.admin

import androidx.compose.foundation.layout.*
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.items
import androidx.compose.material3.*
import androidx.compose.runtime.*
import androidx.compose.ui.Modifier
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import com.eventhub.app.ui.components.EventHubTopAppBar
import com.eventhub.app.ui.theme.PrimaryDeepPurple
import com.eventhub.app.ui.theme.SuccessGreen
import com.eventhub.app.utils.Formatters
import com.eventhub.app.viewmodel.AdminViewModel

@Composable
fun PaymentMonitoringScreen(
    adminViewModel: AdminViewModel,
    onNavigateBack: () -> Unit
) {
    val bookings by adminViewModel.allBookings.collectAsState()

    Scaffold(
        topBar = {
            EventHubTopAppBar(
                title = "Payment Transactions Log",
                canNavigateBack = true,
                onNavigateBack = onNavigateBack
            )
        }
    ) { padding ->
        Column(
            modifier = Modifier
                .fillMaxSize()
                .padding(padding)
        ) {
            LazyColumn(
                contentPadding = PaddingValues(16.dp),
                verticalArrangement = Arrangement.spacedBy(12.dp)
            ) {
                items(bookings) { booking ->
                    Card(
                        modifier = Modifier.fillMaxWidth(),
                        colors = CardDefaults.cardColors(containerColor = MaterialTheme.colorScheme.surface)
                    ) {
                        Column(modifier = Modifier.padding(16.dp)) {
                            Row(
                                modifier = Modifier.fillMaxWidth(),
                                horizontalArrangement = Arrangement.SpaceBetween
                            ) {
                                Text(booking.eventTitle, fontWeight = FontWeight.Bold)
                                Text(Formatters.formatCurrency(booking.totalAmount), fontWeight = FontWeight.Bold, color = PrimaryDeepPurple)
                            }
                            Spacer(modifier = Modifier.height(4.dp))
                            Text("Method: M-Pesa Express", style = MaterialTheme.typography.bodySmall)
                            Text("Phone: ${booking.mpesaPhoneNumber}", style = MaterialTheme.typography.bodySmall)
                            Spacer(modifier = Modifier.height(8.dp))
                            Text("Status: ${booking.paymentStatus.name}", color = SuccessGreen, fontWeight = FontWeight.Bold)
                        }
                    }
                }
            }
        }
    }
}
