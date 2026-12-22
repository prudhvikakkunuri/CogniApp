# CogniApp — `bundletool` Validation & APK Set Report

**Date:** December 22, 2026  
**Branch:** `play-store-release`  
**AAB:** `app/build/outputs/bundle/release/app-release.aab` (`11M`, modified `Dec 22 01:05:51 2026`)

> **Security Note:** No keystore passwords, alias passwords, or `keystore.properties` contents are included in this report.

---

## 1. Environment & `bundletool` Details

- **macOS / Arch:** `macOS 15.8.4` (`x86_64`)
- **JDK:** Eclipse Temurin `17.0.21.1+2` (`/Users/prudhvi/dev/jdk/jdk-17.0.21.1+2/Contents/Home`)
- **Homebrew:** Not installed (`brew not found`)
- **`bundletool` Version:** `1.18.3`
- **Installation Source:** Official GitHub release (`https://github.com/google/bundletool/releases/download/1.18.3/bundletool-all-1.18.3.jar`)
- **Installed Location (outside repo):** `/Users/prudhvi/.local/share/bundletool/bundletool.jar` (`31M`)
- **Signing Files Permissions:**
  - `keystore.properties`: `600` (Git-ignored)
  - `/Users/prudhvi/.android/cogniapp-upload-key.jks`: `600` (outside repository)

---

## 2. Commands Executed (Sensitive Values Redacted)

```bash
java -jar ~/.local/share/bundletool/bundletool.jar version
java -jar ~/.local/share/bundletool/bundletool.jar validate --bundle=app/build/outputs/bundle/release/app-release.aab
java -jar ~/.local/share/bundletool/bundletool.jar dump manifest --bundle=app/build/outputs/bundle/release/app-release.aab
java -jar ~/.local/share/bundletool/bundletool.jar dump config --bundle=app/build/outputs/bundle/release/app-release.aab
java -jar ~/.local/share/bundletool/bundletool.jar build-apks \
  --bundle=app/build/outputs/bundle/release/app-release.aab \
  --output=/tmp/cogniapp-test.apks \
  --ks=/Users/prudhvi/.android/cogniapp-upload-key.jks \
  --ks-pass=file:<REDACTED_TEMP_FILE> \
  --ks-key-alias=cogniapp-upload \
  --key-pass=file:<REDACTED_TEMP_FILE>
```
*(Temporary `chmod 600` password files under `/tmp/` were automatically removed on script exit via `trap`.)*

---

## 3. Validation Summary

| Check | Status | Evidence |
|---|---|---|
| `bundletool` installation | **PASS** | `bundletool 1.18.3` at `~/.local/share/bundletool/bundletool.jar` (`31M`) |
| AAB structural validation | **PASS** | `bundletool validate` exited with code `0`, no structural errors |
| Package ID | **PASS** | `package="com.cogniapp"` |
| `versionCode` | **PASS** | `android:versionCode="1"` |
| `versionName` | **PASS** | `android:versionName="1.0"` |
| `minSdkVersion` | **PASS** | `android:minSdkVersion="26"` |
| `targetSdkVersion` | **PASS** | `android:targetSdkVersion="36"` (`compileSdkVersion="36"`) |
| `RECORD_AUDIO` permission | **PASS** | Present (`android.hardware.microphone` `required="false"`) |
| `INTERNET` permission absent | **PASS** | Verified absent from bundle manifest |
| Bundle config / 16 KB alignment | **PASS** | `uncompressNativeLibraries.alignment: "PAGE_ALIGNMENT_16K"`, `storeArchive.enabled: true` |
| APK set (`.apks`) generation | **PASS** | `/tmp/cogniapp-test.apks` (`52M`, **87 split APKs** + `toc.pb`) |
| Git secret protection check | **PASS** | No `.jks`, `keystore.properties`, or `.apks` files staged or untracked in repo |

---

## 4. Notable Manifest & Config Details

- **`<queries>`:** `android.speech.RecognitionService` and `android.intent.action.TTS_SERVICE` both present.
- **Application flags:** `allowBackup="true"`, `dataExtractionRules="@xml/data_extraction_rules"`, `fullBackupContent="@xml/backup_rules"`, `usesCleartextTraffic="false"`, `extractNativeLibs="false"`.
- **Launcher activity:** `com.cogniapp.MainActivity` (`exported="true"`).
- **Split APK breakdown:** `base-master.apk` (~11.7 MB), `base-master_2.apk` (~41.6 MB), ABI splits (`arm64-v8a`, `armeabi-v7a`, `x86`, `x86_64`), density splits (`ldpi`–`xxxhdpi`, `tvdpi`), and language splits.

---

## 5. Warnings / Observations

- **No structural errors or manifest warnings** reported by `bundletool`.
- **`base-master_2.apk` size (~41.6 MB):** Because `isMinifyEnabled = false` and `isShrinkResources = false` (plus uncompressed `res/raw/ambient_calm_loop.wav` included in `uncompressedGlob` for `**.wav`), the uncompressed master split is larger than necessary. When you later verify R8/minification and decide whether to remove the unused Android copy of `ambient_calm_loop.wav`, the download size will drop substantially.
- **Installing on a physical device later:** Connect your phone via ADB and run:
  ```bash
  java -jar ~/.local/share/bundletool/bundletool.jar install-apks --apks=/tmp/cogniapp-test.apks
  ```
