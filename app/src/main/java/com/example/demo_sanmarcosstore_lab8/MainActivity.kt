package com.example.demo_sanmarcosstore_lab8

import android.os.Bundle
import androidx.activity.ComponentActivity
import androidx.activity.compose.setContent
import androidx.compose.foundation.isSystemInDarkTheme
import androidx.compose.runtime.getValue
import androidx.lifecycle.compose.collectAsStateWithLifecycle
import com.example.demo_sanmarcosstore_lab8.ui.Navigation
import com.example.demo_sanmarcosstore_lab8.ui.theme.AppTheme
import com.example.demo_sanmarcosstore_lab8.ui.viewmodel.GpsViewModel
import com.example.demo_sanmarcosstore_lab8.ui.viewmodel.SessionViewModel

class MainActivity : ComponentActivity() {

    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)

        val app = application as DemoDataApp

        val gpsViewModel = GpsViewModel(
            app.gpsRepository
        )

        val sessionViewModel = SessionViewModel(
            app.sessionManager
        )

        setContent {
            val isDarkModePref by
            sessionViewModel.isDarkMode
                .collectAsStateWithLifecycle()

            val darkTheme =
                isDarkModePref ?: isSystemInDarkTheme()

            AppTheme(
                darkTheme = darkTheme,
                dynamicColor = false
            ) {
                Navigation(
                    gpsViewModel = gpsViewModel
                )
            }
        }
    }
}