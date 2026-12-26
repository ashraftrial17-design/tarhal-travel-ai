# Tarhal AI Gateway — Unified Security and Completion Specification

Status: approved documentation baseline; implementation remains gated where it requires database, project activation, secrets, provider contracts, or paid services.
Repository: `ashraftrial17-design/tarhal-travel-ai`
Branch: `feature/tarhal-ai-gateway`
Last aligned with implementation: cancellation-hardening update in PR #25 (see current branch head)

## 1. Purpose and non-negotiable boundaries

This is the single source of truth for the gateway's authorization, privacy, idempotency, quota, routing and rollout contract. It aligns the two earlier design notes and the server-status note. It is not SQL, a migration, a deployment instruction, or approval to activate Supabase or a provider.

The gateway remains deny-by-default until every required gate in section 11 is implemented and tested. Do not weaken a gate to make a demo appear functional.

- Android, Web and Windows clients call the Tarhal gateway; they never call model providers directly.
- Provider credentials stay in a server-side secret manager.
- Client-supplied organization, branch, role, provider, price, quota, policy and sensitivity claims are never trusted.
- AI reads only data the caller may access. AI suggestions do not execute business writes; execution requires a separate approved action.
- Passport numbers, passport images, identity documents and equivalent sensitive travel data are not sent to public/external models.
- No paid provider is eligible without provider-specific explicit approval and enforced budget.
- No SQL, migration, Supabase setting, secret, project activation, deployment or production data processing is authorized by this document.

## 2. Trusted identity and organization/branch authorization

1. Verify the Supabase access token with the Auth service and derive the immutable authenticated user ID.
2. Resolve the requested organization and branch against server-owned records. A client may identify a desired context, but cannot assert membership or role.
3. Verify active organization membership, active branch membership, account status, task permission and current organization AI policy on every request.
4. Reuse the approved Tarhal organization/profile/membership/branch-membership model. Do not create gateway-specific duplicate membership tables.
5. Do not use editable Auth user metadata as an authorization source.
6. If a user has multiple memberships, require an explicit context selector and verify it independently. No implicit cross-branch inheritance.
7. Missing, ambiguous, inactive or revoked membership denies the request. Authorization-store errors fail closed with a safe unavailable response, never an allow.
8. Verify ownership and organization/branch scope of any conversation ID or referenced record before reading or replaying its content.
9. Re-check authorization before returning a cached/replayed result; knowledge of an idempotency key is not permission.

Logical permission inputs: authenticated user ID, organization ID, branch ID, active membership, role/permission policy, task category, account/device/session restrictions where approved, organization AI policy and data classification.

## 3. Canonical idempotency contract

### Key scope and fingerprint

The durable uniqueness scope is:

`organization_id + authenticated_user_id + operation + idempotency_key_hash`

- `operation` is the stable gateway operation/task identifier, not a provider or model name.
- Hash the client key server-side before persistence.
- Bind the key to a normalized request fingerprint. Use a server-keyed HMAC over canonical task and request fields; never persist raw prompts in operational idempotency metadata.
- Same scope + same key hash + different fingerprint returns `IDEMPOTENCY_CONFLICT`.
- Keys from different users, organizations or operations are isolated.
- Retention is bounded and documented; key hashes and fingerprints are not permanent user identifiers.

### One canonical state machine

| State | Meaning | Permitted transition |
|---|---|---|
| `RESERVED` | Key and budget reservation claimed atomically; provider not yet confirmed started | `IN_PROGRESS`, `RETRYABLE_FAILURE`, `FINAL_FAILURE` |
| `IN_PROGRESS` | A provider attempt may be executing under a bounded lease | `COMPLETED`, `RETRYABLE_FAILURE`, `FINAL_FAILURE` |
| `COMPLETED` | Safe result or encrypted result reference committed | Terminal |
| `RETRYABLE_FAILURE` | Transient failure with a recorded safe retry decision | `RESERVED` only after reconciliation and a new bounded attempt |
| `FINAL_FAILURE` | Non-retryable outcome committed | Terminal |

No alternate state labels are to be introduced in implementation or telemetry without updating this contract.

### Duplicate and crash behavior

- Reserve the scoped key before any provider call.
- Same key + same fingerprint + COMPLETED: return the prior result only after fresh authorization.
- Same key + same fingerprint + RESERVED/IN_PROGRESS: return `REQUEST_IN_PROGRESS`; never start a parallel provider call.
- Same key + different fingerprint: return `IDEMPOTENCY_CONFLICT`.
- A process-local map or lock is not durable and is not sufficient across Edge Function workers.
- Lease expiry is not proof that the provider did not receive or execute the request. Reconcile provider status or use provider-side idempotency when available. Ambiguous outcomes must not be blindly replayed.
- Persist attempt number, lease owner/token, lease expiry, provider request reference where safe, and a stable outcome code. Do not expose these internals to clients.
- Result storage must be encrypted or referenced through a private access-controlled object. Re-authorize every replay.
- Define deletion/retention and recovery behavior before production use.

## 4. Atomic budget and idempotency reservation

The idempotency reservation and budget hold must be committed atomically in the same transactional datastore boundary.

- First authorize and evaluate policy; then atomically claim the idempotency scope and reserve a conservative cost ceiling.
- A failed uniqueness claim must not reserve budget.
- A failed budget check must not leave a usable idempotency reservation.
- Provider selection must be restricted to providers whose task, data class, consent and cost policies are already eligible.
- On completion, reconcile estimated versus actual usage and release unused reservation.
- On definite pre-call failure, release the hold safely.
- On ambiguous post-call failure, retain/reconcile the hold; do not assume zero cost.
- If the selected storage cannot provide the required atomicity, do not claim the budget/idempotency gate is complete. Design an explicit saga with durable compensations and prove its failure cases first.

## 5. Sensitive-data controls

- Classification occurs on the server before any external provider call; client flags are advisory only.
- Block passport numbers, passport images, identity documents and other protected travel data from external providers by default.
- Redaction must be deterministic, tested and fail closed. If classification is uncertain, block external routing or use an explicitly approved local-only path.
- Text pattern detection alone is not sufficient to certify an arbitrary prompt safe. Image/document upload requires its own content inspection and attachment pipeline; until implemented, reject such payloads from external AI tasks.
- Do not log prompts, completions, passport details, access tokens, secrets or raw attachments.
- Never fail over to a provider with a weaker data-protection classification.
- Provider region, retention, model-training use and subprocessors must be reviewed before activation.

## 6. Provider registry, policy and quota model

Provider registry is server-controlled and includes provider/model identity, task capabilities, pricing class, enabled state, priority, supported data classes, region/retention review, secret reference name, health and quota observation metadata. It never contains secret values and is never writable by clients.

Organization/provider policy includes allowed tasks, data-classification ceiling, provider-specific paid consent, approver, effective dates, per-request and daily/monthly budgets, currency and policy version. Branch overrides are permitted only if the approved Tarhal policy model explicitly supports them.

Quota/usage observations contain aggregate counts, usage units, estimates/reconciled cost, reset window, rate-limit observations, health and safe error categories. They exclude prompts, completions, identity data, credentials and provider secrets.

## 7. Routing and failover rules

Eligible fallback reasons: provider rate limit/quota exhaustion, timeout, transient network failure and retryable provider/server failure.

Never fallback on: authentication or authorization failure, invalid request, policy denial, safety refusal, user cancellation, budget exhaustion, or an unapproved paid-provider transition.

- Filter providers by task compatibility, health, quota, data classification, region, organization policy and consent before routing.
- Apply bounded attempts and an overall deadline; prevent loops and duplicate calls.
- Preserve a stable request ID and idempotency scope across attempts.
- Reconcile provider outcome and usage before retrying ambiguous calls.
- Record the last provider skipped before the selected provider as the initial fallback reason, then append subsequent reasons in execution order.
- Re-check the preferred provider after quota reset without creating retry storms.
- If no compatible provider remains, return a safe unavailable result; do not silently lower privacy or cost controls.

## 8. Privacy-safe audit and operational controls

Audit fields: request ID, authenticated actor, organization/branch, task category, policy version, selected provider/model, attempt count, fallback reason, latency, safe outcome code, usage/cost metadata and timestamps.

Controls: per-user/org/branch rate limits, global and per-provider kill switches, spending caps, per-request caps, secret rotation, alerts for unusual usage/quota depletion/failures/budget thresholds, bounded deadlines, retention and access review.

Do not log raw prompt/response, passport data, access tokens, provider secrets, stack traces or raw upstream errors by default.

## 9. Stable API response codes

- `UNAUTHORIZED`: missing or invalid user credentials.
- `AUTH_SERVICE_UNAVAILABLE`: Auth verification infrastructure unavailable.
- `FORBIDDEN`: authenticated user lacks organization/branch/task permission.
- `IDEMPOTENCY_CONFLICT`: key reused with a different request fingerprint.
- `REQUEST_IN_PROGRESS`: same logical operation is already being processed.
- `GATEWAY_POLICY_NOT_CONFIGURED`: required authorization or provider policy is absent.
- `GATEWAY_TEMPORARILY_UNAVAILABLE`: safe retry may be possible under the durable idempotency state.

Responses remain `no-store`, generic and free of internal policy, membership, provider and exception details.

## 10. Current implementation truth

At the baseline commit named above:

Implemented and CI-verified at the latest source-only checkpoint:
- Android-side transport-neutral gateway contract now requires organization and branch context selectors; in-process smart routing remains a client preference layer only.
- Android router ignores caller-supplied sensitivity flags as security decisions. It does not classify, redact or authorize external processing; those mandatory checks belong to the trusted server.
- Server Edge Function validates organization/branch selector UUID shape and passes them to the authorization dependency. The current production dependency still denies execution; membership and branch access are not yet resolved.
- Declared Content-Length is validated before Auth and streamed body limits remain enforced. Body reading, authentication, authorization and execution use bounded deadlines with cooperative AbortSignal propagation; the request reader is cancelled on abort. Every dependency/provider adapter must honor the supplied signal. JavaScript cannot forcibly stop a dependency that ignores cancellation.
- Deno formatting, type checks and security tests must be rerun against the current branch head after the cancellation-hardening change. Android unit tests and APK build must also be confirmed against the latest commit before claiming completion.

Not implemented:
- Real organization/branch membership authorization; the current authorization dependency denies execution.
- Durable idempotency persistence and atomic budget reservation.
- Server-side content/attachment classification and redaction suitable for external AI.
- Provider adapters, real provider credentials, quota polling and provider-side idempotency.
- Durable privacy-safe audit/usage records, production rate limits and operational alerting.
- Deployment and integration testing against an active non-production Supabase environment.

The endpoint is a secure scaffold, not a working production AI service. No provider request is enabled by this baseline.

## 11. Completion plan and approval gates

### Gate A — documentation and source-only work (no database or external service changes)
- Keep this document as the canonical contract and align the companion documents.
- Inspect the existing Tarhal schema and authorization model read-only before proposing mappings.
- Implement/test pure validation and policy logic that does not require real customer data or database writes.
- Add deterministic unit tests for request canonicalization, fingerprint mismatch, state transitions, routing policy, data-classification decisions and safe error mapping.
- Keep the production handler fail-closed until durable dependencies exist.

### Gate B — schema and storage approval
Requires a separate explicit review/approval of exact schema, RLS, transactional boundary, retention, encryption, result storage and recovery. Reuse existing Tarhal organization/membership/idempotency structures where possible; no duplicate tables by default. No SQL/migration or Supabase change before this approval.

### Gate C — Supabase project activation and deployment
The project was previously observed as INACTIVE. Confirm cost, billing implications, recovery, Auth/JWT configuration and environment separation before activation. Activation, secrets and deployment each require explicit approval.

### Gate D — provider-by-provider activation
For every provider, present pricing/quota, data retention, region, training policy, subprocessors, task support, sensitive-data restrictions and fallback behavior. Obtain explicit approval before credentials, secrets or paid use.

### Gate E — production readiness
Run integration, concurrency, duplicate request, crash/lease recovery, ambiguous provider outcome, budget reconciliation, revoked membership, cross-branch denial, sensitive-data, abuse/rate-limit, privacy and disaster-recovery tests. Verify logs and alerting contain no sensitive content. Only then propose a production rollout.

## 12. Definition of done

The gateway is not complete until all of the following are evidenced:
- Positive and negative organization/branch/task authorization tests.
- Durable idempotency concurrency tests proving one upstream execution per logical request.
- Atomic budget reservation/reconciliation tests.
- Revoked membership cannot replay prior results.
- Sensitive travel data is blocked from unapproved external providers, including attachment paths.
- Provider-specific cost/consent/data policy enforced during routing and failover.
- Quota/health/usage and audit records are durable and privacy-safe.
- Failure/timeout/ambiguous-outcome recovery tested.
- Non-production deployment and security tests pass.
- Production rollout separately approved.

No claim of completion may be based on documentation, mocks, local tests or a successful build alone.


## 13. Timeout and cancellation contract (implementation requirement)

- Every bounded gateway operation is invoked through a factory that receives an AbortSignal; passing a pre-started Promise to a timeout wrapper is prohibited because it cannot be cancelled.
- On deadline expiry, the gateway aborts the operation signal before returning the safe timeout response. A disconnected/cancelled incoming request propagates cancellation to the active dependency.
- The request-body reader registers an abort handler that calls reader.cancel(), so a stalled stream is actively closed instead of being left reading after the handler returns.
- Authentication, authorization and execution dependencies must pass the received signal to fetch, stream reads and any other cancellable downstream operation. Provider adapters must do the same for upstream requests and response-body consumption.
- AbortSignal is cooperative, not a hard process kill. A dependency that ignores the signal may continue running; such an adapter is non-compliant and must not be enabled. Tests must prove cancellation for every concrete adapter before activation.
- A timeout does not prove that an upstream provider did not receive or process a request. The durable idempotency and ambiguous-outcome reconciliation rules in sections 3 and 7 still apply; do not blindly retry an ambiguous provider attempt.
