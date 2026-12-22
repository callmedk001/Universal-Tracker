# Universal Tracker

**Universal Tracker** is an offline-first, privacy-focused personal tracking application for Android built with Kotlin, Jetpack Compose, and Material 3. It brings tasks, expenses, habits, goals, and notes together in a single modular architecture powered by local Room storage and optional Firebase authentication.

---

## Features

- **Unified Dashboard & Navigation**: Home dashboard summary cards, All Trackers hub, Calendar view, Insights, and Global Search across every tracker.
- **Tasks**: Create, edit, organize, and complete tasks with due times and local reminder notifications.
- **Expenses & Budgets**: Track transactions using integer minor-unit math (avoiding floating-point rounding errors), manage categories, and monitor budgets with budget alerts.
- **Habits**: Track daily habits, streaks, and scheduled habit reminders.
- **Goals**: Define and track personal goals and progress milestones.
- **Notes**: Create, search, and manage personal notes offline.
- **Local Reminders & Notifications**: Exact alarm scheduling via `AlarmManager` with automatic `WorkManager` fallback, quiet hours (default 10:00 PM – 7:00 AM), notification channels (`ut_reminders`, `ut_budgets`, `ut_summary`), branded monochrome notification icon (`ic_notification.xml`), and 10-minute **Snooze** action.
- **Security & Privacy**:
  - App Lock with PBKDF2WithHmacSHA256 PIN hashing (120,000 iterations), rate limiting, and lockout protection stored in `EncryptedSharedPreferences`.
  - Native AndroidX `BiometricPrompt` authentication with PIN fallback.
  - 24-character recovery key and client-side AES-256-GCM encryption helpers.
  - `android:allowBackup="false"` in `AndroidManifest.xml` to prevent unintended cloud extraction.
- **Encrypted Backup & Export**: Client-side AES-256-GCM `.utbak` encrypted backups with PBKDF2-derived keys, JSON round-trip restore, and CSV export.
- **Authentication Options**: Google Sign-In (Credential Manager + Firebase Auth), Email/Password sign-in, and **Continue Without Account** (100% local-only mode).

---

## Technology Stack

| Category | Technology |
| --- | --- |
| **Language** | Kotlin 2.1.0 |
| **UI** | Jetpack Compose (BOM 2024.12.01), Material 3, Navigation Compose |
| **DI** | Dagger Hilt 2.54 + KSP 2.1.0-1.0.29 |
| **Local Storage** | Room 2.6.1, DataStore Preferences 1.1.2 |
| **Background Work** | WorkManager 2.10.0, AlarmManager |
| **Security** | AndroidX Biometric 1.1.0, Security Crypto 1.1.0-alpha06, PBKDF2WithHmacSHA256, AES-256-GCM |
| **Serialization** | kotlinx.serialization JSON 1.7.3 |
| **Authentication** | Firebase BoM 33.7.0 (`firebase-auth-ktx`), Credential Manager 1.3.0, Google ID 1.1.1 |
| **Build System** | Android Gradle Plugin 8.7.3, Gradle 8.10.2, Java 17 (`minSdk = 26`, `compileSdk = 35`, `targetSdk = 35`) |
| **Testing** | JUnit 4.13.2, AndroidX JUnit 1.2.1, Espresso 3.6.1 |

---

## Architecture

Universal Tracker uses a multi-module, plugin-oriented Android architecture where each tracker implements the `TrackerPlugin` contract (`core:model`) and integrates into the dashboard, search, and calendar via Hilt multibindings (`@IntoSet`):

```text
UniversalTracker/
├── app/                   # Main application, navigation host, Hilt entry point, MainViewModel
├── core/
│   ├── model/             # Domain models and TrackerPlugin interface
│   ├── ui/                # Material 3 theme, shared Compose components, branding assets
│   ├── database/          # Room database, DAOs, repositories, AlarmManager/WorkManager notifications
│   ├── backup/            # AES-256-GCM .utbak backup/restore crypto and CSV exporter
│   ├── network/           # Swappable AuthDataSource & CloudSyncDataSource interfaces + Firebase auth
│   └── security/          # BiometricPrompt, PBKDF2 PIN lock, recovery key, AES-256-GCM utilities
└── feature/
    ├── auth/              # Onboarding, Google/Email sign-in, local-only mode
    ├── dashboard/         # Home dashboard, All Trackers, Calendar, Insights, Global Search
    ├── tasks/             # Task management and reminders
    ├── expenses/          # Transactions, budgets, and categories
    ├── habits/            # Habit tracking and streaks
    ├── goals/             # Goal tracking and milestones
    ├── notes/             # Note editor and list
    └── settings/          # Appearance, preferences, notifications, security, backup/export
```

> **Note on Cloud Sync**: The UI reads directly from Room (offline-first). `CloudSyncDataSource` is currently bound to `LocalFallbackCloudSyncDataSource`, allowing developers to plug in Firestore or another backend later without changing feature modules.

---

## Installation & Firebase Setup

This repository intentionally excludes private Firebase credentials (`app/google-services.json`). To build and run with your own Firebase project (works on the free **Firebase Spark Plan**):

1. Open the project directory in Android Studio (or navigate to the local repository folder in your terminal).
2. Open the [Firebase Console](https://console.firebase.google.com/) and create a new project.
3. Add an **Android app** with package name:
   ```text
   com.universaltracker.app
   ```
4. Download your `google-services.json` and place it at:
   ```text
   app/google-services.json
   ```
   *(This file is git-ignored and must never be committed.)*
5. In **Authentication → Sign-in method**:
   - Enable **Google** (add your debug/release SHA-1 fingerprint).
   - Enable **Email/Password**.
6. If you enable Cloud Firestore, create it in **Production mode** and restrict access per user:
   ```javascript
   rules_version = '2';
   service cloud.firestore {
     match /databases/{database}/documents {
       match /users/{userId}/{document=**} {
         allow read, write: if request.auth != null && request.auth.uid == userId;
       }
     }
   }
   ```

See [FIREBASE_SETUP.md](FIREBASE_SETUP.md) for a concise setup checklist.

---

## Build & Test Instructions

### Prerequisites
- Android Studio (Koala or newer recommended)
- JDK 17
- Android SDK 35

### Build Debug APK
```bash
./gradlew :app:assembleDebug
```
*(On Windows PowerShell, use `.\gradlew.bat :app:assembleDebug`.)*

### Run Unit Tests
```bash
./gradlew testDebugUnitTest
```

### Build Release APK
```bash
./gradlew :app:assembleRelease
```
Configure your own local signing keystore via untracked local configuration (`keystore.properties` / `key.properties` are git-ignored).

---

## Screenshots

Screenshots are intentionally omitted from this initial commit until sanitized, PII-free screenshots are approved for publication.

---

## Security & Privacy

- **Offline-First Storage**: All user tracker data is stored locally in Room on the device.
- **No Tracked Secrets**: `google-services.json`, Firebase admin credentials, signing keystores, local databases, `.utbak` backups, QA logs, and personal data are excluded via `.gitignore`.
- **Strong Local Security**: PINs are hashed with `PBKDF2WithHmacSHA256` (120,000 iterations) and salted per device inside `EncryptedSharedPreferences`. Encrypted backup archives use `AES/GCM/NoPadding` with a random 16-byte salt and 12-byte IV.
- **No Unintended OS Backups**: `android:allowBackup="false"` is configured in the manifest.
- **Exported Components**: Only `MainActivity` is exported; all broadcast receivers (`ReminderReceiver`, `ReminderActionReceiver`, `BootReceiver`) use `android:exported="false"`.

---

## Licence

Copyright (c) 2026 Dineshkumar M M. All rights reserved.

Universal Tracker's original source code is governed by a **Custom Proprietary Software Licence** (see [LICENSE](LICENSE)). The repository is publicly visible for viewing and evaluation only; unauthorized copying, modification, redistribution, resale, commercial use, sublicensing, or creation of derivative works is prohibited without prior written permission from the copyright owner, except as permitted by applicable law or GitHub's Terms of Service.

Third-party libraries (AndroidX, Jetpack Compose, Kotlin, Hilt, Room, Firebase, WorkManager, JUnit, etc.) remain subject to their respective upstream licences and attribution requirements.
