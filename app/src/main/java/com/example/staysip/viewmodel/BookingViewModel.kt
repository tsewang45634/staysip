package com.example.staysip.viewmodel

import androidx.lifecycle.ViewModel
import androidx.lifecycle.viewModelScope
import com.example.staysip.model.Booking
import com.example.staysip.repository.BookingRepository
import com.example.staysip.utils.Resource
import dagger.hilt.android.lifecycle.HiltViewModel
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.asStateFlow
import kotlinx.coroutines.launch
import javax.inject.Inject

@HiltViewModel
class BookingViewModel @Inject constructor(
    private val repository: BookingRepository
) : ViewModel() {

    private val _bookingsState = MutableStateFlow<Resource<List<Booking>>>(Resource.Loading())
    val bookingsState: StateFlow<Resource<List<Booking>>> = _bookingsState.asStateFlow()

    private val _userBookingsState = MutableStateFlow<Resource<List<Booking>>>(Resource.Loading())
    val userBookingsState: StateFlow<Resource<List<Booking>>> = _userBookingsState.asStateFlow()

    private val _bookingDetailState = MutableStateFlow<Resource<Booking>?>(null)
    val bookingDetailState: StateFlow<Resource<Booking>?> = _bookingDetailState.asStateFlow()

    private val _crudState = MutableStateFlow<Resource<String>?>(null)
    val crudState: StateFlow<Resource<String>?> = _crudState.asStateFlow()

    fun getAllBookings() {
        viewModelScope.launch {
            repository.getAllBookings().collect {
                _bookingsState.value = it
            }
        }
    }

    fun getBookingsByUserId(userId: String) {
        viewModelScope.launch {
            repository.getBookingsByUserId(userId).collect {
                _userBookingsState.value = it
            }
        }
    }

    fun getBookingById(bookingId: String) {
        viewModelScope.launch {
            repository.getBookingById(bookingId).collect {
                _bookingDetailState.value = it
            }
        }
    }

    fun createBooking(booking: Booking) {
        viewModelScope.launch {
            repository.createBooking(booking).collect {
                _crudState.value = it
            }
        }
    }

    fun updateBookingStatus(bookingId: String, roomId: String, status: String) {
        viewModelScope.launch {
            repository.updateBookingStatus(bookingId, roomId, status).collect {
                _crudState.value = it
            }
        }
    }

    fun updateBooking(booking: Booking) {
        viewModelScope.launch {
            repository.updateBooking(booking).collect {
                _crudState.value = it
            }
        }
    }

    fun deleteBooking(bookingId: String) {
        viewModelScope.launch {
            repository.deleteBooking(bookingId).collect {
                _crudState.value = it
            }
        }
    }

    fun resetCrudState() {
        _crudState.value = null
    }
}
