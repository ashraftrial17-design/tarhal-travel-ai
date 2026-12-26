# Tarhal AI Gateway — Secure Server Foundation

Status: secure implementation scaffold; not deployed and not production-ready.
Repository: `ashraftrial17-design/tarhal-travel-ai`
Branch: `feature/tarhal-ai-gateway`
Function: `tarhal-ai-gateway`

Canonical security and completion contract:
[TARHAL_AI_GATEWAY_UNIFIED_SECURITY_SPEC.md](TARHAL_AI_GATEWAY_UNIFIED_SECURITY_SPEC.md)

## Implemented in this branch
- POST-only Edge Function handler with OPTIONS handling and exact-origin CORS allowlisting.
- Supabase Auth token verification using the caller's Bearer token and publishable/legacy anon key; no service-role key in the function.
- Request field allowlist, body/prompt limits, task allowlist and idempotency-key syntax validation.
- Required organization/branch context selectors with UUID-shape validation; these are selectors only, not authorization evidence. Provider and role fields remain rejected.
- Declared Content-Length validation before Auth and streamed body-size enforcement. Bounded operations receive AbortSignals; deadlines abort the active dependency and request-body cancellation calls reader.cancel().
- no-store/security headers and generic safe errors.
- Fail-closed handling when authentication or authorization dependencies fail.
- Deno format, type and security tests in GitHub Actions.
- Android gateway contracts, smart routing abstractions and unit tests.

## Explicitly not implemented
- Organization/branch membership authorization: context selectors reach the authorization dependency, but the current production dependency still denies execution until the approved membership schema and server-side membership/branch lookup exist.
- Durable idempotency storage and atomic budget reservation.
- Server-side sensitive-data and attachment classification/redaction adequate for external AI.
- Provider adapters, provider secrets, real quota polling or provider-side idempotency.
- Durable usage/audit storage, production rate limits, budget enforcement and alerting.
- Deployment or non-production integration verification.

The function must continue returning a safe unavailable response rather than executing a provider request until all required gates have passed. This is intentional.

## Environment and cost boundary
The linked Supabase project `tarhal-platform` (`gyplyxkxhplezivwpoxi`) was previously read-only inspected and reported INACTIVE. No schema, migration, secret, function deployment or project setting was changed. Project activation may have cost implications and requires separate explicit approval.

No provider is enabled. Provider-specific cost, quota, retention, region, training policy, subprocessors and data-processing terms must be reviewed and approved before configuration.

## Verification baseline
The source and CI status must be checked against the latest branch head before claiming tests pass. The scaffold's successful tests do not establish production readiness. See the canonical specification's implementation truth and definition of done.


## Timeout and cancellation behavior

Timeouts are cooperative cancellation boundaries, not hard termination. The handler aborts the signal passed to each dependency when its deadline expires or the incoming request is cancelled. Body-stream cancellation is wired to reader.cancel(). Authentication, authorization and every future provider adapter must pass that signal through to fetch and response/body consumption. Any adapter that ignores the signal must remain disabled. A timeout still leaves provider outcome potentially ambiguous; durable idempotency reconciliation is required before retrying.
