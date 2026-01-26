package com.cardapp.presentation

import android.os.Bundle
import androidx.activity.ComponentActivity
import androidx.activity.compose.setContent
import androidx.activity.enableEdgeToEdge
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.padding
import androidx.compose.material3.Icon
import androidx.compose.material3.NavigationBar
import androidx.compose.material3.NavigationBarItem
import androidx.compose.material3.Scaffold
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.getValue
import androidx.compose.ui.Modifier
import androidx.lifecycle.lifecycleScope
import androidx.navigation.NavDestination.Companion.hierarchy
import androidx.navigation.NavGraph.Companion.findStartDestination
import androidx.navigation.compose.currentBackStackEntryAsState
import androidx.navigation.compose.rememberNavController
import com.cardapp.domain.repository.CategoryRepository
import com.cardapp.presentation.navigation.BottomNavItem
import com.cardapp.presentation.navigation.NavGraph
import com.cardapp.presentation.navigation.Screen
import com.cardapp.presentation.theme.CardAppTheme
import dagger.hilt.android.AndroidEntryPoint
import kotlinx.coroutines.launch
import javax.inject.Inject

@AndroidEntryPoint
class MainActivity : ComponentActivity() {

    @Inject
    lateinit var categoryRepository: CategoryRepository

    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        enableEdgeToEdge()

        // Initialize default categories
        lifecycleScope.launch {
            categoryRepository.initializeDefaultCategories()
        }

        // Check for widget deep link
        val deepLinkCodeId = if (intent?.action == "OPEN_CODE") {
            intent.getStringExtra("codeId")
        } else null

        setContent {
            CardAppTheme {
                MainScreen(deepLinkCodeId = deepLinkCodeId)
            }
        }
    }

    override fun onNewIntent(intent: android.content.Intent) {
        super.onNewIntent(intent)
        // Handle new intent when activity is already running
        // This would require additional state management for dynamic deep links
        setIntent(intent)
    }
}

@Composable
fun MainScreen(deepLinkCodeId: String? = null) {
    val navController = rememberNavController()
    val navBackStackEntry by navController.currentBackStackEntryAsState()
    val currentDestination = navBackStackEntry?.destination

    // Handle deep link from widget
    LaunchedEffect(deepLinkCodeId) {
        deepLinkCodeId?.let { codeId ->
            navController.navigate(Screen.CodeDetails.createRoute(codeId)) {
                popUpTo(Screen.Home.route)
            }
        }
    }

    // Routes that should show the bottom navigation bar
    val bottomNavRoutes = listOf(
        Screen.Home.route,
        Screen.Scanner.route,
        Screen.Generator.route,
        Screen.Settings.route
    )

    val showBottomBar = currentDestination?.route in bottomNavRoutes

    Scaffold(
        modifier = Modifier.fillMaxSize(),
        bottomBar = {
            if (showBottomBar) {
                NavigationBar {
                    BottomNavItem.entries.forEach { item ->
                        val selected = currentDestination?.hierarchy?.any {
                            it.route == item.route
                        } == true

                        NavigationBarItem(
                            icon = {
                                Icon(
                                    imageVector = if (selected) item.selectedIcon else item.unselectedIcon,
                                    contentDescription = item.title
                                )
                            },
                            label = { Text(item.title) },
                            selected = selected,
                            onClick = {
                                navController.navigate(item.route) {
                                    popUpTo(navController.graph.findStartDestination().id) {
                                        saveState = true
                                    }
                                    launchSingleTop = true
                                    restoreState = true
                                }
                            }
                        )
                    }
                }
            }
        }
    ) { paddingValues ->
        NavGraph(
            navController = navController,
            modifier = Modifier.padding(paddingValues)
        )
    }
}
