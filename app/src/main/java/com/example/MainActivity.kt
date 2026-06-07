package com.example

import android.os.Bundle
import androidx.activity.ComponentActivity
import androidx.activity.compose.setContent
import androidx.activity.enableEdgeToEdge
import androidx.activity.viewModels
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.material3.Surface
import androidx.compose.runtime.collectAsState
import androidx.compose.runtime.getValue
import androidx.compose.ui.Modifier
import com.example.ui.Destination
import com.example.ui.MainViewModel
import com.example.ui.components.NavigationLayout
import com.example.ui.screens.*
import com.example.ui.theme.GoshenTheme

class MainActivity : ComponentActivity() {

    private val viewModel: MainViewModel by viewModels()

    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        
        // Supports modern Android Edge-to-edge full screen
        enableEdgeToEdge()

        setContent {
            val isDarkMode by viewModel.isDarkMode.collectAsState()
            val isLoggedIn by viewModel.isLoggedIn.collectAsState()
            val currentScreen by viewModel.currentScreen.collectAsState()

            GoshenTheme(darkTheme = isDarkMode) {
                Surface(
                    modifier = Modifier.fillMaxSize()
                ) {
                    if (!isLoggedIn) {
                        LoginScreen(viewModel = viewModel)
                    } else {
                        NavigationLayout(viewModel = viewModel) {
                            when (currentScreen) {
                                Destination.Auth -> LoginScreen(viewModel = viewModel)
                                Destination.Dashboard -> DashboardScreen(viewModel = viewModel)
                                Destination.Partners -> PartnersScreen(viewModel = viewModel)
                                Destination.Sheets -> SheetsScreen(viewModel = viewModel)
                                Destination.Payments -> PaymentsScreen(viewModel = viewModel)
                                Destination.WhatsApp -> WhatsAppScreen(viewModel = viewModel)
                                Destination.Employees -> EmployeesScreen(viewModel = viewModel)
                                Destination.Tasks -> TasksScreen(viewModel = viewModel)
                                Destination.Reports -> ReportsScreen(viewModel = viewModel)
                                Destination.Notifications -> NotificationsScreen(viewModel = viewModel)
                            }
                        }
                    }
                }
            }
        }
    }
}
