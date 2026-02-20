package codes.jlpt.start.features.user.data.mapper

import codes.jlpt.start.features.user.data.dto.UserStatsDto
import codes.jlpt.start.features.user.domain.model.UserStats

fun UserStatsDto.toDomain(): UserStats {
    return UserStats(
        level = level,
        streak = streak,
        lastStudyDate = lastStudyDate,
        displayName = displayName,
    )
}
