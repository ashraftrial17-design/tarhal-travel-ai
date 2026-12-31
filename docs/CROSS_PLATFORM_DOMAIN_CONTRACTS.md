# Cross-Platform Domain Contracts — Tarhal AI

Status: normative implementation contract for Android, Web and Windows. This document defines expected behavior; it does not claim that all features or backend enforcement are already implemented.

## 1. Identity, organizations and branches
- Every operational record is scoped to an organization; branch-scoped records also carry a branch identifier.
- A user may belong to multiple organizations and branches through explicit memberships.
- Roles are owner, manager and staff. Authorization is evaluated from trusted membership data, never from editable client metadata.
- Every read, write, export, attachment lookup and background task must enforce the same organization/branch scope. Unknown scope or missing membership fails closed.
- Never trust an organization_id or branch_id supplied by the UI without checking the authenticated user's membership.

## 2. Client and traveler are different entities
- A client is the commercial/customer relationship; a traveler is the person who travels.
- A client may be linked to many travelers. A traveler may be linked to a client through the explicit relationship field; do not compare client IDs with traveler IDs.
- Follow-up ownership resolves as FollowUpAction.travelerId -> Traveler.id -> Traveler.clientId -> Client.id.
- When no client is linked, display the traveler and use the traveler's contact details as fallback. Never infer a client from matching numeric IDs.
- A client's general follow-up is distinct from a booking/trip follow-up.

## 3. Services and requests
- Keep three separate concepts: service definition, organization-published service offer (with version, fields, requirements, price and status), and canonical service request.
- A customer cannot be assigned to an unpublished or undefined service offer.
- A service request may exist independently or be linked to a booking.
- Linking an existing request to a booking later updates that same request; it must not create a duplicate request.

## 4. Follow-up and communication
- Follow-up records retain traveler, optional booking context, responsible employee/branch, due date and status.
- Contact history is append-only. Corrections are additional traceable events, not silent edits or deletion.
- Editing a message changes only the draft. Copying, opening WhatsApp, or opening an SMS composer does not mean sent, delivered or completed.
- No automatic WhatsApp/SMS sending. The user reviews, sends externally and records the outcome.
- AI may read, analyze, recommend and prepare drafts only. Sensitive actions require explicit human approval.

## 5. Retention and approvals
- Archive and restore are reversible and must preserve bookings, tickets, payments, travelers and contact history.
- No cascade delete may erase linked operational or financial history.
- Irreversible deletion is owner-only and remains disabled until dependency preview, retention checks, verified backup/recovery, explicit approval and append-only audit evidence exist.
- If dependencies or authorization cannot be verified, reject the action.

## 6. Financial and offline behavior
- Accounting is accrual-based and double-entry. USD is the base currency with SAR support and an explicit conversion rate.
- Money uses fixed-precision decimal storage and arithmetic; do not use binary floating-point types for monetary values.
- Offline financial entries remain local-pending/unposted. Reconnection must not silently post, approve or settle them.
- Every posting/approval is an explicit authorized operation with an auditable result.

## 7. Privacy, attachments and backups
- Passport data and attachments are encrypted in transit and at rest, masked by default and accessible only through scoped private URLs.
- No service-role or secret credential may be embedded in Android, Web or Windows clients.
- Backups are encrypted, versioned, restorable and recovery-tested. CSV/XLSX/DOCX/PDF exports are not backups.
- Do not use real customer, passport or financial data in pilot testing until authorization, encryption, backup/restore and retention controls are proven.

## 8. Branding and localization
- Arabic RTL is the primary experience on all platforms; use IBM Plex Sans Arabic.
- Display the approved original Tarhal logo visibly in the external Web/Windows interface, matching its presence in the internal interface.
- The approved source asset `platforms/web/public/brand/tarhal-logo-original.webp` has verified SHA-256 `b10d348e0f36a2d9e67d0ec1d5e06f69cf94742b7a24d5075dd8f0a4dfa8f3da`; CI must verify this exact digest before accepting branding changes.
- Reuse `/brand/tarhal-logo-original.webp` in the external shell; preserve the original asset byte-for-byte and its natural proportions. Do not redraw, recolor, crop or distort it.
- Keep the logo visible and legible on desktop and mobile layouts; verify its accessible Arabic alternative text and rendered image in unit and browser E2E tests.
- User-provided Arabic content must be rendered as text, not interpreted as formulas or markup in exports.
- Spreadsheet exports must neutralize formula injection.

## 9. Shared regression vectors
The same scenario and expected outcome must be tested on Android, Web and Windows. Keep test inputs synthetic and deterministic.

| ID | Scenario | Required result |
|---|---|---|
| CRM-01 | Client ID equals a different traveler's numeric ID | No false relationship; resolve only through Traveler.clientId |
| CRM-02 | One client has multiple linked travelers | Client view includes follow-ups for all linked travelers |
| CRM-03 | Traveler has no linked client | Traveler remains visible; traveler contact is fallback |
| SVC-01 | Staff selects an unpublished service | Reject assignment; do not create a request |
| SVC-02 | Standalone service request is later linked to booking | Same canonical request is updated; no duplicate |
| FUP-01 | User edits a follow-up message and opens SMS | Composer contains edited draft; app does not send automatically |
| FUP-02 | WhatsApp is opened from a draft | Do not mark sent or delivered without user-confirmed outcome |
| RET-01 | Client is archived with linked booking/ticket | All linked history remains recoverable |
| RET-02 | Staff attempts irreversible deletion | Deny; only owner approval can authorize a future guarded purge |
| FIN-01 | Financial operation is created offline | Remains local-pending/unposted after reconnect |
| SEC-01 | User requests a record from another organization | Deny access even if record ID is known |
| SEC-02 | Branch staff requests another branch's restricted record | Deny unless explicit membership/policy grants access |
| BAK-01 | Backup is restored into a clean test environment | Verify counts, relationships, logo identity and attachment integrity |
| EXP-01 | Export cell begins with whitespace then formula syntax | Exported value is neutralized and cannot execute as a spreadsheet formula |

## 10. Platform acceptance
- Android: unit tests, Room migration tests, emulator smoke tests, then physical-device acceptance with synthetic data.
- Web: TypeScript check, unit tests, Playwright E2E, production build, responsive/RTL and keyboard-accessibility checks; assert the original Tarhal logo image is rendered and visible.
- Windows: Tauri build, installer launch/uninstall smoke test, original Tarhal logo visible in the application page UI, and Arabic rendering.
- Cross-platform: compare the same regression vectors, permissions, state transitions, validation and error semantics on all three platforms.
- The current Web/Windows shell is a navigation foundation only. Shared authentication, persistent operational data, organization/branch authorization and synchronization must be implemented and tested before production use.
