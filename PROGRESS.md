# Progress
- Stage 0 (done): tag `original` at `f9a4aca4`, branch `eiji`, renamed to Eiji (`io.github.auren0.eiji`), icon from `branding/2-genkou.svg`, removed Google/Firebase/Billing.
- Stage 1 (done): SQL ranking (exact > prefix > contains, priority, shorter word) before pagination + batch hydration (1-char queries ~120ms).
- Stage 1 UI: exact kanji/kana card on top, other characters, words with highlighted matches, romaji (WanaKana) & English meaning search.
- Stage 1 UX: debounced live search (250ms), clear button, search history in AppPreferences, empty state, radical search preserved.
- Stage 1 verified: `:core:jvmTest` (all 7 `SearchRankingTest` + `FsrsSchedulerTest`), `:app:assembleDebug`, `:desktopApp:compileKotlinJvm`.
