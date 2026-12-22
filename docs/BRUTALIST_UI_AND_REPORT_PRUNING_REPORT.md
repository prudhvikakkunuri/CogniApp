# CogniApp — Neo-Brutalist UI & Report Pruning Report

**Date:** December 22, 2026  
**Branch:** `play-store-release`  
**Gradle / Kotlin Versions:** Unchanged (`AGP 8.10.0`, `Gradle 8.11.1`, `Kotlin 2.1.10`, `Compose 2.1.10`, `compileSdk`/`targetSdk = 36`)

---

## 1. Per-Deck Report Pruning Rules (`GameProgressStore.kt`)

- Every deck continues storing `isCompleted`, `lastScore`, `lastTotal`, `bestScore`, `playCount`, and `lastPlayedAt`.
- Stored `sessionHistory` is now pruned **per deck** to retain **only**:
  - **`LATEST`:** most recent completed report by `completedAt`.
  - **`BEST`:** highest-scored completed report (`maxWith(compareBy { it.score }.thenBy { it.completedAt })`).
- **Deduplication:** When `latest.score == best.score` (or `latest.id == best.id`), both merge into **1 record** tagged `LATEST` and `BEST` (tie-break highest score by most recent timestamp).
- Global list stays sorted most-recent-first.
- Tapping any entry opens the full per-card **`DeckReportDetailDialog`**.

---

## 2. Neo-Brutalist UI Overhaul (Pure Jetpack Compose)

- Added [Brutalist.kt](file:///Volumes/Macintosh%20HD/Users/prudhvi.kakkunurigmail.com/CogniApp/app/src/main/java/com/cogniapp/ui/theme/Brutalist.kt) with **zero external UI dependencies**:
  - `Modifier.brutalistFrame(...)`: sharp `0.dp` corners (`RectangleShape`), bold `2.dp–2.5.dp` solid high-contrast borders, and hard offset drop shadows (`offsetX = 3.dp–4.dp`, `offsetY = 3.dp–4.dp`).
  - `BrutalistBadge(...)`: uppercase tracked labels (`0.8.sp`) with crisp `1.5.dp` borders.
  - `fontFeatureSettings = "tnum"` on numeric scores and counters.
- Applied across `HomeScreen.kt` (deck cards, theme toggle, **REPORTS** button, preferences card, pinned **Play** button, **`LATEST`/`BEST`** badges in Reports) and `GameScreen.kt` (clue/answer card, pinned **Show Answer / Next Card** button), preserving full Light/Dark contrast and accessibility.

---

## 3. Verification Summary

| Check | Status | Details |
|---|---|---|
| Per-deck `LATEST` + `BEST` pruning & dedup | **PASS** | Verified in `GameProgressStoreTest` |
| Pure Compose Neo-Brutalist UI | **PASS** | Zero external UI libs added |
| Unit tests (`debug` + `release`) | **PASS** | **57/57 debug**, **57/57 release** (0 failed, 0 skipped, 0 errors) |
| `lintDebug` | **PASS** | **0 errors, 13 warnings** |
| `bundleRelease` | **PASS** | `app/build/outputs/bundle/release/app-release.aab` rebuilt & signed |
| `bundletool validate` | **PASS** | Exit code **`0`** |
| Test APK set | **PASS** | `/tmp/cogniapp-release-test.apks` (regenerated; no secrets printed) |
| `ios/` untouched & secret check | **PASS** | Zero changes under `ios/`; zero tracked secrets or `.apks` |

### Exact Unit Test Counts
- `AccessibilityAndRotationTest`: **9** passed
- `FruitDeckRepositoryTest`: **4** passed
- `GameProgressStoreTest`: **6** passed
- `PracticeDeckRepositoryTest`: **14** passed
- `PracticeViewModelTest`: **24** passed
- **Total:** **57 debug + 57 release = 114 passing test executions**

---

## 4. ADB Reinstall Command

```bash
export JAVA_HOME="/Users/prudhvi/dev/jdk/jdk-17.0.21.1+2/Contents/Home"
export ADB="/Users/prudhvi/Library/Android/sdk/platform-tools/adb"
"$JAVA_HOME/bin/java" -jar ~/.local/share/bundletool/bundletool.jar install-apks --apks=/tmp/cogniapp-release-test.apks --adb="$ADB"
"$ADB" shell am start -W -n com.cogniapp/.MainActivity
```
