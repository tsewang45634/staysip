package com.example.staysip.viewmodel

import android.net.Uri
import androidx.lifecycle.ViewModel
import androidx.lifecycle.viewModelScope
import com.example.staysip.model.Room
import com.example.staysip.repository.RoomRepository
import com.example.staysip.utils.Resource
import dagger.hilt.android.lifecycle.HiltViewModel
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.asStateFlow
import kotlinx.coroutines.launch
import javax.inject.Inject

@HiltViewModel
class RoomViewModel @Inject constructor(
    private val repository: RoomRepository
) : ViewModel() {

    private val _roomsState = MutableStateFlow<Resource<List<Room>>>(Resource.Loading())
    val roomsState: StateFlow<Resource<List<Room>>> = _roomsState.asStateFlow()

    private val _availableRoomsState = MutableStateFlow<Resource<List<Room>>>(Resource.Loading())
    val availableRoomsState: StateFlow<Resource<List<Room>>> = _availableRoomsState.asStateFlow()

    private val _roomDetailState = MutableStateFlow<Resource<Room>?>(null)
    val roomDetailState: StateFlow<Resource<Room>?> = _roomDetailState.asStateFlow()

    private val _crudState = MutableStateFlow<Resource<String>?>(null)
    val crudState: StateFlow<Resource<String>?> = _crudState.asStateFlow()

    fun getAllRooms() {
        viewModelScope.launch {
            repository.getAllRooms().collect {
                _roomsState.value = it
            }
        }
    }

    fun getAvailableRooms() {
        viewModelScope.launch {
            repository.getAvailableRooms().collect {
                _availableRoomsState.value = it
            }
        }
    }

    fun getRoomById(roomId: String) {
        viewModelScope.launch {
            repository.getRoomById(roomId).collect {
                _roomDetailState.value = it
            }
        }
    }

    fun addRoom(room: Room, imageUri: Uri?) {
        viewModelScope.launch {
            repository.addRoom(room, imageUri).collect {
                _crudState.value = it
            }
        }
    }

    fun updateRoom(room: Room, imageUri: Uri?) {
        viewModelScope.launch {
            repository.updateRoom(room, imageUri).collect {
                _crudState.value = it
            }
        }
    }

    fun deleteRoom(roomId: String) {
        viewModelScope.launch {
            repository.deleteRoom(roomId).collect {
                _crudState.value = it
            }
        }
    }

    fun resetCrudState() {
        _crudState.value = null
    }
}
