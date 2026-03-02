package com.example.staysip.repository

import android.net.Uri
import com.example.staysip.model.Room
import com.example.staysip.utils.Resource
import kotlinx.coroutines.flow.Flow

interface RoomRepository {
    fun getAllRooms(): Flow<Resource<List<Room>>>
    fun getAvailableRooms(): Flow<Resource<List<Room>>>
    fun getRoomById(roomId: String): Flow<Resource<Room>>
    fun addRoom(room: Room, imageUri: Uri?): Flow<Resource<String>>
    fun updateRoom(room: Room, imageUri: Uri?): Flow<Resource<String>>
    fun deleteRoom(roomId: String): Flow<Resource<String>>
}
