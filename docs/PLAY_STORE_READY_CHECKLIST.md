# CogniApp — Google Play Store Ready Checklist

**Branch:** `play-store-release`  
**Application ID:** `com.cogniapp` (`versionCode = 1`, `versionName = "1.0"`, `minSdk = 26`, `targetSdk = 36`)

---

## 1. Store Listing Copy (Drafts)

- **App Title (max 30 chars):** `CogniApp`
- **Short Description (≤ 80 chars):**
  `Fun clue & guessing game for all ages with voice input, scores, & read-aloud.` *(77 chars)*
- **Full Description Draft (max 4,000 chars):**
  > **CogniApp** is a fun, bold clue & guessing game for **all ages (no age limit)** — play solo or with family and friends!
  >
  > Explore **10 familiar decks** covering everyday topics: Fruits, Vegetables, Animals, Everyday Things, Food & Drinks, Colors & Shapes, Clothes & Wear, Nature & Weather, Daily Routines, and All Decks Mix.
  >
  > **Key Features**
  > - **Type or Speak Your Answers:** Large text input plus an optional **Speak** button powered by your device's built-in speech recognition service.
  > - **Read Aloud Clues:** Optional calm Text-to-Speech clue reading with an **Auto-Read Clues** toggle.
  > - **Play at Your Own Pace:** Optional 15-second timer (OFF by default) with pause and resume controls.
  > - **Saved Progress & Game Reports:** Tracks completed decks, previous & best scores, and keeps your **latest** and **best** report per deck with card-by-card review — stored strictly on your device.
  > - **Editorial Neo-Brutalist Light & Dark Themes:** Clean off-white paper & crisp cobalt accents in Light mode, high-contrast charcoal mode for low light.
  > - **Privacy-Focused:** Zero accounts, zero ads, zero analytics, and zero `INTERNET` permission required by CogniApp itself.
  >
  > *Made for entertainment and casual word & clue practice only.*

---

## 2. Exact Play Console Declarations

| Declaration | Answer | Notes |
|---|---|---|
| **Data Safety** | **No data collected or shared by the developer** | Local progress & latest/best reports stay on-device in `cogniapp_preferences.xml`. Disclose in privacy policy that optional voice input delegates to the device's system `RecognitionService`, which may process audio per its own policy. |
| **Content Rating (IARC)** | Complete questionnaire honestly | No violence, gambling, user-to-user interaction, ads, or in-app purchases. |
| **Ads** | **No** | App contains no ads. |
| **Target Audience** | **All ages** *(verify Families Policy requirements before selecting under-13 age bands; otherwise select 13+ / general audience)* | Positioned as a fun clue & guessing game with no age limit. |
| **App Access** | **All functionality available without special access** | No login or paywall. |
| **Health Apps Declaration** | **Not a health app** | Casual entertainment & word/clue guessing game only. |

---

## 3. Manual Assets & External Prerequisites Still Required

- [ ] **512 × 512 px App Icon** (32-bit PNG, max 1 MB)
- [ ] **1024 × 500 px Feature Graphic** (PNG/JPEG, no alpha, max 15 MB)
- [ ] **Phone Screenshots** (2–8 screenshots: Splash, Home Light/Dark, Game with Timer, Results, Reports, Report Review, Privacy Policy)
- [ ] **Optional Tablet Screenshots** (7-inch / 10-inch)
- [x] **Public HTTPS Privacy Policy URL:** `https://prudhvikakkunuri.github.io/CogniApp/privacy-policy` *(via GitHub Pages → `play-store-release` / `(root)`)*
- [ ] **Closed Testing** (if personal developer account created after Nov 13, 2023): **12 opted-in testers × 14 continuous days**
- [ ] **Secure Keystore Backup:** Back up **both** `~/.android/cogniapp-upload-key.jks` **and** `keystore.properties` into a password manager or encrypted offline backup. **Never commit them to Git.**
