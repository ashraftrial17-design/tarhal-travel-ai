package com.tirhal.ai.ai.gateway

import kotlin.coroutines.Continuation
import kotlin.coroutines.EmptyCoroutineContext
import kotlin.coroutines.startCoroutine
import org.junit.Assert.assertEquals
import org.junit.Assert.assertTrue
import org.junit.Test

class TarhalAiSensitiveRoutingTest {
    private val sensitiveRequest = AiGatewayRequest(
        task = AiTask.GENERAL_CHAT,
        prompt = "نص منزوع البيانات التعريفية",
        idempotencyKey = "sensitive-route-01",
        containsSensitiveData = true,
        sensitiveDataRedacted = false
    )

    @Test
    fun localProviderMustExplicitlyDeclareSensitiveDataCapability() {
        val local = FakeProvider(descriptor("local", AiProviderPricing.LOCAL, acceptsSensitive = false))
        val error = runCatching {
            runSuspend {
                TarhalAiSmartRouter().generate(sensitiveRequest, listOf(local), AiRoutingPolicy())
            }
        }.exceptionOrNull()

        assertTrue(error is AiGatewayException.SensitiveDataBlocked)
        assertEquals(0, local.calls)
    }

    @Test
    fun approvedLocalProviderCanProcessSensitiveRequestWithoutExternalRedaction() {
        val local = FakeProvider(descriptor("local", AiProviderPricing.LOCAL, acceptsSensitive = true))

        val result = runSuspend {
            TarhalAiSmartRouter().generate(sensitiveRequest, listOf(local), AiRoutingPolicy())
        }

        assertEquals("local", result.routing.providerId)
        assertEquals(1, local.calls)
    }

    @Test
    fun redactedSensitiveRequestCanUseEligibleExternalProvider() {
        val external = FakeProvider(descriptor("external", AiProviderPricing.FREE).copy())
        val redacted = sensitiveRequest.copy(sensitiveDataRedacted = true)

        val result = runSuspend {
            TarhalAiSmartRouter().generate(redacted, listOf(external), AiRoutingPolicy())
        }

        assertEquals("external", result.routing.providerId)
        assertEquals(1, external.calls)
    }

    private fun descriptor(
        id: String,
        pricing: AiProviderPricing,
        acceptsSensitive: Boolean = false
    ) = AiProviderDescriptor(
        providerId = id,
        modelId = "test-model",
        priority = 1,
        supportedTasks = setOf(AiTask.GENERAL_CHAT),
        pricing = pricing,
        enabled = true,
        healthy = true,
        quotaAvailable = true,
        acceptsSensitiveData = acceptsSensitive
    )

    private class FakeProvider(
        override val descriptor: AiProviderDescriptor
    ) : AiProviderAdapter {
        var calls = 0
        override suspend fun generate(request: AiGatewayRequest): AiProviderResponse {
            calls++
            return AiProviderResponse("نجح")
        }
    }

    private fun <T> runSuspend(block: suspend () -> T): T {
        var outcome: Result<T>? = null
        block.startCoroutine(object : Continuation<T> {
            override val context = EmptyCoroutineContext
            override fun resumeWith(result: Result<T>) {
                outcome = result
            }
        })
        return checkNotNull(outcome).getOrThrow()
    }
}
