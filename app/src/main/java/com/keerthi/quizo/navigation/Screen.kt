package com.keerthi.quizo.navigation

sealed class Screen(val route: String) {
    data object Splash : Screen("splash")
    data object Onboarding : Screen("onboarding")
    data object Home : Screen("home")
    data object Categories : Screen("categories")
    data object Statistics : Screen("statistics")
    data object Settings : Screen("settings")

    data object QuizDetail : Screen("quiz_detail/{categoryId}") {
        fun createRoute(categoryId: String) = "quiz_detail/$categoryId"
    }

    data object Question : Screen("question/{categoryId}") {
        fun createRoute(categoryId: String) = "question/$categoryId"
    }

    data object Result : Screen("result/{categoryId}") {
        fun createRoute(categoryId: String) = "result/$categoryId"
    }
}

/** Bottom navigation destinations shown as the persistent tab bar. */
enum class BottomTab(val screen: Screen, val label: String) {
    HOME(Screen.Home, "Home"),
    CATEGORIES(Screen.Categories, "Categories"),
    STATISTICS(Screen.Statistics, "Statistics"),
    SETTINGS(Screen.Settings, "Settings"),
}