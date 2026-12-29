# Tarhal AI — Project Progress

## Project goal
ترحال AI منصة لإدارة السفر والسياحة والعملاء والفروع والعمليات المالية.
الهدف تشغيل Android وWeb وWindows ببيانات موحدة، مع عمل محلي آمن ومزامنة مضبوطة.

## Current status
- Repository: ashraftrial17-design/tarhal-travel-ai.
- Integration base: integration/tarhal-unified-platform.
- Active work branch: integration/tarhal-batch-implementation.
- PR #26 is an open, mergeable draft against the integration branch; not merged.
- CSV encoder exists at app/src/main/java/com/tirhal/ai/export/CsvEncoder.kt and is used by ReportsAnalyticsScreen; unit tests cover UTF-8 BOM, Arabic text, quotes, commas, and multiline fields.
- PR #26 Android CI passed on commit 46661e5 (2026-12-28): unit tests, debug APK, unsigned release APK, debug signature check. CI covers PRs into Main and integration/**.
- CI now has an emulator smoke test (API 30, .github/scripts/smoke-test.sh, uses reactivecircus/android-emulator-runner@v2). It passed on 6f03555: the debug APK installed, launched to the Arabic home screen and did not crash. Other screens and the CSV export button were not exercised.
- CSV encoder output opened in LibreOffice (not Excel) with Arabic intact; neutralized formulas show a visible leading apostrophe.
- Release signing applies only when TARHAL_RELEASE_STORE_FILE is set; a signed release build was not verified.
- CSV encoder neutralizes spreadsheet formulas (covered by CsvEncoderTest).
- PR #23 (export branding) is an open draft targeting Main. Its diff adds the unchanged official logo with SHA-256 validation, embeds it in JSON backup metadata, and changes CSV report delivery to a ZIP bundle containing CSV, logo, and manifest.
- PR #24 (settings center) is an open draft targeting Main. Its feature branch has 59 commits ahead and 7 behind the integration branch; do not retarget/merge without history and conflict reconciliation.
- PR #23 and PR #24 both modify SettingsScreen; PR #23 and PR #26 both modify ReportsAnalyticsScreen; PR #24 modifies Theme.kt. Reconcile overlapping files manually, not by blind merge.
- PR #24's current UI states preferences are device-local. Theme mode, primary color, and font scale are applied; button scale is saved and previewed only, not applied globally.
- Current integration branch Manifest has allowBackup=false and backup XML excludes app data domains. This blocks Android Auto Backup/device transfer; retain only after a separate safe recovery design is implemented.
- No notification/WorkManager/AlarmManager implementation was found by code search on the repository default branch; verify feature branches before concluding it is absent everywhere.
- No changes to Main, Supabase, schema, migrations, or financial records in this batch.

## Key decisions and rationale
- Keep implementation on integration/feature branches; never merge to Main without explicit approval.
- Do not change Supabase, schemas, migrations, or financial ledgers without separate review and approval.
- AI assistant may read, analyze, and suggest; execution requires user approval.
- Support multiple organizations and branches with organization/branch-scoped access.
- Offline operations are supported, but financial posting/approval remains pending until authorized synchronization.
- Financial model: accrual accounting, double-entry, USD base with SAR support; avoid floating-point money.
- Preserve the approved original Tarhal logo unchanged; verify its SHA-256 before export.
- Arabic RTL is primary; IBM Plex Sans Arabic is the selected UI font.
- AI providers require capability-aware routing, quota tracking, and failover.
- Backups must be encrypted, restorable, and recovery-tested; exports alone are not backups.

## Important files
- PROGRESS.md — current session handoff; replace stale status after each completed task.
- CLAUDE.md — requires reading and updating PROGRESS.md every session/task.
- app/build.gradle.kts — Android build and release signing configuration.
- .gitignore — ignores local build output and signing-secret files.
- app/src/main/java/com/tirhal/ai/export/CsvEncoder.kt — reusable UTF-8 CSV encoder.
- app/src/test/java/com/tirhal/ai/CsvEncoderTest.kt — CSV encoder unit tests.
- app/src/main/java/com/tirhal/ai/ui/screens/ReportsAnalyticsScreen.kt — report CSV export integration.
- app/src/main/java/com/tirhal/ai/ui/screens/SettingsScreen.kt — current settings and JSON export/import.
- app/src/main/java/com/tirhal/ai/ui/theme/Theme.kt — current fixed light theme on active integration branch.
- app/src/main/AndroidManifest.xml — Android components, backup and network flags.
- app/src/main/res/xml/backup_rules.xml and data_extraction_rules.xml — current Android backup exclusions.

## Open issues and failed/unverified attempts
- Booking amounts are stored and exported as Double, against the no-floating-point-money decision; changing it needs schema approval.
- PR #23 and PR #24 target Main, not the approved integration branch; both are drafts and not merged.
- PR #23 changes the user-facing CSV export to ZIP. This needs explicit UX acceptance and compatibility review before adoption.
- PR #24's button-size setting is not globally applied; its preferences are device-local, not cross-device/account synchronized.
- PR #24's feature branch diverges from integration (59 ahead, 7 behind); blind retargeting risks importing unrelated history.
- PR #15 remains open and mergeable=false; PR #18 remains open. Review security/backup overlaps before any adoption.
- Existing JSON export/import is not a complete encrypted backup and restore workflow.
- Android backup exclusions and allowBackup=false need a deliberate decision after tested backup/restore exists.
- Official-logo branding is not integrated into the active branch or verified across all export formats.
- Notifications/events and scheduled reminders are not verified on the active branch.
- Image/video studio and AI provider quota/failover routing are not implemented/verified on the active branch.
- Android/Web/Windows shared-data integration and end-to-end acceptance tests remain open.
- GitHub OAuth/device sign-in previously had intermittent failures; later push succeeded. Do not repeat authentication troubleshooting unless it fails again.

## Next step
Create a follow-up branch from integration/tarhal-batch-implementation. Port PR #23 branding with the CSV encoder (ZIP packaging of the CSV report needs user acceptance first), then PR #24 settings with a globally applied button size. Keep CI green; keep Main and Supabase untouched. No APK has been tried on a physical device yet.
