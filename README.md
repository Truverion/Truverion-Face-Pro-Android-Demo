<picture>
  <source media="(prefers-color-scheme: dark)" srcset="assets/truverion-logo-dark.svg">
  <img src="assets/truverion-logo.svg" alt="Truverion" width="240">
</picture>

# Face Recognition, Liveness, and Analysis for Android

Register and match faces on an Android device. The Pro demo also lets you inspect face attributes from a live capture or a photo.

<p>
  <a href="https://drive.google.com/file/d/1eD4siO1ur-97mHI8DtLwuSbRaeJVQjot/view?usp=sharing"><img src="https://img.shields.io/static/v1?label=&amp;message=Download%20SDK&amp;color=22564B&amp;logo=android&amp;style=for-the-badge&amp;logoColor=white&amp;labelColor=22564B" alt="Download the Truverion SDK"></a>
  &nbsp;&nbsp;
  <a href="https://docs.truverion.tech/face-biometrics/face-recognition-sdk/mobile/android/sample-application"><img src="https://img.shields.io/static/v1?label=&amp;message=GitBook%20sample%20guide&amp;color=22564B&amp;logo=gitbook&amp;style=for-the-badge&amp;logoColor=white&amp;labelColor=22564B" alt="GitBook sample guide"></a>
</p>

[Features](#features) · [Requirements](#requirements) · [Setup](#setup) · [Sample application](#sample-application) · [Troubleshooting](#troubleshooting) · [Support](#contact--support)

## Features

- Match enrolled faces and check liveness.
- Inspect face visibility, head pose, and eye and mouth state.
- Analyze a camera capture or a photo.

## Requirements

| Item | Required for this sample |
| --- | --- |
| Build tools | Android Studio, SDK Platform 33, and JDK 17 |
| Test device | ARM Android phone running Android 7.0 or later, with USB debugging enabled |
| Application ID | `tech.truverion.face.pro` |
| SDK and license | Use the SDK package for this sample and a license issued for the ID above. |

Core and Pro can be installed side by side. Each edition uses its own application ID and license.

## Setup

### Get the source

```bash
git clone https://github.com/Truverion/Truverion-Face-Pro-Android-Demo.git
cd Truverion-Face-Pro-Android-Demo
```

### Install the SDK and run in Android Studio

1. Download the SDK. Place the matching Pro `libfacesdk/` Gradle module in the repository root, next to `app/`.
2. Add a license issued for `tech.truverion.face.pro` at `app/src/main/assets/license` without a file extension.
3. Open the repository root in Android Studio. Set the **Gradle JVM** to JDK 17 and sync the project.
4. Select your connected phone, run the **app** configuration, and allow camera access when prompted.

## Sample application

Launch the app and check the license status before starting the workflow.

| Workflow | Start here | What to look for |
| --- | --- | --- |
| Register a face | **Open Camera** or **Choose a Photo** | Save a reference for later matching. |
| Match a face | **Face Recognition** | Compare the live capture with registered profiles. |
| Check liveness and match | **Liveness + Recognition** | Apply the liveness threshold and review the match. |
| Analyze a face | **Analyze with Camera** or **Analyze a Photo** | Inspect face visibility, head pose, eye closure, and mouth state. |

### Walkthrough

![Face registration, recognition, liveness-assisted matching, and face analysis](assets/Truverion-Face-Pro-Android-Branded-Walkthrough.webp)

## Troubleshooting

| Symptom | What to check |
| --- | --- |
| Gradle sync cannot find the SDK | Check that the `libfacesdk/` module for this edition is in the project root layout described above. |
| Gradle download times out | Confirm your network can reach the Gradle distribution server and its redirects, then retry sync. |
| SDK activation fails | Check the license file location and confirm the license was issued for `tech.truverion.face.pro`. |

## Next steps

- [Read the GitBook sample guide](https://docs.truverion.tech/face-biometrics/face-recognition-sdk/mobile/android/sample-application) for the platform walkthrough.
- [Check platform compatibility](https://docs.truverion.tech/get-started/platform-compatibility) before integrating the SDK.
- Explore the companion demo in [Face for Android](https://github.com/Truverion/Truverion-Face-Android-Demo).

## Contact & Support

### Get SDK access

Need a demo package, native SDK files, or a license? Include the sample name and the application ID listed in [Requirements](#requirements).

**[Request SDK access](mailto:contact@truverion.tech?subject=SDK%20access%20%E2%80%94%20Face%20Recognition%2C%20Liveness%2C%20and%20Analysis%20for%20Android)** &ensp;·&ensp; [License options](https://docs.truverion.tech/resources-and-support/license-options)

### Get technical help

For build, activation, or integration issues, share the first step that fails, your OS and device model, and the exact error message. Remove license keys and personal data from any logs.

**[Email technical support](mailto:contact@truverion.tech?subject=Technical%20support%20%E2%80%94%20Face%20Recognition%2C%20Liveness%2C%20and%20Analysis%20for%20Android)** &ensp;·&ensp; [Support request guide](https://docs.truverion.tech/resources-and-support/contact-and-support)

**Direct channels** &ensp;[contact@truverion.tech](mailto:contact@truverion.tech) &ensp;·&ensp; [WhatsApp +1 (706) 254-1372](https://wa.me/17062541372) &ensp;·&ensp; [Telegram @truverion](https://t.me/truverion)

<p>
  <a href="https://truverion.tech"><img src="assets/contact/website-circle.svg" width="28" height="28" alt="Truverion website"></a>
  &ensp;
  <a href="https://www.linkedin.com/company/truverion"><img src="assets/contact/linkedin-circle.svg" width="28" height="28" alt="Truverion on LinkedIn"></a>
  &ensp;
  <a href="https://www.facebook.com/share/1FbpXN8z6x/"><img src="assets/contact/facebook-circle.svg" width="28" height="28" alt="Truverion on Facebook"></a>
  &ensp;
  <a href="https://x.com/Truverion"><img src="assets/contact/x-circle.svg" width="28" height="28" alt="Truverion on X"></a>
</p>
