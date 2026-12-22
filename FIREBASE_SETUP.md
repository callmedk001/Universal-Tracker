# Firebase Spark Plan ($0/month) Setup Guide

Universal Tracker is designed to run 100% free on the **Firebase Spark Plan** (no billing card required):

1. Open the [Firebase Console](https://console.firebase.google.com/) and create a new project named **Universal Tracker** (Spark Plan).
2. Add an **Android App** with package name: `com.universaltracker.app`.
3. Download `google-services.json` and place it at `app/google-services.json` (git-ignored).
4. In **Authentication → Sign-in method**:
   - Enable **Google** (add your SHA-1 debug/release fingerprint).
   - Enable **Email/Password**.
5. In **Firestore Database**:
   - Create a database in **Production mode** (free Spark tier).
   - Use strict per-user security rules so users can only access `/users/{uid}/...`:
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
