# CogniApp — Cross-Platform Editorial Neo-Brutalist Theme Parity Report

**Date:** December 22, 2026  
**Branch:** `play-store-release`  
**Toolchain:** `AGP 8.10.0`, `Gradle 8.11.1`, `Kotlin 2.1.10`, `Compose 2.1.10`, `JDK 17.0.21.1+2`, `compileSdk`/`targetSdk = 36`

---

## 1. Unified Editorial Neo-Brutalist Tokens (Android & iOS Exact Hex Parity)

| Role | Light Mode | Dark Mode |
|---|---|---|
| Canvas | `#F7F5F0` | `#111315` |
| Surface | `#FFFFFF` | `#1A1D21` |
| Subtle | `#EFECE6` | `#23272D` |
| Ink / Border | `#18181B` | `#E5E7EB` |
| Accent | `#1D4ED8` | `#60A5FA` |
| Completed (bg / ink) | `#DCFCE7` / `#15803D` | `#132A1E` / `#4ADE80` |
| Best / Timer (bg / ink) | `#FEF3C7` / `#B45309` | `#2C2211` / `#FBBF24` |
| Error (bg / ink) | `#FEE2E2` / `#B91C1C` | `#2D1418` / `#F87171` |

- **Radii:** `8dp/pt` on cards, buttons, and sheets/dialogs; `6dp/pt` on badges/chips.
- **Borders & Shadows:** `1.5–2.5dp/pt` crisp solid borders; subtle `2–4dp/pt` hard offset shadows.
- **Typography:** Tabular numerals (`fontFeatureSettings = "tnum"` on Android, `.monospacedDigit()` on iOS) on scores & timers.
- **Zero external UI library dependencies added.**

---

## 2. Verification Summary

| Check | Status | Details |
|---|---|---|
| Android token parity (`Color.kt`, `Theme.kt`, `themes.xml`) | **PASS** | Exact hex match with iOS `CogniColors.swift` |
| iOS token parity (`CogniColors.swift`, `ReportsAndPrivacyViews.swift`) | **PASS** | Exact hex match + `bestBg`/`bestInk` wired to `BEST` badge |
| `assembleDebug` & `bundleRelease` | **PASS** | `BUILD SUCCESSFUL in 4m 39s` (108 tasks) |
| `lintDebug` | **PASS** | **0 errors, 14 warnings** |
| Unit tests (`debug` + `release`) | **PASS** | **57/57 debug**, **57/57 release** (0 failed, 0 skipped, 0 errors) |
| `jarsigner -verify` & SHA-256 | **PASS** | `jar verified.`; matches `~/.android/cogniapp-upload-key.jks` |
| `bundletool validate` & manifest | **PASS** | Exit code **`0`**; `com.cogniapp`, `v1.0` (`versionCode=1`), `minSdk=26`, `targetSdk=36`, `RECORD_AUDIO` + `VIBRATE`, **`INTERNET` absent** |
| `/tmp/cogniapp-release-test.apks` & Desktop APK | **PASS** | Both regenerated from latest signed `app-release.aab` |
| Git secret hygiene | **PASS** | Zero `.jks`, `.keystore`, `keystore.properties`, `local.properties`, or `.apks` in repo |
| iOS `xcodebuild` check | **PENDING** | No full `Xcode.app` installed on host (Command Line Tools only) — run via `.github/workflows/build-ios-ipa.yml` |

---

## 3. Safe Git Commands (Review Before Running)

```bash
git branch --show-current
git status --short

git add .gitignore README.md architecture.md prd.md privacy-policy.md \
  build.gradle.kts gradle/wrapper/gradle-wrapper.properties \
  .github/workflows/build-ios-ipa.yml keystore.properties.example \
  app/ ios/ docs/

git diff --cached --stat
git commit -m "Apply Editorial Neo-Brutalist theme parity across Android & iOS and finalize v1.0 release"
git push -u origin play-store-release
```
