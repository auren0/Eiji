# Progress
- Stage 0 (done): tag `original` at `f9a4aca4`, branch `eiji`, renamed to Eiji (`io.github.auren0.eiji`), icon from `branding/2-genkou.svg`, removed Google/Firebase/Billing.
- Stage 1 (done): SQL-ranked search before pagination, batch hydration (~120ms on 1-char), exact char card, romaji/English, debounce, history, empty state, highlights, tests.
- Stage 2 (done): OLED theme (`#000000`), system/preset/custom accent color, Fluent icons (`v0.1.0`) across 55 files.
- Stage 3 (done): EN/JA/RU/DE strings (`RussianStrings`, `GermanStrings`, XML resources), `LanguageManager` defaulting to English; verified (`:core:jvmTest`, `:app:assembleDebug`, `:desktopApp:compileKotlinJvm`).
- Stage 4 (done): uniform Stats grid, animated calendar swipe (+ arrows), writing practice hold-to-peek setting with SRS Again penalty (EN/RU/DE/JA), `WritingPracticePeekTest`.
- Stage 5 (done): design tokens (`Dimens`/`Motion`/`EijiCard`), Inter + Noto Sans JP, 24dp Fluent icons, island/rail nav, animated dialogs/sheets, redesigned screens (excl. Account/Sync); verified.
- Stage 6 (done): removed author server/account/TextAnalysis/donations/Downloads, Feedback -> GitHub Issues; added Google Drive `drive.appdata` sync (Android Auth API + Keystore AES-GCM, Desktop loopback PKCE + DPAPI/libsecret/AES), auto-sync on start & post-practice, pre-restore local safety backup, redesigned Sync UI/Dialog (EN/RU/DE/JA).
- Stage 6 verified: `:core:jvmTest` (incl. `GoogleSyncTest`), `:desktopApp:compileKotlinJvm`, `:app:assembleDebug`.
- Stage 7 (done): dedicated Eiji desktop folder + copy-only migration, merged into `develop`, About/Sponsor/README/credits updated, bumped to `3.0.0` (`versionCode=3000`).
