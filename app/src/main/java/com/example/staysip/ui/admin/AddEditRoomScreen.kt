package com.example.staysip.ui.admin

import android.net.Uri
import androidx.activity.compose.rememberLauncherForActivityResult
import androidx.activity.result.contract.ActivityResultContracts
import androidx.compose.foundation.layout.*
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.text.KeyboardOptions
import androidx.compose.foundation.verticalScroll
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.ArrowBack
import androidx.compose.material3.*
import androidx.compose.runtime.*
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.layout.ContentScale
import androidx.compose.ui.text.input.KeyboardType
import androidx.compose.ui.unit.dp
import androidx.hilt.navigation.compose.hiltViewModel
import androidx.navigation.NavController
import coil.compose.AsyncImage
import com.example.staysip.model.Room
import com.example.staysip.utils.Resource
import com.example.staysip.viewmodel.RoomViewModel

@OptIn(ExperimentalMaterial3Api::class)
@Composable
fun AddEditRoomScreen(
    navController: NavController,
    roomId: String? = null,
    viewModel: RoomViewModel = hiltViewModel()
) {
    var roomNumber by remember { mutableStateOf("") }
    var roomType by remember { mutableStateOf("Standard") }
    var price by remember { mutableStateOf("") }
    var imageUri by remember { mutableStateOf<Uri?>(null) }
    var existingImageUrl by remember { mutableStateOf("") }
    var isAvailable by remember { mutableStateOf(true) }

    val roomDetailState by viewModel.roomDetailState.collectAsState()
    val crudState by viewModel.crudState.collectAsState()

    val launcher = rememberLauncherForActivityResult(
        contract = ActivityResultContracts.GetContent()
    ) { uri: Uri? ->
        imageUri = uri
    }

    LaunchedEffect(roomId) {
        if (roomId != null) {
            viewModel.getRoomById(roomId)
        }
    }

    LaunchedEffect(roomDetailState) {
        if (roomDetailState is Resource.Success) {
            val room = (roomDetailState as Resource.Success<Room>).data
            room?.let {
                roomNumber = it.roomNumber
                roomType = it.roomType
                price = it.price.toString()
                existingImageUrl = it.imageUrl
                isAvailable = it.isAvailable
            }
        }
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
                title = { Text(if (roomId == null) "Add Room" else "Edit Room") },
                navigationIcon = {
                    IconButton(onClick = { navController.popBackStack() }) {
                        Icon(Icons.Default.ArrowBack, contentDescription = "Back")
                    }
                }
            )
        }
    ) { paddingValues ->
        Column(
            modifier = Modifier
                .fillMaxSize()
                .padding(paddingValues)
                .padding(16.dp)
                .verticalScroll(rememberScrollState()),
            horizontalAlignment = Alignment.CenterHorizontally
        ) {
            Box(
                modifier = Modifier
                    .fillMaxWidth()
                    .height(200.dp),
                contentAlignment = Alignment.Center
            ) {
                if (imageUri != null) {
                    AsyncImage(
                        model = imageUri,
                        contentDescription = null,
                        modifier = Modifier.fillMaxSize(),
                        contentScale = ContentScale.Crop
                    )
                } else if (existingImageUrl.isNotEmpty()) {
                    AsyncImage(
                        model = existingImageUrl,
                        contentDescription = null,
                        modifier = Modifier.fillMaxSize(),
                        contentScale = ContentScale.Crop
                    )
                } else {
                    Button(onClick = { launcher.launch("image/*") }) {
                        Text("Select Image")
                    }
                }
            }
            if (imageUri != null || existingImageUrl.isNotEmpty()) {
                TextButton(onClick = { launcher.launch("image/*") }) {
                    Text("Change Image")
                }
            }

            Spacer(modifier = Modifier.height(16.dp))

            OutlinedTextField(
                value = roomNumber,
                onValueChange = { roomNumber = it },
                label = { Text("Room Number") },
                modifier = Modifier.fillMaxWidth()
            )
            Spacer(modifier = Modifier.height(16.dp))

            var expanded by remember { mutableStateOf(false) }
            ExposedDropdownMenuBox(
                expanded = expanded,
                onExpandedChange = { expanded = !expanded },
                modifier = Modifier.fillMaxWidth()
            ) {
                OutlinedTextField(
                    value = roomType,
                    onValueChange = {},
                    readOnly = true,
                    label = { Text("Room Type") },
                    trailingIcon = { ExposedDropdownMenuDefaults.TrailingIcon(expanded = expanded) },
                    modifier = Modifier.menuAnchor().fillMaxWidth()
                )
                ExposedDropdownMenu(
                    expanded = expanded,
                    onDismissRequest = { expanded = false }
                ) {
                    listOf("Standard", "Deluxe", "Suite").forEach { type ->
                        DropdownMenuItem(
                            text = { Text(type) },
                            onClick = {
                                roomType = type
                                expanded = false
                            }
                        )
                    }
                }
            }

            Spacer(modifier = Modifier.height(16.dp))
            OutlinedTextField(
                value = price,
                onValueChange = { price = it },
                label = { Text("Price per Night") },
                modifier = Modifier.fillMaxWidth(),
                keyboardOptions = KeyboardOptions(keyboardType = KeyboardType.Decimal)
            )

            Spacer(modifier = Modifier.height(16.dp))
            Row(
                verticalAlignment = Alignment.CenterVertically,
                modifier = Modifier.fillMaxWidth()
            ) {
                Checkbox(checked = isAvailable, onCheckedChange = { isAvailable = it })
                Text("Available")
            }

            Spacer(modifier = Modifier.height(32.dp))

            Button(
                onClick = {
                    val room = Room(
                        roomId = roomId ?: "",
                        roomNumber = roomNumber,
                        roomType = roomType,
                        price = price.toDoubleOrNull() ?: 0.0,
                        imageUrl = existingImageUrl,
                        isAvailable = isAvailable
                    )
                    if (roomId == null) {
                        viewModel.addRoom(room, imageUri)
                    } else {
                        viewModel.updateRoom(room, imageUri)
                    }
                },
                modifier = Modifier.fillMaxWidth(),
                enabled = crudState !is Resource.Loading
            ) {
                if (crudState is Resource.Loading) {
                    CircularProgressIndicator(color = MaterialTheme.colorScheme.onPrimary, modifier = Modifier.size(24.dp))
                } else {
                    Text(if (roomId == null) "Add Room" else "Update Room")
                }
            }

            if (crudState is Resource.Error) {
                Text(
                    text = (crudState as Resource.Error).message ?: "Error",
                    color = MaterialTheme.colorScheme.error,
                    modifier = Modifier.padding(top = 16.dp)
                )
            }
        }
    }
}
