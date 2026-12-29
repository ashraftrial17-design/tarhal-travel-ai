# Tarhal AI — Project Progress

## Project goal
ترحال AI منصة لإدارة السفر والسياحة والعملاء والفروع والعمليات المالية.
الهدف تشغيل Android وWeb وWindows ببيانات موحدة، مع عمل محلي آمن ومزامنة مضبوطة.

## Current status
- Repository: ashraftrial17-design/tarhal-travel-ai.
- Integration base: integration/tarhal-unified-platform.
- PR #26 (integration/tarhal-batch-implementation): CSV encoder with formula neutralization, CI for integration/**, optional release signing. Draft, not merged, CI passed.
- PR #28 (integration/tarhal-batch-followup, active work branch, stacked on #26): draft, not merged. CI passed on b7fedf6: unit tests, debug and unsigned release APK, 5 instrumented tests and launch smoke test on an API 30 emulator.
- PR #28 ports PR #24 settings; button scale now applies to Button, OutlinedButton, TextButton, IconButton and FloatingActionButton (not chips or navigation items). Preferences are device-local.
- PR #28 ports PR #23 logo (SHA-256 verified) into JSON backup only; CSV report stays a plain CSV (no ZIP).
- PR #23 and PR #24 are superseded by #28 but remain open; closing them needs the user's decision.
- No changes to Main, Supabase, schema, migrations, or financial records.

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
- app/src/main/java/com/tirhal/ai/ui/theme/Theme.kt — applies theme, color, font and button scale from settings.
- app/src/main/java/com/tirhal/ai/ui/components/ScaledButtons.kt — button wrappers; use them for new buttons.
- app/src/main/AndroidManifest.xml — Android components, backup and network flags.
- app/src/main/res/xml/backup_rules.xml and data_extraction_rules.xml — current Android backup exclusions.

## Open issues and failed/unverified attempts
- Not tried on a physical device; dark mode, large button/font scales and the export buttons were not checked visually.
- A signed release build was not verified.
- Booking amounts are stored and exported as Double, against the no-floating-point-money decision; changing it needs schema approval.
- PR #15 and PR #18 remain open; review security/backup overlaps before any adoption.
- JSON export/import is not a complete encrypted backup and restore workflow.
- allowBackup=false and backup exclusions need a deliberate decision after tested backup/restore exists.
- Logo branding is not verified across all export formats.
- Notifications/events and scheduled reminders are not verified as implemented.
- Image/video studio and AI provider quota/failover routing are not verified on this branch.
- Android/Web/Windows shared-data integration and end-to-end acceptance tests remain open.

## Next step
User tries the PR #28 debug APK on a phone and decides whether to merge #26 then #28 into integration/tarhal-unified-platform. After that, design notifications/events. Keep Main and Supabase untouched.
