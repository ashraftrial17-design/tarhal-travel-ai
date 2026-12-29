# Tarhal AI — Unified Execution Map
Date: 2026-12-29
Repository: ashraftrial17-design/tarhal-travel-ai
Target integration: integration/tarhal-unified-platform
Working branch: planning/tarhal-unified-execution-map-20261229

## Purpose and control gates
Unify the three workstreams without rebuilding completed work or replacing existing changes. This planning branch is additive and does not merge to integration or Main. No production/Supabase/Room schema or financial-ledger mutation is authorized by this map. Any destructive-data behavior, schema migration, production change, or merge requires explicit user approval.

## Consolidated workstreams
1. Traveler follow-up and communication — PR #36. Editable Arabic message must be the single source for copy, WhatsApp draft, and SMS composer. User manually reviews and sends; no automatic sending.
2. Report export — PR #34. Keep CSV and add XLSX/DOCX/PDF; preserve filters, Arabic RTL, original-logo SHA-256 verification, and spreadsheet formula neutralization. Android implementation only; Web/Windows remain separate tasks.
3. CRM, clients, travelers, bookings, and services — retain existing screens and data. Client and traveler are distinct entities; one client may link to multiple travelers. General client follow-up is distinct from booking-specific follow-up. A service may exist independently of a booking, but a customer must not be assigned to an undefined service. Confirmed flow: authorized user defines service fields, requirements, prices, statuses and attachments in Service Management, saves and publishes the service offer to the organization's available offers; only then may a client be assigned and a service request created. A request may be independent or linked to a booking; the same request record must not be duplicated.
4. Data retention and security — review PR #35 against the standing owner-only final-deletion rule. Archive/restore first; preserve bookings, tickets, payments and history; no cascading data loss. Do not merge PR #35 as written until its role-based deletion language is reconciled with the owner-only rule and tests prove retention.
5. Platform readiness — encrypted backup/restore and recovery tests; Room v1→v2 migration fixture/tests; monetary Double-to-NUMERIC migration proposal; org/branch isolation; reminders/events; AI quota/failover; media studio; Android/Web/Windows shared-data and end-to-end validation.

## Existing evidence — do not repeat without a reason
- PR #34 and #36 are open Draft PRs targeting integration; their Android CI runs were reported successful in the preceding audit, but exact current-head state must be refreshed before acceptance. Physical-device opening/sending tests are still required.
- PR #35 is open; it claims removal of unsafe delete paths but changes deletion authority to organization roles, conflicting with the owner-only final-deletion rule. Review and reconcile before approval.
- PR #30 (CSV formula neutralization), #29 (Android Integration CI), #26 (CSV export foundation), and #28 (settings/global button scaling/logo check in JSON backup) are already merged into integration. Do not redo them.
- Older export PRs #31–#33 and divergent #27 are not to be merged wholesale. #23/#24 contain selectively ported work; #15/#18 target Main and are not approved for integration.
- Release signing was previously completed and locally verified; do not repeat unless a new artifact requires verification.

## Execution batches and acceptance
### Batch A — Refresh and finish current Android work
- Refresh PR #34/#36/#35 heads, changed files, review comments, and exact-head Actions.
- Run unit tests, Debug/Release packaging and instrumented tests on the exact current heads.
- Install the resulting APK on the physical Android device; verify follow-up editing, copy, WhatsApp draft, SMS draft, and open XLSX/DOCX/PDF/CSV files. Preserve app data and capture evidence.
- Resolve PR #35 policy conflict and inspect DAO/entity cascade behavior. No destructive implementation until explicit approval.

### Batch B — Data safety foundation
- Recover exact historical Room v1 baseline and generate schema fixture in an isolated branch; enable schema export and add v1→v2 migration tests. Validate all existing client rows and defaults for six added columns.
- Design encrypted backup/restore and key lifecycle; test recovery before enabling Android backup.
- Produce a reviewed money migration plan (Double to fixed-precision NUMERIC/decimal), with no ledger/schema write until separately approved.
- Add archive/restore and retention tests; prove bookings/tickets/payments survive client/traveler archival and deletion is owner-authorized.

### Batch C — CRM and service lifecycle
- Inventory current screens, entities, DAOs, navigation and existing functionality before coding.
- Map client, traveler, booking, follow-up, communication log, service definition, organization service offer, and service request relationships.
- Implement only missing pieces, add unit/integration tests, and preserve existing screen identities and workflows.
- Acceptance: service cannot be selected before published offer exists; independent and booking-linked service requests both work; no duplicate request record; client/traveler relationships remain intact.

### Batch D — Cross-platform completion
- Verify events and reminders (including 7-day preparation, Hijri/Gregorian recurrence).
- Verify media studio and AI provider capability/quota/failover without hard-coded secrets.
- Implement/verify shared organization-scoped data and permissions across Android, Web, Windows.
- Run one joint scenario across all three clients, including online/offline/reconnect, sync conflict, export, access control, archive/restore and audit history.

## Test evidence register
For every batch record: commit/branch/PR, exact test command or workflow run, result, artifact/device, screenshots/logs where applicable, unresolved failures, and approval gate. A green CI is not proof of physical-device or cross-platform behavior.

## Current state
- Planning map created on an isolated branch; no integration/Main merge performed.
- Next action: refresh exact PR heads and Actions, then execute Batch A in parallel with non-destructive Batch B/C inventory. 
