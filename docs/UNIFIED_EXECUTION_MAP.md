# Tarhal AI — Unified Execution Map
Date: 2026-12-29
Repository: ashraftrial17-design/tarhal-travel-ai
Target integration: integration/tarhal-unified-platform
Working branch: planning/tarhal-unified-execution-map-20261229

## Purpose and control gates
Unify three workstreams without rebuilding completed work or replacing existing changes. This branch is additive planning only; no integration/Main merge. No production/Supabase/Room schema or financial-ledger mutation is authorized. Any destructive-data behavior, schema migration, production change, or merge requires explicit user approval.

## Consolidated workstreams
1. Traveler follow-up — PR #36. Editable Arabic message is the single source for copy, WhatsApp draft and SMS composer. User manually reviews/sends; no automatic sending. Its follow-up CRM expansion proposal includes traveler/contact, booking reference, destination/date, assigned employee/branch, last/next contact and status; append-only contact history (channel, timestamp, employee, message snapshot, outcome, next action); due/contacted/awaiting reply/completed/delayed statuses; reminders/escalation; Arabic templates; workload/outcome reporting; strict organization/branch access. Optional provider automation is future-only and requires consent, cost/rate-limit/opt-out/delivery review and owner authorization.
2. Report export — PR #34. Keep CSV and add XLSX/DOCX/PDF; preserve filters, Arabic RTL, official-logo SHA-256 verification and spreadsheet formula neutralization. Android only; Web/Windows export parity remains open.
3. CRM/services — client and traveler are distinct; one client may link to multiple travelers. General client follow-up differs from booking-specific follow-up. Service may be independent of booking, but cannot be assigned to customer until defined and published in organization's service offers. Define fields, requirements, prices, statuses and attachments, save/publish offer, then create one service request, independent or booking-linked, without duplication.
4. Data retention — PR #35 removes delete UI and Room DAO hard-delete methods as a fail-closed safety lock, but its policy permits role-based final deletion and conflicts with the approved owner-only final-deletion rule. Keep deletion disabled; archive/restore can be delegated by permission, final purge remains owner-only with audit, dependency checks and backup proof.
5. Platform readiness — encrypted backup/restore and recovery tests; Room v1→v2 schema fixture/tests; fixed-precision money migration proposal; organization/branch isolation; reminders/events; AI quota/failover; media studio; Android/Web/Windows shared-data and end-to-end validation.

## Current evidence and findings
- PR #34 exact head 8200ee4eab4e799f1077e048915c5fd1b615ce42: Android APK Packaging run 52549082714 and Android Integration CI run 52549082768 completed successfully. Physical device file-opening tests remain pending.
- PR #36 exact head f323fe3b26723fd725912d3c9597d5e04ad11e08: Android Integration CI run 52552918991 and APK Packaging run 52552918844 completed successfully. Physical phone behavior remains pending.
- PR #35 original head e3218cdb32e9981b56e8a9bdfde34fec50479c91 passed CI runs 52550141500/52550141612. Its policy/docs were corrected to owner-only final deletion; PR title and description were aligned. New head ced8eaf468c3d2b0dad185b4f57d2485ef448af6 is running CI 52572982984 (queued) and 52572982792 (in progress). No schema/rows changed; no merge.
- Room v1 database declaration at commit 26d60fcb51691b608be91e3d0dd40e107e04835e is confirmed version 1 with nine entities and exportSchema=false. Current v2 migration adds six client columns (four nullable text fields, travelCycleMonths default 6, satisfactionRating default 5). Current Room remains exportSchema=false; no official v1 JSON fixture or migration test yet.
- Current schema still has client→booking CASCADE, booking/traveler→ticket CASCADE and traveler→client SET_NULL. Booking and ticket monetary fields still use Double.
- Code review finding: ClientsScreen currently derives client follow-ups by comparing FollowUpActionEntity.travelerId to client.id. These are different entity identifiers; verify/fix the relationship before showing follow-up history in a client profile.
- Initial GitHub code search did not surface service-offer/service-request models; this is not proof of absence. Complete repository-tree and navigation inventory before designing new entities.
- PR #30/#29/#26/#28 are already merged; older export PRs #31–#33 and divergent #27 must not be merged wholesale. #23/#24 were selectively ported; #15/#18 target Main and are not approved. Release signing was previously verified; do not repeat without a new artifact.

## Execution batches
### A — Finish current Android PRs
- Review exact diffs and exact-head Actions for #34/#35/#36 (CI above passed).
- Test current APK on physical phone: follow-up edit/copy/WhatsApp/SMS drafts; open XLSX/DOCX/PDF/CSV; check Arabic RTL/logo/data/filter integrity; preserve app data and capture evidence.
- Resolve #35 policy text; retain fail-closed removal until archive/restore, authorization and retention tests exist. No merge without explicit approval.

### B — Data safety
- Generate official v1 schema from historical source using a controlled build; enable schema export and add v1→v2 migration tests. Verify all existing client rows and defaults for six columns.
- Design encrypted backup/restore and key lifecycle; recovery-test before enabling Android backup.
- Propose fixed-precision money conversion from Double; no ledger/schema write without separate approval.
- Design archive/restore metadata and audit; test client→booking→ticket and traveler→ticket retention; final deletion owner-only.

### C — CRM and services
- Inventory all screens, navigation, entities, DAOs, existing follow-up data and service-related code before coding.
- Map client, traveler, booking, follow-up, append-only contact log, service definition, organization service offer and service request.
- Implement only missing pieces, with tests and preservation of current screens/workflows.
- Acceptance: no customer assignment to undefined/unpublished service; independent and booking-linked requests both work; one request record only; correct client↔traveler↔booking links; auditable contact history.

### D — Cross-platform
- Verify events/reminders (7-day preparation, Hijri/Gregorian recurrence), media studio, AI provider capability/quota/failover without secrets.
- Verify shared organization-scoped data and permissions across Android, Web and Windows.
- Run one joint scenario across all clients: create organization/branch/users, client/traveler, service offer/request, booking, follow-up, export, offline/reconnect/sync, access control, archive/restore and audit history.

## Test evidence register
For every batch record commit/branch/PR, exact command/workflow, result, artifact/device, logs/screenshots, unresolved failures and approval gate. Green CI does not prove physical-device or cross-platform behavior.

## Current state
- Execution map and Progress handoff are committed on this isolated planning branch only.
- Exact-head CI refreshed: #34/#35/#36 all green; device acceptance remains open.
- PR #35 policy conflict recorded in review comment; not merged.
- Latest PR #35 CI is pending/running on head ced8eaf468c3d2b0dad185b4f57d2485ef448af6; do not describe it as green until both workflows complete.
- Next: physical-device acceptance and non-destructive Room/CRM/service inventory can proceed in parallel.


## Additional requirements recovered from the earlier approved drafts — preserve all
This section is additive. It expands the CRM and acceptance specifications; it does not replace the existing PR #36 scope or authorize automatic messaging.

### CRM lifecycle and responsibility
- Coverage starts at the first inquiry and continues through preparation, pre-departure, during travel, return and post-return follow-up.
- Assignment mode is both automatic and manual. Automatic suggestions/assignment must respect organization and branch scope, employee role/permission, specialization/skills, availability and workload; manual reassignment remains available to authorized staff. Record who assigned/reassigned, when, previous owner, reason and resulting owner.
- Maintain two linked but distinct histories: (a) a general customer contact timeline across inquiries and services, and (b) a separate timeline for each booking/trip. Never mix a customer ID with a traveler ID or booking ID; use explicit foreign-key relationships and test them.
- A customer can book for multiple travelers; a traveler can have multiple bookings and may be associated with different customers over time. Prevent accidental duplicate people/bookings using reviewed matching rules; never silently merge records.
- Contact history is append-only/auditable. Corrections are new corrective entries; do not rewrite or erase prior contact events. Capture channel, timestamp, actor, responsible branch, message/template snapshot, outcome, next action/due date and evidence/reference where available.
- Status lifecycle includes at least: new, due, contacted, awaiting reply, completed, delayed/overdue, cancelled. Define valid transitions, who may change them, and whether reopening is permitted; keep a reason and audit event for status changes.
- Supported contact methods: WhatsApp draft, SMS draft, phone-call log, email draft and internal note. Opening an external app is not delivery or successful contact. Only record "contacted/sent" after the employee explicitly confirms the outcome; for calls record the result manually. Never send automatically.
- Templates must support Arabic RTL and controlled placeholders (customer/traveler, destination, booking reference, dates, required documents, office contact and responsible employee). Include inquiry acknowledgement, quotation/offer, booking confirmation, missing documents, pre-travel readiness, no response, arrival/check-in, return and satisfaction/review. Preview and edit before opening an external app.
- Reminders: due-date/time, snooze/reschedule with reason, overdue escalation to authorized supervisor, duplicate reminder suppression, time-zone aware delivery, and in-app notification history. Reminder creation by AI is a proposal until approved.
- AI role is prepare-only: summarize history, suggest next task, draft message, recommend priority/employee/time and explain the source/context of each recommendation. It must not assign/reassign, change status, create/send messages, close cases or modify records without human approval. User can approve, edit or reject each prepared action.
- Reports: inquiry-to-booking conversion, follow-up completion/overdue, response outcomes, employee/branch workload, channel effectiveness, cancellation/no-response reasons and post-trip satisfaction. Filters must honor organization/branch/role access. Export reports using the supported formats without leaking cross-organization data.
- Future WhatsApp Business/SMS/email provider integrations are a separate opt-in phase. Require owner approval, customer consent, template/provider policy review, secrets on server only, rate limits, opt-out, cost/quota controls, delivery receipts and audit. Provider delivery receipts must not be confused with a human conversation outcome.

### Offline, sync and data integrity
- Queue non-financial CRM actions offline with stable operation IDs, actor/org/branch scope and timestamps; retry idempotently after reconnect. Detect duplicate submissions.
- Define conflict policy per field/action. Do not use silent last-write-wins for assignment, status, customer identity, booking links or audit events; preserve both versions or request authorized resolution. Append-only contact events must not be overwritten.
- Financial posting/approval remains local_pending/unposted offline and is never auto-posted on reconnect.
- Test clock/time-zone differences, retries, duplicate taps, interrupted sync, permission revocation while offline, and cross-branch access after reconnect.

### Customer, traveler, service and booking acceptance
- Customer profile: identity/contact details, consent/preferences, linked travelers, general contact history, requests, bookings and documents with masked/private access.
- Traveler profile: identity/passport data protected and masked by default, linked customer(s) where applicable, trip/booking history, documents and traveler-specific follow-up.
- Service setup: authorized staff define service category, configurable fields, requirements/documents, price/currency, status lifecycle, attachments and responsible branch; save and publish an organization-scoped offer before it becomes selectable.
- Service request: one canonical request record, either independent or linked to a booking; support assignment, status, requirements, quote/price, attachments, notes, follow-up and audit. Linking an existing request to a booking must update the same request, not create a duplicate.
- Suppliers/hotels/transport providers: inventory existing models first; where missing, define organization-scoped supplier profiles, service capability, contacts, rates/validity, terms, documents and availability. Supplier records must not be exposed across organizations; quote/booking links and changes need audit.
- Acceptance must cover: one customer with multiple travelers; one traveler with multiple bookings; customer general follow-up plus separate per-booking follow-up; independent service request; booking-linked service request; service unavailable until published; assignment auto and manual; status transitions; audit correction; AI proposal approval/rejection; offline duplicate retry; role/branch isolation; exports and recovery.

### Explicit draft-reconciliation rules
- These requirements were recovered from earlier project discussions and approved choices; they are now part of the consolidated requirements baseline, not an excuse to implement unreviewed behavior.
- Preserve existing work. Before coding, inventory current screens/entities/DAOs/navigation and map each requirement to existing code, missing code, tests and dependency.
- Resolve any conflict in favor of the binding rules above: owner-only final deletion; human approval for sensitive actions; no auto-send; no cross-organization access; no destructive cascades; no financial posting offline.
- No schema migration, production/Supabase change, provider activation, final deletion, or integration merge without its separate explicit approval.


### Service catalog and offer governance — recovered approved detail
- Keep three separate concepts and lifecycle records: (1) service definition/template, (2) organization-published service offer/version, and (3) customer service request. Do not collapse them into one table or one screen without preserving their distinct audit and lifecycle.
- Service categories to cover: visas, hotels, transport, restaurants, travel programs/packages, and "other"; make the catalog extensible without hard-coding the UI to only these categories.
- A service definition may be configured by authorized staff with custom fields, required documents/requirements, attachments, pricing/currency, supplier options, statuses and validation rules. The employee may add/configure fields before the offer is published, subject to permission and review workflow.
- Offer lifecycle: draft → review/approval → published → suspended. Only a currently published offer can be selected for a new customer request. A suspended or unpublished offer cannot be assigned to new requests; existing requests retain the exact offer version they were created against.
- Version published offers. Changes to price, requirements, documents, suppliers or fields create a new version; do not silently rewrite terms/requirements of existing customer requests. Keep historical version and effective dates.
- Prevent duplicate offers and duplicate requests using organization-scoped uniqueness and idempotency checks. Do not block legitimate repeat purchases; distinguish a duplicate submission from a new service request with a new booking/period.
- A request can be created from a customer profile, traveler profile, or booking workflow, but all entry points must call the same canonical request flow and resolve to one request ID. Linking an independent request to a booking later updates that same record.
- Service request lifecycle must track assigned branch/employee, selected offer version, customer/traveler, optional booking, requirements/documents, supplier, quoted cost, sale price, currency, status, attachments, communication/follow-up and audit history. Financial posting remains subject to the separate accounting approval controls.
- Supplier center should support supplier/provider profiles and relevant types (hotel, transport, visa provider, restaurant, tour/program provider and others), contact details, supported services, branch/org scope, quotations/rates, cost and selling price, validity dates, terms, availability, attachments and history. Do not expose one organization's supplier pricing or records to another organization.
- Preserve the financial distinction between supplier cost, customer sale price and gross margin; calculate with fixed-precision amounts and explicit currency/FX. Do not use floating-point Double for money, and do not post accounting entries merely because a quote/request is created.
- Acceptance scenarios: employee adds a custom field before publication; draft/review/suspended offer cannot be selected; published version can; a later offer version does not alter existing request; independent request later linked to booking retains one ID; duplicate double-tap/retry creates one request; legitimate repeat request is allowed; supplier quote/cost/sale/margin are scoped and auditable; branch staff cannot see another branch's private supplier rates unless authorized.


## Additional recovered approved decisions from the earlier operations/finance drafts — mandatory gap analysis

### Booking, traveler, ticket and trip operations
- Keep the already-approved first package intact: customers, travelers, bookings, participants, trips, tickets and references. Do not replace its existing flows while adding CRM/services.
- A customer may have multiple travelers; each traveler retains their own identity, booking participation, ticket(s), trip segments and return-follow-up lifecycle.
- Support services linked to a booking and/or a specific traveler, while retaining the canonical service-request identity. Do not create parallel duplicate requests when opened from different screens.
- Record tickets issued externally as externally issued tickets and attach their ticket images/documents. Do not misrepresent an external ticket as issued by the platform; preserve issuer/source, reference, attachment, actor and timestamp.
- Support full or partial cancellation at the appropriate level: traveler, ticket, or trip segment. A cancellation must not silently cancel unrelated travelers, tickets or segments. Preserve original booking and ticket history, reason, actor, time, fees/refund status and approvals.
- Return follow-up is separate for each traveler, not only for the overall booking. Capture expected/actual return, proof/evidence attachments, contact attempts, outcome, next action, reminders and escalation.

### Supplier, payables and financial controls
- A supplier is an independent business record, not merely a text field on a booking. Maintain supplier balances/payables and link supplier invoices, payments and allocations to the supplier and relevant service/booking/request.
- Support payments made by multiple people for one booking/customer. Record the payer identity for every payment and preserve the payment allocation; never collapse several payers into one unnamed total.
- Each customer has a default responsible financial contact/person, and an authorized user may override that responsible payer per booking. Keep both the customer default and booking-level override with actor/time/reason history.
- Refunds and significant financial adjustments require administrative approval. Define thresholds and approver roles explicitly before implementation; do not invent a threshold or allow self-approval where segregation of duties is required.
- Distinguish supplier cost, customer sale price, gross margin, amount collected, outstanding customer balance, supplier payable, refunds and cancellation fees. Use fixed-precision money and explicit currency/FX; do not use Double.
- Financial postings remain double-entry and accrual-based. Offline financial transactions stay local_pending/unposted and must not be posted automatically after reconnect. A booking/request/ticket state change alone must not create an unapproved financial posting.
- Preserve financial audit trail and references for invoices, receipts, external ticket evidence, supplier payments, allocations, refunds, reversals and approvals. Never physically delete posted financial history.

### Search, reporting and operational oversight
- Provide global search across authorized organization/branch data using customer/traveler names, phone, booking/reference numbers, ticket numbers, supplier references and notes. Search must honor masked passport/privacy fields and never bypass RLS or role restrictions.
- Reports include operational and financial views: booking/customer balances, supplier payables, collections by payer, refunds/cancellations, service/request profitability, employee/branch performance, overdue return follow-up and outstanding tasks. Reports and exports inherit the same organization/branch permission filters.
- Keep a clear audit trail for who created/edited/approved/cancelled/issued externally/attached evidence/collected/allocated/refunded and when.

### Required acceptance scenarios for these decisions
- One booking paid by multiple people; every payment shows its actual payer and allocation.
- Customer's default financial contact is inherited, then overridden for one booking without changing the customer default.
- Externally issued ticket is recorded with image evidence and source metadata.
- Cancel one traveler, one ticket, or one segment while other travelers/tickets/segments and their history remain intact.
- Each traveler has independent return follow-up with evidence, reminders and contact log.
- Supplier invoice and multiple supplier payments reconcile to the supplier payable and related service/booking.
- Refund and significant adjustment cannot complete without authorized administrative approval and audit evidence.
- Search by phone, booking reference, ticket number and notes returns only authorized records.
- Profitability and payable reports reconcile to fixed-precision ledger values and do not expose another organization/branch.


## Repository inventory results — Android integration branch (tree snapshot, 188 paths)
- Current tracked application tree is an Android Gradle/Kotlin/Compose application. No Web or Windows application project, service catalog/request module, supplier module, payment/allocation ledger module, organization/branch membership module, refund/cancellation workflow module, or dedicated contact-log module appeared in this branch tree. Treat these as confirmed missing from this branch snapshot, not as proof that no separate unlinked repository exists.
- Room currently registers nine entities only: Client, Traveler, Trip, Booking, Ticket, FollowUpAction, Reminder, TravelerRating and Guarantor. There are no registered service, supplier, payment, invoice, allocation, approval, organization or branch entities in this database.
- BookingEntity currently stores totalAmount and paidAmount as Double and links to Client with ON DELETE CASCADE. TicketEntity stores price as Double and links to Booking and Traveler with ON DELETE CASCADE. TripEntity stores price as Double. This conflicts with the fixed-precision finance decision and threatens preservation of linked history if parent rows are deleted.
- FollowUpActionEntity is traveler-scoped (travelerId is a required FK to TravelerEntity) and optionally booking-scoped. It has no clientId, employee/assignee, branch/org scope, channel, contact outcome, message snapshot, append-only event correction, evidence, or next-action metadata. Current ClientsScreen/FollowUpTrackingScreen code looks up clients using action.travelerId, conflating IDs from separate tables. Treat this as a confirmed relationship bug to fix with explicit joins/relations, not by comparing numeric IDs.
- Existing booking screen captures a booking-level total and paid amount only; it does not model multiple payment records, multiple payers, allocations, per-booking override of the customer's financial contact, supplier payables, refunds, or approval history.
- Existing follow-up screen has tabs for today's actions, outstanding balances, post-trip follow-up and expected return, but return follow-up is currently client/booking-oriented rather than a distinct per-traveler lifecycle with evidence.
- Existing ticket model has ticket number, traveler, booking, seat, price, issue date, status and QR data; no external issuer/source metadata or ticket image attachment field was found in this entity. No explicit cancellation entity/workflow for traveler/ticket/segment was found in the tree.
- Current client screen has local name/phone/WhatsApp/email search; it is not a global cross-module search by booking/ticket/supplier references and notes.
- Current navigation/screen tree is Android-only. No Web/Windows source/build targets were found in the 188-path snapshot. Cross-platform clients and shared account/org data must be planned and built/tested, not assumed to exist.
- AI gateway contract/router and Supabase edge-function files do exist; however, that does not by itself prove production provider quota/failover, CRM actions, org isolation or Web/Windows integrations are implemented.

### Inventory confidence and next checks
- The tree and source files were read from integration/tarhal-unified-platform; absence findings apply to that branch snapshot only.
- Before schema design, inspect PR branches and the wider repository history for partial/abandoned modules, then create a requirement-to-file matrix. Do not create duplicate models if a module exists in an unmerged branch.
- Preserve existing Android screens as current behavior while refactoring relationships and adding domain modules incrementally. No Room schema changes until migration design and explicit approval.


## Completed isolated CRM relationship correction — PR #37
- Created feature branch `fix/crm-traveler-client-followup-relations` from the current integration head; opened PR #37 targeting integration only.
- Added explicit relationship helpers resolving FollowUpAction → Traveler → Client and collecting a client's follow-ups from its linked travelers. Updated client profile and today's follow-up screen to use these helpers; the follow-up card also identifies the traveler and uses the linked client's contact details, falling back to the traveler's phone only when no client contact exists.
- Added unit tests covering colliding numeric IDs, multiple travelers linked to one client, excluding another client's follow-ups, and a traveler with no client.
- CI for PR #37: Android Integration CI run 52575493529 and APK Packaging run 52575493548 were in progress at last check. Must recheck before declaring green.
- PR #35 latest corrected head now has both required CI workflows successful: 52572982984 and 52572982792. PR #35 remains open and unmerged.
- No Room schema, migration, ledger, production data, deletion or integration merge was changed.


## Room migration verification plan
- Added docs/ROOM_MIGRATION_AUDIT.md after comparing historical v1 and current v2 source. The v1→v2 migration is limited to six Client columns; Traveler, Booking and Ticket entity source hashes are unchanged. Schema export is disabled and no schema JSON/migration fixture is committed.
- Next safe batch: enable schema export and generate versioned schema artifacts from controlled builds, add Room migration instrumentation tests for populated v1 clients/default values/foreign-key integrity, then verify on emulator. No schema/ledger changes are authorized by this audit.


## Active implementation batches — latest verified state
### CRM follow-up relationship correction — PR #37
- Isolated branch `fix/crm-traveler-client-followup-relations`; exact head `72b69d37565ad52877eaf570b21ad9fdaa17e971`.
- Uses explicit `Traveler.clientId` ownership to resolve follow-up → traveler → client; client profile history aggregates only follow-ups of its linked travelers. Today's follow-up list displays traveler context and uses linked client contact details with traveler phone fallback.
- Unit tests cover colliding numeric IDs, multiple travelers under one client, exclusion of other-client follow-ups, and unlinked traveler.
- Latest CI run IDs: Integration `52575626286`, APK `52575626343`; both were still in_progress at the last check. Earlier superseded runs for prior head were cancelled/in progress; do not count them as passing.
- No Room schema, financial records, or deletion behavior changed.

### Room schema export foundation — PR #38
- Isolated branch `chore/room-schema-export-baseline`; exact head `3f38ae3599a140ae330a6da92377cfb2c83d88d9`.
- Enables Room schema export, configures KAPT output at `app/schemas`, and uploads generated schema as a 14-day CI artifact.
- Latest CI runs: Integration `52576449428`, APK `52576449531`; both queued at the last check.
- This only enables generated schema evidence. No entity, version, migration SQL, database contents or ledger changed. Historical v1 schema still needs a controlled build from the exact v1 revision; do not hand-author JSON.

### Other open PR verification
- PR #34 exact head `8200ee4`: Integration `52549082768` and APK `52549082714` passed. Physical tablet file-opening acceptance remains pending.
- PR #36 exact head `f323fe3`: Integration `52552918991` and APK `52552918844` passed. Physical tablet draft/editor acceptance remains pending.
- PR #35 exact corrected head `ced8eaf`: Integration `52572982984` and APK `52572982792` passed. Owner-only final deletion policy is documented; archive/restore and owner authentication remain unimplemented.
- All four PRs remain open and unmerged; merge approval remains with the user.


## Evidence-based implementation gap matrix
- Added `docs/IMPLEMENTATION_GAP_MATRIX.md` based on recursive source-tree inventory at integration base `ce4ae69b36c786901e50ae2a8fed6487d2ecfb3e`.
- Existing Android foundations are mapped by exact source paths; missing first-class modules include service catalog/offers/requests, suppliers/payables, payment allocations/refunds, org/branch access, contact-event audit and Web/Windows targets.
- AI gateway contract and client-side smart router exist, but source explicitly states the router does not perform networking, persist quotas or hold provider credentials; configured backend and real provider operations remain unverified.
- Findings are snapshot-scoped; inspect unmerged branches/history before concluding absence or creating duplicate modules.
