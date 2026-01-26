package com.cardapp.presentation.navigation

import androidx.compose.runtime.Composable
import androidx.compose.ui.Modifier
import androidx.navigation.NavHostController
import androidx.navigation.NavType
import androidx.navigation.compose.NavHost
import androidx.navigation.compose.composable
import androidx.navigation.navArgument
import com.cardapp.presentation.screens.categories.CategoriesScreen
import com.cardapp.presentation.screens.details.CodeDetailsScreen
import com.cardapp.presentation.screens.fullscreen.FullscreenBarcodeScreen
import com.cardapp.presentation.screens.generator.GeneratorScreen
import com.cardapp.presentation.screens.home.HomeScreen
import com.cardapp.presentation.screens.scanner.ScannerScreen
import com.cardapp.presentation.screens.search.SearchScreen
import com.cardapp.presentation.screens.settings.SettingsScreen

@Composable
fun NavGraph(
    navController: NavHostController,
    modifier: Modifier = Modifier
) {
    NavHost(
        navController = navController,
        startDestination = Screen.Home.route,
        modifier = modifier
    ) {
        composable(Screen.Home.route) {
            HomeScreen(
                onNavigateToScanner = {
                    navController.navigate(Screen.Scanner.route)
                },
                onNavigateToSearch = {
                    navController.navigate(Screen.Search.route)
                },
                onNavigateToCodeDetails = { codeId ->
                    navController.navigate(Screen.CodeDetails.createRoute(codeId))
                }
            )
        }

        composable(Screen.Scanner.route) {
            ScannerScreen(
                onNavigateBack = {
                    navController.popBackStack()
                },
                onCodeScanned = { codeId ->
                    navController.navigate(Screen.CodeDetails.createRoute(codeId)) {
                        popUpTo(Screen.Home.route)
                    }
                }
            )
        }

        composable(Screen.Generator.route) {
            GeneratorScreen(
                onNavigateBack = {
                    navController.popBackStack()
                },
                onCodeGenerated = { codeId ->
                    navController.navigate(Screen.CodeDetails.createRoute(codeId)) {
                        popUpTo(Screen.Home.route)
                    }
                }
            )
        }

        composable(Screen.Settings.route) {
            SettingsScreen(
                onNavigateBack = {
                    navController.popBackStack()
                },
                onNavigateToCategories = {
                    navController.navigate(Screen.Categories.route)
                }
            )
        }

        composable(Screen.Categories.route) {
            CategoriesScreen(
                onNavigateBack = {
                    navController.popBackStack()
                }
            )
        }

        composable(Screen.Search.route) {
            SearchScreen(
                onNavigateBack = {
                    navController.popBackStack()
                },
                onNavigateToCodeDetails = { codeId ->
                    navController.navigate(Screen.CodeDetails.createRoute(codeId))
                }
            )
        }

        composable(
            route = Screen.CodeDetails.route,
            arguments = listOf(
                navArgument(Screen.CODE_ID_ARG) { type = NavType.StringType }
            )
        ) { backStackEntry ->
            val codeId = backStackEntry.arguments?.getString(Screen.CODE_ID_ARG) ?: return@composable
            CodeDetailsScreen(
                codeId = codeId,
                onNavigateBack = {
                    navController.popBackStack()
                },
                onNavigateToFullscreen = {
                    navController.navigate(Screen.FullscreenBarcode.createRoute(codeId))
                }
            )
        }

        composable(
            route = Screen.FullscreenBarcode.route,
            arguments = listOf(
                navArgument(Screen.CODE_ID_ARG) { type = NavType.StringType }
            )
        ) { backStackEntry ->
            val codeId = backStackEntry.arguments?.getString(Screen.CODE_ID_ARG) ?: return@composable
            FullscreenBarcodeScreen(
                codeId = codeId,
                onNavigateBack = {
                    navController.popBackStack()
                }
            )
        }
    }
}
