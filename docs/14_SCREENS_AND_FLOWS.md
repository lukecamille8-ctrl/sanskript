# 14 — SCREENS, FLOWS, COPY & STATES

## 1. Companion app screen inventory
| Screen | Contents | IDs |
|---|---|---|
| Splash/Launch | brand mark, state check (IME enabled/selected?) | ON01 |
| Onboarding (9 steps, §2) | | ON01 |
| Home dashboard | status card (keyboard enabled/selected), quick actions (Try keyboard, Themes, Clipboard, Settings), tips (dismissible), what's new | ON02 |
| Try-it playground | text fields of every type (text, email, URL, number, phone, password, multiline, search, code), live coach marks, typing trainer link | ON01,TL24 |
| Settings (A–P in 13) | searchable list; pinned live preview | ST01 |
| Shortcuts documentation | generated: per action → gestures/chords/long-press with animated mini-demos; search; print/export PDF | ST02 |
| Theme Studio | gallery (228+), create custom (3 colors / color wheel / advanced), per-key editor, import/export, bundles | TH* |
| Layout editor | key grid editor, long-press lists, macros, import/export | K28,K34,TL15 |
| Toolbar & R2 editor | drag-reorder with live preview, catalog | TB02 |
| Sound & Haptics lab | 30 packs audition, event sounds, volume, haptic sliders + test pad | FB* |
| Languages | enable/disable, packs, layouts, per-language options, beta labels | LG* |
| Dictionary manager | personal words, blacklist, snippets, import/export | T06,T32 |
| Clipboard manager (full) | pins, history, folders, search, trash, storage usage, export | CL* |
| Library | saved answers/translations/notes/bookmarks | KL01 |
| Notes & tasks | | TL12 |
| Skills | personal Skills builder, manifest viewer, permissions | SK* |
| AI & providers | provider choice, BYOK keys, consent, style profile | AI* |
| Privacy dashboard | modes, ledger, permissions, retention, per-app rules, export/delete, panic wipe | PR* |
| Account & sync | sign-in providers, devices, sync status, delete account | AU* |
| Typing stats & trainer | stats (local), trainer drills, goals/streak | GL01,TL24 |
| Feedback | bug/feature request (no content), request status | ON03 |
| About | version, licenses, SBOM, open-source notices, privacy policy, terms | PF04 |
| Permission rationale sheets | mic, camera, location, contacts, call | PR01 |

## 2. Onboarding detail (skippable, resumable, < 90 s to first typing)
1. **Welcome** — "Every script. Still yours." · Get started.
2. **Enable** — explains 1 tap; button opens Android input-method settings; auto-detects return (poll `InputMethodManager.enabledInputMethodList` on resume).
3. **Select** — button calls `showInputMethodPicker`; detects selection.
4. **Try it** — live field; coach marks (each dismissible): rows & collapse grabber · Shift-hold commands (try Shift+A) · Space slide cursor · period/comma popups · toolbar icons (long-press label) · S-Panel prompt bar.
5. **Languages** — choose from 21 (multi-select), primary; packs offered (Wi-Fi note).
6. **Look** — theme grid (live), row preset (Comfort/Balanced/Minimal), key sound/haptic quick picks, and **"Pick your two favorite toolbar tools"** (slots 2 & 4: Clipboard, Translate, Search, Calculator, Emoji, Snippets…; AI center, Menu left, Mic right are fixed).
7. **Privacy** — three modes explained in plain language; default = Private (no cloud) until user opts in; no permission requested here.
8. **Account (optional)** — Google / Microsoft / Apple · "Continue without account".
9. **Wow moment** — guided: select sentence → Improve → preview/diff → Replace → Undo. Finish → Home.
Coming from Gboard/SwiftKey: tips on importing dictionary (user-initiated file), how to switch back. All copy localized.

## 3. Key flows (each needs an E2E test)
F1 Type & autocorrect & undo · F2 Shift-hold command (Select all→Cut→Paste) · F3 Delete glide & undo · F4 Space trackpad vs Smart Menu · F5 Period/Comma popups · F6 Collapse/expand rows · F7 123 layer + Tools Strip → Drawing → handwriting → insert · F8 S-Panel: AI improve selection with diff → replace → undo · F9 Translate preview → insert translation → original kept · F10 Calculator inline chip → insert result · F11 Clipboard: copy rich text in Docs → open Pins → rename → ⋮ metadata → export DOCX → paste structured into Gmail · F12 Pin lasts after reboot · F13 Symbol Hub search "integral" → insert → favorites · F14 Markdown compose → preview → insert raw · F15 Voice dictate with "comma" "new line" · F16 Camera OCR crop → insert · F17 Dialer: search contact → call (dial intent) · F18 Theme: create from 3 colors → apply → export → import · F19 Sign in with each provider → sync → delete account · F20 Offline mode: all network features visibly disabled, typing unaffected · F21 Secure field: restricted mode indicator · F22 Language switch via Space menu; mixed-language sentence not mis-corrected · F23 Share target: select text in Chrome → "Save to Sanskript"/Translate via PROCESS_TEXT · F24 Draft Safe recovery · F25 Discussion book swipe/fresh page.

## 4. Microcopy (voice: quiet editor)
Empty clipboard: "Nothing saved yet. Copy something and it will appear here." · AI preview: "Your original is still here." · After Markdown insert: "Markdown inserted as plain text — formatting depends on the destination app." · Offline: "Offline mode is on. Typing works as usual." · Secure field: "Private field — nothing is stored." · Cloud chip: "Sent to <provider> for this request only." · Permission mic: "Sanskript listens only while you hold or tap the mic." · Error network: "Couldn't reach <service>. Try again or use the offline option."

## 5. Empty/loading/error state rules
Every S-Panel module defines: empty, loading (≤100ms ack, skeleton), partial, success, error (cause-specific: offline / missing model / permission / provider / rate limit / unsupported field) with Retry + local alternative; no blank panes; no fabricated progress.

## 6. Notifications
None by default (no engagement nags). Optional: model download progress (ongoing, user-initiated), sync errors (opt-in).
