package codes.jlpt.start.app.navigation

import kotlinx.coroutines.flow.StateFlow

interface AppNavigator {
    val route: StateFlow<AppRoute>

    fun navigate(to: AppRoute)
    fun reset(to: AppRoute = AppRoute.Welcome)
}
