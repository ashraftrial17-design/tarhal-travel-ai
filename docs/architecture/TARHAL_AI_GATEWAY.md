# Tarhal AI Gateway — Architecture and Security Contract

Status: approved implementation foundation (phases 1–2)
Repository: `ashraftrial17-design/tarhal-travel-ai`
Branch: `feature/tarhal-ai-gateway`

## Goals
- Route each AI task to an eligible provider/model using task capability, availability, quota and policy.
- Fail over only for retryable provider failures (rate limit, temporary outage, timeout), with bounded attempts and request idempotency.
- Never route to a paid provider unless the organization/user has explicitly enabled that provider and accepted its cost policy.
- Keep provider credentials exclusively in a trusted server-side secret store. No provider API key may be shipped in Android, Web, or Windows clients.
- Keep sensitive travel identity data (passport number/images and equivalent identifiers) out of public AI-provider requests. Redact/minimize before any approved external processing.
- Preserve an auditable record of provider selection, fallback reason, policy decision and usage without logging prompts or secrets by default.

## Trust boundaries
1. Android/Web/Windows clients authenticate to the Tarhal backend and call one first-party gateway endpoint over TLS.
2. The gateway authenticates the user and enforces organization, branch, role, task and data-classification policies.
3. Provider adapters execute server-side only. Secrets are read at runtime from server-side secret management; never from source control or client configuration.
4. The gateway returns the generated result plus safe routing metadata. It must not expose credentials or internal provider error payloads.

## Routing contract
- Each provider/model has declared capabilities, pricing class, enabled state, health, quota/rate-limit state, data-handling classification and priority.
- Candidate selection filters by task compatibility, security policy, user consent and budget policy before priority ranking.
- A provider's 429/rate-limit, timeout, or transient 5xx may trigger bounded failover to the next eligible candidate.
- Authentication/authorization errors, invalid requests, policy denials and content-safety denials are not blindly retried against other providers.
- Use a stable idempotency key per logical request; enforce a maximum attempt count and total deadline to prevent loops and duplicate billing.
- If no eligible provider remains, return an explicit unavailable/quota/policy response. Never silently upgrade to a paid provider or downgrade data protection.
- Re-evaluate provider eligibility after quota reset; prefer the configured primary provider when healthy.

## Initial provider candidates (not enabled by this document)
Gemini API, Groq, OpenRouter and self-hosted Ollama/LocalAI may be evaluated individually. Availability, free quotas, data retention, training use, geographic processing and terms must be checked before enabling each provider. "Free" is not assumed to mean unlimited or suitable for sensitive data.

## Usage and observability
Track provider/model, task category, timestamp, latency, token/usage counts when returned, quota/rate-limit observations, outcome, fallback reason and estimated cost. Do not store raw prompts, completions, passport data, or secrets in telemetry by default. Apply retention and access controls to operational records.

## Phase 1–2 implementation status (Android foundation)
- Added a transport-neutral gateway request/result contract with required organization/branch context selectors. The selectors are identifiers only; they do not prove membership or permission.
- Added UUID validation for organization and branch selectors at the server boundary and pass the validated context to the authorization dependency. The production dependency still denies all requests until the approved membership schema and server-side lookup are available.
- Added early declared-body-size validation before authentication, streamed-body limits, and bounded timeouts for body reading, authentication, authorization and execution.
- Added an in-process smart router with task-capability filtering, provider priority, enabled/health/quota checks, explicit paid-provider ID consent, and bounded attempts.
- Retry/failover is limited to typed retryable provider failures (rate limit, temporary unavailability, timeout, transient server error). Cancellation is propagated and unknown/non-retryable failures are not retried.
- The Android router deliberately does not use caller-supplied sensitivity flags as a security gate. Those flags are untrusted UI hints and cannot authorize, certify redaction, or block external processing. Mandatory classification, redaction and provider eligibility belong to the trusted server and remain fail-closed/not implemented.
- Added unit tests for paid-provider consent, retryable and non-retryable failures, client/server security-boundary separation, quota exhaustion, attempt bounds and coroutine cancellation.
- The current provider descriptors and quota/health flags are in-memory inputs supplied by the caller, not live provider telemetry, durable quota accounting, or a server-side registry. The Android router validates that an idempotency key is present but does not persist/deduplicate requests; durable idempotency enforcement belongs in the trusted server gateway.

## Client contract
Clients communicate only with the first-party Tarhal gateway. Client-side provider routing is prohibited because it would expose secrets and bypass centralized policy. The Android contract and router introduced in this phase are transport-neutral/in-process foundations; they do not activate network access or claim that a backend exists.

## Rollout gates
1. Implement and test the server gateway, secret storage, provider adapters and policy enforcement.
2. Complete privacy/security review and provider terms review.
3. Configure endpoint/authentication and add client network permission only when a real secured backend is available.
4. Run unit, integration, failure-injection, quota-reset, idempotency and security tests.
5. Enable providers individually after explicit cost/privacy approval.
6. No merge to `Main` without a separate user approval.

## Out of scope in phases 1–2
No database/Room/SQL/Supabase changes, no provider credentials, no direct third-party API calls from Android, no paid provider activation, no automatic sending/publication, and no merge to `Main`.
