package com.example.staysip.model

data class Room(
    val roomId: String = "",
    val roomNumber: String = "",
    val roomType: String = "", // Standard, Deluxe, Suite
    val price: Double = 0.0,
    val imageUrl: String = "",
    val isAvailable: Boolean = true
)
