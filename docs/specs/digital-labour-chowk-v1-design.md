# Digital Labour Chowk — Premium Labour Marketplace UI Design

**Status:** Approved by product owner on 2027-01-01  
**Branch:** `redesign/marketplace-v1-plan`  
**Target:** Existing native Android app, package `in.digitallabourchowk.app`, minSdk 24  
**Design direction:** Premium Indian Labour Marketplace — White + Orange + Deep Navy + Warm Yellow

## 1. Product intent

Digital Labour Chowk helps daily-wage workers, skilled tradespeople, contractors and local employers discover each other without needing a complex job portal. The experience should feel like a carefully crafted Indian marketplace built by an experienced product team: clear, warm, trustworthy, fast and practical for people who may not be comfortable with complicated apps.

Primary product promise: **“काम भी, कामगार भी — एक ही जगह।”**

The worker's most important actions should be obvious within the first screen: find work, show skills, update availability and track work/payment records. Employers should be able to discover workers, post a job and manage requests without navigating through unrelated features.

## 2. Users and roles

- **Worker:** browses work, maintains a skill profile, sets locality/rate/availability, responds to requests and tracks attendance/khata.
- **Employer:** searches workers, filters by skill/locality/rate/availability, posts jobs, manages requests/bookings and records completion.
- **Contractor/team lead:** future role extension for group hiring and team coordination; in this UI phase it may be represented through a clearly labelled preview only if the current app supports it without confusing the two primary roles.
- **Demo visitor:** explores sample data. Sample workers, job posts, ratings, availability and messages must be visibly labelled demo and must never imply real local users or verified status.
- **Admin:** preview-only moderation surface. Production admin access must be server-authorized and is not enabled by this UI work.

## 3. Approved visual identity

### Palette

| Token | Value | Use |
|---|---|---|
| Primary Orange | `#F97316` | Main actions, active states, key accents |
| Warm Yellow | `#FFC857` | Secondary highlight, selected chips, brand detail |
| Deep Navy | `#172B4D` | Brand, headings, high-contrast surfaces |
| App Background | `#F7F8FA` | Main canvas |
| Surface | `#FFFFFF` | Cards, sheets, inputs |
| Main Text | `#202938` | Body and headings |
| Muted Text | `#667085` | Secondary labels |
| Border | `#E4E7EC` | Dividers and input outlines |
| Success | `#15803D` | Confirmed local-demo success only |
| Warning | `#B45309` | Caution and pending states |

Orange is the primary action colour. Navy anchors the brand and important headings. Yellow is a restrained highlight, not a replacement for text contrast. Do not revert to the older blue-primary palette.

### Typography and iconography

- Use native Android/Compose text styles with appropriate Hindi, Gujarati and Latin fallback rendering.
- Establish a consistent scale for screen title, section title, card title, body, metadata and button label.
- Use one coherent Material Symbols/Compose vector icon family; icons must be meaningful and consistent in stroke/weight.
- Do not use emoji, repeated sparkle glyphs, initials-only avatars as a substitute for profile imagery, or arbitrary decorative icons.
- Use vector category illustrations/icons by trade. Profile images may be user-provided in a future real profile flow; demo profiles must use neutral placeholders and a clear “Demo profile” label. Do not use generated/stock portraits that could be mistaken for actual local workers.

### Components

- Cards: white surface, consistent 14–20dp corner radius, restrained elevation/border and predictable internal spacing.
- Primary buttons: orange, high-contrast label, minimum 48dp touch target, visible pressed/disabled/loading states.
- Secondary actions: navy/neutral outline or text action; avoid competing primary buttons.
- Search: clear query field, leading search icon, optional voice affordance only as a non-functional demo control until speech integration is separately approved.
- Bottom navigation: five stable, role-aware destinations; selected icon/label use orange with a soft tinted background.
- Forms: short steps, visible labels, inline validation and clear save/cancel feedback.
- Badges: use only for meaningful states (Demo, Pending, Completed); never decorate every card.

## 4. Screen map and expected behaviour

### Shared entry and navigation
1. Splash/brand entry: concise logo/brand reveal; no long forced animation.
2. Language selection: Hindi, Gujarati and English; selected and unselected states must both have readable contrast.
3. Role selection/switch: Worker and Employer are the primary roles; preserve selection across normal app restarts.
4. Shared header: brand, locality selector, notifications and role/language controls where appropriate.
5. Bottom navigation: Home, Categories/Services, Post, Search, Profile; adapt labels/actions to the selected role without hiding essential destinations.

### Worker experience
- Home: greeting, work search, relevant categories, clearly labelled demo jobs, availability/profile-completion prompt and quick access to bookings, messages, attendance and Digital Khata.
- Categories: searchable grouped catalogue; every category has a relevant vector icon and Hindi/Gujarati/English name.
- Jobs: job card/detail with work type, locality, wage basis, schedule, description and demo status.
- Profile: skills, experience, service area, rate, availability and portfolio placeholder; save/edit feedback.
- Bookings/work history: clear status timeline and empty states.
- Attendance/Digital Khata: date-wise attendance, advance, received payment and calculated balance. All records remain local demo records in this phase.

### Employer experience
- Home: worker discovery entry, category shortcuts, post-job action and own demo job/request summary.
- Search: category/skill, locality, rate and availability filters; manual locality search always works without location permission.
- Worker profile: skills, experience, locality, rate, availability and demo disclosure; call/WhatsApp controls are visual demo actions only unless the user explicitly approves real intents later.
- Post job: concise validated form with work title/category, locality, wage, date/duration and details.
- Applications/bookings: clear pending/accepted/rejected/completed states with local-demo transitions.

### Shared and supporting screens
- Messages: inbox and chat visual design with demo conversation labelling; no claim that a real message was sent.
- Notifications: local demo notification centre; no claim of push delivery.
- Reviews: allow only after a completed local demo booking; never fabricate ratings.
- Premium: explain optional visibility benefits; never promise work/income or imply payment has occurred.
- Help & Safety: report/help flow with validation and clear confirmation.
- Admin/verification: preview only, clearly gated; no identity document collection or real verification decision in this phase.

## 5. Motion and interaction

Use purposeful, lightweight motion to communicate state:
- Page changes: subtle fade/short horizontal slide (roughly 160–240ms).
- Cards and expanding sections: animate content size/visibility only where it clarifies hierarchy.
- Buttons: immediate pressed feedback; loading state for operations.
- Bottom navigation: small icon/indicator transition.
- Form success/error: short, readable feedback.
- Booking/attendance/khata status changes: animate only the changed value/state, not the whole screen.

Respect Android system animator/reduced-motion preferences. Do not use looping decorative animations, parallax, excessive bounce, or motion that delays a worker's primary task.

## 6. Accessibility, localization and device constraints

- Minimum 48dp touch targets for all primary interactive controls.
- Maintain WCAG-conscious contrast, scalable text and Compose semantics/content descriptions.
- No clipped Hindi/Gujarati strings; test narrow Android phone widths and larger font scale.
- Every user-facing string must be localized in Hindi, Gujarati and English; avoid mixed-language hardcoded labels.
- Maintain usable manual locality selection if location permission is denied or unavailable.
- Keep scrolling smooth on modest Android hardware; avoid large image assets and unnecessary animation work.

## 7. Architecture and implementation boundaries

- Preserve the existing native Kotlin + Jetpack Compose application and package ID.
- Reuse the current launcher activity and current app structure after confirming the manifest entry point; do not create a second competing navigation shell.
- Centralize design tokens, typography, shapes, reusable cards/buttons and icon mapping.
- Keep screen state in the existing state holder/ViewModel/repository pattern where present; do not duplicate sources of truth.
- Keep demo data clearly separated from future live repositories.
- No new dependency unless a concrete UI or test requirement justifies it and compatibility is verified.
- No OTP, Supabase, backend, cloud sync, push notifications, payments, real identity verification or production admin permissions in this phase.
- No new location permission request for a static UI redesign. Nearby search remains manual/local demo until separately approved.

## 8. Acceptance criteria

1. The approved Orange/Navy/Yellow/White palette is consistently applied, with orange as primary action colour.
2. Every in-scope screen has a complete designed state; no generic placeholder/“coming soon” page is presented as a finished feature.
3. Every visible control has a meaningful local-demo action or is visibly disabled with an explanation.
4. Worker and Employer flows have distinct, coherent navigation and dashboard content.
5. All 64 catalogue categories are searchable, grouped, localised and use meaningful icon mapping.
6. Search, job posting, profile editing, booking, attendance and khata demo interactions show validation and state feedback.
7. Demo data and demo-only functions are unmistakably labelled; no fake live/verified state, fake ratings or job guarantees.
8. Hindi, Gujarati and English layouts have no contrast, clipping or fallback-text defects.
9. Motion is restrained, responsive and reduced-motion aware.
10. App identity and minSdk are preserved; build/test evidence is recorded before declaring completion.

## 9. Risks and rollback

- **Existing duplicate/legacy activity code:** inspect the manifest launcher and consolidate on the actual launcher instead of editing a dead activity.
- **Single large Compose file:** refactor only along screen/component boundaries needed for this work; avoid a risky all-at-once rewrite.
- **Demo/live confusion:** label demo content at source and UI; no fake delivery/verification claims.
- **Device performance:** use vector icons and bounded animations; verify on a modest Android device.
- **Rollback:** all changes stay on `redesign/marketplace-v1-plan`; preserve `main` and keep each implementation slice independently revertible.
