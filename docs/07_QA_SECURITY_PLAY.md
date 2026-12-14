# 07 — QA, SECURITY, PRIVACY & GOOGLE PLAY

## 1. Test pyramid
Unit (engines, parser, themes, math, registry) · Robolectric · Instrumented IME tests (host test app with EditText variants) · Touch-script gesture tests (DSL: down/move/up with timestamps) · Compose UI tests (S-Panel, settings) · Screenshot/golden tests (all themes in light/dark, LTR/RTL, font scale 1.0/1.3/2.0) · Macrobenchmarks · Keyboard Lab (accuracy) · Accessibility (Scanner + scripted TalkBack) · Soak (10k chars, rotation, process death) · Fuzz (clipboard HTML sanitizer, markdown renderer, theme JSON, layout JSON).
Device matrix: API 26/29/31/33/34/35/36 emulators; physical: Pixel, Samsung (One UI), Xiaomi/Redmi, Oppo/Realme/vivo, Tecno/Infinix (common in Africa), a tablet, a foldable (HUMAN H-13); Firebase Test Lab for breadth.
Compatibility matrix (PF02) per release: WhatsApp, Telegram, Instagram, TikTok, Messenger, Gmail, Outlook, Chrome/Firefox/Samsung Internet, Google Docs, Notes apps, Slack, Discord, Termux, Word/Excel, banking apps (secure fields), system Settings search. Record per-app notes (composing region quirks, Enter semantics, commitContent support).

## 2. Acceptance anchors (from master §22, adapted)
Keyboard fundamentals; S-Panel states/gestures/drafts; selection transforms (diff, replace, exact undo, password suppression); translation (separate buffers, no stale overwrite, no auto-send); voice (explicit, labeled on-device vs online); clipboard (retention, pins, sensitive exclusion, reboot survival, structure paste-back); DOCX (Unicode/RTL/tables/links, Word + LibreOffice); UX ("find calculator" quickly, "translate selection" discoverable, "undo last transformation" obvious, essential functions without gestures).
Specific must-pass tests: Arbiter pairs; Shift chord timing; space trackpad vs menu; period/comma popup glide; PFM execution in 5 editor types; delete glide undo; R1–R3 collapse persistence; S-Panel never resizes host; prompt-bar collapse/expand; transparency contrast guard; clip expiry with clock changes; HTML paste-back into Gmail/Docs; layout-awareness negative test; Markdown XSS; theme contrast for all 228; HTML sanitizer fuzz.

## 3. Security
OWASP MASVS-oriented review: storage (Keystore AES-GCM, no plaintext), crypto (Tink only), auth (provider tokens never logged; refresh via SDK), network (TLS, NetworkGate), platform (exported components minimal; IME service `BIND_INPUT_METHOD`; FileProvider scoped; intents validated; PendingIntent immutable), code (R8, no debuggable), resilience (root/tamper not required), privacy. Threat model doc: keylogging abuse, malicious clipboard HTML, malicious theme/skill packs (schema validation, size limits, no code), deeplink abuse, rogue provider responses (treat all remote as untrusted). Dependency pinning, vulnerability scan, SBOM.

## 4. Privacy
Modes: **Offline / Private / Cloud-assisted / Sync / Sensitive-field** (never claim "100% private" while online features exist). Privacy dashboard (what's local, what needs network, last external call + provider, permissions, model downloads, retention, sync/E2EE state, export/delete, per-app restrictions). Telemetry opt-in & scrubbed. No ad profiling. `PRIVACY_DATA_MAP.md` kept current.

## 5. Google Play compliance (verify each against current policy at submission)
- Target API per Play requirement; 64-bit; 16 KB page-size alignment if native libs; AAB; Play App Signing; Play Asset Delivery for packs.
- **Permissions (just-in-time, minimal):** INTERNET, VIBRATE; runtime & optional: RECORD_AUDIO (voice), CAMERA (OCR/QR), ACCESS_COARSE_LOCATION (weather/context), READ_CONTACTS (dialer search), CALL_PHONE (direct call, optional), USE_BIOMETRIC, POST_NOTIFICATIONS only if needed. **Avoid:** READ_SMS/RECEIVE_SMS, READ_CALL_LOG, QUERY_ALL_PACKAGES, AccessibilityService, MANAGE_EXTERNAL_STORAGE, background location.
- Data Safety form accurate to the privacy data map; privacy policy URL (in-app + store); prominent disclosure for any data collection beyond functionality; keyboard-specific honesty (what leaves device, when).
- **Account deletion** in-app + web URL (Play requirement for apps with account creation).
- Sign-in: Google/Microsoft/Apple optional; test credentials for reviewers.
- Content rating questionnaire; target audience **13+/general, not children** (Kids Mode is an adult-enabled profile; do not market to children → avoids Families Policy).
- AI-generated content policy: in-app reporting/feedback for AI outputs; no deceptive claims.
- Payments: Play Billing only if paid unlocks are added (owner decision).
- Closed testing requirements for new personal developer accounts (verify current tester count/duration) → HUMAN.
- Store listing honesty: language "Beta" labels; no unverified claims (e.g., "100% private", "supports 21 languages perfectly").

## 6. Release checklist (all must be green)
Registry complete & justified · CI green · benchmarks within budget · baseline profile included · accessibility report · security review & threat model · license/SBOM clean · privacy map = data safety form · all HUMAN_BLOCKERS either resolved or consciously accepted by owner · release notes + known limitations · signed AAB installs & upgrades from previous build · crash-free soak · staged rollout (e.g., 5%→20%→50%→100%) with kill-switch flags.

## 7. User-study protocol (PF07, from D2 experiments A–E) — run before 1.0 with ≥ 12 participants (human-recruited, H-13)
A **Typing efficiency**: within-subject, counterbalanced: stock keyboard vs Sanskript (AI off) vs Sanskript (tools on); tasks: short chat, long message, professional text, names/numbers, punctuation-heavy, multilingual; metrics WPM, uncorrected error rate, KSPC, completion time. Targets: ≥ stock speed, no increase in uncorrected errors.
B **Cognitive effort**: NASA-TLX, gaze-away/stop events, assistant dismissals, accidental activations.
C **Ergonomics**: one/two thumbs, left/right-handed, hand sizes, device sizes, long sessions; comfort ratings; 9-row vs collapsed presets.
D **AI quality & ownership**: none/grammar/tone/generate; time saved, accept/reject/undo rates, edits after insert, perceived ownership & confidence (high acceptance ≠ success).
E **Field study**: 4 weeks daily use, experience sampling.
## 8. Eight signature workflows (master §30.2) — scripted E2E, record time, errors, app switches, text loss, undo success
1 Language bridge · 2 Select-and-transform · 3 Research collector → DOCX · 4 Voice-to-workflow · 5 Learn anything → flashcards · 6 One-tap snippet · 7 Math in context · 8 Discussion book.
## 9. Feature-evaluation suite (PF06)
Translation quality per advertised pair; ASR WER per language/accent/noise; proofreading false-positive rate; rewrite meaning-preservation & protected values; clipboard loss/expiry correctness; DOCX structure/compat; gesture-conflict rate; accessibility task completion.
