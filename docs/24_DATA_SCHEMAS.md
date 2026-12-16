# 24 — DATA SCHEMAS (Room entities, DataStore keys, JSON wire formats) — implement exactly; migrations required for every change
All tables use `id: String (UUID)` primary keys unless noted. All timestamps are epoch millis UTC. Encrypted columns are marked 🔒 (Tink AES-GCM via Keystore; stored as `BLOB`, never plaintext).

## 1. Room entities
### Clip
```
id TEXT PK, title TEXT, titleMethod TEXT('manual'|'local_heuristic'|'cloud'), 
plain TEXT 🔒, html TEXT NULL 🔒, markdown TEXT NULL 🔒, preview TEXT(derived, ≤140 chars, 🔒),
mime TEXT, sourcePackage TEXT NULL, sourceHint TEXT NULL, lang TEXT NULL,
createdAt INTEGER, lastUsedAt INTEGER, expiresAt INTEGER NULL, pinned INTEGER(bool), 
pinExpiresAt INTEGER NULL, favorite INTEGER(bool), folderId TEXT NULL FK(Folder), 
tags TEXT(json array), sensitivity TEXT('public'|'personal'|'sensitive'|'credential'),
keyedFingerprint TEXT(HMAC-SHA256, indexed, for near-dup detection — never reversible),
sizeBytes INTEGER, syncState TEXT('local'|'pending'|'synced'|'conflict'), version INTEGER,
charCount INTEGER, wordCount INTEGER, sentenceCount INTEGER, lineCount INTEGER,
hasHeadings INTEGER(bool), hasBullets INTEGER(bool), hasTable INTEGER(bool),
deletedAt INTEGER NULL  -- soft delete, trash
INDEX(expiresAt), INDEX(pinned, pinExpiresAt), INDEX(folderId), FTS4 VIRTUAL TABLE clip_fts(title,plain,tags)
```
### Folder(id, name, parentId NULL, color TEXT NULL, createdAt) · Snippet(id, trigger TEXT UNIQUE, body TEXT 🔒, variables TEXT(json), folderId NULL, usageCount INTEGER, lastUsedAt) · Note(id, title, body 🔒, format('plain'|'markdown'), tags json, createdAt, updatedAt, deletedAt NULL) · Task(id, noteId NULL FK, text TEXT 🔒, done bool, dueAt NULL, createdAt)
### UserDictionary(id, word TEXT, language TEXT, source('typed'|'imported'|'contact'), confirmCount INTEGER, addedAt, PK(word,language)) · Blacklist(word TEXT, language TEXT, PK(word,language))
### MistakeMemory(touchPatternHash TEXT PK, correction TEXT, count INTEGER, lastSeenAt INTEGER) — see 23§6
### TouchModel(keyId TEXT, layoutId TEXT, offsetX REAL, offsetY REAL, sigmaXScale REAL, sigmaYScale REAL, sampleCount INTEGER, PK(keyId,layoutId)) — only written with touch-calibration consent (T40)
### Theme(id TEXT PK, json TEXT(full theme document, schema-validated), isCustom bool, isFavorite bool, createdAt, updatedAt) — built-in themes shipped as assets, not rows; custom/imported themes are rows
### SoundPack(id, name, isBuiltIn bool, assetPaths json) · HapticProfile(id, name, json(pattern per event))
### GlanceStats(dateYMD TEXT PK, wordsTyped INTEGER, sentencesTyped INTEGER, charsTyped INTEGER, suggestionsAccepted INTEGER, suggestionsShown INTEGER, correctionsUndone INTEGER, sessionSeconds INTEGER) -- aggregates only, never content; rolled up weekly/monthly, raw daily rows pruned after 400 days
### LedgerEntry(id, feature TEXT, host TEXT, bytesOut INTEGER, bytesIn INTEGER, timestamp INTEGER, result('ok'|'error'|'denied')) -- PrivacyLedger; NEVER a payload column; capped ring (e.g. last 2,000 entries or 90 days)
### ModelRegistryEntry(id TEXT PK, kind('dictionary'|'lm'|'ink'|'asr'|'translate'|'tts'), language TEXT NULL, version TEXT, license TEXT, sourceUrl TEXT, checksumSha256 TEXT, sizeBytes INTEGER, installedAt NULL, status('available'|'downloading'|'installed'|'failed'|'deprecated'))
### Discussion(id, title TEXT NULL, moduleId TEXT, createdAt, updatedAt, lastOpenedAt, isFreshDraft bool, isPinned bool, isArchived bool, draftInput TEXT NULL 🔒, scrollPos INTEGER, activeResultEventId NULL, languagePair TEXT NULL, privacyMode TEXT, deletedAt NULL)
### DiscussionEvent(id, discussionId FK, role('user'|'assistant'|'system'), payload TEXT 🔒(json: {kind, text|objectRef, providerLabel, modelVersion NULL}), createdAt, operationId NULL, status('ok'|'error'|'cancelled'))
### AccountState(singleton row: uid TEXT NULL, displayName TEXT NULL, emailMasked TEXT NULL, providers TEXT(json array), plan TEXT, lastSyncAt NULL) -- 🔒 whole row; no provider tokens ever stored here
### SyncOpLog(id, entityType, entityId, op('set'|'update'|'delete'), payload 🔒, hlc TEXT(hybrid logical clock), deviceId, appliedAt NULL)

## 2. DataStore (Preferences/Proto) — see `13_SETTINGS_CATALOG.md` for the full key list; wire format
Proto `UserPreferences` grouped by section (Appearance, Layout, Toolbar, Keys, Typing, Languages, Sound, Haptics, SPanel, Clipboard, Tools, AI, Privacy, Account, Accessibility) each its own sub-message so **one section can be reset without touching others**; every field has an explicit default and a `schemaVersion` int for migrations; unknown fields preserved on round-trip (forward compat); `deprecated_keys.json` lists retired keys + their replacement/migration function.

## 3. JSON wire formats
### Theme — see `schemas/theme.schema.json` (unchanged, now v1; bump `version` + write a migration function on breaking change)
### Layout
```json
{"id":"qwerty","name":"QWERTY","script":"Latin","direction":"ltr",
 "rows":[{"keys":[{"id":"q","label":"q","x":0,"y":0,"w":1,"h":1,"longPress":["1"],"accents":["q"]}, ...]}, ...],
 "punctuationPopup":[",",".","?","!",";",":","'","\""],
 "numberSystem":"latin","spacing":4}
```
Geometry in key units (x,y,w,h); renderer multiplies by the live keyWidth/keyHeight. Neighbor sets are computed at load time from geometry (never embedded) per 23§1.
### Icon manifest (`icons.json`) — one entry per action (11§1.6)
```json
{"actionId":"edit.copy","iconId":"content_copy","filledIconId":"content_copy","source":"material","labelKey":"action_copy_label","descKey":"action_copy_desc"}
```
### Action registry entry — extends `schemas/action_registry.example.json`; adds `flagId` for feature flags (22§5), `reversible`, `network`, `minVersion`.
### Skill manifest (SK01, stage 11-ready)
```json
{"id":"skill.weekly-report","version":1,"name":"Weekly report from notes","trigger":"manual",
 "permissions":["clipboard.read","notes.read"],"steps":[
   {"op":"COLLECT","source":"notes","filter":{"tag":"work","sinceDays":7}},
   {"op":"SUMMARIZE","style":"bullets"},
   {"op":"INSERT"}], "undo":"supported"}
```
### Backup export (settings/dictionary/snippets/themes; `.sanskriptbackup`)
```json
{"formatVersion":1,"exportedAt":1234567890,"app":{"versionName":"1.0.0","versionCode":100},
 "sections":{"preferences":{...},"dictionary":[...],"snippets":[...],"themes":[...],"layouts":[...]},
 "checksum":"sha256:..."}
```
Encrypted backups (cloud/Drive/OneDrive) wrap this whole document; local export file may be plaintext JSON with an explicit on-screen warning, or encrypted with a user passphrase (setting).

## 4. Migration policy
Every entity/proto/JSON schema change ships a migration (Room `Migration`, DataStore proto defaulting, JSON `schemaVersion` upgrader) and a test that loads a fixture of the *previous* version and asserts the upgraded result. No destructive migration (`fallbackToDestructiveMigration`) is allowed on `Clip`, `Note`, `Snippet`, `UserDictionary`, `Discussion`, `AccountState` — ever. Settings/theme/layout schemas may destructively reset to default only behind an explicit user confirmation if un-migratable (should not happen; log to LICENSES/DECISIONS as an incident).

## 5. Library data (CR-0011) — see `LIBRARY_DATA_SCHEMA.md`
The dual-library system does **not** use Room. Its schemas are owned by `LIBRARY_DATA_SCHEMA.md` (canonical) and generated by `tools/unicode_import/generate_library.py`:
- `symbols/src/main/assets/library/characters.db` — read-only SQLite (schema_version 1): `meta`, `characters`, `char_fts` (FTS4), `emoji`, `emoji_fts` (FTS4), `emoji_groups`. Never written by the app; version-marker gated extraction.
- `user_library_store.json` (app-private, written by `UserLibraryStore`, schema 1): per-tab `favorites`/`recents` as `[stableId, timestamp]`; recents FIFO cap 50; stable IDs are `U+XXXX` or space-joined hex sequences.
Stable-ID and schema changes here are migrations of user data: bump the store schema and keep the loader backward-compatible (§4 policy applies).
