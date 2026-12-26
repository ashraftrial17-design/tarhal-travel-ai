# Tarhal AI Gateway — Authorization, Quotas and Idempotency Data Contract

Status: companion summary; logical design only, not SQL and not deployed.
Canonical contract: [TARHAL_AI_GATEWAY_UNIFIED_SECURITY_SPEC.md](TARHAL_AI_GATEWAY_UNIFIED_SECURITY_SPEC.md).

The logical data contract covers:
- Reuse of the existing Tarhal organizations, branches, profiles, memberships and generic idempotency records; do not create duplicate tables without a reviewed gap.
- Server-controlled provider registry and organization/provider policies.
- Provider usage and quota observations containing aggregate operational metadata only.
- Privacy-safe AI request audit metadata.
- Durable idempotency with organization/user/operation/key-hash uniqueness, request fingerprint, canonical state machine, bounded leases and safe recovery.
- Atomic budget reservation and reconciliation in the same transactional boundary as idempotency reservation.
- Server-side data classification before external routing.
- Provider/task/region/data-class/consent/budget eligibility before routing.
- Bounded failover and explicit refusal to downgrade privacy or cost policy.

This document does not authorize SQL, migrations, RLS changes, Supabase activation, secrets, deployment or provider enablement. Those require the separate gates in sections 11–12 of the canonical specification.
