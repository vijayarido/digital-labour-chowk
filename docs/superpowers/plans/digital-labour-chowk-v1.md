# Digital Labour Chowk Premium UI — Implementation Plan

> **For agentic workers:** REQUIRED SUB-SKILL: Use superpowers:subagent-driven-development or superpowers:executing-plans to implement this plan task-by-task. Steps use checkbox (`- [ ]`) syntax for tracking.

**Goal:** Deliver the approved, polished Hindi/Gujarati/English Android labour marketplace UI with complete local-demo workflows, clear demo boundaries and reliable verification.

**Architecture:** Preserve the existing native Kotlin + Jetpack Compose app. Improve the manifest-selected `MarketplaceDesignActivity` and its existing state/data structure in incremental vertical slices; extract shared design tokens/components and focused screen files only where that reduces risk. Keep local demo repositories separate from any future live service integration.

**Tech Stack:** Kotlin, Android SDK 35, Jetpack Compose, Material 3, existing Gradle/Android Gradle Plugin setup, JUnit 4.13.2; add no dependency unless a tested requirement justifies it.

**Spec:** `docs/specs/digital-labour-chowk-v1-design.md`

## Global Constraints

- Repository: `vijayarido/digital-labour-chowk`; work only on `redesign/marketplace-v1-plan`.
- Preserve applicationId `in.digitallabourchowk.app` and minSdk 24.
- Current inspected Gradle values: AGP 8.7.3, Kotlin 2.0.21, Compose BOM 2024.12.01, compileSdk/targetSdk 35, versionName 0.6.0, versionCode 6.
- Preserve the manifest-selected launcher `MarketplaceDesignActivity`; do not build a second competing app shell in legacy `MainActivity`.
- Primary palette: Orange `#F97316`, Warm Yellow `#FFC857`, Deep Navy `#172B4D`, Background `#F7F8FA`, Surface `#FFFFFF`, Text `#202938`, Muted `#667085`.
- Keep all user-facing strings available in Hindi, Gujarati and English.
- All sample people, jobs, ratings, bookings, chat and notifications must be labelled demo; do not imply live users, verified identities, real messages or push delivery.
- No OTP, Supabase, backend/cloud sync, payments, push provider, identity-document upload or production admin authorization in this UI phase.
- Do not add location permissions for this redesign; manual locality selection must remain usable.
- Do not merge to `main`, publish a release, add paid services or change credentials.
- Minimum interactive target is 48dp; support text scaling, semantics, contrast and reduced motion.

## Review Focus

1. **Process recreation during editing:** role, language, search and in-progress local demo state must not unexpectedly reset; test saved-state restoration.
2. **Long Hindi/Gujarati labels and large font scale:** controls must wrap or adapt without clipping/overlap; add locale/semantics UI checks.
3. **No location permission or denied permission:** manual locality search remains fully usable; test no-permission path.
4. **Repeated taps / invalid form input:** job posts, applications and booking transitions must not duplicate or enter invalid states; add validation/state tests.
5. **No backend/provider available:** all demo controls must report only local demo outcomes; test content and status labels for OTP/chat/payment/verification/push surfaces.

---

## Repository Baseline (inspected)

- Launcher activity: `app/src/main/java/in/digitallabourchowk/app/MarketplaceDesignActivity.kt` (declared as MAIN/LAUNCHER in `app/src/main/AndroidManifest.xml`).
- Legacy activity: `app/src/main/java/in/digitallabourchowk/app/MainActivity.kt`; do not assume it is the active screen.
- Current app already has a role/language selector, five-item bottom navigation, category catalogue, search, job-post form, demo worker cards and a local `DemoJobStore`.
- `ServiceCategoryCatalog` already contains 64 localised categories and search/group helpers.
- `DemoJobStore` currently persists job posts with SharedPreferences/JSON only; worker profiles, bookings, attendance/khata and other records need a deliberate local model/store.
- `MarketplaceDesignActivity` already uses `AnimatedContent`, `AnimatedVisibility`, animated navigation icon sizing and an Orange/Blue/Yellow palette. The approved redesign changes the action palette to Orange + Deep Navy and adds consistent component/state quality.
- `app/build.gradle.kts`: AGP 8.7.3, Kotlin 2.0.21, Compose BOM 2024.12.01, minSdk 24, target/compile SDK 35, versionCode 6/versionName 0.6.0, JUnit 4.13.2.
- `settings.gradle.kts` includes one `:app` module. No Gradle wrapper properties or unit test source file were found at the inspected expected paths.
- Inspected workflow `.github/workflows/android.yml` builds a debug APK with Gradle 8.9 but its push trigger currently targets `main`; verify all workflow files before changing CI.

## File Structure / Ownership

- `app/src/main/java/in/digitallabourchowk/app/core/designsystem/**`: colour tokens, typography, shapes, reusable buttons/cards/chips/empty states.
- `app/src/main/java/in/digitallabourchowk/app/MarketplaceDesignActivity.kt`: app shell, role/language/locality state and top-level route selection; keep orchestration here, not all screen internals.
- `app/src/main/java/in/digitallabourchowk/app/feature/home/**`: role-specific dashboard content and hero.
- `app/src/main/java/in/digitallabourchowk/app/feature/categories/**`: category browser, category tile/icon mapping; reuse `core/data/ServiceCategoryCatalog.kt`.
- `app/src/main/java/in/digitallabourchowk/app/feature/search/**`: worker search/filter UI and filtering rules.
- `app/src/main/java/in/digitallabourchowk/app/feature/jobs/**`: job form, job detail/cards and validation.
- `app/src/main/java/in/digitallabourchowk/app/feature/workers/**`: worker profile/list/demo fixture.
- `app/src/main/java/in/digitallabourchowk/app/feature/work/**`: booking, attendance and Digital Khata demo surfaces.
- `app/src/main/java/in/digitallabourchowk/app/feature/communication/**`: local demo messages and notifications.
- `app/src/main/java/in/digitallabourchowk/app/feature/support/**`: reviews, premium, help/safety and admin preview.
- `app/src/main/java/in/digitallabourchowk/app/core/model/**`: typed models and explicit status enums.
- `app/src/main/java/in/digitallabourchowk/app/core/data/**`: repository contracts, local demo stores and deterministic fixtures.
- `app/src/test/java/in/digitallabourchowk/app/**`: unit tests for catalogue, validation, filters and demo state transitions.
- `.github/workflows/**`, `gradle/wrapper/**`, `README.md`: build/test workflow and contributor handoff.

Do not create all listed folders mechanically. Create a focused file only when a task moves a coherent responsibility out of the current launcher file.

---

## Task 1: Reproducible baseline and test foundation

**Files:**
- Create: `gradle/wrapper/gradle-wrapper.properties` and wrapper scripts/jar if absent.
- Modify: `app/build.gradle.kts`, `.github/workflows/android.yml` (or the verified active workflow).
- Create: `app/src/test/java/in/digitallabourchowk/app/BuildContractTest.kt` only if a meaningful pure contract can be tested.

**Interfaces:**
- Establish the repeatable project command: `./gradlew :app:testDebugUnitTest :app:assembleDebug`.
- Keep the existing Android/Compose versions unless baseline evidence proves a compatibility issue.

- [ ] **Step 1: Inspect all workflow files and current branch build status.** Record exact active workflow path and trigger.
- [ ] **Step 2: Add a pinned Gradle 8.9 wrapper** with distribution checksum if wrapper files are absent; do not install or upgrade app dependencies.
- [ ] **Step 3: Update CI** so pushes and pull requests to `redesign/marketplace-v1-plan` run unit tests and assembleDebug; retain manual dispatch if already present.
- [ ] **Step 4: Run baseline test/build** using the wrapper locally or in GitHub Actions; record any pre-existing failure before UI work.
- [ ] **Step 5: Verify** the build still uses applicationId `in.digitallabourchowk.app`, minSdk 24 and current version metadata.

## Task 2: Approved design system and app shell

**Files:**
- Create: `core/designsystem/MarketColors.kt`, `MarketTypography.kt`, `MarketShapes.kt`, and focused shared composables as needed.
- Modify: `MarketplaceDesignActivity.kt`, manifest only if an evidenced launcher issue exists.
- Test: `DesignSystemContractTest.kt` for pure token/contrast rules where practical.

**Interfaces:**
- Expose one app theme and reusable components; screen composables receive state and callbacks rather than owning duplicate app state.
- Preserve current role, language and locality state ownership in the top-level shell until a tested ViewModel migration is justified.

- [ ] **Step 1: Write failing token tests** for exact palette constants and meaningful status colours.
- [ ] **Step 2: Implement Orange/Navy/Yellow/White theme tokens** with orange as primary action and navy for brand/headings; remove old blue-primary action styling.
- [ ] **Step 3: Implement shared button, card, chip, section-heading, badge and empty-state components** with consistent radii/spacing and >=48dp touch targets.
- [ ] **Step 4: Refine header and five-item bottom navigation**; fix selected/unselected language contrast and role-state feedback.
- [ ] **Step 5: Add reduced-motion-aware transitions** for route changes and selected controls; preserve immediate response and avoid decorative loops.
- [ ] **Step 6: Verify** the manifest launches only the intended `MarketplaceDesignActivity` and there is one navigation shell.

## Task 3: Home, categories and localized visual hierarchy

**Files:**
- Create: `feature/home/MarketHome.kt`, `feature/categories/MarketCategories.kt`, `feature/categories/MarketCategoryIcon.kt` where separation is useful.
- Modify: `core/data/ServiceCategoryCatalog.kt`, `MarketplaceDesignActivity.kt`.
- Test: `ServiceCategoryCatalogTest.kt`, `HomeRoleContentTest.kt` (pure/state tests where feasible).

**Interfaces:**
- Reuse `ServiceCategoryCatalog.all`, `search(query, language)` and `groupName(groupId, language)`.
- Keep category selection callback as stable category ID, not localized display text.

- [ ] **Step 1: Test 64 category IDs, unique IDs, non-empty Hindi/Gujarati/English labels, group membership and search by localized/English name.**
- [ ] **Step 2: Complete category icon mapping** so every category/group maps to a relevant existing vector icon; no sparkle glyph or emoji fallback.
- [ ] **Step 3: Build the approved Home hierarchy**: brand/locality header, greeting, search, role-specific hero, category grid, demo work/worker content and quick actions.
- [ ] **Step 4: Separate Worker and Employer dashboard actions** while keeping common visual components consistent.
- [ ] **Step 5: Add polished category browser/search results and useful empty state.**
- [ ] **Step 6: Verify** all three languages, 64-category count and no clipping at narrow screen width.

## Task 4: Worker profiles and discovery

**Files:**
- Create: `feature/workers/WorkerProfile.kt`, `WorkerCard.kt`, `feature/search/WorkerSearch.kt`, `core/model/WorkerProfile.kt`, `core/data/WorkerDemoStore.kt`.
- Modify: `MarketplaceDesignActivity.kt`.
- Test: `WorkerSearchFilterTest.kt`, `WorkerProfileValidationTest.kt`.

**Interfaces:**
- `WorkerProfile` fields: `id: String`, `displayName: String`, `categoryIds: Set<String>`, `experienceYears: Int`, `locality: String`, `rateLabel: String`, `available: Boolean`, `isDemo: Boolean`.
- `WorkerSearchFilter` fields: `query: String`, `locality: String?`, `minRate: Int?`, `maxRate: Int?`, `availableOnly: Boolean`.
- Filter function: `filterWorkers(workers: List<WorkerProfile>, filter: WorkerSearchFilter): List<WorkerProfile>`.

- [ ] **Step 1: Add failing tests** for category, locality, rate-range and availability filtering; include blank query and no-match cases.
- [ ] **Step 2: Implement typed worker demo fixtures** with explicit demo flag and no fabricated verified badge or rating.
- [ ] **Step 3: Implement worker cards and profile details** with skill chips, experience, locality, rate, availability and clear demo disclosure.
- [ ] **Step 4: Implement search filters** with manual locality as the default; no permission prompt or false nearby claim.
- [ ] **Step 5: Verify** filter combinations, empty state, long names and large text scale.

## Task 5: Job post, application and booking lifecycle

**Files:**
- Create: `core/model/Job.kt`, `Application.kt`, `Booking.kt`, `feature/jobs/JobForm.kt`, `JobDetail.kt`, `core/data/LocalJobRepository.kt`.
- Modify: `core/data/DemoJobStore.kt`, `MarketplaceDesignActivity.kt`.
- Test: `JobFormValidationTest.kt`, `JobLifecycleTest.kt`, `BookingTransitionTest.kt`.

**Interfaces:**
- `JobStatus = DRAFT | OPEN | CLOSED`; `ApplicationStatus = PENDING | ACCEPTED | REJECTED | WITHDRAWN`; `BookingStatus = REQUESTED | CONFIRMED | IN_PROGRESS | COMPLETED | CANCELLED`.
- `JobRepository`: `observeJobs(): Flow<List<Job>>`, `saveJob(job: Job)`, `getJob(id: String): Job?`, `updateJobStatus(id: String, status: JobStatus)`.
- Keep current `DemoJobStore` data readable/migratable; do not silently discard user-created local demo jobs.

- [ ] **Step 1: Test required job title/category/locality/wage fields and invalid/blank input.**
- [ ] **Step 2: Define typed job/application/booking models and explicit legal status transitions.**
- [ ] **Step 3: Wrap or migrate existing DemoJobStore behind a repository interface** while preserving its stored records.
- [ ] **Step 4: Complete local job post/edit/close and job detail interactions** with inline validation and confirmation.
- [ ] **Step 5: Implement local apply, accept/reject and booking state transitions**; block duplicate application and invalid transition.
- [ ] **Step 6: Verify** a full worker-to-employer demo flow and app restart persistence.

## Task 6: Attendance, Digital Khata and supporting screens

**Files:**
- Create: `core/model/AttendanceEntry.kt`, `KhataEntry.kt`, `feature/work/AttendanceScreen.kt`, `DigitalKhataScreen.kt`, `feature/communication/MessageInbox.kt`, `NotificationsScreen.kt`, `feature/support/HelpSafetyScreen.kt`, `PremiumScreen.kt`, `AdminPreview.kt`.
- Modify: `MarketplaceDesignActivity.kt`.
- Test: `KhataBalanceTest.kt`, `AttendanceSummaryTest.kt`, `DemoBoundaryTest.kt`.

**Interfaces:**
- `KhataEntry`: `id: String`, `workerId: String`, `kind: ADVANCE | PAYMENT | WAGE`, `amountPaise: Long`, `note: String`, `createdAtEpochMillis: Long`.
- Balance is derived from entries (earned wages minus advances/payments as defined by the UI ledger); never store an independently editable balance.
- Messages/notifications are local demo records; no real send/delivery contract is exposed.

- [ ] **Step 1: Test attendance day summaries and khata arithmetic**, including zero balance, advance greater than earned amount and empty ledger.
- [ ] **Step 2: Implement local attendance entries and Digital Khata ledger** with date, amount, entry type and derived balance.
- [ ] **Step 3: Implement booking, attendance, saved workers and khata destinations** with complete loading/empty/success states.
- [ ] **Step 4: Implement message inbox/chat and notification centre** with persistent Demo labels and no false delivery claims.
- [ ] **Step 5: Complete premium, help/safety/report and admin preview**; gate admin preview and avoid sensitive ID-document collection.
- [ ] **Step 6: Test** demo labels, report validation, premium no-guarantee wording and no fabricated reviews/verification.

## Task 7: Localization, accessibility and visual QA

**Files:**
- Modify: all new/updated UI files and existing localization source/resources.
- Create: `LocalizationCompletenessTest.kt`, `AccessibilityChecklist.md` if useful.
- Test: unit/resource checks plus manual/emulator UI verification.

- [ ] **Step 1: Move remaining hard-coded labels into a single typed localization source/resource set** for Hindi, Gujarati and English.
- [ ] **Step 2: Test** every required key exists in all three languages and fallback is deterministic.
- [ ] **Step 3: Add content descriptions, semantics, readable contrast, 48dp targets and text scaling behavior.**
- [ ] **Step 4: Verify reduced-motion preference** and transitions under system animator scale 0.
- [ ] **Step 5: Capture real emulator/device screenshots** only if an Android test device/emulator is available; inspect home, category, worker profile, job form, booking and khata screens.
- [ ] **Step 6: Verify** narrow screen, large font, empty/error/loading states and back navigation.

## Task 8: Security review, CI verification and handoff

**Files:**
- Modify: verified active `.github/workflows/**`, `README.md`, release notes.
- Review: `AndroidManifest.xml`, Gradle dependencies, all local persistence and exported activities.

- [ ] **Step 1: Review manifest permissions/exported components, local storage, backup policy, logs and embedded configuration.**
- [ ] **Step 2: Run** `./gradlew :app:testDebugUnitTest :app:lintDebug :app:assembleDebug`; record exact outputs.
- [ ] **Step 3: Inspect APK metadata** to verify package ID, minSdk and version upgrade compatibility.
- [ ] **Step 4: Run CI on the redesign branch** and inspect the exact APK artifact; do not claim a build succeeded until the workflow result is successful.
- [ ] **Step 5: Self-review the full diff** for regressions, dead buttons, misleading demo/live claims, hardcoded language strings and unnecessary dependencies.
- [ ] **Step 6: Update README** with build instructions, UI scope, demo boundaries, tests, known limitations and rollback.
- [ ] **Step 7: Stop before merge/release/backend integration**; request separate approval for those actions.

## Verification Matrix

| ID | Acceptance criterion | Evidence |
|---|---|---|
| UI-01 | Approved Orange/Navy/Yellow/White visual system | Theme token tests + manual screen review |
| UI-02 | Manifest-selected app shell only | Manifest inspection + launch smoke test |
| UI-03 | Worker and Employer experiences are distinct | Role navigation tests |
| UI-04 | All 64 categories searchable/localised | Catalogue unit tests |
| UI-05 | Worker search filters work | Filter unit tests |
| UI-06 | Profile/job/application/booking demo flow works | Model/repository and UI workflow tests |
| UI-07 | Attendance/khata balance is correct | Ledger arithmetic tests |
| UI-08 | Messages/notifications/premium/admin are honest demo previews | Demo-boundary/content tests |
| UI-09 | Hindi/Gujarati/English complete and readable | Localization test + device checks |
| UI-10 | Accessibility and reduced motion | Compose semantics + manual checks |
| UI-11 | App identity retained | APK metadata inspection |
| UI-12 | Tests, lint and APK build pass | Exact Gradle/CI outputs |

## Rollback and Handoff

- Keep all work on `redesign/marketplace-v1-plan`; `main` is the untouched release baseline.
- Implement in small independently testable commits; never bundle unrelated work.
- If a task fails verification, stop at that task and fix it before continuing.
- Preserve existing SharedPreferences demo jobs when changing storage.
- Do not merge, publish, enable OTP, connect Supabase or provision external services without separate explicit approval.
