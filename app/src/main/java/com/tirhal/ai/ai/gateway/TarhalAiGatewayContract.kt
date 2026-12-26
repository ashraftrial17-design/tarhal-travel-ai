package com.tirhal.ai.ai.gateway

/**
 * Transport-neutral client contract for the first-party Tarhal AI Gateway.
 *
 * Provider credentials and provider selection belong on the trusted server.
 * Android must never call a third-party model API directly or contain provider keys.
 * This contract does not imply that a backend endpoint is configured or reachable.
 */
interface TarhalAiGatewayClient {
    suspend fun generate(request: AiGatewayRequest): AiGatewayResult
}

data class AiGatewayRequest(
    val task: AiTask,
    val prompt: String,
    /** Context selectors only; the trusted gateway must validate membership and branch access. */
    val organizationId: String,
    val branchId: String,
    val conversationId: String? = null,
    /** Stable across retries of the same logical operation. */
    val idempotencyKey: String,
    /** Untrusted UI hint only; never a security decision or proof of redaction. */
    val sensitiveDataRedacted: Boolean = false,
    /** Untrusted UI hint only; the server independently classifies and enforces data policy. */
    val containsSensitiveData: Boolean = false
)

data class AiGatewayResult(
    val text: String,
    val routing: AiRoutingMetadata
)

data class AiRoutingMetadata(
    val providerId: String,
    val modelId: String,
    val usedFallback: Boolean,
    val fallbackReason: AiFallbackReason? = null,
    val usage: AiUsage? = null
)

data class AiUsage(
    val inputUnits: Long? = null,
    val outputUnits: Long? = null,
    val estimatedCostMicrosUsd: Long? = null
)

enum class AiTask {
    GENERAL_CHAT,
    DATA_ANALYSIS,
    MARKETING_COPY,
    DOCUMENT_SUMMARY,
    IMAGE_GENERATION
}

enum class AiFallbackReason {
    RATE_LIMITED,
    QUOTA_EXHAUSTED,
    PROVIDER_UNAVAILABLE,
    TIMEOUT,
    TEMPORARY_SERVER_ERROR
}

/**
 * Safe, user-displayable gateway failures. Do not surface raw provider payloads,
 * credentials, stack traces, or unfiltered upstream error messages.
 */
sealed class AiGatewayException(message: String) : Exception(message) {
    class NotConfigured : AiGatewayException("خدمة الذكاء الاصطناعي غير مهيأة بعد.")
    class NoEligibleProvider : AiGatewayException("لا يوجد مزود متاح ومتوافق مع سياسة الأمان والتكلفة.")
    class ConsentRequired : AiGatewayException("يتطلب استخدام هذا المزود موافقة مسبقة على التكلفة أو معالجة البيانات.")
    class SensitiveDataBlocked : AiGatewayException("تم إيقاف الطلب لحماية البيانات الحساسة.")
    class TemporarilyUnavailable : AiGatewayException("خدمة الذكاء الاصطناعي غير متاحة مؤقتاً.")
    class InvalidRequest : AiGatewayException("بيانات طلب الذكاء الاصطناعي غير مكتملة أو غير صالحة.")
    class ProviderRejected : AiGatewayException("رفض مزود الذكاء الاصطناعي الطلب أو تعذر تنفيذه وفق السياسة.")
}
