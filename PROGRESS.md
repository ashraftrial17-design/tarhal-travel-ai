# Tarhal AI — Project Progress

## Project goal
ترحال AI منصة لإدارة السفر والسياحة والعملاء والفروع والعمليات المالية.
الهدف تشغيل Android وWeb وWindows ببيانات موحدة، مع عمل محلي آمن ومزامنة مضبوطة.

## Current status
- Repository: ashraftrial17-design/tarhal-travel-ai.
- Integration branch: integration/tarhal-unified-platform.
- Active isolated feature branch: feature/report-export-formats-clean, recreated from the latest integration branch after detecting the first draft branch had diverged.
- Adds a report format chooser and initial XLSX, DOCX, PDF writers while retaining CSV; unit tests cover XLSX/DOCX OpenXML package structure and CSV compatibility.
- GitHub Actions verification is pending; PDF rendering is not yet covered by a runtime test.
- Exports use the same filtered booking rows as the previous CSV export. Official logo embedding and centralized branding validation for XLSX/DOCX/PDF are not implemented yet.
- PR #30 merged into integration; merge commit 520a24fdbc0f2aeeb59da978029d234bcc506182. It hardens CSV formula neutralization after leading whitespace.
- PR #29 merged Android Integration CI workflow; merge commit 29c1706846e33011bffd8551625769a6d776b009.
- PR #26 merged safe CSV export foundation; merge commit 8868c861d5e429fe796dee8f5b8655261830ac05.
- PR #28 merged settings center, global button scaling, and original-logo verification in JSON backup; merge commit 11f34d20d8151c5d865a2a19b2ebe0717b787453.
- PR #28 exact-head workflow run 52519469478 succeeded: unit tests, Debug APK, unsigned Release APK, Debug APK integrity/signature verification, and Android API 30 emulator install/launch smoke test.
- Run 52519469478 produced artifacts: tarhal-debug-apk (17,323,283 bytes), tarhal-release-apk (11,483,861 bytes), and tarhal-smoke-test. Artifacts are retained by GitHub until 2027-03-29.
- PR #30 exact-head CI runs 52539961777 and 52539961876 succeeded: Android unit tests, Debug/unsigned Release APK builds, Debug APK integrity verification, and Android emulator install/launch smoke test. Artifacts: tarhal-debug-apk (17,324,098 bytes), tarhal-release-apk (11,484,059 bytes), tarhal-smoke-test; retained until 2027-03-29. These checks ran on PR head 95398cd063843cfea979e62a1f196b3066f630ed, before merge.
- Post-merge push CI run 52542760979 was cancelled because a subsequent push entered the same workflow concurrency group; latest run 52542841723 is still in progress (unit tests running). Do not treat post-merge CI as passed until this run completes.
- PR #27 remains open on integration/safe-reconciliation-20261228, but its branch is diverged from integration (17 commits ahead, 12 behind) and GitHub reports mergeable=false. Its diff currently contains CLAUDE.md, PROGRESS.md, CsvEncoder.kt, CsvEncoderTest.kt, and ReportsAnalyticsScreen.kt in the PR history; the base already has a CSV encoder/export. Do not merge wholesale. The whitespace formula-neutralization delta has now been ported and merged separately as PR #30; do not merge #27 wholesale.
- PR #23 and PR #24 remain open but their branding/settings work was selectively ported through PR #28; do not merge the old PRs wholesale. Closing superseded PRs requires a separate cleanup decision.
- PR #15 and #18 remain open against Main and overlap security/backup work; neither is approved for integration. Review their exact diffs and dependencies before any port.
- No Main, Supabase, schema, migration, or financial-record changes were made by PRs #26/#28/#29/#30.

## Key decisions and rationale
- Work on integration/feature branches; never merge to Main without explicit approval.
- Never force-push or rewrite existing branch history.
- Preserve existing behavior; use additive, dependency-aware integration and tests.
- Do not change Supabase, schemas, migrations, or financial ledgers without separate review and approval.
- AI assistant may read, analyze, and suggest; consequential execution requires user approval.
- Support multiple organizations and branches with organization/branch-scoped access.
- Offline financial posting/approval remains pending until authorized synchronization.
- Financial model: accrual accounting, double-entry, USD base with SAR support; avoid floating-point money.
- Preserve the approved original Tarhal logo unchanged; verify SHA-256 before export.
- Arabic RTL is primary; IBM Plex Sans Arabic is the selected UI font.
- AI providers require capability-aware routing, quota tracking, and failover.
- Backups must be encrypted, restorable, and recovery-tested; exports alone are not backups.

## Important files
- PROGRESS.md — current handoff; replace stale status after completed tasks.
- CLAUDE.md — session instructions requiring this file to be read and updated.
- app/build.gradle.kts — Android build and release signing configuration.
- .gitignore — ignores local build output and signing-secret files.
- app/src/main/java/com/tirhal/ai/export/CsvEncoder.kt — UTF-8 CSV encoder.
- app/src/main/java/com/tirhal/ai/export/ReportExporters.kt — XLSX, DOCX, PDF, and CSV writers (feature branch; pending CI).
- app/src/test/java/com/tirhal/ai/ReportExportersTest.kt — OpenXML and CSV compatibility tests.
- app/src/test/java/com/tirhal/ai/CsvEncoderTest.kt — encoder unit tests.
- app/src/main/java/com/tirhal/ai/ui/screens/ReportsAnalyticsScreen.kt — report CSV export.
- app/src/main/java/com/tirhal/ai/ui/screens/SettingsScreen.kt — settings and JSON export/import.
- app/src/main/java/com/tirhal/ai/ui/theme/Theme.kt and ui/components/ScaledButtons.kt — theme and button scaling.
- app/src/main/AndroidManifest.xml and app/src/main/res/xml/*backup* — Android backup policy.

## Open issues and unverified work
- Physical-device testing of the latest APK is not yet evidenced; emulator smoke test passed.
- Verify dark mode, font/button scaling, report export, JSON backup/import, and logo visually on a physical phone.
- A signed production Release APK has not been verified; the CI Release artifact is unsigned.
- Preferences are currently device-local; cross-device/account and organization policy synchronization is not verified.
- JSON export/import is not a complete encrypted backup/restore workflow; recovery testing remains required.
- Existing Android backup policy disables Auto Backup and excludes all local data; this reduces automatic exposure but means there is no automatic device/cloud recovery. Keep it disabled until encrypted backup/restore is implemented and recovery-tested.
- Logo branding is verified in JSON backup only; new report formats do not yet embed the official logo or call centralized branding validation.
- Booking/trip/ticket monetary fields still use Double, contrary to the no-floating-point-money decision; conversion needs a reviewed migration and separate approval.
- Room schema export is disabled (`exportSchema = false`), and no dedicated Room migration test was found in the reviewed test search; the v1-to-v2 migration has not been validated against a preserved v1 database.
- Entity review found cascading deletes from clients to bookings and from bookings/travelers to tickets; assess against the required financial/history retention policy before enabling destructive deletion flows.
- Notifications/events and scheduled reminders are not verified complete.
- Image/video studio and AI provider quota/failover routing are not verified complete.
- Android/Web/Windows shared-data integration and end-to-end acceptance tests remain open.

## Next step
1. Await completion of post-merge CI run 52542841723; run 52542760979 was cancelled by workflow concurrency.
2. Add Room schema export and migration tests on an isolated branch; first reconstruct/obtain the exact v1 schema and test data. Do not modify production data.
3. Design encrypted backup/restore with key management and recovery tests; keep Android Auto Backup disabled meanwhile.
4. Review cascade-delete behavior and monetary Double fields; propose non-destructive, migration-safe fixes for approval.
5. Continue physical-device acceptance, export-logo coverage, reminders, media studio, AI quota/failover, and Android/Web/Windows integration in isolated, tested increments.
