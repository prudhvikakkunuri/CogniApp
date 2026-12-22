# CogniApp — iOS Neo-Brutalist & Progress Tracking Parity Report

**Date:** December 22, 2026  
**Branch:** `play-store-release`  
**Scope:** `ios/CogniApp/` only (zero Android code, Gradle, Manifest, or App Store signing changes)

---

## 1. New & Modified Swift Files

### Created
- `ios/CogniApp/CogniApp/Theme/BrutalistModifiers.swift`
- `ios/CogniApp/CogniApp/Data/GameProgressStore.swift`
- `ios/CogniApp/CogniApp/Views/BrutalistSplashView.swift`
- `ios/CogniApp/CogniApp/Views/ReportsAndPrivacyViews.swift`

### Modified
- `ios/CogniApp/CogniApp/Theme/CogniColors.swift`
- `ios/CogniApp/CogniApp/App/CogniAppApp.swift`
- `ios/CogniApp/CogniApp/ViewModels/PracticeViewModel.swift`
- `ios/CogniApp/CogniApp/Views/HomeScreen.swift`
- `ios/CogniApp/CogniApp/Views/GameScreen.swift`
- `ios/CogniApp/CogniApp/Views/ResultsView.swift`
- `ios/CogniApp/CogniApp.xcodeproj/project.pbxproj`

*(Preserved untouched: `CogniVoice.swift`, `CogniTtsController.swift`, `SpeechRecognizerManager.swift`, `ExportOptions.plist`, signing settings.)*

---

## 2. Screen-by-Screen Parity Verification

| Item | Status | Details |
|---|---|---|
| Global Neo-Brutalist palette (`CogniColors.swift`) | **PASS** | Light (`#FFF8E7`, `#FFD23F`, `#D7F9E9`, `#FFE1D6`, `#FFD6DC`, `#141414`) + Dark (`#121212`, `#1E1E1E`, `#F4F1EA`, `#153A2B`, `#44231B`, `#4A1D24`) |
| `8pt` / `6pt` Brutalist modifiers (`BrutalistModifiers.swift`) | **PASS** | `brutalistFrame(...)` + `BrutalistBadge` with `2–2.5pt` borders and `3–4pt` hard offset shadows |
| Launch splash (`BrutalistSplashView.swift`) | **PASS** | ~850 ms spring snap, framed icon, `CogniApp` wordmark, `"FUN MEMORY & CLUE GAME"` badge, tap-to-skip, respects `UIAccessibility.isReduceMotionEnabled` |
| Local progress store (`GameProgressStore.swift`) | **PASS** | `UserDefaults` + `Codable` JSON; per-deck `LATEST` + `BEST` pruning & deduplication + per-card `cardReports` (capped at 20) |
| Duplicate-save guard (`PracticeViewModel.swift`) | **PASS** | `currentSessionSaved` prevents duplicate writes |
| `HomeScreen.swift` | **PASS** | Brutalist header, Dark/Light toggle, `REPORTS (X/10)`, Mint completed cards + `✓ DONE` + `Last/Best`, Coral selected deck, Preferences card, Bold Yellow `Play` CTA, Privacy link |
| `GameScreen.swift` | **PASS** | 2-row non-wrapping control strip (`Timer` / `Read Aloud` / full `"Sound"` + conditional `Pause`/`Timer Off`), Brutalist clue card & pinned CTA |
| `ProgressReportsView` & `DeckReportDetailView` | **PASS** | Summary tiles, `LATEST`/`BEST` badges, `Clear Progress` confirmation, per-card Mint/Coral-Red breakdown, `Play Again`, `Back to Reports` |
| `PrivacyPolicyView` | **PASS** | 5 scannable Brutalist mini-cards with icons + pinned `Close` button |
| `ResultsView.swift` & all-ages copy | **PASS** | Score comparison banner, all-ages fun-game wording, zero medical claims |
| `project.pbxproj` target membership | **PASS** | All 4 new `.swift` files explicitly added to `CogniApp` target `Sources` build phase |
| `xcodebuild` simulator build | **PENDING** | Full `Xcode.app` is not installed on this MacBook (Command Line Tools only) — run via `.github/workflows/build-ios-ipa.yml` on `macos-15` |
| Android & App Store signing untouched | **PASS** | Zero Android edits in this task; zero signing/provisioning changes |
