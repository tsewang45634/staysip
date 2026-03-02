package com.example.staysip.navigation

import androidx.compose.runtime.Composable
import androidx.navigation.NavHostController
import androidx.navigation.NavType
import androidx.navigation.compose.NavHost
import androidx.navigation.compose.composable
import androidx.navigation.navArgument
import com.example.staysip.ui.admin.AddEditRoomScreen
import com.example.staysip.ui.admin.AdminDashboard
import com.example.staysip.ui.auth.LoginScreen
import com.example.staysip.ui.auth.RegisterScreen
import com.example.staysip.ui.auth.SplashScreen
import com.example.staysip.ui.user.BookingDetailScreen
import com.example.staysip.ui.user.BookingScreen
import com.example.staysip.ui.user.UserDashboard

@Composable
fun SetupNavGraph(
    navController: NavHostController
) {
    NavHost(
        navController = navController,
        startDestination = Screen.Splash.route
    ) {
        composable(Screen.Splash.route) {
            SplashScreen(navController = navController)
        }
        composable(Screen.Login.route) {
            LoginScreen(navController = navController)
        }
        composable(Screen.Register.route) {
            RegisterScreen(navController = navController)
        }
        composable(Screen.AdminDashboard.route) {
            AdminDashboard(rootNavController = navController)
        }
        composable(Screen.UserDashboard.route) {
            UserDashboard(rootNavController = navController)
        }
        composable(Screen.AddRoom.route) {
            AddEditRoomScreen(navController = navController)
        }
        composable(
            route = Screen.EditRoom.route,
            arguments = listOf(navArgument("roomId") { type = NavType.StringType })
        ) { backStackEntry ->
            val roomId = backStackEntry.arguments?.getString("roomId")
            AddEditRoomScreen(navController = navController, roomId = roomId)
        }
        composable(
            route = Screen.Booking.route,
            arguments = listOf(navArgument("roomId") { type = NavType.StringType })
        ) { backStackEntry ->
            val roomId = backStackEntry.arguments?.getString("roomId") ?: ""
            BookingScreen(navController = navController, roomId = roomId)
        }
        composable(
            route = Screen.BookingDetail.route,
            arguments = listOf(navArgument("bookingId") { type = NavType.StringType })
        ) { backStackEntry ->
            val bookingId = backStackEntry.arguments?.getString("bookingId") ?: ""
            BookingDetailScreen(navController = navController, bookingId = bookingId)
        }
    }
}
