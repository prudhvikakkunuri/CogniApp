# CogniApp — Release Readiness Report (After Progress Tracking & All-Ages Update)

**Date:** December 22, 2026  
**Branch:** `play-store-release`  
**Application ID:** `com.cogniapp` (`versionCode = 1`, `versionName = "1.0"`)

> **Security Note:** No passwords, private keys, or `keystore.properties` contents are included in this report.

---

## 1. Verification Summary

| Check | Status | Details |
|---|---|---|
| `VIBRATE` permission added | **PASS** | `<uses-permission android:name="android.permission.VIBRATE" />` added to `app/src/main/AndroidManifest.xml` (normal install-time permission; no runtime prompt) |
| `lintDebug` | **PASS** | **0 errors, 13 warnings** (all pre-existing minor warnings: newer dependency/Gradle suggestions, `ModifierParameter`, `ObsoleteSdkInt` on `mipmap-anydpi-v26`, `UnusedResources` for `ambient_calm_loop.wav` & `app_tagline`, `UseKtx` on `prefs.edit()`) |
| `assembleDebug` | **PASS** | Clean build succeeded (`BUILD SUCCESSFUL in 3m 54s`) |
| Unit tests (`debug` + `release`) | **PASS** | **55/55 debug** passed, **55/55 release** passed (0 failed, 0 skipped, 0 errors) |
| Signed `app-release.aab` rebuild | **PASS** | `app/build/outputs/bundle/release/app-release.aab` (`11M`, modified `Dec 22 01:31`) includes local progress tracking, game reports, all-ages copy, and `VIBRATE` permission |
| `jarsigner -verify` & SHA-256 match | **PASS** | `jar verified.`; SHA-256 `E7:94:11:AC:C0:75:4A:F9:DA:7E:80:2F:F4:23:C2:37:78:FE:AC:71:F2:88:94:6D:87:91:28:8B:EA:A7:6F:29` matches upload keystore |
| `bundletool validate` | **PASS** | Exit code **`0`** (`bundletool 1.18.3`) |
| Bundle manifest permissions | **PASS** | `package="com.cogniapp"`, `versionCode="1"`, `versionName="1.0"`, `minSdkVersion="26"`, `targetSdkVersion="36"`, `RECORD_AUDIO` + `VIBRATE` present, **`INTERNET` absent** |
| Signed release test APK set (`.apks`) | **PASS** | `/tmp/cogniapp-release-test.apks` (`52M`, **87 split APKs**; temp password files auto-deleted) |
| `ios/` untouched & secret protection | **PASS** | Zero changes under `ios/`; zero `.jks`, `keystore.properties`, or `.apks` files tracked; Gradle/Kotlin versions unchanged |
| Physical Android device smoke-test | **PENDING** | Run checklist below on your connected device |

---

## 2. Unit Test Breakdown

| Suite | Debug | Release | Failed / Skipped |
|---|---:|---:|---:|
| `AccessibilityAndRotationTest` | 9 | 9 | 0 / 0 |
| `FruitDeckRepositoryTest` | 4 | 4 | 0 / 0 |
| `GameProgressStoreTest` | 4 | 4 | 0 / 0 |
| `PracticeDeckRepositoryTest` | 14 | 14 | 0 / 0 |
| `PracticeViewModelTest` | 24 | 24 | 0 / 0 |
| **Total** | **55** | **55** | **0 / 0** |

---

## 3. ADB Install & Physical-Device Smoke-Test Checklist

Connect your Android phone (or pair via Wireless Debugging), uninstall any debug-signed `com.cogniapp` build first (release uses your upload key), and install `/tmp/cogniapp-release-test.apks`:

```bash
export JAVA_HOME="/Users/prudhvi/dev/jdk/jdk-17.0.21.1+2/Contents/Home"
export ADB="/Users/prudhvi/Library/Android/sdk/platform-tools/adb"
"$ADB" devices -l
"$ADB" uninstall com.cogniapp   # only if replacing a debug-signed build
"$JAVA_HOME/bin/java" -jar ~/.local/share/bundletool/bundletool.jar install-apks --apks=/tmp/cogniapp-release-test.apks
"$ADB" shell am start -W -n com.cogniapp/.MainActivity
```

On the device, verify:
- [ ] Cold launch succeeds with edge-to-edge layout and no clipping.
- [ ] Home header displays **"Fun memory & clue game for all ages"** and **`Reports (0/10)`**.
- [ ] Deck cards display cleanly on phone width (`Not played yet` before first play).
- [ ] Complete a deck → Results screen shows **"New best score!"** and local-save confirmation.
- [ ] Return Home → Deck card shows **`• Done`**, check icon, and **`Last: X/Y • Best: Z`**; **`Reports (1/10)`** updates.
- [ ] Force-stop & relaunch app → completed deck, scores, and report **persist**.
- [ ] Replay the same deck → Results screen shows **`Played again! Last score: ...`** or updated **`New best score!`**.
- [ ] Open **Reports → Clear Progress → Cancel** (keeps data), then **Clear Progress → Clear** (resets everything cleanly).
- [ ] **Speak** button: test **Deny** (calm fallback message), then **Allow** (voice recognition works).
- [ ] **Read Aloud** / **Auto-Read Clues** (TTS) and **Haptics & Feedback Sounds** (chime + vibration) work cleanly.
- [ ] Toggle **Light / Dark Mode** — verify high contrast across Home, Game, Results, Privacy dialog, and Reports dialog.
- [ ] Test optional **15-Second Timer** (on, pause, resume, off) and system **Back** navigation.
