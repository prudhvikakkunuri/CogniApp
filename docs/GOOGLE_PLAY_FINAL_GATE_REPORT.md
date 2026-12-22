# CogniApp — Google Play Store (2026) Final Technical Gate Report

**Date:** 2026-12-22  
**Branch:** `play-store-release`  
**Artifact Audited:** `app/build/outputs/bundle/release/app-release.aab` (`11M`)  
**Audit Type:** Read-only (no code, Gradle, or `ios/` files modified; no secrets printed)

---

## Overall Verdict

> **TECHNICAL VERDICT: `READY FOR PLAY CONSOLE UPLOAD`**  
> **Zero technical blockers.** The signed `app-release.aab` passes all Google Play 2026 binary, SDK, signing, manifest, permission, 16 KB page-size, lint, and unit-test gates.  
> Complete the manual Play Console prerequisites listed in Section 3 before submitting for review.

---

## 1. PASS / FAIL / PENDING Gate Summary

| Area | Check | Status | Evidence / Notes |
| --- | --- | --- | --- |
| **Build Config** | `applicationId` & `namespace` | **PASS** | `com.cogniapp` |
| **Build Config** | `versionCode` / `versionName` | **PASS** | `versionCode = 1`, `versionName = "1.0"` |
| **Build Config** | `minSdk` / `compileSdk` / `targetSdk` | **PASS** | `minSdk = 26`, `compileSdk = 36`, `targetSdk = 36` (Android 16) |
| **Build Config** | `isDebuggable = false` | **PASS** | Verified in `app/build.gradle.kts` (`line 63`) and absent from merged manifest |
| **Build Config** | R8 / Minification | **PASS (Note)** | `isMinifyEnabled = false`, `isShrinkResources = false` (intentionally disabled for baseline v1.0 stability; AAB size is `11M`). Consider enabling with `proguard-rules.pro` in a future update. |
| **Signing & AAB** | Upload keystore & `keystore.properties` permissions | **PASS** | Both exist with `chmod 600` (`-rw-------`); no contents or passwords read/printed |
| **Signing & AAB** | `jarsigner -verify` | **PASS** | `jar verified.` (expected self-signed upload cert chain notice) |
| **Signing & AAB** | Upload Cert SHA-256 | **PASS** | `E7:94:11:AC:C0:75:4A:F9:DA:7E:80:2F:F4:23:C2:37:78:FE:AC:71:F2:88:94:6D:87:91:28:8B:EA:A7:6F:29` (valid until `2054-05-09`) |
| **Signing & AAB** | `bundletool validate` | **PASS** | Exit code `0` (`BUNDLETOOL_VALIDATE=PASS`) |
| **Manifest & Perms** | Merged manifest metadata | **PASS** | `package="com.cogniapp"`, `versionCode="1"`, `versionName="1.0"`, `minSdkVersion="26"`, `targetSdkVersion="36"`, `allowBackup="true"`, `usesCleartextTraffic="false"` |
| **Manifest & Perms** | Required permissions | **PASS** | `RECORD_AUDIO` (with `android.hardware.microphone` `required="false"`) and `VIBRATE`; no storage, SMS, call log, or location permissions |
| **Manifest & Perms** | `INTERNET` permission absent | **PASS** | Completely absent from merged manifest |
| **Native Libs** | 64-bit ABI & 16 KB page alignment | **PASS** | Only dependency lib `libandroidx.graphics.path.so` across `arm64-v8a`, `x86_64`, `armeabi-v7a`, `x86`. All `PT_LOAD` segments aligned to `0x4000` (16 KB) |
| **API 36 Behavior** | Edge-to-edge & system bar insets | **PASS** | `enableEdgeToEdge()` in `MainActivity.kt`; `statusBarsPadding()` and `navigationBarsPadding()` applied in `HomeScreen.kt` & `GameScreen.kt` |
| **API 36 Behavior** | Back gesture compatibility | **PASS** | `BackHandler` wired in `MainActivity.kt`, `HomeScreen.kt`, and `GameScreen.kt` |
| **API 36 Behavior** | Large-screen layout (`>= 600dp`) | **PASS** | Responsive `widthIn(max = 680.dp / 640.dp / 520.dp / 500.dp)` and `BoxWithConstraints` constraints across screens/dialogs |
| **Copy & Policy** | Medical / prohibited claim scan | **PASS** | **0 real hits** in `app/src/`, `privacy-policy.md`, and `docs/PLAY_STORE_READY_CHECKLIST.md` (`Se`**`cure`** matched `cure` substring only; binary WAV bytes matched regex) |
| **Copy & Policy** | `privacy-policy.md` completeness | **PASS** | Covers app name (`CogniApp`), all-ages non-medical framing, local `cogniapp_preferences` storage, optional `RECORD_AUDIO` + system speech service disclosure, zero data collection/ads/analytics, developer contact section (Play listing + GitHub URL) |
| **Quality** | `lintDebug` | **PASS** | `0 errors, 14 warnings` |
| **Quality** | Unit tests (`debug` & `release`) | **PASS** | `testDebugUnitTest`: `57/57` passed · `testReleaseUnitTest`: `57/57` passed (`0` failures, `0` errors, `0` skipped) |
| **Git Hygiene** | Secret files excluded | **PASS** | Branch `play-store-release`; zero `.jks`, `.keystore`, `keystore.properties`, `local.properties`, or `.apks` tracked or untracked (`keystore.properties.example` contains placeholders only) |
| **Scope Safety** | `ios/` untouched in this audit | **PASS** | Read-only audit; zero files modified under `ios/` |

---

## 2. Non-Blocking Observations (Optional Polish)

None of these block Play Console upload, and no files were altered during this read-only audit:

1. **Stale XML comments:** `backup_rules.xml` and `data_extraction_rules.xml` comments still say CogniApp does not store session history, even though `cogniapp_preferences.xml` now holds local deck progress and pruned `LATEST`/`BEST` reports (the `<include domain="sharedpref" path="cogniapp_preferences.xml" />` rules themselves are already correct).
2. **Stale draft wording in checklist:** `docs/PLAY_STORE_READY_CHECKLIST.md` line 23 still mentions `"Warm cream paper & bold yellow in Light mode"` from before the Editorial Neo-Brutalist palette update (`#F7F5F0` / `#1D4ED8`). Update that sentence before pasting into Play Console.
3. **Optional direct email in `privacy-policy.md`:** Section 9 references the Play Store listing contact and GitHub repo URL; consider adding a dedicated support email address if preferred before hosting the page over HTTPS.
4. **Future R8 enablement:** Enabling `isMinifyEnabled = true` and `isShrinkResources = true` can be evaluated in v1.1 after v1.0 ships cleanly.

---

## 3. Manual Play Console Prerequisites (`PENDING`)

| Item | Status | Action Required |
| --- | --- | --- |
| Developer account verification | **PENDING** | Complete identity/organization verification in Google Play Console |
| Closed testing (if new personal account created after Nov 13, 2023) | **PENDING** | Run **12 opted-in testers × 14 continuous days** before applying for production |
| Hosted HTTPS Privacy Policy URL | **CONFIGURED** | `https://prudhvikakkunuri.github.io/CogniApp/privacy-policy` (enable GitHub Pages on `play-store-release` / `(root)` and verify live) |
| App icon (`512 × 512 px`) | **PENDING** | Upload 32-bit PNG (max 1 MB) |
| Feature graphic (`1024 × 500 px`) | **PENDING** | Upload PNG/JPEG (no alpha, max 15 MB) |
| Store screenshots | **PENDING** | Upload 2–8 phone screenshots (optional 7″/10″ tablet screenshots) |
| Data Safety declaration | **PENDING** | Declare **No data collected or shared by developer** (disclose optional system `RecognitionService` in privacy policy) |
| Content Rating (IARC) | **PENDING** | Complete IARC questionnaire (no violence, gambling, IAP, or user-generated content) |
| Target Audience | **PENDING** | Select **All ages** / review Families Policy requirements if selecting under-13 bands |
| Ads declaration | **PENDING** | Declare **No ads** |
| Secure keystore backup | **PENDING** | Store offline/encrypted backups of `~/.android/cogniapp-upload-key.jks` and `keystore.properties` outside Git |
