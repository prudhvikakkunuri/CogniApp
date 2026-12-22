# CogniApp — Local Progress Tracking & All-Ages Positioning Report

**Date:** December 22, 2026  
**Branch:** `play-store-release`  
**Gradle / Kotlin Versions:** Unchanged (`AGP 8.10.0`, `Gradle 8.11.1`, `Kotlin 2.1.10`, `Compose 2.1.10`, `compileSdk`/`targetSdk = 36`)

---

## 1. Files Created & Modified (Android & Docs Only)

### Created
- `app/src/main/java/com/cogniapp/data/GameProgressStore.kt`
- `app/src/test/java/com/cogniapp/GameProgressStoreTest.kt`
- `docs/PROGRESS_TRACKING_AND_REBRAND_REPORT.md`

### Modified
- `app/src/main/java/com/cogniapp/viewmodel/PracticeUiState.kt`
- `app/src/main/java/com/cogniapp/viewmodel/PracticeViewModel.kt`
- `app/src/main/java/com/cogniapp/MainActivity.kt`
- `app/src/main/java/com/cogniapp/ui/screens/HomeScreen.kt`
- `app/src/main/java/com/cogniapp/ui/screens/GameScreen.kt`
- `app/src/main/res/values/strings.xml`
- `privacy-policy.md`
- `prd.md`
- `docs/GOOGLE_PLAY_RELEASE_CHECKLIST.md`

**iOS untouched:** Confirmed zero modifications under `ios/`.

---

## 2. Local Persistence Schema (`cogniapp_preferences.xml`)

Implemented using Android's built-in `SharedPreferences` (`Context.MODE_PRIVATE`) + `org.json` — **zero new external dependencies**, **zero `INTERNET` permission**, automatically covered by existing `backup_rules.xml` and `data_extraction_rules.xml`.

- **Key `game_deck_progress_json`:** JSON array of objects, one per played deck:
  - `deckId` (`String`)
  - `isCompleted` (`Boolean`)
  - `lastScore` (`Int`)
  - `lastTotal` (`Int`)
  - `bestScore` (`Int`)
  - `playCount` (`Int`)
  - `lastPlayedAt` (`Long`, epoch millis)
- **Key `game_session_history_json`:** JSON array capped at **`50` most recent completed sessions** (newest first):
  - `id` (`String`, UUID)
  - `deckId` (`String`)
  - `deckTitle` (`String`)
  - `score` (`Int`)
  - `totalCards` (`Int`)
  - `revealedCount` (`Int`)
  - `skippedCount` (`Int`)
  - `completedAt` (`Long`, epoch millis)

Duplicate saves on recomposition or rotation are prevented by a `ViewModel`-scoped `currentSessionSaved` flag (reset only on `startPractice()`, `restartDeck()`, `selectDeck()`, and `returnToHome()`).

---

## 3. Summary of All-Ages Copy Changes

- **`strings.xml`:** Added `app_tagline` (`"Fun memory & clue game for all ages"`).
- **`HomeScreen.kt`:** Updated header subtitle to `"Fun memory & clue game for all ages"`; added deck completion badges (`• Done` + check icon), score subtitle (`"Last: X/Y • Best: Z"` / `"Not played yet"`), **Reports (X/10)** button + `ProgressReportsDialog` with **Clear Progress** confirmation; updated in-app privacy dialog for local progress storage and all-ages non-medical framing.
- **`GameScreen.kt` (`SessionCompleteView`):** Replaced senior/clinical reinforcement phrasing with fun, all-ages copy and a score comparison banner (`"New best score!"` / `"Played again! Last score: X/Y"`).
- **`privacy-policy.md`:** Updated intro, Section 2 (local progress/reports in `cogniapp_preferences`), and Section 6 (all-ages audience, no data collection).
- **`prd.md` & `docs/GOOGLE_PLAY_RELEASE_CHECKLIST.md`:** Updated overview, target users, short/full Play Store descriptions, and release notes for all-ages positioning with local progress & reports.

---

## 4. Verification Summary

| Check | Status | Details |
|---|---|---|
| Local persistence & deck completion badges | **PASS** | `SharedPreferencesGameProgressStore` + `DeckProgress` + Home badges |
| Previous / best score display | **PASS** | Shown on every deck card and compared on Results screen |
| Game reports/history viewer + Clear Progress | **PASS** | `ProgressReportsDialog` with stats, recent list, and confirmation dialog |
| Rotation / duplicate-save protection | **PASS** | `currentSessionSaved` guard verified by `GameProgressStoreTest` |
| All-ages copy & privacy policy alignment | **PASS** | Updated across UI, `strings.xml`, `privacy-policy.md`, `prd.md`, and checklist |
| `assembleDebug` | **PASS** | Built cleanly |
| Unit tests (`debug` + `release`) | **PASS** | **55/55 debug** passed, **55/55 release** passed (0 failed, 0 skipped, 0 errors) |
| `lintDebug` | **FAIL (pre-existing)** | Zero errors from new code; **2 pre-existing errors** in `CogniAudioController.kt` (lines 90 & 93: missing `android.permission.VIBRATE`) |
| iOS untouched & secret protection | **PASS** | Zero changes under `ios/`; no `.jks`, `keystore.properties`, or secrets tracked |

### Exact Unit Test Counts
- `AccessibilityAndRotationTest`: **9** passed
- `FruitDeckRepositoryTest`: **4** passed
- `GameProgressStoreTest` *(new)*: **4** passed
- `PracticeDeckRepositoryTest`: **14** passed
- `PracticeViewModelTest`: **24** passed
- **Total:** **55 debug + 55 release = 110 passing test executions**

---

## 5. Remaining Checks & Follow-Ups
1. **Pre-existing lint error (`CogniAudioController.kt`):** Add `<uses-permission android:name="android.permission.VIBRATE" />` (a normal, non-prompt permission) to `AndroidManifest.xml` when you want `lintDebug` to pass cleanly.
2. **Physical-device manual checks:** Install updated build and verify:
   - Deck cards display cleanly on compact phones without crowding/clipping (`Done`, `Last: X/Y • Best: Z`).
   - Completing a deck saves the report, updates Home badges immediately, and persists across app kill/relaunch.
   - **Reports → Clear Progress** prompts for confirmation and clears all history cleanly.
   - Both Light and Dark modes render high contrast across the new Reports dialog and badges.
3. **Rebuild signed AAB** (`./gradlew bundleRelease`) once you verify the new features on device (so `app-release.aab` includes progress tracking and the all-ages copy).
