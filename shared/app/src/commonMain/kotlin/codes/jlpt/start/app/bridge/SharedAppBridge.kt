package codes.jlpt.start.app.bridge

import codes.jlpt.start.app.SharedApp
import codes.jlpt.start.app.config.AppConfig
import codes.jlpt.start.app.di.getKoinApplication
import codes.jlpt.start.core.domain.level.JlptLevel
import codes.jlpt.start.core.domain.result.DomainResult
import codes.jlpt.start.features.auth.domain.usecase.LoginUseCase
import codes.jlpt.start.features.auth.domain.usecase.LogoutUseCase
import codes.jlpt.start.features.auth.domain.usecase.RegisterUseCase
import codes.jlpt.start.features.auth.domain.usecase.VerifyOtpUseCase
import codes.jlpt.start.features.content.domain.model.ContentPage
import codes.jlpt.start.features.content.domain.model.CoursesAvailability
import codes.jlpt.start.features.content.domain.model.ExampleContent
import codes.jlpt.start.features.content.domain.model.GrammarContent
import codes.jlpt.start.features.content.domain.model.KanjiContent
import codes.jlpt.start.features.content.domain.model.VocabularyContent
import codes.jlpt.start.features.learning.domain.model.LearningProgressEntry
import codes.jlpt.start.features.learning.domain.model.LearningProgressStatus
import codes.jlpt.start.features.learning.domain.model.LearningUnitType
import codes.jlpt.start.features.learning.domain.model.LessonSummary
import codes.jlpt.start.features.learning.domain.model.UnitDetail
import codes.jlpt.start.features.learning.domain.model.UnitSummary
import codes.jlpt.start.features.learning.domain.usecase.GetLearningProgressUseCase
import codes.jlpt.start.features.learning.domain.usecase.GetLessonUnitsUseCase
import codes.jlpt.start.features.learning.domain.usecase.GetLessonsUseCase
import codes.jlpt.start.features.learning.domain.usecase.GetUnitDetailUseCase
import codes.jlpt.start.features.learning.domain.usecase.UpsertProgressUseCase
import codes.jlpt.start.features.practice.domain.model.PracticeAnswer
import codes.jlpt.start.features.practice.domain.model.PracticeAnswerInput
import codes.jlpt.start.features.practice.domain.model.PracticeAttempt
import codes.jlpt.start.features.practice.domain.usecase.CreateOrResumePracticeAttemptUseCase
import codes.jlpt.start.features.practice.domain.usecase.SavePracticeAnswerUseCase
import codes.jlpt.start.features.practice.domain.usecase.SubmitPracticeAttemptUseCase
import codes.jlpt.start.features.user.domain.model.AvatarInfo
import codes.jlpt.start.features.user.domain.model.AvatarUploadSession
import codes.jlpt.start.features.user.domain.model.UserProfile
import codes.jlpt.start.features.user.domain.model.UserProfileUpdate
import codes.jlpt.start.features.user.domain.usecase.GetUserStatsUseCase
import kotlinx.coroutines.CoroutineScope
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.SupervisorJob
import kotlinx.coroutines.launch
import kotlinx.serialization.json.JsonArray
import kotlinx.serialization.json.JsonNull
import kotlinx.serialization.json.JsonObject
import kotlinx.serialization.json.JsonPrimitive

class SharedAppBridge {
    private val scope = CoroutineScope(SupervisorJob() + Dispatchers.Default)

    fun startProduction(isDebug: Boolean = false) {
        SharedApp.start(AppConfig.production(isDebug = isDebug))
    }

    fun stop() {
        SharedApp.stop()
    }

    fun register(email: String, password: String, displayName: String, callback: (Boolean, String) -> Unit) {
        scope.launch {
            val useCase: RegisterUseCase = getKoinApplication().koin.get()
            when (val result = useCase(email, password, displayName)) {
                is DomainResult.Success -> callback(true, result.value)
                is DomainResult.Failure -> callback(false, result.error.toString())
            }
        }
    }

    fun verifyOtp(email: String, otp: String, callback: (Boolean, String) -> Unit) {
        scope.launch {
            val useCase: VerifyOtpUseCase = getKoinApplication().koin.get()
            when (val result = useCase(email, otp)) {
                is DomainResult.Success -> callback(true, "OK")
                is DomainResult.Failure -> callback(false, result.error.toString())
            }
        }
    }

    fun login(email: String, password: String, callback: (Boolean, String) -> Unit) {
        scope.launch {
            val useCase: LoginUseCase = getKoinApplication().koin.get()
            when (val result = useCase(email, password)) {
                is DomainResult.Success -> callback(true, result.value.user.email)
                is DomainResult.Failure -> callback(false, result.error.toString())
            }
        }
    }

    fun logout(callback: (Boolean, String) -> Unit) {
        scope.launch {
            val useCase: LogoutUseCase = getKoinApplication().koin.get()
            when (val result = useCase()) {
                is DomainResult.Success -> callback(true, "OK")
                is DomainResult.Failure -> callback(false, result.error.toString())
            }
        }
    }

    fun fetchUserStats(
        callback: (Boolean, String, Int, String, String, String) -> Unit,
    ) {
        scope.launch {
            val useCase: GetUserStatsUseCase = getKoinApplication().koin.get()
            when (val result = useCase()) {
                is DomainResult.Success -> {
                    callback(
                        true,
                        result.value.level,
                        result.value.streak,
                        result.value.lastStudyDate ?: "",
                        result.value.displayName,
                        "",
                    )
                }

                is DomainResult.Failure -> callback(false, "", 0, "", "", result.error.toString())
            }
        }
    }

    fun fetchUserProfile(
        callback: (Boolean, String, String) -> Unit,
    ) {
        scope.launch {
            when (val result = SharedApp.fetchUserProfile()) {
                is DomainResult.Success -> callback(true, result.value.toJson(), "")
                is DomainResult.Failure -> callback(false, "{}", result.error.toString())
            }
        }
    }

    fun updateUserProfile(
        displayName: String?,
        firstName: String?,
        lastName: String?,
        level: String?,
        callback: (Boolean, String, String) -> Unit,
    ) {
        scope.launch {
            val payload = UserProfileUpdate(
                displayName = displayName.normalizeOptional(),
                firstName = firstName.normalizeOptional(),
                lastName = lastName.normalizeOptional(),
                level = level.normalizeOptional(),
            )
            when (val result = SharedApp.updateUserProfile(payload)) {
                is DomainResult.Success -> callback(true, result.value.toJson(), "")
                is DomainResult.Failure -> callback(false, "{}", result.error.toString())
            }
        }
    }

    fun requestAvatarUploadUrl(
        contentType: String?,
        filename: String?,
        callback: (Boolean, String, String) -> Unit,
    ) {
        scope.launch {
            when (
                val result = SharedApp.requestAvatarUploadUrl(
                    contentType = contentType.normalizeOptional(),
                    filename = filename.normalizeOptional(),
                )
            ) {
                is DomainResult.Success -> callback(true, result.value.toJson(), "")
                is DomainResult.Failure -> callback(false, "{}", result.error.toString())
            }
        }
    }

    fun confirmAvatarUpload(
        imageId: String,
        callback: (Boolean, String, String) -> Unit,
    ) {
        scope.launch {
            when (val result = SharedApp.confirmAvatarUpload(imageId = imageId)) {
                is DomainResult.Success -> callback(true, result.value.toJson(), "")
                is DomainResult.Failure -> callback(false, "{}", result.error.toString())
            }
        }
    }

    fun clearAvatar(
        callback: (Boolean, String) -> Unit,
    ) {
        scope.launch {
            when (val result = SharedApp.clearAvatar()) {
                is DomainResult.Success -> callback(true, "OK")
                is DomainResult.Failure -> callback(false, result.error.toString())
            }
        }
    }

    fun fetchVocabulary(
        levelRaw: String?,
        search: String?,
        ordering: String?,
        page: Int,
        pageSize: Int,
        callback: (Boolean, String, String) -> Unit,
    ) {
        scope.launch {
            when (
                val result = SharedApp.fetchVocabulary(
                    level = levelRaw.toJlptLevelOrNull(),
                    search = search.normalizeOptional(),
                    ordering = ordering.normalizeOptional(),
                    page = page.coerceAtLeast(1),
                    pageSize = pageSize.coerceIn(1, 100),
                )
            ) {
                is DomainResult.Success -> callback(true, result.value.toVocabularyJson(), "")
                is DomainResult.Failure -> callback(false, "{}", result.error.toString())
            }
        }
    }

    fun fetchGrammar(
        levelRaw: String?,
        search: String?,
        ordering: String?,
        page: Int,
        pageSize: Int,
        callback: (Boolean, String, String) -> Unit,
    ) {
        scope.launch {
            when (
                val result = SharedApp.fetchGrammar(
                    level = levelRaw.toJlptLevelOrNull(),
                    search = search.normalizeOptional(),
                    ordering = ordering.normalizeOptional(),
                    page = page.coerceAtLeast(1),
                    pageSize = pageSize.coerceIn(1, 100),
                )
            ) {
                is DomainResult.Success -> callback(true, result.value.toGrammarJson(), "")
                is DomainResult.Failure -> callback(false, "{}", result.error.toString())
            }
        }
    }

    fun fetchKanjis(
        levelRaw: String?,
        search: String?,
        ordering: String?,
        page: Int,
        pageSize: Int,
        callback: (Boolean, String, String) -> Unit,
    ) {
        scope.launch {
            when (
                val result = SharedApp.fetchKanjis(
                    level = levelRaw.toJlptLevelOrNull(),
                    search = search.normalizeOptional(),
                    ordering = ordering.normalizeOptional(),
                    page = page.coerceAtLeast(1),
                    pageSize = pageSize.coerceIn(1, 100),
                )
            ) {
                is DomainResult.Success -> callback(true, result.value.toKanjisJson(), "")
                is DomainResult.Failure -> callback(false, "{}", result.error.toString())
            }
        }
    }

    fun fetchExamples(
        search: String?,
        ordering: String?,
        page: Int,
        pageSize: Int,
        callback: (Boolean, String, String) -> Unit,
    ) {
        scope.launch {
            when (
                val result = SharedApp.fetchExamples(
                    search = search.normalizeOptional(),
                    ordering = ordering.normalizeOptional(),
                    page = page.coerceAtLeast(1),
                    pageSize = pageSize.coerceIn(1, 100),
                )
            ) {
                is DomainResult.Success -> callback(true, result.value.toExamplesJson(), "")
                is DomainResult.Failure -> callback(false, "{}", result.error.toString())
            }
        }
    }

    fun fetchCoursesAvailability(
        callback: (Boolean, String, String) -> Unit,
    ) {
        scope.launch {
            when (val result = SharedApp.fetchCoursesAvailability()) {
                is DomainResult.Success -> callback(true, result.value.toJson(), "")
                is DomainResult.Failure -> callback(false, "{}", result.error.toString())
            }
        }
    }

    fun fetchLearningHome(
        callback: (Boolean, Int, Int, Int, Int, String, String) -> Unit,
    ) {
        scope.launch {
            val lessonsUseCase: GetLessonsUseCase = getKoinApplication().koin.get()
            val progressUseCase: GetLearningProgressUseCase = getKoinApplication().koin.get()

            when (val lessonsResult = lessonsUseCase()) {
                is DomainResult.Success -> {
                    val progressEntries = when (val progressResult = progressUseCase()) {
                        is DomainResult.Success -> progressResult.value
                        is DomainResult.Failure -> emptyList()
                    }
                    val summary = progressEntries.summarize()

                    callback(
                        true,
                        summary.totalTrackedUnits,
                        summary.completedUnits,
                        summary.inProgressUnits,
                        summary.averagePercent,
                        lessonsResult.value.toLessonsJson(),
                        "",
                    )
                }

                is DomainResult.Failure -> {
                    callback(
                        false,
                        0,
                        0,
                        0,
                        0,
                        "[]",
                        lessonsResult.error.toString(),
                    )
                }
            }
        }
    }

    fun fetchLessonUnits(
        lessonId: Long,
        callback: (Boolean, String, String) -> Unit,
    ) {
        scope.launch {
            val useCase: GetLessonUnitsUseCase = getKoinApplication().koin.get()
            when (val result = useCase(lessonId = lessonId)) {
                is DomainResult.Success -> callback(true, result.value.toUnitsJson(), "")
                is DomainResult.Failure -> callback(false, "[]", result.error.toString())
            }
        }
    }

    fun fetchUnitDetail(
        unitId: Long,
        unitTypeRaw: String?,
        callback: (Boolean, String, String) -> Unit,
    ) {
        scope.launch {
            val useCase: GetUnitDetailUseCase = getKoinApplication().koin.get()
            when (
                val result = useCase(
                    unitId = unitId,
                    unitType = unitTypeRaw.toLearningUnitTypeOrNull(),
                )
            ) {
                is DomainResult.Success -> callback(true, result.value.toJson(), "")
                is DomainResult.Failure -> callback(false, "{}", result.error.toString())
            }
        }
    }

    fun markLearningProgressInProgress(
        unitId: Long,
        callback: (Boolean, String, Boolean) -> Unit,
    ) {
        scope.launch {
            val useCase: UpsertProgressUseCase = getKoinApplication().koin.get()
            when (
                val result = useCase(
                    unitId = unitId,
                    status = LearningProgressStatus.InProgress,
                    score = null,
                )
            ) {
                is DomainResult.Success -> callback(true, result.value.message, result.value.created)
                is DomainResult.Failure -> callback(false, result.error.toString(), false)
            }
        }
    }

    fun markLearningProgressCompleted(
        unitId: Long,
        score: Int = 100,
        callback: (Boolean, String, Boolean) -> Unit,
    ) {
        scope.launch {
            val useCase: UpsertProgressUseCase = getKoinApplication().koin.get()
            when (
                val result = useCase(
                    unitId = unitId,
                    status = LearningProgressStatus.Completed,
                    score = score,
                )
            ) {
                is DomainResult.Success -> callback(true, result.value.message, result.value.created)
                is DomainResult.Failure -> callback(false, result.error.toString(), false)
            }
        }
    }

    fun createOrResumePracticeAttempt(
        level: String,
        examId: Long,
        resume: Boolean = true,
        callback: (Boolean, String, String) -> Unit,
    ) {
        scope.launch {
            val useCase: CreateOrResumePracticeAttemptUseCase = getKoinApplication().koin.get()
            when (
                val result = useCase(
                    level = level,
                    examId = examId,
                    resume = resume,
                )
            ) {
                is DomainResult.Success -> callback(true, result.value.toJson(), "")
                is DomainResult.Failure -> callback(false, "{}", result.error.toString())
            }
        }
    }

    fun savePracticeAnswer(
        attemptId: Long,
        questionItemId: Long,
        selectedAnswer: Int,
        responseTimeMs: Long = -1L,
        callback: (Boolean, String, String) -> Unit,
    ) {
        scope.launch {
            val useCase: SavePracticeAnswerUseCase = getKoinApplication().koin.get()
            when (
                val result = useCase(
                    attemptId = attemptId,
                    answer = PracticeAnswerInput(
                        questionItemId = questionItemId,
                        selectedAnswer = selectedAnswer,
                        responseTimeMs = responseTimeMs.takeIf { it >= 0L },
                    ),
                )
            ) {
                is DomainResult.Success -> callback(true, result.value.toJson(), "")
                is DomainResult.Failure -> callback(false, "[]", result.error.toString())
            }
        }
    }

    fun submitPracticeAttempt(
        attemptId: Long,
        callback: (Boolean, String, String) -> Unit,
    ) {
        scope.launch {
            val useCase: SubmitPracticeAttemptUseCase = getKoinApplication().koin.get()
            when (val result = useCase(attemptId = attemptId)) {
                is DomainResult.Success -> callback(true, result.value.toJson(), "")
                is DomainResult.Failure -> callback(false, "{}", result.error.toString())
            }
        }
    }
}

private data class ProgressSummarySnapshot(
    val totalTrackedUnits: Int,
    val completedUnits: Int,
    val inProgressUnits: Int,
    val averagePercent: Int,
)

private fun List<LearningProgressEntry>.summarize(): ProgressSummarySnapshot {
    if (isEmpty()) {
        return ProgressSummarySnapshot(
            totalTrackedUnits = 0,
            completedUnits = 0,
            inProgressUnits = 0,
            averagePercent = 0,
        )
    }

    val completed = count { it.status == LearningProgressStatus.Completed || it.progressPercent >= 100 }
    val inProgress = count {
        it.status == LearningProgressStatus.InProgress || it.progressPercent in 1..99
    }
    val averagePercent = (sumOf { it.progressPercent } / size).coerceIn(0, 100)

    return ProgressSummarySnapshot(
        totalTrackedUnits = size,
        completedUnits = completed,
        inProgressUnits = inProgress,
        averagePercent = averagePercent,
    )
}

private fun List<LessonSummary>.toLessonsJson(): String {
    return JsonArray(
        map { lesson ->
            JsonObject(
                mapOf(
                    "id" to JsonPrimitive(lesson.id),
                    "title" to JsonPrimitive(lesson.title),
                    "level" to JsonPrimitive(lesson.level),
                    "progressPercent" to JsonPrimitive(lesson.progressPercent),
                    "completedUnits" to JsonPrimitive(lesson.completedUnits),
                    "totalUnits" to JsonPrimitive(lesson.totalUnits),
                )
            )
        }
    ).toString()
}

private fun List<UnitSummary>.toUnitsJson(): String {
    return JsonArray(
        map { unit ->
            JsonObject(
                mapOf(
                    "id" to JsonPrimitive(unit.id),
                    "title" to JsonPrimitive(unit.title),
                    "type" to JsonPrimitive(unit.type.name.lowercase()),
                    "status" to JsonPrimitive(unit.status.name.lowercase()),
                )
            )
        }
    ).toString()
}

private fun UnitDetail.toJson(): String {
    val itemArray = JsonArray(
        items.map { item ->
            JsonObject(
                mapOf(
                    "id" to JsonPrimitive(item.id),
                    "title" to JsonPrimitive(item.title),
                    "prompt" to JsonPrimitive(item.prompt),
                    "answer" to (item.answer?.let(::JsonPrimitive) ?: JsonNull),
                    "meaning" to (item.meaning?.let(::JsonPrimitive) ?: JsonNull),
                )
            )
        }
    )

    return JsonObject(
        mapOf(
            "unitId" to JsonPrimitive(unitId),
            "title" to JsonPrimitive(title),
            "type" to JsonPrimitive(type.name.lowercase()),
            "items" to itemArray,
        )
    ).toString()
}

private fun PracticeAttempt.toJson(): String {
    return JsonObject(
        mapOf(
            "id" to JsonPrimitive(id),
            "level" to JsonPrimitive(level),
            "examId" to JsonPrimitive(examId),
            "status" to JsonPrimitive(status.name.lowercase()),
            "totalItems" to JsonPrimitive(totalItems),
            "answeredItems" to JsonPrimitive(answeredItems),
            "correctItems" to JsonPrimitive(correctItems),
            "score" to (score?.let(::JsonPrimitive) ?: JsonNull),
            "durationMs" to (durationMs?.let(::JsonPrimitive) ?: JsonNull),
            "startedAt" to (startedAt?.let(::JsonPrimitive) ?: JsonNull),
            "submittedAt" to (submittedAt?.let(::JsonPrimitive) ?: JsonNull),
        )
    ).toString()
}

private fun List<PracticeAnswer>.toJson(): String {
    return JsonArray(
        map { answer ->
            JsonObject(
                mapOf(
                    "questionItemId" to JsonPrimitive(answer.questionItemId),
                    "selectedAnswer" to JsonPrimitive(answer.selectedAnswer),
                    "correctAnswer" to (answer.correctAnswer?.let(::JsonPrimitive) ?: JsonNull),
                    "isCorrect" to (answer.isCorrect?.let(::JsonPrimitive) ?: JsonNull),
                )
            )
        }
    ).toString()
}

private fun UserProfile.toJson(): String {
    return JsonObject(
        mapOf(
            "id" to JsonPrimitive(id),
            "email" to JsonPrimitive(email),
            "displayName" to JsonPrimitive(displayName),
            "avatar" to (avatar?.let(::JsonPrimitive) ?: JsonNull),
            "avatarImageId" to (avatarImageId?.let(::JsonPrimitive) ?: JsonNull),
            "firstName" to JsonPrimitive(firstName),
            "lastName" to JsonPrimitive(lastName),
            "role" to JsonPrimitive(role),
            "loginMethod" to JsonPrimitive(loginMethod),
            "status" to JsonPrimitive(status),
            "level" to JsonPrimitive(level),
            "streak" to JsonPrimitive(streak),
            "lastStudyDate" to (lastStudyDate?.let(::JsonPrimitive) ?: JsonNull),
            "dateJoined" to (dateJoined?.let(::JsonPrimitive) ?: JsonNull),
        )
    ).toString()
}

private fun AvatarUploadSession.toJson(): String {
    return JsonObject(
        mapOf(
            "imageId" to JsonPrimitive(imageId),
            "uploadUrl" to JsonPrimitive(uploadUrl),
            "method" to JsonPrimitive(method),
            "headers" to JsonObject(headers.mapValues { JsonPrimitive(it.value) }),
            "publicUrl" to (publicUrl?.let(::JsonPrimitive) ?: JsonNull),
            "expiresInSeconds" to (expiresInSeconds?.let(::JsonPrimitive) ?: JsonNull),
            "maxBytes" to (maxBytes?.let(::JsonPrimitive) ?: JsonNull),
        )
    ).toString()
}

private fun AvatarInfo.toJson(): String {
    return JsonObject(
        mapOf(
            "avatar" to (avatar?.let(::JsonPrimitive) ?: JsonNull),
            "avatarImageId" to (avatarImageId?.let(::JsonPrimitive) ?: JsonNull),
        )
    ).toString()
}

private fun CoursesAvailability.toJson(): String {
    return JsonObject(
        mapOf(
            "status" to JsonPrimitive(status.name),
            "message" to JsonPrimitive(message),
            "code" to (code?.let(::JsonPrimitive) ?: JsonNull),
        )
    ).toString()
}

private fun ContentPage<VocabularyContent>.toVocabularyJson(): String {
    return toJsonPage(
        itemsJson = JsonArray(
            items.map { item ->
                JsonObject(
                    mapOf(
                        "id" to JsonPrimitive(item.id),
                        "word" to JsonPrimitive(item.word),
                        "phonetic" to (item.phonetic?.let(::JsonPrimitive) ?: JsonNull),
                        "meaning" to (item.meaning?.let(::JsonPrimitive) ?: JsonNull),
                        "level" to JsonPrimitive(item.level.name),
                        "levelRaw" to (item.levelRaw?.let(::JsonPrimitive) ?: JsonNull),
                        "exampleCount" to JsonPrimitive(item.exampleCount),
                    )
                )
            }
        )
    )
}

private fun ContentPage<GrammarContent>.toGrammarJson(): String {
    return toJsonPage(
        itemsJson = JsonArray(
            items.map { item ->
                JsonObject(
                    mapOf(
                        "id" to JsonPrimitive(item.id),
                        "title" to JsonPrimitive(item.title),
                        "meaning" to (item.meaning?.let(::JsonPrimitive) ?: JsonNull),
                        "structure" to (item.structure?.let(::JsonPrimitive) ?: JsonNull),
                        "level" to JsonPrimitive(item.level.name),
                        "levelRaw" to (item.levelRaw?.let(::JsonPrimitive) ?: JsonNull),
                        "exampleCount" to JsonPrimitive(item.exampleCount),
                    )
                )
            }
        )
    )
}

private fun ContentPage<KanjiContent>.toKanjisJson(): String {
    return toJsonPage(
        itemsJson = JsonArray(
            items.map { item ->
                JsonObject(
                    mapOf(
                        "id" to JsonPrimitive(item.id),
                        "symbol" to JsonPrimitive(item.symbol),
                        "meaning" to (item.meaning?.let(::JsonPrimitive) ?: JsonNull),
                        "onReading" to (item.onReading?.let(::JsonPrimitive) ?: JsonNull),
                        "kunReading" to (item.kunReading?.let(::JsonPrimitive) ?: JsonNull),
                        "strokeCount" to (item.strokeCount?.let(::JsonPrimitive) ?: JsonNull),
                        "level" to JsonPrimitive(item.level.name),
                        "levelRaw" to (item.levelRaw?.let(::JsonPrimitive) ?: JsonNull),
                        "exampleCount" to JsonPrimitive(item.exampleCount),
                    )
                )
            }
        )
    )
}

private fun ContentPage<ExampleContent>.toExamplesJson(): String {
    return toJsonPage(
        itemsJson = JsonArray(
            items.map { item ->
                JsonObject(
                    mapOf(
                        "id" to JsonPrimitive(item.id),
                        "content" to JsonPrimitive(item.content),
                        "meaning" to (item.meaning?.let(::JsonPrimitive) ?: JsonNull),
                        "translation" to (item.translation?.let(::JsonPrimitive) ?: JsonNull),
                    )
                )
            }
        )
    )
}

private fun <T> ContentPage<T>.toJsonPage(itemsJson: JsonArray): String {
    return JsonObject(
        mapOf(
            "total" to JsonPrimitive(total),
            "next" to (next?.let(::JsonPrimitive) ?: JsonNull),
            "previous" to (previous?.let(::JsonPrimitive) ?: JsonNull),
            "items" to itemsJson,
        )
    ).toString()
}

private fun String?.normalizeOptional(): String? {
    return this?.trim()?.takeIf { it.isNotEmpty() }
}

private fun String?.toJlptLevelOrNull(): JlptLevel? {
    return when (this?.trim()?.uppercase()) {
        "N1", "1" -> JlptLevel.N1
        "N2", "2" -> JlptLevel.N2
        "N3", "3" -> JlptLevel.N3
        "N4", "4" -> JlptLevel.N4
        "N5", "5" -> JlptLevel.N5
        "N6", "6" -> JlptLevel.N6
        else -> null
    }
}

private fun String?.toLearningUnitTypeOrNull(): LearningUnitType? {
    return when (this?.trim()?.lowercase()) {
        "vocabulary" -> LearningUnitType.Vocabulary
        "grammar" -> LearningUnitType.Grammar
        "kanji" -> LearningUnitType.Kanji
        "reading" -> LearningUnitType.Reading
        "listening" -> LearningUnitType.Listening
        "unknown" -> LearningUnitType.Unknown
        else -> null
    }
}
