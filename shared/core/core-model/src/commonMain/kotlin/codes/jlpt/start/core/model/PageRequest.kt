package codes.jlpt.start.core.model

data class PageRequest(
    val page: Int = 1,
    val pageSize: Int = 20,
) {
    init {
        require(page >= 1) { "page must be >= 1" }
        require(pageSize in 1..100) { "pageSize must be in 1..100" }
    }
}
