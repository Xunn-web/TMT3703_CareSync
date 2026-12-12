package com.example.caresync

import android.content.Intent
import android.os.Bundle
import androidx.activity.ComponentActivity

/**
 * Main Application Launcher Activity for CareSync.
 *
 * Implements Rayme's assigned responsibility for application launch.
 * Serves as the primary entry point (MAIN/LAUNCHER) in AndroidManifest.xml,
 * seamlessly delegating to [DashboardActivity] to host the main dashboard navigation.
 */
class MainActivity : ComponentActivity() {

    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        val intent = Intent(this, DashboardActivity::class.java)
        startActivity(intent)
        finish()
    }
}
