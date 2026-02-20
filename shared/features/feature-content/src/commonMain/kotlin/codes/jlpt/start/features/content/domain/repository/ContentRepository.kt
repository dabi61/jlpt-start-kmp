package codes.jlpt.start.features.content.domain.repository

import codes.jlpt.start.core.domain.level.JlptLevel
import codes.jlpt.start.core.domain.result.DomainResult
import codes.jlpt.start.features.content.domain.model.ContentPage
import codes.jlpt.start.features.content.domain.model.CoursesAvailability
import codes.jlpt.start.features.content.domain.model.ExampleContent
import codes.jlpt.start.features.content.domain.model.GrammarContent
import codes.jlpt.start.features.content.domain.model.KanjiContent
import codes.jlpt.start.features.content.domain.model.VocabularyContent

interface ContentRepository {
    suspend fun getVocabulary(
        level: JlptLevel? = null,
        search: String? = null,
        ordering: String? = null,
        page: Int = 1,
        pageSize: Int = 20,
    ): DomainResult<ContentPage<VocabularyContent>>

    suspend fun getGrammar(
        level: JlptLevel? = null,
        search: String? = null,
        ordering: String? = null,
        page: Int = 1,
        pageSize: Int = 20,
    ): DomainResult<ContentPage<GrammarContent>>

    suspend fun getKanjis(
        level: JlptLevel? = null,
        search: String? = null,
        ordering: String? = null,
        page: Int = 1,
        pageSize: Int = 20,
    ): DomainResult<ContentPage<KanjiContent>>

    suspend fun getExamples(
        search: String? = null,
        ordering: String? = null,
        page: Int = 1,
        pageSize: Int = 20,
    ): DomainResult<ContentPage<ExampleContent>>

    suspend fun getCoursesAvailability(): DomainResult<CoursesAvailability>
}
