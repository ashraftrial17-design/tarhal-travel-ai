# Implementation gap matrix — integration baseline

## Evidence boundary
This matrix describes the inspected snapshot `integration/tarhal-unified-platform` at base `ce4ae69b36c786901e50ae2a8fed6487d2ecfb3e`, not every unmerged branch or the whole Git history. It is a planning artifact; it does not authorize schema changes, production writes, provider activation, or merging.

## Existing Android foundations

| Domain | Existing source evidence | Current scope / verified limitation |
|---|---|---|
| Customers | `data/local/entity/ClientEntity.kt`, `dao/ClientDao.kt`, `ui/screens/ClientsScreen.kt` | Local client record and basic search; no organization/branch scope, archival lifecycle, or append-only contact event ledger in the inspected source. |
| Travelers | `data/local/entity/TravelerEntity.kt`, `dao/TravelerDao.kt` | Traveler can reference a client through nullable `clientId`; client and traveler remain separate entities. |
| Bookings / trips | `BookingEntity.kt`, `TripEntity.kt`, `BookingDao.kt`, `BookingsScreen.kt` | Booking stores aggregate total/paid amounts; no payer-allocation ledger or booking-level financial-contact override was found. |
| Tickets | `TicketEntity.kt`, `TicketDao.kt` | Ticket is linked to booking and traveler; no external issuer evidence, segment-level cancellation, or immutable refund approval history was found. |
| Follow-up | `FollowUpActionEntity.kt`, `FollowUpActionDao.kt`, `FollowUpTrackingScreen.kt` | Follow-up belongs to traveler and may optionally reference booking; no first-class organization/branch/assignee, channel/outcome, message snapshot, evidence, or append-only contact-event model was found. PR #37 separately fixes the confirmed cross-entity ID comparison. |
| Reminders | `ReminderEntity.kt`, `ReminderDao.kt` | Generic local reminders exist; event/occasion recurrence and 7-day preparation policy are not evidenced by this entity alone. |
| Settings | `data/settings/**`, `SettingsCenterSection.kt`, `SettingsScreen.kt` | Local settings architecture and settings UI exist; organization/branch-scoped server settings and cross-platform parity remain unverified. |
| AI client boundary | `ai/gateway/TarhalAiGatewayContract.kt`, `TarhalAiSmartRouter.kt` | Contract and deterministic client-side routing preference exist. Router explicitly does not perform networking, persist quotas, or hold provider credentials; a configured trusted endpoint and real provider quota/failover operation are not established by these files. |
| Marketing / AI UI | `AICenterScreen.kt`, `DigitalMarketingScreen.kt` | UI entry points exist; this does not prove completed image/video generation, provider integrations, or publish workflows. |
| Exports | `export/CsvEncoder.kt`, `ReportsAnalyticsScreen.kt` | CSV foundation exists on integration. Branded XLSX/DOCX/PDF are isolated in PR #34 and still require physical-device open/RTL/logo acceptance. |

## Missing domains in the inspected integration snapshot

The recursive integration source tree contained no first-class modules/entities for:
- Service catalog, versioned organization service offers, or canonical service requests.
- Supplier profiles, supplier rates/contracts, invoices, payables, payment allocations, or supplier reconciliation.
- Multi-payer booking payments, payer identity, refunds/partial refunds, adjustment approvals, or immutable financial posting ledger.
- Organization/branch membership and roles, permission-scoped global search, or server-side contact history.
- Shared-data synchronization implementation. Separate Web/Windows shell foundations exist on an unmerged feature branch, audited below.

These are snapshot findings only. Before implementing, search all open feature branches and relevant history for reusable work; do not conclude a feature is absent from every branch based on this snapshot.

## Unmerged branch inventory — reusable work, not integration-ready

The following branches were found in the repository branch inventory. They are not part of the inspected integration snapshot and have no open PR targeting integration unless stated otherwise.

| Branch | Reusable work found | Verified limitation / next gate |
|---|---|---|
| `feature/web-windows-foundation` | React/Vite Arabic RTL web shell, navigation, official logo and Arabic fonts; Tauri 2 Windows desktop wrapper; workflow for web typecheck/unit/E2E/build and Windows installer. | Web app explicitly labels itself a local demo shell; it has no operational data/auth/API connection. On fix commit `8e2407255a6cefbc7cb4610c4536e74c0b22145e`, Web typecheck, unit, browser E2E, production build and Windows installer job all passed in run `52583059198`; Web dist artifact `18169379919` and Windows installer artifact `18172215546` were uploaded (expire 2027-01-12). This branch remains a demo shell without shared operational auth/data/sync. |
| `feature/tarhal-ai-gateway` | Android gateway contract/router and Supabase Edge Function scaffold with request limits, origin allowlist, auth token verification, fail-closed authorization, cancellation handling and security tests. Server checks run `51989819140` and Android run `51989819126` succeeded on the branch head. | The function deliberately returns policy unavailable: organization/branch membership authorization, durable idempotency, atomic quota/budget reservation, sensitive-data classification/redaction, provider adapters, usage/audit storage and deployment are not implemented. It is not an operational AI service. |
| `security/passport-field-encryption` | AES-GCM Android Keystore encryption, HMAC lookup token, secure traveler repository, transactional legacy-value initializer, v2→v3 migration adding nullable lookup HMAC, and instrumentation tests. | Branch is unmerged and its Room schema version is 3 (integration is v2). APK workflow passed on its head, but no proof yet that every UI/DAO access path uses the secure repository, or that populated v2→v3 migration runs on a device. Must reconcile with PR #38's v1/v2 schema baseline before any integration proposal. |
| `brand/official-identity` | Official logo and brand guideline assets. | Needs checksum/asset-use audit against the approved original logo before selecting files; do not replace the official logo from a branch snapshot alone. |

These findings prevent duplicate implementation, but do not authorize merging these branches wholesale. Any port must be selective, based on exact files/dependencies and tests, with explicit review of schema and security impacts.

## Dependency-ordered delivery plan

1. **Repository inventory:** inspect all open PRs/branches for each missing domain; record reusable files and divergence from integration.
2. **Service governance design:** define service catalog → versioned organization offer → one canonical request. Only published offers selectable; pin offer version on each request; allow independent or booking-linked request without duplication.
3. **Supplier operations design:** supplier identity and capabilities, branch-scoped terms/rates/validity, invoice/payable lifecycle, allocations, reconciliation and audit. Do not expose one organization's rates to another.
4. **Financial design review:** model multi-payer receipts, payer identity, supplier liabilities, full/partial refunds, approval events and immutable double-entry postings. Replace floating-point money with fixed precision only in a separately reviewed migration.
5. **Identity and access foundation:** organization/branch ownership, memberships, roles, server-side authorization and data isolation before shared Web/Windows access.
6. **Contact/return lifecycle:** client-wide and booking-specific follow-up, per-traveler return case, append-only events, evidence, assignment, reminders and manual outcome confirmation.
7. **Platform parity:** define API contracts and offline/idempotency/conflict behavior before Web/Windows clients.
8. **Acceptance:** cross-platform scenario covers multi-organization isolation, one client/multiple travelers, service request independent and linked to booking, multi-payer booking, supplier payable, partial cancellation/refund approval, offline queue/reconnect, exports, and audit history.

## Explicit safety gates
- No Room entities, SQL, migrations, Supabase schema, production data, financial ledger, or deletion behavior changes without separate approval.
- No automated WhatsApp/SMS sending or AI execution of sensitive operations; prepare-only and human approval remain required.
- No merge to integration/Main without explicit user approval.
- No feature marked complete without relevant CI, runtime and acceptance evidence.
