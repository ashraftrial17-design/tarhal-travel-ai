# Tarhal AI — Project Progress

## Project goal
منصة موحدة لإدارة السفر والسياحة والعملاء والفروع والعمليات المالية على Android وWeb وWindows، ببيانات مشتركة ومزامنة آمنة.

## Current status
- Repository: ashraftrial17-design/tarhal-travel-ai.
- Integration target: integration/tarhal-unified-platform.
- Current planning branch: planning/tarhal-unified-execution-map-20261229.
- Added docs/UNIFIED_EXECUTION_MAP.md; it is planning/review work only and has not been merged.
- PR #30 merged: CSV formula neutralization after leading whitespace (520a24fdbc0f2aeeb59da978029d234bcc506182).
- PR #29 merged: Android Integration CI workflow (29c1706846e33011bffd8551625769a6d776b009).
- PR #26 merged: safe CSV export foundation (8868c861d5e429fe796dee8f5b8655261830ac05).
- PR #28 merged: settings center, global button scaling and original-logo verification in JSON backup (11f34d20d8151c5d865a2a19b2ebe0717b787453).
- PR #34 exact head 8200ee4: Android Integration CI 52549082768 and APK Packaging 52549082714 succeeded; physical-device file-opening tests pending.
- PR #36 exact head f323fe3: Android Integration CI 52552918991 and APK Packaging 52552918844 succeeded; physical-device follow-up tests pending.
- PR #35 exact head e3218cd: Android Integration CI 52550141500 and APK Packaging 52550141612 succeeded. It removes delete UI and DAO hard-delete methods as a temporary fail-closed lock; no schema/rows changed. Review comment 6548530206 records conflict with owner-only final deletion. Do not merge yet.
- Older export PRs #31–#33 and divergent #27 must not be merged wholesale. #23/#24 work was selectively ported through #28. #15/#18 target Main and are not approved. Release signing was previously verified; do not repeat absent a new artifact.

## Binding decisions
- Feature/planning branches only; no Main merge, force-push or history rewrite. No integration merge without explicit approval.
- No Supabase/production/schema/migration/financial-ledger changes without separate approval.
- Multi-organization and multi-branch isolation is required.
- Owner alone authorizes final deletion. Archive/restore may be delegated; preserve bookings, tickets, payments and history.
- Client and traveler are distinct entities; one client may relate to multiple travelers.
- A service may be independent of booking, but cannot be assigned until defined and published in the organization's service offers. Define fields, requirements, prices, statuses and attachments first; create one request, independent or booking-linked, without duplication.
- General client follow-up differs from booking-specific follow-up; maintain append-only auditable contact history.
- AI prepares/suggests only; WhatsApp/SMS remain user-reviewed drafts with no auto-send.
- Accounting: accrual + double-entry, USD base with SAR, fixed precision (no Double). Offline financial actions remain pending until authorized.
- Preserve original logo unchanged and verify SHA-256. Arabic RTL primary; IBM Plex Sans Arabic.
- Backup must be encrypted, restorable and recovery-tested; export is not backup.

## Verified technical findings
- Room v1 source at 26d60fcb51691b608be91e3d0dd40e107e04835e is version 1 with nine entities and exportSchema=false.
- Current Room is v2; MIGRATION_1_2 adds six client columns: four nullable text columns, travelCycleMonths default 6, satisfactionRating default 5. Current exportSchema=false; official v1 schema JSON and migration tests remain missing.
- Current foreign keys: client→booking CASCADE; booking/traveler→ticket CASCADE; traveler→client SET_NULL. Booking and ticket monetary fields still use Double.
- PR #35 removes current delete controls/DAO methods across reviewed record types, but does not implement archive/restore or owner authentication. Its documentation still says role-based final deletion, conflicting with the owner-only rule.
- Review finding to verify: ClientsScreen filters FollowUpActionEntity by travelerId == client.id. These are different entity IDs; client-profile follow-up history may be incorrectly associated.
- Initial GitHub code search did not surface service-offer/request models; complete repository tree/navigation inventory is still required before concluding they do not exist.

## Important files
- PROGRESS.md — authoritative status; update after each completed task, keep under 100 lines.
- CLAUDE.md — session workflow rules.
- docs/UNIFIED_EXECUTION_MAP.md — dependencies, batches and acceptance evidence.
- app/src/main/java/com/tirhal/ai/data/local/TirhalDatabase.kt and DatabaseProvider.kt — Room schema/migration.
- app/src/main/java/com/tirhal/ai/export/CsvEncoder.kt and app/src/main/java/com/tirhal/ai/ui/screens/ReportsAnalyticsScreen.kt — export.
- app/src/main/java/com/tirhal/ai/ui/screens/FollowUpTrackingScreen.kt — follow-up editor and external message drafts.

## Remaining work
1. Physical Android acceptance: verify #34 formats (open Excel/Word/PDF/CSV, RTL/logo/data) and #36 edit/copy/WhatsApp/SMS drafts; preserve app data and capture evidence.
2. Resolve #35 policy wording to owner-only final deletion; keep hard-delete disabled until archive/restore, permission checks, audit and dependency tests are complete.
3. Generate Room v1 schema from historical source using a controlled build; enable schema export and test v1→v2 data/default preservation.
4. Design encrypted backup/restore and recovery tests; keep Android Auto Backup disabled until validated.
5. Inventory CRM/service code and fix verified client/traveler/follow-up relationship issues; implement only missing service-offer/request lifecycle.
6. Review Double-to-fixed-precision money conversion without writing schema/ledger until separately approved.
7. Verify reminders/events, media studio, AI quota/failover, org/branch isolation and Android/Web/Windows shared-data integration.
8. Run one joint acceptance scenario across phone, Web and Windows including offline/reconnect, sync, exports, permissions, archive/restore and audit history.
