# Tarhal AI — Project Progress

## Project goal
ترحال AI منصة لإدارة السفر والسياحة والعملاء والفروع والعمليات المالية.
الهدف تشغيل Android وWeb وWindows ببيانات موحدة، مع عمل محلي آمن ومزامنة مضبوطة.

## Current status
- Repository: ashraftrial17-design/tarhal-travel-ai.
- Integration branch: integration/tarhal-unified-platform; latest observed head: 629132217039bce337782d311f6ebf9a6672bfba.
- Active isolated branch: feature/report-export-formats-final, created from the latest integration head after earlier draft branches were found behind/diverged.
- Adds Excel (.xlsx), Word (.docx), PDF (.pdf), and retains CSV from the existing filtered booking report. XLSX/DOCX/PDF embed the hash-verified official logo; Arabic RTL is supported.
- Unit tests cover XLSX/DOCX package structure and CSV compatibility. Android instrumented tests cover PDF generation, embedded logo, Arabic content, and rejection of an invalid logo. CI is pending.
- PR #30 merged into integration; merge commit 520a24fdbc0f2aeeb59da978029d234bcc506182. It hardens CSV formula neutralization after leading whitespace.
- PR #29 merged Android Integration CI workflow; merge commit 29c1706846e33011bffd8551625769a6d776b009.
- PR #26 merged safe CSV export foundation; merge commit 8868c861d5e429fe796dee8f5b8655261830ac05.
- PR #28 merged settings center, global button scaling, and original-logo verification in JSON backup; merge commit 11f34d20d8151c5d865a2a19b2ebe0717b787453.
- PR #28 exact-head workflow run 52519469478 succeeded: unit tests, Debug APK, unsigned Release APK, Debug APK integrity/signature verification, and Android API 30 emulator install/launch smoke test.
- PR #30 exact-head CI runs 52539961777 and 52539961876 succeeded: Android unit tests, Debug/unsigned Release APK builds, Debug APK integrity verification, and Android emulator install/launch smoke test. Artifacts retained until 2027-03-29.
- Post-merge push CI run 52543173959 (run 10) on exact integration head dc6e99e1345d31e7a415cad6d6b86e73ad965c1a completed successfully. Unit tests and Debug APK assembly both passed. No artifacts were returned for this run.
- PR #27 remains open on integration/safe-reconciliation-20261228, but its branch is diverged and GitHub reports mergeable=false. Its useful CSV formula-neutralization delta was ported and merged separately as PR #30; do not merge #27 wholesale.
- PR #23 and #24 remain open but branding/settings work was selectively ported through PR #28; do not merge old PRs wholesale.
- PR #15 and #18 remain open against Main and overlap security/backup work; neither is approved for integration.
- No Main, Supabase, production schema, migration, or financial-record changes were made by PRs #26/#28/#29/#30.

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
- app/src/main/java/com/tirhal/ai/export/ReportExporters.kt — branded XLSX, DOCX, PDF and CSV writers (feature branch).
- app/src/test/java/com/tirhal/ai/ReportExportersTest.kt — Office package and CSV unit tests.
- app/src/androidTest/java/com/tirhal/ai/ReportExportFormatsInstrumentedTest.kt — runtime PDF/branding tests.
- app/src/test/java/com/tirhal/ai/CsvEncoderTest.kt — encoder unit tests.
- app/src/main/java/com/tirhal/ai/ui/screens/ReportsAnalyticsScreen.kt — report CSV export.
- app/src/main/java/com/tirhal/ai/ui/screens/SettingsScreen.kt — settings and JSON export/import.
- app/src/main/java/com/tirhal/ai/data/local/TirhalDatabase.kt and DatabaseProvider.kt — Room version and migration.
- app/src/main/java/com/tirhal/ai/ui/theme/Theme.kt and ui/components/ScaledButtons.kt — theme and button scaling.
- app/src/main/AndroidManifest.xml and app/src/main/res/xml/*backup* — Android backup policy.

## Open issues and unverified work
- Physical-device testing of the latest APK is not yet evidenced; emulator smoke test passed on earlier PR workflows.
- Verify dark mode, font/button scaling, report export, JSON backup/import, and logo visually on a physical phone.
- A signed production Release APK has not been verified; CI Release artifact is unsigned.
- Preferences are currently device-local; cross-device/account and organization policy synchronization is not verified.
- JSON export/import is not a complete encrypted backup/restore workflow; recovery testing remains required.
- Android Auto Backup remains disabled; there is no automatic device/cloud recovery until encrypted backup/restore is implemented and tested.
- JSON backup branding is verified on integration. XLSX/DOCX/PDF logo integration is implemented on feature/report-export-formats-final but awaits CI and physical-device acceptance.
- Booking/trip/ticket monetary fields still use Double, contrary to the no-floating-point-money decision; conversion needs a reviewed migration and separate approval.
- Room schema export is disabled (exportSchema = false). Exact v1 source baseline has now been located at commit 26d60fcb51691b608be91e3d0dd40e107e04835e; commit f211b77009fdca8d661327060709aec56dd84308 introduced v2 and MIGRATION_1_2. A generated Room v1 schema JSON fixture and migration test are still not present.
- Entity review found cascading deletes from clients to bookings and from bookings/travelers to tickets; assess against financial/history retention before enabling destructive deletion flows.
- Notifications/events and scheduled reminders are not verified complete.
- Image/video studio and AI provider quota/failover routing are not verified complete.
- Android/Web/Windows shared-data integration and end-to-end acceptance tests remain open.

## Next step
1. Run Android Integration CI and APK Packaging workflow for feature/report-export-formats-final; verify unit and connected instrumentation tests.
2. If CI passes, download the debug APK and test saving/opening XLSX, DOCX, PDF and CSV on the user's tablet; do not merge before this evidence and user approval.
3. Keep PR changes isolated from Main and Supabase; no database or financial data changes are part of this feature.
4. Continue separate review of encrypted backup/restore, Room migrations, financial Double fields, delete retention, reminders, AI studio/failover, and Android/Web/Windows integration.
