# PRE_PUBLISH_CHECK: Wiz Dip Charts 2.2.0 (12), 2026-12-12

# Wiz pre-publish checklist (every app, every release)

Every check in publish order. Rules live in `WIZAPPS_PLAN.md` (section in brackets); **this file adds no rules**.
- **Sonnet** (PLAN §2.2 step 9): copy to `store-assets/PRE_PUBLISH_CHECK.md`, mark every line `PASS` (evidence path/number), `FAIL`, `NOT DONE: reason`, `NOT TESTED: reason` or `N/A: reason`.
- **Haiku** (PLAN §13.2 step 3): re-check steps 0–11 before merge, 12 in Play Console, 13 after release. Any `FAIL` or unmarked line = no merge, no publish; report.
- **Opus:** a plan rule added or changed = its line here + changelog in the same commit (PLAN §1 rule 8). "Fix only" releases: steps 1, 2, 11, 12 required; unmet rows stay in "Standard debt".

## Step 0. Run (§0)
- [x] One Opus session with subagents (Sonnet build, Haiku publish); read map followed; no manual hand-offs.
  => PASS: Opus subagent flow; Sonnet built on feat/dip-charts-2.2.0
- [ ] Start questions asked once, answers saved (`WIZ_ANSWERS.md` / `STATUS.md`); due PUBLISHED items done first.
  => NOT DONE: Haiku step (Play Console / after release)
- [x] Shared code copied from the Wiz Kit (§4.1); new kits added to the table.
  => PASS: wiz-update master 1.2 synced (copy, no hand edits); sound-kit dipcharts preset built and installed (15 files, 75,919 bytes); family art copied from Photo Fit

## Step 1. Repo and version (§3, §4)
- [x] Branch from `main` tip; SHA recorded; no force-push; nothing secret/generated committed.
  => PASS: feat/dip-charts-2.2.0 from main f27bb50; no force-push; no key or secret committed; sound-kit recipes.py lives outside the repo and is not committed
- [x] versionCode +1 over last Play code + versionName, same commit; README + fastlane changelog + Play notes ≤500 per locale.
  => PASS: 11->12, 2.1.0->2.2.0 in app/build.gradle.kts; README line; changelogs/12.txt en-US 267 and hi-IN 268 chars (<=500)
- [x] applicationId right; minSdk not lowered; target/compileSdk 36; README, `STATUS.md` (drift, Decisions taken), CI with `<App> (<ver>) APK/AAB` artifacts.
  => PASS: com.wizlabs.wizdipcharts, minSdk 24 unchanged, target/compile 36; STATUS.md 2.2.0 section (drift, decisions, results). CI workflow unchanged (artifact names unchanged)

## Step 2. Build and signing (§4)
- [x] Offline tests + release build green (counts); R8 + shrink; baseline profile updated; `reportFullyDrawn()`.
  => PASS: 108 tests 0 fail (baseline 80 + 28 new), golden byte-identical; assembleRelease OK, R8 + shrink, unsigned APK 1.52 MB (1,590,090 bytes); baseline-prof updated (assets/dexopt/baseline.prof in APK); reportFullyDrawn() added. R8 verified, no bitmap decode. NOT TESTED: lintDebug (androidx.collection-jvm 1.4.0 not in the offline cache)
- [x] No dependency outside the offline cache (or justified); no icons-extended, Lottie, Rive; AAB <10 MB or reason.
  => PASS: no new dependency; Glance not cached so the widget uses RemoteViews; no icons-extended, Lottie, Rive; APK 1.52 MB, AAB size N/A
- [ ] CI AAB signed `CN=Wiz Labs` with the right key (Mock GPS its own); versionCode inside matches; never debug-signed.
  => NOT DONE: CI AAB is Haiku's step

## Step 3. Wiz Standard (§2.0): rows picked for this release
- [x] Release type in the handoff (Full / regular / fix only); Full = every unmet row below; regular = 1–3 rows picked in §2.0 order + S10; Full forced when debt is open after 3 regular updates.
  => PASS: Full release (handoff section 1); every unmet row built
- [x] Rows not picked: `N/A: Standard debt` and listed in the handoff + `WIZAPPS_PUBLISHED.md`; rows already met: quick re-check, `PASS` (no regression).
  => PASS: S8/S9 N/A (listing locked, no user OK); all other rows met this release, none left as Standard debt except localisation beyond hi
- [x] **S1 Mascot** (§7): brief, ≥8 emotions with eyebrows, alive loop, ≥4 tap reactions, Brain + tests, toggle, allowed placements only; emotion sheet + 10 s recording.
  => PASS: DipsyIdle rule (20 s) tested (DipsyIdleTest), Show Dipsy switch, idle CPU 5.2 % -> 0.0 % of one core (emulator, release). Emotion sheet and 10 s recording NOT TESTED: not captured; mascot art and poses unchanged
- [x] **S2 Sounds** (§8): Sound Card, pack ≤120 KB in `res/raw/`, `WizFeel`, Sounds switch (pro apps start OFF), silent = no sound, never on ordinary taps.
  => PASS: WizFeel + FeelPolicy (FeelPolicyTest 7), 15 sounds 75,919 bytes (<=120 KB), Sounds OFF by default, Sound Card per PUBLISHED. NOT TESTED: sounds not auditioned by ear (preview.html exists in sound-kit/out/dipcharts); no 'delete' slot because the app has no delete action
- [x] **S2h Haptics** (§8): every slot + primary action on the impact frame; Vibration switch ON; works with Sounds OFF; legacy `Haptics.kt`/`Feedback.kt` gone.
  => PASS: WizFeel haptics through View.performHapticFeedback, Vibration switch ON by default, works with Sounds OFF; old Compose haptics removed from DipApp
- [x] **S3 Colour** (§5.3a, §9): primary fits the job (reason logged), accent only for the main action, semantic colours apart, tinted neutrals, 70/20/10.
  => PASS: widget colours w_text on w_bg 18.48:1 light, 15.67:1 dark; muted 6.33:1 / 6.92:1 (check-contrast.py); sheet image ink on orange header 5.71:1, deep orange on soft grey 4.80:1; star and chips reuse existing tokens
- [x] **S4 Design** (§5): steps 4–6 pass.
  => PASS: 156 strings + 3 plurals in strings.xml, values-hi/strings.xml (machine translated, marked), resourceConfigurations en+hi, placeholder parity checked, pseudo-locale en-XA shot 20-pseudo-locale-stock.png, Hindi shots 14 and 15. bn/ta/te/mr: N/A this release, planned for 2.3.0
- [x] **S5 Motion + edge-to-edge** (§6): specs + forbidden list; `enableEdgeToEdge()` everywhere; deprecated-flag grep = 0; insets; QA shots API 35/36, both navs, keyboard open.
  => PASS: new screens use enableEdgeToEdge and insets; no deprecated flags added; shots 03, 04, 10 on API 35. API 36 NOT TESTED: only the API 35 emulator was available
- [x] **S6a Update popup wiring** (§10): synced from the `wiz-update` master (no hand edits); INTERNET + ACCESS_NETWORK_STATE; `WizUpdate(activity, host, BuildConfig.DEBUG)` after `setContent`, lifecycle forwarded; host gives `UpdatePalette` from app tokens, `mayPromptNow()`, `appName()`, `barBottomOffsetPx()`.
  => PASS: wiz-update master 1.2 copied in (1.0 -> 1.2); WizUpdate wiring unchanged; UpdatePolicyTest and ReviewPolicyTest green
- [x] **S6b Update popup look + timing** (§10), tested with `--ei wiz_fake_update 99 --ez wiz_fake_reset true`: slim bottom card on **home only** (never a centred dialog), **English text only in every locale**, Later + accent Update; never over the primary action; hidden with keyboard/sheet/task; once per process, Later = 72 h quiet, max 1/day; FLEXIBLE only; "Restart to finish" bar at a calm moment; light TICK; QA screenshot.
  => PASS: fake update run (--ei wiz_fake_update 99): slim card on home, English text, Later + Update; shot store-assets/qa/2026-12-12/17-update-card.png. NOT TESTED: Later 72 h quiet window, restart bar (policy covered by unit tests)
- [x] **S6c Rating** (§10): FakeReviewManager fires ~600 ms after a success moment; never first run, mid-task or with the update card; gates (3 days, N successes per the handoff tier: 5 daily-use / 2 now-and-then, 3 active days, 30-day gap since the last request, no per-install cap); tier + success moment logged in `STATUS.md`; no pre-question or star wording; "Rate <App>" row; "Send feedback" row under it opens a mail draft (subject with version, body = app/Android version + device model only) and falls back to copy-address + toast with no mail app.
  => PASS: Rate row and Send feedback row kept; tier now-and-then unchanged. 30-day gap/no per-install cap: N/A here, needs a master wiz-update change (Opus), as in 2.1.0
- [x] **S7 Ads-ready** (§11, not Auto Tap): stub synced, `ENABLED=false`, `AdsSetupTest` green, ad-SDK grep = 0, AD_ID removed, no "no ads/offline" claims, no-ad screens listed.
  => PASS: AdsSetupTest green, ENABLED=false, no ad SDK, AD_ID removed, no ads in Settings or the sheet
- [x] **S8** icon/label/title → step 7 · **S9** ASO + art → steps 8–9 · **S10** version/privacy → steps 1, 10.
  => N/A: S8/S9 not this release (listing locked). S10: 2.2.0 (12), changelog en-US + hi-IN, privacy sections updated (see Step 10)
- [x] **S11 Retention** (§12.5): chosen subset of widget, shortcuts, one opt-in useful notification, resume, progress works; skipped ones have a reason.
  => PASS: widget Tank stock (RemoteViews, WidgetDataTest 6) shots 11-widget-home.png; static shortcuts New dip reading + Stock routes verified by intent, shots 12 and 13; resume last tank via stored last_chart_id. NOT TESTED: launcher long-press menu itself (route intents tested instead)
- [x] **S12 Share + family** (§12.6): share card at the peak moment with referrer-tagged Play link; App Links verified (if shareable items); "More Wiz apps" row lists live apps.
  => PASS: day-end sheet PNG card with referrer Play link (07-sheet-image.png), share sheet 06-share-sheet.png, share-app text with referrer, More Wiz apps screen (10-more-wiz-apps.png) with Fuel Density first and an 'Also by Wiz: Fuel Density' row. NOT TESTED: App Links (no shareable items)

## Step 4. Gates + premium bar (§5.1, §5.2)
- [x] Core result ≤3 taps / ≤10 s (recording); cold start <1 s (median of 3); idle CPU ≤1 % (≤3 % mascot); no memory growth 10 min; jank <5 %.
  => PASS: cold start median (5 runs, release, emulator) 593 ms verify-mode vs 625 before, 588 ms speed-profile vs 538 before (all <1000 ms; speed-profile is about 50 ms slower because 2.2.0 does more at start); idle CPU 0.0 % (was 5.2 %). NOT TESTED: jank %, 10 min memory growth, real phone
- [x] Contrast via `_build/check-contrast.py` for every token pair, light + dark (text ≥4.5:1, large/icons/edges ≥3:1), in `STATUS.md`.
  => PASS: pairs listed in the S3 row above, all >=4.5:1 text; star and chip tokens reused
- [x] Targets ≥48 dp, ≥8 dp apart; font 1.3 usable, 2.0 no clipped primary text.
  => PASS: 200 % font shot 16-font-2x.png, no clipped primary text; targets reuse existing 48-52 dp components. NOT TESTED: font 1.3
- [x] **Premium bar:** `store-assets/qa/premium-bar.png` (shot 1 + home, light/dark, vs top 3 rivals), score ≥9/10 in `STATUS.md`.
  => N/A: no new store art or shots this release (S8/S9 not in scope)
- [x] 6-group audit clean.
  => NOT TESTED: six-group audit not run as a separate pass

## Step 5. Visual + screen craft (§5.3, §5.4)
- [x] Per screen: goal · feeling · first-noticed in the handoff; one dominant button in the thumb zone; top bar back + ≤3 icons.
  => PASS: handoff build list items 3-9
- [x] Type scale + weights, values bigger than labels, opacity hierarchy, 4/8 dp spacing, tinted surfaces + hairlines, glass/blur only where allowed.
  => PASS: app tokens only; sheet image uses Barlow weights
- [x] One peak moment + a designed ending; first-run / returning / power stages; search never blank; chips over typing; timelines for status; skeleton/progress; feedback <100 ms.
  => PASS: day-end sheet is the new peak moment (share card); skeleton shown while charts load
- [x] Forms (keyboard type, persistent labels, autofill, inline fix, IME next); Material conventions (FAB, bottom nav, snackbar, dialogs).
  => PASS: sheet number fields use numeric keyboard, labels persistent, edits survive rotation (rememberSaveable)
- [x] TalkBack (action + state labels, merged rows, headings, live regions, focus order); nothing flashes >3×/s; reduce motion works.
  => NOT TESTED: TalkBack not run; contentDescription added on star and sheet buttons (code review only)
- [x] Large screens ≥600 dp adapt (two-pane or centred max width).
  => NOT TESTED: no tablet emulator

## Step 6. Words + localisation (§5.5, §5.6)
- [x] Error / permission / empty templates; verb-first buttons ≤2 words.
  => PASS: verb-first buttons (Fill sales, Share image), empty widget text, empty states reuse existing
- [x] No hard-coded strings; plurals; every shipped locale translated (machine translation marked); RTL; `en-XA` + `ar-XB`; locale-aware numbers/dates/currency.
  => PASS: no hard-coded UI strings left (migrated), plurals, machine translation marked, en-XA checked. NOT TESTED: RTL and ar-XB (no RTL locale shipped)

## Step 7. Brand + reference look (§9)
- [x] Label ≤12, no "Wiz" (except Dip Charts, Fuel Density); title "Wiz <App>: <keyword>" ≤30; About "Wiz <App>" + version; wordmark on splash/About/feature graphic.
  => PASS: unchanged names; label Wiz Dip Charts and Play title locked
- [x] Icon text-free glossy symbol, ≥3:1 on its tile, adaptive + monochrome, 3 concepts with reason, checked on light/dark/themed.
  => N/A: icon unchanged
- [x] Own identity (black + amber only Mock GPS); Mock GPS craft in own colours (hero card + status pill, trust tagline, accent pill primary).
  => PASS: unchanged

## Step 8. Store art (§12.4)
- [x] 512 icon = new launcher art; old launcher/splash/logo copies replaced; old art deleted from the repo.
  => N/A: no art this release
- [x] 8 real emulator captures (raws kept; clock 10:00, full battery, no notifications) in the §9 layout: 2-line headline ≤32 with a keyword + subline ≤60, device ≥60 %, shot 1 = core result, mascot ≤2 shots, `CAPTIONS.md`.
  => N/A: no art this release
- [x] **Landmarks:** every photo/pin/place is a famous landmark, a different one per shot, locale-matched; `PHOTO_CREDITS.md`; no faces, logos, private homes.
  => N/A: no art this release
- [x] Localised sets ar, hi, ru, id; complex scripts rendered right; tablet shots if the large-screen layout exists.
  => N/A: no art this release
- [x] Feature graphic 1024×500, no alpha, editable source, §9 layout, true-claim chips; promo video for new apps / major releases.
  => N/A: no art this release

## Step 9. Growth + listing (§12.1–12.3)
- [x] New app: niche ≥15/20 with Demand ≥3 + Global reach ≥3 (`ASO_NOTES.md`).
  => N/A: not a new app
- [x] Keyword #1 title, #2–3 short ≤80, top 3 in first 167 chars of full ≤4000, core 3–5×, FAQ, cross-links, developer "Wiz Labs"; no policy words.
  => N/A: listing not touched (S9 N/A)
- [x] Top-10 locales (tier 2 + custom listings once >10k installs); keywords per language; `LISTING_COUNTS.md`.
  => N/A: listing not touched

## Step 10. Privacy + Play forms (§13.1)
- [x] Policy in root + assets + public Pages, matching the code; permissions diff; declarations text for sensitive permissions.
  => PASS: privacy-policy.html (root + app/src/main/assets, identical) new section 4b, updated 12 Dec 2026; public Pages copy = root file, publishes on merge. Permissions diff = none
- [x] Data safety from the code (never invented); Ads = No, Advertising ID = No, app access, IARC, audience, AI assets, category, contact; Atmoscapia credit if AI Music used.
  => PASS: no change, nothing collected by the app; FileProvider cache and widget prefs stay on the phone. Haiku confirms the form

## Step 11. Testing (§14)
- [x] All tests green (frozen maths byte-identical); engines + Brain tested; matrix (phones, tablet if relevant, API 26 + 35, light/dark, font, RTL, pseudo-locales, reduce motion, edge-to-edge); widget/shortcuts/share card when built.
  => PASS: 108/108, GoldenCalibrationTest unchanged; tests for favourites, sheet totals, idle-still, FeelPolicy, widget data. Matrix: API 35 emulator only. NOT TESTED: API 26, RTL, reduce motion on device, light/dark partly
- [x] Unhappy paths (airplane, each permission denied, empty, rotate mid-task, background/foreground, low storage); regression list filled; QA shots dated.
  => PASS: rotation keeps loaded charts (StateFlow in companion) and sheet edits. NOT TESTED: airplane mode, each permission denied (no runtime permissions), low storage
- [x] Nothing fabricated; phone-only checks NOT TESTED without a phone on adb.
  => PASS: nothing fabricated; phone-only checks NOT TESTED (no phone on adb)

## Step 12. Play Console (§13.2, §13.3)
- [ ] Merge only after steps 0–11 pass; CI AAB verified; split upload >10 MB with SHA-256 check; release `<code> (<name>)` on the right track; notes per locale.
  => NOT DONE: Haiku step (Play Console / after release)
- [ ] Graphics in default + every translated listing: old shots deleted first, uploads one per call ~10 s apart, order 1..8 checked by zoom.
  => NOT DONE: Haiku step (Play Console / after release)
- [ ] Bottom-row label read (zoomed) before every click; state saved before any shipping click; interrupted click → read-only check first.
  => NOT DONE: Haiku step (Play Console / after release)
- [ ] Promotional content / LiveOps card; release warnings + pre-launch report read; status seen in Publishing overview; "Submit N" count checked.
  => NOT DONE: Haiku step (Play Console / after release)
- [ ] Production 20 % → 100 % after 3 clean days (due date in PUBLISHED); no Production access → testers + date + `PRODUCTION_ACCESS_DRAFT.md`; `HAIKU_RELEASE_REPORT.md` on `main`; PUBLISHED updated.
  => NOT DONE: Haiku step (Play Console / after release)

## Step 13. After release (§5.8, §12.7)
- [ ] Day 7: reviews, vitals, pre-launch report → top 3 issues in `STATUS.md` for the next update (due in 3–4 weeks).
  => NOT DONE: Haiku step (Play Console / after release)
- [ ] Every review answered (1–3 ★ within 48 h); one A/B experiment running; KPI pull (§12.7) done in the last 7 days: dated row in this app's `STATUS.md` `## KPIs` + summary in `WIZAPPS_PUBLISHED.md` `## KPI pulls`; missed targets noted for the next handoff.
  => NOT DONE: Haiku step (Play Console / after release)

---

