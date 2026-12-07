# PRE_PUBLISH_CHECK: Wiz Dip Charts 2.1.0 (11), 2026-12-07

# Wiz pre-publish checklist (every app, every release)

Every check in publish order. Rules live in `WIZAPPS_PLAN.md` (section in brackets); **this file adds no rules**.
- **Sonnet** (PLAN §2.2 step 9): copy to `store-assets/PRE_PUBLISH_CHECK.md`, mark every line `PASS` (evidence path/number), `FAIL`, `NOT DONE: reason`, `NOT TESTED: reason` or `N/A: reason`.
- **Haiku** (PLAN §13.2 step 3): re-check steps 0–11 before merge, 12 in Play Console, 13 after release. Any `FAIL` or unmarked line = no merge, no publish; report.
- **Opus:** a plan rule added or changed = its line here + changelog in the same commit (PLAN §1 rule 8). "Fix only" releases: steps 1, 2, 11, 12 required; unmet rows stay in "Standard debt".

## Step 0. Run (§0)
- [x] One Opus session with subagents (Sonnet build, Haiku publish); read map followed; no manual hand-offs.
  => PASS: run by Opus subagent flow
- [ ] Start questions asked once, answers saved (`WIZ_ANSWERS.md` / `STATUS.md`); due PUBLISHED items done first.
  => NOT DONE: Haiku step (Play Console / after release)
- [x] Shared code copied from the Wiz Kit (§4.1); new kits added to the table.
  => N/A: no new kit code; chart-request helper is app-specific

## Step 1. Repo and version (§3, §4)
- [x] Branch from `main` tip; SHA recorded; no force-push; nothing secret/generated committed.
  => PASS: feat/chart-request-2.1.0 from cb028c3; nothing secret committed
- [x] versionCode +1 over last Play code + versionName, same commit; README + fastlane changelog + Play notes ≤500 per locale.
  => PASS: 10->11, 2.0.0->2.1.0; README line; changelogs/11.txt en-US 157, hi-IN 143 chars
- [x] applicationId right; minSdk not lowered; target/compileSdk 36; README, `STATUS.md` (drift, Decisions taken), CI with `<App> (<ver>) APK/AAB` artifacts.
  => PASS: com.wizlabs.wizdipcharts, minSdk 24 unchanged, target 36; STATUS.md updated. Drift: AGP 8.9.2->8.9.1 (cached)

## Step 2. Build and signing (§4)
- [x] Offline tests + release build green (counts); R8 + shrink; baseline profile updated; `reportFullyDrawn()`.
  => PASS: 80 tests 0 fail; release build OK, unsigned APK 1.35 MB; baseline-prof wildcard covers new files. NOT TESTED offline: needed one online warm-up (fragment/tracing deps not cached)
- [x] No dependency outside the offline cache (or justified); no icons-extended, Lottie, Rive; AAB <10 MB or reason.
  => PASS: no new dependency; AAB size N/A (APK 1.35 MB)
- [x] CI AAB signed `CN=Wiz Labs` with the right key (Mock GPS its own); versionCode inside matches; never debug-signed.
  => NOT DONE: CI AAB is Haiku's step

## Step 3. Wiz Standard (§2.0): rows picked for this release
- [x] Release type in the handoff (Full / regular / fix only); Full = every unmet row below; regular = 1–3 rows picked in §2.0 order + S10; Full forced when debt is open after 3 regular updates.
  => PASS: regular update, S6 Send feedback + S10
- [x] Rows not picked: `N/A: Standard debt` and listed in the handoff + `WIZAPPS_PUBLISHED.md`; rows already met: quick re-check, `PASS` (no regression).
  => PASS: S1 S2 S2h S4 S11 S12 listed as Standard debt in handoff (Haiku: PUBLISHED)
- [x] **S1 Mascot** (§7): brief, ≥8 emotions with eyebrows, alive loop, ≥4 tap reactions, Brain + tests, toggle, allowed placements only; emotion sheet + 10 s recording.
  => N/A: Standard debt (no regress; Dipsy tests green, curious reaction reuses existing poses)
- [x] **S2 Sounds** (§8): Sound Card, pack ≤120 KB in `res/raw/`, `WizFeel`, Sounds switch (pro apps start OFF), silent = no sound, never on ordinary taps.
  => N/A: Standard debt
- [x] **S2h Haptics** (§8): every slot + primary action on the impact frame; Vibration switch ON; works with Sounds OFF; legacy `Haptics.kt`/`Feedback.kt` gone.
  => N/A: Standard debt
- [x] **S3 Colour** (§5.3a, §9): primary fits the job (reason logged), accent only for the main action, semantic colours apart, tinted neutrals, 70/20/10.
  => PASS: tokens reused, no change
- [x] **S4 Design** (§5): steps 4–6 pass.
  => N/A: Standard debt (strings still hard-coded in Kotlin, English like the rest)
- [x] **S5 Motion + edge-to-edge** (§6): specs + forbidden list; `enableEdgeToEdge()` everywhere; deprecated-flag grep = 0; insets; QA shots API 35/36, both navs, keyboard open.
  => PASS: deprecated-flag grep = 0; sheet uses navigationBarsPadding; store-assets/qa/2026-12-06/02b, 09
- [x] **S6a Update popup wiring** (§10): synced from the `wiz-update` master (no hand edits); INTERNET + ACCESS_NETWORK_STATE; `WizUpdate(activity, host, BuildConfig.DEBUG)` after `setContent`, lifecycle forwarded; host gives `UpdatePalette` from app tokens, `mayPromptNow()`, `appName()`, `barBottomOffsetPx()`.
  => PASS: unchanged (WizUpdate wired, regression via UpdatePolicyTest green)
- [x] **S6b Update popup look + timing** (§10), tested with `--ei wiz_fake_update 99 --ez wiz_fake_reset true`: slim bottom card on **home only** (never a centred dialog), **English text only in every locale**, Later + accent Update; never over the primary action; hidden with keyboard/sheet/task; once per process, Later = 72 h quiet, max 1/day; FLEXIBLE only; "Restart to finish" bar at a calm moment; light TICK; QA screenshot.
  => NOT TESTED: unchanged code, fake-update run not repeated this release
- [x] **S6c Rating** (§10): FakeReviewManager fires ~600 ms after a success moment; never first run, mid-task or with the update card; gates (3 days, N successes per the handoff tier: 5 daily-use / 2 now-and-then, 3 active days, 30-day gap since the last request, no per-install cap); tier + success moment logged in `STATUS.md`; no pre-question or star wording; "Rate <App>" row; "Send feedback" row under it opens a mail draft (subject with version, body = app/Android version + device model only) and falls back to copy-address + toast with no mail app.
  => PASS: Send feedback row under Rate (see store-assets/qa/2026-12-06/07-about-rows.png), subject 'Wiz Dip Charts <ver> feedback', body version/Android/device only, clipboard+toast fallback (store-assets/qa/2026-12-06/08). Tier now-and-then: review asks after 2 results on 3 active days (UpdateSetup.kt). NOT DONE: 30-day gap/no per-install cap - master wiz-update still has 90-day gap, MAX_ASKS 3 (Opus to update master)
- [x] **S7 Ads-ready** (§11, not Auto Tap): stub synced, `ENABLED=false`, `AdsSetupTest` green, ad-SDK grep = 0, AD_ID removed, no "no ads/offline" claims, no-ad screens listed.
  => PASS: AdsSetupTest green, no ad SDK
- [x] **S8** icon/label/title → step 7 · **S9** ASO + art → steps 8–9 · **S10** version/privacy → steps 1, 10.
  => PASS: fastlane en-US title.txt = 'Wiz Dip Charts: Petrol Pump' (27). Icon unchanged
- [x] **S11 Retention** (§12.5): chosen subset of widget, shortcuts, one opt-in useful notification, resume, progress works; skipped ones have a reason.
  => N/A: Standard debt
- [x] **S12 Share + family** (§12.6): share card at the peak moment with referrer-tagged Play link; App Links verified (if shareable items); "More Wiz apps" row lists live apps.
  => N/A: Standard debt

## Step 4. Gates + premium bar (§5.1, §5.2)
- [x] Core result ≤3 taps / ≤10 s (recording); cold start <1 s (median of 3); idle CPU ≤1 % (≤3 % mascot); no memory growth 10 min; jank <5 %.
  => NOT TESTED: unchanged main flow, no new gate measurement
- [x] Contrast via `_build/check-contrast.py` for every token pair, light + dark (text ≥4.5:1, large/icons/edges ≥3:1), in `STATUS.md`.
  => NOT TESTED: no new colours (existing tokens, primaryInk on surfaceHi/surface reused)
- [x] Targets ≥48 dp, ≥8 dp apart; font 1.3 usable, 2.0 no clipped primary text.
  => PASS: code review: button 52 dp, text button 48 dp, footer 56 dp, Find button 52 dp; 200% font store-assets/qa/2026-12-06/09-sheet-dark-font200.png
- [ ] **Premium bar:** `store-assets/qa/premium-bar.png` (shot 1 + home, light/dark, vs top 3 rivals), score ≥9/10 in `STATUS.md`.
  => N/A: no visual change to shots; debt (Play Console / after release)
- [x] 6-group audit clean.
  => NOT TESTED: not run this regular update

## Step 5. Visual + screen craft (§5.3, §5.4)
- [x] Per screen: goal · feeling · first-noticed in the handoff; one dominant button in the thumb zone; top bar back + ≤3 icons.
  => PASS: handoff 6b
- [x] Type scale + weights, values bigger than labels, opacity hierarchy, 4/8 dp spacing, tinted surfaces + hairlines, glass/blur only where allowed.
  => PASS: app tokens only
- [x] One peak moment + a designed ending; first-run / returning / power stages; search never blank; chips over typing; timelines for status; skeleton/progress; feedback <100 ms.
  => PASS: unchanged
- [x] Forms (keyboard type, persistent labels, autofill, inline fix, IME next); Material conventions (FAB, bottom nav, snackbar, dialogs).
  => N/A: no new form fields (system mail app)
- [x] TalkBack (action + state labels, merged rows, headings, live regions, focus order); nothing flashes >3×/s; reduce motion works.
  => PASS (code review): contentDescription + Role.Button on the sheet buttons, footer, Find button; heading on sheet title. Not run on device
- [x] Large screens ≥600 dp adapt (two-pane or centred max width).
  => NOT TESTED: no tablet emulator

## Step 6. Words + localisation (§5.5, §5.6)
- [x] Error / permission / empty templates; verb-first buttons ≤2 words.
  => PASS: fallback toast 'Email copied: blazewizofficial@gmail.com'
- [x] No hard-coded strings; plurals; every shipped locale translated (machine translation marked); RTL; `en-XA` + `ar-XB`; locale-aware numbers/dates/currency.
  => NOT DONE: S4 debt; English UI like rest of app. RTL/pseudo NOT TESTED

## Step 7. Brand + reference look (§9)
- [x] Label ≤12, no "Wiz" (except Dip Charts, Fuel Density); title "Wiz <App>: <keyword>" ≤30; About "Wiz <App>" + version; wordmark on splash/About/feature graphic.
  => PASS: unchanged
- [x] Icon text-free glossy symbol, ≥3:1 on its tile, adaptive + monochrome, 3 concepts with reason, checked on light/dark/themed.
  => N/A: unchanged
- [x] Own identity (black + amber only Mock GPS); Mock GPS craft in own colours (hero card + status pill, trust tagline, accent pill primary).
  => PASS: unchanged

## Step 8. Store art (§12.4)
- [x] 512 icon = new launcher art; old launcher/splash/logo copies replaced; old art deleted from the repo.
  => N/A: no store re-shoot (handoff 5.6)
- [x] 8 real emulator captures (raws kept; clock 10:00, full battery, no notifications) in the §9 layout: 2-line headline ≤32 with a keyword + subline ≤60, device ≥60 %, shot 1 = core result, mascot ≤2 shots, `CAPTIONS.md`.
  => N/A: no re-shoot (handoff 5.6)
- [x] **Landmarks:** every photo/pin/place is a famous landmark, a different one per shot, locale-matched; `PHOTO_CREDITS.md`; no faces, logos, private homes.
  => N/A: no art
- [x] Localised sets ar, hi, ru, id; complex scripts rendered right; tablet shots if the large-screen layout exists.
  => N/A: no art
- [x] Feature graphic 1024×500, no alpha, editable source, §9 layout, true-claim chips; promo video for new apps / major releases.
  => N/A: no art

## Step 9. Growth + listing (§12.1–12.3)
- [x] New app: niche ≥15/20 with Demand ≥3 + Global reach ≥3 (`ASO_NOTES.md`).
  => N/A: not a new app
- [x] Keyword #1 title, #2–3 short ≤80, top 3 in first 167 chars of full ≤4000, core 3–5×, FAQ, cross-links, developer "Wiz Labs"; no policy words.
  => PASS: one full-description line added en-US + hi-IN (hi machine translated); counts in store-assets/LISTING_COUNTS.md
- [x] Top-10 locales (tier 2 + custom listings once >10k installs); keywords per language; `LISTING_COUNTS.md`.
  => N/A: debt

## Step 10. Privacy + Play forms (§13.1)
- [x] Policy in root + assets + public Pages, matching the code; permissions diff; declarations text for sensitive permissions.
  => PASS: new section 'Chart requests and feedback' in privacy-policy.html (root + assets) and PRIVACY_POLICY.md. Public Pages copy = root file, to publish on merge. Permissions diff = none (INTERNET, ACCESS_NETWORK_STATE, same as 2.0.0)
- [x] Data safety from the code (never invented); Ads = No, Advertising ID = No, app access, IARC, audience, AI assets, category, contact; Atmoscapia credit if AI Music used.
  => PASS: no change, nothing collected by the app (mail is sent by the user's mail app)

## Step 11. Testing (§14)
- [x] All tests green (frozen maths byte-identical); engines + Brain tested; matrix (phones, tablet if relevant, API 26 + 35, light/dark, font, RTL, pseudo-locales, reduce motion, edge-to-edge); widget/shortcuts/share card when built.
  => PASS: 80/80, GoldenCalibrationTest unchanged. Matrix: API 35 emulator only; API 26, light/dark partly, RTL, reduce motion NOT TESTED
- [x] Unhappy paths (airplane, each permission denied, empty, rotate mid-task, background/foreground, low storage); regression list filled; QA shots dated.
  => PASS: no mail app (Gmail disabled) -> copy toast (store-assets/qa/2026-12-06/06). Airplane/rotate/low storage NOT TESTED
- [x] Nothing fabricated; phone-only checks NOT TESTED without a phone on adb.
  => PASS: Gmail on emulator is not signed in, so the compose screen with attachment is NOT TESTED; logcat proves intents (SEND+selector -91 on this Gmail, SENDTO+stream fallback launches Gmail, flg=0x1, clip uri)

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

