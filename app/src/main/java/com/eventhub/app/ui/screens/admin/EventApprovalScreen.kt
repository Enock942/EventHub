package com.eventhub.app.ui.screens.admin

import androidx.compose.foundation.layout.*
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.items
import androidx.compose.material3.*
import androidx.compose.runtime.*
import androidx.compose.ui.Modifier
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import com.eventhub.app.ui.components.EventCard
import com.eventhub.app.ui.components.EventHubTopAppBar
import com.eventhub.app.ui.theme.ErrorRed
import com.eventhub.app.ui.theme.SuccessGreen
import com.eventhub.app.viewmodel.AdminViewModel

@Composable
fun EventApprovalScreen(
    adminViewModel: AdminViewModel,
    onNavigateBack: () -> Unit
) {
    val events by adminViewModel.allEvents.collectAsState()

    Scaffold(
        topBar = {
            EventHubTopAppBar(
                title = "Event Submissions Review",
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
                verticalArrangement = Arrangement.spacedBy(16.dp)
            ) {
                items(events) { event ->
                    Column {
                        EventCard(event = event, onClick = {})
                        Spacer(modifier = Modifier.height(8.dp))
                        Row(
                            modifier = Modifier.fillMaxWidth(),
                            horizontalArrangement = Arrangement.spacedBy(12.dp)
                        ) {
                            Button(
                                onClick = { adminViewModel.approveEvent(event.eventId) },
                                modifier = Modifier.weight(1f),
                                colors = ButtonDefaults.buttonColors(containerColor = SuccessGreen)
                            ) {
                                Text("Approve Event")
                            }

                            OutlinedButton(
                                onClick = { adminViewModel.rejectEvent(event.eventId) },
                                modifier = Modifier.weight(1f),
                                colors = ButtonDefaults.outlinedButtonColors(contentColor = ErrorRed)
                            ) {
                                Text("Reject / Suspend")
                            }
                        }
                    }
                }
            }
        }
    }
}
