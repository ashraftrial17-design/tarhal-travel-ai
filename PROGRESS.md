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
- PR #35 corrected head ced8eaf: Integration 52572982984 and APK Packaging 52572982792 both passed. PR remains open; archive/restore and owner authorization implementation remain incomplete.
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
- Current integration Room is v2; MIGRATION_1_2 adds six client columns. Integration still has exportSchema=false; isolated PR #38 enables export and generated the official v2 schema JSON as CI artifact 18169705043 (expires 2027-01-12). Historical v1 generation is being retried from exact source commit.
- Current foreign keys: client→booking CASCADE; booking/traveler→ticket CASCADE; traveler→client SET_NULL. Booking and ticket monetary fields still use Double.
- PR #35 removes current delete controls/DAO methods across reviewed record types. Its policy/docs and PR description have been corrected to owner-only final deletion; archive/restore and owner authentication are not implemented yet. Latest head ced8eaf has CI runs 52572982984 and 52572982792 pending/running; do not mark green until completed.
- Resolved in isolated PR #37: ClientsScreen/FollowUpTrackingScreen now resolve through Traveler.clientId instead of comparing unrelated numeric IDs.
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
2. Finish #35 latest-head CI; keep hard-delete disabled until archive/restore, owner authorization, audit and dependency tests are complete.
3. Generate Room v1 schema from historical source using a controlled build; enable schema export and test v1→v2 data/default preservation.
4. Design encrypted backup/restore and recovery tests; keep Android Auto Backup disabled until validated.
5. Inventory CRM/service code and fix verified client/traveler/follow-up relationship issues; implement only missing service-offer/request lifecycle.
6. Review Double-to-fixed-precision money conversion without writing schema/ledger until separately approved.
7. Verify reminders/events, media studio, AI quota/failover, org/branch isolation and Android/Web/Windows shared-data integration.
8. Run one joint acceptance scenario across phone, Web and Windows including offline/reconnect, sync, exports, permissions, archive/restore and audit history.

- Recovered and added approved requirements from earlier CRM/service drafts to docs/UNIFIED_EXECUTION_MAP.md: lifecycle from inquiry through post-return; automatic + manual assignment; customer-wide and per-booking histories; append-only correction audit; status transitions; WhatsApp/SMS/phone/email/notes with manual outcome confirmation; Arabic templates; reminders/escalation; AI prepare-only with explainable proposals and approve/edit/reject; conversion/workload/channel reports; offline idempotent queue and conflict handling; supplier inventory; and expanded multi-platform acceptance.
- Confirmed CRM identity rule: customer, traveler and booking IDs are distinct; never infer relationships by comparing unrelated IDs. Customer may link to multiple travelers; travelers may have multiple bookings.
- Additional requirements are a baseline for inventory and gap analysis, not blanket approval for provider activation, schema changes, automatic actions or merges.

- Recovered service-governance decisions: separate service definition, versioned organization offer and canonical service request; offer states draft/review/published/suspended; only published offers selectable; existing requests pin their offer version; categories include visas, hotels, transport, restaurants, travel programs and extensible other.
- Supplier center requirements preserved: organization/branch-scoped supplier profiles, capabilities, rates/cost/sale/margin, validity, terms, availability, attachments and audit; no cross-organization supplier pricing exposure. Full scenarios are in docs/UNIFIED_EXECUTION_MAP.md.

- Recovered further approved operations/finance requirements and added them to docs/UNIFIED_EXECUTION_MAP.md: externally issued tickets with image evidence; full/partial cancellation by traveler/ticket/segment; independent return follow-up per traveler with evidence/reminders; supplier as an independent payable entity with invoices/payments/allocations; multi-payer booking payments with payer identity; customer default financial contact with booking-level override; admin approval for refunds and significant adjustments; global permission-aware search; operational/financial profitability and payable reports.
- Preserve first approved package (customers, travelers, bookings, participants, trips, tickets, references). Financial audit trail remains immutable; multi-currency/fixed precision and double-entry apply; no offline posting or automatic financial posting from booking state changes.
- Approval thresholds for significant adjustments are intentionally unspecified pending explicit business rule; do not invent thresholds or self-approval.

- Repository inventory completed on integration branch tree (188 paths): current project source is Android-only; no Web/Windows targets, service/supplier/payment/invoice/refund/cancellation/organization/branch/contact-log modules or entities were found in this branch snapshot. Check unmerged branches/history before adding models.
- Room has nine entities only. Booking/Trip/Ticket money uses Double; Booking→Client, Ticket→Booking and Ticket→Traveler are CASCADE. These conflict with fixed-precision and preserve-history decisions.
- FollowUpActionEntity belongs to Traveler, but ClientsScreen/FollowUpTrackingScreen compare travelerId to client.id. Confirmed ID-domain bug; correct using explicit relations, never numeric-ID equality across tables.
- Follow-up model lacks client, assignee/branch/org, channel/outcome/message snapshot/evidence/next-action fields. Return follow-up is not yet a per-traveler evidence-based lifecycle.
- Booking stores aggregate total/paid only; no separate payer/payment allocations, supplier payables, booking-level financial-contact override, refund approval history. Ticket has no external-issuer metadata/image field; no explicit per-traveler/ticket/segment cancellation workflow.
- Client search is local to name/phone/WhatsApp/email, not global by booking/ticket/supplier references and notes.
- PR #35 corrected head ced8eaf has both required CI workflows passing: 52572982984 and 52572982792.

- PR #35 corrected-head CI now fully passes: Android Integration CI 52572982984 and APK Packaging 52572982792 both succeeded. PR remains open; no merge.
- PR #37 exact head 72b69d37565ad52877eaf570b21ad9fdaa17e971: follow-up ownership fix passed Integration CI 52575626286, APK packaging 52575626343, and emulator smoke test job 162683422721. PR remains open/unmerged; no schema or financial changes.

- Added read-only Room migration audit docs/ROOM_MIGRATION_AUDIT.md: verified v1→v2 adds six client columns only; Traveler/Booking/Ticket entity sources unchanged; schema export remains disabled and schema JSON/migration fixture are missing. Next safe step is schema export + generated v1/v2 artifacts + migration instrumentation test, with no data/schema mutation in this audit.

- PR #38 branch chore/room-schema-export-baseline: original head 73e36cea76241b711100c1dbd9ac10c7cda0a142 passed Integration CI 52580311859 and APK + emulator smoke 52580311853. Added Android SQLite migration instrumentation test and sqlite-framework test dependency; current head 3a5a575553e7c3cbf60ff993727573529758dd49; Integration CI 52582368080 passed, APK build/release/signature stage in 52582368184 passed; emulator job is running connectedDebugAndroidTest plus smoke test. No Room version/entity/migration SQL/data changes.
- PR #34 and #36 exact-head CI both passed; physical tablet acceptance remains pending. PR #35 corrected-head CI both passed; it remains unmerged.

- Historical v1 schema generated successfully from exact source commit 26d60fcb51691b608be91e3d0dd40e107e04835e; CI run 52580310187 passed and artifact 18168428647 contains the Room v1 JSON. Compared generated v1/v2 fixtures: same nine entities, only six client columns added, no field removals/type changes, no FK/index changes.
- Added docs/IMPLEMENTATION_GAP_MATRIX.md from the inspected integration tree: maps existing Android foundations and absent service/supplier/finance/org-branch/Web/Windows modules; it explicitly limits findings to the inspected snapshot and requires unmerged-branch inventory before implementation.

- Executed a SQLite migration rehearsal using generated v1 schema and exact migration SQL: old client values preserved; new nullable fields NULL; defaults 6 and 5; integrity_check=ok and foreign_key_check empty. Android instrumentation test is now added to PR #38 and awaits CI.

- Audited reusable unmerged branches: Web/Windows has an RTL shell and Tauri wrapper but no shared-data/auth connection. Fixed Windows installer artifact path in commit 8e2407255a6cefbc7cb4610c4536e74c0b22145e; Web typecheck/unit/E2E/production build passed in CI 52583059198; Windows installer built and artifact upload/cleanup is still completing (job remains in progress at last poll). AI gateway branch passes server checks but intentionally denies execution pending authz/idempotency/budget/privacy/provider work. Passport encryption branch has AES-GCM/HMAC and v2→v3 migration but needs full DAO/UI-path and populated migration verification. Findings recorded in docs/IMPLEMENTATION_GAP_MATRIX.md.
