package codes.jlpt.start.features.learning.presentation.reducer

import codes.jlpt.start.core.domain.error.UiError
import codes.jlpt.start.features.learning.domain.model.LearningProgressStatus
import codes.jlpt.start.features.learning.domain.model.LearningProgressEntry
import codes.jlpt.start.features.learning.domain.model.LearningUnitType
import codes.jlpt.start.features.learning.domain.model.LessonSummary
import codes.jlpt.start.features.learning.domain.model.ProgressUpsertResult
import codes.jlpt.start.features.learning.domain.model.UnitDetail
import codes.jlpt.start.features.learning.domain.model.UnitDetailItem
import codes.jlpt.start.features.learning.presentation.contract.LearningResult
import codes.jlpt.start.features.learning.presentation.contract.LearningScreen
import codes.jlpt.start.features.learning.presentation.contract.LearningState
import kotlin.test.Test
import kotlin.test.assertEquals
import kotlin.test.assertFalse
import kotlin.test.assertNull

class LearningReducerTest {
    private val reducer = LearningReducer()

    @Test
    fun loadingHome_setsLoadingAndClearsError() {
        val reduced = reducer.reduce(
            LearningState(error = UiError("old error")),
            LearningResult.LoadingHome,
        )

        assertEquals(true, reduced.loadingHome)
        assertNull(reduced.error)
    }

    @Test
    fun homeLoaded_storesLessons() {
        val lessons = listOf(
            LessonSummary(
                id = 1,
                title = "Lesson 1",
                description = "desc",
                level = "N5",
                totalUnits = 10,
                completedUnits = 2,
                progressPercent = 20,
            )
        )
        val progress = listOf(
            LearningProgressEntry(
                id = 1,
                unitId = 10,
                lessonId = 1,
                progressPercent = 100,
                status = LearningProgressStatus.Completed,
                score = 100,
            )
        )

        val reduced = reducer.reduce(
            LearningState(loadingHome = true),
            LearningResult.HomeLoaded(lessons, progress),
        )

        assertFalse(reduced.loadingHome)
        assertEquals(1, reduced.lessons.size)
        assertEquals(1, reduced.progressEntries.size)
        assertEquals(100, reduced.progressSummary.averagePercent)
    }

    @Test
    fun unitDetailLoaded_switchesScreenToUnitDetail() {
        val detail = UnitDetail(
            unitId = 10,
            title = "Unit 10",
            type = LearningUnitType.Grammar,
            items = listOf(
                UnitDetailItem(
                    id = 1,
                    title = "Item",
                    prompt = "Prompt",
                    answer = "Answer",
                    meaning = "Meaning",
                )
            ),
        )

        val reduced = reducer.reduce(LearningState(), LearningResult.UnitDetailLoaded(detail))

        assertEquals(LearningScreen.UnitDetail, reduced.screen)
        assertEquals(10, reduced.selectedUnit?.unitId)
        assertFalse(reduced.loadingUnitDetail)
    }

    @Test
    fun progressSaved_setsLastProgress() {
        val progress = ProgressUpsertResult(
            unitId = 88,
            status = LearningProgressStatus.Completed,
            score = 100,
            created = false,
            message = "updated",
        )

        val reduced = reducer.reduce(LearningState(savingProgress = true), LearningResult.ProgressSaved(progress))

        assertFalse(reduced.savingProgress)
        assertEquals(88, reduced.lastProgress?.unitId)
    }
}
