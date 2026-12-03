
package com.example.spaced.ui.navigation

object Routes {
    const val HOME = "home"
    const val SETTINGS = "settings"
    const val POMODORO = "pomodoro"
    const val TRACK = "track"
    const val SESSION_PATTERN = "session/{taskId}"
}

sealed interface Route {
    data object Home : Route
    data object Settings : Route
    data object Pomodoro : Route
    data object Track : Route
    data class Session(val taskId: String) : Route
}

fun Route.asString(): String = when (this) {
    Route.Home -> Routes.HOME
    Route.Settings -> Routes.SETTINGS
    Route.Pomodoro -> Routes.POMODORO
    Route.Track -> Routes.TRACK
    is Route.Session -> Routes.SESSION_PATTERN
}

fun getTabOrder(route: Any?): Int = when (route) {
    is Route.Home -> 0
    is Route.Pomodoro -> 1
    is Route.Settings -> 2
    else -> -1
}

fun isOtherScreen(route: Any?): Boolean = when (route) {
    is Route.Track, is Route.Session -> true
    else -> false
}