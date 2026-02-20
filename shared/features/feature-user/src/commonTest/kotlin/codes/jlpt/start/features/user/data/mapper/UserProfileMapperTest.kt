package codes.jlpt.start.features.user.data.mapper

import codes.jlpt.start.features.user.data.dto.AvatarInfoDto
import codes.jlpt.start.features.user.data.dto.AvatarUploadUrlDto
import codes.jlpt.start.features.user.data.dto.UserProfileDto
import codes.jlpt.start.features.user.domain.model.AvatarUploadRequest
import codes.jlpt.start.features.user.domain.model.UserProfileUpdate
import kotlinx.serialization.json.JsonPrimitive
import kotlin.test.Test
import kotlin.test.assertEquals
import kotlin.test.assertNull

class UserProfileMapperTest {
    @Test
    fun userProfileDto_toDomain_mapsAllFields() {
        val dto = UserProfileDto(
            id = 9,
            email = "user@example.com",
            displayName = "Learner",
            avatar = "https://storage/avatar.png",
            avatarImageId = "avatar/u/123.png",
            firstName = "Van",
            lastName = "Nguyen",
            role = "USER",
            loginMethod = "EMAIL",
            status = "ACTIVE",
            level = "N4",
            streak = 8,
            lastStudyDate = "2026-02-20",
            dateJoined = "2026-01-01T00:00:00Z",
        )

        val domain = dto.toDomain()

        assertEquals(9L, domain.id)
        assertEquals("user@example.com", domain.email)
        assertEquals("Learner", domain.displayName)
        assertEquals("avatar/u/123.png", domain.avatarImageId)
        assertEquals("N4", domain.level)
        assertEquals(8, domain.streak)
    }

    @Test
    fun userProfileUpdate_toPatchPayload_omitsNullFields() {
        val update = UserProfileUpdate(
            displayName = "New Name",
            firstName = null,
            lastName = "Pham",
            level = "N3",
        )

        val payload = update.toPatchPayload()

        assertEquals("New Name", (payload["display_name"] as JsonPrimitive).content)
        assertEquals("Pham", (payload["last_name"] as JsonPrimitive).content)
        assertEquals("N3", (payload["level"] as JsonPrimitive).content)
        assertNull(payload["first_name"])
        assertNull(payload["avatar"])
    }

    @Test
    fun avatarMappers_mapUploadAndConfirmPayload() {
        val uploadDto = AvatarUploadUrlDto(
            imageId = "avatar/u/abc.png",
            uploadUrl = "https://upload.example.com",
            method = "PUT",
            headers = mapOf("Content-Type" to "image/png"),
            publicUrl = "https://storage/avatar/u/abc.png",
            expiresIn = 600,
            maxBytes = 5_242_880,
        )
        val confirmDto = AvatarInfoDto(
            avatar = "https://storage/avatar/u/abc.png",
            avatarImageId = "avatar/u/abc.png",
        )

        val uploadDomain = uploadDto.toDomain()
        val confirmDomain = confirmDto.toDomain()

        assertEquals("avatar/u/abc.png", uploadDomain.imageId)
        assertEquals("https://upload.example.com", uploadDomain.uploadUrl)
        assertEquals("image/png", uploadDomain.headers["Content-Type"])
        assertEquals("https://storage/avatar/u/abc.png", confirmDomain.avatar)
    }

    @Test
    fun avatarUploadRequest_toPayload_omitsNullValues() {
        val payload = AvatarUploadRequest(
            contentType = "image/png",
            filename = null,
        ).toUploadUrlPayload()

        assertEquals("image/png", (payload["content_type"] as JsonPrimitive).content)
        assertNull(payload["filename"])
    }
}
