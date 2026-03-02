package com.example.staysip.model

import com.google.firebase.Timestamp

data class Booking(
    val bookingId: String = "",
    val userId: String = "",
    val roomId: String = "",
    val roomNumber: String = "",
    val checkInDate: Timestamp? = null,
    val checkOutDate: Timestamp? = null,
    val totalPrice: Double = 0.0,
    val status: String = "pending", // pending, approved, cancelled
    val createdAt: Timestamp? = null
)
