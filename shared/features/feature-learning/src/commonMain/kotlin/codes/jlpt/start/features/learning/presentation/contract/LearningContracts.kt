package codes.jlpt.start.features.learning.presentation.contract

import codes.jlpt.start.core.domain.error.UiError
import codes.jlpt.start.core.domain.mvi.MviEffect
import codes.jlpt.start.core.domain.mvi.MviIntent
import codes.jlpt.start.core.domain.mvi.MviResult
import codes.jlpt.start.core.domain.mvi.MviState
import codes.jlpt.start.features.learning.domain.model.LearningProgressStatus
import codes.jlpt.start.features.learning.domain.model.LearningProgressEntry
import codes.jlpt.start.features.learning.domain.model.LearningProgressSummary
import codes.jlpt.start.features.learning.domain.model.LearningUnitType
import codes.jlpt.start.features.learning.domain.model.LessonSummary
import codes.jlpt.start.features.learning.domain.model.ProgressUpsertResult
import codes.jlpt.start.features.learning.domain.model.UnitDetail
import codes.jlpt.start.features.learning.domain.model.UnitSummary

enum class LearningScreen {
    Home,
    UnitDetail,
}

sealed interface LearningIntent : MviIntent {
    data class LoadHome(
        val level: String? = null,
        val search: String? = null,
    ) : LearningIntent

    data class OpenLesson(val lessonId: Long) : LearningIntent

    data class OpenUnit(
        val unitId: Long,
        val unitType: LearningUnitType? = null,
    ) : LearningIntent

    data class SaveProgress(
        val unitId: Long,
        val status: LearningProgressStatus,
        val score: Int? = null,
    ) : LearningIntent

    data object BackToHome : LearningIntent
    data object ClearError : LearningIntent
}

data class LearningState(
    val screen: LearningScreen = LearningScreen.Home,
    val loadingHome: Boolean = false,
    val loadingUnits: Boolean = false,
    val loadingUnitDetail: Boolean = false,
    val savingProgress: Boolean = false,
    val lessons: List<LessonSummary> = emptyList(),
    val progressEntries: List<LearningProgressEntry> = emptyList(),
    val progressSummary: LearningProgressSummary = LearningProgressSummary(),
    val selectedLessonId: Long? = null,
    val units: List<UnitSummary> = emptyList(),
    val selectedUnit: UnitDetail? = null,
    val lastProgress: ProgressUpsertResult? = null,
    val error: UiError? = null,
) : MviState

sealed interface LearningEffect : MviEffect {
    data class ShowMessage(val text: String) : LearningEffect
    data class NavigateToUnit(val unitId: Long) : LearningEffect
    data object NavigateToHome : LearningEffect
}

sealed interface LearningResult : MviResult {
    data object LoadingHome : LearningResult
    data class HomeLoaded(
        val lessons: List<LessonSummary>,
        val progressEntries: List<LearningProgressEntry>,
    ) : LearningResult

    data class LoadingUnits(val lessonId: Long) : LearningResult
    data class UnitsLoaded(
        val lessonId: Long,
        val units: List<UnitSummary>,
    ) : LearningResult

    data class LoadingUnitDetail(val unitId: Long) : LearningResult
    data class UnitDetailLoaded(val unit: UnitDetail) : LearningResult

    data object SavingProgress : LearningResult
    data class ProgressSaved(val progress: ProgressUpsertResult) : LearningResult

    data object NavigateHome : LearningResult
    data class Error(val error: UiError) : LearningResult
    data object ClearError : LearningResult
}
