package codes.jlpt.start.features.learning.data.mapper

import codes.jlpt.start.features.learning.data.dto.LessonDto
import codes.jlpt.start.features.learning.data.dto.ProgressUpsertPayload
import codes.jlpt.start.features.learning.data.dto.UnitDetailItemDto
import codes.jlpt.start.features.learning.data.dto.UnitDto
import codes.jlpt.start.features.learning.domain.model.LessonSummary
import codes.jlpt.start.features.learning.domain.model.ProgressUpsertResult
import codes.jlpt.start.features.learning.domain.model.UnitDetailItem
import codes.jlpt.start.features.learning.domain.model.UnitSummary

fun LessonDto.toDomain(): LessonSummary {
    val computedPercent = if (unitCount > 0) {
        ((completedUnitCount.toDouble() / unitCount.toDouble()) * 100.0).toInt().coerceIn(0, 100)
    } else {
        0
    }

    return LessonSummary(
        id = id,
        title = title.ifBlank { "Lesson #$id" },
        description = description,
        level = level,
        totalUnits = unitCount,
        completedUnits = completedUnitCount,
        progressPercent = (progressPercent ?: computedPercent).coerceIn(0, 100),
    )
}

fun UnitDto.toDomain(): UnitSummary {
    return UnitSummary(
        id = id,
        title = title.ifBlank { name.orEmpty() }.ifBlank { "Unit #$id" },
        type = UnitTypeMapper.fromRaw(unitType),
        status = ProgressStatusMapper.fromRaw(status),
    )
}

fun UnitDetailItemDto.toDomain(): UnitDetailItem {
    return UnitDetailItem(
        id = id,
        title = title.ifBlank { "Item #$id" },
        prompt = prompt ?: question ?: title,
        answer = answer,
        meaning = meaning,
    )
}

fun ProgressUpsertPayload.toDomain(): ProgressUpsertResult {
    return ProgressUpsertResult(
        unitId = unitId,
        status = ProgressStatusMapper.fromRaw(status),
        score = score,
        created = created,
        message = message,
    )
}
