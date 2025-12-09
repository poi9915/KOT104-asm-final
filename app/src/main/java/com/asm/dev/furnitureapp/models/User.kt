package com.asm.dev.furnitureapp.models

import java.util.UUID

data class User(
    val id: String = UUID.randomUUID().toString(),
    val name: String,
    val email: String,
    val password: String,
    val address: String = "",
    val phone: String = ""
)
