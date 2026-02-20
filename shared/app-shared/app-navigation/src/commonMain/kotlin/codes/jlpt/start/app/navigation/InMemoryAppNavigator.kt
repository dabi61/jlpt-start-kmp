package codes.jlpt.start.app.navigation

import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.StateFlow

class InMemoryAppNavigator(
    initialRoute: AppRoute = AppRoute.Welcome,
) : AppNavigator {
    private val state = MutableStateFlow(initialRoute)

    override val route: StateFlow<AppRoute> = state

    override fun navigate(to: AppRoute) {
        state.value = to
    }

    override fun reset(to: AppRoute) {
        state.value = to
    }
}
