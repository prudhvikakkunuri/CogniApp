# CogniApp — Copy Sanitization & Verification Build Report

**Date:** 2026-12-22  
**Branch:** `play-store-release`  
**Application ID:** `com.cogniapp` (`versionCode = 1`, `versionName = "1.0"`)  
**Toolchain (Unchanged):** AGP `8.10.0` · Gradle `8.11.1` · Kotlin `2.1.10` · JDK `17.0.21.1+2`

---

## 1. Scope & Files Modified (25 files total)

All user-facing strings, comments, privacy text, and Play Store / App Store metadata were audited and updated to remove clinical, medical, memory-practice, and senior-only framing. Historical audit reports under `docs/` (other than the active checklists) were intentionally left untouched to preserve audit history.

### Android (10 files)
- `app/src/main/res/values/strings.xml` — Updated `app_tagline` to `"Fun clue & guessing game for all ages"`.
- `app/src/main/java/com/cogniapp/ui/screens/HomeScreen.kt` — Updated Home subtitle and Privacy Policy all-ages card body.
- `app/src/main/java/com/cogniapp/ui/screens/GameScreen.kt` — Replaced clinical/recall labels (`Matched Directly`, `Matched`, all-ages tagline).
- `app/src/main/java/com/cogniapp/ui/screens/BrutalistSplashOverlay.kt` — Updated splash tagline to `"Fun Clue & Guessing Game"`.
- `app/src/main/java/com/cogniapp/viewmodel/PracticeUiState.kt` — Sanitized inline comments.
- `app/src/main/java/com/cogniapp/viewmodel/PracticeViewModel.kt` — Sanitized inline comments.
- `app/src/main/java/com/cogniapp/ui/theme/Type.kt` — Sanitized inline comments.
- `app/src/main/java/com/cogniapp/model/PracticeDeck.kt` — Sanitized inline comments.
- `app/src/main/java/com/cogniapp/model/FruitCard.kt` — Sanitized inline comments.
- `app/src/main/java/com/cogniapp/data/PracticeDeckRepository.kt` — Sanitized inline comments.

### iOS (8 files)
- `ios/CogniApp/CogniApp/ViewModels/PracticeViewModel.swift` — Sanitized inline comments.
- `ios/CogniApp/CogniApp/Models/PracticeCard.swift` — Sanitized inline comments.
- `ios/CogniApp/CogniApp/Data/PracticeDeckRepository.swift` — Sanitized inline comments.
- `ios/CogniApp/CogniApp/Views/BrutalistSplashView.swift` — Updated splash tagline to `"Fun Clue & Guessing Game"`.
- `ios/CogniApp/CogniApp/Views/HomeScreen.swift` — Updated subtitle to `"Fun clue & guessing game for all ages"`.
- `ios/CogniApp/CogniApp/Views/ReportsAndPrivacyViews.swift` — Updated all-ages Privacy Policy card body.
- `ios/CogniApp/CogniApp/Views/ResultsView.swift` — Replaced clinical/recall labels (`Matched Directly`, `Matched`, all-ages tagline).
- `ios/CogniApp/CogniApp/Views/SplashView.swift` — Updated tagline to `"Fun clue & guessing game for all ages"`.

### Docs & Metadata (7 files)
- `README.md`
- `prd.md`
- `design.md`
- `memory.md` (filename preserved as existing repository documentation)
- `privacy-policy.md`
- `docs/PLAY_STORE_READY_CHECKLIST.md`
- `docs/GOOGLE_PLAY_RELEASE_CHECKLIST.md`

### Preserved Technical Identifiers
- Package ID `com.cogniapp`, keystore alias `cogniapp-upload`, and `cogniapp_preferences.xml` keys were preserved.
- Internal technical identifiers (e.g., `InMemoryGameProgressStore`, `InMemoryVoiceStorage`) and filename `memory.md` were preserved to avoid breaking code or references.

---

## 2. Before → After Summary

| Category | Removed / Replaced Terms | New Framing |
| --- | --- | --- |
| Medical / Clinical | `alzheimer`, `dementia`, `caregiver`, `patient`, `diagnosis`, `diagnose`, `clinical`, `therapy`, `therapeutic`, `medical`, `impairment` | Removed entirely (no medical or diagnostic framing) |
| Audience | `senior`, `elderly` | `"for all ages"` (no age limit) |
| Product Positioning | `memory practice`, `memory game`, `cognitive`, `brain training`, `recall` | `"Fun clue & guessing game for all ages"`, `"Word & clue practice game"` |
| Result Labels | Recall-oriented labels | `"Matched Directly"`, `"Matched"` |

---

## 3. Re-Scan Verification

Case-insensitive regex scan executed for:
`alzheimer|dementia|memory practice|memory game|cognitive|caregiver|patient|diagnosis|diagnose|clinical|therapy|therapeutic|medical|brain training|impairment|senior|elderly|recall`

| Scope | Result |
| --- | --- |
| `app/src/` | **CLEAN (0 unintended hits)** |
| `ios/` | **CLEAN (0 unintended hits)** |
| `privacy-policy.md`, `prd.md`, `README.md`, `design.md`, `docs/PLAY_STORE_READY_CHECKLIST.md` | **CLEAN (0 unintended hits)** |
| `docs/GOOGLE_PLAY_RELEASE_CHECKLIST.md` | **CLEAN (0 unintended hits)** |

---

## 4. Build, Verification & Release Status

| Check | Status | Details |
| --- | --- | --- |
| Clean Gradle Build (`clean assembleDebug lintDebug bundleRelease test --no-daemon`) | **PASS** | `BUILD SUCCESSFUL in 6m 3s` (108 actionable tasks: 106 executed, 2 up-to-date) |
| `lintDebug` | **PASS** | `0 errors, 14 warnings` |
| Unit Tests (`testDebugUnitTest`) | **PASS** | `57` tests · `0` failures · `0` errors · `0` skipped |
| Unit Tests (`testReleaseUnitTest`) | **PASS** | `57` tests · `0` failures · `0` errors · `0` skipped |
| Signed AAB Generated | **PASS** | `app/build/outputs/bundle/release/app-release.aab` (`11M`) |
| `jarsigner -verify` | **PASS** | `jar verified.` (expected self-signed upload cert chain notice) |
| Upload Cert SHA-256 Match | **PASS** | `E7:94:11:AC:C0:75:4A:F9:DA:7E:80:2F:F4:23:C2:37:78:FE:AC:71:F2:88:94:6D:87:91:28:8B:EA:A7:6F:29` (valid until `2054-05-09`) |
| `bundletool validate` | **PASS** | Validated cleanly (exit code `0`) |
| Merged Manifest Metadata | **PASS** | `package="com.cogniapp"`, `versionCode="1"`, `versionName="1.0"`, `minSdkVersion="26"`, `targetSdkVersion="36"` |
| Permission Audit | **PASS** | `RECORD_AUDIO` present · `VIBRATE` present · **`INTERNET` absent** |
| Test APK Set Regenerated | **PASS** | `/tmp/cogniapp-release-test.apks` (`52M`), signed using temporary `chmod 600` credential files deleted on exit |
| iOS `xcodebuild` Check | **PENDING** | No full `Xcode.app` installed on this MacBook (Command Line Tools only; built via `.github/workflows/build-ios-ipa.yml` on `macos-15`) |
| Git Secret Hygiene | **PASS** | Branch `play-store-release`; zero `.jks`, `.keystore`, `keystore.properties`, `local.properties`, or `.apks` files tracked or untracked in repo |

---

## 5. Git Status Summary (No Commit/Push Performed)

- **Branch:** `play-store-release`
- **Modified tracked files:** 34 (Android sources/resources, iOS sources, docs, Gradle/CI configs from prior Play Store preparation + this sanitization pass)
- **Untracked files:** `app/proguard-rules.pro`, `GameProgressStore.kt`, `BrutalistSplashOverlay.kt`, `Brutalist.kt`, `ic_launcher_monochrome.xml`, `res/values/`, `res/values-night/`, `res/xml/`, `GameProgressStoreTest.kt`, `docs/`, `GameProgressStore.swift`, `BrutalistModifiers.swift`, `BrutalistSplashView.swift`, `ReportsAndPrivacyViews.swift`, `keystore.properties.example`, `privacy-policy.md`
- **Secrets check:** Neither `~/.android/cogniapp-upload-key.jks` nor `keystore.properties` nor any password was printed, modified, or staged.
- **No destructive Git commands executed** (`commit`, `push`, `reset`, `stash`, and `clean` were not run).

---

## 6. Historical Audit Reports Note

Earlier audit reports inside `docs/` (such as `POST_REINSTALLATION_RELEASE_AUDIT.md`, `PROGRESS_TRACKING_AND_REBRAND_REPORT.md`, `FINAL_PRE_PUBLISH_AUDIT_REPORT.md`, etc.) were intentionally left unmodified to preserve historical verification records.
