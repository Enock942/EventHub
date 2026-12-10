package com.eventhub.app.ui.screens.customer

import androidx.compose.foundation.background
import androidx.compose.foundation.border
import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.*
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.foundation.verticalScroll
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.ConfirmationNumber
import androidx.compose.material.icons.filled.Edit
import androidx.compose.material.icons.filled.ExitToApp
import androidx.compose.material.icons.filled.Notifications
import androidx.compose.material.icons.filled.Person
import androidx.compose.material.icons.filled.Phone
import androidx.compose.material3.*
import androidx.compose.runtime.*
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.layout.ContentScale
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import coil.compose.AsyncImage
import com.eventhub.app.domain.model.UserRole
import com.eventhub.app.ui.components.EventHubTopAppBar
import com.eventhub.app.ui.theme.PrimaryDeepPurple
import com.eventhub.app.ui.theme.SecondaryVibrantOrange
import com.eventhub.app.viewmodel.AuthViewModel

@Composable
fun CustomerProfileScreen(
    authViewModel: AuthViewModel,
    onNavigateToEditProfile: () -> Unit,
    onNavigateToTickets: () -> Unit,
    onNavigateToNotifications: () -> Unit,
    onLogout: () -> Unit
) {
    val currentUser by authViewModel.currentUser.collectAsState()

    Scaffold(
        topBar = { EventHubTopAppBar(title = "My Account Profile") }
    ) { padding ->
        Column(
            modifier = Modifier
                .fillMaxSize()
                .padding(padding)
                .padding(20.dp)
                .verticalScroll(rememberScrollState()),
            horizontalAlignment = Alignment.CenterHorizontally
        ) {
            // Profile Image Avatar
            Box(
                modifier = Modifier
                    .size(100.dp)
                    .clip(CircleShape)
                    .border(3.dp, PrimaryDeepPurple, CircleShape)
                    .background(PrimaryDeepPurple.copy(alpha = 0.1f)),
                contentAlignment = Alignment.Center
            ) {
                if (!currentUser?.profileImage.isNullOrBlank()) {
                    AsyncImage(
                        model = currentUser?.profileImage,
                        contentDescription = "Profile Photo",
                        modifier = Modifier.fillMaxSize(),
                        contentScale = ContentScale.Crop
                    )
                } else {
                    Icon(
                        imageVector = Icons.Default.Person,
                        contentDescription = "Profile",
                        tint = PrimaryDeepPurple,
                        modifier = Modifier.size(54.dp)
                    )
                }
            }

            Spacer(modifier = Modifier.height(16.dp))

            Text(
                text = currentUser?.fullName ?: "Alex Mwangi",
                style = MaterialTheme.typography.titleLarge,
                fontWeight = FontWeight.Bold
            )
            Text(
                text = currentUser?.email ?: "alex.mwangi@eventhub.co.ke",
                style = MaterialTheme.typography.bodyMedium,
                color = MaterialTheme.colorScheme.onSurfaceVariant
            )

            Spacer(modifier = Modifier.height(8.dp))

            Badge(containerColor = SecondaryVibrantOrange) {
                Text(
                    text = "Role: ${currentUser?.role?.name ?: "CUSTOMER"}",
                    color = Color.White,
                    modifier = Modifier.padding(horizontal = 8.dp, vertical = 4.dp),
                    fontWeight = FontWeight.Bold
                )
            }

            Spacer(modifier = Modifier.height(20.dp))

            // Action Buttons Card
            Card(
                modifier = Modifier.fillMaxWidth(),
                colors = CardDefaults.cardColors(containerColor = MaterialTheme.colorScheme.surface)
            ) {
                Column(modifier = Modifier.padding(8.dp)) {
                    ListItem(
                        headlineContent = { Text("Edit Profile & Photo", fontWeight = FontWeight.Bold) },
                        leadingContent = { Icon(Icons.Default.Edit, contentDescription = null, tint = PrimaryDeepPurple) },
                        modifier = Modifier.clickable { onNavigateToEditProfile() }
                    )
                    Divider()
                    ListItem(
                        headlineContent = { Text("My Digital Tickets", fontWeight = FontWeight.Bold) },
                        leadingContent = { Icon(Icons.Default.ConfirmationNumber, contentDescription = null, tint = PrimaryDeepPurple) },
                        modifier = Modifier.clickable { onNavigateToTickets() }
                    )
                    Divider()
                    ListItem(
                        headlineContent = { Text("Notifications & Alerts", fontWeight = FontWeight.Bold) },
                        leadingContent = { Icon(Icons.Default.Notifications, contentDescription = null, tint = PrimaryDeepPurple) },
                        modifier = Modifier.clickable { onNavigateToNotifications() }
                    )
                }
            }

            Spacer(modifier = Modifier.height(16.dp))

            // Persona Switcher for Quick Role Testing
            Card(
                modifier = Modifier.fillMaxWidth(),
                colors = CardDefaults.cardColors(containerColor = PrimaryDeepPurple.copy(alpha = 0.05f))
            ) {
                Column(modifier = Modifier.padding(16.dp)) {
                    Text("Switch Role Persona (Demo)", fontWeight = FontWeight.Bold)
                    Spacer(modifier = Modifier.height(8.dp))
                    Row(
                        modifier = Modifier.fillMaxWidth(),
                        horizontalArrangement = Arrangement.SpaceBetween
                    ) {
                        UserRole.values().forEach { role ->
                            FilterChip(
                                selected = currentUser?.role == role,
                                onClick = { authViewModel.switchRole(role) },
                                label = { Text(role.name) }
                            )
                        }
                    }
                }
            }

            Spacer(modifier = Modifier.height(20.dp))

            OutlinedButton(
                onClick = {
                    authViewModel.logout()
                    onLogout()
                },
                modifier = Modifier
                    .fillMaxWidth()
                    .height(50.dp),
                shape = RoundedCornerShape(12.dp),
                colors = ButtonDefaults.outlinedButtonColors(contentColor = MaterialTheme.colorScheme.error)
            ) {
                Icon(Icons.Default.ExitToApp, contentDescription = null)
                Spacer(modifier = Modifier.width(8.dp))
                Text("Log Out", fontWeight = FontWeight.Bold)
            }
        }
    }
}
