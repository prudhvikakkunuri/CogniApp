# Google Play Release Checklist — CogniApp

This document separates **code/repository tasks** (completed on the `play-store-release` branch) from **manual Google Play Console tasks** required before publishing CogniApp.

---

## 1. Current Google Play Requirements (Verified)

- **Target API Level:** As of **August 31, 2026**, all **new apps and app updates** submitted to Google Play for standard mobile phones/tablets must target **Android 16 (API level 36)** or higher.
- **App Bundle Format:** New apps must be uploaded as a signed **Android App Bundle (`.aab`)**, not an APK.
- **Play App Signing:** Required for new apps on Google Play. You sign locally with an **upload key**, and Google Play manages the final app signing key.
- **Personal Developer Account Closed Testing:** If publishing from a personal Google Play Developer account created after November 13, 2023, you must run a **closed test with at least 12 opted-in testers continuously for 14 days** before requesting production access.
- **Privacy Policy URL:** A publicly accessible HTTPS URL hosting the privacy policy is required in Play Console **and** should remain accessible in-app (added to `HomeScreen` via **Privacy Policy & App Info**).

---

## 2. Store Listing Copy (Drafts)

- **Application Name:** `CogniApp` (max 30 chars)
- **Short Description (max 80 chars):**
  `Fun clue & guessing game for all ages with voice input, scores, & read-aloud.`
- **Full Description Draft (max 4,000 chars):**
  > **CogniApp** is a fun, relaxed clue & guessing game for **all ages (no age limit)** — play solo or with family and friends!
  >
  > Explore **10 familiar decks (86 cards total)** covering everyday topics including Fruits, Vegetables, Animals, Everyday Things, Food & Drinks, Colors & Shapes, Clothes & Wearables, Nature & Weather, Daily Routines, and a Mixed All Decks mode.
  >
  > **Key Features**
  > - **Type or Speak Your Answers:** Large, high-contrast text input plus an optional Speak button using your device's built-in speech recognition service.
  > - **Read Aloud Support:** Optional calm Text-to-Speech clue reading with an Auto-Read Clues toggle.
  > - **Play at Your Own Pace:** Optional 15-second timer (OFF by default) with pause and resume controls.
  > - **Saved Progress & Game Reports:** Track completed decks, previous and best scores, and recent game reports — all stored locally on your device.
  > - **Light & Dark Themes:** High-contrast palettes built for comfortable reading on phones and tablets.
  > - **Privacy-Focused:** No accounts, no ads, no analytics, and no internet permission required by the app itself.
  >
  > *Made for entertainment and casual word & clue practice only.*

---

## 3. Required Graphic Assets (Manual)

The repository contains adaptive launcher icon vectors (`app/src/main/res/mipmap-anydpi-v26/ic_launcher.xml`, `ic_launcher_foreground.xml`, `ic_launcher_background.xml`), but Play Console requires separate raster assets:

| Asset | Specification | Status |
|---|---|---|
| **App Icon (Play Store)** | 512 × 512 px, 32-bit PNG (with alpha), max 1 MB | **Missing — must be exported/created** |
| **Feature Graphic** | 1024 × 500 px, PNG or JPEG (no transparency), max 15 MB | **Missing — must be created** |
| **Phone Screenshots** | 2–8 screenshots (16:9 or 9:16, min 320 px, max 3840 px) | **Missing — capture from device/emulator** |
| **7-inch & 10-inch Tablet Screenshots** | Recommended (optional) — 1–8 screenshots per size | **Missing — optional but recommended** |

*Suggested screenshot subjects:* Home screen (Light mode), Home screen (Dark mode), Active Practice Card with clue, Voice Input / Answer Feedback, Revealed Answer Card, and Session Complete Recap.

---

## 4. Release Signing & App Bundle Generation

### A. Create a Production Upload Keystore (Run Locally — Never Commit)

```bash
keytool -genkeypair -v \
  -keystore cogniapp-upload.jks \
  -alias cogniapp-upload \
  -keyalg RSA \
  -keysize 2048 \
  -validity 10000
```

Store the keystore and passwords safely in a password manager. Never commit `*.jks`, `*.keystore`, or `keystore.properties` to Git (all are ignored by `.gitignore`).

### B. Configure Signing Credentials

Either copy `keystore.properties.example` to `keystore.properties` in the repo root and fill in your values, **or** set environment variables:

```bash
export COGNIAPP_KEYSTORE_PATH="/absolute/path/to/cogniapp-upload.jks"
export COGNIAPP_KEYSTORE_PASSWORD="your-store-password"
export COGNIAPP_KEY_ALIAS="cogniapp-upload"
export COGNIAPP_KEY_PASSWORD="your-key-password"
```

### C. Build & Verify the Signed Release AAB

```bash
./gradlew clean testDebugUnitTest bundleRelease
```

Expected output:
`app/build/outputs/bundle/release/app-release.aab`

Verify bundle signature:
```bash
jarsigner -verify -verbose -certs app/build/outputs/bundle/release/app-release.aab
```

---

## 5. Manual Google Play Console Checklist

### Repository / Code Tasks (Completed on `play-store-release` branch)
- [x] `compileSdk` and `targetSdk` upgraded to **API 36**
- [x] AGP upgraded to **8.10.0**, Gradle wrapper to **8.11.1**, Kotlin to **2.1.10**, Compose Compiler plugin applied
- [x] Release signing configured via env vars / untracked `keystore.properties`
- [x] `.gitignore` updated to exclude keystores and secret property files
- [x] `app/proguard-rules.pro` configured and verified; minification/shrinking (`isMinifyEnabled`, `isShrinkResources`) kept **disabled** until the baseline release build succeeds and is verified on device
- [x] Adaptive launcher icons include a `<monochrome>` layer (`ic_launcher_monochrome.xml`) for Android 13+ themed icons
- [x] `AndroidManifest.xml` hardened (`usesCleartextTraffic="false"`, `@string/app_name`, `microphone` marked `required="false"`)
- [x] Backup rules created (`backup_rules.xml`, `data_extraction_rules.xml`)
- [x] `privacy-policy.md` created with accurate OS SpeechRecognizer disclosure
- [x] In-app **Privacy Policy & App Info** dialog added to `HomeScreen`
- [x] Edge-to-edge enabled for Android 15/16 compatibility; lifecycle pause stops TTS, listening state, and timer

### Manual Tasks Required in Google Play Console
- [ ] **Check Application ID availability:** Verify `com.cogniapp` is available in your Play Console account before the first upload. (If already taken by another publisher, change `applicationId` in `app/build.gradle.kts` before publishing.)
- [ ] **Create Upload Keystore & build signed AAB:** Run the steps in Section 4 on a machine with JDK 17+ and Android SDK 36 installed.
- [ ] **Host Privacy Policy URL:** Publish `privacy-policy.md` at a public HTTPS URL (e.g., GitHub Pages or your website) and paste the URL into **Play Console → App content → Privacy policy**.
- [ ] **Complete Data Safety Form:**
  - Declare whether your app collects or shares user data: **No data collected or shared by the developer.**
  - Note clearly in privacy policy that optional voice input uses the device's system `RecognitionService`, which is controlled by the user's device/OS provider.
- [ ] **Complete Content Rating Questionnaire (IARC):** Complete honestly (no violence, no gambling, no user-to-user interaction, no ads, no in-app purchases).
- [ ] **Target Audience & Content Declaration:** Positioned for **all ages** (verify Families Policy requirements if selecting under-13 age bands; otherwise select 13+ / general audience).
- [ ] **Health Apps Declaration (Play Console):** Select **No / Not a health app** (casual clue & guessing game only).
- [ ] **App Access Declaration:** Select **"All functionality is available without special access"** (no login or paywall).
- [ ] **Ads Declaration:** Select **"No, my app does not contain ads"**.
- [ ] **Upload Graphic Assets & Screenshots:** Upload the 512×512 icon, 1024×500 feature graphic, and phone/tablet screenshots.
- [ ] **Closed Testing (if required for personal accounts):** Invite at least 12 testers and run continuously for 14 days before applying for production access.
- [ ] **Release Notes (v1.0):**
  > Initial release of CogniApp — a fun clue & guessing game for all ages featuring 10 decks, optional voice input and read-aloud clues, optional 15-second timer, Light & Dark modes, and locally saved progress, best scores, and game reports.
- [ ] **Test the Signed Release Build on a Real Device:** Verify R8-minified release build for Compose UI, typing, `SpeechRecognizer` (grant & deny microphone permission), `TextToSpeech`, Auto-Read Clues, timer pause/resume, dark mode, haptics/chime, and back navigation.
- [ ] **Submit to Production Review:** Roll out gradually (e.g., 20% → 100%) or full rollout once approved.
