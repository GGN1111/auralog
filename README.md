# AuraLog

A simple Android mood journal. Pick how you feel, add a note if you want, and look back at your past entries.

| Log a mood | Mood history |
| --- | --- |
| <img src="docs/log-mood.png" width="270" alt="Choosing a mood and writing a note"> | <img src="docs/mood-history.png" width="270" alt="The logged mood with past entries below it"> |

## Features

- Log one of five moods, from Very Sad to Very Happy
- Add an optional note to each entry
- See your mood history, newest first, updated live
- Delete entries you no longer want

## Built with

- Kotlin and XML layouts
- Material Components, RecyclerView and CardView
- Firebase Firestore for storage

## Setup

You need Android Studio and a device or emulator running Android 10 (API 29) or newer.

1. Clone the repo and open it in Android Studio:

   ```
   git clone https://github.com/GGN1111/auralog.git
   ```

2. In the [Firebase console](https://console.firebase.google.com), create a project and add an Android app with the package name `com.example.moodjournalapplication`.
3. Download `google-services.json` and put it in the `app/` folder. It is not included in this repo, and the app will not build without it.
4. Create a Firestore database in the Firebase project. The app stores entries in a collection called `tbl_mood`, which is created when you log your first mood.
5. Run the app.

## Tests

The tests run the app on an Android emulator and use a local Firestore, so they never touch your real data. You need Node.js and Java 25 or newer for the local Firestore.

1. Start the local Firestore and leave it running:

   ```
   npx firebase-tools emulators:start --only firestore --project demo-auralog
   ```

2. Start an Android emulator, then in another terminal run:

   ```
   ./gradlew testDebugUnitTest connectedDebugAndroidTest
   ```

## Note on privacy

The app has no login, so everyone using the same Firebase project shares one mood history. Before using it for real entries, add authentication and Firestore security rules that limit access.
