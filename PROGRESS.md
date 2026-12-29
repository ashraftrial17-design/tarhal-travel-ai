# Tarhal AI — Project Progress

## Project goal
ترحال AI منصة لإدارة السفر والسياحة والعملاء والفروع والعمليات المالية.
الهدف تشغيل Android وWeb وWindows ببيانات موحدة، مع عمل محلي آمن ومزامنة مضبوطة.

## Current status
- Repository: ashraftrial17-design/tarhal-travel-ai.
- Stable integration target: integration/tarhal-unified-platform (base SHA verified: 1a801c5e707e5636a11e5200c9a43b7ab5efaec6).
- Active isolated branch: integration/safe-reconciliation-20261228; PR #27 targets the integration branch, not Main.
- Live comparison: active branch is 21 commits ahead and 0 behind the integration target; exactly 5 paths differ: CLAUDE.md, PROGRESS.md, CsvEncoder.kt, ReportsAnalyticsScreen.kt, and CsvEncoderTest.kt.
- CLAUDE.md exists at repository root and requires reading/updating this file; its instructions were verified.
- PR #27 is open, not merged, and currently reports mergeable=true. Latest head before this progress update: 651a484525f0ff05f3fcd468fdb85ab0c7d28b50.
- CSV encoder is present and integrated into the existing reports export; Arabic text, quoting, multiline values, UTF-8 BOM, formula-prefix neutralization, and negative-number preservation have unit tests authored.
- Branding integration is not committed: PR #23 helper depends on the original binary Android resource and matching test fixture; do not add the helper alone.
- PR #23, #24, #26, #15, and #18 remain separate open PRs; do not assume they are merged. PR #15 previously reported mergeable=false and needs a fresh check before any future action.
- Current CI evidence for PR #27 head: zero pull_request workflow runs and zero combined status entries. This is not a passing build.
- Android workflow currently filters pull_request targets to Main only; PR #27 targets integration/tarhal-unified-platform, so the existing workflow does not automatically validate this PR. Its push filter also excludes the active integration branch.
- No Main, Supabase, schema, migration, or financial data changes have been made.

## Key decisions and rationale
- Keep work on integration/feature branches; do not merge to Main without explicit user approval.
- Never force-push or rewrite existing branch history.
- Preserve existing behavior; prefer additive, file-by-file integration with tests.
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
- app/src/main/java/com/tirhal/ai/export/CsvEncoder.kt — UTF-8 CSV encoder with formula-prefix neutralization.
- app/src/test/java/com/tirhal/ai/CsvEncoderTest.kt — encoder unit tests.
- app/src/main/java/com/tirhal/ai/ui/screens/ReportsAnalyticsScreen.kt — existing reports screen integrated with CsvEncoder.
- app/src/main/java/com/tirhal/ai/ui/screens/SettingsScreen.kt — shared integration point for JSON backup and settings.
- app/src/main/java/com/tirhal/ai/ui/theme/Theme.kt — current theme; PR #24 proposes configurable appearance.
- app/src/main/AndroidManifest.xml and app/src/main/res/xml/*backup* — current Android backup policy.

## Open issues and unverified work
- PR #27 has not been built or tested on its current head; the existing Android workflow branch filter excludes the integration target. Arrange a valid CI run or execute the Android test/build commands locally before merge.
- PR #23's ZIP export changes the user-facing format from CSV to ZIP; compatibility and user expectation need acceptance. Preserve a standalone CSV option unless product behavior is explicitly approved.
- PR #23 and #26 both touch ReportsAnalyticsScreen; compose changes manually and preserve all existing report fields and behavior.
- PR #23 and #24 both touch SettingsScreen; compose changes manually and preserve backup/settings functions.
- PR #23 branding helper, original binary logo resource, test fixture, and docs were inspected but are not committed to this branch; transfer the complete dependency unit together.
- PR #24's button-size preference was reported as preview-only; global application is still unverified.
- PR #24 preferences are device-local; cross-device/account synchronization is not delivered.
- Existing Android backup policy disables Auto Backup and excludes app data domains. Do not relax it until encrypted backup/restore is implemented and recovery-tested.
- PR #15 and #18 require security/backup overlap review before any integration.
- Existing JSON export/import is not a complete encrypted backup/restore workflow.
- Notifications/events, image/video studio, AI provider quota/failover routing, and Android/Web/Windows shared-data integration are not verified as complete.
- No application feature work from PR #23/#24 has been transplanted yet; the current feature code on this branch is the CSV export foundation only.

## Next step
Resolve CI coverage for integration-target PRs and obtain a passing Android unit-test/debug-build result for the exact PR head. Then port the complete PR #23 branding dependency unit (including the unchanged original binary logo and test fixture), compose its export changes with CsvEncoder without removing standalone CSV, and only then port PR #24 in dependency-aware batches.