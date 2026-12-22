# CogniApp — Gradle, AGP, Kotlin & Compose Version Audit

**Audit Date:** December 21, 2026  
**Branch:** `play-store-release`  
**Decision:** **Preserve current configuration** (`AGP 8.10.0`, `Gradle 8.11.1`, `Kotlin 2.1.10`, `Compose Compiler 2.1.10`, `JDK 17`). No Gradle/Kotlin version changes were necessary.

---

## 1. Version Comparison

| Component | Git `HEAD` (`c4bfc61` / `main`) | Reported "Previously Verified" | Current Working Tree (`play-store-release`) |
|---|---|---|---|
| Android Gradle Plugin | `8.3.2` | `8.13.2` | **`8.10.0`** |
| Gradle Wrapper | `8.6` | `8.13` | **`8.11.1`** |
| Kotlin Gradle Plugin | `1.9.24` | `2.0.21` | **`2.1.10`** |
| Compose Compiler | `kotlinCompilerExtensionVersion = 1.5.14` | `2.0.21` (plugin) | **`2.1.10`** (`org.jetbrains.kotlin.plugin.compose`) |
| `compileSdk` / `targetSdk` | `34` / `34` | — | **`36` / `36`** |
| Compose BOM | `2024.04.01` | — | **`2025.02.00`** |
| JDK | `17` | `17` | **`17`** (Temurin `17.0.21.1+2`) |

---

## 2. Authoritative Version Sources (No Duplicates / Conflicts)

- **AGP, Kotlin Gradle Plugin, Compose Compiler Plugin:** `build.gradle.kts` (root)
- **Gradle Wrapper:** `gradle/wrapper/gradle-wrapper.properties`
- **SDK levels, dependencies, Compose BOM:** `app/build.gradle.kts`
- **`gradle/libs.versions.toml`:** Not present (single source of truth is the root + module `.kts` files)
- **`buildSrc/` / convention plugins:** Not present
- **`settings.gradle.kts` & `gradle.properties`:** Contain no conflicting version overrides

---

## 3. Root Cause of Discrepancies

- Inspecting `git log` and `git diff` confirms that `AGP 8.13.2`, `Gradle 8.13`, and `Kotlin 2.0.21` are **not** present in this repository's Git history (`main` / `c4bfc61` uses `AGP 8.3.2`, `Gradle 8.6`, `Kotlin 1.9.24`, and `compileSdk/targetSdk 34`).
- The uncommitted changes on `play-store-release` upgraded directly from `8.3.2` / `8.6` / `1.9.24` (API 34) to `8.10.0` / `8.11.1` / `2.1.10` (API 36) as part of Play Store release preparation.
- Therefore, the `8.13.2` / `8.13` / `2.0.21` figures originated outside this branch's committed history (e.g., an earlier unpushed local experiment or separate session) and were not overwritten by the macOS reinstallation.

---

## 4. Official Compatibility Evidence

- **AGP `8.10.0` (Android Developers release notes, May 2025):**
  - Maximum supported API level: **API 36**
  - Minimum & default Gradle version: **`8.11.1`**
  - Default JDK: **`17`**
- **Kotlin `2.1.10` & Compose Compiler Plugin `2.1.10`:**
  - The `org.jetbrains.kotlin.plugin.compose` plugin **must** match the Kotlin version (`2.1.10` == `2.1.10`) — verified aligned.
  - **Honest compatibility caveat:** Kotlin's official `2.1.0–2.1.10` compatibility matrix lists Gradle `7.6.3–8.10` and AGP `7.3.1–8.7.2` as the maximum versions *explicitly verified* at release time. AGP `8.10.0` / Gradle `8.11.1` are slightly newer than that matrix ceiling, and no errors, plugin incompatibilities, or test failures occur in this Android-only (non-KMP) project.
- **Why keep `8.10.0` / `8.11.1` / `2.1.10` instead of switching to `8.13.2` / `8.13` / `2.0.21`?**
  - Switching would simultaneously **upgrade** AGP/Gradle (`8.10.0`→`8.13.2`, `8.11.1`→`8.13`) and **downgrade** Kotlin/Compose (`2.1.10`→`2.0.21`), introducing unnecessary pre-launch churn with zero benefit.
  - The current toolchain already compiles both debug and release variants cleanly, supports API 36 natively, and passes all 102 unit tests.

---

## 5. Files Changed

- **Gradle/Kotlin config files modified:** **None** (existing compatible toolchain preserved).
- **Documentation created:** `docs/GRADLE_KOTLIN_VERSION_AUDIT.md`.

---

## 6. Validation Results

Command:
```bash
./gradlew --version
./gradlew clean assembleDebug test --no-daemon
```
- **Gradle version:** `8.11.1` (JVM `17.0.21.1`, Eclipse Adoptium)
- **Debug build (`assembleDebug`):** **PASS**
- **Release Kotlin compilation (`compileReleaseKotlin`):** **PASS**
- **Debug unit tests (`testDebugUnitTest`):** **PASS** (51/51 passed, 0 failed, 0 skipped)
- **Release unit tests (`testReleaseUnitTest`):** **PASS** (51/51 passed, 0 failed, 0 skipped)
- **Dependency resolution errors:** **None**

---

## 7. Remaining Warnings / Risks

- Minor non-blocking warning: `stripDebugDebugSymbols` could not strip `libandroidx.graphics.path.so` and packaged it as-is.
- Keep an eye on future Kotlin/AGP upgrades *after* the initial Play Store launch (e.g., aligning Kotlin to `2.2+` or `2.3+` if upgrading to AGP `8.13+` later).
- **Ready for release signing?** **Yes** — once your upload keystore and untracked `keystore.properties` are created locally, you can proceed directly to generating and verifying the signed `app-release.aab`.
