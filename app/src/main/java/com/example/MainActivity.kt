package com.example

import android.os.Bundle
import androidx.activity.ComponentActivity
import androidx.activity.compose.setContent
import androidx.activity.enableEdgeToEdge
import androidx.compose.foundation.background
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.material3.CircularProgressIndicator
import androidx.compose.runtime.Composable
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.collectAsState
import androidx.compose.runtime.getValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.lifecycle.viewmodel.compose.viewModel
import androidx.navigation.compose.NavHost
import androidx.navigation.compose.composable
import androidx.navigation.compose.rememberNavController
import com.example.auth.AuthState
import com.example.ui.screens.LoginScreen
import com.example.ui.screens.HomeScreen
import com.example.ui.screens.GameScreen
import com.example.ui.theme.Amber500
import com.example.ui.theme.BgDark
import com.example.ui.theme.MyApplicationTheme
import com.example.viewmodel.MainViewModel

class MainActivity : ComponentActivity() {
    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        enableEdgeToEdge()
        setContent {
            MyApplicationTheme {
                ShellKingsApp()
            }
        }
    }
}

@Composable
fun ShellKingsApp(viewModel: MainViewModel = viewModel()) {
    val navController = rememberNavController()
    val authState by viewModel.authState.collectAsState()

    LaunchedEffect(authState) {
        when (authState) {
            is AuthState.Loading -> {}
            is AuthState.Unauthenticated -> {
                if (navController.currentDestination?.route != "login") {
                    navController.navigate("login") { popUpTo(0) { inclusive = true } }
                }
            }
            is AuthState.Authenticated -> {
                if (navController.currentDestination?.route != "home") {
                    navController.navigate("home") { popUpTo(0) { inclusive = true } }
                }
            }
        }
    }

    NavHost(
        navController = navController,
        startDestination = "splash",
        modifier = Modifier.fillMaxSize()
    ) {
        composable("splash") {
            Box(modifier = Modifier.fillMaxSize().background(BgDark), contentAlignment = Alignment.Center) {
                CircularProgressIndicator(color = Amber500)
            }
        }
        composable("login") {
            LoginScreen(
                onCreateProfile = { username, avatarId, color, onResult ->
                    viewModel.createProfile(username, avatarId, color, onResult)
                }
            )
        }
        composable("home") {
            val userProfile = (authState as? AuthState.Authenticated)?.profile
            HomeScreen(
                userProfile = userProfile,
                onPlayOnline = {
                    viewModel.playOnline()
                    navController.navigate("game")
                },
                onPlayBot = {
                    viewModel.playBot()
                    navController.navigate("game")
                },
                onLogout = {
                    viewModel.logout()
                }
            )
        }
        composable("game") {
            GameScreen(
                viewModel = viewModel,
                onNavigateBack = { 
                    viewModel.cancelMatchmaking()
                    navController.popBackStack() 
                }
            )
        }
    }
}
