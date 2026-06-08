package com.example

import android.os.Bundle
import androidx.activity.ComponentActivity
import androidx.activity.compose.setContent
import androidx.activity.enableEdgeToEdge
import androidx.activity.viewModels
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.material3.Surface
import androidx.compose.runtime.*
import androidx.compose.ui.Modifier
import androidx.compose.ui.graphics.Color
import com.example.ui.screens.AuthScreen
import com.example.ui.screens.MainAppScreen
import com.example.ui.screens.SplashScreen
import com.example.ui.theme.CampusCompanionTheme
import com.example.ui.viewmodel.CampusViewModel

class MainActivity : ComponentActivity() {
    private val viewModel: CampusViewModel by viewModels()

    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        enableEdgeToEdge()
        setContent {
            CampusCompanionTheme {
                var showSplash by remember { mutableStateOf(true) }
                val loggedInUser by viewModel.loggedInUser.collectAsState()

                Surface(
                    modifier = Modifier.fillMaxSize(),
                    color = Color(0xFF111319) // High-contrast Level 0 base background
                ) {
                    if (showSplash) {
                        SplashScreen(onDismiss = { showSplash = false })
                    } else if (loggedInUser == null) {
                        AuthScreen(
                            viewModel = viewModel,
                            onAuthSuccess = {
                                // Auth success changes StateFlow naturally, updating navigation content
                            }
                        )
                    } else {
                        MainAppScreen(viewModel = viewModel)
                    }
                }
            }
        }
    }
}
