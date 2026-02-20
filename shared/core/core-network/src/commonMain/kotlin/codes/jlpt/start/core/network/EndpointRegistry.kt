package codes.jlpt.start.core.network

object EndpointRegistry {
    const val register = "/api/auth/registration/"
    const val login = "/api/auth/login/"
    const val refresh = "/api/auth/token/refresh/"
    const val me = "/api/auth/user/"
    const val verifyOtp = "/api/users/verify-otp/"
    const val resendOtp = "/api/users/resend-otp/"

    const val userProfile = "/api/users/profile/"
    const val userStats = "/api/users/stats/"
    const val avatarUploadUrl = "/api/users/avatar/upload-url/"
    const val avatarConfirm = "/api/users/avatar/confirm/"
    const val avatar = "/api/users/avatar/"

    const val lessons = "/api/learning/lessons/"
    const val units = "/api/learning/units/"
    const val progress = "/api/learning/progress/"

    fun unitDetail(unitId: Long): String = "/api/learning/units/$unitId/detail/"
    fun unitAnkiNext(unitId: Long): String = "/api/learning/units/$unitId/anki/next/"
    fun unitAnkiReview(unitId: Long): String = "/api/learning/units/$unitId/anki/review/"
    fun unitAnkiStats(unitId: Long): String = "/api/learning/units/$unitId/anki/stats/"

    const val practiceAttempts = "/api/practice/attempts/"
    fun practiceAnswers(attemptId: Long): String = "/api/practice/attempts/$attemptId/answers/"
    fun practiceSubmit(attemptId: Long): String = "/api/practice/attempts/$attemptId/submit/"
    fun practiceAbandon(attemptId: Long): String = "/api/practice/attempts/$attemptId/abandon/"
    const val practiceProgress = "/api/practice/attempts/progress/"

    const val vocabulary = "/api/vocabulary/"
    const val grammar = "/api/grammar/"
    const val kanjis = "/api/kanjis/"
    const val examples = "/api/examples/"
    const val courses = "/api/courses/"
}
