# Room v1 → v2 migration audit

## Scope and evidence
Read-only source audit. No database file, production data, Room entity, migration or ledger was changed.
- Historical v1 database source: commit `26d60fcb51691b608be91e3d0dd40e107e04835e`.
- Current integration branch: `integration/tarhal-unified-platform`.
- Historical and current `TirhalDatabase.kt` register the same nine entities; version changes from 1 to 2.
- Current `DatabaseProvider.kt` registers only `MIGRATION_1_2`; there is no destructive fallback.
- Both historical/current database declarations have `exportSchema = false`; Gradle applies Room compiler through KAPT, but no schema location or Room schema JSON was found in the inspected tree.
- Historical/current `ClientEntity` comparison confirms exactly six added columns: nullable `whatsappNumber`, `preferredDestinations`, `lastTripDate`, `expectedNextTravelDate`; non-null `travelCycleMonths` default 6; non-null `satisfactionRating` default 5.
- Historical/current `TravelerEntity`, `BookingEntity` and `TicketEntity` source hashes are unchanged. Their foreign keys and Double money fields therefore are not part of v1→v2 migration.

## Confirmed migration statements
1. `ALTER TABLE clients ADD COLUMN whatsappNumber TEXT DEFAULT NULL`
2. `ALTER TABLE clients ADD COLUMN preferredDestinations TEXT DEFAULT NULL`
3. `ALTER TABLE clients ADD COLUMN lastTripDate TEXT DEFAULT NULL`
4. `ALTER TABLE clients ADD COLUMN expectedNextTravelDate TEXT DEFAULT NULL`
5. `ALTER TABLE clients ADD COLUMN travelCycleMonths INTEGER NOT NULL DEFAULT 6`
6. `ALTER TABLE clients ADD COLUMN satisfactionRating INTEGER NOT NULL DEFAULT 5`

## Missing verification evidence
- No committed Room schema JSON for v1 or v2.
- No Room migration instrumentation test/fixture was found in the inspected tree.
- No automated proof yet that pre-existing client rows preserve identity and values while new fields receive the expected defaults.
- No v2→future migration strategy should be inferred from this audit.

## Safe next implementation batch
1. Enable Room schema export to a version-controlled schema directory and generate the v1/v2 schema artifacts using a controlled build from the historical source and current source. Do not hand-author schema JSON.
2. Add Room migration test support and an instrumentation test that creates a v1 database with populated clients, runs `MIGRATION_1_2`, validates all old values and all six new defaults, and checks foreign keys/integrity.
3. Run the migration test on emulator/device and attach the CI artifact/log evidence.
4. Only after review and explicit approval, plan any future entity/FK/financial precision changes as a separate migration. Never combine this baseline test with money conversion, deletion policy or production data changes.
