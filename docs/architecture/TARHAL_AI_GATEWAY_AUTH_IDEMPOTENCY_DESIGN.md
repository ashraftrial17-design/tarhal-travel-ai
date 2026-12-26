# Tarhal AI Gateway — Authorization and Durable Idempotency

Status: companion summary; the canonical contract is [TARHAL_AI_GATEWAY_UNIFIED_SECURITY_SPEC.md](TARHAL_AI_GATEWAY_UNIFIED_SECURITY_SPEC.md).

The unified specification is the single source of truth for:
- Trusted Supabase user identity and server-derived organization/branch membership.
- Task-level authorization, conversation ownership and authorization re-check before result replay.
- Canonical idempotency scope: organization + authenticated user + operation + server-side key hash.
- Canonical request fingerprint and conflict handling.
- One state machine: RESERVED, IN_PROGRESS, COMPLETED, RETRYABLE_FAILURE, FINAL_FAILURE.
- Durable atomic reservation, bounded leases, ambiguous provider outcomes and safe recovery.
- Atomic budget hold/reconciliation with idempotency reservation.
- Privacy-safe result storage, retention and replay rules.

No SQL, migration, database schema, Supabase setting, deployment, provider secret or paid provider is authorized by this design note. The current server handler remains deny-by-default until the required durable dependencies are approved, implemented and tested.

See sections 2–5, 9 and 11–12 of the canonical specification before implementation.
