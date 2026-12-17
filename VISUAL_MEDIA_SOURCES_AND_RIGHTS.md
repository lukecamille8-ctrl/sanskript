# VISUAL_MEDIA_SOURCES_AND_RIGHTS.md — Visuals & Expressions providers and rights

Status: current for CR-0011 / ADR-0010 slice 1. Registry: SY03 (kaomoji, blocked H-14 dataset
license), SY08/SY11 (stickers/GIF, blocked H-8 provider terms + API approval). This file records
what ships **now** and the rules any future provider must satisfy before a byte is fetched.

## 1. What ships today (slice 1)

| Content | Source | Rights | Network |
| --- | --- | --- | --- |
| Emoji (5,244 RGI entries) | Unicode Emoji 18.0 + CLDR 49 annotations, rendered by platform font | Unicode License (data); glyph rendering is the platform's | None — fully offline |
| Kaomoji / emoticons / text-art | none | — | none (SY03 deferred; H-14) |
| Stickers / GIFs | none | — | none (SY08/SY11 deferred; H-8) |

Emoji insertion uses the exact RGI sequence text; no emoji images are bundled, so no third-party
artwork license applies. Search names/keywords are CLDR data (Unicode License, see
`CHARACTER_DATA_SOURCES.md`).

## 2. Rules every future visual-media provider must pass (gate, not aspiration)

Before any provider is wired, all of the following must be true and recorded here:

1. **Terms review (human, H-8):** provider terms permit use in a third-party Android IME;
   attribution format recorded; content policy recorded.
2. **API approval:** documented access (key via Secret Manager / `local.properties`, never in repo).
3. **NetworkGate:** all I/O routed through `NetworkGate`; Offline mode hard-blocks it; no provider
   call ever blocks keystrokes or the panel's offline content.
4. **Query privacy:** remote query sent only after the user explicitly initiates a media search;
   typed text and clipboard content are never sent; no keystroke telemetry (AGENTS §2).
5. **Caching:** provider content cached app-private, size-capped, evictable via clear-data;
   never placed on shared storage; never logged.
6. **Attribution:** visible in the panel where provider content appears (icon-first UI; label on
   long-press per docs/11).
7. **User-import (if any):** imported files stay local, are scanned no further than render-time
   decode, and are removable individually.
8. **Registry honesty:** SY08/SY11 stay `blocked`/`deferred_post1` until the above are verifiable.

## 3. Attribution record

Current shipped content requires no runtime attribution beyond the data-source record in
`docs/LICENSES.md` and the SBOM (Unicode data files). This section must be updated per provider
when any is approved.
