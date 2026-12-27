# AuraLog

A simple Android mood journal. Pick how you feel, add a note if you want, and look back at your past entries.

| Sign in | Log a mood | Mood history |
| --- | --- | --- |
| <img src="docs/sign-in.png" width="240" alt="Sign-in screen with email and password"> | <img src="docs/log-mood.png" width="240" alt="Choosing a mood and writing a note"> | <img src="docs/mood-history.png" width="240" alt="The logged mood with past entries below it"> |

## Features

- Sign in with an email and password, so your moods stay in your own account
- Log one of five moods, from Very Sad to Very Happy
- Add an optional note to each entry
- See your mood history, newest first, updated live
- Delete entries you no longer want

## Built with

- Kotlin and XML layouts
- Material Components, RecyclerView and CardView
- Firebase Authentication for sign-in
- Firebase Firestore for storage

## Setup

You need Android Studio and a device or emulator running Android 10 (API 29) or newer.

1. Clone the repo and open it in Android Studio:

   ```
   git clone https://github.com/GGN1111/auralog.git
   ```

2. In the [Firebase console](https://console.firebase.google.com), create a project and add an Android app with the package name `com.example.moodjournalapplication`.
3. Download `google-services.json` and put it in the `app/` folder. It is not included in this repo, and the app will not build without it.
4. In the Firebase console, go to **Authentication → Sign-in method** and turn on **Email/Password**.
5. Create a Firestore database. Under **Firestore Database → Rules**, replace the rules with the contents of [`firestore.rules`](firestore.rules) and publish them. Without this step, your data may be open to anyone, or the app may not be able to save.
6. Run the app.

## Tests

The tests run the app on an Android emulator and use a local copy of Firebase, so they never touch your real data. You need Node.js and Java 25 or newer for the local Firebase.

1. Start the local Firebase and leave it running:

   ```
   npx firebase-tools emulators:start --only auth,firestore --project demo-auralog
   ```

2. Start an Android emulator, then in another terminal run:

   ```
   ./gradlew testDebugUnitTest connectedDebugAndroidTest
   ```

## Privacy

Each person's moods are stored at `users/{userId}/moods`. The rules in `firestore.rules` only let people read, add or delete moods in their own account. Whoever owns the Firebase project can still see all entries in the console.
