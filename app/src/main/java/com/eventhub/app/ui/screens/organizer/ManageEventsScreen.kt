package com.eventhub.app.ui.screens.organizer

import androidx.compose.foundation.layout.*
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.items
import androidx.compose.material3.*
import androidx.compose.runtime.*
import androidx.compose.ui.Modifier
import androidx.compose.ui.unit.dp
import com.eventhub.app.ui.components.EventCard
import com.eventhub.app.ui.components.EventHubTopAppBar
import com.eventhub.app.viewmodel.OrganizerViewModel

@Composable
fun ManageEventsScreen(
    organizerViewModel: OrganizerViewModel,
    onNavigateBack: () -> Unit
) {
    val events by organizerViewModel.events.collectAsState()

    Scaffold(
        topBar = {
            EventHubTopAppBar(
                title = "Manage Events",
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
                    EventCard(
                        event = event,
                        onClick = {}
                    )
                }
            }
        }
    }
}
