package com.keerthi.quizo

import android.os.Bundle
import androidx.activity.ComponentActivity
import androidx.activity.compose.setContent
import androidx.activity.enableEdgeToEdge
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.padding
import androidx.compose.material3.Scaffold
import androidx.compose.runtime.getValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.navigation.compose.NavHost
import androidx.navigation.compose.composable
import androidx.navigation.compose.currentBackStackEntryAsState
import androidx.navigation.compose.rememberNavController
import com.keerthi.quizo.navigation.BottomTab
import com.keerthi.quizo.navigation.Screen
import com.keerthi.quizo.screens.CategoriesScreen
import com.keerthi.quizo.screens.HomeScreen
import com.keerthi.quizo.screens.QuestionScreen
import com.keerthi.quizo.screens.QuizDetailScreen
import com.keerthi.quizo.screens.ResultScreen
import com.keerthi.quizo.screens.SettingsScreen
import com.keerthi.quizo.screens.SplashScreen
import com.keerthi.quizo.screens.StatisticsScreen
import com.keerthi.quizo.ui.components.BottomNavBar
import com.keerthi.quizo.ui.theme.QuizoTheme
import dagger.hilt.android.AndroidEntryPoint

@AndroidEntryPoint
class MainActivity : ComponentActivity() {
    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        enableEdgeToEdge()
        setContent {
            QuizoTheme {
                val navController = rememberNavController()
                val navBackStackEntry by navController.currentBackStackEntryAsState()
                val currentRoute = navBackStackEntry?.destination?.route
                
                // Determine if we should show the bottom bar based on current route
                val showBottomBar = BottomTab.entries.any { it.screen.route == currentRoute }
                
                Scaffold(
                    modifier = Modifier.fillMaxSize(),
                    bottomBar = {
                        if (showBottomBar) {
                            val selectedTab = BottomTab.entries.find { it.screen.route == currentRoute } ?: BottomTab.HOME
                            Box(contentAlignment = Alignment.BottomCenter) {
                                BottomNavBar(
                                    selectedTab = selectedTab,
                                    onTabSelected = { tab ->
                                        if (currentRoute != tab.screen.route) {
                                            navController.navigate(tab.screen.route) {
                                                popUpTo(Screen.Home.route) { saveState = true }
                                                launchSingleTop = true
                                                restoreState = true
                                            }
                                        }
                                    }
                                )
                            }
                        }
                    }
                ) { innerPadding ->
                    NavHost(
                        navController = navController,
                        startDestination = Screen.Splash.route,
                        modifier = Modifier.padding(innerPadding)
                    ) {
                        composable(Screen.Splash.route) {
                            SplashScreen(onFinished = {
                                navController.navigate(Screen.Home.route) {
                                    popUpTo(Screen.Splash.route) { inclusive = true }
                                }
                            })
                        }
                        
                        composable(Screen.Home.route) {
                            HomeScreen(
                                onCategoryClick = { categoryId ->
                                    navController.navigate(Screen.QuizDetail.createRoute(categoryId))
                                },
                                onSeeAllCategories = {
                                    navController.navigate(Screen.Categories.route)
                                }
                            )
                        }

                        composable(Screen.Categories.route) {
                            CategoriesScreen(
                                onCategoryClick = { categoryId ->
                                    navController.navigate(Screen.QuizDetail.createRoute(categoryId))
                                },
                                onBackClick = { navController.popBackStack() }
                            )
                        }

                        composable(Screen.Statistics.route) {
                            StatisticsScreen()
                        }

                        composable(Screen.Settings.route) {
                            SettingsScreen()
                        }

                        composable(Screen.QuizDetail.route) { backStackEntry ->
                            val categoryId = backStackEntry.arguments?.getString("categoryId") ?: return@composable
                            QuizDetailScreen(
                                categoryId = categoryId,
                                onBackClick = { navController.popBackStack() },
                                onStartQuiz = { id ->
                                    navController.navigate(Screen.Question.createRoute(id))
                                }
                            )
                        }

                        composable(Screen.Question.route) { backStackEntry ->
                            val categoryId = backStackEntry.arguments?.getString("categoryId") ?: return@composable
                            QuestionScreen(
                                categoryId = categoryId,
                                onBackClick = { navController.popBackStack() },
                                onQuizFinished = { id ->
                                    navController.navigate(Screen.Result.createRoute(id)) {
                                        popUpTo(Screen.Question.route) { inclusive = true }
                                    }
                                }
                            )
                        }

                        composable(Screen.Result.route) { backStackEntry ->
                            val categoryId = backStackEntry.arguments?.getString("categoryId") ?: return@composable
                            ResultScreen(
                                onHomeClick = {
                                    navController.navigate(Screen.Home.route) {
                                        popUpTo(Screen.Home.route) { inclusive = true }
                                    }
                                },
                                onReplayClick = {
                                    navController.navigate(Screen.Question.createRoute(categoryId)) {
                                        popUpTo(Screen.Result.route) { inclusive = true }
                                    }
                                }
                            )
                        }
                    }
                }
            }
        }
    }
}
