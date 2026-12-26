# Tarhal AI Gateway — Authorization and Durable Idempotency Design

Status: design proposal only; no database schema or production policy has been changed.
Repository: `ashraftrial17-design/tarhal-travel-ai`
Branch: `feature/tarhal-ai-gateway`

## Purpose and boundaries

This document defines the next server-side security gate for the Tarhal AI Gateway. It is a logical design for review, not SQL, a migration, a deployed configuration, or permission to modify Supabase. The existing endpoint must continue to fail closed until the organization/branch membership model and durable idempotency store are reviewed and approved.

## 1. Authorization decision

The trusted server must derive authorization from persisted membership records. It must never trust client-supplied organization IDs, branch IDs, roles, permission flags, or editable Auth user metadata.

A decision is evaluated for every request using:

- Authenticated Supabase user ID from verified user credentials.
- Requested organization and branch context resolved against server-owned membership records.
- Active organization membership and active branch membership.
- Role and explicit permission for the requested AI task.
- Organization AI policy, provider allowlist, budget/consent policy, and data-classification restrictions.
- Account/device/session restrictions where the approved policy requires them.

The client may send a requested organization/branch selector only after the API contract explicitly supports it; the server must independently resolve and validate it. A missing, ambiguous, revoked, or unavailable membership record denies execution. An authorization data-store outage returns an unavailable response, never an implicit allow.

### Suggested logical responsibilities (not table definitions)

| Responsibility | Required behavior |
|---|---|
| Organization membership | Confirms user belongs to the organization and membership is active |
| Branch membership | Confirms access to the selected branch; no inheritance unless explicitly modeled |
| Role/permission policy | Evaluates task-level permission rather than trusting a role string from the client |
| Organization AI policy | Controls enabled providers, paid-provider consent, budgets, data classes and task availability |
| Audit decision | Records actor, scope, task category, decision and reason code without raw prompts or secrets |

The final mapping must reuse the approved Tarhal organization, branch, profile and membership design. Do not create parallel or duplicate membership tables.

## 2. Durable idempotency

An idempotency key supplied by a client is only an identifier. Syntax validation alone does not prevent duplicate work, repeated provider calls, or duplicate billing.

The trusted store must enforce a unique key on the logical scope, at minimum organization + authenticated user + idempotency key. The request fingerprint must bind the key to the normalized task and request payload. Do not store raw prompts in operational logs; if a fingerprint is required, use a keyed digest generated server-side and protect the digest key as a secret.

### State machine

- `RESERVED`: a single request atomically claimed the key; concurrent duplicates cannot start another provider call.
- `IN_PROGRESS`: provider execution is underway under a bounded lease.
- `COMPLETED`: a safe result reference or encrypted result is available for replay under the same authorized scope.
- `RETRYABLE_FAILURE`: a transient failure may be retried only after the previous attempt is known to have stopped or its lease safely expires.
- `FINAL_FAILURE`: a non-retryable failure is recorded and replayed as a stable outcome.

### Required behavior

1. Atomically reserve the scoped key before provider execution.
2. Same key + same fingerprint + completed request: return the prior result without a second provider call.
3. Same key + different fingerprint: reject with a conflict; never silently reuse the key for different work.
4. Same key while in progress: return a stable in-progress response; do not start another provider call.
5. Lease expiry must not automatically imply that a paid upstream call did not happen. Reconcile provider outcome or use provider-side idempotency where supported before retrying.
6. Bound attempts and total deadline; persist attempt number and safe outcome.
7. Re-check authorization before replaying a stored result. A user whose membership was revoked must not retrieve a previous result merely by knowing its key.
8. Define retention and deletion rules for keys, fingerprints and result references. Never persist prompts or passport data in idempotency metadata by default.

## 3. Concurrency and failure safety

The reservation and uniqueness check must be atomic at the durable store, not process memory. Supabase Edge Function workers are distributed and may restart; in-memory maps, module globals, or per-worker locks are not a durable idempotency solution.

Provider invocation must happen only after successful authorization and reservation. A crash between reservation and provider invocation leaves a recoverable lease; a crash after provider invocation but before result persistence is an ambiguous outcome and must not trigger blind re-execution.

## 4. Privacy and provider routing

- Passport numbers, passport images, identity documents and equivalent sensitive travel data are blocked from external providers unless an independently implemented server-side classifier and approved redaction policy prove the payload is safe.
- Client flags such as `sensitiveDataRedacted` are advisory and cannot authorize external disclosure.
- Paid providers require explicit organization/user consent, cost policy and budget controls before routing.
- Provider failover must not bypass a denied data class, budget, consent, organization or branch policy.
- Telemetry records provider/model, task category, timing, outcome and safe reason codes; raw prompts, completions, secrets and identity data are excluded by default.

## 5. API response contract

Use stable machine-readable error codes without internal exception details:

- `UNAUTHORIZED`: missing or invalid user credentials.
- `AUTH_SERVICE_UNAVAILABLE`: Auth verification infrastructure is unavailable.
- `FORBIDDEN`: authenticated user lacks the required organization/branch/task permission.
- `IDEMPOTENCY_CONFLICT`: key was reused with a different request fingerprint.
- `REQUEST_IN_PROGRESS`: the same logical request is already being processed.
- `GATEWAY_POLICY_NOT_CONFIGURED`: required policy is absent; execution remains disabled.
- `GATEWAY_TEMPORARILY_UNAVAILABLE`: safe retry may be possible, subject to idempotency state.

All responses remain `no-store`. Do not expose membership details, provider payloads, internal errors, or whether another user's key exists.

## 6. Approval and implementation gates

Before implementing the persistence layer, review the logical design against the approved Tarhal multi-office model and approve the exact storage location, RLS/access model, retention, result storage and recovery behavior. Any SQL, migration, Supabase activation, deployment, secret configuration or paid provider enablement requires separate explicit approval.

Until those approvals and tests exist, the production entry point remains deny-by-default and no provider adapter is enabled.
