# CogniApp — Final Pre-Publish Audit Report

**Audit Date:** December 22, 2026  
**Branch:** `play-store-release`  
**Application ID:** `com.cogniapp` (`versionCode = 1`, `versionName = "1.0"`)  
**Toolchain:** `AGP 8.10.0`, `Gradle 8.11.1`, `Kotlin 2.1.10`, `Compose 2.1.10`, `JDK 17.0.21.1+2`, `compileSdk`/`targetSdk = 36`, `minSdk = 26`

> **Security Note:** No keystore passwords, alias passwords, or `keystore.properties` contents are included in this report.

---

## 1. Final Audit Summary

| Check | Status | Evidence / Details |
|---|---|---|
| Neo-Brutalist theme & `8.dp`/`6.dp` corners | **PASS** | Light (`#FFF8E7` cream, `#FFD23F` yellow, `#D7F9E9` mint, `#FFE1D6` coral, `#FFD6DC` danger, `#141414` ink) + Dark (`#121212`, `#1E1E1E`, `#F4F1EA`); zero `RectangleShape` usages/imports left |
| Privacy Policy dialog overhaul | **PASS** | 5 scannable `8.dp` Brutalist mini-cards with icons & bold headings + pinned `Close` |
| Cold-start splash animation | **PASS** | `BrutalistSplashOverlay.kt` + `values`/`values-night` launch themes; ~850 ms spring snap, tap-to-skip, reduced-motion safe, `rememberSaveable` (no rotation loop) |
| `LATEST` + `BEST` report pruning & review | **PASS** | Per-deck pruning & deduplication in `GameProgressStore.kt`; full per-card `DeckReportDetailDialog` with `BackHandler` returning to Reports |
| All-ages copy & `privacy-policy.md` sync | **PASS** | Updated for all ages (no age limit, no medical claims), local `latest` + `best` storage, optional `RECORD_AUDIO` on **Speak**, zero `INTERNET` |
| `assembleDebug` | **PASS** | Clean build succeeded (`BUILD SUCCESSFUL in 4m 35s`) |
| `lintDebug` | **PASS** | **0 errors, 14 warnings** |
| Unit tests (`debug` + `release`) | **PASS** | **57/57 debug**, **57/57 release** (0 failed, 0 skipped, 0 errors) |
| Signed `app-release.aab` | **PASS** | `app/build/outputs/bundle/release/app-release.aab` (`11M`, modified `Dec 22 03:22`) |
| `jarsigner -verify` & SHA-256 | **PASS** | `jar verified.`; SHA-256 `E7:94:11:AC:C0:75:4A:F9:DA:7E:80:2F:F4:23:C2:37:78:FE:AC:71:F2:88:94:6D:87:91:28:8B:EA:A7:6F:29` matches `~/.android/cogniapp-upload-key.jks` |
| `bundletool validate` & manifest | **PASS** | Exit code **`0`**; `com.cogniapp`, `versionCode=1`, `versionName=1.0`, `minSdk=26`, `targetSdk=36`, `RECORD_AUDIO` + `VIBRATE`, **`INTERNET` absent** |
| `/tmp/cogniapp-release-test.apks` | **PASS** | Regenerated (`52M`; temp password files auto-deleted) |
| Git secret hygiene | **PASS** | Zero `.jks`, `.keystore`, `keystore.properties`, `local.properties`, or `.apks` files staged or untracked in repo |
| `ios/` untouched during this audit | **PASS*** | Zero iOS edits made during this final audit (*note: `ios/` carries the intentional Neo-Brutalist & progress-store parity port completed in the immediately preceding task*) |
| Play Console manual prerequisites | **PENDING** | Hosted HTTPS Privacy Policy URL, 512×512 icon, 1024×500 feature graphic, screenshots, Data Safety / IARC / Target Audience / Ads / Health declarations, closed testing (if personal account created after Nov 13, 2023), and keystore backup |

---

## 2. Exact Unit Test Counts

| Suite | Debug | Release | Failed / Skipped |
|---|---:|---:|---:|
| `AccessibilityAndRotationTest` | 9 | 9 | 0 / 0 |
| `FruitDeckRepositoryTest` | 4 | 4 | 0 / 0 |
| `GameProgressStoreTest` | 6 | 6 | 0 / 0 |
| `PracticeDeckRepositoryTest` | 14 | 14 | 0 / 0 |
| `PracticeViewModelTest` | 24 | 24 | 0 / 0 |
| **Total** | **57** | **57** | **0 / 0** |

---

## 3. Safe Git Commands (Review Before Running — Not Executed Automatically)

```bash
# 1. Verify branch and confirm no secret files are included
git branch --show-current
git status --short

# 2. Stage Android, docs, privacy, and (optionally) iOS parity changes
git add .gitignore README.md architecture.md prd.md privacy-policy.md \
  build.gradle.kts gradle/wrapper/gradle-wrapper.properties \
  .github/workflows/build-ios-ipa.yml keystore.properties.example \
  app/ docs/

# Optionally include the iOS parity port from the previous task:
# git add ios/

# 3. Double-check staged files contain NO secrets
git diff --cached --stat

# 4. Commit on play-store-release (never push straight to main)
git commit -m "Prepare CogniApp v1.0 for Google Play release (Neo-Brutalist UI, splash, latest/best reports)"

# 5. Push branch for review
git push -u origin play-store-release
```

---

## 4. Remaining Manual Play Console Steps

See `docs/PLAY_STORE_READY_CHECKLIST.md` for full drafts and declaration answers:
1. Back up `~/.android/cogniapp-upload-key.jks` and `keystore.properties` in a secure password manager.
2. Host `privacy-policy.md` at a public HTTPS URL.
3. Upload Play Store graphics (512×512 PNG icon, 1024×500 feature graphic, phone screenshots).
4. Complete Play Console declarations (Data Safety, Content Rating, Target Audience, Ads, App Access, Health Apps).
5. Upload `app/build/outputs/bundle/release/app-release.aab` to Internal / Closed Testing first, then Production.
