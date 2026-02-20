package codes.jlpt.start.features.content.domain.usecase

import codes.jlpt.start.core.domain.level.JlptLevel
import codes.jlpt.start.core.domain.result.DomainResult
import codes.jlpt.start.features.content.domain.model.ContentPage
import codes.jlpt.start.features.content.domain.model.GrammarContent
import codes.jlpt.start.features.content.domain.repository.ContentRepository

class GetGrammarUseCase(
    private val repository: ContentRepository,
) {
    suspend operator fun invoke(
        level: JlptLevel? = null,
        search: String? = null,
        ordering: String? = null,
        page: Int = 1,
        pageSize: Int = 20,
    ): DomainResult<ContentPage<GrammarContent>> {
        return repository.getGrammar(
            level = level,
            search = search,
            ordering = ordering,
            page = page,
            pageSize = pageSize,
        )
    }
}
