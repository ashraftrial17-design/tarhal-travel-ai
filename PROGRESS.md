# Tarhal AI — Project Progress

## Project goal
ترحال AI منصة لإدارة السفر والسياحة والعملاء والفروع والعمليات المالية.
الهدف تشغيل Android وWeb وWindows ببيانات موحدة، مع عمل محلي آمن ومزامنة مضبوطة.

## Current status
- Repository: ashraftrial17-design/tarhal-travel-ai.
- Stable integration target: integration/tarhal-unified-platform (PR #29 CI workflow merged at 29c1706846e33011bffd8551625769a6d776b009).
- Active isolated branch: integration/safe-reconciliation-20261228; PR #27 targets integration, not Main.
- PR #27 head before this progress update: bf1fd75871a3eacc5e7ec758570b016382838504; exactly 5 implementation/documentation paths before the progress-only update.
- PR #27 is open, unmerged, and mergeable=true. CSV encoder is integrated into the existing reports export.
- Local verification on the checked-out branch: ./gradlew.bat testDebugUnitTest assembleDebug completed with BUILD SUCCESSFUL. The tracked working tree was clean; one unrelated untracked text patch file remained.
- This local run validates unit tests and debug APK assembly for the checked-out tracked source. Release assembly and release signing were not part of this run.
- PR #29 merged successfully into integration (merge commit 29c1706846e33011bffd8551625769a6d776b009). Android Integration CI run 52535862314 on that merge commit completed successfully: unit tests and debug APK assembly both passed. PR #27's prior exact head still has no pull_request run; this progress-only commit is intended to trigger the newly enabled PR validation.
- The separate Android Integration CI workflow now runs on pull requests targeting integration/tarhal-unified-platform and pushes to that branch.
- The CI workflow is present on the integration base; updating this PR branch after the workflow merge should trigger exact-head validation.
- Historical validation: PR #23 head c399968e... run #66 completed successfully; PR #24 head df9ed07a... run #82 completed successfully; PR #26 head d3ba8c80... run #94 completed successfully. These runs validate those exact historical heads, not the combined PR #27 head.
- PR #23 is one commit ahead and 7 behind integration; it includes the complete branding unit (helper, Android binary logo, test fixture, tests, docs) but changes report delivery from CSV to ZIP. Keep standalone CSV unless that UX change is explicitly approved.
- PR #24 is 59 commits ahead and 7 behind integration; its 25-file settings implementation is validated on its own head, but must be selectively ported rather than retargeted/merged wholesale.
- PR #26 is a separate draft against integration and overlaps PR #27 on CSV files; do not merge both CSV implementations.
- No Main, Supabase, schema, migration, or financial data changes have been made.

## Key decisions and rationale
- Keep work on integration/feature branches; do not merge to Main without explicit user approval.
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
- app/src/main/java/com/tirhal/ai/export/CsvEncoder.kt — UTF-8 CSV encoder with formula-prefix neutralization.
- app/src/test/java/com/tirhal/ai/CsvEncoderTest.kt — encoder unit tests.
- app/src/main/java/com/tirhal/ai/ui/screens/ReportsAnalyticsScreen.kt — reports screen using CsvEncoder.
- app/src/main/java/com/tirhal/ai/ui/screens/SettingsScreen.kt — current JSON backup/export and settings.
- app/src/main/java/com/tirhal/ai/ui/theme/Theme.kt — current theme; PR #24 proposes configurable appearance.
- app/src/main/AndroidManifest.xml and app/src/main/res/xml/*backup* — current Android backup policy.

## Open issues and unverified work
- Await a fresh pull_request CI run for PR #27 after this progress-only update; do not merge until its exact head passes.
- The current Android workflow includes release assembly, but the local verification recorded above did not run assembleRelease.
- PR #23 branding can be ported as a complete dependency unit, but report ZIP must be an additional branded export option, not a replacement for standalone CSV without approval.
- PR #23 and #27 both touch ReportsAnalyticsScreen; compose changes manually and preserve CsvEncoder and all existing report fields.
- PR #23 and #24 both touch SettingsScreen; compose changes manually and preserve backup/settings behavior.
- PR #24's button-size preference is preview-only; global application is unverified. Preferences are local, not cross-device/account synchronized.
- Existing Android backup policy disables Auto Backup and excludes app data domains. Do not relax it until encrypted backup/restore is implemented and recovery-tested.
- PR #15 and #18 require security/backup overlap review before any integration.
- Existing JSON export/import is not a complete encrypted backup/restore workflow.
- Notifications/events, image/video studio, AI provider quota/failover routing, and Android/Web/Windows shared-data integration are not verified complete.

## Next step
After exact-head CI passes, merge PR #27 into integration only (user approved); preserve CSV behavior. Then selectively port PR #23's complete branding unit and PR #24 settings in dependency-aware batches. Never merge to Main without separate approval.
