# CogniApp — Full Neo-Brutalist Theme & Privacy Dialog Report

**Date:** December 22, 2026  
**Branch:** `play-store-release`  
**Gradle / Kotlin Versions:** Unchanged (`AGP 8.10.0`, `Gradle 8.11.1`, `Kotlin 2.1.10`, `Compose 2.1.10`, `compileSdk`/`targetSdk = 36`)

---

## 1. Global Neo-Brutalist Palette & Shape System

### Light Mode
- Background: `#FFF8E7` (Warm Cream Paper)
- Surface: `#FFFFFF`
- Ink / Border / Shadow: `#141414`
- Primary: `#FFD23F` (Bold Sun Yellow, `#141414` text)
- Completed: `#D7F9E9` (Fresh Mint)
- Selected: `#FFE1D6` (Warm Coral)
- Wrong / Danger: `#FFD6DC` (Soft Coral-Red, `#8F1D2C` text)

### Dark Mode
- Background: `#121212`
- Surface: `#1E1E1E`
- Ink / Border: `#F4F1EA`
- Primary: `#FFD23F` (Bold Sun Yellow, `#141414` text)
- Completed: `#153A2B`
- Selected: `#44231B`
- Wrong / Danger: `#4A1D24` (`#FFA8B4` text)

### Shapes (`Brutalist.kt`)
- Cards, buttons, dialogs: **`RoundedCornerShape(8.dp)`**
- Small badges & chips (`✓ DONE`, `LATEST`, `BEST`, timer/audio pills): **`RoundedCornerShape(6.dp)`**
- Solid borders: `2.dp–2.5.dp`, hard offset drop shadows: `3.dp–4.dp`
- Zero leftover `RectangleShape` across `app/src/main/java/com/cogniapp/ui/`.

---

## 2. Screen-by-Screen Verification

| Screen / Dialog | Status | Details |
|---|---|---|
| `BrutalistSplashOverlay` & launch themes | **PASS** | `#FFF8E7` / `#121212` `values`/`values-night` launch themes (no white flash); ~850 ms spring animation, tap-to-skip, reduced-motion safe, `rememberSaveable` (once per cold launch) |
| `HomeScreen`, `GameScreen`, Results, Reports & Privacy | **PASS** | Warm Cream / Sun Yellow / Fresh Mint / Warm Coral + `8.dp` / `6.dp` Brutalist shapes; zero leftover `RectangleShape` imports/usages |
| `GameScreen` | **PASS** | Top bar (`Home`, title, `Decks`), 2-row control strip with full `"Sound"` label, Brutalist clue/answer card, high-contrast answer input & buttons, pinned `Show Answer` / `Next Card` CTA |
| `SessionCompleteView` (Results) | **PASS** | Uses updated global theme tokens (Mint correct, Coral-Red wrong, Sun Yellow primary CTA) |
| `ProgressReportsDialog` | **PASS** | Summary tiles, `LATEST` / `BEST` badges, `tnum` scores, `Clear Progress` confirmation, pinned `Close` |
| `DeckReportDetailDialog` | **PASS** | `BackHandler` returns to Reports, `Correct` / `Viewed` / `Skipped` chips, Mint / Coral-Red per-card breakdown, `Play Again` & `Back to Reports` |
| `PrivacyPolicyDialog` | **PASS** | 5 slightly curved (`8.dp`) Brutalist mini-cards with icons & bold headings + pinned `Close` button |
| Contrast audit (`primaryAction` text/icons) | **PASS** | Fixed all text/icon uses of Sun Yellow on light/coral backgrounds to `primaryInk` |
| Unit tests (`debug` + `release`) | **PASS** | **57/57 debug**, **57/57 release** (0 failed, 0 skipped, 0 errors) |
| `lintDebug` | **PASS** | **0 errors, 13 warnings** |
| `bundleRelease` + `bundletool validate` | **PASS** | Exit code **`0`** |
| Test APK set | **PASS** | `/tmp/cogniapp-release-test.apks` (`52M`, regenerated cleanly; no secrets printed) |
| `ios/` untouched & secret protection | **PASS** | Zero changes under `ios/`; zero tracked secrets or `.apks` |

---

## 3. Exact ADB Reinstall Command

```bash
export JAVA_HOME="/Users/prudhvi/dev/jdk/jdk-17.0.21.1+2/Contents/Home"
export ADB="/Users/prudhvi/Library/Android/sdk/platform-tools/adb"
"$JAVA_HOME/bin/java" -jar ~/.local/share/bundletool/bundletool.jar install-apks --apks=/tmp/cogniapp-release-test.apks --adb="$ADB"
"$ADB" shell am start -W -n com.cogniapp/.MainActivity
```
