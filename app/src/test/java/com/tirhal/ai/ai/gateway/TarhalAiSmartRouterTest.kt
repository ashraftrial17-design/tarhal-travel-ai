package com.tirhal.ai.ai.gateway

import java.util.concurrent.CancellationException
import kotlin.coroutines.Continuation
import kotlin.coroutines.EmptyCoroutineContext
import kotlin.coroutines.startCoroutine
import org.junit.Assert.assertEquals
import org.junit.Assert.assertFalse
import org.junit.Assert.assertTrue
import org.junit.Test

class TarhalAiSmartRouterTest {

    private val request = AiGatewayRequest(
        task = AiTask.GENERAL_CHAT,
        prompt = "اختبار",
        idempotencyKey = "operation-1"
    )

    @Test
    fun paidProviderIsNotSelectedWithoutExplicitProviderConsent() {
        val paid = FakeProvider(descriptor(pricing = AiProviderPricing.PAID, providerId = "paid"))
        val error = runCatching {
            runSuspend {
                TarhalAiSmartRouter().generate(
                    request,
                    listOf(paid),
                    AiRoutingPolicy(consent = AiProviderConsent(allowPaidProviders = true))
                )
            }
        }.exceptionOrNull()

        assertTrue(error is AiGatewayException.ConsentRequired)
        assertEquals(0, paid.calls)
    }

    @Test
    fun explicitlyApprovedPaidProviderCanBeSelected() {
        val paid = FakeProvider(descriptor(pricing = AiProviderPricing.PAID, providerId = "paid"))

        val result = runSuspend {
            TarhalAiSmartRouter().generate(
                request,
                listOf(paid),
                AiRoutingPolicy(
                    consent = AiProviderConsent(
                        allowPaidProviders = true,
                        approvedPaidProviderIds = setOf("paid")
                    )
                )
            )
        }

        assertEquals("paid", result.routing.providerId)
        assertEquals(1, paid.calls)
    }

    @Test
    fun routerFallsBackOnlyAfterRetryableFailure() {
        val primary = FakeProvider(descriptor(providerId = "primary", priority = 1)) {
            throw AiProviderFailure(AiFallbackReason.RATE_LIMITED)
        }
        val secondary = FakeProvider(descriptor(providerId = "secondary", priority = 2)) {
            AiProviderResponse("نجح")
        }

        val result = runSuspend {
            TarhalAiSmartRouter().generate(request, listOf(secondary, primary), AiRoutingPolicy(maxAttempts = 2))
        }

        assertEquals("secondary", result.routing.providerId)
        assertTrue(result.routing.usedFallback)
        assertEquals(AiFallbackReason.RATE_LIMITED, result.routing.fallbackReason)
        assertEquals(1, primary.calls)
        assertEquals(1, secondary.calls)
    }

    @Test
    fun nonRetryableProviderFailureDoesNotTryAnotherProvider() {
        val primary = FakeProvider(descriptor(providerId = "primary", priority = 1)) {
            throw AiProviderFailure(null)
        }
        val secondary = FakeProvider(descriptor(providerId = "secondary", priority = 2)) {
            AiProviderResponse("يجب ألا يعمل")
        }

        val error = runCatching {
            runSuspend {
                TarhalAiSmartRouter().generate(request, listOf(primary, secondary), AiRoutingPolicy(maxAttempts = 2))
            }
        }.exceptionOrNull()

        assertTrue(error is AiGatewayException.ProviderRejected)
        assertEquals(0, secondary.calls)
    }

    @Test
    fun sensitiveDataRequiresRedactionForExternalProvider() {
        val external = FakeProvider(descriptor(providerId = "external"))
        val sensitiveRequest = request.copy(containsSensitiveData = true, sensitiveDataRedacted = false)

        val error = runCatching {
            runSuspend {
                TarhalAiSmartRouter().generate(sensitiveRequest, listOf(external), AiRoutingPolicy())
            }
        }.exceptionOrNull()

        assertTrue(error is AiGatewayException.SensitiveDataBlocked)
        assertEquals(0, external.calls)
    }

    @Test
    fun attemptCountIsBoundedByPolicy() {
        val providers = (1..4).map { index ->
            FakeProvider(descriptor(providerId = "provider-$index", priority = index)) {
                throw AiProviderFailure(AiFallbackReason.PROVIDER_UNAVAILABLE)
            }
        }

        val error = runCatching {
            runSuspend {
                TarhalAiSmartRouter().generate(request, providers, AiRoutingPolicy(maxAttempts = 2))
            }
        }.exceptionOrNull()

        assertTrue(error is AiGatewayException.TemporarilyUnavailable)
        assertEquals(1, providers[0].calls)
        assertEquals(1, providers[1].calls)
        assertEquals(0, providers[2].calls)
        assertEquals(0, providers[3].calls)
    }

    @Test
    fun coroutineCancellationIsNeverConvertedIntoFallback() {
        val primary = FakeProvider(descriptor(providerId = "primary")) {
            throw CancellationException("cancelled")
        }
        val secondary = FakeProvider(descriptor(providerId = "secondary", priority = 2)) {
            AiProviderResponse("غير متوقع")
        }

        val error = runCatching {
            runSuspend {
                TarhalAiSmartRouter().generate(request, listOf(primary, secondary), AiRoutingPolicy(maxAttempts = 2))
            }
        }.exceptionOrNull()

        assertTrue(error is CancellationException)
        assertFalse(secondary.calls > 0)
    }

    @Test
    fun quotaExhaustionSelectsNextEligibleProviderAndIsReported() {
        val exhausted = FakeProvider(descriptor(providerId = "primary", priority = 1).copy(quotaAvailable = false))
        val available = FakeProvider(descriptor(providerId = "secondary", priority = 2)) {
            AiProviderResponse("تم التحويل")
        }

        val result = runSuspend {
            TarhalAiSmartRouter().generate(request, listOf(exhausted, available), AiRoutingPolicy())
        }

        assertEquals("secondary", result.routing.providerId)
        assertTrue(result.routing.usedFallback)
        assertEquals(AiFallbackReason.QUOTA_EXHAUSTED, result.routing.fallbackReason)
        assertEquals(0, exhausted.calls)
        assertEquals(1, available.calls)
    }

    @Test
    fun unhealthyPrimarySelectsNextProviderAndReportsUnavailableReason() {
        val unhealthy = FakeProvider(descriptor(providerId = "primary", priority = 1).copy(healthy = false))
        val available = FakeProvider(descriptor(providerId = "secondary", priority = 2)) {
            AiProviderResponse("تم التحويل")
        }

        val result = runSuspend {
            TarhalAiSmartRouter().generate(request, listOf(unhealthy, available), AiRoutingPolicy())
        }

        assertEquals("secondary", result.routing.providerId)
        assertTrue(result.routing.usedFallback)
        assertEquals(AiFallbackReason.PROVIDER_UNAVAILABLE, result.routing.fallbackReason)
        assertEquals(0, unhealthy.calls)
        assertEquals(1, available.calls)
    }

    @Test
    fun externalProvidersAreExcludedWhenPolicyDisallowsThem() {
        val external = FakeProvider(descriptor(providerId = "external"))
        val error = runCatching {
            runSuspend {
                TarhalAiSmartRouter().generate(
                    request,
                    listOf(external),
                    AiRoutingPolicy(allowExternalProviders = false)
                )
            }
        }.exceptionOrNull()

        assertTrue(error is AiGatewayException.NoEligibleProvider)
        assertEquals(0, external.calls)
    }

    @Test
    fun sensitiveRequestCanUseExplicitlyApprovedLocalProvider() {
        val local = FakeProvider(
            descriptor(providerId = "local", pricing = AiProviderPricing.LOCAL).copy(acceptsSensitiveData = true)
        )
        val sensitiveRequest = request.copy(containsSensitiveData = true, sensitiveDataRedacted = false)

        val result = runSuspend {
            TarhalAiSmartRouter().generate(sensitiveRequest, listOf(local), AiRoutingPolicy())
        }

        assertEquals("local", result.routing.providerId)
        assertEquals(1, local.calls)
    }

    private fun descriptor(
        providerId: String = "test",
        priority: Int = 1,
        pricing: AiProviderPricing = AiProviderPricing.FREE
    ) = AiProviderDescriptor(
        providerId = providerId,
        modelId = "test-model",
        priority = priority,
        supportedTasks = setOf(AiTask.GENERAL_CHAT),
        pricing = pricing,
        enabled = true,
        healthy = true,
        quotaAvailable = true
    )

    private class FakeProvider(
        override val descriptor: AiProviderDescriptor,
        private val action: suspend () -> AiProviderResponse = { AiProviderResponse("ok") }
    ) : AiProviderAdapter {
        var calls: Int = 0
            private set

        override suspend fun generate(request: AiGatewayRequest): AiProviderResponse {
            calls++
            return action()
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
