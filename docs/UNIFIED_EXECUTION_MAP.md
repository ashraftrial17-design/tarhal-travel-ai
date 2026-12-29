# Tarhal AI — Unified Execution Map
Date: 2026-12-29
Repository: ashraftrial17-design/tarhal-travel-ai
Target integration: integration/tarhal-unified-platform
Working branch: planning/tarhal-unified-execution-map-20261229

## Purpose and control gates
Unify three workstreams without rebuilding completed work or replacing existing changes. This branch is additive planning only; no integration/Main merge. No production/Supabase/Room schema or financial-ledger mutation is authorized. Any destructive-data behavior, schema migration, production change, or merge requires explicit user approval.

## Consolidated workstreams
1. Traveler follow-up — PR #36. Editable Arabic message is the single source for copy, WhatsApp draft and SMS composer. User manually reviews/sends; no automatic sending. Its follow-up CRM expansion proposal includes traveler/contact, booking reference, destination/date, assigned employee/branch, last/next contact and status; append-only contact history (channel, timestamp, employee, message snapshot, outcome, next action); due/contacted/awaiting reply/completed/delayed statuses; reminders/escalation; Arabic templates; workload/outcome reporting; strict organization/branch access. Optional provider automation is future-only and requires consent, cost/rate-limit/opt-out/delivery review and owner authorization.
2. Report export — PR #34. Keep CSV and add XLSX/DOCX/PDF; preserve filters, Arabic RTL, official-logo SHA-256 verification and spreadsheet formula neutralization. Android only; Web/Windows export parity remains open.
3. CRM/services — client and traveler are distinct; one client may link to multiple travelers. General client follow-up differs from booking-specific follow-up. Service may be independent of booking, but cannot be assigned to customer until defined and published in organization's service offers. Define fields, requirements, prices, statuses and attachments, save/publish offer, then create one service request, independent or booking-linked, without duplication.
4. Data retention — PR #35 removes delete UI and Room DAO hard-delete methods as a fail-closed safety lock, but its policy permits role-based final deletion and conflicts with the approved owner-only final-deletion rule. Keep deletion disabled; archive/restore can be delegated by permission, final purge remains owner-only with audit, dependency checks and backup proof.
5. Platform readiness — encrypted backup/restore and recovery tests; Room v1→v2 schema fixture/tests; fixed-precision money migration proposal; organization/branch isolation; reminders/events; AI quota/failover; media studio; Android/Web/Windows shared-data and end-to-end validation.

## Current evidence and findings
- PR #34 exact head 8200ee4eab4e799f1077e048915c5fd1b615ce42: Android APK Packaging run 52549082714 and Android Integration CI run 52549082768 completed successfully. Physical device file-opening tests remain pending.
- PR #36 exact head f323fe3b26723fd725912d3c9597d5e04ad11e08: Android Integration CI run 52552918991 and APK Packaging run 52552918844 completed successfully. Physical phone behavior remains pending.
- PR #35 exact head e3218cdb32e9981b56e8a9bdfde34fec50479c91: Android Integration CI run 52550141500 and APK Packaging run 52550141612 completed successfully. It removes delete actions and direct DAO hard-delete methods across reviewed record types; no schema/rows changed. A review comment was posted (review 6548530206) documenting the owner-only policy conflict. Do not merge yet.
- Room v1 database declaration at commit 26d60fcb51691b608be91e3d0dd40e107e04835e is confirmed version 1 with nine entities and exportSchema=false. Current v2 migration adds six client columns (four nullable text fields, travelCycleMonths default 6, satisfactionRating default 5). Current Room remains exportSchema=false; no official v1 JSON fixture or migration test yet.
- Current schema still has client→booking CASCADE, booking/traveler→ticket CASCADE and traveler→client SET_NULL. Booking and ticket monetary fields still use Double.
- Code review finding: ClientsScreen currently derives client follow-ups by comparing FollowUpActionEntity.travelerId to client.id. These are different entity identifiers; verify/fix the relationship before showing follow-up history in a client profile.
- Initial GitHub code search did not surface service-offer/service-request models; this is not proof of absence. Complete repository-tree and navigation inventory before designing new entities.
- PR #30/#29/#26/#28 are already merged; older export PRs #31–#33 and divergent #27 must not be merged wholesale. #23/#24 were selectively ported; #15/#18 target Main and are not approved. Release signing was previously verified; do not repeat without a new artifact.

## Execution batches
### A — Finish current Android PRs
- Review exact diffs and exact-head Actions for #34/#35/#36 (CI above passed).
- Test current APK on physical phone: follow-up edit/copy/WhatsApp/SMS drafts; open XLSX/DOCX/PDF/CSV; check Arabic RTL/logo/data/filter integrity; preserve app data and capture evidence.
- Resolve #35 policy text; retain fail-closed removal until archive/restore, authorization and retention tests exist. No merge without explicit approval.

### B — Data safety
- Generate official v1 schema from historical source using a controlled build; enable schema export and add v1→v2 migration tests. Verify all existing client rows and defaults for six columns.
- Design encrypted backup/restore and key lifecycle; recovery-test before enabling Android backup.
- Propose fixed-precision money conversion from Double; no ledger/schema write without separate approval.
- Design archive/restore metadata and audit; test client→booking→ticket and traveler→ticket retention; final deletion owner-only.

### C — CRM and services
- Inventory all screens, navigation, entities, DAOs, existing follow-up data and service-related code before coding.
- Map client, traveler, booking, follow-up, append-only contact log, service definition, organization service offer and service request.
- Implement only missing pieces, with tests and preservation of current screens/workflows.
- Acceptance: no customer assignment to undefined/unpublished service; independent and booking-linked requests both work; one request record only; correct client↔traveler↔booking links; auditable contact history.

### D — Cross-platform
- Verify events/reminders (7-day preparation, Hijri/Gregorian recurrence), media studio, AI provider capability/quota/failover without secrets.
- Verify shared organization-scoped data and permissions across Android, Web and Windows.
- Run one joint scenario across all clients: create organization/branch/users, client/traveler, service offer/request, booking, follow-up, export, offline/reconnect/sync, access control, archive/restore and audit history.

## Test evidence register
For every batch record commit/branch/PR, exact command/workflow, result, artifact/device, logs/screenshots, unresolved failures and approval gate. Green CI does not prove physical-device or cross-platform behavior.

## Current state
- Execution map and Progress handoff are committed on this isolated planning branch only.
- Exact-head CI refreshed: #34/#35/#36 all green; device acceptance remains open.
- PR #35 policy conflict recorded in review comment; not merged.
- Next: physical-device acceptance and non-destructive Room/CRM/service inventory can proceed in parallel.
