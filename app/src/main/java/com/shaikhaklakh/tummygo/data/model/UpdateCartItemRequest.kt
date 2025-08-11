package com.shaikhaklakh.tummygo.data.model

data class UpdateCartItemRequest(
    val cartItemId: String,
    val quantity: Int
)
