package com.eventhub.app.ui.screens.customer

import androidx.compose.foundation.background
import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.*
import androidx.compose.foundation.lazy.LazyRow
import androidx.compose.foundation.lazy.items
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.foundation.verticalScroll
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.Notifications
import androidx.compose.material.icons.filled.Search
import androidx.compose.material3.*
import androidx.compose.runtime.*
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import com.eventhub.app.domain.model.EventCategory
import com.eventhub.app.ui.components.CategoryChip
import com.eventhub.app.ui.components.EventCard
import com.eventhub.app.ui.components.EventHubTopAppBar
import com.eventhub.app.ui.components.SectionHeader
import com.eventhub.app.ui.theme.PrimaryDeepPurple
import com.eventhub.app.viewmodel.AuthViewModel
import com.eventhub.app.viewmodel.EventViewModel

@Composable
fun HomeScreen(
    eventViewModel: EventViewModel,
    authViewModel: AuthViewModel,
    onNavigateToEventDetail: (String) -> Unit,
    onNavigateToSearch: () -> Unit,
    onNavigateToExplore: () -> Unit,
    onNavigateToNotifications: () -> Unit
) {
    val currentUser by authViewModel.currentUser.collectAsState()
    val events by eventViewModel.allEvents.collectAsState()
    val featuredEvents = events.filter { it.isFeatured }
    var selectedCategory by remember { mutableStateOf(EventCategory.ALL) }

    Scaffold(
        topBar = {
            EventHubTopAppBar(
                title = "EventHub 🇰🇪",
                actions = {
                    IconButton(onClick = onNavigateToNotifications) {
                        Icon(
                            imageVector = Icons.Default.Notifications,
                            contentDescription = "Notifications",
                            tint = Color.White
                        )
                    }
                }
            )
        }
    ) { padding ->
        Column(
            modifier = Modifier
                .fillMaxSize()
                .padding(padding)
                .verticalScroll(rememberScrollState())
                .padding(bottom = 16.dp)
        ) {
            // Header Greeting Banner
            Box(
                modifier = Modifier
                    .fillMaxWidth()
                    .background(PrimaryDeepPurple)
                    .padding(horizontal = 20.dp, vertical = 16.dp)
            ) {
                Column {
                    Text(
                        text = "Jambo, ${currentUser?.fullName ?: "Guest"} 👋",
                        style = MaterialTheme.typography.titleLarge,
                        color = Color.White,
                        fontWeight = FontWeight.Bold
                    )
                    Spacer(modifier = Modifier.height(4.dp))
                    Text(
                        text = "Discover exciting events happening around you",
                        style = MaterialTheme.typography.bodyMedium,
                        color = Color.White.copy(alpha = 0.85f)
                    )

                    Spacer(modifier = Modifier.height(16.dp))

                    // Search Bar Box Trigger
                    Card(
                        modifier = Modifier
                            .fillMaxWidth()
                            .clickable { onNavigateToSearch() },
                        shape = RoundedCornerShape(12.dp),
                        colors = CardDefaults.cardColors(containerColor = Color.White)
                    ) {
                        Row(
                            modifier = Modifier
                                .fillMaxWidth()
                                .padding(horizontal = 16.dp, vertical = 12.dp),
                            verticalAlignment = Alignment.CenterVertically
                        ) {
                            Icon(
                                imageVector = Icons.Default.Search,
                                contentDescription = "Search",
                                tint = PrimaryDeepPurple
                            )
                            Spacer(modifier = Modifier.width(12.dp))
                            Text(
                                text = "Search events, artists, venues...",
                                color = Color.Gray,
                                style = MaterialTheme.typography.bodyMedium
                            )
                        }
                    }
                }
            }

            Spacer(modifier = Modifier.height(16.dp))

            // Categories Section
            Column(modifier = Modifier.padding(horizontal = 16.dp)) {
                SectionHeader(title = "Categories", actionText = "See All", onActionClick = onNavigateToExplore)

                Spacer(modifier = Modifier.height(8.dp))

                LazyRow(
                    horizontalArrangement = Arrangement.spacedBy(8.dp),
                    contentPadding = PaddingValues(end = 16.dp)
                ) {
                    items(EventCategory.values()) { category ->
                        CategoryChip(
                            category = category,
                            isSelected = selectedCategory == category,
                            onClick = {
                                selectedCategory = category
                                eventViewModel.selectCategory(category)
                                onNavigateToExplore()
                            }
                        )
                    }
                }
            }

            Spacer(modifier = Modifier.height(24.dp))

            // Featured Events Carousel
            if (featuredEvents.isNotEmpty()) {
                Column(modifier = Modifier.padding(horizontal = 16.dp)) {
                    SectionHeader(title = "Featured Events ⭐")
                    Spacer(modifier = Modifier.height(8.dp))

                    LazyRow(
                        horizontalArrangement = Arrangement.spacedBy(16.dp),
                        contentPadding = PaddingValues(end = 16.dp)
                    ) {
                        items(featuredEvents) { event ->
                            EventCard(
                                event = event,
                                onClick = { onNavigateToEventDetail(event.eventId) },
                                modifier = Modifier.width(280.dp)
                            )
                        }
                    }
                }

                Spacer(modifier = Modifier.height(24.dp))
            }

            // Upcoming Events List
            Column(modifier = Modifier.padding(horizontal = 16.dp)) {
                SectionHeader(title = "Upcoming Events 🔥", actionText = "View All", onActionClick = onNavigateToExplore)
                Spacer(modifier = Modifier.height(8.dp))

                events.take(4).forEach { event ->
                    EventCard(
                        event = event,
                        onClick = { onNavigateToEventDetail(event.eventId) },
                        modifier = Modifier.padding(bottom = 16.dp)
                    )
                }
            }
        }
    }
}
