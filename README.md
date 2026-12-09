# Truverion Face Pro for Android

Run on-device face recognition and liveness checks, and use the Pro analysis mode to inspect face visibility, head pose, eye closure, and mouth state.

[Download the Truverion Face Pro Android SDK](https://drive.google.com/file/d/1eD4siO1ur-97mHI8DtLwuSbRaeJVQjot/view?usp=sharing) · [Developer documentation](https://docs.truverion.tech) · [Contact & Support](#contact--support)

## Requirements

- Android Studio with Android SDK Platform 33 and JDK 17.
- An ARM Android phone running Android 7.0 or later, with USB debugging enabled.
- The matching SDK and a license for `tech.truverion.face.pro`.

## Run in Android Studio

1. Download the SDK. Place the matching Pro `libfacesdk/` Gradle module in the repository root, next to `app/`.
2. Add a license issued for `tech.truverion.face.pro` at `app/src/main/assets/license` without a file extension.
3. Open the repository root in Android Studio. Set the **Gradle JVM** to JDK 17 and sync the project.
4. Select your connected phone, run the **app** configuration, and allow camera access when prompted.

## Try the demo

1. Register a face using **Open Camera** or **Choose a Photo**.
2. Try **Face Recognition** or **Liveness + Recognition**, then open **Match details**.
3. Use **Analyze with Camera** or **Analyze a Photo** to inspect face attributes.

## Sample application walkthrough

![Face registration, recognition, liveness-assisted matching, and face analysis](assets/Truverion-Face-Pro-Android-Branded-Walkthrough.webp)

## Troubleshooting

| Symptom | What to check |
| --- | --- |
| Gradle sync cannot find the SDK | Check that the \`libfacesdk/\` module for this edition is in the project root layout described above. |
| Gradle download times out | Confirm your network can reach the Gradle distribution server and its redirects, then retry sync. |
| SDK activation fails | Check the license file location and confirm the license was issued for `tech.truverion.face.pro`. |

Use the [Face Android demo](https://github.com/Truverion/Truverion-Face-Android-Demo) for face recognition and liveness without the Pro analysis workflow. Both editions can be installed side by side with their respective licenses.

## Contact & Support

Contact Truverion for SDK integration, demo access, licensing, or technical support. See the [GitBook support guide](https://docs.truverion.tech/resources-and-support/contact-and-support) for what to include in your request.

| Channel | Contact |
| --- | --- |
| ✉️ Email | [contact@truverion.tech](mailto:contact@truverion.tech) |
| ✈️ Telegram | [@truverion](https://t.me/truverion) |
| 💬 WhatsApp | [+1 (706) 254-1372](https://wa.me/17062541372) |

### Website & social links

| Channel | Link |
| --- | --- |
| 🌐 Website | [truverion.tech](https://truverion.tech) |
| 💼 LinkedIn | [Truverion](https://www.linkedin.com/company/truverion) |
| ⓕ Facebook | [Truverion](https://www.facebook.com/share/1FbpXN8z6x/) |
| 𝕏 X | [@Truverion](https://x.com/Truverion) |
