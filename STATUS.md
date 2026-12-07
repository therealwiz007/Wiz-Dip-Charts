# Wiz Dip Charts STATUS

## 2.1.0 (11) chart request, 2026-12-06/07 (branch `feat/chart-request-2.1.0`)

### Drift
- `Calibration.kt` is at `wizdipcharts/` (handoff said `engine/`). Root `build.gradle.kts` pinned AGP 8.9.2 (not cached): set 8.9.1 (PLAN cached version). Offline build also failed on uncached transitive deps (tracing 1.0.0, lifecycle-common-java8 2.6.2 ...): one online warm-up build was needed, then fine.
- hi-IN `title.txt` unchanged (27 chars); only en-US title changed to match Play.
- Review gate: master `wiz-update` still has 90-day gap and MAX_ASKS 3 (PLAN says 30-day, no cap): not changed (master is Opus's).

### Decisions taken
- Mail intents tried in order: ACTION_SEND+type+SENDTO selector, then ACTION_SENDTO mailto + EXTRA_STREAM, then plain ACTION_SEND. The handoff's first form returns -91 (not resolved) against Gmail on the emulator because the typed main intent's MIME is checked against Gmail's mailto filter.
- No-mail fallback: copy address to clipboard and show the app's own toast "Email copied: blazewizofficial@gmail.com".
- Sheet is hoisted to `DipApp` (one sheet for Find, Manage, About); `DipUi.busy` true while it is open so the update card waits.
- Dipsy shows CURIOUS + SPIN_DROP for 1.6 s after the Find button tap, then settles.
- S6: review gate set to now-and-then tier (2 results, 3 active days) in `UpdateSetup.kt`; success moment = a finished valid reading.
- Standard debt unchanged: S1 real-phone CPU, S2, S2h, S4 (strings.xml + locales), S11, S12.

### Results
- Tests: 80 pass (73 baseline + 7 ChartRequestTest), golden unchanged. Debug + release build PASS, unsigned release APK 1.35 MB. Permissions: INTERNET, ACCESS_NETWORK_STATE (unchanged).
- Emulator wiz35 API 35, dark: Find no-match -> button -> sheet; Choose PDF -> system picker -> mail launch (logcat: SENDTO + clip + flg 0x1 launches Gmail); Manage footer; About rows; sheet at 200 % font; no mail app (Gmail disabled) -> copy toast. Shots: `store-assets/qa/2026-12-06/`.
- NOT TESTED: compose screen with the attachment (emulator Gmail has no account, shows welcome tour); API 26; RTL; tablet; TalkBack (code review only).

---

## 2.0.0 (10) redesign, 2026-11-27/28 (branch `redesign/wiz-dip-charts-v2.0.0`)

### Drift from the handoff (verified in the repo)
- README said version 1.8 (6); code was 1.11 (9). STATUS said 1.10; main HEAD is 6a97eba (1.11). Clean tree at start.
- `site/` is the GitHub Pages image folder (icon-96, og-image, shot-1..3): old-look art there was replaced too.
- Existing wiz-ads copy was 0.2 (real SDK); `--no-sdk` mode (0.3) already existed in `wiz-ads/sync.sh`, no build needed.
- CalibrationTest/UpdatePolicyTest/ReviewPolicyTest/AdGateTest (41 tests) were green at baseline.
- `app/src/release` manifest only removed AD_ID for the SDK: deleted, AD_ID removal moved to the main manifest.

### Decisions taken (no questions asked)
- No pure-move commit: the split into `ui/*`, `engine/*`, `data/*` was written directly in the new design.
- Handoff updated 2026-11-28 07:56 (mascot liveliness + emotion contract): Dipsy now lives on the main screen at 72 dp beside the tank details (header row, right of the edit pencil), always alive (12 fps idle, 30 fps during a reaction), 11 emotions with eyebrows, smooth ~200 ms morphs, 4 tap reactions with haptic tick, dips into the tank on every calculation, reacts to the result (happy in range, surprised at 90% or more, worried out of range, curious while waiting). Gauge liquid keeps a gentle idle wave (12 fps). Still frame only with reduce-motion, Battery Saver or unfocused window.
- Dipsy idle fps set to 12 (contract 12-15) to save CPU; one-shot reactions run at 30 fps.
- Errors stay inline text on main (12.2); worried Dipsy 72 dp is used for Find-chart no-match.
- Screenshot 8 caption "Light and dark themes" (not "Works offline"): house rules 7/9 ban offline claims.
- Chart cards show `sourceSheet` when descriptive, else the source file name. P1/P2 show 0 for charts whose data has 0 (data unchanged).
- Font cap raised 1.15 to 2.0; top bar drops the logo tile and shrinks the wordmark above 1.4x. Result number shrinks to fit (min 52 sp); at normal widths it is 84 sp in big-number mode.
- First run = Find my chart / Pick from the list / Skip; adding a chart or saving Manage ends it.
- `adfree` slot lives on its own screen name `adfree` (not in noAdScreens) so AdsSetupTest holds; generic dialogs are no-ad.
- Local release build is left unsigned when `KEYSTORE_FILE` is unset (CI path unchanged, no secrets touched).
- Icon: concept A (tank + dipstick) chosen, see `store-assets/icon-concepts/DECISION.md`. Splash branding image is a Barlow PNG (Android 12 only shows it).
- hi-IN listing text is machine translated, not native-reviewed. No hi-IN images exist, so none were added.
- New dependencies: none. Fonts: Barlow SemiBold + Bold (216 KB, OFL, from google/fonts).

### Results
- `gradle --offline :app:testDebugUnitTest :app:assembleDebug`: PASS, 73 tests, 0 failures (golden calibration 120 rows identical to 1.11).
- `gradle --offline :app:assembleRelease`: PASS, unsigned APK 1.38 MB (limit 3 MB).
- Ad SDK grep = 0; edge-to-edge deprecated-API grep = 0; release dependencies show no ads/UMP.
- Emulator wiz35 (API 35, `-gpu host`) PASS: first run + skip, dip to volume (142.5 cm = 15,000.7 L), volume to dip, stock, history, find (exact match), manage (KL filter, product names), big numbers, dark theme, Settings theme pick, privacy WebView, landscape, 200% font. Evidence in `store-assets/qa/2026-11-27/`.
- Mascot budget (idle main screen, release, emulator with host load average ~31): CPU 6-22% of one core, frame p50 17-48 ms: **NOT MET / not reliably measurable here** (contract: CPU <= 3%, no frame over 16 ms). Before Dipsy was alive: idle CPU 0.0%. Needs a real-phone check. PSS 25-31 MB (limit 110). No allocation in the draw lambda by construction (paths, brushes, strokes built once; no per-frame lists).
- Evidence for the liveliness contract: emotion sheet `store-assets/qa/2026-11-27/40-emotion-sheet.png` (11 emotions, rendered by the real code), 10 s screen recording `store-assets/qa/2026-11-27/41-main-dipsy-10s.mp4` (tap reaction + dip change on main). Cold start 1724/1796/3241 ms: FAIL vs 900 ms (heavily loaded emulator, debug-signed release without dexopt; not reproducible on a phone, not verified there).
- NOT TESTED: API 24/26 emulator (no image), 3-button navigation, TalkBack, RTL (ar), tablet, reduce-motion pass (animator scale 0), upgrade from a real 1.11 install, jank (gfxinfo sample invalid), real-phone check.
- LIBRARY-INTERNAL: Play may still list androidx.activity EdgeToEdge classes under deprecated APIs; app code has 0 calls.

---

## Earlier
Current: update 1.10 (versionCode 8), stages 2, 3, 5 done in one session.

## Completed / verified
- ads-mobile-sdk 1.6.0 -> 1.7.0 (Play Console "SDK outdated" warning). Verified: `gradle :app:assembleDebug --offline` (Gradle 8.11.1) BUILD SUCCESSFUL.
- versionCode 7 -> 8, versionName 1.9 -> 1.10.
- Added fastlane changelog `8.txt`.

## Pending
- AAB validated (2026-11-21): CI run 44870227657, 3.7 MB, package com.wizlabs.wizdipcharts, versionName 1.10, signed by CN=Wiz Labs (SHA256 4E:2E:EA:81...1F:AC), has BundleConfig + dex.
- Not tested on phone/emulator (debug build only).
- Play Console (2026-11-21): AAB 8 (1.10) uploaded to Production draft, release notes en-US set, release saved in Publishing overview. SUBMITTED for review 2026-11-21 with user approval (full rollout); status 'Changes in review', pre-review checks still running. Only warning: no native debug symbols (non-blocking).

Remaining: phone smoke test (user); verify publication once Google review completes (up to 7 days).

## Decisions taken
- Changelog text copied from wiz-fuel-density 1.6 style.

## Next stage
None. Check Play Console after review to verify 1.10 is live.

## KPIs

| Date | Installs (dashboard) | Install base | Crash rate | ANR rate | Avg rating | Source / gaps |
|---|---|---|---|---|---|---|
| 2026-12-06 | 198 | 89.6% | 0.00% | n/a | 5.00 | Play dashboard cards, last 28 d; crash from latest release card. Not read: 7-day stats, store performance, rating count, 1-3 star, D1/D7/D30, utm share |
