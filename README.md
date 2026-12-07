# Truverion Face SDK (Pro) for Android

Android demo for registering a face, identifying it against local profiles, and checking liveness during recognition. Registration works with the live camera or a photo. Face crops and templates are stored in the app's local SQLite database. The demo has no recognition server dependency.

[⬇️ Download Truverion Face SDK (Pro) for Android](https://drive.google.com/file/d/1eD4siO1ur-97mHI8DtLwuSbRaeJVQjot/view?usp=sharing) · [📚 Developer documentation](https://docs.truverion.tech)

## Face analysis walkthrough

![Android Face Pro walkthrough showing the home screen, face capture, and results with capture metrics and head pose](assets/Truverion-face-analysis-android-walkthrough.webp)

## Run in Android Studio

1. Open this folder in Android Studio. Install Android SDK Platform 33 when prompted. In **Settings → Build, Execution, Deployment → Build Tools → Gradle**, choose a **JDK 17** Gradle JVM for the included Gradle 7.5 wrapper.
2. Place your Android SDK license at `app/src/main/assets/license` with no filename extension. The license must be issued for the Android application ID `tech.truverion.face.pro` and be compatible with the included Pro engine. Linux licenses and desktop engine files cannot be used in this app. A missing or invalid license is shown on the home screen and camera workflows remain disabled until activation succeeds.
3. Sync Gradle, connect an ARM Android phone running Android 7.0 or newer, and run the `app` configuration. Enable USB debugging on the phone for Android Studio deployment. The bundled engine has ARM64 and ARMv7 libraries.
4. Grant camera access and capture one face from **Open registration camera**, or use **Choose a photo**. The app assigns a name such as **Face 1** automatically. Use **Face recognition** to compare against saved profiles and **Match details** to view the decision and score. Use **Face Recognition + Liveness Detection** to see the live v1 liveness score and require it to pass the configured threshold before matching.

The engine and camera AARs are supplied by the original Android Pro project. The launcher, application ID, screens, and documentation are branded for Truverion. Open **Face analysis** to inspect a camera capture or a selected photo for face quality, luminance, occlusion, eye closure, mouth openness, head pose and visual estimates. This flow does not enroll the analyzed face.

## Core and Pro installations

Core and Pro have different application IDs and can be installed side by side. Each edition requires a license issued for its own application ID.

## If Gradle 7.5 times out

Android Studio downloads Gradle 7.5 automatically on first sync using the included Gradle Wrapper. First sync requires access to the Gradle distribution endpoint and its download redirects, Google Maven, Maven Central, and the Gradle Plugin Portal. If it times out, check the network or configure your proxy in Android Studio, then retry sync. Keep the HTTPS distribution URL in the shared project so it works across machines.

[Truverion documentation](https://docs.truverion.tech)
