# PRIVACY_DATA_MAP — Sanskript data inventory

**Status:** Current as of 2026-12-18 (post CR-0012/CR-0013). Maintained under `docs/22_CHANGE_MANAGEMENT_AND_PROMPTS.md` (§3: every privacy-relevant change updates this file) and `AGENTS.md` (per-feature privacy audit).
**Registry row:** `PF09` (partial — this file landed; `PLATFORM_LIMITATIONS.md`, `ROADMAP.md`, `SECURITY.md`, `QA_PLAN.md` are still missing).

**Ground rule (AGENTS.md §2):** user text, clipboard contents, prompts, and audio are sacred — never logged, never transmitted without an explicit user action, never stored beyond the documented lifetime.

---

## 1. Network egress

| Surface | State |
|---|---|
| `INTERNET` permission | **Not declared** — the app cannot open a socket. |
| `:network` module (`NetworkGate`, `PrivacyLedger`) | Present for future cloud features (CR-locked behind flags); **no shipped code path calls it** as of 2026-12-18. |
| Analytics / crash reporting / ads | None. No SDK of any kind is bundled. |
| Clipboard / library / editing-history flows | **Zero network calls.** |

## 2. Persisted user data (on-device)

### 2.1 Clipboard history — `files/clipboard/clips.dat`
| Attribute | Value |
|---|---|
| Owner module | `:clipboard` (`ClipboardStore`, written by `SanskriptIME` via `SystemClipboardBridge`) |
| Format | Versioned binary `SKCLP1`: magic + version + record count + per-record **SHA-256 checksum over the record body**; corrupt/truncated files are rejected wholesale (never partially applied) |
| Write pattern | Atomic: write `clips.dat.tmp`, fsync, rename; best-effort failure keeps the previous file |
| Contents | Per clip: id, type (`TEXT`/`URL`/`EMAIL`/`NUMBER`/`PHONE`/`RICH`/`CODE`), title, body (**the copied text, plaintext UTF-8**), created/expires/pinned timestamps, folder, content hash |
| User text at rest | **Yes — plaintext.** No encryption at rest (see §5 decision) |
| Capacity | Unpinned clips capped at **250** (`DEFAULT_MAX_CAPACITY`); pins are exempt from the cap. Per-clip cap **1 MB** of UTF-8 (`MAX_CLIP_BYTES`); oversized clips are **refused**; oversized HTML payloads are dropped while the plain-text clip is kept |
| Retention | 24 h default expiry for unpinned clips (`DEFAULT_HISTORY_RETENTION_MS`); optional per-pin expiry; 5-minute backward-clock-rollback guard (`CLOCK_SKEW_TOLERANCE_MS`) |
| Store hard limits | `MAX_RECORDS = 2000`, `MAX_STRING_BYTES = 2 MB` read guards — a store exceeding them is rejected, not silently truncated |
| Exclusions | Capture is disabled while a secure/password/incognito field is focused; `SensitiveContentDetector` additionally drops `EXTRA_IS_SENSITIVE` clips, OTP patterns, secrets, Luhn payment cards, and blank clips |
| Attestation | No logging of clip contents anywhere; persistence failures log content-free messages (`ER03` lint enforced) |

### 2.2 User library store — `files/library/user_library_store.json`
| Attribute | Value |
|---|---|
| Owner module | `:symbols` (`UserLibraryStore`, used by `LibraryPanelController`) |
| Format | JSON `{"schema":1,"favorites":{…},"recents":{…}}`; atomic tmp-file + rename; in-memory fallback on parse failure |
| Contents | **Only `stableId` + timestamp pairs** (favorites; recents per tab, FIFO capped at 50, deduplicated). **No payload text, no typed characters, no insertion content.** |
| User text at rest | No |

### 2.3 Library character database — `files/library/characters.db`
| Attribute | Value |
|---|---|
| Owner module | `:symbols` (`LibraryDatabase`) |
| Contents | Read-only copy of the bundled Unicode/CLDR-derived FTS4 database (172,873 characters). Public reference data; **no user data**. Copied from assets on first open; integrity via bundled `version.json` |

### 2.4 Editing history (RAM only — never persisted)
`EditingHistoryTracker` (ring buffer, 50 entries / 10-minute window) lives in the IME process only. It is cleared on field switch and disabled in secure fields (K10/AL11). No file, no preferences, no logs.

### 2.5 In-memory caches
Suggestions, calculator state, popup state, clipboard panel UI state: process RAM only, discarded with the process. Calculator state is additionally reset when the panel closes.

## 3. Logging
No user text, clipboard content, keystrokes, prompts, selection contents, or screen contents are written to logcat or any file. Persistence failures log structural facts only (e.g. exception class), enforced by the `NoContentInLogs` custom lint rule (`ER03`) on the app and IME modules.

## 4. Diagnostics / telemetry
None. There is no analytics SDK, no crash reporter, and no opt-in telemetry flow implemented. `PrivacyLedger` exists in `:network` for future features; no events are emitted today.

## 5. Android Auto Backup / device transfer

`AndroidManifest.xml` sets `android:allowBackup="true"`. The rule files are stock templates with **no include/exclude rules**:
- `app/src/main/res/xml/backup_rules.xml`
- `app/src/main/res/xml/data_extraction_rules.xml`

With no rules declared, Android's default applies: **app data under `files/` — including `files/clipboard/clips.dat` and `files/library/user_library_store.json` — may be included in cloud backup and device-to-device transfer.**

**Owner decision (2026-12-18): keep these stores in Android auto-backup.** Rationale: new-device restore of clipboard history and library favorites without any account sign-in; no new network egress from the app (the platform and Google account transport the backup); sensitive-pattern detection (§2.1) reduces but does not eliminate backup sensitivity.

Noted tension, recorded deliberately: `docs/03_ARCHITECTURE.md` (§Storage) prescribes *"Backups: exclude sensitive DB from Android Auto Backup; in-app encrypted export instead."* Clipboard plaintext at rest partially conflicts with that stance. The owner elected to keep backup inclusion on 2026-12-18; if that decision is revisited, the fix is two rule files excluding `data/clipboard/` and `data/library/` (domain path `files/`) plus this section — no code changes. This is the single known privacy residual in the current build and is repeated in `PROGRESS.md` and the CR-0012/CR-0013 notes.

Sensitivity reminder: clips may contain personal data typed or copied anywhere on the device. The sensitive-content detector is a heuristic, not a guarantee.

## 6. Permissions
The app declares **no** `<uses-permission>` entries. `BIND_INPUT_METHOD` (signature-level) guards the IME service; it grants no data access by itself. No contacts, storage, location, microphone, camera, or network permissions.

## 7. Process for changes
Any new persisted store, permission, network call, or log statement must update this file **in the same change** (docs/22 §3 template), and the stage gate re-checks it. Downstream consumers: Play Data Safety form (docs/20), privacy dashboard (docs/07), `docs/15_ACCEPTANCE_CRITERIA.md`.

## 8. Registry cross-reference
| Store | Registry IDs |
|---|---|
| Clipboard history | CL01–CL09, CL17 |
| Editing history | AL11, T20 (RAM only) |
| Library store / DB | SY06, L04, SY01 |
| Backup behavior | PF04 (Play Data Safety), PF09 |
