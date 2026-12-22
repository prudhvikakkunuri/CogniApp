# CogniApp

**CogniApp** is a fun, casual clue & guessing game built natively for both **Android** (Kotlin + Jetpack Compose) and **iOS & iPadOS** (Swift + SwiftUI). It features playful word & trivia decks, optional typed and Speech-to-Text (STT) voice answer input, Read Aloud clue support, local progress & best-score tracking, and crisp Editorial Neo-Brutalist Light/Dark themes across 10 familiar decks.

> **Disclaimer:** CogniApp is made for entertainment and casual word & clue practice only.

---

## Download the latest builds

The latest successful development builds are published on GitHub Releases:

| Platform | Download | Purpose |
|---|---|---|
| Android | [**Download CogniApp APK**](https://github.com/prudhvikakkunuri/CogniApp/releases/download/dev-latest/cogniapp-android.apk) | Install on a compatible Android device |
| iOS Simulator | [**Download iOS Simulator ZIP**](https://github.com/prudhvikakkunuri/CogniApp/releases/download/dev-latest/CogniApp-Simulator.zip) | Upload to Appetize.io or use with an iOS Simulator |

[View release details and notes](https://github.com/prudhvikakkunuri/CogniApp/releases/tag/dev-latest).

**Important:** The iOS ZIP contains a Simulator .app bundle. It is for simulator/browser testing and is **not** an installable iPhone/iPad IPA. The separately generated CogniApp.ipa is available as a GitHub Actions artifact in the [latest workflow run](https://github.com/prudhvikakkunuri/CogniApp/actions/workflows/build-ios-ipa.yml).

These are development/testing builds. The Android APK is debug-signed; builds from different workflow runs may not install as updates over one another. Back up app data before uninstalling an older build if Android reports a signature mismatch.

---

## Key Features & UX Design

- **10 Familiar Offline Decks (86 Cards Total):**
  - **Fruits** (`Guess the Fruit` — 12 cards)
  - **Vegetables** (`Guess the Vegetable` — 10 cards)
  - **Animals** (`Guess the Animal` — 10 cards)
  - **Everyday Things** (`Daily Life Objects` — 10 cards)
  - **Food & Drinks** (`Food & Drinks` — 10 cards)
  - **Colors & Shapes** (`Colors & Shapes` — 8 cards)
  - **Clothes & Wearables** (`Clothes & Wearables` — 8 cards)
  - **Nature & Weather** (`Nature & Weather` — 8 cards)
  - **Daily Routines & Time** (`Daily Routines` — 8 cards)
  - **Mixed All Decks** (`All Decks Mix` — 86 cards aggregating all categories with randomized shuffling)
- **Accessible Typing & Speech-to-Text (Voice) Input:**
  - High-contrast text input field with single-tap clearing.
  - Dedicated large Microphone button ("Speak" / "Listening...") powered by native platform speech recognition (`SpeechRecognizer` on Android, `SFSpeechRecognizer` on iOS).
  - Forgiving, normalized answer matching: case-insensitive, trimmed, ignores leading articles ("a"/"an"/"the"), and tolerates minor singular/plural variations and conversational spoken phrases.
- **Calm, High-Contrast Editorial Themes:**
  - **Light Mode:** Warm bone paper canvas (`#EFEEE3`), crisp dark ink (`#070706`), balanced slate secondary text (`#4C5C5E`), and friendly sky blue/amber accents.
  - **Dark Mode:** Deep charcoal-slate canvas (`#171A1E`), elevated slate cards (`#222830`), and soft off-white ink (`#F3F4F6`).
  - Accessible Light/Dark toggle in the Home header with synchronized system window/status bars.
- **Audio, Read Aloud & Cues:**
  - **Android:** Calm Text-to-Speech (**Read Aloud** / **Auto-Read Clues** toggle) via `CogniTtsController`, plus a gentle synthesized confirmation chime and haptic feedback (**Haptics & Feedback Sounds** toggle) via `CogniAudioController`.
  - **iOS:** Bundled seamless 16-bit PCM ambient electric piano / harmonic pad chord loop (`ambient_calm_loop.wav`) at gentle volume (`~0.30f`), auto-pausing during voice listening, plus independent toggles for Background Music and Haptic / Feedback Sound cues.
- **Non-Punitive Feedback & Calm Results Summary:**
  - Soft light-red styling on wrong/unmatched answers (`#FDECEC` light / `#3A2224` dark) avoiding anxiety or harsh alarms.
  - Outcome stats ("Matched Directly", "Answer Viewed", "Skipped").
  - Warm appreciation message acknowledging effort and focus.
  - Card-by-card recap with `"Your answer"` and outcome badges.
- **Viewport-Fit Responsive Layout:**
  - Pinned bottom action bars (`Scaffold.bottomBar` / `VStack`) ensuring primary buttons ("Play", "Show Answer", "Next Card") are always accessible without scrolling.
  - Constrained max-width layout (`680dp` / `680pt`) adapting gracefully from compact phones to large tablets.
  - 400ms rapid-click / tremor debounce protection on card navigation.

---

## Project Structure

```
CogniApp/
├── app/                                        # Native Android Application (Kotlin + Jetpack Compose)
│   ├── src/main/java/com/cogniapp/
│   │   ├── audio/
│   │   │   ├── CogniAudioController.kt         # Confirmation chime (AudioTrack) & haptics controller
│   │   │   └── CogniTtsController.kt           # Calm Text-to-Speech (Read Aloud) controller
│   │   ├── data/PracticeDeckRepository.kt      # 10 offline decks (86 cards total)
│   │   ├── model/PracticeCard.kt & PracticeDeck.kt
│   │   ├── ui/screens/HomeScreen.kt & GameScreen.kt
│   │   ├── ui/theme/Color.kt, Type.kt, Theme.kt
│   │   └── viewmodel/PracticeViewModel.kt & PracticeUiState.kt
│   └── src/test/java/com/cogniapp/             # Unit tests (50 passing tests)
├── ios/                                        # Native iOS & iPadOS Application (Swift + SwiftUI)
│   ├── build_ipa.sh                            # Script to archive & package CogniApp.ipa
│   └── CogniApp/
│       ├── project.yml                         # XcodeGen declarative project configuration
│       ├── ExportOptions.plist                 # Ad-hoc / development IPA export options
│       ├── CogniApp.xcodeproj/                 # Native Xcode project (iOS 16.0+)
│       ├── CogniAppTests/CogniAppTests.swift   # Swift unit tests (10 decks, matching, debounce)
│       └── CogniApp/
│           ├── App/CogniAppApp.swift
│           ├── Audio/CogniAudioController.swift & SpeechRecognizerManager.swift
│           ├── Data/PracticeDeckRepository.swift
│           ├── Models/PracticeCard.swift & PracticeDeck.swift
│           ├── Theme/CogniColors.swift & CogniTypography.swift
│           └── Views/HomeScreen.swift, GameScreen.swift, ResultsView.swift, SplashView.swift
├── .github/workflows/
│   └── build-ios-ipa.yml                       # CI/CD workflow testing & packaging CogniApp.ipa
├── architecture.md                             # Technical architecture specification
├── design.md                                   # Visual styling & theme tokens
├── memory.md                                   # Milestones & build/sideloading instructions
└── prd.md                                      # Product requirements document
```

---

## Build, Test & Run

### Android
```bash
# Run unit tests
./gradlew testDebugUnitTest

# Build debug APK
./gradlew assembleDebug
# Output: app/build/outputs/apk/debug/app-debug.apk

# Build Google Play release App Bundle (requires upload keystore or env vars)
./gradlew bundleRelease
# Output: app/build/outputs/bundle/release/app-release.aab
```

See [`docs/GOOGLE_PLAY_RELEASE_CHECKLIST.md`](docs/GOOGLE_PLAY_RELEASE_CHECKLIST.md) for signing setup (`keystore.properties.example`) and Play Console submission steps, and [`privacy-policy.md`](privacy-policy.md) for the privacy policy.

### iOS & iPadOS
- **Automated CI/CD:** Trigger the GitHub Actions workflow [`.github/workflows/build-ios-ipa.yml`](.github/workflows/build-ios-ipa.yml) to run tests on macOS and download the packaged `CogniApp.ipa` artifact for sideloading via AltStore, SideStore, or Sideloadly.
- **Local macOS Build:**
  ```bash
  cd ios
  chmod +x build_ipa.sh
  ./build_ipa.sh --test
  # Output: ios/output/CogniApp.ipa
  ```
- **Xcode:** Open `ios/CogniApp/CogniApp.xcodeproj` in Xcode, select your connected device or simulator, and press **Cmd + R**.

