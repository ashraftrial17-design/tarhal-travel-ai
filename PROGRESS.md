# Tarhal AI — Project Progress

## Goal and workflow
- Unified Arabic-first travel platform across Android, Web and Windows with shared data and safe synchronization.
- Official repository: ashraftrial17-design/tarhal-travel-ai.
- Integration: integration/tarhal-unified-platform. Current base: 4a18a73a1cef5de5237b5764e50779904c2fc3a9.
- Read PROGRESS.md and CLAUDE.md before work; update this file after completed tasks; keep it under 100 lines.
- Never force-push, rewrite history, merge to Main, or change production/Supabase/financial records without separate approval.

## Merged into Integration
- PR #26 safe CSV export; merge 8868c861d5e429fe796dee8f5b8655261830ac05.
- PR #28 settings center, scaling and logo verification in JSON backup; merge 11f34d20d8151c5d865a2a19b2ebe0717b787453.
- PR #29 Android Integration CI; merge 29c1706846e33011bffd8551625769a6d776b009.
- PR #30 CSV formula neutralization; merge 520a24fdbc0f2aeeb59da978029d234bcc506182.
- PR #38 Room schema export and migration verification; merge 811416bac8d3fa7f13a2bc9d61ba55250f625bd6. Exact-head checks passed (52582368080, 52582368184); post-merge run 52801610323 was cancelled, so a successful post-merge CI is not yet evidenced.

## Current Android work — open draft PRs
- PR #41: current-base port of branded XLSX/DOCX/PDF export, chooser UI, unit/instrumentation tests and branding policy. Head 204ba72360b632225082aa39ae175dd6facdc8ce; CI runs 52802980691 and 52802980879 queued at last check.
- PR #42: combined current-base port of retention safety, CRM relation correction and editable follow-up message drafts. Overlapping ClientsScreen and FollowUpTrackingScreen changes were combined manually. Head 66c8a9ed30615ac5ab98c8e81ba66348ad23ea6b; CI runs 52803830434 pending and 52803830481 queued at last check.
- PRs #34–#37 were closed as stale after their changes were ported into #41/#42. PRs #43/#44 were closed because their message/CRM changes were incorporated into #42.
- PR #40 remains a separate Android pilot acceptance document and has not been merged.
- #42 does not add archive/restore or owner-authorized final deletion. Unsafe hard-delete remains disabled; schema and cascade rules are unchanged and require a separately reviewed migration.

## Web and Windows work — open draft PR
- PR #45: current-base selective port of Arabic RTL Web/PWA shell, navigation, TypeScript/Vite config, browser E2E shell test, Tauri Windows foundation, original logo and IBM Plex Sans Arabic assets. Also includes shared cross-platform domain contracts and a typed Web CRM resolver with regression tests. Latest head b7402f48451f4f4599a8f333db494fd543aa64f2.
- Current-head Web/Windows run 52804844634 is pending (job queued), Android run 52804844647 and APK run 52804844710 are queued. Earlier runs were cancelled after the branch advanced. Earlier source-branch Web/Windows run 52583059198 succeeded but does not replace current-head testing.
- Platform UI explicitly identifies itself as a local experimental shell. Shared authentication, organization/branch authorization, persistent operational data and cross-platform sync are not implemented or verified.
- No Main, Supabase, production data, Room schema or financial ledger changes were made by PR #45.

## Verification status
- PR #42 Android runs 52804653765/52804653791: queued at last check.
- PR #45 latest Web/Windows run 52804844634: pending (job queued); Android run 52804844647 and APK run 52804844710: queued.
- PR #42 latest Android runs 52804653765/52804653791: queued at last check.
- No latest combined APK has been installed on a physical device. Physical acceptance and opening exported files on the user's device remain pending.
- CI success on old heads is not evidence for these refreshed PR heads; only exact-head results count.

## Product and safety decisions
- Multi-organization/branch isolation with organization_id, branch_id and role-scoped access.
- AI is prepare-only; sensitive actions require human approval. No automatic WhatsApp/SMS sending.
- Archive/restore must preserve linked history; irreversible deletion is owner-only and disabled until authorization, dependency checks, backup/recovery and audit gates pass.
- Financial model: accrual + double-entry, USD base with SAR support, fixed precision (not Double); offline financial posting remains pending.
- Passport and attachments require encryption at rest/in transit, masked defaults, private signed URLs and scoped access. No service_role in clients.
- Original Tarhal logo must remain unchanged; Arabic RTL and IBM Plex Sans Arabic are primary.
- Backups must be encrypted, restorable and recovery-tested; exports are not backups.

## Remaining work and next execution
1. Review exact-head Android CI for #42; fix failures on isolated branches and rerun.
2. Review #45 Web typecheck, unit, browser E2E, production build, Windows installer and artifact results; fix issues on its branch.
3. Resolve any residual Android integration overlap, then seek explicit merge approval for the verified draft PRs.
4. Build one combined Android candidate, record APK SHA-256, and perform supervised synthetic-data phone acceptance.
5. Reuse domain rules, validation, state transitions, error handling and regression vectors across Android, Web and Windows.
6. Continue encrypted backup/restore, archive lifecycle, multi-org authorization, append-only contact history, reminders, AI quota/failover, media studio and shared-data synchronization in isolated increments.
7. Do not use real customer, passport or financial data until security, authorization, backup/recovery and retention gates pass.
