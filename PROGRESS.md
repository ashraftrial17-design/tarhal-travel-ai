# Tarhal AI — Project Progress

## Project goal
ترحال AI منصة لإدارة السفر والسياحة والعملاء والفروع والعمليات المالية.
الهدف تشغيل Android وWeb وWindows ببيانات موحدة، مع عمل محلي آمن ومزامنة مضبوطة.

## Current status
- Repository: ashraftrial17-design/tarhal-travel-ai.
- Integration base: integration/tarhal-unified-platform.
- Active work branch: integration/tarhal-batch-implementation.
- PR #26 is open as a draft against the integration branch; it is not merged.
- PR #26 head: 654d9dd937f1521ab6df94b6dd72c098690f0bf1.
- CSV encoder exists at app/src/main/java/com/tirhal/ai/export/CsvEncoder.kt; it adds UTF-8 BOM and escapes quotes, commas, and multiline fields.
- ReportsAnalyticsScreen uses the encoder; unit tests were added in CsvEncoderTest.kt.
- GitHub Actions workflow-runs and combined-status queries returned no runs/status entries for the PR #26 head. CI is therefore unverified, not passed.
- Earlier release-signing configuration was committed and pushed; signing secrets must remain environment-only and out of Git.
- No Main or Supabase changes were made in this batch.

## Key decisions and rationale
- Keep implementation on integration/feature branches; never merge to Main without explicit approval.
- Do not change Supabase, schemas, migrations, or financial ledgers without separate review and approval.
- AI assistant may read, analyze, and suggest; execution requires user approval.
- Support multiple organizations and branches with organization/branch-scoped access.
- Offline operations are supported, but financial posting/approval remains pending until authorized synchronization.
- Financial model: accrual accounting, double-entry, USD base with SAR support; avoid floating-point money.
- Preserve the approved original Tarhal logo unchanged in all outputs.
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
- app/src/main/java/com/tirhal/ai/ui/screens/SettingsScreen.kt — existing settings and JSON export/import screen.
- app/src/main/java/com/tirhal/ai/ui/theme/Theme.kt — current theme implementation on this branch.
- app/src/main/AndroidManifest.xml — app components and backup/security flags.
- app/src/main/res/xml/backup_rules.xml and data_extraction_rules.xml — current Android backup exclusions.

## Open issues and unverified work
- PR #26 has no reported CI runs/status entries; Android build and tests have not been verified here.
- PR #23 (export branding) and PR #24 (settings center) remain separate open draft PRs targeting Main; their code is not present in the current implementation branch.
- PR #15 and PR #18 remain separate open draft PRs targeting Main; PR #15 currently reports mergeable=false.
- Current branch Manifest sets allowBackup=false, and both backup rule files exclude root, files, database, shared preferences, and external data. This is not a complete user backup/restore solution.
- SettingsScreen currently contains manual JSON export/import; it is not equivalent to encrypted full backup and tested restore.
- Theme.kt on this branch currently applies a fixed light color scheme; full user-controlled theme integration is not present here.
- Button-size setting application across all controls is not verified.
- Export branding using the official logo across every export format is not verified on this branch.
- Notifications/events module and scheduled reminders are not verified as implemented.
- Image/video studio and provider quota/failover routing are not verified as implemented.
- Android/Web/Windows shared-data integration and end-to-end acceptance tests remain open.
- OAuth/device sign-in previously had intermittent failures; a later Git push succeeded. Do not repeat authentication troubleshooting unless it fails again.

## Next step
Reconcile PR #23 and PR #24 changes into a reviewed integration branch (without merging Main), then implement and test a safe encrypted backup/restore path before changing Android backup exclusions. Keep Supabase untouched and update this file after each completed task.
