# Eiji: fork of Kanji Dojo (https://github.com/syt0r/Kanji-Dojo, GPL-3.0)
Kotlin Multiplatform + Compose. Targets: Android (fdroid flavor) and desktop (Windows, Linux). Do not work on iOS/macOS. Reply to me in Russian, briefly.

## Token rules (no quality loss)
- Do only the stage I name. Read only files that stage needs; use grep/search first, never dump whole large files.
- Do not reread unchanged files. No long explanations, no pasting code back into chat.
- Use subagents only if truly needed. Run the narrowest build/test that proves the change; show only error lines.
- After each stage: update PROGRESS.md (max 10 lines), commit, list what I must check by hand, stop.

## Global rules
- Never break the user DB schema, migrations or the backup file format: backups from original Kanji Dojo must restore.
- Keep LICENSE, original copyright and credits.
- All new UI strings go through the existing Strings interfaces.

## Stage 0: setup
Branch from a tag "original". Build `:app:assembleFdroidDebug` and `:desktopApp:run` before changing anything. Then rename the app to Eiji, use a new applicationId (io.github.auren0.eiji), icon from branding/. Remove Firebase, Crashlytics, Play Billing and the googlePlay flavor from the build.

## Stage 1: search (most important)
Current SQL orders only by priority, so typing 日 does not show 日 first.
- Ranking: exact match > prefix > contains; then word priority; then shorter word. Apply before pagination, in SQL.
- Show the exact kanji/kana as a large card on top, then other characters, then words.
- Input: kanji, kana, romaji (wanakana is already a dependency), English meaning (exact word first).
- Search as you type with debounce, clear button, search history, empty state, matched text highlighted.
- Keep radical search. No slow queries on 1-char input.
- Add tests: "日", "ひ", "hi", "sun", "日本" return the expected first result.

## Stage 2: theme and icons
- Themes: System, Light, Dark, OLED (improve the existing Amoled, pure black).
- Accent color: default "System" (Android dynamic color; Windows accent; Linux XDG portal; fallback color), plus presets and a custom picker.
- Replace Material icons with Fluent icons (io.github.compose-fluent:fluent-icons-extended); first check it is compatible with this Compose version.

## Stage 3: languages
Add Russian and German, keep English and Japanese. In-app language setting, default English regardless of system locale. No hardcoded strings left. Dictionary content stays English.

## Stage 4: fixes
- Stats: all cards the same size, aligned grid on phone and desktop.
- Calendar: swipe between months/years with animation; keep arrow buttons.
- Writing practice: setting "Allow peeking at the kanji". When on, a button shows the whole character while held. Peeking counts the answer as a mistake in SRS.

## Stage 5: redesign and animations
- First propose a short design plan (cards, spacing, typography, navigation) and wait for my OK.
- Modernize all screens; redesign Settings into grouped sections with icons and descriptions.
- Smooth animations: screen transitions, list items, press feedback, practice card changes, progress. 150-350 ms, no jank, respect reduced-motion, never delay stroke input.
- Check phone portrait and wide desktop window.

## Stage 6: Google sync
- Remove the current account/subscription sync and the author's server calls used for it. List any other features depending on that server and ask me what to do with them.
- Google sign-in + Drive appDataFolder, scope drive.appdata only. Android: Google authorization API. Desktop: system browser, loopback redirect, PKCE.
- Reuse the existing backup format and conflict dialog. Never overwrite silently: before applying remote data, save a local backup; on conflict ask me.
- Sync on app start, after a practice session and by button. Work fully offline without sign-in.
- Store tokens securely; client IDs from local.properties, nothing secret in git. Tell me the package name and SHA-1 for Google Cloud.

## Stage 7: About and final check
- About: "Eiji is an unofficial fork of Kanji Dojo by syt0r", links to the original and to my repo, GPL-3.0, list of changes, credits.
- "Buy Me A Coffee": keep link and button unchanged. Add above it: "Support goes to the original author of Kanji Dojo, syt0r. The maintainer of this fork does not ask for money."
- Update README. Full build and tests, then a short checklist for me.