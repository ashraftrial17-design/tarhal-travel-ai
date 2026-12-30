# Tarhal AI — Project Progress

## Goal
منصة موحدة لإدارة السفر والسياحة والعملاء والفروع والعمليات المالية على Android وWeb وWindows، مع بيانات مشتركة ومزامنة آمنة.

## Repository and workflow
- Official repository: ashraftrial17-design/tarhal-travel-ai.
- Integration branch: integration/tarhal-unified-platform.
- Main is protected from this workflow; no Main merge or force-push.
- Read this file and CLAUDE.md before each task; keep this file under 100 lines and update verified status after each completed task.
- Changes to Supabase, production data, financial ledger, schema/migrations, or destructive deletion require separate review and approval.

## Merged into Integration
- PR #26: safe CSV export foundation; merge commit 8868c861d5e429fe796dee8f5b8655261830ac05.
- PR #28: settings center, button scaling, original-logo verification in JSON backup; merge commit 11f34d20d8151c5d865a2a19b2ebe0717b787453.
- PR #29: Android Integration CI workflow; merge commit 29c1706846e33011bffd8551625769a6d776b009.
- PR #30: CSV formula neutralization after leading whitespace; merge commit 520a24fdbc0f2aeeb59da978029d234bcc506182.
- PR #38: Room schema export, KAPT schema location, CI schema artifact, sequential Release build, and Room migration instrumented test; merge commit 811416bac8d3fa7f13a2bc9d61ba55250f625bd6.
- PR #38 exact-head CI succeeded: Android Integration CI run 52582368080 and APK Packaging run 52582368184.
- Post-merge Integration CI for #38 is queued: run 52801610323. Do not call post-merge CI successful until it completes.

## Open Android PRs — not merged
- PR #34: branded XLSX/DOCX/PDF export; exact-head CI succeeded (52549082714, 52549082768). Recheck/rebase required after Integration advanced.
- PR #35: fail-closed removal of direct deletion UI and DAO hard-delete methods; exact-head CI succeeded (52572982984, 52572982792). This is a safety lock only, not a complete archive/restore lifecycle. Recheck/rebase required.
- PR #36: editable follow-up drafts, copy, WhatsApp and SMS composer; no automatic sending; exact-head CI succeeded (52552918991, 52552918844). Recheck/rebase required.
- PR #37: resolve client/traveler follow-ups through Traveler.clientId and add relation tests; exact-head CI succeeded (52575626286, 52575626343). Recheck/rebase required.
- After #38 merged, GitHub currently reports #34–#37 mergeable=false against the new base. Stop automatic merging; selectively port/rebase and rerun CI rather than forcing merges.
- #35 and #37 overlap ClientsScreen.kt; #36 and #37 overlap FollowUpTrackingScreen.kt. Review semantic integration and preserve both features.
- PR #40 is an isolated Android pilot acceptance document on qa/android-pilot-readiness-current. It is not merged or included in approval to merge #34–#38.

## Web and Windows
- Existing foundation branch: feature/web-windows-foundation, head 8e2407255a6cefbc7cb4610c4536e74c0b22145e.
- Its Web and Windows workflow succeeded on exact head: run 52583059198.
- The branch is now diverged from Integration (62 commits ahead, 43 behind); do not merge wholesale. Selectively port platform files onto a fresh branch from current Integration and rerun Web E2E, TypeScript, production build, Windows build, and artifact checks.
- Existing platform foundation is not yet proof of shared authentication, organization/branch isolation, synchronized data, or production readiness.

## Product and safety decisions
- Multi-organization and multi-branch isolation from the start: organization_id, branch_id, role-scoped access.
- AI is prepare-only; sensitive actions require human approval. No automatic WhatsApp/SMS sending.
- Archive/restore must preserve linked history; irreversible deletion is owner-only and remains disabled until authorization, dependency checks, backup/recovery and audit gates pass.
- Financial model: accrual + double-entry, USD base with SAR support, fixed precision (not Double); offline financial postings remain pending.
- Passport and attachments require encryption at rest/in transit, masked defaults, private signed URLs and scoped access. No service_role in clients.
- Original Tarhal logo must remain unchanged; Arabic RTL is primary and IBM Plex Sans Arabic is selected.
- Backups must be encrypted, restorable and recovery-tested; exports are not backups.

## Remaining acceptance gates
- Build one combined Android candidate after selective porting; verify CI, APK integrity and SHA-256, then physical-phone pilot using synthetic data.
- Verify opening XLSX/DOCX/PDF/CSV on device, Arabic layout, logo, settings, backup/import and follow-up handoff.
- Physical-device acceptance is not yet evidenced for the latest combined candidate.
- Web/Windows need fresh-branch port, full CI, browser E2E, installer verification and later shared auth/data integration.
- Notifications/occasions, media studio, AI quota/failover, encrypted backup/restore, organization/branch authorization, append-only contact history and cross-platform synchronization remain open.
- Never use real customer, passport or financial data before security, authorization, backup/recovery and retention gates pass.

## Next execution
1. Rebase/port #34–#37 selectively onto a fresh branch from current Integration; resolve overlapping screen changes and run CI after each coherent group.
2. In parallel, selectively port Web/Windows foundation files from feature/web-windows-foundation onto a fresh current Integration branch; exclude unrelated stale Android commits and verify all platform workflows.
3. Build and test one integrated Android candidate, then run supervised synthetic-data phone acceptance.
4. Reuse shared domain rules, validation, state transitions, error handling and regression vectors across Android, Web and Windows.
