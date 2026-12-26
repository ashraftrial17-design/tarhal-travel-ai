# Tarhal AI Gateway — Secure Server Foundation

Status: implementation scaffold only; not deployed.
Repository: `ashraftrial17-design/tarhal-travel-ai`
Branch: `feature/tarhal-ai-gateway`
Function: `tarhal-ai-gateway`

## Runtime choice
The first server target is a Supabase Edge Function (Deno/TypeScript), keeping provider credentials server-side and placing one authenticated gateway in front of Android, Web and Windows clients. This does not authorize direct client-to-provider calls.

## Implemented in this branch
- An Edge Function entry point with POST-only request handling.
- Supabase Auth user verification through the Auth `/user` endpoint using the caller's Bearer token and a publishable key (or legacy anon key where the project has not migrated). No secret/service-role key is read by the function.
- Strict request allowlist: task, prompt, idempotency key and optional conversation ID. Client-supplied provider, price, organization, branch and role fields are rejected.
- Streaming request-body size limit, prompt length limit, task allowlist, idempotency-key syntax validation, explicit method handling, no-store responses and exact-origin CORS allowlisting.
- Generic error responses; no raw upstream errors, stack traces, prompts or credentials are returned.
- Deno tests for authentication rejection, invalid fields, idempotency format, origin restrictions, method restrictions and fail-closed authorization.
- Supabase function config explicitly keeps `verify_jwt = true`.
- GitHub Actions workflow for Deno formatting, type checking and tests.

## Fail-closed gates — deliberately not enabled yet
The function currently denies all business execution:
1. Organization/branch membership and role authorization is not wired because the approved membership schema is not yet available in this repository/project. Client claims and editable user metadata are not trusted.
2. Durable idempotency storage is not available. A header/body key alone does not prevent duplicate work or duplicate billing.
3. Provider adapters and provider secrets are not configured. No external model call can occur, and no paid service can be selected.
4. Server-side sensitive-data classification/redaction is not yet implemented. Client flags are advisory only; passport data and other protected travel information must not be sent to external models.
5. Per-user/org rate limits, budget controls, provider quota telemetry, deadlines and audit persistence require the approved server-side policy/storage design.

Until those gates are implemented and tested, the endpoint returns a safe unavailable response rather than generating a model response. This is intentional and prevents a partially secured gateway from processing real customer data.

## Deployment and environment status
The linked Supabase project `tarhal-platform` (`gyplyxkxhplezivwpoxi`) was read-only inspected on 2026-12-26 and reported `INACTIVE`. Database metadata calls were unavailable while inactive. No table, migration, secret, function or project setting was changed, and this function has not been deployed.

Before deployment:
- Restore/activate the Supabase project and verify its status.
- Confirm the project's JWT signing mode and Auth configuration.
- Review organization/branch authorization against the approved multi-office model.
- Design durable idempotency and privacy-safe audit storage without changing existing business tables prematurely.
- Approve provider-by-provider cost, retention, region, training and data-processing terms.
- Add provider secrets only through Supabase's secret manager, never source control or client apps.
- Run integration, abuse, quota, timeout, duplicate-request and security tests against a non-production environment.

## Non-goals in this foundation
No database/Room/SQL/Supabase schema changes, no deployment, no provider credentials, no third-party model calls, no paid usage, no Android INTERNET permission, no production data processing, and no merge to `Main`.
