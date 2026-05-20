package com.campusevents.explorer

import android.os.Bundle
import androidx.activity.ComponentActivity
import androidx.activity.compose.setContent
import androidx.activity.enableEdgeToEdge
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Surface
import androidx.compose.ui.Modifier
import androidx.core.splashscreen.SplashScreen.Companion.installSplashScreen
import com.campusevents.explorer.navigation.AppNavGraph
import com.campusevents.explorer.ui.theme.CampusEventsTheme
import dagger.hilt.android.AndroidEntryPoint

/**
 * MainActivity — the single Activity for the entire app.
 *
 * Uses Jetpack Compose for UI and single-activity navigation pattern.
 * @AndroidEntryPoint enables Hilt injection into this Activity.
 */
@AndroidEntryPoint
class MainActivity : ComponentActivity() {

    override fun onCreate(savedInstanceState: Bundle?) {
        // Install splash screen BEFORE super.onCreate()
        installSplashScreen()

        super.onCreate(savedInstanceState)

        // Enable edge-to-edge display (content draws under system bars)
        enableEdgeToEdge()

        setContent {
            CampusEventsTheme {
                Surface(
                    modifier = Modifier.fillMaxSize(),
                    color = MaterialTheme.colorScheme.background
                ) {
                    // Root navigation graph — manages all screens
                    AppNavGraph()
                }
            }
        }
    }
}
