# Digital Labour Chowk

Native Android marketplace for local workers and employers.

**Current redesign branch:** `redesign/marketplace-v1-plan`  
**Current app version:** 0.4.0 (versionCode 4)  
**Application ID:** `in.digitallabourchowk.app`  
**Minimum Android:** 7.0 / API 24

## Build and test

The Marketplace Redesign CI workflow runs unit tests and assembles a debug APK on pushes to this redesign branch.

- Open GitHub Actions → **Marketplace Redesign CI**.
- Download the `digital-labour-chowk-redesign-debug-apk` artifact from a successful run.

## Implemented in the first native slice

- Blue, orange, yellow and white marketplace visual theme.
- Native vector brand mark and launcher icon.
- Worker / Employer role switch with separate home actions.
- Hindi, Gujarati and English language selector; category names and primary navigation are localized.
- 64 searchable service categories grouped across construction, electrical, plumbing, wood/furniture, home services, outdoor/property, vehicles and other work.
- Demo worker discovery with locality and skill search; sample profiles are clearly labelled and are not verified/live.
- Employer job-post form with validation and local on-device persistence. Demo posts survive app restarts but are not shared with other devices or users.
- Dedicated preview destinations for bookings, messages, notifications, premium visibility, admin review and help/safety.
- Premium copy explicitly does not guarantee work or income.

## Demo versus production

This branch is a native, local-first implementation slice. It is **not a live labour marketplace yet**.

The following require a backend, provider selection, credentials and server-side authorization before they can be represented as live features:

- OTP, registration, sign-in and account recovery.
- Cloud worker profiles, job listings, applications, booking and chat synchronization.
- Push notifications and real-time messaging.
- Payment processing and paid premium placement.
- Identity verification, moderation tools and production admin roles.
- Live geocoding and nearby search.

The app must not show sample workers, ratings, availability or demo job posts as verified live records. Manual locality entry remains available; no location permission is requested by this slice.

## Design and implementation records

- [Approved Marketplace V1 design](docs/specs/digital-labour-chowk-v1-design.md)
- [Marketplace V1 implementation plan](docs/superpowers/plans/digital-labour-chowk-v1.md)

Work is isolated on the redesign branch. The `main` branch has not been modified.
