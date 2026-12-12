package com.example.caresync

import android.os.Bundle
import androidx.activity.ComponentActivity
import androidx.activity.compose.setContent
import androidx.activity.enableEdgeToEdge
import com.example.caresync.navigation.CareSyncNavGraph
import com.example.caresync.navigation.Screen
import com.example.caresync.ui.theme.CareSyncTheme

/**
 * Main CareSync Dashboard Activity.
 *
 * Implements Rayme's assigned DashboardActivity responsibility.
 * Acts as the primary UI host for the CareSync Dashboard view and hosts [CareSyncNavGraph]
 * for in-app navigation between the dashboard and integrated sub-modules.
 */
class DashboardActivity : ComponentActivity() {

    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        enableEdgeToEdge()

        setContent {
            CareSyncTheme {
                CareSyncNavGraph(startDestination = Screen.Dashboard.route)
            }
        }
    }
}
