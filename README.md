<div align="center">

  <img src="docs/icon-rounded.png" width="120" alt="Eiji icon" />

  # Eiji

  **Unofficial fork of [Kanji Dojo](https://github.com/syt0r/Kanji-Dojo) for learning Japanese kana, kanji, and vocabulary on Android and Desktop.**

  ![Version](https://img.shields.io/badge/version-v3.0.0-d9624c?style=for-the-badge&labelColor=1d1d1f)
  ![License](https://img.shields.io/badge/license-GPL--3.0-blue?style=for-the-badge&labelColor=1d1d1f)
  ![Platforms](https://img.shields.io/badge/platforms-Android%20%7C%20Windows%20%7C%20Linux-4caf50?style=for-the-badge&labelColor=1d1d1f)

</div>

> [!IMPORTANT]
> **Eiji is an unofficial fork of [Kanji Dojo](https://github.com/syt0r/Kanji-Dojo) by [syt0r](https://github.com/syt0r).**
>
> The apps named **"Kanji Dojo"** on **Google Play**, the **App Store**, and **F-Droid** are the **ORIGINAL** app by syt0r — **not** this fork.
> **Eiji is not published in any app store**; official builds of this fork are distributed only on [GitHub](https://github.com/auren0/Eiji/releases).

## Overview

Eiji builds on Kanji Dojo's offline SRS, writing practice, flashcards, and built-in Japanese dictionary with a rewritten search engine, refreshed UI and animations, OLED & custom accent theming, multi-language interface support, and self-hosted cloud sync via your own Google Drive app folder.

Eiji remains **100% offline-first** and keeps full compatibility with Kanji Dojo's database schema and `.zip` backup format.

## Features of the Fork

- **Rewritten Search Engine** — SQL-ranked results before pagination (exact match > prefix > contains, then word priority and length), dedicated exact character card on top, input in kanji, kana, romaji, or English meanings, radical search, debounced search-as-you-type, search history, and matched text highlighting.
- **Modernized UI & Smooth Animations** — Redesigned screens and grouped Settings, [Inter](https://github.com/rsms/inter) + [Noto Sans JP](https://fonts.google.com/noto/specimen/Noto+Sans+JP) typography, Fluent icons, smooth transitions and press feedback respecting system reduced-motion settings, plus customizable Android navigation bar styles and haptic feedback.
- **Themes & Pure Black OLED** — System, Light, Dark, and pure `#000000` OLED modes (with matching Windows DWM title bar sync on desktop).
- **Accent Color Customization** — Defaults to your system accent color (Android Dynamic Color, Windows accent, Linux XDG Desktop Portal) with built-in presets and a custom hex color picker.
- **4 Interface Languages** — English (default), Russian, German, and Japanese UI translations (dictionary entries stay in English).
- **Google Drive Sync (`drive.appdata`)** — Optional sync through Google Drive's hidden private app folder (no author server, no account subscription). Never overwrites silently: automatically creates local safety backups before applying remote data, shows a conflict dialog when needed, and lets you inspect/restore safety backups in-app.
- **Hold-to-Peek in Writing Practice** — Optional setting to hold a button and peek at the full kanji during writing practice (peeking counts as *Again* in SRS).
- **Stats & Calendar Improvements** — Aligned responsive Stats grid across phone and desktop, compact monthly calendar with circular day indicators, swipe navigation between months/years, and yearly heatmap.
- **Android & Desktop (Windows, Linux)** — Uses a dedicated desktop data folder (`%LOCALAPPDATA%\Eiji` on Windows, `~/.local/share/eiji` on Linux, `~/Library/Application Support/Eiji` on macOS) with a copy-only first-launch migration prompt if existing Kanji Dojo data is found.

## Screenshots

<table>
  <tr>
    <td align="center"><img src="docs/screenshots/Screenshot_20261219-221955.png" width="210" alt="Letters Dashboard" /><br /><sub><b>Letters Dashboard</b></sub></td>
    <td align="center"><img src="docs/screenshots/Screenshot_20261219-221946.png" width="210" alt="Writing Practice" /><br /><sub><b>Writing Practice</b></sub></td>
    <td align="center"><img src="docs/screenshots/Screenshot_20261219-222029.png" width="210" alt="Vocab Reading Picker" /><br /><sub><b>Vocab Reading Picker</b></sub></td>
    <td align="center"><img src="docs/screenshots/Screenshot_20261219-222036.png" width="210" alt="Statistics & Calendar" /><br /><sub><b>Statistics &amp; Calendar</b></sub></td>
    <td align="center"><img src="docs/screenshots/Screenshot_20261219-222040.png" width="210" alt="Settings (OLED & Accent)" /><br /><sub><b>Settings</b></sub></td>
  </tr>
</table>

## Build & Run

### Prerequisites

- **JDK 17**
- **Android SDK** (for Android builds; `compileSdk = 36`, `minSdk = 26`)
- **WiX Toolset** (on Windows, required by Compose Desktop / `jpackage` to build `.msi` installers)

### Development Commands

```bash
# Run JVM unit tests
./gradlew :core:jvmTest

# Run Desktop app (Windows / Linux)
./gradlew :desktopApp:run

# Build Android debug APK
./gradlew :app:assembleDebug
```

## Release Builds

Release builds use `local.properties` (git-ignored) and `keystore.jks` (git-ignored) for Android signing and optional Desktop Google Drive OAuth credentials. **Never commit `local.properties` or `keystore.jks`.**

Optional keys in `local.properties`:

```properties
# Android release signing (or provide KEYSTORE_PASS / SIGN_KEY / SIGN_PASS env vars)
signing.storePassword=YOUR_STORE_PASSWORD
signing.keyAlias=YOUR_KEY_ALIAS
signing.keyPassword=YOUR_KEY_PASSWORD

# Optional: Google Drive Desktop OAuth client (leave empty to build offline-only desktop)
google.desktop.clientId=YOUR_DESKTOP_CLIENT_ID
google.desktop.clientSecret=YOUR_DESKTOP_CLIENT_SECRET
```

### Android Release APKs (ABI splits + Universal)

```bash
./gradlew :app:assembleRelease
```

Outputs signed APKs in `app/build/outputs/apk/release/` for `arm64-v8a`, `armeabi-v7a`, `x86_64`, and `universal` (`applicationId`: `io.github.auren0.eiji`).

### Desktop Release Installers

```bash
# Windows (.msi) — requires WiX Toolset
./gradlew :desktopApp:packageReleaseMsi

# Linux (.AppImage)
./desktopApp/linux/AppImage/make.sh
```

> [!NOTE]
> If you include `google.desktop.clientSecret` in `local.properties`, it is compiled into the desktop binary for desktop OAuth. Avoid publishing binaries containing private client credentials if you do not intend to share that OAuth client.

## Credits

### Original Project
- **[Kanji Dojo](https://github.com/syt0r/Kanji-Dojo)** by **[syt0r](https://github.com/syt0r)** (Yaroslav Shuliak) — the original application and [Kanji-Dojo-Data](https://github.com/syt0r/Kanji-Dojo-Data) dictionary pipeline. Support via *Buy Me A Coffee* in the app goes directly to syt0r.

### Typography & Libraries
- **Inter** — SIL Open Font License 1.1 ([rsms/inter](https://github.com/rsms/inter))
- **Noto Sans JP** — SIL Open Font License 1.1 ([Google Fonts](https://fonts.google.com/noto/specimen/Noto+Sans+JP))
- **Core Stack** — Kotlin Multiplatform, Compose Multiplatform, SQLDelight, Koin, Ktor, Fluent Icons Extended, Wanakana, FileKit, AboutLibraries

### Dictionaries & Datasets
- **KanjiVG** — Stroke order and radical data — CC BY-SA 3.0 ([kanjivg.tagaini.net](https://kanjivg.tagaini.net/))
- **KANJIDIC** — Character meanings, readings, and classifications — CC BY-SA 3.0 ([edrdg.org](http://www.edrdg.org/wiki/index.php/KANJIDIC_Project))
- **Tanos** by Jonathan Waller — JLPT classifications — CC BY ([tanos.co.uk](http://www.tanos.co.uk/jlpt/))
- **JMdict** — Japanese–English dictionary — CC BY-SA 4.0 ([edrdg.org](https://www.edrdg.org/jmdict/j_jmdict.html))
- **JmdictFurigana** — Furigana readings for JMdict — CC BY-SA 4.0 ([Doublevil/JmdictFurigana](https://github.com/Doublevil/JmdictFurigana))
- **Leeds University Frequency List** — Word frequency ranking — CC BY ([corpus.leeds.ac.uk](http://corpus.leeds.ac.uk/list.html))
- **yomichan-jlpt-vocab** — JLPT word mappings — CC BY-SA 4.0 ([stephenmk/yomichan-jlpt-vocab](https://github.com/stephenmk/yomichan-jlpt-vocab))

## License

> Original work (c) 2022-2025 Yaroslav Shuliak (Kanji Dojo)
> Fork modifications (c) 2026 auren0 (Eiji)
>
> This is free software: you can redistribute it and/or modify it under the terms of the GNU General Public License as published by the Free Software Foundation, either version 3 of the License, or (at your option) any later version.
>
> This software is distributed in the hope that it will be useful, but WITHOUT ANY WARRANTY; without even the implied warranty of MERCHANTABILITY or FITNESS FOR A PARTICULAR PURPOSE. See the GNU General Public License for more details.
>
> You should have received a copy of the GNU General Public License along with this app. If not, see <https://www.gnu.org/licenses/>.
