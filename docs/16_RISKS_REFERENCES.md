# 16 — RISK REGISTER & REFERENCES
## Risks (master §25 + project-specific). Owner column = who watches.
| Risk | Likelihood/Impact | Mitigation | Owner |
|---|---|---|---|
| 9 rows too tall; users overwhelmed | H/H | collapsible R1–R3, presets, height slider, landscape auto-collapse, progressive disclosure | Agent |
| Gesture conflicts (shift, space, glide, popups) | H/H | Arbiter + touch-script tests + per-gesture toggles + visible alternatives | Agent |
| IME window technique fails on some OEMs | M/H | Stage-2 spike; fallback layout; compatibility matrix; device testing | Agent+H-13 |
| Typing latency regressions | M/H | budgets, macrobenchmarks, baseline profile, no network on typing path | Agent |
| Play policy rejection (permissions, AI, call, keyboard data) | M/H | minimal permissions, ACTION_DIAL default, honest disclosures, policy review at release | Agent+H-15 |
| Dataset/model/font license problems (kaomoji sets, dictionaries, GPL) | M/H | license ledger, SBOM, downloader fallback, legal review | H-14 |
| Provider ToS/commercial terms (weather, rates, search, GIF) | M/M | provider interfaces, owner choice, attribution | H-8 |
| Translation/voice quality in low-resource languages | H/M | benchmarks, Beta labels, native QA, honest copy | H-11 |
| 21-language scope vs quality | H/H | language-pack framework, staged Beta, per-language checklist | Agent+H-11 |
| Clipboard loss when process killed | M/M | read on open, document limitation | Agent |
| Rich paste-back differences between apps | M/M | destination profiles + fallbacks, compat matrix | Agent |
| Privacy claims vs online features | M/H | NetworkGate, ledger, honest modes, Data Safety accuracy | Agent |
| AI changes facts / overreach | M/H | protected spans, diff, preview, undo, no auto-send | Agent |
| Apple/Microsoft sign-in setup friction | M/M | stubs + docs + HUMAN steps | Owner |
| Sound design quality (procedural) | M/L | audition gate, iteration | H-12 |
| Scope creep (stage 11) | M/M | registry + stage gates | Agent |
| Trademark conflict "Sanskript" | M/M | check early; name in one resource | H-9 |
| Battery/memory from sensors, models | M/M | sensors only while visible, model unload, saver mode | Agent |
| Keyboard abandonment due to learning curve | M/H | onboarding, tips, trainer, sane defaults | Agent |

## References (verify latest versions before coding/release)
Android: Create an input method; `InputConnection`; `InputMethodService` (`onComputeInsets`, inline suggestions); `SpeechRecognizer` (on-device); `ClipboardManager` & Android 13 sensitive-clip extra; `ACTION_PROCESS_TEXT`; Credential Manager; Play target-API and 16 KB page-size requirements; Play User Data policy, permissions & account-deletion policies. Google ML Kit: Translate, Language ID, Entity Extraction, Digital Ink, Text Recognition, Barcode, GenAI. Material Symbols; Material Color Utilities/Theme Builder. OWASP MASVS; SQLite FTS5; Microsoft OOXML WordprocessingML; WCAG 2.2 (target size, dragging alternatives). Research (D2): Palin et al. 2019 (37k typists); Quinn & Zhai 2016 (suggestion cost-benefit); Jiang et al. 2022 (QWERTY learning); Kim et al. 2014 (key size); Trudeau et al. (thumb ergonomics); Kung et al. 2021 (haptics); Reyal/Zhai/Kristensson 2015 (field typing); Amershi et al. 2019 (Human-AI guidelines); CHI 2024 AI-writing ownership studies; MacKenzie & Soukoreff (text entry metrics); Zhai & Kristensson SHARK2 (shape writing); Apple HIG (principles only). Prior-art keyboards to *study, not copy*: FlorisBoard (Apache-2.0, verify), AOSP LatinIME (Apache-2.0), HeliBoard/AnySoftKeyboard (GPL — do not copy).
