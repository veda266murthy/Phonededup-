# PhoneDedup

An Android app that helps users avoid unwanted calls using a community-reported spam number database.

## Features

- Check a phone number against community reports.
- Submit a spam report with a category.
- Screen incoming calls through Android's call screening role.
- Reject numbers with at least three community reports.
- Use Firebase Authentication and Cloud Firestore as the community backend.

## Requirements

- Android Studio Ladybug or newer.
- Android SDK 35.
- A Firebase project.

## Firebase setup

1. Create a Firebase project and register Android application ID `com.veda266.phonededup`.
2. Download `google-services.json` and place it at `app/google-services.json`. This file is intentionally ignored by Git.
3. Enable **Anonymous Authentication** in Firebase Authentication.
4. Create the `spam_numbers` Firestore collection automatically; it is created on the first report.
5. Add an initial Firestore ruleset that allows signed-in anonymous users to read and report numbers.

Development rules example:

```text
rules_version = '2';
service cloud.firestore {
  match /databases/{database}/documents {
    match /spam_numbers/{number} {
      allow read: if request.auth != null;
      allow create, update: if request.auth != null
        && request.resource.data.reportCount is int
        && request.resource.data.reportCount >= 1;
    }
  }
}
```

## Build

Open the repository in Android Studio, add `app/google-services.json`, sync Gradle, and run the `app` configuration on an Android device or emulator.

The call-screening feature is only active after the user selects PhoneDedup in Android's **Call Screening** role settings.

## Privacy

Incoming number and report data are sent to Firebase for community lookups. Do not publish real user data in development, and review Firestore rules and data retention before a public release.
