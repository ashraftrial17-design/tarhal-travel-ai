# Tarhal AI — Project Progress

## Project goal
ترحال AI منصة لإدارة السفر والسياحة والعمليات المالية والعملاء والفروع.
الهدف تشغيل Android وWeb وWindows على بيانات موحدة، مع عمل محلي آمن ومزامنة مضبوطة.

## Current status
- Working repository: ashraftrial17-design/tarhal-travel-ai.
- Active integration line: integration/tarhal-unified-platform.
- Current implementation branch: integration/tarhal-batch-implementation (based on the integration branch).
- PR #26: draft integration PR for the CSV export foundation; not merged.
- CSV encoder added with UTF-8 BOM and escaping for quotes, commas, and multiline fields.
- Reports CSV export routed through the encoder; unit tests added for Arabic text and CSV escaping.
- CI result for PR #26 has not been confirmed in the available checks; do not call the change tested until CI passes.
- Android release signing configuration was committed and pushed earlier; signing secrets are environment variables and must never be committed.
- No changes to Main or Supabase were made in the current batch.

## Key decisions and rationale
- Keep work on integration/feature branches; never change Main without explicit approval.
- No database schema, migration, Supabase, or financial-ledger changes without separate review and approval.
- Tarhal AI assistant may read, analyze, and suggest; execution requires user approval.
- Multi-organization and multi-branch access is required; scope data by organization and branch.
- Offline work is supported, but financial posting/approval remains pending until authorized synchronization.
- Financial model: accrual accounting, double-entry, USD base currency with SAR support; avoid floating-point money.
- Use the approved original Tarhal logo unchanged; preserve its proportions and colors in all exports.
- Arabic RTL is the primary interface; IBM Plex Sans Arabic is the chosen UI font.
- AI providers should support capability-aware routing and failover when a provider quota or service is unavailable.
- Backups must be recoverable and tested; never claim backup readiness based on export files alone.

## Important files
- `app/build.gradle.kts` — Android build types and release signing configuration.
- `.gitignore` — excludes local build output and signing-secret files.
- `app/src/main/java/com/tirhal/ai/export/CsvEncoder.kt` — shared UTF-8 CSV encoding and escaping.
- `app/src/test/java/com/tirhal/ai/CsvEncoderTest.kt` — CSV encoding tests.
- `app/src/main/java/com/tirhal/ai/ui/screens/ReportsAnalyticsScreen.kt` — reports UI and CSV export integration.
- `app/src/main/java/com/tirhal/ai/ui/theme/Theme.kt` — Android theme integration; inspect current branch before editing.
- `app/src/main/AndroidManifest.xml` — Android app components and permissions; inspect before changing backup/security settings.

## Open issues and failed/unverified attempts
- PR #26 CI status and actual Android build/test result are not confirmed.
- Settings work exists in earlier PR #24, but button-size settings were reported as stored without being applied consistently to all controls.
- User/device settings scope and cross-device synchronization need a verified design; do not assume they are complete.
- Backup exclusions/security changes in earlier PRs #15/#18 require reconciliation with a tested encrypted backup and restore path.
- Export branding must be verified across every supported export format using the approved original logo.
- Notifications/events module is not yet verified as implemented.
- Image/video creative studio and provider quota/failover routing are not yet verified as implemented.
- Android/Web/Windows shared-data integration and end-to-end acceptance tests remain open.
- Earlier GitHub OAuth/device sign-in attempts were intermittent; a later push reported Everything up-to-date and remote branch SHA matched commit 1a801c5. Do not repeat authentication troubleshooting unless it fails again.

## Next step
Inspect PR #26 and its CI checks on the current branch; run Android unit tests/build, fix any failures, and update this file with the verified result. Then reconcile settings, export branding, and backup/restore as one reviewed integration batch. Keep all changes off Main and do not touch Supabase.
