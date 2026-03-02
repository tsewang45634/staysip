package com.example.staysip.navigation

sealed class Screen(val route: String) {
    object Splash : Screen("splash")
    object Login : Screen("login")
    object Register : Screen("register")
    object AdminDashboard : Screen("admin_dashboard")
    object UserDashboard : Screen("user_dashboard")
    object AddRoom : Screen("add_room")
    object EditRoom : Screen("edit_room/{roomId}") {
        fun createRoute(roomId: String) = "edit_room/$roomId"
    }
    object Booking : Screen("booking/{roomId}") {
        fun createRoute(roomId: String) = "booking/$roomId"
    }
    object BookingDetail : Screen("booking_detail/{bookingId}") {
        fun createRoute(bookingId: String) = "booking_detail/$bookingId"
    }
}
