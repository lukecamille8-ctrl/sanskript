# Stage 2 Handoff

## 1. SNAPSHOT

- Date: 2026-12-14.
- State: Stage 2 (Frame), Slices 1–4 committed; Slice 1 device behavior remains unverified and the new `InputTarget`/`:keyboard-view` renderer are not yet wired into the active IME service.
- Implementation HEAD before this handoff update: `3ecd919 feat(ime): Stage 2 SLICE 4 InputTarget and input soak [SP08,K04,K05]`.
- Toolchain: Java 21.0.13.1; Gradle 9.6.0; Kotlin Android plugin 2.2.10 (catalog; Gradle embedded Kotlin 2.3.21); AGP 9.5.3.
- SDK: app `minSdk=26`, `targetSdk=37`.
- Device/emulator: one Xiaomi 2409BRN2CA attached (Android 16, API 36); it was not used for Slice 4 because the active IME service does not use the new renderer/adapter. The API 26/34/latest and H-13 device matrix remains untested.
- Worktree was clean after the Slice 4 commit.

Evidence:

```text
COMMAND: Get-Date -Format yyyy-MM-dd
OUTPUT:
2026-12-14

COMMAND: git --no-pager log -1 --oneline
OUTPUT:
3ecd919 feat(ime): Stage 2 SLICE 4 InputTarget and input soak [SP08,K04,K05]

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
9TRK854H9HRCT4R4       device product:pond_global model:2409BRN2CA device:pond transport_id:2

COMMAND: adb shell getprop ro.product.model; adb shell getprop ro.build.version.sdk; adb shell getprop ro.build.version.release; adb shell getprop ro.product.manufacturer
OUTPUT:
2409BRN2CA
36
16
Xiaomi
```

## 2. STAGE GATE TABLE

Stage 2 gate wording is from `docs/06_BUILD_PLAN.md` §Stage 2.

| Item | Status | Evidence | Registry IDs |
|---|---|---|---|
| IME window spike: overlay, both insets, touch region, host passthrough | PARTIAL | `SanskriptIME.onComputeInsets` sets both insets and `TOUCHABLE_INSETS_REGION`; `KeyboardView.fillTouchableRegion` sets the region. Runtime behavior was not run; one API 36 Xiaomi is attached, while API 26/34/latest and H-13 coverage remain outstanding. | SP01 |
| Install/select and type in Chrome, Notes, WhatsApp, and Termux | UNVERIFIED | One device is attached; no install or app interaction was run. The debug APK assembles. | SP01 |
| Nine rows rendered from QWERTY JSON; 3 phone sizes and tablet | PARTIAL | `:keyboard-view` contains a themed nine-row renderer, layout-based key hit handling, and pure-JVM geometry tests. It is not connected to `SanskriptIME`; no screenshot, 600dp/tablet, or device rendering test was run. | K01, K03–K06, UI01 |
| Basic text, Space, Backspace, Enter, Shift; secure/field adaptation | PARTIAL | Slice 1 handles characters, Space, Backspace, and Enter in code. Shift and field adaptation are not implemented. Device input was not tested. | K01–K06, K10 |
| `InputTarget` abstraction and 10,000-character no-loss soak | PARTIAL | `:ime` defines `InputTarget` and an `InputConnectionTarget` adapter; the test fake verifies mixed text/space/enter/delete ordering and 10,000 received characters with the expected 100 deletes. The adapter is not yet wired into the active app service. | SP08 |
| Back hierarchy, IME switch, nav-bar matching/edge-to-edge, default theme | MISSING | No implementation or device evidence for these Stage 2 items. | K07, K08, K30 |
| Icon-first rows, 24dp glyphs and 48dp targets | PARTIAL | The module renderer draws toolbar/editorial glyphs from theme sizes, but it does not yet use the icon catalog, expose touch targets, or implement accessibility descriptions. | IC01, IC05 |
| S-Panel shell and overlay region | PARTIAL | Slice 1 draws a token-colored panel rectangle; no S-Panel shell/module UI exists. | SP01, SP02 |
| Auto-pair, adaptive collapse, tremor/sunlight/walking groundwork | MISSING | Not implemented in this slice. | XT08, XU01, XA02, XA04, XA05 |
| Stage 2 device-size, 10k soak, and frame-budget gate | UNVERIFIED | The unit soak passes, but the device matrix and frame benchmark were not run. One API 36 Xiaomi is attached; no runtime validation was performed. | K31 and Stage 2 gate IDs above |

## 3. MODULES

Module purposes are from `docs/03_ARCHITECTURE.md` §3. Source counts are from a recursive `src/main` file inventory after Slice 2. Modules with zero main files remain scaffolding/placeholders.

| Gradle module | Purpose | Current implementation |
|---|---|---|
| `:app` | Companion app and current IME service/view | Real code; 29 main-source/resource files. |
| `:ime` | IME lifecycle, insets, `InputTarget` routing | Real code; one Kotlin source file defines the platform-free `InputTarget` and Android `InputConnectionTarget` adapter. Current service is still under `:app`; adapter is not wired there. |
| `:keyboard-view` | Renderer, touch engine, arbiter, popups | Real code; one custom nine-row `View` and pure geometry helper. Not integrated into the `:app` IME service. |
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
keyboard-view   TEST-app.sanskript.keyboardview.KeyboardStackGeometryTest.xml  6        0      0
lint-rules       TEST-app.sanskript.lint.SanskriptIssueRegistryTest.xml        1        0      0
network          TEST-app.sanskript.network.NetworkGateTest.xml                3        0      0
theme            TEST-app.sanskript.theme.ThemeContrastTest.xml                3        0      0
theme            TEST-app.sanskript.theme.ThemeSchemaTest.xml                  4        0      0
```

Total: 24 JVM tests, 0 failures, 0 errors. Three Slice 3 tests assert exact stack heights for all four presets and letter-key widths at 411dp and 360dp. Three Slice 4 tests verify fake operation order, empty-delete rejection, and a 10,000-character mixed-input sequence with 100 intentional deletes and exact ordered commits. Not covered: Canvas output/touch handling on device, service integration, 600dp/tablet layout, runtime IME inset/touch behavior, OEM behavior, host editor compatibility, or stage-gate frame budgets. No connected Android tests were run.

Verifier output:

```text
COMMAND: python tools\verify_project.py
OUTPUT:
[INFO] Starting verification tool verify_project.py
[INFO] Running gradlew test...
[PASS] Gradle test execution succeeded
[PASS] Test suite passed successfully: total tests=24
[PASS] Registry count check: found 490 feature rows in docs/02_FEATURE_REGISTRY.md
[PASS] Secrets scan passed: no hardcoded secrets found in src/main/**/*.kt
[PASS] Permissions scan passed: no forbidden permissions/services found in AndroidManifest.xml files
[PASS] Registry count matches or exceeds baseline (490 >= 490)
SUMMARY: PASS | tests=24, registry_features=490, violations=0
```

Slice 4 targeted validation:

```text
COMMAND: .\gradlew.bat :ime:compileDebugKotlin :keyboard-view:testDebugUnitTest :keyboard-view:lintDebug :app:lintDebug :app:assembleDebug
OUTPUT:
> Task :ime:compileDebugKotlin
> Task :keyboard-view:testDebugUnitTest
> Task :keyboard-view:lintDebug
BUILD SUCCESSFUL in 21s
154 actionable tasks: 33 executed, 5 from cache, 116 up-to-date
```

## 5. DECISIONS MADE

- The app `minSdk` is 26 to match the owner brief; the prior app value was 24. `targetSdk` remains 37.
- Slice 1 uses a custom Android `View` and `:theme` tokens; it does not use Compose in the keyboard.
- Slice 2 uses `kotlinx-serialization-json` 1.9.0 and adds a QWERTY letter-row asset with geometry-derived neighbor IDs.
- Slice 3 adds a custom `:keyboard-view` renderer and theme-owned keyboard geometry tokens. Geometry is isolated in a pure-JVM helper; no Robolectric dependency was added.
- Slice 4 adds a pure `InputTarget` interface and `InputConnectionTarget` adapter in `:ime`; `:keyboard-view` routes rendered letter, number, space, delete, punctuation, and enter taps through the abstraction. The active `SanskriptIME` service remains on the Slice 1 spike until its planned replacement.
- No deviation from `docs/09_DECISIONS_AND_ERRATA.md` was identified and no new ADR was recorded. No Android API limitation was established from the API reference; runtime compatibility remains UNVERIFIED.

## 6. TRAPS & GOTCHAS

- Use Windows paths and `.\gradlew.bat`; the latest `adb devices -l` snapshot lists one Xiaomi 2409BRN2CA, Android 16/API 36.
- A build emitted this non-fatal packaging warning once: `Unable to strip the following libraries, packaging them as they are: libandroidx.graphics.path.so.`
- Git emitted non-fatal LF-to-CRLF notices for `app/build.gradle.kts` and `gradle/libs.versions.toml`.
- The app compiles with `minSdk=26`; `keyboard-layouts/build.gradle.kts` still declares `minSdk=24`.
- Do not load/parse layout JSON on the main thread. The parser is ready, but `SanskriptIME` does not yet load the asset.

## 7. KNOWN GAPS

1. **High:** SP01 resize/passthrough behavior is not verified on API 26, 34, latest, or the H-13 OEM matrix. One API 36 Xiaomi is attached but has not been tested.
2. **High:** The nine-row `:keyboard-view` renderer is not connected to `SanskriptIME`; Canvas appearance, tap targets, accessibility, and device rendering remain unverified.
3. **High:** `InputTarget` and its 10,000-character soak are implemented and unit-tested, but the adapter and new renderer are not wired into the active IME service; the soak does not exercise Android `InputConnection`.
4. **High:** IME switch, Back hierarchy, nav-bar color/edge-to-edge, and field adaptation are missing.
5. **Medium:** 3-phone-size/tablet layouts, RTL, font scaling, TalkBack, and frame-budget checks are unverified.
6. **Medium:** Slice 2 tests cover the QWERTY asset, geometry, adjacent keys, duplicate IDs, and zero width; malformed JSON and asset-loading behavior are not separately tested.
7. **Stage 2 planned groundwork:** auto-pair, adaptive row collapse, and tremor/sunlight/walking modes remain unimplemented.

## 8. NEXT 5 TASKS

1. **Run SP01 device checklist.** Use the checklist in `PROGRESS.md` on API 26, API 34, latest stable emulator, and the H-13 physical-device matrix. Update `PROGRESS.md`; create/update `docs/PLATFORM_LIMITATIONS.md` only if a tested platform limitation is found. Acceptance: taps outside the declared region reach the host, panel/keys remain IME-touchable, and host resize behavior is recorded. IDs: SP01, H-13.
2. **Complete Slice 5 service replacement.** Replace the Slice 1 view in `SanskriptIME.kt` with `:keyboard-view`, load QWERTY away from the main thread, and supply `InputConnectionTarget` with the active connection and editor-action callback. Acceptance: service-level text/space/delete/enter routing and main-thread parsing checks. IDs: SP08, K01, K04, K05.
3. **Complete Stage 2 interactions.** Update `SanskriptIME.kt`, manifest/resources, and tests for Back hierarchy, IME switch, nav-bar match/edge-to-edge, and default theme. Acceptance: focused tests and runtime checks where devices are available. IDs: K07, K08, K30.
4. **Run the SP01 device checklist.** Use the checklist in `PROGRESS.md` on API 26, API 34, latest stable emulator, and the H-13 physical-device matrix. Acceptance: record host resize and touch passthrough behavior. IDs: SP01, H-13.
5. **Complete the Stage 2 device/app gate.** Run the Stage 2 gate from `docs/06_BUILD_PLAN.md`; update registry/progress honestly, and do not enter Stage 3 until green. Acceptance: all gate checks have evidence and all remaining limitations are documented. IDs: SP01, K31, Stage 2 gate IDs.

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
