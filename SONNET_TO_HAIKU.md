# SONNET -> HAIKU handoff: Wiz Dip Charts 2.1.0 (11)

- **Changes:** Chart request flow (`ui/charts/ChartRequest.kt`, `RequestChartSheet.kt`): bottom sheet "Can't find your tank's chart?" with Choose PDF (system picker, no permission) / Email without file; entry points in Find my chart (no-match button), Manage charts (footer row), About ("Request a dip chart"). About "Send feedback" row (S6). Privacy section "Chart requests and feedback" (3 copies). `CHART_REQUESTS.md`. Review gate now 2 results / 3 active days. Calibration maths untouched.
- **Branch + SHA:** `feat/chart-request-2.1.0` @ see `git log -1` on the branch (docs commit after 155233a); base main cb028c3.
- **Diff:** `git diff --stat main...HEAD` (~35 files, mostly QA shots).
- **Assets:** new `store-assets/qa/2026-12-06/*.png`, `store-assets/LISTING_COUNTS.md`, `fastlane/.../changelogs/11.txt` (en-US, hi-IN). No store art replaced/deleted.
- **App:** com.wizlabs.wizdipcharts, 2.1.0 (11), minSdk 24, target/compile 36. AGP pinned 8.9.1 (was 8.9.2).
- **Signing:** CI secrets only (KEYSTORE_*), nothing signed locally.
- **Build:** `gradle :app:testDebugUnitTest :app:assembleDebug :app:assembleRelease` PASS; unsigned release APK 1.35 MB. Tests 80/80 (73 + 7 ChartRequestTest); golden unchanged.
- **Emulator (wiz35, API 35):** PASS find->sheet, picker->mail launch, manage footer, about rows, 200 % font sheet, no-mail copy toast. NOT TESTED: compose screen with attachment (Gmail not signed in), API 26, RTL, tablet, TalkBack on device. Evidence `store-assets/qa/2026-12-06/`.
- **Acceptance:** all handoff section 9 items PASS except "mail app shows the attachment" = NOT TESTED (reason above).
- **Permissions diff:** none (INTERNET, ACCESS_NETWORK_STATE).
- **Data:** app collects/sends nothing; email goes via the user's mail app. Data safety: no change.
- **Privacy:** root `privacy-policy.html` + `app/src/main/assets/privacy-policy.html` + `PRIVACY_POLICY.md` all updated. Public URL https://therealwiz007.github.io/Wiz-Dip-Charts/ serves the root file: publishes after merge to main.
- **Listing:** `fastlane/metadata/android/{en-US,hi-IN}/`: one full-description line each, en-US title "Wiz Dip Charts: Petrol Pump" (27); counts in `store-assets/LISTING_COUNTS.md`.
- **Known issues:** mail apps that reject the typed SEND+selector are handled by fallbacks; master wiz-update still 90-day review gap. Debt: S1 CPU, S2, S2h, S4, S11, S12.
- **Release:** Production, staged 20 %, release name `11 (2.1.0)`, notes `fastlane/metadata/android/en-US/changelogs/11.txt` (+ hi-IN). Declarations: none new. Stop at "Changes in review". Then standing chart-request rule (HANDOFF 11).
- **Decisions:** see STATUS.md "2.1.0".
