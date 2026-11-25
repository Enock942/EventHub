package com.eventhub.app.ui.screens.customer

import androidx.compose.foundation.layout.*
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.LazyRow
import androidx.compose.foundation.lazy.items
import androidx.compose.material3.*
import androidx.compose.runtime.*
import androidx.compose.ui.Modifier
import androidx.compose.ui.unit.dp
import com.eventhub.app.domain.model.EventCategory
import com.eventhub.app.ui.components.CategoryChip
import com.eventhub.app.ui.components.EventCard
import com.eventhub.app.ui.components.EventHubTopAppBar
import com.eventhub.app.viewmodel.EventViewModel

@Composable
fun ExploreScreen(
    eventViewModel: EventViewModel,
    onNavigateToEventDetail: (String) -> Unit
) {
    val selectedCategory by eventViewModel.selectedCategory.collectAsState()
    val filteredEvents = eventViewModel.getFilteredEvents()

    Scaffold(
        topBar = {
            EventHubTopAppBar(title = "Explore Events")
        }
    ) { padding ->
        Column(
            modifier = Modifier
                .fillMaxSize()
                .padding(padding)
        ) {
            // Category Selector Filter Row
            LazyRow(
                modifier = Modifier
                    .fillMaxWidth()
                    .padding(vertical = 12.dp),
                contentPadding = PaddingValues(horizontal = 16.dp),
                horizontalArrangement = Arrangement.spacedBy(8.dp)
            ) {
                items(EventCategory.values()) { category ->
                    CategoryChip(
                        category = category,
                        isSelected = selectedCategory == category,
                        onClick = { eventViewModel.selectCategory(category) }
                    )
                }
            }

            // Events List
            if (filteredEvents.isEmpty()) {
                Box(
                    modifier = Modifier
                        .fillMaxSize()
                        .padding(32.dp),
                    contentAlignment = androidx.compose.ui.Alignment.Center
                ) {
                    Text(
                        text = "No events found in this category.",
                        style = MaterialTheme.typography.bodyLarge,
                        color = MaterialTheme.colorScheme.onSurfaceVariant
                    )
                }
            } else {
                LazyColumn(
                    contentPadding = PaddingValues(horizontal = 16.dp, vertical = 8.dp),
                    verticalArrangement = Arrangement.spacedBy(16.dp)
                ) {
                    items(filteredEvents) { event ->
                        EventCard(
                            event = event,
                            onClick = { onNavigateToEventDetail(event.eventId) }
                        )
                    }
                }
            }
        }
    }
}
