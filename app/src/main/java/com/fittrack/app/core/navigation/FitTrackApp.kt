package com.fittrack.app.core.navigation

import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.padding
import androidx.compose.material3.Icon
import androidx.compose.material3.NavigationBar
import androidx.compose.material3.NavigationBarItem
import androidx.compose.material3.Scaffold
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.res.painterResource
import androidx.compose.ui.res.stringResource
import androidx.navigation.compose.NavHost
import androidx.navigation.compose.composable
import androidx.navigation.compose.currentBackStackEntryAsState
import androidx.navigation.compose.rememberNavController
import com.fittrack.app.R
import com.fittrack.app.feature.dashboard.DashboardScreen
import com.fittrack.app.domain.repository.WorkoutRepository
import com.fittrack.app.feature.workout.workoutGraph

@Composable
internal fun FitTrackApp(repository: () -> WorkoutRepository) {
    val controller = rememberNavController()
    val entry by controller.currentBackStackEntryAsState()
    val selected = Destination.selected(entry?.destination?.route)

    Scaffold(
        bottomBar = {
            NavigationBar {
                Destination.entries.forEach { tab ->
                    NavigationBarItem(
                        selected = selected == tab,
                        onClick = {
                            if (selected != tab) {
                                controller.navigate(tab.name) {
                                    popUpTo(Destination.Home.name)
                                    launchSingleTop = true
                                }
                            }
                        },
                        icon = { Icon(painterResource(tab.icon), contentDescription = null) },
                        label = { Text(stringResource(tab.label)) },
                    )
                }
            }
        },
    ) { padding ->
        NavHost(
            navController = controller,
            startDestination = Destination.Home.name,
            modifier = Modifier.padding(padding),
        ) {
            composable(Destination.Home.name) { DashboardScreen() }
            workoutGraph(controller, repository)
            Destination.entries.filterNot { it == Destination.Home || it == Destination.Workout }.forEach { tab ->
                composable(tab.name) {
                    Box(Modifier.fillMaxSize(), contentAlignment = Alignment.Center) {
                        Text(stringResource(R.string.destination_placeholder, stringResource(tab.label)))
                    }
                }
            }
        }
    }
}
