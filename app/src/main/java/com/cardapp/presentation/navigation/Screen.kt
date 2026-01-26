package com.cardapp.presentation.navigation

sealed class Screen(val route: String) {
    data object Home : Screen("home")
    data object Scanner : Screen("scanner")
    data object Generator : Screen("generator")
    data object Settings : Screen("settings")
    data object Categories : Screen("categories")
    data object Search : Screen("search")

    data object CodeDetails : Screen("code/{codeId}") {
        fun createRoute(codeId: String) = "code/$codeId"
    }

    data object EditCode : Screen("code/{codeId}/edit") {
        fun createRoute(codeId: String) = "code/$codeId/edit"
    }

    data object FullscreenBarcode : Screen("code/{codeId}/fullscreen") {
        fun createRoute(codeId: String) = "code/$codeId/fullscreen"
    }

    companion object {
        const val CODE_ID_ARG = "codeId"
    }
}
