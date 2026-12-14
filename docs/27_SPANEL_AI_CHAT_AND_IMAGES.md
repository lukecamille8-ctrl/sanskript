# 27 — S-PANEL AI: GENERAL CHAT, RESEARCH & IMAGE RESULTS (deep dive)
Answers directly: **can the AI in S-Panel act like a regular chatbot, do research, and show images?** Yes — this doc specifies exactly how, replacing the thin treatment in `05§AI` for these three capabilities. Everything here still obeys `AGENTS.md` (never auto-sends, always previewable, local-first where possible, NetworkGate-gated).

## 1. Three things people mean by "chatbot," kept distinct
| Mode | What it is | Already in the pack? |
|---|---|---|
| **Edit my text** | "Make this clearer", rewrite/translate a selection | Yes — AI02/AI03 |
| **Ask anything / Research** | "What's the capital of X", "compare these two phone plans", open-ended questions with no selected text | **New — AI11/AI12 below** |
| **Look at my photo** | User shares a photo, asks about it | Yes, in outline — AI07. **Expanded below (IR05)** |
| **Show me a photo of X** | AI illustrates its answer with a real picture | **New — IR01–IR10 below** |
These four are routed automatically (AI13) but the user can always force one via the quick-switch chips on the AI toolbar icon (established in v1.2: Ask · Search · Rewrite · Translate — this doc adds **Research** as a fifth chip).

## 2. General chat mode (AI11)
- Tapping the **AI** toolbar icon with nothing selected opens the AI module straight into an empty chat: greeting shown once (per SP20), then the prompt bar is simply "Ask anything…".
- Full multi-turn conversation inside one **Discussion** (SP10's existing book: swipe for a new conversation, old ones kept, searchable).
- **Context window management:** each turn is a `DiscussionEvent`; before sending, the client assembles the last *N* turns (token-budgeted, oldest trimmed first, system persona fixed) — not the whole history forever, so cost and latency stay bounded; a visible "Summarizing earlier context…" note appears if trimming happened and the user asks about something from much earlier.
- Persona: the "quiet editor" voice already defined in `04§1` — direct, no filler, never pretends more certainty than it has.
- Works with any configured provider per the existing `ModelRouter` (on-device model for simple questions when capable, cloud provider for harder ones, BYOK if the user supplied their own key) — same Local/Cloud chip, same consent screens as every other AI feature. In Offline mode: on-device model only, or a clear "needs a connection" state — never silently fails.

## 3. Research mode (AI12) — real web research, not guessing
- Triggered automatically when a question needs current/external facts ("who won…", "price of…", "what's the weather in…", "news about…") or manually via the **Research** chip.
- Pipeline: **decompose** the question into 1–4 search queries → run them through the existing Search module (`SE01`, keyless defaults + configured providers) → **read** the top results → **synthesize** an answer → attach **source chips** (favicon + domain + title) under the answer, one chip per fact used.
- **Citation integrity rule (AI17):** every claim that comes from a fetched source is traceable to a source chip; the AI never invents a source, and if it isn't confident, it says so in plain language ("I couldn't confirm this — here's what I found") rather than guessing silently. This mirrors the sourcing discipline already required of Sanskript's writing tools (never fabricate attributions, 05§AI).
- Freshness is explicit: results show "as of" when the question is time-sensitive (prices, scores, elections, weather); Sanskript's device clock is used to judge what "recent" means, never a stale cached notion of "now."
- A **Sources** tab (next to the answer) lists every page actually used, so the user can verify or dig deeper, with "Open in browser."
- Follow-up chips (AI14): after an answer, 2–3 small suggested next questions ("How does this compare to…", "Why is that?") — tap to continue the same conversation; dismissible, never pushy.

## 4. Automatic intent routing (AI13)
A lightweight classifier looks at the prompt + whether text is selected + recent conversation and picks: Edit-selection / Chat / Research / Vision / Show-me-a-picture. Wrong guesses are one tap to fix via the quick-switch chips — routing is a convenience, never a lock-in.

## 5. Rich answer rendering (AI15)
Answers can include headings, bullet/numbered lists, tables, and code blocks — rendered through the **same sanitizer** used for Markdown mode and clipboard HTML (`23§11`): no raw HTML, no scripts, no remote resource loading beyond the image strip below (which goes through its own provider, not arbitrary remote content). Long answers are collapsible ("Show more"); code blocks get a Copy button.

## 6. Image results — showing a real photo (IR01–IR10)
### 6.1 When an image appears
A small relevance classifier (IR03) decides if the question is about something **visual and concrete** — a dish, a place, an animal, a plant, an object, a historical event/person, a diagram-friendly concept — vs. abstract text where a photo adds nothing. Images are the exception, not the default, so answer cards stay calm and uncluttered (consistent with the Workshop's "no clutter" principle).
### 6.2 What appears
A horizontal strip of 2–4 photo thumbnails at the top or inline with the relevant part of the answer. Each thumbnail: rounded 12dp, aspect-preserved, small source-domain label in the corner. Tap → full-size viewer (IR04) with the source link ("Open source page"), and Save (saves the image **as a link-backed reference** in the Library/Clipboard, not a re-hosted copy, respecting the source's copyright) or Insert (inserts the image into the host app via `commitContent` where the host supports it, or copies the link if not).
### 6.3 Where the photos come from (IR02)
A pluggable `ImageSearchProvider` interface, same pattern as every other provider in this pack (behind `NetworkGate`, with a Local/Cloud-style attribution chip reading "Images via <provider>"). **This needs a provider the owner contracts with** (e.g., a licensed image-search API) — **flagged as a human task below**; the agent builds the interface and a feature-flagged stub so the rest of the product works without it.
### 6.4 Honesty rule (IR09) — the most important one
**Never generate a photorealistic image and present it as "what X looks like."** If the provider returns nothing relevant, the answer card shows no image and says so, rather than filling the gap with a synthetic picture that could mislead someone about a real place, food, product, or person. (A clearly-labeled illustrative sketch is a separate, explicitly-marked case — not used for factual "what does it look like" queries.)
### 6.5 Safety filtering (IR08)
Same spirit as the content-safety rules Sanskript already applies to its own image search tooling: no graphic violence/gore, no sexual or suggestive content, no images of private individuals (only public figures a person explicitly names, and never anyone under 18), no passing off copyrighted character art or branded IP as a real photo. Mandatory provider-level safe search, plus a local keyword/category filter as a second layer.
### 6.6 Offline & privacy (IR07)
In Offline or Private mode, image results are simply not fetched; the answer renders as text-only with a one-line note ("Images need a connection — here's the text answer"). Thumbnails are cached locally for the session only; nothing about the query is retained beyond the standard Privacy Ledger entry (feature + host + timestamp, no content).
### 6.7 Map preview for places (IR06)
When the research answer identifies a specific place, an optional small embedded map/pin preview can show alongside the photos, with "Open in Maps." This needs a maps provider too (human task) and is lower priority than the photo strip — ship photos first, map preview can follow.
### 6.8 Performance (IR10)
Thumbnails load low-res first (fast), full resolution only on tap; strip is capped at 4 images so a slow connection never blocks the text answer from appearing immediately.

## 7. Vision — looking at the user's own photo (expands AI07)
- Entry points: the S-Panel ＋ menu ("Camera" / "Photo"), or Drawing/OCR module hand-off.
- The user attaches a photo, then asks a free-form question in the prompt bar: "What dish is this?", "Where might this be?", "Translate the sign in this photo", "What's wrong with this UI?".
- Answer is framed with appropriate honesty: for identification questions ("where might this be"), the AI states this is a guess based on visible cues, not a confirmed location — never presented as certain fact.
- Goes through the same ModelRouter (on-device vision model where capable, cloud vision provider otherwise) with the same Local/Cloud chip and consent.
- The photo itself is never retained beyond the session unless the user explicitly saves it (Library), consistent with the rest of the privacy architecture.

## 8. Architecture additions (extends `03§3`, `03§11`)
```
:network     → ImageSearchProvider, MapsProvider interfaces (+ a NullProvider default so the app builds and works without a contract yet)
:spanel-modules:ai → ChatSession (manages DiscussionEvents + context window), ResearchPipeline (decompose→search→synthesize→cite), IntentRouter
```
`ImageSearchProvider.search(query, safeSearch=true, limit=4) -> List<ImageResult(url, thumbUrl, sourcePageUrl, sourceDomain, license?)>`. `license` field, when the provider supplies it, is shown to the user on save/insert.

## 9. Acceptance criteria (additions to `15`)
- AI11/AI13: tapping AI with no selection opens an empty chat within one frame; "capital of France" routes to Chat, "price of X today" routes to Research, a selected paragraph + "make this formal" routes to Edit — all three verified by a routing test suite with ≥30 labeled example prompts.
- AI12/AI17: a research answer always shows ≥1 source chip per externally-sourced claim; a test with a seeded fake query (no real answer exists) confirms the AI says it couldn't confirm rather than inventing a source.
- AI16: a 5-turn conversation about a theme stays coherent (follow-up "what about Spanish?" after a translation question is understood in context) in a scripted test.
- IR01/IR03/IR09: "what does jollof rice look like" shows a photo strip; "explain quantum entanglement" does not; a query engineered to return zero good image results shows text-only with the explanatory note, never a generated substitute.
- IR07: with Offline mode on, no network call is made for images (verified via NetworkGate ledger); the text answer still renders.
- IR08: safe-search flag is always `true` in outgoing requests; a fuzz test of borderline queries confirms no disallowed category passes the local filter.

## 10. Human tasks (add to `08_HUMAN_ACTIONS.md` and `HUMAN_BLOCKERS.md`)
- **Choose and contract an image-search provider** with commercial terms that allow this use (licensing, attribution requirements, rate limits, cost). The agent ships a working `NullProvider` stub until this exists, so nothing blocks on it.
- **Optional:** choose a maps provider for IR06.
- **Legal review:** confirm the display-with-attribution-and-link pattern for third-party image search results is acceptable under the chosen provider's terms and general copyright practice for the regions Sanskript ships in.
