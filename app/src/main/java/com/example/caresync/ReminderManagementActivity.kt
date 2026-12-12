package com.example.caresync

import android.os.Bundle
import androidx.activity.ComponentActivity
import androidx.activity.compose.setContent
import androidx.activity.enableEdgeToEdge
import com.example.caresync.ui.reminders.ReminderScreen
import com.example.caresync.ui.theme.CareSyncTheme

class ReminderManagementActivity : ComponentActivity() {
    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        enableEdgeToEdge()
        setContent {
            CareSyncTheme {
                // We call your existing screen here!
                ReminderScreen(
                    onNavigateBack = { finish() } // Closes this Activity and returns to Dashboard
                )
            }
        }
    }
}