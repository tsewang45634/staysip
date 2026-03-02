package com.example.staysip.ui.user

import androidx.compose.foundation.layout.*
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.ArrowBack
import androidx.compose.material3.*
import androidx.compose.runtime.*
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import androidx.hilt.navigation.compose.hiltViewModel
import androidx.navigation.NavController
import com.example.staysip.model.Booking
import com.example.staysip.model.Room
import com.example.staysip.ui.components.LoadingScreen
import com.example.staysip.utils.Resource
import com.example.staysip.viewmodel.AuthViewModel
import com.example.staysip.viewmodel.BookingViewModel
import com.example.staysip.viewmodel.RoomViewModel
import com.google.firebase.Timestamp
import java.text.SimpleDateFormat
import java.util.*
import java.util.concurrent.TimeUnit

@OptIn(ExperimentalMaterial3Api::class)
@Composable
fun BookingScreen(
    navController: NavController,
    roomId: String,
    roomViewModel: RoomViewModel = hiltViewModel(),
    bookingViewModel: BookingViewModel = hiltViewModel(),
    authViewModel: AuthViewModel = hiltViewModel()
) {
    val roomState by roomViewModel.roomDetailState.collectAsState()
    val userState by authViewModel.authState.collectAsState()
    val crudState by bookingViewModel.crudState.collectAsState()

    var checkInDate by remember { mutableStateOf<Long?>(null) }
    var checkOutDate by remember { mutableStateOf<Long?>(null) }
    
    val datePickerState = rememberDatePickerState()
    var showDatePicker by remember { mutableStateOf(false) }
    var pickingCheckIn by remember { mutableStateOf(true) }

    LaunchedEffect(roomId) {
        roomViewModel.getRoomById(roomId)
    }

    LaunchedEffect(crudState) {
        if (crudState is Resource.Success) {
            bookingViewModel.resetCrudState()
            navController.popBackStack()
        }
    }

    Scaffold(
        topBar = {
            TopAppBar(
                title = { Text("Book Room") },
                navigationIcon = {
                    IconButton(onClick = { navController.popBackStack() }) {
                        Icon(Icons.Default.ArrowBack, contentDescription = "Back")
                    }
                }
            )
        }
    ) { paddingValues ->
        Box(modifier = Modifier.padding(paddingValues)) {
            when (val state = roomState) {
                is Resource.Loading -> LoadingScreen()
                is Resource.Success -> {
                    val room = state.data!!
                    Column(
                        modifier = Modifier
                            .fillMaxSize()
                            .padding(16.dp),
                        horizontalAlignment = Alignment.CenterHorizontally
                    ) {
                        Text(text = "Booking Room ${room.roomNumber}", style = MaterialTheme.typography.headlineSmall, fontWeight = FontWeight.Bold)
                        Text(text = room.roomType, style = MaterialTheme.typography.bodyLarge, color = MaterialTheme.colorScheme.secondary)
                        
                        Spacer(modifier = Modifier.height(32.dp))
                        
                        val sdf = SimpleDateFormat("dd MMM yyyy", Locale.getDefault())
                        
                        OutlinedButton(
                            onClick = { 
                                pickingCheckIn = true
                                showDatePicker = true 
                            },
                            modifier = Modifier.fillMaxWidth()
                        ) {
                            Text(text = if (checkInDate == null) "Select Check-In Date" else "Check-In: ${sdf.format(Date(checkInDate!!))}")
                        }
                        
                        Spacer(modifier = Modifier.height(16.dp))
                        
                        OutlinedButton(
                            onClick = { 
                                pickingCheckIn = false
                                showDatePicker = true 
                            },
                            modifier = Modifier.fillMaxWidth()
                        ) {
                            Text(text = if (checkOutDate == null) "Select Check-Out Date" else "Check-Out: ${sdf.format(Date(checkOutDate!!))}")
                        }
                        
                        Spacer(modifier = Modifier.height(32.dp))
                        
                        if (checkInDate != null && checkOutDate != null) {
                            val diff = checkOutDate!! - checkInDate!!
                            val days = TimeUnit.DAYS.convert(diff, TimeUnit.MILLISECONDS).coerceAtLeast(1)
                            val total = days * room.price
                            
                            Text(text = "Duration: $days nights", style = MaterialTheme.typography.bodyLarge)
                            Text(text = "Total Price: $$total", style = MaterialTheme.typography.headlineMedium, fontWeight = FontWeight.Bold, color = MaterialTheme.colorScheme.primary)
                            
                            Spacer(modifier = Modifier.height(32.dp))
                            
                            Button(
                                onClick = {
                                    val currentUser = (userState as? Resource.Success)?.data
                                    if (currentUser != null) {
                                        val booking = Booking(
                                            userId = currentUser.uid,
                                            roomId = room.roomId,
                                            roomNumber = room.roomNumber,
                                            checkInDate = Timestamp(Date(checkInDate!!)),
                                            checkOutDate = Timestamp(Date(checkOutDate!!)),
                                            totalPrice = total,
                                            status = "pending"
                                        )
                                        bookingViewModel.createBooking(booking)
                                    }
                                },
                                modifier = Modifier.fillMaxWidth(),
                                enabled = crudState !is Resource.Loading && checkOutDate!! > checkInDate!!
                            ) {
                                if (crudState is Resource.Loading) {
                                    CircularProgressIndicator(color = MaterialTheme.colorScheme.onPrimary, modifier = Modifier.size(24.dp))
                                } else {
                                    if (checkOutDate!! <= checkInDate!!) {
                                        Text("Invalid Dates")
                                    } else {
                                        Text("Confirm Booking")
                                    }
                                }
                            }
                        }
                    }
                }
                is Resource.Error -> Text(state.message ?: "Error")
                else -> {}
            }

            if (showDatePicker) {
                DatePickerDialog(
                    onDismissRequest = { showDatePicker = false },
                    confirmButton = {
                        TextButton(onClick = {
                            if (pickingCheckIn) {
                                checkInDate = datePickerState.selectedDateMillis
                            } else {
                                checkOutDate = datePickerState.selectedDateMillis
                            }
                            showDatePicker = false
                        }) { Text("OK") }
                    },
                    dismissButton = {
                        TextButton(onClick = { showDatePicker = false }) { Text("Cancel") }
                    }
                ) {
                    DatePicker(state = datePickerState)
                }
            }
            
            if (crudState is Resource.Error) {
                Text(
                    text = (crudState as Resource.Error).message ?: "Error",
                    color = MaterialTheme.colorScheme.error,
                    modifier = Modifier.align(Alignment.BottomCenter).padding(bottom = 16.dp)
                )
            }
        }
    }
}
