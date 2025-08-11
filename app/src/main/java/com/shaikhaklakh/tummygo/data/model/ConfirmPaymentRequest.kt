package com.shaikhaklakh.tummygo.data.model

data class ConfirmPaymentRequest(
    val paymentIntentId: String,
    val addressId: String
)
