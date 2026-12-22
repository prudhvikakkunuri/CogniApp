# CogniApp — Post-macOS-Reinstallation Release Readiness Audit

**Audit Date:** December 21, 2026  
**Repository Branch:** `play-store-release`  
**Verdict:** **B — Debug build successful, but production release still has blockers.**

All findings below were verified directly against the current filesystem and live command outputs. No source files were modified, no Git actions were committed/reset/pushed, and no signing keys were generated.

---

## Status Legend
- **PASS** — Verified successfully from current evidence.
- **FAIL** — An actual error or issue was found.
- **NOT VERIFIED** — Cannot establish the result in the current environment.
- **PENDING** — Requires a manual action or external dependency.

---

## 1. MacBook Environment Verification

| Check | Result | Evidence / Notes |
|---|---|---|
| Architecture | **PASS** | `x86_64` (Intel) |
| macOS version | **PASS** | `macOS 15.8.4` (`BuildVersion: 24H326`) |
| JDK 17 installed & system `java` | **PASS** | Eclipse Temurin `17.0.21.1+2` at `/Users/prudhvi/dev/jdk/jdk-17.0.21.1+2/Contents/Home`; both `$JAVA_HOME/bin/java -version` and `java -version` return `17.0.21.1` |
| Gradle wrapper | **PASS** | `./gradlew --version` reports `Gradle 8.11.1`, Launcher/Daemon JVM `17.0.21.1` |
| `ANDROID_HOME` / `ANDROID_SDK_ROOT` in shell | **PENDING** | Both are unset in the default shell environment (not exported in shell startup files); builds succeed via `local.properties` or per-command `ANDROID_HOME` |
| `local.properties` SDK path | **PASS** | Contains `sdk.dir=/Users/prudhvi/Library/Android/sdk` (valid directory) |
| `local.properties` Git-ignored | **PASS** | Verified via `git check-ignore -v local.properties` (`.gitignore:8`) |
| SDK Command-line Tools | **PASS** | Installed at `/Users/prudhvi/Library/Android/sdk/cmdline-tools/latest` |
| Android SDK Platform 36 | **PASS** | `platforms;android-36` (revision `2`) |
| Android Build-Tools 36 | **PASS** | `build-tools;36.0.0` (plus `build-tools;35.0.0` auto-installed by AGP 8.10.0) |
| Android Platform Tools | **PASS** | `platform-tools` (`37.0.3`) |
| Android SDK licenses | **PASS** | 8 license files present under `/Users/prudhvi/Library/Android/sdk/licenses/` |
| `bundletool` installed | **NOT VERIFIED** | `bundletool not found` (optional; not required for Gradle builds) |

---

## 2. Git Branch and Repository Status

| Check | Result | Evidence / Notes |
|---|---|---|
| `play-store-release` branch exists | **PASS** | Present in `.git/refs/heads/` alongside `main` |
| Currently on `play-store-release` | **PASS** | `git status` confirms `On branch play-store-release` |
| `git` CLI working | **PASS** | Functional (Xcode CLT restored/available) |
| Working-tree cleanliness | **PENDING** | 14 tracked modified files + 7 untracked paths (all Play Store prep changes remain intact and uncommitted) |
| iOS files preserved | **PASS** | No iOS source files modified. `.github/workflows/build-ios-ipa.yml` has a 1-line diff bumping the Android CI job from `platforms;android-34` / `build-tools;34.0.0` to `platforms;android-36` / `build-tools;36.0.0` |

**Modified tracked files (14):** `.github/workflows/build-ios-ipa.yml`, `.gitignore`, `README.md`, `app/build.gradle.kts`, `app/src/main/AndroidManifest.xml`, `app/src/main/java/com/cogniapp/MainActivity.kt`, `app/src/main/java/com/cogniapp/ui/screens/GameScreen.kt`, `app/src/main/java/com/cogniapp/ui/screens/HomeScreen.kt`, `app/src/main/java/com/cogniapp/ui/theme/Theme.kt`, `app/src/main/res/mipmap-anydpi-v26/ic_launcher.xml`, `app/src/main/res/mipmap-anydpi-v26/ic_launcher_round.xml`, `architecture.md`, `build.gradle.kts`, `gradle/wrapper/gradle-wrapper.properties`.

**Untracked files/directories (7):** `app/proguard-rules.pro`, `app/src/main/res/drawable/ic_launcher_monochrome.xml`, `app/src/main/res/values/`, `app/src/main/res/xml/`, `docs/`, `keystore.properties.example`, `privacy-policy.md`.

---

## 3. Expected Files Checklist

| File | Status | Size |
|---|---|---:|
| `app/build.gradle.kts` | **PASS** (Found) | 3,976 bytes |
| `build.gradle.kts` | **PASS** (Found) | 318 bytes |
| `gradle/wrapper/gradle-wrapper.properties` | **PASS** (Found) | 253 bytes |
| `gradle.properties` | **PASS** (Found) | 103 bytes |
| `local.properties` | **PASS** (Found) | 43 bytes |
| `.gitignore` | **PASS** (Found) | 464 bytes |
| `app/src/main/AndroidManifest.xml` | **PASS** (Found) | 1,496 bytes |
| `app/proguard-rules.pro` | **PASS** (Found) | 664 bytes |
| `app/src/main/res/values/strings.xml` | **PASS** (Found) | 110 bytes |
| `app/src/main/res/xml/backup_rules.xml` | **PASS** (Found) | 413 bytes |
| `app/src/main/res/xml/data_extraction_rules.xml` | **PASS** (Found) | 567 bytes |
| `privacy-policy.md` | **PASS** (Found) | 4,182 bytes |
| `docs/GOOGLE_PLAY_RELEASE_CHECKLIST.md` | **PASS** (Found) | 8,909 bytes |
| `keystore.properties.example` | **PASS** (Found) | 522 bytes |
| `app/src/main/res/drawable/ic_launcher_monochrome.xml` | **PASS** (Found) | 1,091 bytes |
| `keystore.properties` | **PENDING** (Missing — expected, untracked secret file) | — |

---

## 4. Android Toolchain Versions

| Component | Version | Status |
|---|---|---|
| Android Gradle Plugin | `8.10.0` | **PASS** (supports API 36) |
| Gradle Wrapper | `8.11.1` | **PASS** (satisfies AGP 8.10 requirement) |
| Kotlin Gradle Plugin | `2.1.10` | **PASS** |
| Compose Compiler Plugin | `2.1.10` | **PASS** |
| Compose BOM | `2025.02.00` | **PASS** |
| Java compatibility | `17` | **PASS** |
| JDK installed | Temurin `17.0.21.1+2` | **PASS** |

---

## 5. Gradle Configuration Findings

| Setting | Value | Status |
|---|---|---|
| `applicationId` | `com.cogniapp` | **PASS** |
| `namespace` | `com.cogniapp` | **PASS** |
| `compileSdk` | `36` | **PASS** (meets 2026 Play Store requirement) |
| `targetSdk` | `36` | **PASS** (meets 2026 Play Store requirement) |
| `minSdk` | `26` | **PASS** |
| `versionCode` | `1` | **PASS** |
| `versionName` | `1.0` | **PASS** |
| `release.isDebuggable` | `false` | **PASS** |
| `release.isMinifyEnabled` | `false` | **PENDING** (intentionally disabled for baseline verification; re-enable & re-test on device before final Play submission) |
| `release.isShrinkResources` | `false` | **PENDING** (paired with `isMinifyEnabled`) |
| `proguard-rules.pro` | Exists, keeps `SourceFile`/`LineNumberTable`, `ViewModel()` constructors, `RecognitionListener`, `UtteranceProgressListener` | **PASS** |
| Release signing config | Reads `COGNIAPP_*` env vars or untracked `keystore.properties`; omits signing config if absent | **PASS** |
| Keystore / secret files in repo | None found; `local.properties`, `keystore.properties`, `*.jks`, `*.keystore` are Git-ignored | **PASS** |
| `COGNIAPP_*` env vars currently set | None | **PENDING** |

---

## 6. Manifest and Permission Audit

| Check | Status | Notes |
|---|---|---|
| `RECORD_AUDIO` permission | **PASS** | Required for optional voice input; `android.hardware.microphone` marked `required="false"` |
| Runtime mic permission handling | **PASS** | Requested on Speak tap via `ActivityResultContracts.RequestPermission` in `GameScreen.kt`; graceful fallback message on denial |
| `<queries>` for `RecognitionService` | **PASS** | Declared in `AndroidManifest.xml` |
| `<queries>` for `TTS_SERVICE` | **PASS** | Declared in `AndroidManifest.xml` |
| `INTERNET` permission | **PASS** | Not declared in source or merged debug APK |
| Analytics / Ads / Crash SDKs | **PASS** | None found in `app/src/` or `app/build.gradle.kts` |
| App label | **PASS** | `@string/app_name` → `CogniApp` |
| Backup & data extraction rules | **PASS** | Explicitly scoped to `cogniapp_preferences.xml` (matches `SharedPreferencesVoiceStorage.PREFS_NAME`) |
| `usesCleartextTraffic` | **PASS** | `false` |
| Launcher activity & icons | **PASS** | `MainActivity` `exported="true"`; adaptive icons + `<monochrome>` layer present |
| Edge-to-edge (Android 15/16) | **PASS** | `enableEdgeToEdge()` in `MainActivity.kt`, system bar insets in `HomeScreen.kt`/`GameScreen.kt`, deprecated bar color APIs guarded on API 35+ in `Theme.kt` |
| `SpeechRecognizer` & `TextToSpeech` lifecycle | **PASS** | `SpeechRecognizer` destroyed in `DisposableEffect`; TTS stopped & timer paused in `onPause()`; audio & TTS released in `onDestroy()` |

---

## 7. Privacy and Play Store Readiness

| Item | Status | Notes |
|---|---|---|
| `privacy-policy.md` accuracy | **PASS** | Accurately discloses no developer data collection, no `INTERNET` permission, no ads/analytics, and delegates voice input disclosure to the OS `RecognitionService` |
| In-app privacy policy access | **PASS** | `PrivacyPolicyDialog` wired on `HomeScreen.kt` |
| No medical claims | **PASS** | Explicit disclaimer stating CogniApp does not diagnose, treat, prevent, or cure Alzheimer's or any medical condition |
| Contact info placeholder check | **PENDING** | No `example.com` or `YOUR_` placeholders found, but `privacy-policy.md` points to Play Store support contact / GitHub repo URL — verify you add a direct support email in Play Console |
| Public HTTPS Privacy Policy URL | **PENDING** | Must be hosted publicly before Play submission |
| Data Safety / Content Rating / App Access / Target Audience / Ads / Health Apps declarations | **PENDING** | Manual steps documented in `docs/GOOGLE_PLAY_RELEASE_CHECKLIST.md` |
| Store graphics (512×512 icon, 1024×500 feature graphic, screenshots) | **PENDING** | Not present in repository; must be exported/captured |

---

## 8. Fresh Build and Unit-Test Results

Executed: `./gradlew clean assembleDebug test` (with `JAVA_HOME=/Users/prudhvi/dev/jdk/jdk-17.0.21.1+2/Contents/Home` and `ANDROID_HOME=/Users/prudhvi/Library/Android/sdk`).

- **Result:** **PASS** (`BUILD SUCCESSFUL in 2m 36s`; 65 actionable tasks executed)
- **`bundleRelease`:** **PENDING** (intentionally skipped — no upload keystore or `COGNIAPP_*` credentials configured)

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

## 9. APK / AAB Artifact Verification

| Artifact | Path | Status | Details |
|---|---|---|---|
| Debug APK | `app/build/outputs/apk/debug/app-debug.apk` | **PASS** | `17M`, `package='com.cogniapp'`, `versionCode='1'`, `versionName='1.0'`, `minSdkVersion='26'`, `targetSdkVersion='36'`, `compileSdkVersion='36'`, v2 debug-signed (`CN=Android Debug`) |
| Release AAB | `app/build/outputs/bundle/release/app-release.aab` | **PENDING** | Does not exist yet (no upload keystore configured) |

---

## 10. Physical Device Testing Status

- **`adb devices -l`:** Empty at audit time (no device or emulator currently connected).
- **Automated coverage gaps:** Unit tests cover `PracticeViewModel`, repositories, accessibility label/touch-target invariants, timer countdown/pause/resume, and simulated rotation state preservation. There are currently **no** Compose UI instrumentation tests (`androidTest`) verifying real `SpeechRecognizer`, `TextToSpeech`, microphone permission dialogs, or activity lifecycle on hardware.
- **Manual device testing status:** **NOT VERIFIED / PENDING** for the current fresh build (all 12 manual feature checks: launch, navigation, practice sessions, timers, mic permissions, speech recognition, TTS, dark/light theme, saved preferences, rotation/lifecycle, background/resume, and R8-minified release build).

---

## 11. Blockers Preventing Play Store Submission

1. **Upload keystore & signed AAB missing** (`keystore.properties` and `COGNIAPP_*` env vars not configured).
2. **Release minification (`isMinifyEnabled` / `isShrinkResources`) still disabled** — must be re-enabled and verified on a physical device before final submission.
3. **Uncommitted changes on `play-store-release`** (14 modified files, 7 untracked paths).
4. **Play Console prerequisites incomplete** — hosted Privacy Policy HTTPS URL, 512×512 icon, 1024×500 feature graphic, phone/tablet screenshots, and Play Console declarations (Data Safety, IARC, Target Audience, Health Apps, App Access, Ads).
5. **No current physical device smoke-test on the final signed release build** (including mic deny/grant, speech recognition, TTS, and lifecycle).

---

## 12. Exact Manual Actions Required Next

1. Review `git status` and commit your changes on `play-store-release` when satisfied (do not push to `main`).
2. Generate your production upload keystore locally (never commit it) and back it up securely:
   ```bash
   keytool -genkeypair -v \
     -keystore "$HOME/cogniapp-upload.jks" \
     -alias cogniapp-upload \
     -keyalg RSA -keysize 2048 -validity 10000
   ```
3. Configure signing credentials via untracked `keystore.properties` or `COGNIAPP_*` environment variables, then run:
   ```bash
   ./gradlew bundleRelease
   jarsigner -verify -verbose -certs app/build/outputs/bundle/release/app-release.aab
   ```
4. Re-enable `isMinifyEnabled = true` and `isShrinkResources = true` in `app/build.gradle.kts`, rebuild `bundleRelease`, and verify on a real Android device (especially SpeechRecognizer, TTS, mic permission denial/grant, timer, dark/light mode, and back navigation).
5. Complete all manual Google Play Console items listed in `docs/GOOGLE_PLAY_RELEASE_CHECKLIST.md` (including hosted Privacy Policy URL, graphics, screenshots, declarations, and 12 testers × 14 days closed testing if required for a personal developer account).

---

## Final Verdict

**B — Debug build successful, but production release still has blockers.**
