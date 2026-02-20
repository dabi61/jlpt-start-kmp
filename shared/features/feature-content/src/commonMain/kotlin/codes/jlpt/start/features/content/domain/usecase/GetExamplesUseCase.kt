package codes.jlpt.start.features.content.domain.usecase

import codes.jlpt.start.core.domain.result.DomainResult
import codes.jlpt.start.features.content.domain.model.ContentPage
import codes.jlpt.start.features.content.domain.model.ExampleContent
import codes.jlpt.start.features.content.domain.repository.ContentRepository

class GetExamplesUseCase(
    private val repository: ContentRepository,
) {
    suspend operator fun invoke(
        search: String? = null,
        ordering: String? = null,
        page: Int = 1,
        pageSize: Int = 20,
    ): DomainResult<ContentPage<ExampleContent>> {
        return repository.getExamples(
            search = search,
            ordering = ordering,
            page = page,
            pageSize = pageSize,
        )
    }
}
