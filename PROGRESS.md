# Tarhal AI — Project Progress

## Project goal
ترحال AI منصة لإدارة السفر والسياحة والعملاء والفروع والعمليات المالية.
الهدف تشغيل Android وWeb وWindows ببيانات موحدة، مع عمل محلي آمن ومزامنة مضبوطة.

## Current status
- Repository: ashraftrial17-design/tarhal-travel-ai.
- Integration branch: integration/tarhal-unified-platform.
- Current integration head (after PR #28): 11f34d20d8151c5d865a2a19b2ebe0717b787453.
- PR #29 merged Android Integration CI workflow; merge commit 29c1706846e33011bffd8551625769a6d776b009.
- PR #26 merged safe CSV export foundation; merge commit 8868c861d5e429fe796dee8f5b8655261830ac05.
- PR #28 merged settings center, global button scaling, and original-logo verification in JSON backup; merge commit 11f34d20d8151c5d865a2a19b2ebe0717b787453.
- PR #28 exact-head workflow run 52519469478 succeeded: unit tests, Debug APK, unsigned Release APK, Debug APK integrity/signature verification, and Android API 30 emulator install/launch smoke test.
- Run 52519469478 produced artifacts: tarhal-debug-apk (17,323,283 bytes), tarhal-release-apk (11,483,861 bytes), and tarhal-smoke-test. Artifacts are retained by GitHub until 2027-03-29.
- Integration push CI run 52538916996 is currently in progress; unit tests passed and assembleDebug was still running at last check. Do not report this run as complete until a completed success result is verified.
- PR #27 remains open on integration/safe-reconciliation-20261228, but its branch is diverged from integration (17 commits ahead, 12 behind) and GitHub reports mergeable=false. Its diff currently contains CLAUDE.md, PROGRESS.md, CsvEncoder.kt, CsvEncoderTest.kt, and ReportsAnalyticsScreen.kt in the PR history; the base already has a CSV encoder/export. Do not merge wholesale. Review only the remaining formula-neutralization hardening as a separate minimal change if needed.
- PR #23 and PR #24 remain open but their branding/settings work was selectively ported through PR #28; do not merge the old PRs wholesale. Closing superseded PRs requires a separate cleanup decision.
- PR #15 and #18 remain open against Main and overlap security/backup work; neither is approved for integration. Review their exact diffs and dependencies before any port.
- No Main, Supabase, schema, migration, or financial-record changes were made by PRs #26/#28/#29.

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
- Existing Android backup policy disables Auto Backup; do not relax it until encrypted backup/restore is implemented and recovery-tested.
- Logo branding is verified in JSON backup only; coverage across every export format remains incomplete.
- Booking amounts are stored/exported as Double, contrary to the no-floating-point-money decision; any schema/data conversion requires separate approval.
- Notifications/events and scheduled reminders are not verified complete.
- Image/video studio and AI provider quota/failover routing are not verified complete.
- Android/Web/Windows shared-data integration and end-to-end acceptance tests remain open.

## Next step
1. Verify completion of integration CI run 52538916996.
2. Extract only the formula-injection hardening delta from PR #27 into a fresh branch from the current integration head, if tests confirm it improves the existing encoder; do not merge the diverged PR wholesale.
3. Prepare a focused physical-device acceptance checklist for the user; do not claim device verification before evidence.
4. Continue security/backup review only on isolated branches; keep Main and Supabase untouched.
