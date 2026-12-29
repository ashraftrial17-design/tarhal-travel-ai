# Data Retention and Safe Deletion Policy

## Non-negotiable rule
- Preserve customer, traveler, booking, ticket, payment, trip, and follow-up history by default.
- Archiving and restoration may be delegated according to the organization's role and permission policy. Final irreversible deletion is owner-only and requires the owner's explicit authorization.
- Any deletion path must prove that linked customer, booking, traveler, ticket, payment, and accounting history remains intact before it can proceed.
- If dependencies cannot be checked or retention safety cannot be proven, block the destructive operation and offer reversible archive instead.

## Safe lifecycle
1. Archive/hide: reversible, does not delete rows or linked records; record who archived and when.
2. Restore: available to roles authorized by the organization's permission policy, with an audit record.
3. Final deletion: owner-only, after explicit owner approval, dependency preview, retention/legal checks, verified backup/recovery evidence, and an audit record. It must not cascade-delete linked history. Other roles may submit a deletion request but cannot execute final deletion.
4. Financial records, issued tickets, and completed travel history remain retained; where erasure is legally required, use a controlled redaction/anonymization workflow that preserves accounting integrity.

## Relationship protection
- A client must never be physically deleted while bookings, travelers, follow-ups, or financial history refer to it.
- A booking must never cascade-delete tickets or payment/history records.
- A traveler must never cascade-delete issued tickets.
- Organization and branch scope must be validated before any cross-record operation.
- Foreign-key cascades must not be used to implement user-facing deletion.

## Current implementation boundary
- The safety branch removes the client and booking delete actions from the Android UI and removes direct Room DAO hard-delete methods for reviewed record types.
- Existing database rows and schema are not modified by this safety patch; no migration or destructive data operation is included.
- This is a temporary fail-safe while reversible archive/restore and dependency-safe deletion are implemented. Final deletion remains owner-only; this patch does not yet implement owner authentication, approval workflow, or archive/restore.
- Client-to-booking and booking/traveler-to-ticket cascade constraints remain in the existing schema. A later migration must replace destructive cascades after official Room schema fixtures and migration tests are ready.
- Deletion remains unavailable in this patch until the archive/restore lifecycle and retention checks are implemented and tested. This is a data-safety gate, not an owner-only rule.

## Required follow-up before enabling deletion
- Implement persistent archive/restore fields and a reviewed Room migration using generated schema fixtures.
- Add migration tests proving every existing row and relationship survives upgrade.
- Implement role-based archive/restore permissions and a separate owner-only final-deletion authorization gate.
- Add dependency previews and audit events for deletion requests.
- Replace cascade deletion paths and test client -> booking -> ticket and traveler -> ticket retention.
- Add backup/restore and recovery tests before enabling irreversible deletion.
