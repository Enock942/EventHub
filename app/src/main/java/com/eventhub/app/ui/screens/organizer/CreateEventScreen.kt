package com.eventhub.app.ui.screens.organizer

import androidx.compose.foundation.layout.*
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.text.KeyboardOptions
import androidx.compose.foundation.verticalScroll
import androidx.compose.material3.*
import androidx.compose.runtime.*
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.input.KeyboardType
import androidx.compose.ui.unit.dp
import com.eventhub.app.domain.model.Event
import com.eventhub.app.domain.model.EventCategory
import com.eventhub.app.domain.model.EventStatus
import com.eventhub.app.domain.model.TicketType
import com.eventhub.app.ui.components.EventHubTopAppBar
import com.eventhub.app.ui.components.PrimaryButton
import com.eventhub.app.viewmodel.OrganizerViewModel
import java.util.UUID

@Composable
fun CreateEventScreen(
    organizerViewModel: OrganizerViewModel,
    onNavigateBack: () -> Unit
) {
    var title by remember { mutableStateOf("") }
    var description by remember { mutableStateOf("") }
    var category by remember { mutableStateOf(EventCategory.TECH) }
    var venue by remember { mutableStateOf("") }
    var location by remember { mutableStateOf("Nairobi, Kenya") }
    var startDate by remember { mutableStateOf("") }
    var ticketName by remember { mutableStateOf("Regular Pass") }
    var ticketPrice by remember { mutableStateOf("") }
    var ticketQty by remember { mutableStateOf("100") }
    var errorMessage by remember { mutableStateOf<String?>(null) }

    Scaffold(
        topBar = {
            EventHubTopAppBar(
                title = "Create New Event",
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
            horizontalAlignment = Alignment.CenterHorizontally
        ) {
            Text("Event Basic Info", style = MaterialTheme.typography.titleLarge, fontWeight = FontWeight.Bold, modifier = Modifier.fillMaxWidth())

            Spacer(modifier = Modifier.height(12.dp))

            OutlinedTextField(
                value = title,
                onValueChange = { title = it },
                label = { Text("Event Title") },
                modifier = Modifier.fillMaxWidth()
            )

            Spacer(modifier = Modifier.height(12.dp))

            OutlinedTextField(
                value = description,
                onValueChange = { description = it },
                label = { Text("Description") },
                modifier = Modifier.fillMaxWidth(),
                minLines = 3
            )

            Spacer(modifier = Modifier.height(12.dp))

            OutlinedTextField(
                value = venue,
                onValueChange = { venue = it },
                label = { Text("Venue (e.g. KICC, Nairobi)") },
                modifier = Modifier.fillMaxWidth()
            )

            Spacer(modifier = Modifier.height(12.dp))

            OutlinedTextField(
                value = startDate,
                onValueChange = { startDate = it },
                label = { Text("Date & Time (e.g. Sat, 15 Oct 2025 • 09:00 AM)") },
                modifier = Modifier.fillMaxWidth()
            )

            Spacer(modifier = Modifier.height(20.dp))

            Text("Ticket Tier Info", style = MaterialTheme.typography.titleLarge, fontWeight = FontWeight.Bold, modifier = Modifier.fillMaxWidth())
            Spacer(modifier = Modifier.height(12.dp))

            OutlinedTextField(
                value = ticketName,
                onValueChange = { ticketName = it },
                label = { Text("Ticket Name") },
                modifier = Modifier.fillMaxWidth()
            )

            Spacer(modifier = Modifier.height(12.dp))

            OutlinedTextField(
                value = ticketPrice,
                onValueChange = { ticketPrice = it },
                label = { Text("Price in KES (0 for Free)") },
                keyboardOptions = KeyboardOptions(keyboardType = KeyboardType.Number),
                modifier = Modifier.fillMaxWidth()
            )

            Spacer(modifier = Modifier.height(12.dp))

            OutlinedTextField(
                value = ticketQty,
                onValueChange = { ticketQty = it },
                label = { Text("Total Quantity Available") },
                keyboardOptions = KeyboardOptions(keyboardType = KeyboardType.Number),
                modifier = Modifier.fillMaxWidth()
            )

            if (errorMessage != null) {
                Spacer(modifier = Modifier.height(12.dp))
                Text(errorMessage!!, color = MaterialTheme.colorScheme.error)
            }

            Spacer(modifier = Modifier.height(24.dp))

            PrimaryButton(
                text = "Publish Event",
                onClick = {
                    if (title.isBlank() || venue.isBlank() || startDate.isBlank() || ticketPrice.isBlank()) {
                        errorMessage = "Please fill in all required fields"
                    } else {
                        val newEvtId = "evt_" + UUID.randomUUID().toString().take(6)
                        val priceVal = ticketPrice.toDoubleOrNull() ?: 0.0
                        val qtyVal = ticketQty.toIntOrNull() ?: 100

                        val newEvent = Event(
                            eventId = newEvtId,
                            title = title,
                            description = description,
                            category = category,
                            posterUrl = "https://picsum.photos/seed/$newEvtId/600/400",
                            venue = venue,
                            location = location,
                            startDate = startDate,
                            minPrice = priceVal,
                            status = EventStatus.PUBLISHED
                        )

                        val newTicket = TicketType(
                            ticketTypeId = "tkt_" + UUID.randomUUID().toString().take(6),
                            eventId = newEvtId,
                            name = ticketName,
                            description = "Standard tier ticket",
                            price = priceVal,
                            totalQuantity = qtyVal,
                            availableQuantity = qtyVal
                        )

                        organizerViewModel.createEvent(newEvent, listOf(newTicket))
                        onNavigateBack()
                    }
                }
            )
        }
    }
}
