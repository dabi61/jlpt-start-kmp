package codes.jlpt.start.features.learning.presentation.reducer

import codes.jlpt.start.core.domain.mvi.Reducer
import codes.jlpt.start.features.learning.domain.model.LearningProgressEntry
import codes.jlpt.start.features.learning.domain.model.LearningProgressStatus
import codes.jlpt.start.features.learning.domain.model.LearningProgressSummary
import codes.jlpt.start.features.learning.presentation.contract.LearningResult
import codes.jlpt.start.features.learning.presentation.contract.LearningScreen
import codes.jlpt.start.features.learning.presentation.contract.LearningState

class LearningReducer : Reducer<LearningState, LearningResult> {
    override fun reduce(previous: LearningState, result: LearningResult): LearningState {
        return when (result) {
            LearningResult.ClearError -> previous.copy(error = null)

            LearningResult.LoadingHome -> previous.copy(
                loadingHome = true,
                error = null,
            )

            is LearningResult.HomeLoaded -> previous.copy(
                loadingHome = false,
                lessons = result.lessons,
                progressEntries = result.progressEntries,
                progressSummary = summarizeProgress(result.progressEntries),
                error = null,
            )

            is LearningResult.LoadingUnits -> previous.copy(
                loadingUnits = true,
                selectedLessonId = result.lessonId,
                units = emptyList(),
                error = null,
            )

            is LearningResult.UnitsLoaded -> previous.copy(
                loadingUnits = false,
                selectedLessonId = result.lessonId,
                units = result.units,
                error = null,
            )

            is LearningResult.LoadingUnitDetail -> previous.copy(
                loadingUnitDetail = true,
                screen = LearningScreen.UnitDetail,
                selectedUnit = null,
                error = null,
            )

            is LearningResult.UnitDetailLoaded -> previous.copy(
                loadingUnitDetail = false,
                screen = LearningScreen.UnitDetail,
                selectedUnit = result.unit,
                error = null,
            )

            LearningResult.SavingProgress -> previous.copy(
                savingProgress = true,
                error = null,
            )

            is LearningResult.ProgressSaved -> previous.copy(
                savingProgress = false,
                lastProgress = result.progress,
                error = null,
            )

            LearningResult.NavigateHome -> previous.copy(
                screen = LearningScreen.Home,
                loadingUnitDetail = false,
                selectedUnit = null,
                error = null,
            )

            is LearningResult.Error -> previous.copy(
                loadingHome = false,
                loadingUnits = false,
                loadingUnitDetail = false,
                savingProgress = false,
                error = result.error,
            )
        }
    }

    private fun summarizeProgress(entries: List<LearningProgressEntry>): LearningProgressSummary {
        if (entries.isEmpty()) return LearningProgressSummary()

        val completed = entries.count {
            it.status == LearningProgressStatus.Completed || it.progressPercent >= 100
        }
        val inProgress = entries.count {
            it.status == LearningProgressStatus.InProgress || it.progressPercent in 1..99
        }
        val average = (entries.sumOf { it.progressPercent } / entries.size).coerceIn(0, 100)

        return LearningProgressSummary(
            totalTrackedUnits = entries.size,
            completedUnits = completed,
            inProgressUnits = inProgress,
            averagePercent = average,
        )
    }
}
