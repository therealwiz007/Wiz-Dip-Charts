# PRE_PUBLISH_CHECK Wiz Dip Charts 2.2.2 (14): app-side only
Sonnet 2026-12-23. Written at repo root because store-assets/ is locked. Emulator wiz35 API 35, debug build. QA shots (0.5-0.33 scale): `qa/2026-12-23/`.
Install check (dumpsys): `versionCode=14 / versionName=2.2.2` after every install (lastUpdateTime 2026-12-23 02:2x, see STATUS.md).

| # | Item | Result | Evidence |
|---|---|---|---|
| 1 | Version bump + changelog (en-US, hi-IN `14.txt`, <=500 chars) | PASS | build.gradle.kts, fastlane changelogs/14.txt, README line |
| 2 | Edge-to-edge helper in every activity (no enableEdgeToEdge / EdgeToEdge.enable) | PASS | grep app src = 0; MainActivity + DipApp use WizEdgeToEdge.kt |
| 3 | APK dexdump callers of setStatusBarColor / setNavigationBarColor / DividerColor / SHORT_EDGES / EdgeToEdge | PASS | 0 hits in app code; only androidx.core compat internals call setDecorFitsSystemWindows / getSystemWindowInset* (library-internal, same as PDF Master pilot) |
| 4 | Theme attrs statusBarColor / navigationBarColor / windowTranslucent* | PASS | grep res = 0 |
| 5 | Update card inset (master UpdateUi, WindowInsetsCompat, no getSystemWindowInsetBottom in app source) | PASS | cards clear the bar with 3-button and gesture nav (shots) |
| 6 | Insets on screens: light/dark, gesture + 3-button, keyboard open | PASS | shots in qa/2026-12-23 |
| 7 | Unit tests | PASS | 109 unit tests green (GoldenCalibration byte-identical) |
| 8 | Release build (R8 minify + shrinkResources) | PASS | assembleRelease OK, unsigned APK 1,590,086 B; lintVital skipped offline (lint-gradle not cached) |
| 9 | No new permission | PASS | manifest untouched |
| 10 | HARD LOCK: `git diff --stat main..HEAD -- fastlane store-assets` shows only the new changelogs | PASS | see below |
| 11 | Calculations / data unchanged | PASS | golden/charts tests green, no engine file touched |
| 12 | API 26-29 path of the update card inset (WindowInsetsCompat fallback) | NOT TESTED | no API <30 image run |
| 13 | TalkBack, tablet/landscape, font 1.3/2.0 re-pass, RTL, airplane | NOT TESTED | not in scope of a display fix |
| 14 | CI AAB signer + Play pre-launch report + edge-to-edge/R8 recommendations after upload | Haiku | |

| 15 | ChartRequest REQUEST_EMAIL = valvetecho77@gmail.com (ChartRequestTest) | PASS | test green |

```
$ git diff --stat main..HEAD -- fastlane store-assets
 fastlane/metadata/android/en-US/changelogs/14.txt | 1 +
 fastlane/metadata/android/hi-IN/changelogs/14.txt | 1 +
 2 files changed, 2 insertions(+)
```
