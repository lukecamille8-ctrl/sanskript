# Changelog

## Unreleased

- Toolbar icon parity with the owner's reference keyboard: launcher grid redrawn as four large rounded-square tiles (23%-corner radius, artwork spanning the glyph box), clipboard outline now carries the reference's three rounded content bars, translate uses the lighter outlined Material cut. Verified side-by-side on device.
- Fixed: tapping Backspace while text was selected triggered the Shift text-transform (uppercased the selection) instead of deleting it. The row-6 hit-test backspace zone (`keys.size`) now always dispatches `deleteBackward()` — which clears the whole selection — and only the Shift zone (`-1`) reaches the transform branch. Regression test `backspaceZoneOnShiftRowResolvesToDeleteNotShift`.
- On-device verification: delete-selected-text in one ⌫ tap, backspace hold-repeat, arrow hold-repeat, scrollable suggestion strip.
- Replaced the active IME's early three-row spike with the bundled QWERTY nine-row renderer, Paper keyboard palette, and navigation-inset reservation. On-device visual verification of this build is pending owner approval of the installation prompt.
- Stage 3 engines (`:engine-text`): geometry-derived touch layouts + Gaussian touch model, hand-authored EN/FR/DE/Pidgin lexicons with unigram/bigram LM, touch-distribution noisy-channel decoder with all 15 regression fixtures, correction lock, mistake-memory fast path, suggestion policy, predictive punctuation, glide decoder, typing policy/secure-field gates, contractions/auto-caps/emoticons, next-word/emoji/greeting predictors, and Keyboard Lab harness/report. Added AZERTY/QWERTZ/Dvorak/Colemak/Workman layout JSON assets.
