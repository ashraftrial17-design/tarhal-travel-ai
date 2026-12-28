# Tarhal AI — Project Progress

## Project goal
ترحال AI منصة لإدارة السفر والسياحة والعملاء والفروع والعمليات المالية.
الهدف تشغيل Android وWeb وWindows ببيانات موحدة، مع عمل محلي آمن ومزامنة مضبوطة.

## Current status
- Repository: ashraftrial17-design/tarhal-travel-ai.
- Stable integration line: integration/tarhal-unified-platform.
- Previous implementation line: integration/tarhal-batch-implementation.
- New isolated reconciliation branch: integration/safe-reconciliation-20261228, created from the exact head of integration/tarhal-batch-implementation (4f4c3c8606910bc7a85e8d620b6509575e1320b6).
- CLAUDE.md exists at repository root and requires reading/updating PROGRESS.md; its instructions were verified on this branch.
- Branding integration is not yet committed: the PR #23 helper depends on a binary Android raw resource and matching test fixture; do not add the helper alone.
- PR #23 (branding), PR #24 (settings), and PR #26 (CSV) remain open drafts; none was merged or retargeted.
- PR #23 feature diff: branding helper with SHA-256 logo validation, JSON backup metadata, ZIP containing CSV/logo/manifest, resource and tests/docs.
- PR #24 feature diff: DataStore settings architecture, theme/appearance controls, tests, dependency updates and workflow changes; branch diverges significantly and includes 59 commits ahead and 15 behind the current batch branch.
- PR #26 adds an RFC-4180-style UTF-8 CSV encoder and tests; its ReportsAnalyticsScreen changes overlap with PR #23.
- PR #23 and #24 both change SettingsScreen; PR #23 and #26 both change ReportsAnalyticsScreen. Port these files by manual composition, not whole-file replacement.
- Existing branch Android Manifest disables Auto Backup and backup XML excludes app data domains. Do not relax these until a verified encrypted backup/restore design exists.
- CI and Android build for the relevant PR heads have not been verified in this session.
- No Main, Supabase, schema, migration, or financial data changes have been made.

## Key decisions and rationale
- Keep all work on integration/feature branches; do not merge to Main without explicit approval.
- Never force-push or rewrite existing branch history.
- Preserve all existing behavior; prefer additive, file-by-file integration with tests.
- Do not change Supabase, schemas, migrations, or financial ledgers without separate review and approval.
- AI assistant may read, analyze, and suggest; execution requires user approval.
- Support multiple organizations and branches with organization/branch-scoped access.
- Offline financial posting/approval remains pending until authorized synchronization.
- Financial model: accrual accounting, double-entry, USD base with SAR support; avoid floating-point money.
- Preserve the approved original Tarhal logo unchanged; verify SHA-256 before export.
- Arabic RTL is primary; IBM Plex Sans Arabic is the selected UI font.
- AI providers require capability-aware routing, quota tracking, and failover.
- Backups must be encrypted, restorable, and recovery-tested; exports alone are not backups.

## Important files
- PROGRESS.md — current session handoff; replace stale status after each completed task.
- CLAUDE.md — verified at repository root; requires reading and updating PROGRESS.md every session/task.
- app/build.gradle.kts — Android build and release signing configuration.
- .gitignore — ignores local build output and signing-secret files.
- app/src/main/java/com/tirhal/ai/export/CsvEncoder.kt — UTF-8 CSV encoder from PR #26.
- app/src/test/java/com/tirhal/ai/CsvEncoderTest.kt — CSV encoder tests from PR #26.
- app/src/main/java/com/tirhal/ai/ui/screens/ReportsAnalyticsScreen.kt — shared integration point for CSV and branded export.
- app/src/main/java/com/tirhal/ai/ui/screens/SettingsScreen.kt — shared integration point for JSON backup and settings.
- app/src/main/java/com/tirhal/ai/ui/theme/Theme.kt — current theme; PR #24 proposes user-configurable appearance.
- app/src/main/AndroidManifest.xml and app/src/main/res/xml/*backup* — current Android backup policy.

## Open issues and failed/unverified attempts
- No application feature files have been transplanted into this branch yet. A proposed additive transplant was paused before writing because the GitHub connector exposed no base-tree SHA needed to add the binary logo resource safely; no partial or uncompilable helper was committed.
- PR #23's ZIP export changes the user-facing format from CSV to ZIP; compatibility and user expectation need explicit acceptance.
- PR #23's ReportsAnalyticsScreen still manually concatenates CSV fields; it does not use the existing CsvEncoder. CsvEncoder itself quotes fields and escapes quotes but does not neutralize spreadsheet formula prefixes; test/fix CSV injection before claiming safe spreadsheet export.
- PR #23 branding helper, binary logo resource, test fixture, and docs were fetched and inspected, but were not committed to avoid a partial resource dependency.
- PR #24's button-size preference was reported as preview-only, not globally applied.
- PR #24's preferences are device-local; cross-device/account synchronization is not delivered.
- PR #24's large divergence makes blind merge or PR retargeting unsafe.
- PR #15 is reported mergeable=false; PR #18 also needs security/backup overlap review.
- Existing JSON export/import is not a complete encrypted backup/restore workflow.
- Notifications/events and scheduled reminders are not verified on the active branch.
- Image/video studio and AI provider quota/failover routing are not verified on the active branch.
- Android/Web/Windows shared-data integration and end-to-end acceptance tests remain open.

## Next step
Obtain a safe Git tree update path for the binary logo and test fixture, then port the complete PR #23 branding unit. Reconcile ReportsAnalyticsScreen additively: preserve every report field, use CsvEncoder with spreadsheet-formula neutralization, and package the verified CSV/logo/manifest in ZIP. Then port PR #24 settings in dependency-aware batches, apply button sizing globally, and run Android tests/build.
