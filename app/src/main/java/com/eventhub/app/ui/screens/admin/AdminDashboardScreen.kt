package com.eventhub.app.ui.screens.admin

import androidx.compose.foundation.layout.*
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.foundation.verticalScroll
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.AttachMoney
import androidx.compose.material.icons.filled.CheckCircle
import androidx.compose.material.icons.filled.Event
import androidx.compose.material.icons.filled.Group
import androidx.compose.material3.*
import androidx.compose.runtime.*
import androidx.compose.ui.Modifier
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import com.eventhub.app.ui.components.EventHubTopAppBar
import com.eventhub.app.ui.components.PrimaryButton
import com.eventhub.app.ui.theme.PrimaryDeepPurple
import com.eventhub.app.ui.theme.SecondaryVibrantOrange
import com.eventhub.app.utils.Formatters
import com.eventhub.app.viewmodel.AdminViewModel

@Composable
fun AdminDashboardScreen(
    adminViewModel: AdminViewModel,
    onNavigateToApprovals: () -> Unit,
    onNavigateToUsers: () -> Unit,
    onNavigateToPayments: () -> Unit
) {
    val users by adminViewModel.allUsers.collectAsState()
    val events by adminViewModel.allEvents.collectAsState()
    val bookings by adminViewModel.allBookings.collectAsState()

    val totalPlatformRevenue = remember(bookings) { bookings.sumOf { it.totalAmount } }

    Scaffold(
        topBar = { EventHubTopAppBar(title = "Platform Admin Dashboard 🛡️") }
    ) { padding ->
        Column(
            modifier = Modifier
                .fillMaxSize()
                .padding(padding)
                .padding(20.dp)
                .verticalScroll(rememberScrollState())
        ) {
            Text("Platform Statistics Overview", style = MaterialTheme.typography.headlineSmall, fontWeight = FontWeight.Bold)

            Spacer(modifier = Modifier.height(16.dp))

            // Stats grid
            Row(modifier = Modifier.fillMaxWidth(), horizontalArrangement = Arrangement.spacedBy(12.dp)) {
                Card(modifier = Modifier.weight(1f), colors = CardDefaults.cardColors(containerColor = PrimaryDeepPurple.copy(alpha = 0.1f))) {
                    Column(modifier = Modifier.padding(16.dp)) {
                        Icon(Icons.Default.Group, contentDescription = null, tint = PrimaryDeepPurple)
                        Spacer(modifier = Modifier.height(8.dp))
                        Text("Total Users", style = MaterialTheme.typography.labelSmall)
                        Text("${users.size}", fontWeight = FontWeight.Bold, style = MaterialTheme.typography.titleMedium)
                    }
                }

                Card(modifier = Modifier.weight(1f), colors = CardDefaults.cardColors(containerColor = SecondaryVibrantOrange.copy(alpha = 0.1f))) {
                    Column(modifier = Modifier.padding(16.dp)) {
                        Icon(Icons.Default.Event, contentDescription = null, tint = SecondaryVibrantOrange)
                        Spacer(modifier = Modifier.height(8.dp))
                        Text("Active Events", style = MaterialTheme.typography.labelSmall)
                        Text("${events.size}", fontWeight = FontWeight.Bold, style = MaterialTheme.typography.titleMedium)
                    }
                }
            }

            Spacer(modifier = Modifier.height(12.dp))

            Card(modifier = Modifier.fillMaxWidth(), colors = CardDefaults.cardColors(containerColor = MaterialTheme.colorScheme.surface)) {
                Column(modifier = Modifier.padding(16.dp)) {
                    Text("Total Platform Gross Volume", style = MaterialTheme.typography.labelMedium)
                    Spacer(modifier = Modifier.height(4.dp))
                    Text(Formatters.formatCurrency(totalPlatformRevenue), style = MaterialTheme.typography.headlineSmall, fontWeight = FontWeight.Bold, color = PrimaryDeepPurple)
                }
            }

            Spacer(modifier = Modifier.height(24.dp))

            Text("Administrative Tools", style = MaterialTheme.typography.titleLarge, fontWeight = FontWeight.Bold)

            Spacer(modifier = Modifier.height(12.dp))

            PrimaryButton(
                text = "Review Event Submissions",
                onClick = onNavigateToApprovals
            )

            Spacer(modifier = Modifier.height(12.dp))

            OutlinedButton(
                onClick = onNavigateToUsers,
                modifier = Modifier
                    .fillMaxWidth()
                    .height(50.dp),
                shape = RoundedCornerShape(12.dp)
            ) {
                Icon(Icons.Default.Group, contentDescription = null)
                Spacer(modifier = Modifier.width(8.dp))
                Text("Manage Platform Users (${users.size})", fontWeight = FontWeight.Bold)
            }

            Spacer(modifier = Modifier.height(12.dp))

            OutlinedButton(
                onClick = onNavigateToPayments,
                modifier = Modifier
                    .fillMaxWidth()
                    .height(50.dp),
                shape = RoundedCornerShape(12.dp)
            ) {
                Icon(Icons.Default.AttachMoney, contentDescription = null)
                Spacer(modifier = Modifier.width(8.dp))
                Text("M-Pesa Payment Monitoring", fontWeight = FontWeight.Bold)
            }
        }
    }
}
