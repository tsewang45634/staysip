package com.example.staysip.repository

import android.content.Context
import android.net.Uri
import com.cloudinary.Cloudinary
import com.cloudinary.utils.ObjectUtils
import com.example.staysip.model.Room
import com.example.staysip.utils.Resource
import com.google.firebase.firestore.FirebaseFirestore
import dagger.hilt.android.qualifiers.ApplicationContext
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.channels.awaitClose
import kotlinx.coroutines.flow.Flow
import kotlinx.coroutines.flow.callbackFlow
import kotlinx.coroutines.tasks.await
import kotlinx.coroutines.withContext
import javax.inject.Inject

class RoomRepositoryImpl @Inject constructor(
    private val firestore: FirebaseFirestore,
    private val cloudinary: Cloudinary,
    @ApplicationContext private val context: Context
) : RoomRepository {

    override fun getAllRooms(): Flow<Resource<List<Room>>> = callbackFlow {
        trySend(Resource.Loading())
        val listener = firestore.collection("rooms")
            .addSnapshotListener { snapshot, error ->
                if (error != null) {
                    trySend(Resource.Error(error.message ?: "Unknown Error"))
                    return@addSnapshotListener
                }
                val rooms = snapshot?.toObjects(Room::class.java) ?: emptyList()
                trySend(Resource.Success(rooms))
            }
        awaitClose { listener.remove() }
    }

    override fun getAvailableRooms(): Flow<Resource<List<Room>>> = callbackFlow {
        trySend(Resource.Loading())
        val listener = firestore.collection("rooms")
            .whereEqualTo("available", true)
            .addSnapshotListener { snapshot, error ->
                if (error != null) {
                    trySend(Resource.Error(error.message ?: "Unknown Error"))
                    return@addSnapshotListener
                }
                val rooms = snapshot?.toObjects(Room::class.java) ?: emptyList()
                trySend(Resource.Success(rooms))
            }
        awaitClose { listener.remove() }
    }

    override fun getRoomById(roomId: String): Flow<Resource<Room>> = callbackFlow {
        trySend(Resource.Loading())
        val listener = firestore.collection("rooms").document(roomId)
            .addSnapshotListener { snapshot, error ->
                if (error != null) {
                    trySend(Resource.Error(error.message ?: "Unknown Error"))
                    return@addSnapshotListener
                }
                val room = snapshot?.toObject(Room::class.java)
                if (room != null) {
                    trySend(Resource.Success(room))
                } else {
                    trySend(Resource.Error("Room not found"))
                }
            }
        awaitClose { listener.remove() }
    }

    override fun addRoom(room: Room, imageUri: Uri?): Flow<Resource<String>> = callbackFlow {
        trySend(Resource.Loading())
        try {
            var imageUrl = room.imageUrl
            if (imageUri != null) {
                imageUrl = uploadImage(imageUri)
            }
            val id = firestore.collection("rooms").document().id
            val newRoom = room.copy(roomId = id, imageUrl = imageUrl)
            firestore.collection("rooms").document(id).set(newRoom).await()
            trySend(Resource.Success("Room added successfully"))
        } catch (e: Exception) {
            trySend(Resource.Error(e.message ?: "Error adding room"))
        }
        awaitClose { }
    }

    override fun updateRoom(room: Room, imageUri: Uri?): Flow<Resource<String>> = callbackFlow {
        trySend(Resource.Loading())
        try {
            var imageUrl = room.imageUrl
            if (imageUri != null) {
                imageUrl = uploadImage(imageUri)
            }
            val updatedRoom = room.copy(imageUrl = imageUrl)
            firestore.collection("rooms").document(room.roomId).set(updatedRoom).await()
            trySend(Resource.Success("Room updated successfully"))
        } catch (e: Exception) {
            trySend(Resource.Error(e.message ?: "Error updating room"))
        }
        awaitClose { }
    }

    override fun deleteRoom(roomId: String): Flow<Resource<String>> = callbackFlow {
        trySend(Resource.Loading())
        try {
            firestore.collection("rooms").document(roomId).delete().await()
            trySend(Resource.Success("Room deleted successfully"))
        } catch (e: Exception) {
            trySend(Resource.Error(e.message ?: "Error deleting room"))
        }
        awaitClose { }
    }

    private suspend fun uploadImage(uri: Uri): String = withContext(Dispatchers.IO) {
        val inputStream = context.contentResolver.openInputStream(uri)
        val result = cloudinary.uploader().upload(inputStream, ObjectUtils.emptyMap())
        result["secure_url"] as String
    }
}
