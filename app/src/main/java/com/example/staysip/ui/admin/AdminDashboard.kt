package com.example.staysip.ui.admin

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
fun AdminDashboard(
    rootNavController: NavController,
    authViewModel: AuthViewModel = hiltViewModel()
) {
    val adminNavController = rememberNavController()
    val navBackStackEntry by adminNavController.currentBackStackEntryAsState()
    val currentRoute = navBackStackEntry?.destination?.route

    Scaffold(
        topBar = {
            TopAppBar(
                title = { Text("Staysip Admin") },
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
                    selected = currentRoute == "admin_rooms",
                    onClick = {
                        adminNavController.navigate("admin_rooms") {
                            popUpTo(adminNavController.graph.startDestinationId)
                            launchSingleTop = true
                        }
                    }
                )
                NavigationBarItem(
                    icon = { Icon(Icons.Default.DateRange, contentDescription = "Bookings") },
                    label = { Text("Bookings") },
                    selected = currentRoute == "admin_bookings",
                    onClick = {
                        adminNavController.navigate("admin_bookings") {
                            popUpTo(adminNavController.graph.startDestinationId)
                            launchSingleTop = true
                        }
                    }
                )
            }
        }
    ) { paddingValues ->
        NavHost(
            navController = adminNavController,
            startDestination = "admin_rooms",
            modifier = Modifier.padding(paddingValues)
        ) {
            composable("admin_rooms") {
                AdminRoomsScreen(navController = rootNavController)
            }
            composable("admin_bookings") {
                AdminBookingsScreen(navController = rootNavController)
            }
        }
    }
}
