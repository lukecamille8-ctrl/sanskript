# Changelog

## Unreleased

- Replaced the active IME's early three-row spike with the bundled QWERTY nine-row renderer, Paper keyboard palette, and navigation-inset reservation. On-device visual verification of this build is pending owner approval of the installation prompt.
- Stage 3 engines (`:engine-text`): geometry-derived touch layouts + Gaussian touch model, hand-authored EN/FR/DE/Pidgin lexicons with unigram/bigram LM, touch-distribution noisy-channel decoder with all 15 regression fixtures, correction lock, mistake-memory fast path, suggestion policy, predictive punctuation, glide decoder, typing policy/secure-field gates, contractions/auto-caps/emoticons, next-word/emoji/greeting predictors, and Keyboard Lab harness/report. Added AZERTY/QWERTZ/Dvorak/Colemak/Workman layout JSON assets.
