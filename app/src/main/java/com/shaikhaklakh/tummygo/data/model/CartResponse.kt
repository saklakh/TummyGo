package com.shaikhaklakh.tummygo.data.model

data class CartResponse(
    val checkoutDetails: CheckoutDetails,
    val items: List<CartItem>
)