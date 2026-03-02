package com.example.staysip.repository

import com.example.staysip.model.Booking
import com.example.staysip.model.Room
import com.example.staysip.utils.Resource
import com.google.firebase.Timestamp
import com.google.firebase.firestore.FirebaseFirestore
import kotlinx.coroutines.channels.awaitClose
import kotlinx.coroutines.flow.Flow
import kotlinx.coroutines.flow.callbackFlow
import kotlinx.coroutines.tasks.await
import javax.inject.Inject

class BookingRepositoryImpl @Inject constructor(
    private val firestore: FirebaseFirestore
) : BookingRepository {

    override fun getAllBookings(): Flow<Resource<List<Booking>>> = callbackFlow {
        trySend(Resource.Loading())
        val listener = firestore.collection("bookings")
            .orderBy("createdAt", com.google.firebase.firestore.Query.Direction.DESCENDING)
            .addSnapshotListener { snapshot, error ->
                if (error != null) {
                    trySend(Resource.Error(error.message ?: "Unknown Error"))
                    return@addSnapshotListener
                }
                val bookings = snapshot?.toObjects(Booking::class.java) ?: emptyList()
                trySend(Resource.Success(bookings))
            }
        awaitClose { listener.remove() }
    }

    override fun getBookingsByUserId(userId: String): Flow<Resource<List<Booking>>> = callbackFlow {
        trySend(Resource.Loading())
        val listener = firestore.collection("bookings")
            .whereEqualTo("userId", userId)
            .addSnapshotListener { snapshot, error ->
                if (error != null) {
                    trySend(Resource.Error(error.message ?: "Unknown Error"))
                    return@addSnapshotListener
                }
                val bookings = snapshot?.toObjects(Booking::class.java) ?: emptyList()
                trySend(Resource.Success(bookings))
            }
        awaitClose { listener.remove() }
    }

    override fun getBookingById(bookingId: String): Flow<Resource<Booking>> = callbackFlow {
        trySend(Resource.Loading())
        val listener = firestore.collection("bookings").document(bookingId)
            .addSnapshotListener { snapshot, error ->
                if (error != null) {
                    trySend(Resource.Error(error.message ?: "Unknown Error"))
                    return@addSnapshotListener
                }
                val booking = snapshot?.toObject(Booking::class.java)
                if (booking != null) {
                    trySend(Resource.Success(booking))
                } else {
                    trySend(Resource.Error("Booking not found"))
                }
            }
        awaitClose { listener.remove() }
    }

    override fun createBooking(booking: Booking): Flow<Resource<String>> = callbackFlow {
        trySend(Resource.Loading())
        try {
            val roomDoc = firestore.collection("rooms").document(booking.roomId).get().await()
            val room = roomDoc.toObject(Room::class.java)
            
            if (room == null || !room.isAvailable) {
                trySend(Resource.Error("Room is no longer available"))
            } else {
                val id = firestore.collection("bookings").document().id
                val newBooking = booking.copy(bookingId = id, createdAt = Timestamp.now())
                firestore.collection("bookings").document(id).set(newBooking).await()
                trySend(Resource.Success("Booking created successfully"))
            }
        } catch (e: Exception) {
            trySend(Resource.Error(e.message ?: "Error creating booking"))
        }
        awaitClose { }
    }

    override fun updateBookingStatus(bookingId: String, roomId: String, status: String): Flow<Resource<String>> = callbackFlow {
        trySend(Resource.Loading())
        try {
            firestore.collection("bookings").document(bookingId).update("status", status).await()
            
            val isAvailable = status != "approved"
            firestore.collection("rooms").document(roomId).update("isAvailable", isAvailable).await()
            
            trySend(Resource.Success("Status updated to $status"))
        } catch (e: Exception) {
            trySend(Resource.Error(e.message ?: "Error updating status"))
        }
        awaitClose { }
    }

    override fun updateBooking(booking: Booking): Flow<Resource<String>> = callbackFlow {
        trySend(Resource.Loading())
        try {
            firestore.collection("bookings").document(booking.bookingId).set(booking).await()
            trySend(Resource.Success("Booking updated successfully"))
        } catch (e: Exception) {
            trySend(Resource.Error(e.message ?: "Error updating booking"))
        }
        awaitClose { }
    }

    override fun deleteBooking(bookingId: String): Flow<Resource<String>> = callbackFlow {
        trySend(Resource.Loading())
        try {
            firestore.collection("bookings").document(bookingId).delete().await()
            trySend(Resource.Success("Booking deleted successfully"))
        } catch (e: Exception) {
            trySend(Resource.Error(e.message ?: "Error deleting booking"))
        }
        awaitClose { }
    }
}
