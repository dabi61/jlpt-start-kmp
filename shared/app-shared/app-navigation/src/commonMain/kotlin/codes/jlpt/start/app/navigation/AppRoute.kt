package codes.jlpt.start.app.navigation

sealed interface AppRoute {
    data object Welcome : AppRoute
    data object Register : AppRoute
    data object VerifyOtp : AppRoute
    data object Login : AppRoute

    data object Home : AppRoute
    data class LessonDetail(val lessonId: Long) : AppRoute
    data class UnitDetail(val unitId: Long) : AppRoute
    data class AnkiReview(val unitId: Long) : AppRoute
    data object PracticeIntro : AppRoute
    data class PracticeQuestion(val attemptId: Long) : AppRoute
    data class PracticeResult(val attemptId: Long) : AppRoute
    data object Profile : AppRoute
}
