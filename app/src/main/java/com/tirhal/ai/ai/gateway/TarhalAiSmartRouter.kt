package com.tirhal.ai.ai.gateway

import kotlin.coroutines.cancellation.CancellationException

enum class AiProviderPricing {
    FREE,
    PAID,
    LOCAL
}

data class AiProviderDescriptor(
    val providerId: String,
    val modelId: String,
    val priority: Int,
    val supportedTasks: Set<AiTask>,
    val pricing: AiProviderPricing,
    val enabled: Boolean,
    val healthy: Boolean,
    val quotaAvailable: Boolean,
    val isLocal: Boolean = pricing == AiProviderPricing.LOCAL,
    val acceptsSensitiveData: Boolean = false
)

data class AiProviderConsent(
    val allowPaidProviders: Boolean = false,
    val approvedPaidProviderIds: Set<String> = emptySet()
)

data class AiRoutingPolicy(
    val maxAttempts: Int = 2,
    val allowExternalProviders: Boolean = true,
    val consent: AiProviderConsent = AiProviderConsent()
) {
    init {
        require(maxAttempts in 1..5) { "maxAttempts must be between 1 and 5" }
    }
}

interface AiProviderAdapter {
    val descriptor: AiProviderDescriptor
    suspend fun generate(request: AiGatewayRequest): AiProviderResponse
}

data class AiProviderResponse(
    val text: String,
    val usage: AiUsage? = null
)

interface AiGatewayObserver {
    fun onProviderAttempt(providerId: String, attempt: Int) = Unit
    fun onFallback(providerId: String, reason: AiFallbackReason) = Unit
}

object NoOpAiGatewayObserver : AiGatewayObserver

/**
 * Deterministic, bounded routing policy. This is an in-process foundation only:
 * it does not perform networking, persist quotas, or hold provider credentials.
 */
class TarhalAiSmartRouter(
    private val observer: AiGatewayObserver = NoOpAiGatewayObserver
) {
    suspend fun generate(
        request: AiGatewayRequest,
        providers: List<AiProviderAdapter>,
        policy: AiRoutingPolicy
    ): AiGatewayResult {
        if (request.idempotencyKey.isBlank()) {
            throw AiGatewayException.InvalidRequest()
        }
        if (request.containsSensitiveData && !request.sensitiveDataRedacted &&
            providers.none { it.descriptor.isLocal && it.descriptor.acceptsSensitiveData }
        ) {
            throw AiGatewayException.SensitiveDataBlocked()
        }

        val candidates = providers
            .asSequence()
            .filter { isEligible(it.descriptor, request, policy) }
            .sortedWith(compareBy<AiProviderAdapter> { it.descriptor.priority }.thenBy { it.descriptor.providerId })
            .take(policy.maxAttempts)
            .toList()

        if (candidates.isEmpty()) {
            if (providers.any { it.descriptor.pricing == AiProviderPricing.PAID && it.descriptor.enabled } &&
                !policy.consent.allowPaidProviders
            ) {
                throw AiGatewayException.ConsentRequired()
            }
            throw AiGatewayException.NoEligibleProvider()
        }

        var lastRetryReason: AiFallbackReason? = null
        candidates.forEachIndexed { index, adapter ->
            val attempt = index + 1
            observer.onProviderAttempt(adapter.descriptor.providerId, attempt)
            try {
                val response = adapter.generate(request)
                return AiGatewayResult(
                    text = response.text,
                    routing = AiRoutingMetadata(
                        providerId = adapter.descriptor.providerId,
                        modelId = adapter.descriptor.modelId,
                        usedFallback = index > 0,
                        fallbackReason = if (index > 0) lastRetryReason else null,
                        usage = response.usage
                    )
                )
            } catch (cancelled: CancellationException) {
                throw cancelled
            } catch (failure: AiProviderFailure) {
                val reason = failure.retryableReason ?: throw AiGatewayException.ProviderRejected()
                lastRetryReason = reason
                if (index < candidates.lastIndex) {
                    observer.onFallback(adapter.descriptor.providerId, reason)
                }
            } catch (_: Exception) {
                // Unknown failures are not retried: avoid masking programming or policy errors.
                throw AiGatewayException.TemporarilyUnavailable()
            }
        }
        throw AiGatewayException.TemporarilyUnavailable()
    }

    private fun isEligible(
        descriptor: AiProviderDescriptor,
        request: AiGatewayRequest,
        policy: AiRoutingPolicy
    ): Boolean {
        if (!descriptor.enabled || !descriptor.healthy || !descriptor.quotaAvailable) return false
        if (request.task !in descriptor.supportedTasks) return false
        if (!descriptor.isLocal && !policy.allowExternalProviders) return false
        if (descriptor.pricing == AiProviderPricing.PAID &&
            (!policy.consent.allowPaidProviders ||
                descriptor.providerId !in policy.consent.approvedPaidProviderIds)
        ) return false
        if (request.containsSensitiveData) {
            if (descriptor.isLocal) return descriptor.acceptsSensitiveData
            return request.sensitiveDataRedacted
        }
        return true
    }
}

class AiProviderFailure(
    val retryableReason: AiFallbackReason?,
    cause: Throwable? = null
) : Exception("Provider request failed", cause)
