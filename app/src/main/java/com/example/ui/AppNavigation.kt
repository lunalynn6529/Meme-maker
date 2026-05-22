package com.example.ui

import androidx.compose.runtime.Composable
import androidx.navigation.NamedNavArgument
import androidx.navigation.NavType
import androidx.navigation.compose.NavHost
import androidx.navigation.compose.composable
import androidx.navigation.compose.rememberNavController
import androidx.navigation.navArgument
import com.example.ui.editor.EditorScreen
import com.example.ui.home.HomeScreen

@Composable
fun AppNavigation() {
    val navController = rememberNavController()

    NavHost(navController = navController, startDestination = "home") {
        composable("home") {
            HomeScreen(onNavigateToEditor = { draftId ->
                if (draftId != null) {
                    navController.navigate("editor?draftId=$draftId")
                } else {
                    navController.navigate("editor")
                }
            })
        }
        composable(
            route = "editor?draftId={draftId}",
            arguments = listOf(navArgument("draftId") {
                type = NavType.StringType
                nullable = true
                defaultValue = null
            })
        ) { backStackEntry ->
            val draftIdStr = backStackEntry.arguments?.getString("draftId")
            val draftId = draftIdStr?.toIntOrNull()
            EditorScreen(
                draftId = draftId,
                onNavigateBack = { navController.popBackStack() }
            )
        }
    }
}
