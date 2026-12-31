# Digital Labour Chowk — Marketplace V1 Design

**Status:** Proposed design for owner review  
**Approved visual direction:** Market — Blue + Orange + Yellow + White  
**Scope:** Full mobile product experience; production service integrations remain gated on credentials and backend provisioning.  
**Target:** Existing Android application, package `in.digitallabourchowk.app`, Android minSdk 24.

## 1. Product intent

“लेबर चौक अब सड़क पर नहीं, फोन में!” A trustworthy local-work marketplace that helps workers present skills and availability and helps employers discover, contact, and hire them. The experience must feel like a polished Indian services marketplace—not a chatbot or generic AI template.

## 2. Actors and trust

- **Worker:** creates a skills profile, selects service categories, sets experience, service area, rate and availability; receives job requests; accepts/declines; tracks work and receives reviews.
- **Employer:** searches workers, filters by skill/location/rate/availability, saves profiles, posts work, reviews applicants, requests/creates bookings and rates completed work.
- **Admin:** reviews verification submissions, handles reports and moderation, and views operational summaries.
- **Guest/demo user:** can explore clearly marked sample content. Sample people, reviews, availability, bookings and job posts must never be represented as verified/live.

Premium visibility is an optional, clearly labelled placement boost. It cannot promise work, alter ratings, fabricate verification, or hide ordinary search results unfairly.

## 3. Visual system

- Primary: confident marketplace blue; accent: energetic orange; highlight: warm yellow; surfaces: white and pale neutral.
- Use a clear logo mark combining a worker/tool motif and a local-work/community cue. Build as native vector artwork so it remains crisp and does not depend on a raster image.
- Typography: legible Hindi-first hierarchy with appropriate fallback fonts; short labels and readable body text.
- Cards: generous spacing, clear hierarchy, useful category icons, restrained elevation, consistent radii.
- Worker imagery: real, appropriately licensed Indian tradesperson photography only. Do not use AI-generated portraits or imply stock subjects are actual local workers. Any sample profile is labelled “Demo profile”.
- Motion: restrained page transitions, pressed states, availability/status transitions, loading placeholders, booking progress and success feedback. Respect system reduced-motion preference.
- Accessibility: scalable text, semantic labels, contrast, keyboard/focus where relevant, and minimum 48dp touch targets.

## 4. Navigation and screens

Primary bottom navigation adapts by role. The following 20 screen destinations form the product map:

1. Welcome and language
2. Worker / Employer role choice
3. Role-specific home dashboard
4. All service categories
5. Category detail and subcategories
6. Nearby workers
7. Worker profile
8. Search and filters
9. Post a job
10. Job detail
11. Applications and booking requests
12. My jobs / work history
13. Conversation inbox and chat UI
14. Notifications centre
15. Reviews and ratings
16. Premium visibility information and selection
17. Saved workers
18. Profile and settings
19. Help, safety and report flow
20. Admin verification / moderation dashboard

The admin destination is role-protected in the real service. In local demo mode it is a clearly labelled preview, not an exposed production admin capability.

## 5. Category catalogue (64)

- **Construction:** mason, construction helper, plaster worker, RCC worker, shuttering carpenter, bar bender, tile fitter, marble fitter, granite fitter, painter, welder, fabricator.
- **Electrical and appliances:** electrician, house wiring, inverter technician, solar technician, CCTV installer, AC technician, refrigerator repair, washing-machine repair.
- **Plumbing and water:** plumber, borewell service, water-motor repair, water-tank cleaning, pipeline fitter, sanitary fitter.
- **Wood and furniture:** carpenter, furniture maker, modular-kitchen fitter, door/window fitter.
- **Home work:** house cleaner, deep cleaner, cook, dishwashing helper, laundry worker, ironing worker, housekeeping staff, babysitting helper.
- **Outdoor and property:** gardener, gardening helper, pest-control service, roof repair, waterproofing worker.
- **Vehicle services:** driver, vehicle mechanic, bike repair, car wash, puncture repair.
- **Other work:** loading worker, unloading worker, packing worker, delivery worker, security guard, office assistant, shop helper, general labourer, agricultural labourer.

Category count is a catalogue target; categories must be searchable, grouped, localised, and represented in data rather than hard-coded as decorative cards.

## 6. Core workflows

### Worker
- Create/edit profile → choose skills/categories → add experience, rate and service area → set availability.
- Discover job posts → inspect details → apply/contact → see request state → accept/decline → mark work complete.
- View history, saved work, notifications and received reviews.

### Employer
- Search/filter workers → inspect profile → save/contact → create job post → review applications → request/confirm booking → mark completion → leave a review.
- View posted jobs, applicants, booking state, reports and saved workers.

### Admin
- Review submitted verification metadata → approve/reject with reason → moderate reports and demo content.
- Never display sensitive identity documents in ordinary worker cards or logs.

## 7. Data and architecture

Native Kotlin + Jetpack Compose, with a feature-oriented structure:
- `core/designsystem`: theme, typography, reusable cards, buttons, icons and navigation shell.
- `core/model`: Worker, Employer, Category, Job, Application, Booking, Review, Conversation, Notification, Verification and Report.
- `core/data`: repository interfaces, local demo repository, persistence and mapping.
- `feature/*`: onboarding, home, categories, search, worker profile, jobs, bookings, messages, notifications, reviews, premium, profile, help and admin.
- ViewModels own screen state; repositories own data access; composables remain state-driven.
- Persist local user preferences and demo-created records across process restarts. Include explicit demo reset and demo-data labelling.
- Design repository interfaces so a real authenticated API can replace the local data source without rewriting UI.
- No secret keys, OTP credentials, admin credentials or payment credentials in the Android app or Git.
- Offline, loading, empty, error, permission-denied and retry states are designed intentionally.

## 8. Scope boundary: what “full” means

The app experience and local workflows are in scope. A real OTP service, cloud database, push delivery, payments, identity verification provider, maps/geocoding and production admin authorization require chosen providers, accounts, credentials, server-side configuration and privacy/legal decisions. Until those are provisioned, the app must label those flows as demo/local and must not claim a real SMS, payment, verification, notification or cloud booking occurred.

No live payments or real identity-document uploads are enabled by this design. Location permission is optional; manual area selection remains available. Precise location is requested only at the point a nearby search genuinely needs it.

## 9. Acceptance criteria

- Existing applicationId is preserved; versionCode increases so the new APK can update the installed app.
- App launches to a polished welcome flow and supports Hindi, Gujarati and English selection.
- Worker and Employer roles show distinct navigation and dashboards.
- At least 64 searchable categories appear in grouped sections and category details.
- Worker search supports skill/category, locality, rate and availability filters; no fabricated “nearby” results are presented as live.
- Worker profile, job post, application, booking state, saved worker and review flows work end-to-end in local demo mode and survive app restart.
- Chat, notifications, premium, verification and admin screens visibly distinguish demo-only behavior from live service behavior.
- Form validation, empty/error/loading states, back navigation, accessibility semantics and reduced-motion behavior are covered.
- No fake ratings, fake verification, guaranteed-job claims or misleading live status.
- GitHub Actions produces a debug APK and tests/build checks are reported with exact evidence.

## 10. Risks and mitigations

- **No backend/provider credentials:** ship an honest local demo with repository boundaries; keep live OTP/cloud/payment features gated.
- **Misleading sample data:** persistent “Demo” labels and no invented verification/live status.
- **Privacy:** minimum permissions, no sensitive identity document storage in demo, no secrets in source.
- **Compatibility:** retain package ID and minSdk; verify dependency/API compatibility before adding libraries.
- **Image licensing/performance:** use only assets with clear permitted usage, document attribution/licence, resize/cache appropriately; otherwise ship vector category art instead of questionable photos.
- **Scope size:** implement in vertical slices and verify each workflow before proceeding.

## 11. Rollback

All work is isolated on `redesign/marketplace-v1-plan`. Do not overwrite main until the design and implementation are reviewed. The existing main branch and installed app remain the rollback baseline.
