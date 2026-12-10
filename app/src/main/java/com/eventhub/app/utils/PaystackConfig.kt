package com.eventhub.app.utils

object PaystackConfig {

    const val PUBLIC_KEY = "pk_test_8d94211872c6aa86c9201e30bf82eed5a607ba8d"
    const val SECRET_KEY = "sk_test_e26e7d46d812a8ce32bd34e8263e77ec703674ac"

    const val INITIALIZE_URL = "https://api.paystack.co/transaction/initialize"
    const val VERIFY_URL = "https://api.paystack.co/transaction/verify/"
    const val CHARGE_URL = "https://api.paystack.co/charge"

    fun getAuthHeader(): String {
        return "Bearer $SECRET_KEY"
    }
}
