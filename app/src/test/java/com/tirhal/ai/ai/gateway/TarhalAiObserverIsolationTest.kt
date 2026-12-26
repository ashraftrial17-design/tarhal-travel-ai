package com.tirhal.ai.ai.gateway

import kotlin.coroutines.Continuation
import kotlin.coroutines.EmptyCoroutineContext
import kotlin.coroutines.startCoroutine
import org.junit.Assert.assertEquals
import org.junit.Test

class TarhalAiObserverIsolationTest {
    @Test
    fun observerExceptionsDoNotInterruptFallbackOrProviderExecution() {
        val skipped = FakeProvider(descriptor("primary", 1).copy(healthy = false))
        val available = FakeProvider(descriptor("secondary", 2))
        val observer = object : AiGatewayObserver {
            override fun onProviderAttempt(providerId: String, attempt: Int) {
                throw IllegalStateException("telemetry unavailable")
            }

            override fun onFallback(providerId: String, reason: AiFallbackReason) {
                throw IllegalStateException("telemetry unavailable")
            }
        }
        val request = AiGatewayRequest(
            task = AiTask.GENERAL_CHAT,
            prompt = "اختبار",
            organizationId = "11111111-1111-4111-8111-111111111111",
            branchId = "22222222-2222-4222-8222-222222222222",
            idempotencyKey = "observer-isolation"
        )

        val result = runSuspend {
            TarhalAiSmartRouter(observer).generate(
                request,
                listOf(skipped, available),
                AiRoutingPolicy()
            )
        }

        assertEquals("secondary", result.routing.providerId)
        assertEquals(AiFallbackReason.PROVIDER_UNAVAILABLE, result.routing.fallbackReason)
        assertEquals(0, skipped.calls)
        assertEquals(1, available.calls)
    }

    private fun descriptor(providerId: String, priority: Int) = AiProviderDescriptor(
        providerId = providerId,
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
