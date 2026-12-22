# CogniApp — Release Signing & AAB Report

**Date:** December 22, 2026  
**Branch:** `play-store-release`  
**Application ID:** `com.cogniapp`

> **Security Note:** This report contains **no passwords, keys, or secret credentials**. Only public certificate metadata and file paths are recorded.

---

## 1. Summary Status

| Item | Status |
|---|---|
| Upload keystore generated | **PASS** |
| Release signing configured (`keystore.properties` + env var fallback) | **PASS** |
| Signed release AAB generated (`bundleRelease`) | **PASS** |
| AAB signature verified (`jarsigner` + SHA-256 match) | **PASS** |
| Release metadata verified (merged manifest) | **PASS** |
| `bundletool` validation | **PENDING** (`bundletool` not installed on this MacBook) |
| Unit tests (debug & release) | **PASS** (51/51 debug, 51/51 release) |
| Git & secret-protection checks | **PASS** |
| Ready for Google Play upload / submission | **PENDING** (manual Play Console tasks & release device test remain) |

---

## 2. Upload Keystore Details

- **Location (outside repo):** `/Users/prudhvi/.android/cogniapp-upload-key.jks` (`chmod 600`)
- **Directory permissions:** `/Users/prudhvi/.android/` (`chmod 700`)
- **Format:** JKS *(generated with CSPRNG password; never printed or logged)*
- **Alias:** `cogniapp-upload`
- **Owner / Issuer:** `CN=CogniApp, O=CogniApp, C=US`
- **Algorithm:** `2048-bit RSA key` (`SHA256withRSA`)
- **Validity:** `Tue Dec 22 00:59:52 IST 2026` until `Sat May 09 00:59:52 IST 2054` (10,000 days)
- **Certificate SHA-256 Fingerprint:**
  `E7:94:11:AC:C0:75:4A:F9:DA:7E:80:2F:F4:23:C2:37:78:FE:AC:71:F2:88:94:6D:87:91:28:8B:EA:A7:6F:29`

> **Important Backup Reminder:** Back up **both** `/Users/prudhvi/.android/cogniapp-upload-key.jks` and your untracked `keystore.properties` into a secure password manager or encrypted offline backup. Losing the upload key requires requesting a reset in Google Play Console.

---

## 3. Gradle Signing Configuration

- **Credentials file:** `keystore.properties` (project root, `chmod 600`, Git-ignored)
- **`app/build.gradle.kts`:** Already configured to load `COGNIAPP_*` environment variables first, then `keystore.properties` (`storeFile`, `storePassword`, `keyAlias`, `keyPassword`). No edits to `app/build.gradle.kts` were required.
- **Debug signing:** Unchanged (uses `~/.android/debug.keystore`).
- **Release build settings:**
  - `isDebuggable = false`
  - `isMinifyEnabled = false` *(baseline release build)*
  - `isShrinkResources = false` *(baseline release build)*
  - `applicationId = "com.cogniapp"`, `versionCode = 1`, `versionName = "1.0"`
  - `minSdk = 26`, `targetSdk = 36`, `compileSdk = 36`

---

## 4. Release Build & Artifact

Command:
```bash
./gradlew clean bundleRelease test --no-daemon
```
- **Result:** **PASS** (`BUILD SUCCESSFUL in 5m 37s`; 80/80 tasks executed, including `:app:lintVitalRelease`, `:app:packageReleaseBundle`, `:app:signReleaseBundle`, `:app:bundleRelease`)
- **AAB Path:** `app/build/outputs/bundle/release/app-release.aab`
- **AAB Size:** `11M`

---

## 5. AAB Metadata & Signature Verification

### Signature Verification (`jarsigner` + `keytool -printcert`)
- **`jarsigner -verify`:** **`jar verified.`** *(standard self-signed certificate PKIX notice only)*
- **AAB Certificate Owner / Issuer:** `CN=CogniApp, O=CogniApp, C=US`
- **AAB Certificate SHA-256:**
  `E7:94:11:AC:C0:75:4A:F9:DA:7E:80:2F:F4:23:C2:37:78:FE:AC:71:F2:88:94:6D:87:91:28:8B:EA:A7:6F:29`
- **Matches generated upload keystore:** **YES (exact match)**

### Release Metadata (from `app/build/intermediates/merged_manifest/release/processReleaseMainManifest/AndroidManifest.xml`)
- **Package / Application ID:** `com.cogniapp`
- **Version Code:** `1`
- **Version Name:** `1.0`
- **Min SDK:** `26`
- **Target SDK:** `36`
- **Permissions:** `android.permission.RECORD_AUDIO`, `com.cogniapp.DYNAMIC_RECEIVER_NOT_EXPORTED_PERMISSION` *(no `INTERNET` permission)*
- **`allowBackup`:** `true` (scoped via `backup_rules.xml` & `data_extraction_rules.xml`)
- **`usesCleartextTraffic`:** `false`

> **Note:** `bundletool` is not installed on this MacBook, so standalone `bundletool dump manifest` / `build-apks` verification was not executed.

---

## 6. Unit Test Results

| Variant | Suite | Passed | Failed | Skipped | Errors |
|---|---|---:|---:|---:|---:|
| Debug | `AccessibilityAndRotationTest` | 9 | 0 | 0 | 0 |
| Debug | `FruitDeckRepositoryTest` | 4 | 0 | 0 | 0 |
| Debug | `PracticeDeckRepositoryTest` | 14 | 0 | 0 | 0 |
| Debug | `PracticeViewModelTest` | 24 | 0 | 0 | 0 |
| **Debug Total** | | **51** | **0** | **0** | **0** |
| Release | `AccessibilityAndRotationTest` | 9 | 0 | 0 | 0 |
| Release | `FruitDeckRepositoryTest` | 4 | 0 | 0 | 0 |
| Release | `PracticeDeckRepositoryTest` | 14 | 0 | 0 | 0 |
| Release | `PracticeViewModelTest` | 24 | 0 | 0 | 0 |
| **Release Total** | | **51** | **0** | **0** | **0** |

---

## 7. Git & Secret-Protection Checks

- **Keystore outside repo:** **PASS** (`/Users/prudhvi/.android/cogniapp-upload-key.jks`)
- **`keystore.properties` Git-ignored:** **PASS** (`.gitignore:9:keystore.properties`)
- **`*.jks` / `*.keystore` Git-ignored:** **PASS**
- **No secrets in tracked files or `git diff`:** **PASS**
- **No commits, pushes, resets, or stashes performed:** **PASS**
- **iOS project untouched:** **PASS**

---

## 8. Remaining Google Play Submission Requirements

1. **Back up the upload keystore & credentials** (`~/.android/cogniapp-upload-key.jks` + `keystore.properties`) into a secure password manager.
2. **Optional `bundletool` check:** Install `bundletool` or upload the AAB to Google Play **Internal Testing** track to verify generated device APKs.
3. **Device smoke-test on release build** (Play Internal Testing or signed release APK): verify launch, deck selection, typing, mic deny/grant, SpeechRecognizer, TextToSpeech, timer pause/resume, dark/light mode, and lifecycle.
4. **Decide on R8/minification:** Currently `isMinifyEnabled = false` and `isShrinkResources = false` for the baseline release build. If enabling later, rebuild and re-test thoroughly on device.
5. **Play Console prerequisites:** Verify `com.cogniapp` availability, host `privacy-policy.md` at a public HTTPS URL, upload 512×512 PNG icon + 1024×500 feature graphic + screenshots, and complete Data Safety, IARC Content Rating, Target Audience, Health Apps, App Access, Ads declarations (plus 12 testers × 14 days closed testing if using a personal developer account created after Nov 13, 2023).
6. **Commit your changes on `play-store-release`** when ready (do not push to `main`).
