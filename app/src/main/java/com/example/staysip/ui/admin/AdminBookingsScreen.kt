package com.example.staysip.ui.admin

import androidx.compose.foundation.layout.*
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.items
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.Check
import androidx.compose.material.icons.filled.Close
import androidx.compose.material.icons.filled.Delete
import androidx.compose.material3.*
import androidx.compose.runtime.*
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import androidx.hilt.navigation.compose.hiltViewModel
import androidx.navigation.NavController
import com.example.staysip.model.Booking
import com.example.staysip.ui.components.LoadingScreen
import com.example.staysip.utils.Resource
import com.example.staysip.viewmodel.BookingViewModel
import java.text.SimpleDateFormat
import java.util.*

@Composable
fun AdminBookingsScreen(
    navController: NavController,
    viewModel: BookingViewModel = hiltViewModel()
) {
    val bookingsState by viewModel.bookingsState.collectAsState()

    LaunchedEffect(Unit) {
        viewModel.getAllBookings()
    }

    Box(modifier = Modifier.fillMaxSize()) {
        when (val state = bookingsState) {
            is Resource.Loading -> LoadingScreen()
            is Resource.Success -> {
                val bookings = state.data ?: emptyList()
                if (bookings.isEmpty()) {
                    Box(modifier = Modifier.fillMaxSize(), contentAlignment = Alignment.Center) {
                        Text("No bookings found")
                    }
                } else {
                    LazyColumn(
                        modifier = Modifier.fillMaxSize(),
                        contentPadding = PaddingValues(16.dp),
                        verticalArrangement = Arrangement.spacedBy(16.dp)
                    ) {
                        items(bookings) { booking ->
                            BookingAdminCard(
                                booking = booking,
                                onApprove = { viewModel.updateBookingStatus(booking.bookingId, booking.roomId, "approved") },
                                onCancel = { viewModel.updateBookingStatus(booking.bookingId, booking.roomId, "cancelled") },
                                onDelete = { viewModel.deleteBooking(booking.bookingId) }
                            )
                        }
                    }
                }
            }
            is Resource.Error -> {
                Box(modifier = Modifier.fillMaxSize(), contentAlignment = Alignment.Center) {
                    Text(state.message ?: "Error loading bookings")
                }
            }
        }
    }
}

@Composable
fun BookingAdminCard(
    booking: Booking,
    onApprove: () -> Unit,
    onCancel: () -> Unit,
    onDelete: () -> Unit
) {
    val sdf = SimpleDateFormat("dd MMM yyyy", Locale.getDefault())
    val checkIn = booking.checkInDate?.toDate()?.let { sdf.format(it) } ?: ""
    val checkOut = booking.checkOutDate?.toDate()?.let { sdf.format(it) } ?: ""

    Card(
        modifier = Modifier.fillMaxWidth(),
        shape = MaterialTheme.shapes.medium,
        elevation = CardDefaults.cardElevation(defaultElevation = 2.dp)
    ) {
        Column(modifier = Modifier.padding(16.dp)) {
            Row(
                modifier = Modifier.fillMaxWidth(),
                horizontalArrangement = Arrangement.SpaceBetween
            ) {
                Text(
                    text = "Room ${booking.roomNumber}",
                    style = MaterialTheme.typography.titleMedium,
                    fontWeight = FontWeight.Bold
                )
                Badge(
                    containerColor = when (booking.status) {
                        "approved" -> Color(0xFF4CAF50)
                        "cancelled" -> Color(0xFFF44336)
                        else -> Color(0xFFFFC107)
                    }
                ) {
                    Text(
                        text = booking.status.uppercase(),
                        color = Color.White,
                        modifier = Modifier.padding(horizontal = 8.dp, vertical = 4.dp)
                    )
                }
            }
            Spacer(modifier = Modifier.height(8.dp))
            Text(text = "Dates: $checkIn - $checkOut", style = MaterialTheme.typography.bodyMedium)
            Text(text = "Total Price: $${booking.totalPrice}", style = MaterialTheme.typography.bodyLarge, fontWeight = FontWeight.Bold, color = MaterialTheme.colorScheme.primary)
            
            Spacer(modifier = Modifier.height(16.dp))
            Row(
                modifier = Modifier.fillMaxWidth(),
                horizontalArrangement = Arrangement.End,
                verticalAlignment = Alignment.CenterVertically
            ) {
                if (booking.status == "pending") {
                    IconButton(onClick = onApprove) {
                        Icon(Icons.Default.Check, contentDescription = "Approve", tint = Color(0xFF4CAF50))
                    }
                }
                if (booking.status != "cancelled") {
                    IconButton(onClick = onCancel) {
                        Icon(Icons.Default.Close, contentDescription = "Cancel", tint = Color(0xFFF44336))
                    }
                }
                IconButton(onClick = onDelete) {
                    Icon(Icons.Default.Delete, contentDescription = "Delete", tint = MaterialTheme.colorScheme.outline)
                }
            }
        }
    }
}
