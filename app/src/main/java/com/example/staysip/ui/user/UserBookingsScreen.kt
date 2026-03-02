package com.example.staysip.ui.user

import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.*
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.items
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
import com.example.staysip.navigation.Screen
import com.example.staysip.ui.components.LoadingScreen
import com.example.staysip.utils.Resource
import com.example.staysip.viewmodel.AuthViewModel
import com.example.staysip.viewmodel.BookingViewModel
import java.text.SimpleDateFormat
import java.util.*

@Composable
fun UserBookingsScreen(
    navController: NavController,
    bookingViewModel: BookingViewModel = hiltViewModel(),
    authViewModel: AuthViewModel = hiltViewModel()
) {
    val userState by authViewModel.authState.collectAsState()
    val bookingsState by bookingViewModel.userBookingsState.collectAsState()

    LaunchedEffect(userState) {
        if (userState is Resource.Success) {
            val userId = (userState as Resource.Success).data?.uid ?: ""
            bookingViewModel.getBookingsByUserId(userId)
        }
    }

    Box(modifier = Modifier.fillMaxSize()) {
        when (val state = bookingsState) {
            is Resource.Loading -> LoadingScreen()
            is Resource.Success -> {
                val bookings = state.data ?: emptyList()
                if (bookings.isEmpty()) {
                    Box(modifier = Modifier.fillMaxSize(), contentAlignment = Alignment.Center) {
                        Text("You haven't made any bookings yet")
                    }
                } else {
                    LazyColumn(
                        modifier = Modifier.fillMaxSize(),
                        contentPadding = PaddingValues(16.dp),
                        verticalArrangement = Arrangement.spacedBy(16.dp)
                    ) {
                        items(bookings) { booking ->
                            BookingUserCard(
                                booking = booking,
                                onClick = { navController.navigate(Screen.BookingDetail.createRoute(booking.bookingId)) }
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
fun BookingUserCard(
    booking: Booking,
    onClick: () -> Unit
) {
    val sdf = SimpleDateFormat("dd MMM yyyy", Locale.getDefault())
    val checkIn = booking.checkInDate?.toDate()?.let { sdf.format(it) } ?: ""
    val checkOut = booking.checkOutDate?.toDate()?.let { sdf.format(it) } ?: ""

    Card(
        modifier = Modifier
            .fillMaxWidth()
            .clickable(onClick = onClick),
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
            Text(
                text = "Total Price: $${booking.totalPrice}",
                style = MaterialTheme.typography.bodyLarge,
                fontWeight = FontWeight.Bold,
                color = MaterialTheme.colorScheme.primary
            )
        }
    }
}
