package com.example.spaced.ui.navigation

import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.padding
import androidx.compose.material3.Scaffold
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Modifier
import androidx.navigation3.runtime.entryProvider
import androidx.navigation3.ui.NavDisplay
import com.example.spaced.data.model.Task
import com.example.spaced.ui.components.navigation.TrackFab
import com.example.spaced.ui.screens.HomeScreen
import com.example.spaced.ui.screens.PomodoroScreen
import com.example.spaced.ui.screens.SettingsScreen
import com.example.spaced.ui.screens.TaskSessionScreen
import com.example.spaced.ui.screens.TrackScreen
import com.example.spaced.ui.theme.DarkThemeConfig
import java.time.LocalDate

@Composable
fun AppNavigation(
    darkThemeConfig: DarkThemeConfig,
    useDynamicColor: Boolean,
    onDarkThemeConfigChanged: (DarkThemeConfig) -> Unit,
    onDynamicColorChanged: (Boolean) -> Unit,
    modifier: Modifier = Modifier
) {
    var backStack by remember { mutableStateOf<List<Route>>(listOf(Route.Home)) }
    val currentRoute = backStack.lastOrNull()
    var selectedDate by remember { mutableStateOf(LocalDate.now()) }

    Scaffold(
        modifier = modifier,
        bottomBar = {
            if (!isOtherScreen(currentRoute)) {
                AppNavigationBar(
                    currentRoute = currentRoute?.asString() ?: Routes.HOME,
                    onItemSelected = { item ->
                        val targetRoute = when (item) {
                            BottomNavItem.Pomodoro -> Route.Pomodoro
                            BottomNavItem.Settings -> Route.Settings
                            else -> Route.Home
                        }
                        if (currentRoute != targetRoute) {
                            backStack = listOf(targetRoute)
                        }
                    }
                )
            }
        },
        floatingActionButton = {
            if (!isOtherScreen(currentRoute)) {
                TrackFab(
                    onClick = { backStack = backStack + Route.Track }
                )
            }
        }
    ) { innerPadding ->
        NavDisplay(
            backStack = backStack,
            modifier = Modifier
                .fillMaxSize()
                .padding(innerPadding),
            transitionSpec = { resolveTransition(initialState, targetState) },
            popTransitionSpec = { resolveTransition(initialState, targetState) },
            entryProvider = entryProvider {
                entry<Route.Home> {
                    HomeScreen(
                        selectedDate = selectedDate
                    )
                }
                entry<Route.Pomodoro> {
                    PomodoroScreen()
                }
                entry<Route.Settings> {
                    SettingsScreen(
                        darkThemeConfig = darkThemeConfig,
                        onDarkThemeConfigChanged = onDarkThemeConfigChanged,
                        useDynamicColor = useDynamicColor,
                        onDynamicColorChanged = onDynamicColorChanged
                    )
                }
                entry<Route.Track> {
                    TrackScreen(
                        onCloseClick = { backStack = backStack.dropLast(1) }
                    )
                }
                entry<Route.Session> { route ->
                    val task = remember(route.taskId) {
                        Task(
                            id = route.taskId,
                            title = "",
                            tag = ""
                        )
                    }
                    TaskSessionScreen(
                        task = task,
                        onCloseClick = { backStack = backStack.dropLast(1) }
                    )
                }
            }
        )
    }
}