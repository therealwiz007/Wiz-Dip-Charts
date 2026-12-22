# Wiz Dip Charts STATUS

## 2026-12-23 - v2.2.2 (versionCode 14) branch fix/dip-charts-2.2.2 (base main a5442ee, contains 2.2.1 (13)), app-side only

- Done: WizEdgeToEdge.kt (copy of the PDF Master helper) replaces enableEdgeToEdge in MainActivity and DipApp; master wiz-update UpdateUi fixed (WindowInsetsCompat) and copied here. REQUEST_EMAIL already valvetecho77 (ChartRequestTest green).
- Kept: all calculations and data, R8 settings, no new permission. HARD LOCK respected: fastlane diff = changelogs/14.txt only (13.txt of 2.2.1 left as is, it was never uploaded); store-assets untouched.
- Tests 109/109 green. Emulator wiz35 API 35 debug: dumpsys versionCode=14 versionName=2.2.2 (lastUpdateTime 2026-12-23 02:26:26); first-run + main screen light/dark, gesture + 3-button, fake update card clears the bar. Shots qa/2026-12-23/. NOT TESTED: API 24-29, TalkBack, tablet, keyboard sheets. Checklist PRE_PUBLISH_CHECK_DipCharts.md.
- Decision: lintVitalRelease skipped offline (lint-gradle not cached).

## 2.2.0 (12) full release, 2026-12-12 (branch `feat/dip-charts-2.2.0` from main f27bb50)

### Drift
- Handoff said Glance or RemoteViews: Glance is not in the offline cache, so the widget is RemoteViews.
- `lintDebug` cannot run offline (androidx.collection-jvm 1.4.0 not cached): lint NOT TESTED.
- wiz-update copy was 1.0 (app); synced to master 1.2 (bottom update card, English only).
- "Resume last tank" was already met by the stored `last_chart_id`; no new code beyond routing.

### Decisions taken
- Charts load on Dispatchers.IO (Calibration maths untouched) with a skeleton first; state survives rotation in a companion StateFlow.
- Idle rule: Dipsy (12 fps) and the gauge idle wave go still 20 s after the last touch or event (`DipsyIdle`); any touch wakes them (throttled to 1/s).
- Favourites: star on the main tank, Manage charts and Find chart; favourites first inside each match tier in Find chart.
- Day-end sheet: Opening = last saved day; Receipts and Sales typed by the user; "Fill sales" is an editable suggestion; share = PNG drawn with android.graphics (no BitmapFactory), FileProvider from cacheDir/share, footer carries the calibration-certificate line and "Not affiliated with IOCL, BPCL, HPCL or any oil company" (company names appear in chart sources).
- WizFeel: Sounds OFF by default, Vibration ON, Show Dipsy ON. Sound kit preset `dipcharts` (seed kept, not auditioned by ear); the "delete" slot was dropped (no delete action). `recipes.py` additions live outside the repo and are not committed.
- Widget uses its own prefs file (`tankdip_widget`), written debounced from DipState; it never parses charts.
- "New dip reading" shortcut opens the main screen and focuses the dip box.
- Hindi is machine translated (marked). Units cm and L stay Latin; product names and suggestion chips stay English (ProductKind matches English); chooser titles and chart-request mail text stay English.
- bn/ta/te/mr are NOT DONE: planned for 2.3.0.

### Results
- Tests: 109 pass, 0 fail (80 baseline + DipsyIdle 5, Favourites 4, DaySheet 7, FeelPolicy 7, WidgetData 6); GoldenCalibration byte-identical. Debug + release build PASS, unsigned release APK 1.52 MB (1,590,090 bytes); sounds 15 files, 75,919 bytes. R8 verified, no bitmap decode.
- Emulator wiz35 API 35, release, debug-signed (version check 2.2.0 / 12 after every install): cold start median of 5, verify mode 625 ms (2.1.0) -> 593 ms; speed-profile 538 ms (2.1.0) -> 588 ms. Idle CPU over 10 s after 28 s: 5.2 % -> 0.0 % of one core. PSS about 27 -> 29 MB.
- Permissions: unchanged (INTERNET, ACCESS_NETWORK_STATE). New manifest items: FileProvider (not exported), widget receiver (not exported), static shortcuts.
- Shots: `store-assets/qa/2026-12-12/` (01-20, 0.5 scale). Contrast checked (see PRE_PUBLISH_CHECK S3).
- NOT TESTED: lint (offline), jank %, 10 min memory growth, API 26 and API 36, RTL, tablet, TalkBack, real phone, launcher long-press menu (route intents tested), sounds by ear, font 1.3.
- NOT DONE: bn/ta/te/mr languages (2.3.0); CI AAB, Play Console steps (Haiku).

---
## 2.1.0 (11) chart request, 2026-12-06/07 (branch `feat/chart-request-2.1.0`)

### Drift
- `Calibration.kt` is at `wizdipcharts/` (handoff said `engine/`). Root `build.gradle.kts` pinned AGP 8.9.2 (not cached): set 8.9.1 (PLAN cached version). Offline build also failed on uncached transitive deps (tracing 1.0.0, lifecycle-common-java8 2.6.2 ...): one online warm-up build was needed, then fine.
- hi-IN `title.txt` unchanged (27 chars); only en-US title changed to match Play.
- Review gate: master `wiz-update` still has 90-day gap and MAX_ASKS 3 (PLAN says 30-day, no cap): not changed (master is Opus's).

### Decisions taken
- Mail intents tried in order: ACTION_SEND+type+SENDTO selector, then ACTION_SENDTO mailto + EXTRA_STREAM, then plain ACTION_SEND. The handoff's first form returns -91 (not resolved) against Gmail on the emulator because the typed main intent's MIME is checked against Gmail's mailto filter.
- No-mail fallback: copy address to clipboard and show the app's own toast "Email copied: valvetecho77@gmail.com".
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

## KPIs 2026-12-22 (Haiku pull)

| Date | Production (live) | Alpha / closed | Review / publishing | Installs 28 d (card) | Device acq. 28 d | Conversion 90 d | Avg rating | Crash | ANR | Vitals recs | Gaps |
|---|---|---|---|---|---|---|---|---|---|---|---|
| 2026-12-22 | 12 (2.2.0) install base 82.61 % since Dec 12 | Closed testing 1.0: 5 (1.7) 0.00 % | no unpublished changes | 205 | 283 (+335 %) | 63.12 % | 5.00 | dashboard n/a; vitals 0.00 % | vitals 0.00 % | 3: edge-to-edge display / deprecated edge-to-edge APIs / R8 | MAU 273 |

