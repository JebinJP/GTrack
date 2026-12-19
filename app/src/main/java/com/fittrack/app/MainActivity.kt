package com.fittrack.app

import android.os.Bundle
import androidx.activity.ComponentActivity
import androidx.activity.compose.setContent
import androidx.activity.enableEdgeToEdge
import com.fittrack.app.core.designsystem.FitTrackTheme
import com.fittrack.app.core.navigation.FitTrackApp

class MainActivity : ComponentActivity() {
    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        enableEdgeToEdge()
        setContent {
            FitTrackTheme { FitTrackApp { (application as FitTrackApplication).container.workoutRepository } }
        }
    }
}
