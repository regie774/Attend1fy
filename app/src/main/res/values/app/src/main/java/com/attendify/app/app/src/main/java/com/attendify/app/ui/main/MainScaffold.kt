package com.attendify.app.ui.main

import androidx.compose.animation.core.tween
import androidx.compose.animation.fadeIn
import androidx.compose.animation.fadeOut
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.padding
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.automirrored.filled.Logout
import androidx.compose.material3.ExperimentalMaterial3Api
import androidx.compose.material3.Icon
import androidx.compose.material3.IconButton
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.NavigationBar
import androidx.compose.material3.NavigationBarItem
import androidx.compose.material3.NavigationRail
import androidx.compose.material3.NavigationRailItem
import androidx.compose.material3.Scaffold
import androidx.compose.material3.Text
import androidx.compose.material3.TopAppBar
import androidx.compose.material3.TopAppBarDefaults
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.ui.Modifier
import androidx.compose.ui.platform.LocalConfiguration
import androidx.navigation.NavGraph.Companion.findStartDestination
import androidx.navigation.compose.NavHost
import androidx.navigation.compose.composable
import androidx.navigation.compose.currentBackStackEntryAsState
import androidx.navigation.compose.rememberNavController
import com.attendify.app.domain.model.UserRole
import com.attendify.app.navigation.Section
import com.attendify.app.ui.dashboard.DashboardScreen

@OptIn(ExperimentalMaterial3Api::class)
@Composable
fun MainScaffold(role: UserRole, onLogout: () -> Unit) {
    val navController = rememberNavController()
    val sections = Section.forRole(role)
    val backStackEntry by navController.currentBackStackEntryAsState()
    val currentRoute = backStackEntry?.destination?.route ?: Section.DASHBOARD.route
    val currentTitle = sections.firstOrNull { it.route == currentRoute }?.title ?: "Attendify"
    val wide = LocalConfiguration.current.screenWidthDp >= 600

    fun go(section: Section) {
        navController.navigate(section.route) {
            popUpTo(navController.graph.findStartDestination().id) { saveState = true }
            launchSingleTop = true
            restoreState = true
        }
    }

    Row(Modifier.fillMaxSize()) {
        if (wide) {
            NavigationRail(containerColor = MaterialTheme.colorScheme.surface) {
                sections.forEach { s ->
                    NavigationRailItem(
                        selected = currentRoute == s.route,
                        onClick = { go(s) },
                        icon = { Icon(s.icon, contentDescription = s.title) },
                        label = { Text(s.title) }
                    )
                }
            }
        }

        Scaffold(
            modifier = Modifier.weight(1f),
            containerColor = MaterialTheme.colorScheme.background,
            topBar = {
                TopAppBar(
                    title = { Text(currentTitle) },
                    actions = {
                        IconButton(onClick = onLogout) {
                            Icon(Icons.AutoMirrored.Filled.Logout, contentDescription = "Log out")
                        }
                    },
                    colors = TopAppBarDefaults.topAppBarColors(
                        containerColor = MaterialTheme.colorScheme.surface
                    )
                )
            },
            bottomBar = {
                if (!wide) {
                    NavigationBar(containerColor = MaterialTheme.colorScheme.surface) {
                        sections.forEach { s ->
                            NavigationBarItem(
                                selected = currentRoute == s.route,
                                onClick = { go(s) },
                                icon = { Icon(s.icon, contentDescription = s.title) },
                                label = { Text(s.title) }
                            )
                        }
                    }
                }
            }
        ) { padding ->
            NavHost(
                navController = navController,
                startDestination = Section.DASHBOARD.route,
                modifier = Modifier.padding(padding),
                enterTransition = { fadeIn(tween(250)) },
                exitTransition = { fadeOut(tween(150)) },
                popEnterTransition = { fadeIn(tween(250)) },
                popExitTransition = { fadeOut(tween(150)) }
            ) {
                composable(Section.DASHBOARD.route) { DashboardScreen(role) }
                sections.filter { it != Section.DASHBOARD }.forEach { s ->
                    composable(s.route) { PlaceholderScreen(s) }
                }
            }
        }
    }
}