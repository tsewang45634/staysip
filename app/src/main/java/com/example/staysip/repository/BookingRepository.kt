package com.example.staysip.repository

import com.example.staysip.model.Booking
import com.example.staysip.utils.Resource
import kotlinx.coroutines.flow.Flow

interface BookingRepository {
    fun getAllBookings(): Flow<Resource<List<Booking>>>
    fun getBookingsByUserId(userId: String): Flow<Resource<List<Booking>>>
    fun getBookingById(bookingId: String): Flow<Resource<Booking>>
    fun createBooking(booking: Booking): Flow<Resource<String>>
    fun updateBookingStatus(bookingId: String, roomId: String, status: String): Flow<Resource<String>>
    fun updateBooking(booking: Booking): Flow<Resource<String>>
    fun deleteBooking(bookingId: String): Flow<Resource<String>>
}
