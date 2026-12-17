# Progress
- Stage 0 (done): tag `original` at `f9a4aca4`, branch `eiji`, renamed to Eiji (`io.github.auren0.eiji`), icon from `branding/2-genkou.svg`, removed Google/Firebase/Billing.
- Stage 1 (done): SQL-ranked search before pagination, batch hydration (~120ms on 1-char), exact char card, romaji/English, debounce, history, empty state, highlights, tests.
- Stage 2 (done): OLED theme (`#000000`), system/preset/custom accent color, Fluent icons (`v0.1.0`) across 55 files.
- Stage 3 (done): added `RussianStrings`, `GermanStrings`, and `values-ru`/`values-de`/`values-ja` Compose XML resources; dictionary content stays English.
- Stage 3 settings/locale: `LanguageManager` + `LanguageSettingItem` (`en/ja/ru/de`), defaults to English regardless of system locale; moved remaining hardcoded UI strings to `Strings`.
- Stage 3 verified: `:core:jvmTest` (incl. `LanguageStringsTest`), `:app:assembleDebug`, `:desktopApp:compileKotlinJvm`.
- Stage 4 (done): uniform Stats card grid, animated month/year calendar swipe (+ arrows), writing practice hold-to-peek setting with SRS Again mistake penalty (EN/RU/DE/JA), `WritingPracticePeekTest`.
- Stage 5 (1-2/9): 24dp Fluent icon wrapper & leftover icon replacement, animated dialogs (`DialogOverlayHost`) & bottom sheets, Windows accent fix (`Explorer\Accent`, neutral grey, focus refresh) + Reset button, screen/tab transitions, floating island (phone) & slim expandable rail (desktop).
- Stage 5 fonts: bundled Inter + Noto Sans JP (OFL variable fonts, 6 used weights 300-800) with `ja` locale across Android & desktop, OFL licenses added to Credits.
