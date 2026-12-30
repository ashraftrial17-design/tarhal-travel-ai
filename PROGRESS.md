# Tarhal AI — Project Progress

## Goal and workflow
- Unified Arabic-first travel platform across Android, Web and Windows with shared data and safe synchronization.
- Official repository: ashraftrial17-design/tarhal-travel-ai.
- Integration: integration/tarhal-unified-platform; current base SHA 4a18a73a1cef5de5237b5764e50779904c2fc3a9.
- Read PROGRESS.md and CLAUDE.md before work; update this file after completed tasks; keep it under 100 lines.
- Never force-push, rewrite history, merge to Main, or change production/Supabase/financial records without separate approval.

## Merged into Integration
- PR #26 safe CSV export; merge 8868c861d5e429fe796dee8f5b8655261830ac05.
- PR #28 settings center, scaling and logo verification in JSON backup; merge 11f34d20d8151c5d865a2a19b2ebe0717b787453.
- PR #29 Android Integration CI; merge 29c1706846e33011bffd8551625769a6d776b009.
- PR #30 CSV formula neutralization; merge 520a24fdbc0f2aeeb59da978029d234bcc506182.
- PR #38 Room schema export and migration verification; merge 811416bac8d3fa7f13a2bc9d61ba55250f625bd6. Exact-head checks passed (52582368080, 52582368184); post-merge run 52801610323 was cancelled.

## Current Android work — open draft PR
- PR #42 combines branded XLSX/DOCX/PDF/CSV export, fail-closed direct-delete removal, CRM relation correction via Traveler.clientId, and editable follow-up drafts.
- PR #42 head: 761699040199920943d23e0bb2a0636ce15594a6; Android Integration run 52804653765 and APK run 52804653791 were queued at latest check.
- PR #42 does not implement archive/restore or owner-authorized final deletion; unsafe hard-delete remains disabled. No Room schema, Supabase, production or financial ledger changes.
- Old PRs #34–#37 and temporary #41/#43/#44 were closed after their changes were ported into #42; do not re-open or merge them.
- PR #40 remains a separate Android pilot acceptance document and is not merged.

## Web and Windows work — open draft PR
- PR #45 selectively ports Arabic RTL Web/PWA shell, Tauri Windows foundation, shared domain contracts, typed Web CRM/service-request guards and regression tests.
- **External Web/Windows page interface must contain no Tarhal logo image.** Removed the visible logo from App.tsx, removed PWA manifest image icons and service-worker logo precache, removed obsolete logo CSS, and added unit/Playwright assertions that no image element is rendered.
- Original logo asset remains byte-for-byte in repository for explicitly authorized internal/package identity uses only; it is not rendered in the external interface.
- PR #45 latest head: b388a14975d88b5d67c65ca0f68f0b8d407aa113. Exact-head CI runs: Web/Windows 52806833804, Android Integration 52806833767, APK Packaging 52806833756; all queued at latest check.
- Web/Windows shell is still local experimental UI only. Shared authentication, organization/branch authorization, persistent operational data and synchronization are not implemented or claimed.
- No Main, Supabase, production data, Room schema or financial ledger changes in #45.

## Product and safety decisions
- Multi-organization/branch isolation with organization_id, branch_id and role-scoped access.
- AI is prepare-only; sensitive actions require human approval. No automatic WhatsApp/SMS sending.
- Archive/restore must preserve linked history; irreversible deletion is owner-only and disabled until authorization, dependency checks, backup/recovery and audit gates pass.
- Financial model: accrual + double-entry, USD base with SAR support, fixed precision (not Double); offline financial posting remains pending.
- Passport and attachments require encryption at rest/in transit, masked defaults, private signed URLs and scoped access. No service_role in clients.
- Backups must be encrypted, restorable and recovery-tested; exports are not backups.

## Remaining work and next execution
1. Monitor exact-head CI for #42 and #45; inspect failed jobs/logs and fix only on isolated branches.
2. Verify no logo image in built Web UI and PWA manifest; run full responsive/RTL/browser acceptance and Windows installer checks.
3. Build one combined Android candidate after CI, record APK SHA-256, then supervised synthetic-data phone acceptance.
4. Seek explicit merge approval for verified draft PRs; no automatic merge.
5. Continue encrypted backup/restore, archive lifecycle, multi-org authorization, append-only contact history, reminders, AI quota/failover, media studio and shared-data synchronization in isolated increments.
6. Do not use real customer, passport or financial data until security, authorization, backup/recovery and retention gates pass.
