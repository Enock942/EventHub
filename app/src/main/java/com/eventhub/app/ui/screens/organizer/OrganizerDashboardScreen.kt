package com.eventhub.app.ui.screens.organizer

import androidx.compose.foundation.background
import androidx.compose.foundation.layout.*
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.foundation.verticalScroll
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.Add
import androidx.compose.material.icons.filled.ConfirmationNumber
import androidx.compose.material.icons.filled.Event
import androidx.compose.material.icons.filled.MonetizationOn
import androidx.compose.material.icons.filled.QrCodeScanner
import androidx.compose.material3.*
import androidx.compose.runtime.*
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import com.eventhub.app.ui.components.EventHubTopAppBar
import com.eventhub.app.ui.components.PrimaryButton
import com.eventhub.app.ui.theme.PrimaryDeepPurple
import com.eventhub.app.ui.theme.SecondaryVibrantOrange
import com.eventhub.app.utils.Formatters
import com.eventhub.app.viewmodel.OrganizerViewModel

@Composable
fun OrganizerDashboardScreen(
    organizerViewModel: OrganizerViewModel,
    onCreateEvent: () -> Unit,
    onManageEvents: () -> Unit,
    onQrScan: () -> Unit
) {
    val events by organizerViewModel.events.collectAsState()
    val bookings by organizerViewModel.bookings.collectAsState()

    val totalRevenue = remember(bookings) { bookings.sumOf { it.totalAmount } }
    val totalTicketsSold = remember(bookings) { bookings.sumOf { it.quantity } }

    Scaffold(
        topBar = { EventHubTopAppBar(title = "Organizer Portal 👔") }
    ) { padding ->
        Column(
            modifier = Modifier
                .fillMaxSize()
                .padding(padding)
                .padding(20.dp)
                .verticalScroll(rememberScrollState())
        ) {
            Text(
                text = "Dashboard Overview",
                style = MaterialTheme.typography.headlineSmall,
                fontWeight = FontWeight.Bold
            )

            Spacer(modifier = Modifier.height(16.dp))

            // Metrics Grid Row 1
            Row(
                modifier = Modifier.fillMaxWidth(),
                horizontalArrangement = Arrangement.spacedBy(12.dp)
            ) {
                Card(
                    modifier = Modifier.weight(1f),
                    colors = CardDefaults.cardColors(containerColor = PrimaryDeepPurple.copy(alpha = 0.1f))
                ) {
                    Column(modifier = Modifier.padding(16.dp)) {
                        Icon(Icons.Default.MonetizationOn, contentDescription = null, tint = PrimaryDeepPurple)
                        Spacer(modifier = Modifier.height(8.dp))
                        Text("Total Revenue", style = MaterialTheme.typography.labelSmall)
                        Text(Formatters.formatCurrency(totalRevenue), fontWeight = FontWeight.Bold, style = MaterialTheme.typography.titleMedium)
                    }
                }

                Card(
                    modifier = Modifier.weight(1f),
                    colors = CardDefaults.cardColors(containerColor = SecondaryVibrantOrange.copy(alpha = 0.1f))
                ) {
                    Column(modifier = Modifier.padding(16.dp)) {
                        Icon(Icons.Default.ConfirmationNumber, contentDescription = null, tint = SecondaryVibrantOrange)
                        Spacer(modifier = Modifier.height(8.dp))
                        Text("Tickets Sold", style = MaterialTheme.typography.labelSmall)
                        Text("$totalTicketsSold Pass(es)", fontWeight = FontWeight.Bold, style = MaterialTheme.typography.titleMedium)
                    }
                }
            }

            Spacer(modifier = Modifier.height(24.dp))

            Text("Quick Actions", style = MaterialTheme.typography.titleLarge, fontWeight = FontWeight.Bold)
            Spacer(modifier = Modifier.height(12.dp))

            PrimaryButton(
                text = "+ Create New Event",
                onClick = onCreateEvent
            )

            Spacer(modifier = Modifier.height(12.dp))

            Button(
                onClick = onQrScan,
                modifier = Modifier
                    .fillMaxWidth()
                    .height(50.dp),
                shape = RoundedCornerShape(12.dp),
                colors = ButtonDefaults.buttonColors(containerColor = SecondaryVibrantOrange)
            ) {
                Icon(Icons.Default.QrCodeScanner, contentDescription = null, tint = Color.White)
                Spacer(modifier = Modifier.width(8.dp))
                Text("Scan & Validate Attendee QR", fontWeight = FontWeight.Bold, color = Color.White)
            }

            Spacer(modifier = Modifier.height(12.dp))

            OutlinedButton(
                onClick = onManageEvents,
                modifier = Modifier
                    .fillMaxWidth()
                    .height(50.dp),
                shape = RoundedCornerShape(12.dp)
            ) {
                Icon(Icons.Default.Event, contentDescription = null)
                Spacer(modifier = Modifier.width(8.dp))
                Text("Manage Published Events (${events.size})", fontWeight = FontWeight.Bold)
            }
        }
    }
}
