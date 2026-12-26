# Tarhal AI Gateway — Authorization, Quotas and Idempotency Data Contract

Status: design proposal only; not SQL and not deployed.
Scope: AI gateway backend support, aligned with the existing Tarhal multi-organization / multi-branch architecture.

## 1. Authorization source of truth
- Authenticate the Supabase user from the access token.
- Resolve organization membership and branch membership from trusted database records, never from request-body organization/branch/role fields.
- Enforce the existing role model (owner, manager, staff) and branch access table.
- Read authorization from server-owned profile/membership records. Never use editable `user_metadata` for access decisions.
- Every request is scoped to exactly one active organization and one permitted branch. A user with multiple memberships must explicitly select a permitted context; the server verifies it.
- AI can read only records the caller is permitted to access. AI output is advisory; any write or business operation remains a separate approved action.

## 2. Reuse before adding tables
The previously planned Tarhal architecture already includes organization, branch, profile/membership, branch-membership, and generic idempotency records. The implementation review must first determine whether the approved generic idempotency design can support AI operations. Do not create duplicate membership or idempotency tables merely for the gateway.

## 3. Proposed server-owned data sets
These are logical contracts, not approved SQL:

### Provider registry
One server-controlled record per provider/model:
- provider_id, model_id, task capabilities, pricing class, enabled state, priority
- data-handling classification, allowed data classes, region/retention review status
- secret reference name only (never the secret value)
- health state and last health observation
- quota source and quota reset window metadata

The registry is never writable by Android/Web/Windows clients.

### Organization provider policy
One policy per organization/provider (optionally branch override):
- allowed/blocked state, allowed task categories, data-classification ceiling
- paid-provider approval state and approver identity
- spending cap and currency, per-request cap, daily/monthly budget
- effective dates and policy version

A provider with paid pricing is ineligible unless the exact provider is explicitly approved and the applicable budget has remaining capacity.

### Provider usage and quota observations
Store aggregated metadata only:
- provider/model, organization, optional branch, time window
- request count, input/output usage units, estimated and reconciled cost
- quota remaining/reset timestamp where the provider exposes it
- rate-limit observations, errors and availability state

Do not store prompts, completions, passport data, access tokens or provider secrets in quota telemetry.

### AI request audit
Record request lifecycle metadata:
- request ID, user, organization, branch, task category, policy version
- selected provider/model, attempt count, fallback reason, latency, outcome
- usage and estimated/reconciled cost
- timestamps and safe error category

Do not record raw prompt or generated response by default. Apply retention, access control and export restrictions.

### Idempotency record
Reuse the approved generic idempotency store if it meets these requirements:
- uniqueness scoped to organization + user + operation + idempotency-key hash
- request fingerprint to reject key reuse with a different request
- state machine: reserved, running, succeeded, failed-retryable, failed-final
- lease/timeout recovery for abandoned in-progress requests
- concurrent duplicate requests return the same operation/result rather than bill twice
- encrypted result storage or a secure result reference with short retention
- no raw prompt or sensitive source payload stored in the idempotency record

## 4. Request execution order
1. Validate method, origin, size and request schema.
2. Authenticate the access token and load the current user.
3. Resolve organization/branch membership and role from trusted records.
4. Classify data sensitivity server-side; reject or redact protected fields before any external provider call.
5. Check provider/task compatibility, region and data-handling restrictions.
6. Check explicit provider consent and organization/user budget policy.
7. Reserve idempotency key and budget atomically before any provider request.
8. Select a provider by priority and live health/quota state.
9. Retry only typed transient failures, with bounded attempts and a total deadline.
10. Reconcile usage/cost, finalize idempotency, write privacy-safe audit metadata, and return safe routing metadata.

## 5. Failover rules
- Eligible reasons: rate limit/quota exhaustion, timeout and transient provider outage/server error.
- Never fail over on authentication, authorization, invalid request, policy denial, safety refusal or user cancellation.
- Never move to a paid provider without explicit provider-specific consent and budget.
- Never downgrade data protection or send passport/identity data to a provider that is not explicitly approved for that data class.
- When all compatible providers are unavailable, return an unavailable state and preserve the request for safe retry only when the idempotency policy permits it.
- Re-check the preferred provider after quota reset; do not create retry storms.

## 6. Operational controls
- Per-user, per-organization and per-branch request rate limits.
- Daily/monthly spending caps and per-request maximum cost.
- Global kill switch and per-provider enable/disable switch.
- Secret rotation and provider-specific credentials stored only in the server secret manager.
- Alerting for unusual usage, quota depletion, repeated failures and budget thresholds.
- Provider retention, model-training, processing-region and contractual review before activation.

## 7. Approval gates
Before creating SQL/migrations or modifying Supabase:
1. Review this logical model against the complete Tarhal database design.
2. Confirm the generic idempotency table can support the requirements or approve an extension.
3. Approve the exact schema and RLS policies.
4. Confirm the Supabase project is active and any cost implications.
5. Apply changes only after separate explicit approval, then run advisors and positive/negative authorization tests.

No SQL, migration, table, RLS policy, Supabase setting, provider secret or production deployment is included in this document.
