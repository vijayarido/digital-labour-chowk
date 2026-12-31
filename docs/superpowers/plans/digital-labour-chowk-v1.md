# Digital Labour Chowk V1 — Implementation Plan

**Design reference:** [Marketplace V1 Design](../specs/digital-labour-chowk-v1-design.md)  
**Branch:** `redesign/marketplace-v1-plan`  
**Base:** `9591200d94acd4162ec067fc07fc334b1cc22f31`  
**Execution:** Native Android app, incremental vertical slices; preserve current main branch.

## Confirmed repository facts

- Public repo: `vijayarido/digital-labour-chowk`; connected GitHub identity has push/admin permission.
- Current main commit: `9591200d94acd4162ec067fc07fc334b1cc22f31`.
- Single Compose activity: `app/src/main/java/in/digitallabourchowk/app/MainActivity.kt`.
- Existing Gradle uses AGP 8.7.3, Kotlin 2.0.21, Compose BOM 2024.12.01, compile/target SDK 35, min SDK 24.
- Current version is 0.3.0 / versionCode 3. No Gradle wrapper, no automated app tests, no persistence, no navigation module, no backend.
- Existing workflow builds debug APK using Gradle 8.9 and uploads an artifact.
- Existing app is a small in-memory demo; README explicitly defers OTP, registration, sign-in and backend.

## Decisions and assumptions

- Preserve applicationId `in.digitallabourchowk.app`; increase versionCode to 4+ and set an appropriate pre-release version.
- Keep minSdk 24 unless a verified dependency requires otherwise.
- Use native Kotlin/Compose; do not introduce a webview or chatbot-style UI.
- Implement a complete local/demo experience first with persistent local records and explicit demo labels.
- Live OTP, cloud sync, push notifications, payments, map/geocoding, identity verification and production admin authorization are blocked on provider/account/backend credentials and are not to be simulated as live.
- No external photos until licence and attribution are verified; vector category illustrations are the safe fallback.
- No destructive changes to main; work only on this feature branch until reviewed.

## Ordered tasks

### Task 1 — Build baseline and project structure

**Files:** Gradle build files, manifest, source tree, CI workflow, README.

- [ ] Record baseline workflow/build evidence and inspect the complete current tree.
- [ ] Add Gradle wrapper with a pinned compatible distribution; verify CI uses it (still pending).
- [x] Add initial feature-oriented core model/data packages and JUnit 4.13.2 test dependency.
- [x] Update versionCode/versionName to 4 / 0.4.0 while preserving applicationId.
- [x] Add unit-test and debug APK CI steps; instrumentation tests remain pending.
- [ ] Test: Gradle configuration/build succeeds on GitHub Actions; wrapper checksum/version is pinned.

### Task 2 — Design system and navigation shell

**Files:** `core/designsystem/**`, `core/navigation/**`, `MainActivity.kt`, theme and manifest resources.

- [x] Add initial blue/orange/yellow/white Material 3 theme tokens and reusable card/action components.
- [x] Add native vector brand mark and launcher icon; add initial reusable UI components.
- [x] Implement role-aware navigation shell, role selector, language selector and bottom navigation; dedicated onboarding remains pending.
- [ ] Complete accessibility audit for semantic labels, scalable text, touch targets and reduced motion.
- [ ] Tests: theme/component previews where supported; navigation state and role routing unit tests; launch smoke test.

### Task 3 — Domain models, categories and local persistence

**Files:** `core/model/**`, `core/data/**`, category assets/data, persistence layer.

- [ ] Define remaining typed models for worker, employer, job, application, booking, review, conversation, notification, verification and report; category model is implemented.
- [x] Add 64 categories with stable IDs, groups and Hindi/Gujarati/English display names.
- [ ] Add repository contracts and local demo implementation for the remaining domain features; local demo job persistence is implemented.
- [ ] Persist user role, language, profiles, applications, bookings, saved workers and reviews; local demo job posts currently persist on-device.
- [ ] Add deterministic sample fixtures labelled Demo; add explicit reset.
- [ ] Tests: category count/grouping/localisation; repository CRUD; restart persistence; invalid input and empty states.

### Task 4 — Worker and Employer dashboards

**Files:** `feature/home/**`, `feature/profile/**`, `feature/categories/**`.

- [ ] Worker dashboard: profile completion, skill shortcuts, availability, matching demo jobs and work status.
- [ ] Employer dashboard: search entry, category shortcuts, posted jobs, applicant/booking summaries.
- [ ] Category browser, searchable list and category detail.
- [ ] Worker profile editor: skills, experience, rate, service locality, availability and optional photo placeholder.
- [ ] Tests: role-specific content, category search, profile validation and state restoration.

### Task 5 — Worker discovery and job workflows

**Files:** `feature/search/**`, `feature/workers/**`, `feature/jobs/**`, `feature/applications/**`, `feature/bookings/**`.

- [ ] Search workers by category/skill, locality, rate and availability; manual locality always works without location permission.
- [ ] Nearby mode requests location only on user action and has permission-denied/manual fallback.
- [ ] Employer creates, validates, edits and closes a job.
- [ ] Worker views job details and applies; employer accepts/rejects; booking status progresses through explicit states.
- [ ] Tests: filter correctness, permission denial, malformed/empty job form, duplicate application, invalid booking transitions and end-to-end local flow.

### Task 6 — Communication, trust and monetisation surfaces

**Files:** `feature/messages/**`, `feature/notifications/**`, `feature/reviews/**`, `feature/premium/**`, `feature/verification/**`, `feature/admin/**`, `feature/help/**`.

- [ ] Conversation inbox and local demo chat UI with clear demo labelling.
- [ ] Notification centre and local demo events; no false push-delivery claim.
- [ ] Reviews only after a completed demo booking; no fabricated ratings.
- [ ] Premium visibility explanation and demo selection; no job guarantee and no fake rank/verification.
- [ ] Verification/admin moderation preview with role guard and no sensitive document storage.
- [ ] Help, safety, report and complaint flows with validation.
- [ ] Tests: review eligibility, demo labelling, premium wording, role guard, report validation and empty/error states.

### Task 7 — Localization, accessibility and visual QA

**Files:** resources, UI feature files, accessibility tests and screenshots if supported.

- [ ] Complete Hindi, Gujarati and English strings; no mixed hard-coded labels in feature UI.
- [ ] Check font scaling, contrast, TalkBack semantics, focus order, touch targets and reduced motion.
- [ ] Verify no overflow/clipping on narrow phone screens and larger font settings.
- [ ] Add visual smoke-test checklist and capture screenshots only using an available test device/emulator.
- [ ] Tests: locale resource completeness and UI semantics smoke tests.

### Task 8 — Security, release and handoff

**Files:** CI workflow, README, release notes, tests.

- [ ] Review permissions, exported components, backup policy, local data handling, secrets and dependency provenance.
- [ ] Run unit tests, lint, assembleDebug and instrumentation tests where an emulator is available.
- [ ] Inspect actual diff and generated APK metadata; verify package ID and version upgrade compatibility.
- [ ] Build artifact via GitHub Actions; inspect artifact contents before sharing.
- [ ] Document demo/live boundaries, setup, known gaps, rollback and provider requirements.
- [ ] Do not merge main, publish a production release or provision paid services without separate approval.

## Verification matrix

| ID | Acceptance | Verification | Status before implementation |
|---|---|---|---|
| V1 | Existing app identity retained | Inspect APK applicationId and versionCode | NOT RUN |
| V2 | App launches and role navigation works | Compose/UI launch and navigation tests | NOT RUN |
| V3 | 64 categories searchable | Unit tests over catalogue and query | NOT RUN |
| V4 | Profiles persist | Repository/database restart test | NOT RUN |
| V5 | Search filters work | Unit tests for category/locality/rate/availability | NOT RUN |
| V6 | Job/application/booking lifecycle works | Repository and UI workflow tests | NOT RUN |
| V7 | Reviews cannot be fabricated | Eligibility/state tests | NOT RUN |
| V8 | Premium makes no job guarantee | UI/content assertion and manual review | NOT RUN |
| V9 | Demo/live boundaries are explicit | UI tests and manual screen review | NOT RUN |
| V10 | Accessibility and localization | Semantics, resource and manual device checks | NOT RUN |
| V11 | Build artifact generated | GitHub Actions assembleDebug and artifact inspection | NOT RUN |
| V12 | Security baseline | Manifest/dependency/manual review | NOT RUN |

## Review focus

1. App is relaunched or process is killed during profile/job creation: persisted state must not silently disappear.
2. User denies location permission: manual locality search must remain usable.
3. Worker attempts to review without a completed booking: review must be rejected.
4. Employer attempts worker/admin-only actions: role guard must block the action.
5. Network/provider services are absent: app must not claim OTP, push, payments, cloud booking or verification succeeded.

## Risks / rollback

- The design branch is isolated; main is unchanged.
- If a dependency or SDK upgrade breaks the build, revert only that dependency/configuration commit and keep the last green baseline.
- If a workflow slice fails tests, stop and fix it before proceeding.
- Real backend integration remains a separate gate pending provider and credential choices; never commit secrets.
