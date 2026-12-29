package org.christophertwo.notes.presentation.navigation

import androidx.compose.runtime.Composable
import androidx.navigation.NavHostController
import androidx.navigation.NavType
import androidx.navigation.compose.NavHost
import androidx.navigation.compose.composable
import androidx.navigation.navArgument
import org.christophertwo.notes.feature.notes.presentation.note.NoteRoute
import org.christophertwo.notes.feature.notes.presentation.notes.NotesRoute
import org.koin.androidx.compose.koinViewModel

@Composable
fun Navigation(
    navController: NavHostController,
    startDestination: String = NavigationRoutes.NOTES
) {
    NavHost(
        navController = navController,
        startDestination = startDestination
    ) {
        composable(NavigationRoutes.NOTES) {
            NotesRoute(
                viewModel = koinViewModel(),
                navController = navController
            )
        }
        composable(
            route = "${NavigationRoutes.NOTE}/{${NavigationRoutes.NOTE_ID_ARG}}",
            arguments = listOf(
                navArgument(NavigationRoutes.NOTE_ID_ARG) {
                    type = NavType.IntType
                }
            )
        ) {
            NoteRoute(
                viewModel = koinViewModel(),
                navController = navController
            )
        }
    }
}
