# CogniApp — Physical Device Smoke-Test Report

**Date:** December 22, 2026  
**Branch:** `play-store-release`  
**Device:** Realme `RMX3997` (`RMX3997IN`, Wireless Debugging `adb-99LB8DZP45JFN7FM-jzvLfF._adb-tls-connect._tcp`)  
**APK Set:** `/tmp/cogniapp-release-test.apks` (`52M`, signed with upload key `cogniapp-upload`)

---

## 1. Execution Status

| Check | Status | Evidence / Details |
|---|---|---|
| `/tmp/cogniapp-release-test.apks` present | **PASS** | Exists, `52M` |
| ADB device connected | **PASS** | `RMX3997` paired & connected over Wireless Debugging |
| `bundletool install-apks` | **PASS** | Installed signed release split APKs cleanly |
| Installed package metadata | **PASS** | `versionCode=1`, `versionName=1.0`, `minSdk=26`, `targetSdk=36` |
| Release flags (non-debuggable) | **PASS** | `flags=[ HAS_CODE ALLOW_CLEAR_USER_DATA ALLOW_BACKUP ]` (**no** `DEBUGGABLE`) |
| Permissions verified | **PASS** | `android.permission.VIBRATE` (`granted=true`), `android.permission.RECORD_AUDIO` (not auto-granted), **zero `INTERNET`** |
| Cold launch (`am start -W`) | **PASS** | `Status: ok`, `LaunchState: COLD`, `TotalTime: 626 ms`, `WaitTime: 742 ms` |
| Process stability & `logcat` | **PASS** | PID `16987` stayed running after 10s+; **0** `AndroidRuntime:E` fatal exceptions or `CogniApp` errors |
| Manual tap-through smoke test | **PENDING** | Complete checklist below on phone |

---

## 2. Manual Tap-Through Smoke-Test Checklist

- [ ] **All-ages copy:** Home header shows *"Fun memory & clue game for all ages"*; no Alzheimer's-only wording in UI or in-app privacy dialog.
- [ ] **Deck completion badge & scores:** Finish 1 deck → Home card shows **`• Done`** + checkmark and **`Last: X/Y • Best: Z`**.
- [ ] **Local persistence:** Force-close and reopen app → completed deck, scores, and `Reports (1/10)` persist.
- [ ] **Reports dialog:** Open **`Reports (X/10)`** → verify summary stats, recent history list, and **`Clear Progress`** confirmation dialog (test Cancel and Clear).
- [ ] **Features:** Read Aloud (TTS), Microphone (`Speak` — test Deny then Allow), optional 15s timer (on/pause/resume/off), haptics & chime, and Light/Dark mode contrast.
