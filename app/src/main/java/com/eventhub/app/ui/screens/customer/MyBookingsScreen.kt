package com.eventhub.app.ui.screens.customer

import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.*
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.items
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.ConfirmationNumber
import androidx.compose.material.icons.filled.QrCode
import androidx.compose.material3.*
import androidx.compose.runtime.*
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import com.eventhub.app.ui.components.EventHubTopAppBar
import com.eventhub.app.ui.theme.PrimaryDeepPurple
import com.eventhub.app.utils.Formatters
import com.eventhub.app.viewmodel.BookingViewModel

@Composable
fun MyBookingsScreen(
    bookingViewModel: BookingViewModel,
    onNavigateToDigitalTicket: (String) -> Unit
) {
    val digitalTickets by bookingViewModel.digitalTickets.collectAsState()

    Scaffold(
        topBar = {
            EventHubTopAppBar(title = "My Tickets 🎟️")
        }
    ) { padding ->
        Column(
            modifier = Modifier
                .fillMaxSize()
                .padding(padding)
        ) {
            if (digitalTickets.isEmpty()) {
                Box(
                    modifier = Modifier
                        .fillMaxSize()
                        .padding(32.dp),
                    contentAlignment = Alignment.Center
                ) {
                    Column(horizontalAlignment = Alignment.CenterHorizontally) {
                        Icon(
                            imageVector = Icons.Default.ConfirmationNumber,
                            contentDescription = null,
                            modifier = Modifier.size(64.dp),
                            tint = MaterialTheme.colorScheme.onSurfaceVariant.copy(alpha = 0.5f)
                        )
                        Spacer(modifier = Modifier.height(16.dp))
                        Text(
                            text = "You don't have any booked tickets yet.",
                            style = MaterialTheme.typography.bodyLarge,
                            color = MaterialTheme.colorScheme.onSurfaceVariant
                        )
                    }
                }
            } else {
                LazyColumn(
                    contentPadding = PaddingValues(16.dp),
                    verticalArrangement = Arrangement.spacedBy(16.dp)
                ) {
                    items(digitalTickets) { ticket ->
                        Card(
                            modifier = Modifier
                                .fillMaxWidth()
                                .clickable { onNavigateToDigitalTicket(ticket.ticketId) },
                            shape = RoundedCornerShape(16.dp),
                            colors = CardDefaults.cardColors(containerColor = MaterialTheme.colorScheme.surface),
                            elevation = CardDefaults.cardElevation(defaultElevation = 3.dp)
                        ) {
                            Column(modifier = Modifier.padding(16.dp)) {
                                Row(
                                    modifier = Modifier.fillMaxWidth(),
                                    horizontalArrangement = Arrangement.SpaceBetween,
                                    verticalAlignment = Alignment.CenterVertically
                                ) {
                                    Text(
                                        text = ticket.eventTitle,
                                        style = MaterialTheme.typography.titleMedium,
                                        fontWeight = FontWeight.Bold
                                    )
                                    Badge(containerColor = PrimaryDeepPurple) {
                                        Text(ticket.ticketStatus.name, color = Color.White, modifier = Modifier.padding(4.dp))
                                    }
                                }

                                Spacer(modifier = Modifier.height(8.dp))

                                Text(text = "Venue: ${ticket.eventVenue}", style = MaterialTheme.typography.bodyMedium)
                                Text(text = "Date: ${ticket.eventDate}", style = MaterialTheme.typography.bodySmall, color = MaterialTheme.colorScheme.onSurfaceVariant)
                                Text(text = "Category: ${ticket.ticketTypeName}", style = MaterialTheme.typography.bodySmall)

                                Divider(modifier = Modifier.padding(vertical = 12.dp))

                                Row(
                                    modifier = Modifier.fillMaxWidth(),
                                    horizontalArrangement = Arrangement.SpaceBetween,
                                    verticalAlignment = Alignment.CenterVertically
                                ) {
                                    Text("Ref: ${ticket.qrToken.takeLast(10)}", style = MaterialTheme.typography.labelSmall)
                                    TextButton(onClick = { onNavigateToDigitalTicket(ticket.ticketId) }) {
                                        Icon(Icons.Default.QrCode, contentDescription = null)
                                        Spacer(modifier = Modifier.width(4.dp))
                                        Text("View QR Code", fontWeight = FontWeight.Bold)
                                    }
                                }
                            }
                        }
                    }
                }
            }
        }
    }
}
