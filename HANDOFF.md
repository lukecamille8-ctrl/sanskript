# Stage 2 Handoff

## 1. SNAPSHOT

- Date: 2026-12-14.
- State: Stage 2 (Frame), Slice 1 and Slice 2 code committed; Slice 1 device behavior remains unverified.
- HEAD: `7089507 feat(keyboard-layouts): add QWERTY JSON parser and geometry [K04 UI01]`.
- Toolchain: Java 21.0.13.1; Gradle 9.6.0; Kotlin Android plugin 2.2.10 (catalog; Gradle embedded Kotlin 2.3.21); AGP 9.5.3.
- SDK: app `minSdk=26`, `targetSdk=37`.
- Device/emulator: none attached when checked; `adb devices -l` output is included below.
- Worktree was clean after the Slice 2 commit.

Evidence:

```text
COMMAND: Get-Date -Format yyyy-MM-dd
OUTPUT:
2026-12-14

COMMAND: git --no-pager log -1 --oneline
OUTPUT:
7089507 feat(keyboard-layouts): add QWERTY JSON parser and geometry [K04 UI01]

COMMAND: java -version
OUTPUT:
openjdk version "21.0.13.1" 2026-11-17 LTS
OpenJDK Runtime Environment Temurin-21.0.13.1+2 (build 21.0.13.1+2-LTS)
OpenJDK 64-Bit Server VM Temurin-21.0.13.1+2 (build 21.0.13.1+2-LTS, mixed mode, sharing)

COMMAND: .\gradlew.bat --version
OUTPUT:
------------------------------------------------------------
Gradle 9.6.0
------------------------------------------------------------

Build time:   2026-06-18 23:19:03 UTC
Revision:     3f750f03d77e42327c5f9fcb9992110088330a32

Kotlin:       2.3.21
Groovy:       4.0.32
Ant:          Apache Ant(TM) version 1.10.17 compiled on April 6 2026
Launcher JVM: 21.0.13.1 (Microsoft 21.0.13.1+2-LTS)
Daemon JVM:   Compatible with Java 25, any vendor, nativeImageCapable=false (from gradle/gradle-daemon-jvm.properties)
OS:           Windows 11 10.0 amd64

COMMAND: adb devices -l
OUTPUT:
List of devices attached
```

## 2. STAGE GATE TABLE

Stage 2 gate wording is from `docs/06_BUILD_PLAN.md` §Stage 2.

| Item | Status | Evidence | Registry IDs |
|---|---|---|---|
| IME window spike: overlay, both insets, touch region, host passthrough | PARTIAL | `SanskriptIME.onComputeInsets` sets both insets and `TOUCHABLE_INSETS_REGION`; `KeyboardView.fillTouchableRegion` sets the region. Runtime behavior is NOT RUN because `adb devices -l` listed no devices. | SP01 |
| Install/select and type in Chrome, Notes, WhatsApp, and Termux | UNVERIFIED | No device/emulator. The debug APK assembles; no install or app interaction was run. | SP01 |
| Nine rows rendered from QWERTY JSON; 3 phone sizes and tablet | PARTIAL | The view is still the 3-row Slice 1 spike. Slice 2 adds 3 QWERTY letter rows and parser/geometry tests, not the complete keyboard. | K01–K06, K04, UI01 |
| Basic text, Space, Backspace, Enter, Shift; secure/field adaptation | PARTIAL | Slice 1 handles characters, Space, Backspace, and Enter in code. Shift and field adaptation are not implemented. Device input was not tested. | K01–K06, K10 |
| `InputTarget` abstraction and 10,000-character no-loss soak | MISSING | No `InputTarget` abstraction or soak test exists yet. | SP08 |
| Back hierarchy, IME switch, nav-bar matching/edge-to-edge, default theme | MISSING | No implementation or device evidence for these Stage 2 items. | K07, K08, K30 |
| Icon-first rows, 24dp glyphs and 48dp targets | MISSING | Current view is a minimal spike, not the production toolbar/row design. | IC01, IC05 |
| S-Panel shell and overlay region | PARTIAL | Slice 1 draws a token-colored panel rectangle; no S-Panel shell/module UI exists. | SP01, SP02 |
| Auto-pair, adaptive collapse, tremor/sunlight/walking groundwork | MISSING | Not implemented in this slice. | XT08, XU01, XA02, XA04, XA05 |
| Stage 2 device-size, 10k soak, and frame-budget gate | UNVERIFIED | No device/emulator was available; no soak or frame benchmark was run. | K31 and Stage 2 gate IDs above |

## 3. MODULES

Module purposes are from `docs/03_ARCHITECTURE.md` §3. Source counts are from a recursive `src/main` file inventory after Slice 2. Modules with zero main files remain scaffolding/placeholders.

| Gradle module | Purpose | Current implementation |
|---|---|---|
| `:app` | Companion app and current IME service/view | Real code; 29 main-source/resource files. |
| `:ime` | IME lifecycle, insets, `InputTarget` routing | Placeholder; 0 main files. Current service is under `:app`. |
| `:keyboard-view` | Renderer, touch engine, arbiter, popups | Placeholder; 0 main files. Slice 1 view is under `:app`. |
| `:keyboard-layouts` | Layout JSON/parser/geometry | Real Slice 2 code and asset; 2 main files. |
| `:actions` | Action registry | Real code; 4 main files. |
| `:engine-text` | Decoder, dictionaries, LM, glide and learning | Placeholder; 0 main files. |
| `:engine-lang` | Language packs and language engines | Placeholder; 0 main files. |
| `:engine-math` | Math and unit engine | Placeholder; 0 main files. |
| `:spanel` | S-Panel host and module API | Placeholder; 0 main files. |
| `:symbols` | Emoji/kaomoji hub and data | Placeholder; 0 main files. |
| `:clipboard` | Clipboard storage and retention | Placeholder; 0 main files. |
| `:theme` | Theme tokens, engine and contrast checks | Real code; 4 main files. |
| `:feedback` | Sound and haptics | Placeholder; 0 main files. |
| `:data` | Room, DataStore and repositories | Placeholder; 0 main files. |
| `:network` | NetworkGate and privacy ledger | Real code; 4 main files. |
| `:auth` | Authentication | Placeholder; 0 main files. |
| `:sync` | Encrypted synchronization | Placeholder; 0 main files. |
| `:a11y` | Accessibility helpers | Placeholder; 0 main files. |
| `:tools` | Build and content tools | Placeholder; 0 main files. |
| `:benchmark` | Macrobenchmarks and profiles | Placeholder; 0 main files. |
| `:testing` | Fakes, touch scripts, golden tests | Placeholder; 0 main files. |
| `:lint-rules` | Custom lint checks | Real code; 3 main files. |

The module inventory is 22 included projects from `settings.gradle.kts`.

## 4. TESTS

Gradle `build/test-results` XML inventory:

```text
Module           File                                                      Tests Failures Errors
------           ----                                                      ----- -------- ------
actions          TEST-app.sanskript.actions.ActionRegistryTest.xml             3        0      0
app              TEST-app.sanskript.keyboard.ExampleUnitTest.xml               1        0      0
keyboard-layouts TEST-app.sanskript.keyboardlayouts.KeyboardLayoutTest.xml     3        0      0
lint-rules       TEST-app.sanskript.lint.SanskriptIssueRegistryTest.xml        1        0      0
network          TEST-app.sanskript.network.NetworkGateTest.xml                3        0      0
theme            TEST-app.sanskript.theme.ThemeContrastTest.xml                3        0      0
theme            TEST-app.sanskript.theme.ThemeSchemaTest.xml                  4        0      0
```

Total: 18 JVM tests, 0 failures, 0 errors. Not covered: runtime IME inset/touch behavior; OEM behavior; 9-row rendering; `InputTarget`; host editor compatibility; the 10k soak; stage-gate frame budgets. No connected Android tests were run.

Verifier output:

```text
COMMAND: python tools\verify_project.py
OUTPUT:
[INFO] Starting verification tool verify_project.py
[INFO] Running gradlew test...
[PASS] Gradle test execution succeeded
[PASS] Test suite passed successfully: total tests=18
[PASS] Registry count check: found 490 feature rows in docs/02_FEATURE_REGISTRY.md
[PASS] Secrets scan passed: no hardcoded secrets found in src/main/**/*.kt
[PASS] Permissions scan passed: no forbidden permissions/services found in AndroidManifest.xml files
[PASS] Registry count matches or exceeds baseline (490 >= 490)
SUMMARY: PASS | tests=18, registry_features=490, violations=0
```

## 5. DECISIONS MADE

- The app `minSdk` is 26 to match the owner brief; the prior app value was 24. `targetSdk` remains 37.
- Slice 1 uses a custom Android `View` and `:theme` tokens; it does not use Compose in the keyboard.
- Slice 2 uses `kotlinx-serialization-json` 1.9.0 and adds a QWERTY letter-row asset with geometry-derived neighbor IDs.
- No deviation from `docs/09_DECISIONS_AND_ERRATA.md` was identified and no new ADR was recorded. No Android API limitation was established from the API reference; runtime compatibility remains UNVERIFIED.

## 6. TRAPS & GOTCHAS

- Use Windows paths and `.\gradlew.bat`; `adb devices -l` currently returns no attached devices.
- A build emitted this non-fatal packaging warning once: `Unable to strip the following libraries, packaging them as they are: libandroidx.graphics.path.so.`
- Git emitted non-fatal LF-to-CRLF notices for `app/build.gradle.kts` and `gradle/libs.versions.toml`.
- The app compiles with `minSdk=26`; `keyboard-layouts/build.gradle.kts` still declares `minSdk=24`.
- Do not load/parse layout JSON on the main thread. The parser is ready, but `SanskriptIME` does not yet load the asset.

## 7. KNOWN GAPS

1. **High:** SP01 resize/passthrough behavior is not verified on API 26, 34, latest, or OEM devices.
2. **High:** `KeyboardView` is only a 3-row spike; production 9-row UI and `:keyboard-view` integration are missing.
3. **High:** `InputTarget` and the 10,000-character soak test are missing.
4. **High:** IME switch, Back hierarchy, nav-bar color/edge-to-edge, and field adaptation are missing.
5. **Medium:** 3-phone-size/tablet layouts, RTL, font scaling, TalkBack, and frame-budget checks are unverified.
6. **Medium:** Slice 2 tests cover the QWERTY asset, geometry, adjacent keys, duplicate IDs, and zero width; malformed JSON and asset-loading behavior are not separately tested.
7. **Stage 2 planned groundwork:** auto-pair, adaptive row collapse, and tremor/sunlight/walking modes remain unimplemented.

## 8. NEXT 5 TASKS

1. **Run SP01 device checklist.** Use the checklist in `PROGRESS.md` on API 26, API 34, latest stable emulator, and the H-13 physical-device matrix. Update `PROGRESS.md`; create/update `docs/PLATFORM_LIMITATIONS.md` only if a tested platform limitation is found. Acceptance: taps outside the declared region reach the host, panel/keys remain IME-touchable, and host resize behavior is recorded. IDs: SP01, H-13.
2. **Load QWERTY off the main thread.** Add an asset repository/worker and wire the library into `app/build.gradle.kts`, `SanskriptIME.kt`, and `KeyboardView.kt`. Acceptance: test loader results and prove no disk I/O or JSON parse occurs on the main thread. IDs: K04, UI01.
3. **Build the 9-row themed renderer.** Implement in `KeyboardView.kt`, using `docs/18_UI_SPEC_KEYBOARD_AND_SPANEL.md` and action icons. Acceptance: geometry tests for 360/411/600 widths and 9 rows; screenshot/device checks when available. IDs: K01–K06, UI01, IC01, IC05.
4. **Add input abstraction and soak coverage.** Create the `InputTarget` API in `ime/src/main/` and focused tests in `ime/src/test/`; wire host edits through it. Acceptance: 10,000-character insert/delete test has zero loss and no user text is logged. ID: SP08.
5. **Complete Stage 2 interactions and gate.** Update `SanskriptIME.kt`, manifest/resources, and tests for Back hierarchy, IME switch, nav-bar match/edge-to-edge, and default theme. Acceptance: run full Stage 2 device/app gate from `docs/06_BUILD_PLAN.md`, update registry/progress honestly, and do not enter Stage 3 until green. IDs: K07, K08, K30.

## 9. DO-NOT-DO LIST

- Do not run `--baseline`; the human owner controls baseline changes.
- Do not delete, skip, weaken, or reduce tests, lint rules, registry rows, or docs.
- Do not start Stage 3 or add features outside `docs/02_FEATURE_REGISTRY.md`.
- Do not put Compose inside the keyboard; keep it a custom `View`.
- Do not add hard-coded UI colors/dp outside `:theme` tokens.
- Do not perform main-thread file I/O or JSON parsing; do not log typed text, clipboard, prompts, or audio.
- Do not edit `local.properties`, commit secrets, add forbidden permissions/services, or use private APIs.
- Follow `docs/22_CHANGE_MANAGEMENT_AND_PROMPTS.md` for any scope change; never use `git reset --hard`, `git clean`, or force-push.

## 10. OPEN QUESTIONS FOR THE HUMAN OWNER

- When can the API 26, API 34, and latest stable emulators be attached for the SP01 checklist?
- Which physical devices from H-13 are available for the IME window/OEM checks, and who will record the results?
- If a tested OEM resizes the host or blocks passthrough, approve the documented fallback path before marking SP01 `limited`.
