package com.fittrack.app.feature.workout

import androidx.compose.runtime.Composable
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.getValue
import androidx.compose.runtime.remember
import androidx.lifecycle.compose.collectAsStateWithLifecycle
import androidx.lifecycle.viewmodel.compose.viewModel
import androidx.navigation.NavBackStackEntry
import androidx.navigation.NavGraphBuilder
import androidx.navigation.NavHostController
import androidx.navigation.NavType
import androidx.navigation.compose.composable
import androidx.navigation.navArgument
import androidx.navigation.navigation
import com.fittrack.app.domain.repository.WorkoutRepository

private const val ROOT = "Workout"
private const val LANDING = "$ROOT/start"
private const val ACTIVE = "$ROOT/active"
private const val HISTORY = "$ROOT/history"
private const val DETAIL = "$ROOT/detail"

internal fun NavGraphBuilder.workoutGraph(controller: NavHostController, repository: () -> WorkoutRepository) {
    @Composable
    fun shared(entry: NavBackStackEntry): WorkoutViewModel {
        val owner = remember(entry) { controller.getBackStackEntry(ROOT) }
        return viewModel(viewModelStoreOwner = owner) { WorkoutViewModel(repository()) }
    }

    navigation(startDestination = LANDING, route = ROOT) {
        composable(LANDING) { entry ->
            val model = shared(entry)
            val state by model.state.collectAsStateWithLifecycle()
            LandingScreen(
                state,
                open = { controller.navigate(ACTIVE) { launchSingleTop = true } },
                start = model::start,
                history = { controller.navigate(HISTORY) { launchSingleTop = true } },
            )
        }
        composable(ACTIVE) { entry ->
            val model = shared(entry)
            val state by model.state.collectAsStateWithLifecycle()
            LaunchedEffect(state.finishedId) {
                state.finishedId?.let { id ->
                    controller.navigate("$DETAIL/$id") { popUpTo(LANDING) }
                    model.consumed()
                }
            }
            ActiveScreen(state, model)
        }
        composable(HISTORY) {
            val model = viewModel { HistoryViewModel(repository()) }
            val state by model.state.collectAsStateWithLifecycle()
            HistoryScreen(state) { id -> controller.navigate("$DETAIL/$id") { launchSingleTop = true } }
        }
        composable("$DETAIL/{id}", arguments = listOf(navArgument("id") { type = NavType.LongType })) { entry ->
            val model = viewModel { DetailViewModel(repository(), requireNotNull(entry.arguments).getLong("id")) }
            val state by model.state.collectAsStateWithLifecycle()
            DetailScreen(state)
        }
    }
}
