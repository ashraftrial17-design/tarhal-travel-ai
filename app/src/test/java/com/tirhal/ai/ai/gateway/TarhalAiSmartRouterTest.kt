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
        organizationId = "11111111-1111-4111-8111-111111111111",
        branchId = "22222222-2222-4222-8222-222222222222",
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
    fun untrustedSensitivityHintsDoNotActAsClientSecurityBoundary() {
        val external = FakeProvider(descriptor(providerId = "external"))
        val requestWithUntrustedHint = request.copy(containsSensitiveData = true, sensitiveDataRedacted = false)

        val result = runSuspend {
            TarhalAiSmartRouter().generate(requestWithUntrustedHint, listOf(external), AiRoutingPolicy())
        }

        assertEquals("external", result.routing.providerId)
        assertEquals(1, external.calls)
        // Production server policy must independently classify/redact and deny unsafe content.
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
    fun callerSensitivityFlagsDoNotOverrideClientProviderPreferences() {
        val local = FakeProvider(descriptor(providerId = "local", pricing = AiProviderPricing.LOCAL))
        val external = FakeProvider(descriptor(providerId = "external", priority = 2))
        val sensitiveRequest = request.copy(containsSensitiveData = true, sensitiveDataRedacted = false)

        val result = runSuspend {
            TarhalAiSmartRouter().generate(sensitiveRequest, listOf(local, external), AiRoutingPolicy())
        }

        assertEquals("local", result.routing.providerId)
        assertEquals(1, local.calls)
        assertEquals(0, external.calls)
        // Local-first is a client preference, not a server-enforced security guarantee.
    }

    @Test
    fun disabledProviderIsNeverCalled() {
        val disabled = FakeProvider(descriptor(providerId = "disabled").copy(enabled = false))
        val error = runCatching {
            runSuspend { TarhalAiSmartRouter().generate(request, listOf(disabled), AiRoutingPolicy()) }
        }.exceptionOrNull()

        assertTrue(error is AiGatewayException.NoEligibleProvider)
        assertEquals(0, disabled.calls)
    }

    @Test
    fun providerWithoutRequestedTaskIsNeverCalled() {
        val analysisOnly = FakeProvider(
            descriptor(providerId = "analysis").copy(supportedTasks = setOf(AiTask.DATA_ANALYSIS))
        )
        val error = runCatching {
            runSuspend { TarhalAiSmartRouter().generate(request, listOf(analysisOnly), AiRoutingPolicy()) }
        }.exceptionOrNull()

        assertTrue(error is AiGatewayException.NoEligibleProvider)
        assertEquals(0, analysisOnly.calls)
    }

    @Test
    fun invalidRequestIsRejectedBeforeCallingAnyProvider() {
        val provider = FakeProvider(descriptor())
        val invalid = request.copy(prompt = "   ")

        val error = runCatching {
            runSuspend { TarhalAiSmartRouter().generate(invalid, listOf(provider), AiRoutingPolicy()) }
        }.exceptionOrNull()

        assertTrue(error is AiGatewayException.InvalidRequest)
        assertEquals(0, provider.calls)
    }

    @Test
    fun observerReceivesAttemptAndFallbackEvents() {
        val observer = RecordingObserver()
        val exhausted = FakeProvider(descriptor(providerId = "primary").copy(quotaAvailable = false))
        val available = FakeProvider(descriptor(providerId = "secondary", priority = 2))

        runSuspend {
            TarhalAiSmartRouter(observer).generate(request, listOf(exhausted, available), AiRoutingPolicy())
        }

        assertEquals(listOf("primary:QUOTA_EXHAUSTED"), observer.fallbacks)
        assertEquals(listOf("secondary:1"), observer.attempts)
    }

    @Test
    fun providerPriorityIsDeterministicRegardlessOfInputOrder() {
        val lowerPriority = FakeProvider(descriptor(providerId = "later", priority = 20))
        val higherPriority = FakeProvider(descriptor(providerId = "first", priority = 1))

        val result = runSuspend {
            TarhalAiSmartRouter().generate(
                request,
                listOf(lowerPriority, higherPriority),
                AiRoutingPolicy()
            )
        }

        assertEquals("first", result.routing.providerId)
        assertEquals(1, higherPriority.calls)
        assertEquals(0, lowerPriority.calls)
    }

    @Test
    fun unknownProviderExceptionDoesNotTriggerFallback() {
        val broken = FakeProvider(descriptor(providerId = "broken")) {
            throw IllegalStateException("internal failure")
        }
        val secondary = FakeProvider(descriptor(providerId = "secondary", priority = 2))

        val error = runCatching {
            runSuspend {
                TarhalAiSmartRouter().generate(
                    request,
                    listOf(broken, secondary),
                    AiRoutingPolicy(maxAttempts = 2)
                )
            }
        }.exceptionOrNull()

        assertTrue(error is AiGatewayException.TemporarilyUnavailable)
        assertEquals(1, broken.calls)
        assertEquals(0, secondary.calls)
    }

    @Test
    fun noHealthyOrQuotaAvailableProviderReturnsUnavailableWithoutCalls() {
        val unhealthy = FakeProvider(descriptor(providerId = "unhealthy").copy(healthy = false))
        val exhausted = FakeProvider(
            descriptor(providerId = "exhausted", priority = 2).copy(quotaAvailable = false)
        )

        val error = runCatching {
            runSuspend {
                TarhalAiSmartRouter().generate(
                    request,
                    listOf(unhealthy, exhausted),
                    AiRoutingPolicy()
                )
            }
        }.exceptionOrNull()

        assertTrue(error is AiGatewayException.TemporarilyUnavailable)
        assertEquals(0, unhealthy.calls)
        assertEquals(0, exhausted.calls)
    }

    private class RecordingObserver : AiGatewayObserver {
        val attempts = mutableListOf<String>()
        val fallbacks = mutableListOf<String>()

        override fun onProviderAttempt(providerId: String, attempt: Int) {
            attempts += "$providerId:$attempt"
        }

        override fun onFallback(providerId: String, reason: AiFallbackReason) {
            fallbacks += "$providerId:$reason"
        }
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
