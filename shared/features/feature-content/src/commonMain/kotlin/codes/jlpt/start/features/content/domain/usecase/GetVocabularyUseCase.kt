package codes.jlpt.start.features.content.domain.usecase

import codes.jlpt.start.core.domain.level.JlptLevel
import codes.jlpt.start.core.domain.result.DomainResult
import codes.jlpt.start.features.content.domain.model.ContentPage
import codes.jlpt.start.features.content.domain.model.VocabularyContent
import codes.jlpt.start.features.content.domain.repository.ContentRepository

class GetVocabularyUseCase(
    private val repository: ContentRepository,
) {
    suspend operator fun invoke(
        level: JlptLevel? = null,
        search: String? = null,
        ordering: String? = null,
        page: Int = 1,
        pageSize: Int = 20,
    ): DomainResult<ContentPage<VocabularyContent>> {
        return repository.getVocabulary(
            level = level,
            search = search,
            ordering = ordering,
            page = page,
            pageSize = pageSize,
        )
    }
}
