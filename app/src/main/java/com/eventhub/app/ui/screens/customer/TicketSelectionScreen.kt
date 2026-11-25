package com.eventhub.app.ui.screens.customer

import androidx.compose.foundation.background
import androidx.compose.foundation.border
import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.*
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.items
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.Add
import androidx.compose.material.icons.filled.Remove
import androidx.compose.material3.*
import androidx.compose.runtime.*
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import com.eventhub.app.domain.model.TicketType
import com.eventhub.app.ui.components.EventHubTopAppBar
import com.eventhub.app.ui.components.PrimaryButton
import com.eventhub.app.ui.theme.PrimaryDeepPurple
import com.eventhub.app.utils.Formatters
import com.eventhub.app.viewmodel.EventViewModel

@Composable
fun TicketSelectionScreen(
    eventId: String,
    eventViewModel: EventViewModel,
    onNavigateToBookingSummary: (eventId: String, ticketTypeId: String, quantity: Int) -> Unit,
    onNavigateBack: () -> Unit
) {
    val event = remember(eventId) { eventViewModel.getEventById(eventId) }
    val ticketTypes = remember(eventId) { eventViewModel.getTicketTypesForEvent(eventId) }

    var selectedTicketType by remember { mutableStateOf<TicketType?>(ticketTypes.firstOrNull()) }
    var quantity by remember { mutableIntStateOf(1) }

    if (event == null) return

    Scaffold(
        topBar = {
            EventHubTopAppBar(
                title = "Select Tickets",
                canNavigateBack = true,
                onNavigateBack = onNavigateBack
            )
        },
        bottomBar = {
            if (selectedTicketType != null) {
                val totalPrice = selectedTicketType!!.price * quantity
                Surface(
                    tonalElevation = 8.dp,
                    shadowElevation = 8.dp,
                    modifier = Modifier.fillMaxWidth()
                ) {
                    Column(modifier = Modifier.padding(16.dp)) {
                        Row(
                            modifier = Modifier.fillMaxWidth(),
                            horizontalArrangement = Arrangement.SpaceBetween,
                            verticalAlignment = Alignment.CenterVertically
                        ) {
                            Text("Total Amount:", style = MaterialTheme.typography.titleMedium)
                            Text(
                                text = Formatters.formatCurrency(totalPrice),
                                style = MaterialTheme.typography.headlineSmall,
                                fontWeight = FontWeight.Bold,
                                color = PrimaryDeepPurple
                            )
                        }

                        Spacer(modifier = Modifier.height(12.dp))

                        PrimaryButton(
                            text = "Proceed to Summary",
                            onClick = {
                                onNavigateToBookingSummary(eventId, selectedTicketType!!.ticketTypeId, quantity)
                            }
                        )
                    }
                }
            }
        }
    ) { padding ->
        Column(
            modifier = Modifier
                .fillMaxSize()
                .padding(padding)
                .padding(16.dp)
        ) {
            Text(
                text = event.title,
                style = MaterialTheme.typography.titleLarge,
                fontWeight = FontWeight.Bold
            )
            Text(
                text = "Choose your preferred ticket category",
                style = MaterialTheme.typography.bodyMedium,
                color = MaterialTheme.colorScheme.onSurfaceVariant
            )

            Spacer(modifier = Modifier.height(16.dp))

            LazyColumn(
                verticalArrangement = Arrangement.spacedBy(12.dp),
                modifier = Modifier.weight(1f)
            ) {
                items(ticketTypes) { ticket ->
                    val isSelected = selectedTicketType?.ticketTypeId == ticket.ticketTypeId
                    Card(
                        modifier = Modifier
                            .fillMaxWidth()
                            .clickable { selectedTicketType = ticket }
                            .then(
                                if (isSelected) Modifier.border(2.dp, PrimaryDeepPurple, RoundedCornerShape(12.dp))
                                else Modifier
                            ),
                        shape = RoundedCornerShape(12.dp),
                        colors = CardDefaults.cardColors(
                            containerColor = if (isSelected) PrimaryDeepPurple.copy(alpha = 0.05f)
                            else MaterialTheme.colorScheme.surface
                        )
                    ) {
                        Column(modifier = Modifier.padding(16.dp)) {
                            Row(
                                modifier = Modifier.fillMaxWidth(),
                                horizontalArrangement = Arrangement.SpaceBetween,
                                verticalAlignment = Alignment.CenterVertically
                            ) {
                                Text(
                                    text = ticket.name,
                                    style = MaterialTheme.typography.titleMedium,
                                    fontWeight = FontWeight.Bold
                                )
                                Text(
                                    text = if (ticket.price == 0.0) "FREE" else Formatters.formatCurrency(ticket.price),
                                    style = MaterialTheme.typography.titleMedium,
                                    fontWeight = FontWeight.Bold,
                                    color = PrimaryDeepPurple
                                )
                            }

                            Spacer(modifier = Modifier.height(4.dp))
                            Text(
                                text = ticket.description,
                                style = MaterialTheme.typography.bodyMedium,
                                color = MaterialTheme.colorScheme.onSurfaceVariant
                            )

                            Spacer(modifier = Modifier.height(8.dp))
                            Text(
                                text = "${ticket.availableQuantity} tickets remaining",
                                style = MaterialTheme.typography.labelSmall,
                                color = MaterialTheme.colorScheme.onSurfaceVariant
                            )
                        }
                    }
                }
            }

            Spacer(modifier = Modifier.height(16.dp))

            // Quantity Counter Box
            Row(
                modifier = Modifier
                    .fillMaxWidth()
                    .background(MaterialTheme.colorScheme.surfaceVariant, RoundedCornerShape(12.dp))
                    .padding(16.dp),
                horizontalArrangement = Arrangement.SpaceBetween,
                verticalAlignment = Alignment.CenterVertically
            ) {
                Text("Number of Tickets:", fontWeight = FontWeight.Bold)

                Row(verticalAlignment = Alignment.CenterVertically) {
                    IconButton(
                        onClick = { if (quantity > 1) quantity-- },
                        enabled = quantity > 1
                    ) {
                        Icon(Icons.Default.Remove, contentDescription = "Decrease")
                    }

                    Text(
                        text = "$quantity",
                        style = MaterialTheme.typography.titleLarge,
                        fontWeight = FontWeight.Bold,
                        modifier = Modifier.padding(horizontal = 16.dp)
                    )

                    IconButton(
                        onClick = { if (quantity < 10) quantity++ },
                        enabled = quantity < 10
                    ) {
                        Icon(Icons.Default.Add, contentDescription = "Increase")
                    }
                }
            }
        }
    }
}
