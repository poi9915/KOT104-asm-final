package com.asm.dev.furnitureapp.models

data class Product(
    val id: String, // Changed to String to match db.json
    val name: String,
    val price: Double,
    val image: Int = 0, // Kept for compatibility
    val description: String = "",
    val imageUrl: String = "",
    val rating: Double = 0.0,
    val reviewCount: Int = 0
)
