package com.eventhub.app.ui.screens.organizer

import androidx.compose.foundation.background
import androidx.compose.foundation.layout.*
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.CheckCircle
import androidx.compose.material.icons.filled.Error
import androidx.compose.material.icons.filled.QrCodeScanner
import androidx.compose.material3.*
import androidx.compose.runtime.*
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import com.eventhub.app.domain.model.DigitalTicket
import com.eventhub.app.ui.components.EventHubTopAppBar
import com.eventhub.app.ui.components.PrimaryButton
import com.eventhub.app.ui.theme.ErrorRed
import com.eventhub.app.ui.theme.PrimaryDeepPurple
import com.eventhub.app.ui.theme.SuccessGreen
import com.eventhub.app.viewmodel.OrganizerViewModel

@Composable
fun QrVerificationScreen(
    organizerViewModel: OrganizerViewModel,
    onNavigateBack: () -> Unit
) {
    var qrInput by remember { mutableStateOf("") }
    var verifiedTicket by remember { mutableStateOf<DigitalTicket?>(null) }
    var isAttempted by remember { mutableStateOf(false) }

    Scaffold(
        topBar = {
            EventHubTopAppBar(
                title = "QR Ticket Verification",
                canNavigateBack = true,
                onNavigateBack = onNavigateBack
            )
        }
    ) { padding ->
        Column(
            modifier = Modifier
                .fillMaxSize()
                .padding(padding)
                .padding(20.dp),
            horizontalAlignment = Alignment.CenterHorizontally
        ) {
            Box(
                modifier = Modifier
                    .size(90.dp)
                    .background(PrimaryDeepPurple.copy(alpha = 0.1f), RoundedCornerShape(45.dp)),
                contentAlignment = Alignment.Center
            ) {
                Icon(
                    imageVector = Icons.Default.QrCodeScanner,
                    contentDescription = null,
                    tint = PrimaryDeepPurple,
                    modifier = Modifier.size(48.dp)
                )
            }

            Spacer(modifier = Modifier.height(16.dp))

            Text("Scan or Enter Ticket QR Token", style = MaterialTheme.typography.titleLarge, fontWeight = FontWeight.Bold)
            Text("Validate gate entry and prevent duplicate ticket check-ins", style = MaterialTheme.typography.bodyMedium, color = MaterialTheme.colorScheme.onSurfaceVariant)

            Spacer(modifier = Modifier.height(20.dp))

            OutlinedTextField(
                value = qrInput,
                onValueChange = { qrInput = it },
                label = { Text("QR Token (e.g. EVENTHUB-EVT001...)") },
                modifier = Modifier.fillMaxWidth(),
                singleLine = true
            )

            Spacer(modifier = Modifier.height(16.dp))

            PrimaryButton(
                text = "Verify Ticket Gate Entry",
                onClick = {
                    if (qrInput.isNotBlank()) {
                        isAttempted = true
                        verifiedTicket = organizerViewModel.verifyTicketQr(qrInput)
                    }
                }
            )

            Spacer(modifier = Modifier.height(24.dp))

            if (isAttempted) {
                if (verifiedTicket != null) {
                    Card(
                        modifier = Modifier.fillMaxWidth(),
                        colors = CardDefaults.cardColors(containerColor = SuccessGreen.copy(alpha = 0.15f))
                    ) {
                        Column(
                            modifier = Modifier.padding(20.dp),
                            horizontalAlignment = Alignment.CenterHorizontally
                        ) {
                            Icon(Icons.Default.CheckCircle, contentDescription = null, tint = SuccessGreen, modifier = Modifier.size(48.dp))
                            Spacer(modifier = Modifier.height(8.dp))
                            Text("VALID TICKET - ENTRY GRANTED ✅", fontWeight = FontWeight.Bold, color = SuccessGreen)
                            Spacer(modifier = Modifier.height(8.dp))
                            Text("Attendee: ${verifiedTicket!!.customerName}")
                            Text("Event: ${verifiedTicket!!.eventTitle}")
                            Text("Category: ${verifiedTicket!!.ticketTypeName}")
                        }
                    }
                } else {
                    Card(
                        modifier = Modifier.fillMaxWidth(),
                        colors = CardDefaults.cardColors(containerColor = ErrorRed.copy(alpha = 0.15f))
                    ) {
                        Column(
                            modifier = Modifier.padding(20.dp),
                            horizontalAlignment = Alignment.CenterHorizontally
                        ) {
                            Icon(Icons.Default.Error, contentDescription = null, tint = ErrorRed, modifier = Modifier.size(48.dp))
                            Spacer(modifier = Modifier.height(8.dp))
                            Text("INVALID OR ALREADY USED TICKET ❌", fontWeight = FontWeight.Bold, color = ErrorRed)
                            Text("Token not found or ticket already checked in.", style = MaterialTheme.typography.bodyMedium)
                        }
                    }
                }
            }
        }
    }
}
