package com.eventhub.app

import android.content.Intent
import android.net.Uri
import android.os.Bundle
import androidx.activity.ComponentActivity
import androidx.activity.compose.setContent
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Surface
import androidx.compose.ui.Modifier
import com.eventhub.app.ui.navigation.EventHubNavGraph
import com.eventhub.app.ui.theme.EventHubTheme

class MainActivity : ComponentActivity() {

    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        handlePaystackRedirect(intent)
        setContent {
            EventHubTheme {
                Surface(
                    modifier = Modifier.fillMaxSize(),
                    color = MaterialTheme.colorScheme.background
                ) {
                    EventHubNavGraph()
                }
            }
        }
    }

    override fun onNewIntent(intent: Intent) {
        super.onNewIntent(intent)
        setIntent(intent)
        handlePaystackRedirect(intent)
    }

    private fun handlePaystackRedirect(intent: Intent?) {
        val data: Uri? = intent?.data
        if (data != null && data.scheme == "eventhub" && data.host == "paystack-callback") {
            // Paystack redirect returned to app after browser transaction approval
            val reference = data.getQueryParameter("reference") ?: data.getQueryParameter("trxref")
            // Re-used singleTop Activity brings user back to EventHub
        }
    }
}
