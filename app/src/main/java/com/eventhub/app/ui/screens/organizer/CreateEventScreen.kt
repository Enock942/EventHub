package com.eventhub.app.ui.screens.organizer

import android.net.Uri
import androidx.activity.compose.rememberLauncherForActivityResult
import androidx.activity.result.contract.ActivityResultContracts
import androidx.compose.foundation.background
import androidx.compose.foundation.border
import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.*
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.foundation.text.KeyboardOptions
import androidx.compose.foundation.verticalScroll
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.AddPhotoAlternate
import androidx.compose.material3.*
import androidx.compose.runtime.*
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.layout.ContentScale
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.input.KeyboardType
import androidx.compose.ui.unit.dp
import coil.compose.AsyncImage
import com.eventhub.app.domain.model.Event
import com.eventhub.app.domain.model.EventCategory
import com.eventhub.app.domain.model.EventStatus
import com.eventhub.app.domain.model.TicketType
import com.eventhub.app.ui.components.EventHubTopAppBar
import com.eventhub.app.ui.components.PrimaryButton
import com.eventhub.app.ui.theme.PrimaryDeepPurple
import com.eventhub.app.viewmodel.OrganizerViewModel
import kotlinx.coroutines.launch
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
    var posterUri by remember { mutableStateOf<Uri?>(null) }
    var isPublishing by remember { mutableStateOf(false) }
    var errorMessage by remember { mutableStateOf<String?>(null) }
    val scope = rememberCoroutineScope()

    val photoPickerLauncher = rememberLauncherForActivityResult(
        contract = ActivityResultContracts.GetContent()
    ) { uri: Uri? ->
        if (uri != null) {
            posterUri = uri
        }
    }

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
            Text("Event Poster", style = MaterialTheme.typography.titleLarge, fontWeight = FontWeight.Bold, modifier = Modifier.fillMaxWidth())

            Spacer(modifier = Modifier.height(8.dp))

            // Poster Image Upload Box
            Box(
                modifier = Modifier
                    .fillMaxWidth()
                    .height(180.dp)
                    .clip(RoundedCornerShape(12.dp))
                    .border(2.dp, PrimaryDeepPurple, RoundedCornerShape(12.dp))
                    .background(PrimaryDeepPurple.copy(alpha = 0.05f))
                    .clickable { photoPickerLauncher.launch("image/*") },
                contentAlignment = Alignment.Center
            ) {
                if (posterUri != null) {
                    AsyncImage(
                        model = posterUri,
                        contentDescription = "Poster Preview",
                        modifier = Modifier.fillMaxSize(),
                        contentScale = ContentScale.Crop
                    )
                } else {
                    Column(horizontalAlignment = Alignment.CenterHorizontally) {
                        Icon(
                            imageVector = Icons.Default.AddPhotoAlternate,
                            contentDescription = "Add Poster",
                            tint = PrimaryDeepPurple,
                            modifier = Modifier.size(48.dp)
                        )
                        Spacer(modifier = Modifier.height(8.dp))
                        Text("Tap to pick event poster image", color = PrimaryDeepPurple, fontWeight = FontWeight.Bold)
                    }
                }
            }

            Spacer(modifier = Modifier.height(20.dp))

            Text("Event Basic Info", style = MaterialTheme.typography.titleLarge, fontWeight = FontWeight.Bold, modifier = Modifier.fillMaxWidth())

            Spacer(modifier = Modifier.height(12.dp))

            OutlinedTextField(
                value = title,
                onValueChange = { title = it },
                label = { Text("Event Title") },
                modifier = Modifier.fillMaxWidth(),
                enabled = !isPublishing
            )

            Spacer(modifier = Modifier.height(12.dp))

            OutlinedTextField(
                value = description,
                onValueChange = { description = it },
                label = { Text("Description") },
                modifier = Modifier.fillMaxWidth(),
                minLines = 3,
                enabled = !isPublishing
            )

            Spacer(modifier = Modifier.height(12.dp))

            OutlinedTextField(
                value = venue,
                onValueChange = { venue = it },
                label = { Text("Venue (e.g. KICC, Nairobi)") },
                modifier = Modifier.fillMaxWidth(),
                enabled = !isPublishing
            )

            Spacer(modifier = Modifier.height(12.dp))

            OutlinedTextField(
                value = startDate,
                onValueChange = { startDate = it },
                label = { Text("Date & Time (e.g. Sat, 15 Oct 2025 • 09:00 AM)") },
                modifier = Modifier.fillMaxWidth(),
                enabled = !isPublishing
            )

            Spacer(modifier = Modifier.height(20.dp))

            Text("Ticket Tier Info", style = MaterialTheme.typography.titleLarge, fontWeight = FontWeight.Bold, modifier = Modifier.fillMaxWidth())
            Spacer(modifier = Modifier.height(12.dp))

            OutlinedTextField(
                value = ticketName,
                onValueChange = { ticketName = it },
                label = { Text("Ticket Name") },
                modifier = Modifier.fillMaxWidth(),
                enabled = !isPublishing
            )

            Spacer(modifier = Modifier.height(12.dp))

            OutlinedTextField(
                value = ticketPrice,
                onValueChange = { ticketPrice = it },
                label = { Text("Price in KES (0 for Free)") },
                keyboardOptions = KeyboardOptions(keyboardType = KeyboardType.Number),
                modifier = Modifier.fillMaxWidth(),
                enabled = !isPublishing
            )

            Spacer(modifier = Modifier.height(12.dp))

            OutlinedTextField(
                value = ticketQty,
                onValueChange = { ticketQty = it },
                label = { Text("Total Quantity Available") },
                keyboardOptions = KeyboardOptions(keyboardType = KeyboardType.Number),
                modifier = Modifier.fillMaxWidth(),
                enabled = !isPublishing
            )

            if (errorMessage != null) {
                Spacer(modifier = Modifier.height(12.dp))
                Text(errorMessage!!, color = MaterialTheme.colorScheme.error)
            }

            Spacer(modifier = Modifier.height(24.dp))

            if (isPublishing) {
                CircularProgressIndicator(color = PrimaryDeepPurple)
            } else {
                PrimaryButton(
                    text = "Publish Event",
                    onClick = {
                        if (title.isBlank() || venue.isBlank() || startDate.isBlank() || ticketPrice.isBlank()) {
                            errorMessage = "Please fill in all required fields"
                        } else {
                            isPublishing = true
                            scope.launch {
                                val newEvtId = "evt_" + UUID.randomUUID().toString().take(6)
                                val priceVal = ticketPrice.toDoubleOrNull() ?: 0.0
                                val qtyVal = ticketQty.toIntOrNull() ?: 100

                                var finalPosterUrl = "https://picsum.photos/seed/$newEvtId/600/400"
                                if (posterUri != null) {
                                    finalPosterUrl = organizerViewModel.uploadEventPoster(posterUri!!, newEvtId)
                                }

                                val newEvent = Event(
                                    eventId = newEvtId,
                                    title = title,
                                    description = description,
                                    category = category,
                                    posterUrl = finalPosterUrl,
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
                    }
                )
            }
        }
    }
}
