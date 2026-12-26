package com.tirhal.ai.ai.gateway

import kotlin.coroutines.Continuation
import kotlin.coroutines.EmptyCoroutineContext
import kotlin.coroutines.startCoroutine
import org.junit.Assert.assertEquals
import org.junit.Test

class TarhalAiFallbackReasonOrderingTest {
    @Test
    fun reportsTheNearestSkippedProviderReasonWhenSeveralProvidersAreSkipped() {
        val unhealthy = FakeProvider(descriptor("primary", 1).copy(healthy = false))
        val exhausted = FakeProvider(descriptor("secondary", 2).copy(quotaAvailable = false))
        val available = FakeProvider(descriptor("tertiary", 3))

        val result = runSuspend {
            TarhalAiSmartRouter().generate(
                AiGatewayRequest(
                    task = AiTask.GENERAL_CHAT,
                    prompt = "اختبار",
                    organizationId = "11111111-1111-4111-8111-111111111111",
                    branchId = "22222222-2222-4222-8222-222222222222",
                    idempotencyKey = "fallback-order-01"
                ),
                listOf(available, exhausted, unhealthy),
                AiRoutingPolicy()
            )
        }

        assertEquals("tertiary", result.routing.providerId)
        assertEquals(AiFallbackReason.QUOTA_EXHAUSTED, result.routing.fallbackReason)
        assertEquals(0, unhealthy.calls)
        assertEquals(0, exhausted.calls)
        assertEquals(1, available.calls)
    }

    private fun descriptor(id: String, priority: Int) = AiProviderDescriptor(
        providerId = id,
        modelId = "test-model",
        priority = priority,
        supportedTasks = setOf(AiTask.GENERAL_CHAT),
        pricing = AiProviderPricing.FREE,
        enabled = true,
        healthy = true,
        quotaAvailable = true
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
