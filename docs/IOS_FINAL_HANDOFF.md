# CogniApp iOS — Final Release Handoff

- **Date:** 2026-12-24
- **Worktree:** `/Volumes/Macintosh HD/Users/prudhvi.kakkunurigmail.com/CogniApp-play-store-release`
- **Branch:** `play-store-release` (0 changes under `app/` Android; `main` checkout untouched)
- **Bundle ID / Version:** `com.cogniapp.ios` · `1.0.0` (Build `1`) · iOS 16.0+ (`TARGETED_DEVICE_FAMILY = 1,2`)
- **Reference Docs:**
  - [IOS_APP_STORE_FINAL_GATE_REPORT.md](IOS_APP_STORE_FINAL_GATE_REPORT.md) — full Agent 1–4 QA gate results
  - [APP_STORE_READY_CHECKLIST.md](APP_STORE_READY_CHECKLIST.md) — copy-paste App Store Connect metadata, Privacy answers, and screenshot sizes
  - [privacy-policy.md](../privacy-policy.md) — updated with iOS disclosures (`PrivacyInfo.xcprivacy`, `UserDefaults` `CA92.1`, `SFSpeechRecognizer`, `AVSpeechSynthesizer`)

---

## Final Status Summary

| Category | Check | Status | Notes / Evidence |
| --- | --- | --- | --- |
| **Git & Secrets** | Branch & staging hygiene (`#20`) | **PASS** | On `play-store-release`; nothing staged; 17 scoped files ready (incl. `privacy-policy.md` and this handoff). |
| **Git & Secrets** | Android `app/` & `main` isolation (`#20`) | **PASS** | 0 modified/untracked files under `app/`; original `main` checkout untouched. |
| **Git & Secrets** | Sensitive/signing files scan (`#20`) | **PASS** | 0 `.p12`, `.mobileprovision`, `.cer`, `.jks`, `.keystore`, `keystore.properties`, `local.properties`, or `.apks` tracked or on disk in worktree. |
| **Xcode Static Audit** | `plutil -lint` (`#21`) | **PASS** | `Info.plist`, `PrivacyInfo.xcprivacy`, and `ExportOptions.plist` all lint **OK**. |
| **Xcode Static Audit** | `project.pbxproj` integrity (`#21`) | **PASS** | 30 `PBXFileReference` entries (0 missing); **24/24** `.swift` files present & in `PBXSourcesBuildPhase`; `PrivacyInfo.xcprivacy`, `Assets.xcassets`, and `ambient_calm_loop.wav` wired in `PBXResourcesBuildPhase`. |
| **Xcode Static Audit** | Compliance & `Info.plist` keys (`#21`) | **PASS** | `ITSAppUsesNonExemptEncryption = false`; `com.cogniapp.ios` / `com.cogniapp.ios.tests`; `NSMicrophoneUsageDescription` & `NSSpeechRecognitionUsageDescription` clear & on-device; `PrivacyInfo.xcprivacy` (`NSPrivacyTracking=false`, `NSPrivacyCollectedDataTypes=[]`, `UserDefaults` `CA92.1`). |
| **Metadata & Copy** | Character counts & prohibited claims (`#22`) | **PASS** | Title `8/30`, Subtitle `25/30`, Promo `155/170`, Description `1,167/4,000`, Keywords `96/100`. 0 `#1`/`free`/medical/therapy/dementia/Alzheimer/cognitive claims; `best` used only factually for metrics; `practice` wording removed in `privacy-policy.md`. |
| **Metadata & Copy** | Cross-doc consistency (`#22`) | **PASS** | Age Rating `4+`, `PrivacyInfo.xcprivacy`, `Info.plist` descriptions, and `docs/APP_STORE_READY_CHECKLIST.md` match verbatim. |
| **Xcode Build & QA** | Unsigned Simulator build (`xcodebuild clean build`) | **PENDING** | No `/Applications/Xcode*.app` on this Mac (`xcode-select -p` → `/Library/Developer/CommandLineTools`). Run **Step B** on a full-Xcode Mac. |
| **Xcode Build & QA** | Unit tests (`CogniAppTests`) | **PENDING** | Blocked by missing Xcode / `simctl`. Run **Step B** on a full-Xcode Mac. |
| **Xcode Build & QA** | Light/Dark visual QA & mic/TTS check | **PENDING** | Verify on iPhone SE + iPhone 16 Pro Simulators with **I/O → Audio Input** enabled (**Step B**). |
| **Signing & Release** | Release signing & `ExportOptions.plist` cleanup | **PENDING** | Currently unsigned/ad-hoc (`CODE_SIGN_IDENTITY = "-"`, `CODE_SIGNING_REQUIRED = NO`, `ExportOptions.plist` `method = development`). Update in **Step C**. |
| **Signing & Release** | Archive, Validate & Upload to App Store Connect | **PENDING** | Run **Product → Archive** → Validate → Upload on a full-Xcode Mac (**Step C**). |
| **App Store Connect** | Metadata paste-in & URL HTTP 200 verification | **PENDING** | Confirm Privacy Policy & Support URLs return HTTP 200, then paste metadata from `docs/APP_STORE_READY_CHECKLIST.md` (**Step C**). |

**Totals:** **8 PASS** · **0 FAIL** · **6 PENDING** *(external Xcode / Apple Developer / live URL steps)*.

---

## Step A — Scoped Git Commit & Push (Run When Ready)

> **Not executed yet.** This uses an explicit file list covering `#20`, `privacy-policy.md` (updated by `#22`), and `docs/IOS_FINAL_HANDOFF.md`. **Never** run `git add -A` or `git add .`.

```bash
cd "/Volumes/Macintosh HD/Users/prudhvi.kakkunurigmail.com/CogniApp-play-store-release"

git add \
  ios/CogniApp/CogniApp.xcodeproj/project.pbxproj \
  ios/CogniApp/CogniApp/Audio/CogniTtsController.swift \
  ios/CogniApp/CogniApp/Audio/SpeechRecognizerManager.swift \
  ios/CogniApp/CogniApp/Data/GameProgressStore.swift \
  ios/CogniApp/CogniApp/Resources/Info.plist \
  ios/CogniApp/CogniApp/Resources/PrivacyInfo.xcprivacy \
  ios/CogniApp/CogniApp/Views/BrutalistSplashView.swift \
  ios/CogniApp/CogniApp/Views/DeckPickerDialog.swift \
  ios/CogniApp/CogniApp/Views/GameScreen.swift \
  ios/CogniApp/CogniApp/Views/HomeScreen.swift \
  ios/CogniApp/CogniApp/Views/ResultsView.swift \
  ios/CogniApp/CogniApp/Views/SplashView.swift \
  ios/CogniApp/CogniAppTests/CogniAppTests.swift \
  privacy-policy.md \
  docs/APP_STORE_READY_CHECKLIST.md \
  docs/IOS_APP_STORE_FINAL_GATE_REPORT.md \
  docs/IOS_FINAL_HANDOFF.md

git commit -m "Prepare iOS CogniApp for App Store release"

git push -u origin play-store-release
```

---

## Step B — Full Xcode Simulator Build, Unit Tests & Visual QA

Run on a Mac with **Xcode** installed:

```bash
cd "/Volumes/Macintosh HD/Users/prudhvi.kakkunurigmail.com/CogniApp-play-store-release"

# 1. Clean unsigned Simulator build
xcodebuild clean build \
  -project ios/CogniApp/CogniApp.xcodeproj \
  -scheme CogniApp \
  -destination 'generic/platform=iOS Simulator' \
  CODE_SIGN_ALLOWED=NO

# 2. Run unit tests (CogniAppTests) on an available iPhone Simulator
SIM_ID=$(xcrun simctl list devices available | grep -m1 'iPhone' | grep -oE '[0-9A-F-]{36}')
xcodebuild test \
  -project ios/CogniApp/CogniApp.xcodeproj \
  -scheme CogniApp \
  -destination "platform=iOS Simulator,id=$SIM_ID" \
  CODE_SIGN_ALLOWED=NO
```

### Simulator Visual QA Checklist (Light & Dark Modes)
Test on both **iPhone SE (compact width)** and **iPhone 16 Pro**:
1. **`BrutalistSplashView`:** Confirm tap-to-skip works immediately, layout has no clipping, and **Reduce Motion** suppresses bouncy/excess animation.
2. **Home & Deck Picker:** Verify Neo-Brutalist `8pt` corners, `2pt` borders, offset shadows, and clean wrapping on compact width.
3. **`GameScreen`:** Confirm the active timer row (`15s (Paused)` + `Read Aloud` + `Sound`) aligns cleanly without truncation or overlap in both Light & Dark modes.
4. **`LATEST` / `BEST` Report Review:** Play/complete a deck, open a saved report row, verify `LATEST`/`BEST` tags and card-by-card breakdown, and confirm **Back to Reports** returns to Reports (not Home).
5. **5-Card `PrivacyPolicyView`:** Confirm all 5 cards render cleanly, scroll smoothly, and match `privacy-policy.md`.
6. **Mic / Speech & TTS Check:** In Simulator menu bar, set **I/O → Audio Input** to an active mic, tap **Speak** on `GameScreen`, confirm on-demand permission prompts appear (not at launch), spoken text transcribes, and **Read Aloud** speaks clues cleanly (gracefully falling back if audio session is unavailable).

---

## Step C — Release Signing, Archive, Upload & App Store Connect

### 1. Release Signing Cleanup
1. Open `ios/CogniApp/CogniApp.xcodeproj` → target **CogniApp** → **Signing & Capabilities**.
2. Enable **Automatically manage signing**, select your Apple Developer **Team** (`DEVELOPMENT_TEAM`), and confirm Bundle ID `com.cogniapp.ios`.
3. Clear any unsigned/ad-hoc overrides in **Build Settings** for **Release** if Xcode flags them:
   - `CODE_SIGN_IDENTITY` (remove `"-"`, let Xcode manage Apple Distribution / Automatic)
   - `CODE_SIGNING_REQUIRED` / `CODE_SIGN_REQUIRED` (remove `NO`)
4. If using CLI export, update `ios/CogniApp/ExportOptions.plist` so `method` is `app-store-connect` (currently `development`).
   - *Note:* `ios/build_ipa.sh` invokes `xcodegen generate` when `xcodegen` is installed (`project.yml` matches `IPHONEOS_DEPLOYMENT_TARGET=16.0`, `SWIFT_VERSION=5.9`, `com.cogniapp.ios`).

### 2. Build & Upload (GUI or CLI)
- **Xcode GUI (recommended):**
  1. Confirm `Version` = `1.0.0`, `Build` = `1` (increment Build for each subsequent upload).
  2. Set destination to **Any iOS Device (arm64)**.
  3. Run **Product → Archive**.
  4. In **Organizer**, select the archive → **Validate App** → **Distribute App → App Store Connect → Upload**.
  5. Wait for TestFlight processing, confirm export compliance (`ITSAppUsesNonExemptEncryption = false`), and add internal testers.
- **CLI alternative:**
  ```bash
  xcodebuild archive \
    -project ios/CogniApp/CogniApp.xcodeproj \
    -scheme CogniApp \
    -configuration Release \
    -destination 'generic/platform=iOS' \
    -archivePath ios/CogniApp/build/CogniApp.xcarchive

  xcodebuild -exportArchive \
    -archivePath ios/CogniApp/build/CogniApp.xcarchive \
    -exportOptionsPlist ios/CogniApp/ExportOptions.plist \
    -exportPath ios/output
  ```

### 3. Live URLs & App Store Connect Metadata
1. Confirm both URLs return **HTTP 200** before submitting:
   ```bash
   curl -I -L https://prudhvikakkunuri.github.io/CogniApp/privacy-policy
   curl -I -L https://github.com/prudhvikakkunuri/CogniApp/issues
   ```
2. Paste **Title**, **Subtitle**, **Promotional Text**, **Description**, **Keywords**, **Age Rating (`4+`)**, **App Privacy (`Data Not Collected`, `NSPrivacyTracking = false`)**, and **Support / Privacy Policy URLs** directly from [APP_STORE_READY_CHECKLIST.md](APP_STORE_READY_CHECKLIST.md).
3. Upload **iPhone 6.9"** (or 6.5") and **iPad 13"** portrait screenshots (`.png`/`.jpeg`, no alpha) covering `BrutalistSplashView`, Home & Deck Picker, `GameScreen`, `LATEST`/`BEST` Report Review, and 5-card `PrivacyPolicyView` in Light & Dark modes.
