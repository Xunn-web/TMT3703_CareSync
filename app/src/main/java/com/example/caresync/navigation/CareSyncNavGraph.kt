package com.example.caresync.navigation

import android.content.Intent
import androidx.compose.runtime.Composable
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.ui.platform.LocalContext
import androidx.navigation.NavHostController
import androidx.navigation.compose.NavHost
import androidx.navigation.compose.composable
import androidx.navigation.compose.rememberNavController
import com.example.caresync.ReminderManagementActivity // <--- Imported your Activity
import com.example.caresync.ui.dashboard.DashboardScreen
import com.example.caresync.ui.placeholders.NotificationSettingsPlaceholderScreen
import com.example.caresync.ui.placeholders.ProfilePlaceholderScreen
import com.example.caresync.AppointmentScreen

/**
 * Navigation Graph for the CareSync Application.
 *
 * Handles single-activity Compose navigation between the main Dashboard
 * and integrated sub-modules (Appointments, Reminders, Profile, Notification Settings).
 */
@Composable
fun CareSyncNavGraph(
    navController: NavHostController = rememberNavController(),
    startDestination: String = Screen.Dashboard.route
) {
    NavHost(
        navController = navController,
        startDestination = startDestination
    ) {
        // 1. Main Dashboard Destination (created by: DAMIA)
        composable(Screen.Dashboard.route) {
            DashboardScreen(
                onNavigateToAppointments = {
                    navController.navigate(Screen.Appointments.route) //Returns to Dashboard when Back is pressed
                },
                onNavigateToReminders = {
                    navController.navigate(Screen.Reminders.route)
                },
                onNavigateToProfile = {
                    navController.navigate(Screen.Profile.route)
                },
                onNavigateToNotificationSettings = {
                    navController.navigate(Screen.NotificationSettings.route)
                }
            )
        }

        // 2. Appointments Destination (Placeable by Appointment Management module owner)
        composable(Screen.Appointments.route) {
            AppointmentScreen(
                onNavigateBack = {
                    navController.popBackStack()
                }
            )
        }

        // 3. Reminder Management Destination (Simon's Activity)
        composable(Screen.Reminders.route) {
            val context = LocalContext.current

            // Fires an Intent to open your Activity, then removes this route from the backstack
            LaunchedEffect(Unit) {
                context.startActivity(Intent(context, ReminderManagementActivity::class.java))
                navController.popBackStack()
            }
        }

        // 4. User Profile Destination (Placeable by User Profile module owner)
        composable(Screen.Profile.route) {
            ProfilePlaceholderScreen(
                onNavigateBack = {
                    navController.popBackStack()
                }
            )
        }

        // 5. Notification Settings Destination (Placeable by Notification Settings module owner)
        composable(Screen.NotificationSettings.route) {
            NotificationSettingsPlaceholderScreen(
                onNavigateBack = {
                    navController.popBackStack()
                }
            )
        }
    }
}