package com.example.staysip.ui.user

import androidx.compose.foundation.layout.*
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.ArrowBack
import androidx.compose.material3.*
import androidx.compose.runtime.*
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import androidx.hilt.navigation.compose.hiltViewModel
import androidx.navigation.NavController
import com.example.staysip.ui.components.LoadingScreen
import com.example.staysip.utils.Resource
import com.example.staysip.viewmodel.BookingViewModel
import java.text.SimpleDateFormat
import java.util.*

@OptIn(ExperimentalMaterial3Api::class)
@Composable
fun BookingDetailScreen(
    navController: NavController,
    bookingId: String,
    viewModel: BookingViewModel = hiltViewModel()
) {
    val bookingDetailState by viewModel.bookingDetailState.collectAsState()
    val crudState by viewModel.crudState.collectAsState()

    LaunchedEffect(bookingId) {
        viewModel.getBookingById(bookingId)
    }

    LaunchedEffect(crudState) {
        if (crudState is Resource.Success) {
            viewModel.resetCrudState()
            navController.popBackStack()
        }
    }

    Scaffold(
        topBar = {
            TopAppBar(
                title = { Text("Booking Details") },
                navigationIcon = {
                    IconButton(onClick = { navController.popBackStack() }) {
                        Icon(Icons.Default.ArrowBack, contentDescription = "Back")
                    }
                }
            )
        }
    ) { paddingValues ->
        Box(modifier = Modifier.padding(paddingValues)) {
            when (val state = bookingDetailState) {
                is Resource.Loading -> LoadingScreen()
                is Resource.Success -> {
                    val booking = state.data!!
                    val sdf = SimpleDateFormat("dd MMM yyyy", Locale.getDefault())
                    val checkIn = booking.checkInDate?.toDate()?.let { sdf.format(it) } ?: ""
                    val checkOut = booking.checkOutDate?.toDate()?.let { sdf.format(it) } ?: ""

                    Column(
                        modifier = Modifier
                            .fillMaxSize()
                            .padding(16.dp),
                        horizontalAlignment = Alignment.CenterHorizontally
                    ) {
                        Text(text = "Room ${booking.roomNumber}", style = MaterialTheme.typography.headlineMedium, fontWeight = FontWeight.Bold)
                        Spacer(modifier = Modifier.height(8.dp))
                        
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
                                modifier = Modifier.padding(horizontal = 12.dp, vertical = 6.dp),
                                style = MaterialTheme.typography.labelLarge
                            )
                        }

                        Spacer(modifier = Modifier.height(32.dp))
                        
                        DetailRow("Check-In", checkIn)
                        DetailRow("Check-Out", checkOut)
                        DetailRow("Total Price", "$${booking.totalPrice}")
                        
                        Spacer(modifier = Modifier.height(48.dp))

                        if (booking.status == "pending") {
                            Button(
                                onClick = { viewModel.updateBookingStatus(booking.bookingId, booking.roomId, "cancelled") },
                                modifier = Modifier.fillMaxWidth(),
                                colors = ButtonDefaults.buttonColors(containerColor = MaterialTheme.colorScheme.error),
                                enabled = crudState !is Resource.Loading
                            ) {
                                if (crudState is Resource.Loading) {
                                    CircularProgressIndicator(color = Color.White, modifier = Modifier.size(24.dp))
                                } else {
                                    Text("Cancel Booking")
                                }
                            }
                            Spacer(modifier = Modifier.height(8.dp))
                            Text(
                                text = "You can only cancel pending bookings.",
                                style = MaterialTheme.typography.labelSmall,
                                color = MaterialTheme.colorScheme.secondary
                            )
                        } else if (booking.status == "approved") {
                            OutlinedButton(
                                onClick = { },
                                modifier = Modifier.fillMaxWidth(),
                                enabled = false
                            ) {
                                Text("Booking Approved (Cannot Edit/Cancel)")
                            }
                        }
                    }
                }
                is Resource.Error -> Text(state.message ?: "Error")
                else -> {}
            }
        }
    }
}

@Composable
fun DetailRow(label: String, value: String) {
    Row(
        modifier = Modifier
            .fillMaxWidth()
            .padding(vertical = 8.dp),
        horizontalArrangement = Arrangement.SpaceBetween
    ) {
        Text(text = label, style = MaterialTheme.typography.bodyLarge, color = MaterialTheme.colorScheme.secondary)
        Text(text = value, style = MaterialTheme.typography.bodyLarge, fontWeight = FontWeight.Bold)
    }
    HorizontalDivider(modifier = Modifier.padding(vertical = 4.dp), thickness = 0.5.dp, color = MaterialTheme.colorScheme.outlineVariant)
}
