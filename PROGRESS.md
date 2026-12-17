# Progress
- Stage 0 (done): tag `original` at `f9a4aca4`, branch `eiji`, renamed to Eiji (`io.github.auren0.eiji`), icon from `branding/2-genkou.svg`, removed Google/Firebase/Billing.
- Stage 1 (done): SQL-ranked search before pagination, batch hydration (~120ms on 1-char), exact char card, romaji/English, debounce, history, empty state, highlights, tests.
- Stage 2 (done): OLED theme (pure black `#000000` + subtle containers, no tonal tint); accent color (System: Android dynamic color, Windows DWM, Linux XDG portal, fallback Coral; 8 presets + custom HSL/Hex picker).
- Stage 2 icons: replaced Material icons with `io.github.compose-fluent:fluent-icons-core` + `fluent-icons-extended:v0.1.0` across 55 files; removed `compose.materialIconsExtended`.
- Stage 2 verified: `:core:jvmTest`, `:app:assembleDebug`, `:desktopApp:compileKotlinJvm`.
