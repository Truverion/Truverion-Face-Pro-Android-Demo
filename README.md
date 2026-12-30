<picture>
  <source media="(prefers-color-scheme: dark)" srcset="assets/truverion-logo-dark.svg">
  <img src="assets/truverion-logo.svg" alt="Truverion" width="240">
</picture>

# Android Face Recognition SDK with Liveness and Face Analysis (Pro)

Truverion’s Android Pro demo combines on-device face recognition and passive liveness detection with facial attribute analysis. Inspect head pose, face visibility, eye closure, and mouth state from a camera capture or saved photo.

Choose Pro to evaluate those attributes alongside matching. For offline registration, recognition, and liveness alone, start with [Android Core](https://github.com/Truverion/Truverion-Face-Android-Demo).

[Face Recognition SDK](https://truverion.tech/face-recognition-sdk/) · [Face Liveness Detection SDK](https://truverion.tech/face-liveness-detection-sdk/) · [Face Verification Lab](https://truverion.tech/face-verification-lab/) · [Android Face Recognition API](https://docs.truverion.tech/face-biometrics/face-recognition-sdk/mobile/android/api-reference) · [Android Liveness API](https://docs.truverion.tech/face-biometrics/face-liveness-detection-sdk/mobile/android/api-reference)

## Download the demo

Demo downloads are available by request.

1. **[Request access](mailto:contact@truverion.tech?subject=Demo%20access%20request%20%E2%80%94%20Truverion-Face-Pro-Android.zip).** Include the email address associated with the Google account you’ll use to download the demo.
2. **[Download Truverion-Face-Pro-Android.zip](https://drive.google.com/file/d/12KYhkFdAGxLn0VFb4DK0FcN-XL4YGWUu/view?usp=sharing).** Once access is granted, sign in with that account, extract the ZIP, and follow the [setup instructions](#setup).

[Platform guide](https://docs.truverion.tech/face-biometrics/face-recognition-sdk/mobile/android/sample-application) · [Requirements](#requirements) · [Setup](#setup) · [Walkthrough](#walkthrough) · [Support](#contact--support)

## Features

- On-device face recognition for Android
- Face registration using camera or photo library
- Real-time facial matching
- Passive face liveness detection
- Face anti-spoofing
- Facial attribute analysis
- Face visibility assessment
- Head pose estimation
- Eye closure and mouth state detection
- Facial similarity and liveness scoring
- Configurable matching and liveness thresholds
- Offline biometric processing
- Android Studio integration
- Application ID-based license activation
## Requirements

| Item | Required for this sample |
| --- | --- |
| Build tools | Android Studio, SDK Platform 33, and JDK 17 |
| Test device | ARM Android phone running Android 7.0 or later, with USB debugging enabled |
| Application ID | `tech.truverion.face.pro` |
| SDK and license | Use the SDK package for this sample and a license issued for the ID above. |

Core and Pro can be installed side by side. Each edition uses its own application ID and license.

## Setup

### Open the project

Use the extracted demo folder for the setup steps below.

### Install the SDK and run in Android Studio

1. Place the matching Pro `libfacesdk/` Gradle module in the extracted project folder, next to `app/`.
2. Add a license issued for `tech.truverion.face.pro` at `app/src/main/assets/license` without a file extension.
3. Open the extracted project folder in Android Studio. Set the **Gradle JVM** to JDK 17 and sync the project.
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
- See how [face verification works on iOS](https://github.com/Truverion/Truverion-Face-iOS).
- Explore [face comparison](https://github.com/Truverion/Truverion-Face-Recognition-Demo) and [face liveness detection](https://github.com/Truverion/Truverion-Face-Liveness-Detection-Demo) on Linux.

## Licensing and Evaluation

The Truverion Face Recognition SDK for Android (Pro) is available for evaluation and commercial deployment.

- 30-day free evaluation license
- Perpetual commercial licensing
- One-time payment
- Unlimited verification within licensed deployments
- No per-verification fees
- Application ID-based licensing

[View Pricing and Licensing](https://truverion.tech/pricing/) · [Request a Free Trial](https://truverion.tech/contact-us/)

## Contact & Support

Contact us for SDK access, licensing, or help integrating this demo.

<p>
  <img src="https://api.iconify.design/material-symbols/mail-rounded.svg?color=%23526473" width="16" height="16" alt="Email"> : <a href="mailto:contact@truverion.tech">contact@truverion.tech</a><br>
  <img src="https://api.iconify.design/logos/whatsapp-icon.svg" width="16" height="16" alt="WhatsApp"> : <a href="https://wa.me/17062541372">+1 (706) 254-1372</a><br>
  <img src="https://api.iconify.design/logos/telegram.svg" width="16" height="16" alt="Telegram"> : <a href="https://t.me/truverion">@truverion</a>
</p>

[Demo documentation](https://docs.truverion.tech/face-biometrics/face-recognition-sdk/mobile/android/sample-application) · [Support request guide](https://docs.truverion.tech/resources-and-support/contact-and-support)

<p>
  <a href="https://truverion.tech"><img src="https://raw.githubusercontent.com/Truverion/.github/75998e612f209fe737915818ab7ba93ee8af9c24/profile/assets/contact/truverion-mark.svg" width="24" height="24" alt="Truverion website"></a>
  &emsp;
  <a href="https://www.linkedin.com/company/truverion"><img src="https://api.iconify.design/devicon/linkedin.svg" width="24" height="24" alt="Truverion on LinkedIn"></a>
  &emsp;
  <a href="https://www.facebook.com/truverion"><img src="https://api.iconify.design/logos/facebook.svg" width="24" height="24" alt="Truverion on Facebook"></a>
  &emsp;
  <a href="https://x.com/Truverion"><img src="https://api.iconify.design/fa6-brands/square-x-twitter.svg" width="24" height="24" alt="Truverion on X"></a>
</p>
