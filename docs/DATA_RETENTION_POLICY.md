# Data Retention and Owner-Controlled Deletion Policy

## Non-negotiable rule
- Keep customer, traveler, booking, ticket, payment, trip, and follow-up history by default.
- Staff and managers may not permanently delete records.
- Permanent deletion is reserved for an authenticated organization owner, with explicit confirmation and an audit trail.
- If the app cannot prove the current user's authenticated owner role, permanent deletion must remain unavailable to everyone (fail closed).

## Safe lifecycle
1. Archive/hide: reversible, does not delete rows or linked records; record who archived and when.
2. Restore: owner or authorized staff can restore an archived record according to organization policy.
3. Permanent purge: owner-only, re-authentication, typed confirmation, dependency preview, retention/legal checks, verified backup, and immutable audit event.
4. Financial records, issued tickets, and completed travel history should normally be retained; where legal erasure is required, use a controlled redaction/anonymization workflow that preserves accounting integrity.

## Relationship protection
- A client must never be physically deleted while bookings, travelers, follow-ups, or financial history refer to it.
- A booking must never cascade-delete tickets or payment/history records.
- A traveler must never cascade-delete issued tickets.
- Foreign-key cascades are not an authorization mechanism. Owner authorization and retention checks must happen before any purge.
- Organization and branch scope must be validated server-side for multi-company use; a client-side role flag is not sufficient.

## Current implementation boundary
- This branch removes the client and booking delete actions from the Android UI and removes their direct Room DAO hard-delete methods.
- It also removes direct DAO hard-delete methods for travelers, tickets, trips, guarantors, follow-up actions, reminders, and traveler ratings.
- Existing database rows and schema are not modified by this safety patch; no migration or destructive data operation is included.
- The Android code currently has no verified authenticated owner identity/authorization boundary for these local operations. Therefore this patch deliberately does not add a hidden owner bypass or pretend a local boolean is secure.
- Permanent deletion remains disabled for everyone until authenticated owner identity, re-authentication, audit logging, dependency checks, and the archive/restore lifecycle are implemented and tested.
- The client-to-booking and booking/traveler-to-ticket cascade constraints remain in the existing schema. They are dormant only because the corresponding direct DAO hard-delete entry points are removed; a later migration must replace destructive cascades with retention-safe relationships after a generated Room schema fixture and migration tests are ready.

## Required follow-up before enabling owner deletion
- Implement persistent archive/restore fields and a reviewed Room migration using generated schema fixtures.
- Add migration tests proving every existing row and relationship survives upgrade.
- Add authenticated owner role resolution and organization/branch scoping; deny by default.
- Add owner re-authentication, explicit typed confirmation, dependency preview, and append-only audit events.
- Replace cascade deletion paths and test client -> booking -> ticket and traveler -> ticket retention.
- Add backup/restore and recovery tests before any purge capability is enabled.
