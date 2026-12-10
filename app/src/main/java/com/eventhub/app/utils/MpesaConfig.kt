package com.eventhub.app.utils

import android.util.Base64
import java.text.SimpleDateFormat
import java.util.Date
import java.util.Locale

object MpesaConfig {

    // Safaricom Daraja Sandbox Test Credentials
    const val BUSINESS_SHORT_CODE = "174379"
    const val PASSKEY = "bfb279f9aa9bdbcf158e97dd71a467cd2e0c893059b10f78e6b72ada1ed2c919"
    const val CONSUMER_KEY = "SANDBOX_CONSUMER_KEY_EVENTHUB"
    const val CONSUMER_SECRET = "SANDBOX_CONSUMER_SECRET_EVENTHUB"
    const val CALLBACK_URL = "https://mydomain.com/path"

    // Endpoints
    const val AUTH_URL = "https://sandbox.safaricom.co.ke/oauth/v1/generate?grant_type=client_credentials"
    const val STK_PUSH_URL = "https://sandbox.safaricom.co.ke/mpesa/stkpush/v1/processrequest"
    const val STK_QUERY_URL = "https://sandbox.safaricom.co.ke/mpesa/stkpushquery/v1/query"

    fun generateTimestamp(): String {
        val sdf = SimpleDateFormat("yyyyMMddHHmmss", Locale.getDefault())
        return sdf.format(Date())
    }

    fun generatePassword(shortCode: String, passkey: String, timestamp: String): String {
        val str = shortCode + passkey + timestamp
        return Base64.encodeToString(str.toByteArray(), Base64.NO_WRAP)
    }

    fun generateAuthHeader(consumerKey: String, consumerSecret: String): String {
        val credentials = "$consumerKey:$consumerSecret"
        val encoded = Base64.encodeToString(credentials.toByteArray(), Base64.NO_WRAP)
        return "Basic $encoded"
    }
}
