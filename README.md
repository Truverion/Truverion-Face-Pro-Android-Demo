# Truverion Face Pro for Android

Android demo for registering a face, identifying it against local profiles, and checking liveness during recognition. Registration works with the live camera or a photo. Face crops and templates are stored in the app's local SQLite database. The demo has no recognition server dependency.

[Download the Truverion Face Pro Android SDK](https://drive.google.com/file/d/1eD4siO1ur-97mHI8DtLwuSbRaeJVQjot/view?usp=sharing) · [Developer documentation](https://docs.truverion.tech)

[Setup](#run-in-android-studio) · [Walkthrough](#sample-application-walkthrough) · [Try the demo](#try-the-demo)

## Sample application walkthrough

![Four Android screens showing face registration, face recognition, liveness with recognition, and face analysis](assets/Truverion-Face-Pro-Android-Branded-Walkthrough.webp)

## Requirements

- Android Studio with Android SDK Platform 33 and JDK 17.
- An ARM Android device running Android 7.0 or later.
- The matching Pro SDK module and license.

## Run in Android Studio

1. Download the Pro SDK and supply the matching `libfacesdk/` Gradle module at the project root. The camera AAR is included.
2. Open the project in Android Studio. Install Android SDK Platform 33 and select JDK 17 as the Gradle JVM.
3. Place your licensed SDK key at `app/src/main/assets/license` with no extension. Use a license issued for `tech.truverion.face.pro`.
4. Sync Gradle, connect an ARM Android device with USB debugging enabled, and run the `app` configuration.

## Try the demo

1. Register a face using **Open Camera** or **Choose a Photo**.
2. Use **Face Recognition** to match against saved profiles or **Liveness + Recognition** to require a liveness check.
3. Open **Match details** to inspect the result.
4. Use **Face analysis** to inspect face visibility, pose, eye and mouth state, and other estimated attributes for a camera capture or photo.

## Core and Pro installations

Core and Pro have different application IDs and can be installed side by side. Each edition requires a license issued for its own application ID.

## If Gradle 7.5 times out

Android Studio downloads Gradle 7.5 automatically on first sync using the included Gradle Wrapper. First sync requires access to the Gradle distribution endpoint and its download redirects, Google Maven, Maven Central, and the Gradle Plugin Portal. If it times out, check the network or configure your proxy in Android Studio, then retry sync. Keep the HTTPS distribution URL in the shared project so it works across machines.
