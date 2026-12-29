# Tarhal AI — Project Progress

## Project goal
ترحال AI منصة لإدارة السفر والسياحة والعملاء والفروع والعمليات المالية.
الهدف تشغيل Android وWeb وWindows ببيانات موحدة، مع عمل محلي آمن ومزامنة مضبوطة.

## Current status
- Repository: ashraftrial17-design/tarhal-travel-ai.
- Integration branch: integration/tarhal-unified-platform; latest verified base head: ce4ae69b36c786901e50ae2a8fed6487d2ecfb3e.
- Active isolated feature branch: feature/report-export-formats-integration-current, recreated directly from the latest integration head to avoid earlier branch divergence.
- Adds Excel (.xlsx), Word (.docx), PDF (.pdf), and retains CSV from the existing filtered booking report. XLSX/DOCX/PDF embed the SHA-256-verified official logo and support Arabic RTL.
- Unit tests cover Office package structure and CSV compatibility. Initial exact-head CI passed unit tests and APK builds, but emulator instrumentation exposed a test-only Kotlin type error: the ZIP helper decoded binary PNG bytes as String, then passed String to BitmapFactory. Fixed by retaining ZIP entries as ByteArray and decoding only XML entries as UTF-8 in commit b603dd83d49d247513a6598e4d82a7108263dd91. Rerun CI and instrumented tests are pending.
- PR #30 merged into integration; merge commit 520a24fdbc0f2aeeb59da978029d234bcc506182. It hardens CSV formula neutralization after leading whitespace.
- PR #29 merged Android Integration CI workflow; merge commit 29c1706846e33011bffd8551625769a6d776b009.
- PR #26 merged safe CSV export foundation; merge commit 8868c861d5e429fe796dee8f5b8655261830ac05.
- PR #28 merged settings center, global button scaling, and original-logo verification in JSON backup; merge commit 11f34d20d8151c5d865a2a19b2ebe0717b787453.
- PR #28 exact-head workflow run 52519469478 succeeded: unit tests, Debug APK, unsigned Release APK, Debug APK integrity/signature verification, and Android API 30 emulator install/launch smoke test.
- PR #30 exact-head CI runs 52539961777 and 52539961876 succeeded: Android unit tests, Debug/unsigned Release APK builds, Debug APK integrity verification, and Android emulator install/launch smoke test. Artifacts retained until 2027-03-29.
- Post-merge push CI run 52543173959 (run 10) on integration head dc6e99e1345d31e7a415cad6d6b86e73ad965c1a completed successfully. A later documentation-only commit 629132217039bce337782d311f6ebf9a6672bfba also passed CI run 52544060270 (run 12): unit tests and Debug APK assembly succeeded. Run 52545988427 (run 17), associated with the subsequent documentation update on its parent commit 72aac3f232044017a11837c4b9e6c6a950d6d021, was still running unit tests at last check; no successful CI is yet confirmed for latest docs head 2d0e7d3458cbf77eb7d31b01cd426f0dd7098a32.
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
- app/src/main/java/com/tirhal/ai/ui/screens/ReportsAnalyticsScreen.kt — report format chooser and filtered booking export.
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
- Logo branding is verified in JSON backup only; coverage across every export format remains incomplete.
- Booking/trip/ticket monetary fields still use Double, contrary to the no-floating-point-money decision; conversion needs a reviewed migration and separate approval.
- Room schema export is disabled (exportSchema = false). Exact v1 source baseline has now been located at commit 26d60fcb51691b608be91e3d0dd40e107e04835e; commit f211b77009fdca8d661327060709aec56dd84308 introduced v2 and MIGRATION_1_2. The exact historical v1 database declaration is available at commit 26d60fcb51691b608be91e3d0dd40e107e04835e (Room version 1, same nine entities, exportSchema=false). This is source baseline only; generated Room schema JSON and migration test are still missing.
- Confirmed destructive path: ClientsScreen hides a client for 5 seconds with undo, then calls ClientDao.deleteClient(); the dialog explicitly warns that linked bookings are deleted. BookingEntity uses clientId ON DELETE CASCADE; TicketEntity uses bookingId and travelerId ON DELETE CASCADE. TravelerEntity.clientId is SET_NULL. This can erase booking/ticket history; no remediation was applied pending approval.
- Notifications/events and scheduled reminders are not verified complete.
- Image/video studio and AI provider quota/failover routing are not verified complete.
- Android/Web/Windows shared-data integration and end-to-end acceptance tests remain open.

## Next step
1. Verify exact-head CI for fix commit b603dd83d49d247513a6598e4d82a7108263dd91; confirm connectedDebugAndroidTest passes and review its generated logs/screenshots.
2. If CI passes, install only the newly generated APK and verify saving/opening XLSX, DOCX, PDF, and CSV on the user's tablet; earlier app installation/navigation verification need not be repeated.
3. Keep the report feature isolated; do not merge until CI, actual file-opening tests, review, and explicit user approval.
4. Continue separate work on Room migrations, encrypted backup/restore, data retention, monetary types, reminders, AI studio/failover, and Android/Web/Windows integration.