# 25 — ERROR TAXONOMY & RECOVERY (every user-facing failure must map here; no raw exceptions shown)
Principle: every error has a **cause code**, a **plain-language message** (localized), a **recovery action**, and a **log entry with no content**. S-Panel error cards (18§10.3) render from this table; never a generic "Something went wrong" without a cause.

## 1. Cause codes → message → recovery
| Code | Example trigger | User message | Recovery action(s) |
|---|---|---|---|
| `OFFLINE` | NetworkGate denies (Offline mode or no connectivity) | "Offline — this needs a connection." | Retry when online; "Use on-device instead" if an on-device path exists |
| `NETWORK_TIMEOUT` | provider call exceeds timeout (8s default, configurable) | "Taking too long. Try again?" | Retry; Cancel |
| `PROVIDER_ERROR` | non-2xx from weather/currency/search/AI/translate provider | "<Service> isn't responding right now." | Retry; switch provider if alternative configured |
| `RATE_LIMITED` | 429 from any provider | "Too many requests — pause a moment." | Auto-retry with backoff; show countdown |
| `MODEL_MISSING` | language pack / ink model / ASR model not downloaded | "Download the <language> pack to use this (24 MB)." | Download now (Wi-Fi-only respected); Cancel |
| `MODEL_DOWNLOAD_FAILED` | checksum mismatch / storage full / network drop mid-download | "Couldn't finish downloading. <reason>" | Retry; Free up space (link to storage) |
| `UNSUPPORTED_FIELD` | secure field, or field flags block learning/AI/clipboard | "This field is private — tools are off here." | none (by design); link to Privacy explanation |
| `PERMISSION_DENIED` | mic/camera/location/contacts/call not granted | "<Feature> needs <permission> to work." | Open rationale sheet → system prompt; "Not now" |
| `PERMISSION_PERMANENTLY_DENIED` | user selected "Don't ask again" | "<Feature> is off. Turn it on in system settings." | Deep-link to app's system permission screen |
| `NO_RESULT` | search/dictionary/currency pair not found | "No result for '<query>'." | Suggest alternatives; edit query |
| `AMBIGUOUS_INPUT` | calculator parse error, malformed expression (engine codes `SYNTAX`/`UNKNOWN_TOKEN`; domain/div-zero/overflow map to `NOT_POSSIBLE`) | "Can't read that. Check near '<caret>'." (keypad panel: "Can't evaluate" + `^` caret under the offending character) | Caret positioned at the error |
| `CALC_DOMAIN` | undefined operation, no root in bracket, singular matrix/system, invalid IRR range | "That operation has no real solution for these values." | Keep the expression; edit the function or bounds; caret points to the function when available |
| `CALC_DIVIDE_BY_ZERO` | divisor or financial period count is zero | "Division by zero." | Edit the divisor or period count |
| `CALC_OVERFLOW` | result exceeds the supported magnitude or finite 34-digit range | "Result is too large." | Reduce the input magnitude or expression |
| `CALC_UNDERFLOW` | floating approximation would collapse a non-zero result to zero | "Result is too small to represent." | Use a smaller exponent or increase precision only when the operation supports it |
| `CALC_ARGUMENT` | vector/matrix shape mismatch, non-square determinant, dimensionally mismatched units, invalid function arity | "These values do not fit this operation." | Review dimensions, argument order, and function help |
| `CALC_UNKNOWN_UNIT` | unit name is not in the local conversion table | "That unit is not supported." | Choose a listed unit name; caret points to the unknown unit |
| `AUTH_REQUIRED` | sync/cloud-AI needs sign-in | "Sign in to use this." | Open account screen |
| `AUTH_EXPIRED` | token refresh failed | "Signed out — please sign in again." | Sign-in flow; local data preserved |
| `AUTH_COLLISION` | FirebaseAuthUserCollisionException | "This email already has an account. Sign in with <existing provider> to link." | Guided link flow (21§4) |
| `SYNC_CONFLICT` | concurrent edit on two devices | "Synced from your other device — nothing lost." | Auto-resolved (deterministic rule, 03§13); "View changes" |
| `STORAGE_FULL` | clip/vault/export write fails (ENOSPC) | "Not enough space. Free up storage to continue." | Open storage settings; show usage breakdown |
| `QUOTA_EXCEEDED` | clipboard storage cap reached (CL15) | "Clipboard storage is full (500 MB). Delete old items or raise the limit." | Open Clipboard manager; raise limit setting |
| `UNSAFE_CONTENT_BLOCKED` | sanitizer stripped HTML/script from a paste | "Removed unsafe content from this paste." (info, not blocking) | Show "What was removed" detail |
| `UNSUPPORTED_HOST_APP` | InputConnection doesn't support commitContent/rich paste | "<App> doesn't support rich paste here — pasted as plain text." | none; informational |
| `OCR_NO_TEXT` | camera scan found nothing | "No text found. Try moving closer or improving lighting." | Retry scan |
| `ASR_NO_SPEECH` | voice input silence/timeout | "Didn't catch that." | Retry; switch to typing |
| `ASR_LOW_CONFIDENCE` | recognizer low-confidence result | shows text with a subtle "low confidence" affordance, not a blocking error | Edit inline |
| `ENTITY_EXTRACTION_UNAVAILABLE` | ML Kit component not downloaded/unsupported device | silently degrades (no chip) | background install attempt |
| `CRASH_RECOVERED` | process death mid-edit, draft restored | "Recovered your draft." | Keep / Discard |
| `INTERNAL_ERROR` | unexpected exception (last resort) | "Something went wrong. We've noted it — no message content was recorded." | Retry; Send feedback (no content attached) |

## 2. Error-handling rules (apply everywhere, not just S-Panel)
1. Never show a stack trace, package name, or raw exception string to the user.
2. Every `catch` in a user-facing path maps to one of the codes above; unmapped exceptions fall through to `INTERNAL_ERROR` and are logged (scrubbed) for triage, never silently swallowed.
3. Retries use exponential backoff with jitter (base 500ms, max 8s, max 3 automatic retries) before requiring a manual tap.
4. Partial success is shown as partial (e.g., 3 of 5 search results loaded + "Show more"), never collapsed into a full failure.
5. A failed network call never blocks typing; the keyboard always stays responsive (own thread, own timeout, cancellable).
6. Crash reporting (if enabled, opt-in, H-18) captures stack + device info only; a lint rule (`NoContentInLogs`) fails the build if a log/crash breadcrumb concatenates a variable sourced from `InputConnection`, `Clip.plain/html/markdown`, `DiscussionEvent.payload`, or any 🔒 field.
7. Each code above needs: a unit test that forces it, a screenshot of its card, and a TalkBack announcement string.

## 3. Degradation ladder (when a feature can't run as designed, this is the order to fall back through — never just fail)
`Full (cloud+ML)` → `On-device ML` → `Deterministic/local data` → `Manual (user does it themselves, with Sanskript's tools still available)` → `Clearly disabled with reason`. Example — Translate: cloud MT → on-device ML Kit pack → phrasebook/glossary match → "translate externally" link with text pre-copied → disabled if the language truly isn't supported, stated plainly (never a silent wrong-looking result).
