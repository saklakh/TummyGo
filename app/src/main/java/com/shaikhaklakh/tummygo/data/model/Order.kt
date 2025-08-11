package com.shaikhaklakh.tummygo.data.model

import com.shaikhaklakh.tummygo.data.model.Address
import com.shaikhaklakh.tummygo.data.model.Restaurant

data class Order(
    val address: Address,
    val createdAt: String,
    val id: String,
    val items: List<OrderItem>,
    val paymentStatus: String,
    val restaurant: Restaurant,
    val riderId: String? = null,
    val restaurantId: String,
    val status: String,
    val stripePaymentIntentId: String,
    val totalAmount: Double,
    val updatedAt: String,
    val userId: String
)