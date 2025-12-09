package com.asm.dev.furnitureapp.models

data class Cart(
    val id: String,
    val userId: Int,
    val products: List<CartProduct>
)

data class CartProduct(
    val productId: String,
    val quantity: Int
)

data class CartItem(
    val product: Product,
    val quantity: Int
)
