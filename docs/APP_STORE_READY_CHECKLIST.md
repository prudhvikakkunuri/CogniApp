# CogniApp — App Store Ready Checklist (iOS & iPadOS)

**Branch:** `play-store-release`  
**Bundle Identifier:** `com.cogniapp.ios`  
**Display Name:** `CogniApp`  
**Version:** `1.0.0` (Build `1`)  
**Platforms:** iPhone & iPad (`TARGETED_DEVICE_FAMILY = 1,2`, iOS 16.0+)  
**Category:** Primary: **Games → Word** · Secondary: **Games → Trivia**

---

## 1. App Store Connect Listing Metadata

### Title (max 30 characters)
`CogniApp`
*(8 / 30 characters)*

### Subtitle (max 30 characters)
`Clue & Word Guessing Game`
*(25 / 30 characters)*

### Promotional Text (max 170 characters)
`Pick a familiar deck, read or listen to playful clues, and type or speak your guesses. Works offline with zero ads, zero accounts, and local-only progress.`
*(155 / 170 characters)*

### Description (max 4,000 characters)
```text
CogniApp is a fun, bold clue & guessing game for all ages — play solo or with family and friends!

Explore 10 familiar decks covering everyday topics: Fruits, Vegetables, Animals, Everyday Things, Food & Drinks, Colors & Shapes, Clothes & Wear, Nature & Weather, Daily Routines, and All Decks Mix.

KEY FEATURES
• Type or Speak Your Answers — Large text input plus an optional Speak button powered by Apple's built-in speech recognition service.
• Read Aloud Clues — Optional calm Text-to-Speech clue reading with an Auto-Read Clues toggle and gentle ambient sound option.
• Play at Your Own Pace — Optional 15-second timer (OFF by default) with pause and resume controls.
• Saved Progress & Game Reports — Tracks completed decks, previous & best scores, and keeps your latest and best report per deck with card-by-card review — stored strictly on your device.
• Editorial Neo-Brutalist Light & Dark Themes — Crisp off-white paper and cobalt accents in Light mode, high-contrast charcoal mode for low light.
• Privacy-Focused — Zero accounts, zero ads, zero analytics, and zero developer-operated servers.

Made for entertainment and casual word & clue guessing only.
```
*(1,167 / 4,000 characters)*

### Keywords (max 100 characters, comma-separated, no spaces after commas)
`word game,clue,guessing game,trivia,riddles,offline game,voice quiz,family game,party game,decks`
*(96 / 100 characters)*

### Support URL
`https://github.com/prudhvikakkunuri/CogniApp/issues`
*(Verify live before submission, or swap for a dedicated support page URL.)*

### Privacy Policy URL
`https://prudhvikakkunuri.github.io/CogniApp/privacy-policy`
*(Via GitHub Pages → `play-store-release` / `(root)` — verify HTTP 200 before submission.)*

---

## 2. Age Rating

- **Target Rating:** **4+**
- Questionnaire answers:
  - Cartoon or Fantasy Violence: **None**
  - Realistic Violence: **None**
  - Prolonged Graphic or Sadistic Realistic Violence: **None**
  - Profanity or Crude Humor: **None**
  - Mature/Suggestive Themes: **None**
  - Horror/Fear Themes: **None**
  - Alcohol, Tobacco, or Drug Use or References: **None**
  - Simulated Gambling: **None**
  - Sexual Content or Nudity: **None**
  - Unrestricted Web Access: **No**
  - Gambling and Contests: **No**
  - Made for Kids: **No** (general all-ages audience)

---

## 3. App Privacy (App Store Connect Nutrition Label)

- **Tracking (`NSPrivacyTracking`):** **No**
- **Data Collection:** **Data Not Collected**
  - No accounts, no ads, no analytics SDKs, no crash-reporting SDKs, and no outbound network requests from CogniApp.
  - Local progress and latest/best deck reports stay strictly on-device in `UserDefaults`.
  - Optional microphone & speech recognition access is requested **only** when the user taps **Speak** during a game.
- **Privacy Manifest (`ios/CogniApp/CogniApp/Resources/PrivacyInfo.xcprivacy`):**
  - Bundled in the `CogniApp` target Resources build phase.
  - `NSPrivacyTracking` = `false`
  - `NSPrivacyTrackingDomains` = `[]`
  - `NSPrivacyCollectedDataTypes` = `[]`
  - `NSPrivacyAccessedAPITypes` = `NSPrivacyAccessedAPICategoryUserDefaults` (`CA92.1` — access info from the same app)

---

## 4. Permissions & Export Compliance (`Info.plist`)

- **`NSMicrophoneUsageDescription`:**
  > `CogniApp uses the microphone only when you tap Speak so you can say your answers aloud during the clue guessing game.`
- **`NSSpeechRecognitionUsageDescription`:**
  > `CogniApp uses speech recognition only when you tap Speak to turn your spoken answers into text on your device. No audio is saved or sent to external servers.`
- **`ITSAppUsesNonExemptEncryption`:** `false`

---

## 5. Required Screenshot Sizes (App Store Connect)

| Device Class | Required Resolution (Portrait) | Notes |
| --- | --- | --- |
| **iPhone 6.9" Display** *(iPhone 16 Pro Max / equivalent)* | `1320 × 2868` px (or `1290 × 2796` / `1260 × 2736`) | Primary required iPhone size (App Store Connect scales down for smaller devices). |
| **iPhone 6.5" Display** *(fallback if 6.9" not provided)* | `1284 × 2778` px (or `1242 × 2688`) | Alternative accepted primary iPhone slot. |
| **iPad 13" Display** *(iPad Pro 13-inch / M4)* | `2064 × 2752` px (or `2048 × 2732`) | Required because `TARGETED_DEVICE_FAMILY` includes iPad (`1,2`). |

- Format: `.png` or `.jpeg`, RGB, no alpha/transparency.
- Recommended device & framing checks:
  - **iPhone SE (compact width)** — verify narrow-screen layout, no clipped controls or truncated text.
  - **iPhone 16 Pro / 6.9" Display** — primary App Store framing across both **Light & Dark modes**.
- Recommended count: **4–6 screenshots** showcasing:
  1. `BrutalistSplashView` (Light / Dark mode branding)
  2. Home & Deck Picker (Light & Dark modes)
  3. `GameScreen` (active clue card, optional timer, Speak / Read Aloud controls)
  4. `LATEST` / `BEST` Report Review (per-deck saved progress & card-by-card breakdown)
  5. 5-card `PrivacyPolicyView` (on-device privacy transparency)
- App Icon: `1024 × 1024` px PNG (no alpha) in `Assets.xcassets/AppIcon.appiconset`.

---

## 6. Pre-Submission Verification Checklist

- [x] Prohibited/medical terms scan across `ios/` returns **0 hits**; listing metadata has **0** `#1`, `free`, or medical/clinical/memory-practice wording (`best` appears only as a factual score label: *"previous & best scores"*, *"latest and best report per deck"*).
- [x] `Info.plist` permission strings verified clear, accurate, non-medical, and `ITSAppUsesNonExemptEncryption = false`.
- [x] `PrivacyInfo.xcprivacy` created, validated (`plutil -lint`), and registered in `CogniApp.xcodeproj/project.pbxproj`.
- [x] Zero hardcoded API keys, ads, analytics SDKs, or unintended network calls in `ios/`.
- [ ] Xcode Release archive built and signed with Apple Distribution certificate & App Store provisioning profile.
- [ ] TestFlight smoke test on physical iPhone/iPad (narrow layout, Speak permission prompt on demand, Read Aloud/Ambient Audio, and Reports persistence).
- [ ] Verify Support URL and Privacy Policy URL resolve publicly (HTTP 200).
- [ ] App Review Notes added: *"No login or demo account required. CogniApp runs offline. Microphone and Speech Recognition permissions are requested only when tapping Speak during a round."*
