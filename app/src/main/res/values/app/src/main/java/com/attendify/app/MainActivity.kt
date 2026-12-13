package com.attendify.app

import android.os.Bundle
import androidx.activity.ComponentActivity
import androidx.activity.compose.setContent
import androidx.activity.enableEdgeToEdge
import androidx.compose.runtime.Composable
import androidx.navigation.NavType
import androidx.navigation.compose.NavHost
import androidx.navigation.compose.composable
import androidx.navigation.compose.rememberNavController
import androidx.navigation.navArgument
import com.attendify.app.domain.model.UserRole
import com.attendify.app.ui.login.LoginScreen
import com.attendify.app.ui.main.MainScaffold
import com.attendify.app.ui.theme.AttendifyTheme

class MainActivity : ComponentActivity() {
    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        enableEdgeToEdge()
        setContent {
            AttendifyTheme { AttendifyRoot() }
        }
    }
}

@Composable
private fun AttendifyRoot() {
    val nav = rememberNavController()
    NavHost(navController = nav, startDestination = "login") {
        composable("login") {
            LoginScreen(onLoggedIn = { role ->
                nav.navigate("main/${role.name}") {
                    popUpTo("login") { inclusive = true }
                }
            })
        }
        composable(
            route = "main/{role}",
            arguments = listOf(navArgument("role") { type = NavType.StringType })
        ) { entry ->
            val role = runCatching {
                UserRole.valueOf(entry.arguments?.getString("role") ?: "")
            }.getOrDefault(UserRole.ADMIN)
            MainScaffold(role = role, onLogout = {
                nav.navigate("login") { popUpTo(0) }
            })
        }
    }
}