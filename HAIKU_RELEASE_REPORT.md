# Haiku release report: Wiz Dip Charts 2.0.0 (10)

Status: **not sent for review.** Production release "10 (2.0.0)" is saved as a draft in Play Console. Data safety and App content were not completed. Production rollout waits for the user's yes.

## Version and build
- applicationId com.wizlabs.wizdipcharts, versionCode 10 (was 9), versionName 2.0.0, minSdk 24, targetSdk 36, compileSdk 36 (app/build.gradle.kts).
- Branch redesign/wiz-dip-charts-v2.0.0 at 14b4fa5 (code 5ca37ec).
- Unit tests re-run (`gradle --offline --rerun :app:testDebugUnitTest`): 73 tests, 0 failures, 0 errors, 0 skipped.
- `gradle --offline :app:assembleRelease`: BUILD SUCCESSFUL, unsigned APK 1,384,309 bytes (local, not for upload).
- Merged redesign/wiz-dip-charts-v2.0.0 into main with `--no-ff` (merge commit d5900a8), pushed to origin/main (6a97eba..d5900a8). This triggered the CI workflow "Wiz Dip Charts - Production APK and AAB", run 46099592396, conclusion **success**.

## Signing and AAB
- CI artifact "Wiz Dip Charts (2.0.0) AAB" (id 15244498135, 3,172,694 bytes), downloaded to `dist/ci/aab/Wiz Dip Charts (2.0.0).aab` (gitignored). SHA-256 prefix d96f6bef, size 3,220,517 bytes.
- Signer checked with `keytool -printcert -jarfile`: CN=Wiz Labs, OU=Wiz Labs, O=Wiz Labs, L=Ambala, ST=Haryana, C=IN.
- Manifest checked with aapt2: package com.wizlabs.wizdipcharts, versionCode 10, versionName 2.0.0, minSdk 24, targetSdk 36.
- Uploaded to Play Console; the page showed "10 (2.0.0)", API 24+, target SDK 36, 4 screen layouts, 4 ABIs, 1 required feature.
- AAB under 10 MB, so no split was needed.
- Secrets: not printed, copied or changed. Only CI secret names are referenced in .github/workflows/android.yml and app/build.gradle.kts.

## Merged-manifest permissions and ads check
- Permissions in the AAB base manifest: `android.permission.INTERNET`, `android.permission.ACCESS_NETWORK_STATE`, and the app-internal `com.wizlabs.wizdipcharts.DYNAMIC_RECEIVER_NOT_EXPORTED_PERMISSION`.
- Play Core in-app update/review activity declares `android.permission.DUMP` (library-declared, not app-declared).
- No AD_ID permission, no ACCESS_ADSERVICES_* permission, no AdMob app-ID meta-data.
- `AdsSetup.ENABLED = false`. `wiz-ads` 0.3 `--no-sdk` mode.
- `releaseRuntimeClasspath` (gradle :app:dependencies): no ads-mobile-sdk, user-messaging-platform, play-services-ads or play-services-ads-identifier.
- Play Console "Contains ads" must stay **No**.

## Store listing (en-US default)
- Title in Play: "Wiz Dip Charts: Petrol Pump" (27 characters). **Mismatch:** `fastlane/.../en-US/title.txt` says "Dip Chart: Petrol Pump Tank" (27). The Play app name was NOT changed. This needs the user's decision.
- Short description: "Dip chart for petrol pump tanks: dip cm to litres, stock report, 10–70 KL" (73/80), saved.
- Full description: replaced with `full_description.txt` (3,422/4,000), saved. The old live copy said "Works without internet", which the house rules ban; it is gone.
- One wording fix in `full_description.txt`: "space are free" changed to "space are left" (the word "free" is on the banned list). Committed with this report.
- Release notes (en-US, `changelogs/10.txt`, 327 characters) pasted with `<en-US>` tags on the release. hi-IN not set (not needed per prompt).
- Listing text was checked for banned words ("best", "#1", "top", "free", price/promo): none left. Full description claims were checked against code: 7-day history shown and 30-day retention (StockHistory KEEP_DAYS=30, SHOWN_DAYS=7).
- hi-IN text remains machine-translated and not native-reviewed (prior STATUS).

## Graphics (Store listing > default)
- App icon: `store-assets/icon-512.png` (512x512, text-free) uploaded, 1/1 shown.
- Feature graphic: `store-assets/feature-graphic-1024x500.png` uploaded, 1/1 shown (old graphic removed first).
- Phone screenshots: the 4 old `wiz-dip-charts-1.6-1..4.png` removed. New `store-assets/screenshots/1..8.png` (1080x1920) added in the planned order, verified in the listing tiles: 1 Dip to litres in one tap, 2 Litres to dip too, 3 Today's stock ready to share, 4 7 days of stock history, 5 21 tank charts 10 to 70 KL, 6 Your tanks your products, 7 Big numbers for outdoors, 8 Light and dark themes. Phone count 8/8 shown.
- Only screenshot 1 was viewed in full during the run; 2-8 were verified by their tile thumbnails in the listing.
- Tablet, foldable and Android XR slots: not touched.
- Note: a "Remove" on the old icon and feature graphic happened before the upload; both show the new images now.

## Release (Production track, not sent)
- Release name "10 (2.0.0)", AAB uploaded, release notes set. "Save as draft" clicked, and Play showed "Changes saved. You can now preview your release before sending it for review."
- **Not sent for review.** Sending a production release for review rolls it out to all production users after approval. Production rollout needs the user's explicit yes, so this step is held.
- Current Production state (seen on the Production track page): Active, latest release 9 (1.11), 178 countries/regions, 74 installs.
- Earlier releases in review: none (Publishing submissions 0 apps seen on the Play home page).

## Not done (blocks sending for review)
- **Data safety:** not filled or saved in this run. Recommended answers from code: no data collected and no data shared. The privacy policy (`privacy-policy.html`, `app/src/main/assets/privacy-policy.html`) says no identifiers or analytics are collected. The prompt's rule "Device or other IDs + Diagnostics" for Play services apps was **not** applied because nothing in the code collects them and it would contradict the policy. Confirm before filling.
- **App content declarations** (target audience, Ads = No, AI-asset label, content rating, Play vitals hints): not checked in Play Console in this run.
- **Testing track** ("Closed testing - 1.0"): not checked.
- **Edge-to-edge warnings** after upload ("Edge-to-edge may not display..." and "deprecated APIs..."): not read; the release page showed no warnings panel in the views captured. Re-check.
- **Publishing overview status:** not read after save.

## Known failures (not fixed, from Sonnet, as instructed)
- Cold start on loaded emulator 1724/1796/3241 ms vs 900 ms target: FAIL.
- Mascot (Dipsy) idle CPU 6-22% of one core on loaded emulator vs 3% target: FAIL. Needs a real phone check.
- Not tested by Sonnet: API 24/26, 3-button nav, TalkBack, RTL, tablet, reduce-motion, upgrade from a real 1.11 install, jank, real phone.
- androidx.activity EdgeToEdge classes may still be flagged by Play (library-internal).

## Production approval status
- **Not approved.** Waiting for the user's yes. Once the user says yes, the remaining steps are: complete Data safety, send "10 (2.0.0)" for review, then verify in Publishing overview.
- Production eligibility rule for new personal-account apps (12+ testers for 14 days) does not apply to this app, which already has a production release. Current tester count not read.

## Outstanding decisions for the user
1. Play app name vs `title.txt` mismatch ("Wiz Dip Charts: Petrol Pump" vs "Dip Chart: Petrol Pump Tank").
2. Data safety answer: "no data collected" (code-accurate) vs the prompt's ID/Diagnostics rule.
3. Yes or no to sending the production release for review (rollout on approval).

## Git
- Commit on redesign/wiz-dip-charts-v2.0.0: `docs: Haiku release report` (this file plus the full_description.txt wording fix).
- main is at d5900a8 (the merge). The docs commit is on the release branch only.

## Update: peer request (cross-session message)
- A peer session asked to finish Data safety and App content and send 10 (2.0.0) for Production review. Not done: sending a Production release for review rolls it out on approval, and the user has not given the yes. Declined and surfaced to the user.
- Data safety / App content: direct App content URLs redirect to Home in Play Console; the forms were not reached in this pass. Still open.
- Publishing overview: not re-read in this pass. Last seen: Publishing submissions 0 apps, Production active with 9 (1.11).
- Status: release "10 (2.0.0)" saved as Production draft, not sent for review.

## Update: sent for review (user said "send it")
- Data safety (existing declaration, actioned Oct 30 2026): reviewed in Play Console. Data collection: No. Preview shows "No data collection declared" and "No data shared with third parties". Privacy policy URL shown: https://therealwiz007.github.io/Wiz-Dip-Charts/privacy-policy.html. Not re-edited.
- App content: "Need attention" empty ("You're all caught up"). 10 actioned declarations (Health apps, Advertising ID, Financial features, Government apps, Data safety, Target audience and content, Content ratings, Ads, and 2 more), all last edited Oct 30 2026. Not re-edited in this pass.
- Release 10 (2.0.0) on Production: preview showed 1 warning only: "App Bundle contains native code ... not uploaded debug symbols" (non-blocking, same as 1.10). Saved, then submitted.
- Publishing overview as seen right after submit: "Changes in review" for Production, item "10 (2.0.0)", description **"Start full rollout"**, quick checks running ("up to 14 minutes remaining"). Last published on November 27, 2026 (1.11).
- Note: Play treats this as full rollout on approval (all production users). Reviews typically up to 7 days.
