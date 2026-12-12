package com.example.caresync.navigation

/**
 * Navigation routes for CareSync application.
 */
sealed class Screen(val route: String, val title: String) {
    object Dashboard : Screen("dashboard", "Dashboard")
    object Appointments : Screen("appointments", "Appointments")
    object Reminders : Screen("reminders", "Reminder Management")
    object Profile : Screen("profile", "User Profile")
    object NotificationSettings : Screen("notification_settings", "Notification Settings")
}
