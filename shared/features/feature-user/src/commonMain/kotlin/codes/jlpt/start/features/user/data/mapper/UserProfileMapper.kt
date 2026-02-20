package codes.jlpt.start.features.user.data.mapper

import codes.jlpt.start.features.user.data.dto.AvatarInfoDto
import codes.jlpt.start.features.user.data.dto.AvatarUploadUrlDto
import codes.jlpt.start.features.user.data.dto.UserProfileDto
import codes.jlpt.start.features.user.domain.model.AvatarInfo
import codes.jlpt.start.features.user.domain.model.AvatarUploadRequest
import codes.jlpt.start.features.user.domain.model.AvatarUploadSession
import codes.jlpt.start.features.user.domain.model.UserProfile
import codes.jlpt.start.features.user.domain.model.UserProfileUpdate
import kotlinx.serialization.json.JsonObject
import kotlinx.serialization.json.JsonPrimitive
import kotlinx.serialization.json.buildJsonObject

fun UserProfileDto.toDomain(): UserProfile {
    return UserProfile(
        id = id,
        email = email,
        displayName = displayName,
        avatar = avatar,
        avatarImageId = avatarImageId,
        firstName = firstName,
        lastName = lastName,
        role = role,
        loginMethod = loginMethod,
        status = status,
        level = level,
        streak = streak,
        lastStudyDate = lastStudyDate,
        dateJoined = dateJoined,
    )
}

fun AvatarUploadUrlDto.toDomain(): AvatarUploadSession {
    return AvatarUploadSession(
        imageId = imageId,
        uploadUrl = uploadUrl,
        method = method,
        headers = headers,
        publicUrl = publicUrl,
        expiresInSeconds = expiresIn,
        maxBytes = maxBytes,
    )
}

fun AvatarInfoDto.toDomain(): AvatarInfo {
    return AvatarInfo(
        avatar = avatar,
        avatarImageId = avatarImageId,
    )
}

fun UserProfileUpdate.toPatchPayload(): JsonObject {
    return buildJsonObject {
        displayName?.let { put("display_name", JsonPrimitive(it)) }
        avatar?.let { put("avatar", JsonPrimitive(it)) }
        firstName?.let { put("first_name", JsonPrimitive(it)) }
        lastName?.let { put("last_name", JsonPrimitive(it)) }
        level?.let { put("level", JsonPrimitive(it)) }
    }
}

fun AvatarUploadRequest.toUploadUrlPayload(): JsonObject {
    return buildJsonObject {
        contentType?.let { put("content_type", JsonPrimitive(it)) }
        filename?.let { put("filename", JsonPrimitive(it)) }
    }
}

fun imageIdPayload(imageId: String): JsonObject {
    return buildJsonObject {
        put("image_id", JsonPrimitive(imageId))
    }
}
