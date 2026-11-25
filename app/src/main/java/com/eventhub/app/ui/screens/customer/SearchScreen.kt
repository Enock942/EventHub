package com.eventhub.app.ui.screens.customer

import androidx.compose.foundation.layout.*
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.items
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.Clear
import androidx.compose.material.icons.filled.Search
import androidx.compose.material3.*
import androidx.compose.runtime.*
import androidx.compose.ui.Modifier
import androidx.compose.ui.unit.dp
import com.eventhub.app.ui.components.EventCard
import com.eventhub.app.ui.components.EventHubTopAppBar
import com.eventhub.app.viewmodel.EventViewModel

@Composable
fun SearchScreen(
    eventViewModel: EventViewModel,
    onNavigateToEventDetail: (String) -> Unit,
    onNavigateBack: () -> Unit
) {
    val searchQuery by eventViewModel.searchQuery.collectAsState()
    val searchResults = eventViewModel.getFilteredEvents()

    Scaffold(
        topBar = {
            EventHubTopAppBar(
                title = "Search",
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
            OutlinedTextField(
                value = searchQuery,
                onValueChange = { eventViewModel.setSearchQuery(it) },
                placeholder = { Text("Search by name, location, or venue...") },
                leadingIcon = { Icon(Icons.Default.Search, contentDescription = null) },
                trailingIcon = {
                    if (searchQuery.isNotEmpty()) {
                        IconButton(onClick = { eventViewModel.setSearchQuery("") }) {
                            Icon(Icons.Default.Clear, contentDescription = "Clear search")
                        }
                    }
                },
                modifier = Modifier
                    .fillMaxWidth()
                    .padding(16.dp),
                singleLine = true
            )

            LazyColumn(
                contentPadding = PaddingValues(horizontal = 16.dp, vertical = 8.dp),
                verticalArrangement = Arrangement.spacedBy(16.dp)
            ) {
                items(searchResults) { event ->
                    EventCard(
                        event = event,
                        onClick = { onNavigateToEventDetail(event.eventId) }
                    )
                }
            }
        }
    }
}
