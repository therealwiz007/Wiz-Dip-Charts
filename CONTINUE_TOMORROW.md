# Wiz Dip Charts 2.0.0 (10): status (2026-11-28)

Everything in the old TODO list is done except real-phone checks and the items listed as NOT TESTED / FAIL in STATUS.md. Handoff update of 2026-11-28 07:56 (Dipsy liveliness + emotions, on main) is implemented. Next: Haiku publishes (HAIKU_COPY_PASTE_PROMPT.md).
User instruction: ask no questions; **Haiku publishes automatically after Sonnet finishes** (start a Haiku session with `HAIKU_COPY_PASTE_PROMPT.md` once it exists). Production rollout still needs the user's yes.

## DONE
- Ads SDK + UMP removed; `wiz-ads` 0.3 `--no-sdk` synced; `wiz-update` synced; AD_ID removed in main manifest; release/debug manifests deleted. grep ads/ump in app/src = 0. grep edge-to-edge deprecated APIs = 0.
- Theme tokens (section 10), Barlow SemiBold/Bold (216 KB), WizMotion (enterStagger, pressClick, throttled clock), predictive back kept.
- Code split: `ui/{theme,motion,mascot,main,stock,charts,settings,onboarding}`, `engine/{DipsyBrain,ProductKind}`, `data/StockHistory`. Prefs keys unchanged.
- Dipsy (Art, Pose, composable, brain) + `store-assets/mascot/dipsy*.svg/png`.
- Screens: first run (N3), main (chips, gauge hero, dip input, result card, landscape, big numbers N5), Today's stock, Stock history (N4, 7 shown, prune 30 d), Manage charts (KL filter, source), Find chart (Dipsy hint), Settings/About (theme, big numbers, privacy WebView), copy toast.
- Icon: concept A chosen (`store-assets/icon-concepts/DECISION.md`), vector adaptive + monochrome + PNG fallback (API 24-25) + `icon-512.png`; splash AVD + wordmark.
- Store art: 8 framed shots `store-assets/screenshots/1-8.png` (+ copied to fastlane en-US), raws in `store-assets/raw/`, `feature.html` + `feature-graphic-1024x500.png`, fastlane icon/feature, site images, listing text (en-US, hi-IN machine-translated), changelog `10.txt`. Privacy policy (3 copies) and site text updated.
- Version 2.0.0 (10). Release APK 1.37 MB (unsigned local; build.gradle only signs when KEYSTORE_FILE set).
- Tests: 68 unit tests, 0 failed (golden calibration 120 rows identical to 1.11, StockHistory/StockFormat, DipsyBrain, ProductKind, AdsSetup, Ads/Update policy).

## Measured (emulator wiz35 API 35, slow laptop, release signed with debug key)
- Cold start TotalTime 1724 / 1796 / 3241 ms: **FAIL vs 900 ms target** (emulator load; baseline profile not refreshed).
- Idle CPU 0.0 %; PSS 31 MB (target 110); gfxinfo jank not measured (invalid sample).
- Seen working on emulator: first run + skip, dip to volume (142.5 -> 15,000.7 L), volume to dip, stock, history, find (exact match), manage, big numbers, dark, landscape.

## TODO (in order)
1. Rebuild debug (`gradle --offline --no-daemon :app:assembleDebug`), re-check 200 % font: top bar edit (`MainScreen.kt` TopBar `bigFont`, `Wordmark` maxLines) was written, **not yet verified on device**; commit it with Components.kt.
2. Update `app/src/main/baseline-prof.txt` for new screens (cold start). Re-measure; log honestly.
3. Regression list not yet run: copy text format on device, rotation state, light/dark switch, Settings theme pick, Privacy WebView, 3-button nav, API 24/26 emulator (NOT TESTED unless an image exists), TalkBack, RTL, tablet, reduce-motion (animator scale 0), upgrade from 1.11 prefs.
4. Write `STATUS.md` top section: drift (README said 1.8; `site/` is a Pages folder; STATUS said 1.10 while code was 1.11), decisions, results. Decisions to log: skipped pure-move commit; Dipsy not on main (rule 13.9 beats 9 hero); ResultCalculated mood implemented+tested but unused on screen; screenshot 8 caption "Light and dark themes" (no "offline" claim, rule 7/9); P1/P2 show 0 for charts without them (data unchanged); font cap raised 1.15 -> 2.0; feature graphic uses real result "142.5 cm -> 15,000.7 L"; first-run = Find / Pick / Skip; adfree slot screen `adfree`; LIBRARY-INTERNAL edge-to-edge classes unknown until Play scan; README version line + changelog + remove old yellow text.
5. README: fix version line, new design, changelog 2.0.0, remove "Works offline" and ad-SDK-linked lines.
6. `CAPTIONS.md` rewrite for the 8 shots; `store-assets/qa/2026-11-27/` already holds QA captures.
7. Write `SONNET_TO_HAIKU.md` (handoff section 29, real numbers) and `HAIKU_COPY_PASTE_PROMPT.md` (section 30 template, all placeholders filled: SHA, version 2.0.0 (10), min 24 / target 36 / compile 36, tests 68/0, etc.).
8. Commit (`chore(release): 2.0.0 (10)`, `docs: SONNET_TO_HAIKU and Haiku prompt`), `git push -u origin redesign/wiz-dip-charts-v2.0.0` (no merge, no force).
9. Start Haiku session with the finished prompt (user asked for automatic publish, no questions).

## How to resume
Emulator: `~/Library/Android/sdk/emulator/emulator -avd wiz35 -gpu host -no-snapshot-save -no-audio` (cold start of the debug app takes 25-50 s here; wait). Demo data: `adb shell am start -n com.wizlabs.wizdipcharts/.MainActivity --es seed demo --es screen main|stock|history|find|manage|about [--ez big true] [--ei theme 2]` (debug build only). Re-frame shots: `python3 tools/store-art/make_shots.py`; icons: `sh tools/store-art/make_icons.sh`.
Build: `~/.local/opt/gradle-8.11.1/bin/gradle --offline --no-daemon :app:testDebugUnitTest :app:assembleDebug`.
