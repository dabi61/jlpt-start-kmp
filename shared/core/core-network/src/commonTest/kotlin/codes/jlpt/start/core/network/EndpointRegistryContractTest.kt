package codes.jlpt.start.core.network

import kotlin.test.Test
import kotlin.test.assertTrue

class EndpointRegistryContractTest {
    @Test
    fun authAndUserEndpoints_useApiPrefix_andTrailingSlash() {
        val endpoints = listOf(
            EndpointRegistry.register,
            EndpointRegistry.login,
            EndpointRegistry.refresh,
            EndpointRegistry.me,
            EndpointRegistry.verifyOtp,
            EndpointRegistry.resendOtp,
            EndpointRegistry.userProfile,
            EndpointRegistry.userStats,
            EndpointRegistry.avatarUploadUrl,
            EndpointRegistry.avatarConfirm,
            EndpointRegistry.avatar,
        )

        endpoints.forEach { endpoint ->
            assertTrue(endpoint.startsWith("/api/"), "Endpoint must start with /api/: $endpoint")
            assertTrue(endpoint.endsWith('/'), "Endpoint must end with '/': $endpoint")
        }
    }

    @Test
    fun dynamicEndpoints_useTrailingSlash() {
        val endpoints = listOf(
            EndpointRegistry.unitDetail(1),
            EndpointRegistry.unitAnkiNext(1),
            EndpointRegistry.unitAnkiReview(1),
            EndpointRegistry.unitAnkiStats(1),
            EndpointRegistry.practiceAnswers(1),
            EndpointRegistry.practiceSubmit(1),
            EndpointRegistry.practiceAbandon(1),
        )

        endpoints.forEach { endpoint ->
            assertTrue(endpoint.startsWith("/api/"), "Dynamic endpoint must start with /api/: $endpoint")
            assertTrue(endpoint.endsWith('/'), "Dynamic endpoint must end with '/': $endpoint")
        }
    }
}
