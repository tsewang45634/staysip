package com.example.staysip.ui.user

import androidx.compose.foundation.layout.padding
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.DateRange
import androidx.compose.material.icons.filled.ExitToApp
import androidx.compose.material.icons.filled.Home
import androidx.compose.material3.*
import androidx.compose.runtime.*
import androidx.compose.ui.Modifier
import androidx.hilt.navigation.compose.hiltViewModel
import androidx.navigation.NavController
import androidx.navigation.compose.NavHost
import androidx.navigation.compose.composable
import androidx.navigation.compose.currentBackStackEntryAsState
import androidx.navigation.compose.rememberNavController
import com.example.staysip.navigation.Screen
import com.example.staysip.viewmodel.AuthViewModel

@OptIn(ExperimentalMaterial3Api::class)
@Composable
fun UserDashboard(
    rootNavController: NavController,
    authViewModel: AuthViewModel = hiltViewModel()
) {
    val userNavController = rememberNavController()
    val navBackStackEntry by userNavController.currentBackStackEntryAsState()
    val currentRoute = navBackStackEntry?.destination?.route

    Scaffold(
        topBar = {
            TopAppBar(
                title = { Text("Staysip") },
                actions = {
                    IconButton(onClick = {
                        authViewModel.logout()
                        rootNavController.navigate(Screen.Login.route) {
                            popUpTo(0)
                        }
                    }) {
                        Icon(Icons.Default.ExitToApp, contentDescription = "Logout")
                    }
                }
            )
        },
        bottomBar = {
            NavigationBar {
                NavigationBarItem(
                    icon = { Icon(Icons.Default.Home, contentDescription = "Rooms") },
                    label = { Text("Rooms") },
                    selected = currentRoute == "user_rooms",
                    onClick = {
                        userNavController.navigate("user_rooms") {
                            popUpTo(userNavController.graph.startDestinationId)
                            launchSingleTop = true
                        }
                    }
                )
                NavigationBarItem(
                    icon = { Icon(Icons.Default.DateRange, contentDescription = "My Bookings") },
                    label = { Text("My Bookings") },
                    selected = currentRoute == "user_bookings",
                    onClick = {
                        userNavController.navigate("user_bookings") {
                            popUpTo(userNavController.graph.startDestinationId)
                            launchSingleTop = true
                        }
                    }
                )
            }
        }
    ) { paddingValues ->
        NavHost(
            navController = userNavController,
            startDestination = "user_rooms",
            modifier = Modifier.padding(paddingValues)
        ) {
            composable("user_rooms") {
                UserRoomsScreen(navController = rootNavController)
            }
            composable("user_bookings") {
                UserBookingsScreen(navController = rootNavController)
            }
        }
    }
}
