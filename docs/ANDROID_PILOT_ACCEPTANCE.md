# Android Pilot Acceptance Plan

## Purpose
Prepare a controlled Android pilot so real-use defects can be recorded once, reproduced, fixed, and converted into shared regression tests before equivalent behavior is implemented on Web and Windows.

## Baseline verified from repository evidence
- Integration base: `ce4ae69b36c786901e50ae2a8fed6487d2ecfb3e`.
- Existing Android areas: clients, travelers, bookings, tickets, follow-ups, operations, reports, settings, marketing, and AI center.
- Existing local persistence: Room; settings use a device-local DataStore repository.
- Existing AI gateway files are contracts/router foundations; they are not proof of a live provider service.
- Existing CSV export is present on the integration base.
- PR #34 adds XLSX/DOCX/PDF export; #35 is a fail-closed deletion safety change; #36 adds editable follow-up drafts; #37 fixes client/traveler follow-up relations; #38 adds Room schema export and migration tests. All are open and must be reviewed as a dependency set before any pilot APK combines them.
- CI/emulator evidence for individual PRs does not prove physical-device acceptance or prove that all PRs have been combined into one installable build.

## Pilot release gates
1. Build one candidate APK from an explicitly reviewed candidate branch; record commit SHA, APK SHA-256, versionName/versionCode, package ID, signing status, and workflow run.
2. Install as an update over the existing app where package/signature compatibility permits; never uninstall user data merely to make a test pass. If signature conflict occurs, stop and report it.
3. Use test records only at first. Do not import real passport scans, financial records, or customer data until encryption and recovery controls have passed.
4. Verify launch, navigation, Arabic RTL, logo, light/dark/automatic theme, text scaling, and persistence after app restart.
5. Verify client and traveler create/read/update and correct relationship handling; verify bookings, tickets, and follow-up links without cross-entity ID assumptions.
6. Verify report filtering and export. Open each exported CSV/XLSX/DOCX/PDF file in a compatible viewer and inspect Arabic text, columns, logo, and content.
7. Verify follow-up message editing, copy, and handoff to WhatsApp/SMS. Confirm no message is sent automatically and the user remains in control.
8. Verify reminders and notifications only where implementation is present; mark unsupported cases as gaps, not passes.
9. Verify backup/restore separately. JSON export is not a verified encrypted backup; do not treat it as recovery.
10. Exercise delete/archive controls with disposable test records only. Until archive/restore, authorization, dependency checks, audit history, and recovery are verified, irreversible deletion must remain unavailable.
11. Run a short supervised pilot, collect each defect with screen, steps, expected/actual result, device/Android version, app commit and log. Turn every confirmed defect into a regression test before porting behavior to Web/Windows.

## Defect record template
- ID:
- Device / Android version:
- App commit / APK SHA-256:
- Screen and record type:
- Steps to reproduce:
- Expected result:
- Actual result:
- Severity: blocker / high / normal / low
- Evidence: screenshot or sanitized log (no secrets or personal data):
- Regression test added:
- Fix PR / CI run:

## Cross-platform reuse rule
For each accepted Android behavior, record the domain rule, validation, state transitions, error handling, permissions, and test cases independently of Compose/UI. Web and Windows must reuse the same documented contract and test vectors; do not copy Android-specific UI code as business logic.

## Current blockers before a real-data pilot
- The five open PRs #34–#38 are separate changes, not one verified candidate APK.
- Physical-device acceptance for exports and follow-up handoff is not evidenced.
- Encrypted backup/restore and recovery tests are not complete.
- Archive/restore lifecycle and owner authorization are not complete; PR #35 is only a fail-closed safety lock.
- Multi-organization/branch authorization and shared cloud synchronization are not operationally verified.
- Passport encryption coverage across every DAO/UI/export/backup path is not yet verified.
- Monetary fields still require a reviewed fixed-precision migration; do not use financial workflows for real postings during pilot.

## Pilot scope
Start with disposable or synthetic records and low-risk workflows. Do not present the app as production-ready or use it as the sole system of record until all relevant gates pass.
