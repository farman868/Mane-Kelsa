# Mane-Kelsa (Digital Naka)

[![Android CI](https://github.com/farman868/Mane-Kelsa/actions/workflows/android-ci.yml/badge.svg)](https://github.com/farman868/Mane-Kelsa/actions/workflows/android-ci.yml)

**Mane-Kelsa** is a hyper-local Android work directory built with **Kotlin**, **Jetpack Compose**, **Material 3**, and optional **Firebase Firestore** sync. It connects daily-wage workers and local residents/contractors for **2-hour, half-day, and full-day** tasks, with full **English** and **Kannada (ಕನ್ನಡ)** support.

## Screenshots

| Role Selection | Worker Directory | Jobs Board | Earnings Tracker | Operations Profile |
| :---: | :---: | :---: | :---: | :---: |
| <img src="docs/screenshots/01-role-selection.png" width="180" alt="Role selection screen" /> | <img src="docs/screenshots/02-directory.png" width="180" alt="Worker directory screen" /> | <img src="docs/screenshots/03-jobs.png" width="180" alt="Jobs board screen" /> | <img src="docs/screenshots/04-earnings.png" width="180" alt="Earnings tracker screen" /> | <img src="docs/screenshots/05-profile.png" width="180" alt="Admin profile dashboard" /> |

## Features

- **Role-Based Experience**
  - **Worker**: Manage your profile, toggle **Available / Not Available** with a large high-contrast button, browse & accept nearby Open jobs, mark accepted jobs Complete, and track earnings.
  - **Resident / Admin**: Search & filter workers, call or SMS directly, post validated jobs, manage worker listings (add/edit/delete), mark jobs complete, and view operations stats.
- **Hyper-Local Directory**
  - Live search by name, area, or skill.
  - Skill category chips (`Cleaning`, `Gardening`, `Plumbing`, `Electrical`, `Painting`, `Carpentry`, `Masonry`, `Helper`).
  - Advanced filter sheet: Sort (`Nearest`, `Lowest Rate`, `Top Rated`), Max Daily Rate slider, Duration (`2 Hours`, `Half-Day`, `Full-Day`), Gender, and `Available only`.
  - One-tap `Call Now` (`ACTION_DIAL`, no `CALL_PHONE` permission needed) and `SMS` buttons.
  - Real `Thumbs Up` recommendations that update worker rating & review count.
- **Full Job Lifecycle**
  - Post new jobs with validation, filter by `Open` / `Accepted` / `Completed` / `All`, accept work as the active worker, call the contractor directly, and mark complete.
  - Completing a job automatically logs an **Earnings** record.
- **Earnings Tracker**
  - Shows Total Earned, Last 24 hrs, Completed Jobs count, payment history, and **+ Add Entry** for offline cash work.
- **Bilingual (English & ಕನ್ನಡ)**
  - In-app language switcher available on both the role screen and the top bar of every tab, persisted across restarts (`129/129` strings translated).
- **Works Offline Out of the Box + Optional Live Firebase Sync**
  - Runs immediately without `google-services.json` using persistent local storage (`SharedPreferences` + JSON).
  - Automatically switches to real-time **Firebase Firestore** when `google-services.json` is added and the Google Services plugin is enabled.

## Architecture

```
app/src/main/java/com/manekelsa/app/
├── MainActivity.kt                  # Locale persistence, role selector, navigation host
├── EarningsRecord.kt                # Firestore-compatible earnings model
├── FirebaseManager.kt               # Firestore listeners & CRUD helpers
├── data/
│   ├── model/
│   │   ├── Worker.kt                # Unified Worker model (@PropertyName for isAvailable)
│   │   ├── JobPost.kt               # Job lifecycle model
│   │   └── AppModels.kt             # Roles, filters, validation & pure logic helpers
│   └── repository/
│       ├── MockRepository.kt        # Hubli seed data for workers, jobs, and earnings
│       └── LocalDataStore.kt        # Persistent local JSON storage
├── viewmodel/
│   └── WorkerViewModel.kt           # Unified StateFlow ViewModel (local + Firebase)
└── ui/
    ├── theme/                       # High-contrast Amber/Charcoal Material 3 theme
    ├── utils/                       # Dial/SMS intents, localized label mappers, formatting
    ├── components/                  # AvailabilityToggle, WorkerCard, FormDialogs
    └── screens/HomeScreen.kt        # Directory, Jobs, Earnings, and Profile tabs
```

## Enabling Live Firebase Sync (Optional)

1. Create a Firebase project and register an Android app with package name `com.manekelsa.app`.
2. Download `google-services.json` into `app/google-services.json`.
3. Uncomment `id("com.google.gms.google-services")` in `app/build.gradle.kts`.
4. Deploy `firestore.rules` to your Firestore database (and enable Firebase Phone Auth before going to production).
5. Sync Gradle & run — the header badge will switch from **Local Mode** to **Live Sync**.

## Build & Test

1. Open this folder in **Android Studio** (JDK 17+ and Android SDK 34).
2. Ensure `local.properties` points `sdk.dir` to your local Android SDK path.
3. Run unit tests:
   ```bash
   ./gradlew testDebugUnitTest
   ```
4. Build debug APK:
   ```bash
   ./gradlew assembleDebug
   ```

## Try the App

- **Live in browser**: Embed/host `app-debug.apk` on [Appetize.io](https://appetize.io/) (upload the APK from GitHub Releases or CI artifacts).
- **On an Android device**: Download the latest `app-debug.apk` from the **Actions** tab (artifact: `mane-kelsa-debug-apk`) or **Releases**, or install directly via:
  ```bash
  adb install -r app/build/outputs/apk/debug/app-debug.apk
  ```
