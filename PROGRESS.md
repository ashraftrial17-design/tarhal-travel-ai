# Tarhal AI — Project Progress

## Project goal
ترحال AI منصة موحدة لإدارة السفر والسياحة والعملاء والفروع والعمليات المالية على Android وWeb وWindows، ببيانات مشتركة ومزامنة آمنة.

## Current status
- Repository: ashraftrial17-design/tarhal-travel-ai.
- Integration target: integration/tarhal-unified-platform.
- Current planning branch: planning/tarhal-unified-execution-map-20261229.
- Added docs/UNIFIED_EXECUTION_MAP.md as the consolidated execution map; planning-only, no merge performed.
- PR #30 merged: CSV formula neutralization after leading whitespace (520a24fdbc0f2aeeb59da978029d234bcc506182).
- PR #29 merged: Android Integration CI workflow (29c1706846e33011bffd8551625769a6d776b009).
- PR #26 merged: safe CSV export foundation (8868c861d5e429fe796dee8f5b8655261830ac05).
- PR #28 merged: settings center, global button scaling, original-logo verification in JSON backup (11f34d20d8151c5d865a2a19b2ebe0717b787453).
- Prior CI succeeded for #28/#30 and integration runs 52543173959 and 52544060270. Latest integration docs head still needs current CI confirmation.
- PR #34 open Draft: branded Excel/Word/PDF + CSV; Android only. Exact-head CI was reported successful in prior audit; physical-device file-opening tests remain pending.
- PR #36 open Draft: editable traveler follow-up message shared by copy/WhatsApp/SMS draft; no auto-send. Exact-head CI was reported successful in prior audit; physical-device tests remain pending.
- PR #35 open: retention/deletion changes. Its role-based deletion language conflicts with the standing owner-only final-deletion rule; do not approve/merge until reconciled and tested.
- Older export PRs #31–#33 and divergent #27 must not be merged wholesale. #23/#24 work was selectively ported through #28. #15/#18 target Main and are not approved for integration.
- Release signing was completed and locally verified previously; do not repeat absent a new release artifact.

## Binding decisions
- Feature/planning branches only; no Main merge, force-push, or history rewrite.
- No merge to integration without explicit user approval.
- No Supabase/production/schema/migration/financial-ledger changes without separate approval.
- Preserve existing functionality; additive changes only; test dependencies and overlaps first.
- Multi-organization and multi-branch isolation is required.
- Owner alone authorizes final deletion; archive/restore preferred; preserve linked bookings, tickets, payments and history.
- Client and traveler are separate entities; one client may relate to multiple travelers.
- A service may be independent of a booking, but cannot be assigned to a customer until defined and published in the organization's service offers. Define fields, requirements, prices, statuses and attachments first; then create one service request, independent or booking-linked, without duplication.
- General client follow-up differs from booking-specific follow-up; maintain auditable contact history.
- AI prepares and suggests only; sensitive actions require approval. WhatsApp/SMS remain manual user-send drafts.
- Accounting: accrual + double-entry, USD base with SAR, fixed precision (no Double). Offline financial actions remain pending until authorized.
- Preserve original logo unchanged and verify SHA-256. Arabic RTL primary; IBM Plex Sans Arabic.
- Backup must be encrypted, restorable and recovery-tested; export is not backup.

## Important files
- PROGRESS.md — authoritative status; update after each completed task, keep under 100 lines.
- CLAUDE.md — session workflow rules.
- docs/UNIFIED_EXECUTION_MAP.md — task dependencies, work batches and acceptance evidence.
- app/build.gradle.kts — Android build and release signing.
- app/src/main/java/com/tirhal/ai/data/local/TirhalDatabase.kt and DatabaseProvider.kt — Room version/migration.
- app/src/main/java/com/tirhal/ai/export/CsvEncoder.kt and app/src/test/java/com/tirhal/ai/CsvEncoderTest.kt — safe CSV export.
- app/src/main/java/com/tirhal/ai/ui/screens/ReportsAnalyticsScreen.kt — reports/export UI.
- app/src/main/java/com/tirhal/ai/ui/screens/SettingsScreen.kt — settings and JSON import/export.

## Open risks / pending evidence
- Latest APK physical-device acceptance not evidenced; emulator smoke tests passed on earlier workflows.
- Visually verify dark mode, font/button scaling, exports, JSON import/export and logo on physical phone.
- Signed production Release artifact not verified; CI Release output is unsigned.
- Preferences are device-local; cross-device/account/org policy sync unverified.
- JSON import/export is not encrypted backup/restore; Android Auto Backup remains disabled.
- Logo across all export formats requires physical file validation.
- Monetary fields still use Double; propose reviewed fixed-precision migration, no schema/ledger write without approval.
- Room exportSchema=false. Historical v1 source baseline: 26d60fcb51691b608be91e3d0dd40e107e04835e; v2/MIGRATION_1_2 introduced at f211b77009fdca8d661327060709aec56dd84308. Generated v1 schema fixture and migration tests remain missing.
- ClientsScreen currently has a 5-second undo then calls ClientDao.deleteClient(); BookingEntity clientId and TicketEntity bookingId/travelerId use CASCADE; TravelerEntity.clientId uses SET_NULL. This risks linked-history loss; no remediation applied.
- Events/reminders, media studio, AI quota/failover and Android/Web/Windows shared-data acceptance remain open.

## Next execution
1. Refresh exact PR heads, review threads and CI for #34/#35/#36.
2. In parallel, inspect Room v1→v2 source and build configuration; generate official schema fixture only in an isolated branch, then add migration tests.
3. Review #35 DAO/entity paths and propose owner-only archive/restore behavior; no destructive/schema changes until approved.
4. Inspect CRM/service entities, screens and DAOs; implement only missing functionality against the published-offer prerequisite.
5. Run joint Android phone + Web + Windows acceptance, shared organization data, offline/reconnect, exports, follow-up, permissions, archive/restore and audit history.
