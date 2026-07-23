package com.example

import android.os.Bundle
import androidx.activity.ComponentActivity
import androidx.activity.compose.setContent
import androidx.activity.enableEdgeToEdge
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.runtime.getValue
import androidx.compose.runtime.setValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.ui.Modifier
import androidx.lifecycle.ViewModelProvider
import com.example.ui.GamersViewModel
import com.example.ui.GamersViewModelFactory
import com.example.ui.screens.AdminPanelScreen
import com.example.ui.screens.PlayerPortalScreen
import com.example.ui.screens.LoginScreen
import com.example.ui.theme.MyApplicationTheme

class MainActivity : ComponentActivity() {
    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        enableEdgeToEdge()

        // Safely instantiate the database-backed ViewModel
        val viewModel = ViewModelProvider(
            this,
            GamersViewModelFactory(application)
        )[GamersViewModel::class.java]

        setContent {
            MyApplicationTheme {
                var loggedInUserUid by remember { mutableStateOf("") }
                var isAdminMode by remember { mutableStateOf(false) }

                if (loggedInUserUid.isEmpty()) {
                    LoginScreen(
                        viewModel = viewModel,
                        onLoginSuccess = { uid ->
                            loggedInUserUid = uid
                            isAdminMode = false
                        },
                        onSwitchToAdminDirectly = {
                            loggedInUserUid = "ADMIN-BYPASS"
                            isAdminMode = true
                        }
                    )
                } else {
                    if (isAdminMode) {
                        AdminPanelScreen(
                            viewModel = viewModel,
                            onSwitchToPlayer = { isAdminMode = false }
                        )
                    } else {
                        PlayerPortalScreen(
                            viewModel = viewModel,
                            onSwitchToAdmin = { isAdminMode = true },
                            initialUserUid = loggedInUserUid,
                            onLogout = {
                                loggedInUserUid = ""
                                isAdminMode = false
                            }
                        )
                    }
                }
            }
        }
    }
}
