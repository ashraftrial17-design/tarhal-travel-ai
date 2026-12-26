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
        organizationId = "11111111-1111-4111-8111-111111111111",
        branchId = "22222222-2222-4222-8222-222222222222",
        idempotencyKey = "sensitive-route-01",
        containsSensitiveData = true,
        sensitiveDataRedacted = false
    )

    @Test
    fun clientRouterDoesNotClaimToBlockSensitiveContent() {
        val external = FakeProvider(descriptor("external", AiProviderPricing.FREE))
        val result = runSuspend {
            TarhalAiSmartRouter().generate(sensitiveRequest, listOf(external), AiRoutingPolicy())
        }
        assertEquals("external", result.routing.providerId)
        assertEquals(1, external.calls)
        // The trusted server must classify, redact, and deny unsafe content before provider execution.
    }

    @Test
    fun clientRouterCanPreferLocalProviderWithoutTreatingItAsSecurityEnforcement() {
        val local = FakeProvider(descriptor("local", AiProviderPricing.LOCAL, acceptsSensitive = false))
        val external = FakeProvider(descriptor("external", AiProviderPricing.FREE).copy(priority = 2))
        val result = runSuspend {
            TarhalAiSmartRouter().generate(sensitiveRequest, listOf(local, external), AiRoutingPolicy())
        }
        assertEquals("local", result.routing.providerId)
        assertEquals(1, local.calls)
        assertEquals(0, external.calls)
        // Local-first is only a client routing preference; server controls remain mandatory.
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
